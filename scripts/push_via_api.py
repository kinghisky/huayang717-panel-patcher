#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""通过 GitHub Git Data API 同步仓库快照。

背景：沙箱到 github.com 的 git 传输通道被限速（实测约 100 KB/s，且经常被
代理以 502 中断），而 api.github.com 通道正常（实测 3~30 MB/s）。本脚本改用
Git Data API（blob -> tree -> commit -> ref）重建仓库快照，绕开 git push。

用法：
    python3 scripts/push_via_api.py -m "sync: 说明"
    python3 scripts/push_via_api.py -m "sync" --branch main --jobs 6
    python3 scripts/push_via_api.py -m "sync" --dry-run
    python3 scripts/push_via_api.py -m "sync" --keep-history     # 保留远端历史为父提交

令牌来源（先命中先用）：
    环境变量 GITHUB_TOKEN / GH_TOKEN  ->  scripts/.gh_token  ->  ~/.gh_token
令牌只用于请求头，不会写入任何文件或提交。
"""
from __future__ import annotations

import argparse
import base64
import json
import os
import subprocess
import sys
import threading
import time
from concurrent.futures import ThreadPoolExecutor, as_completed

import requests

API = "https://api.github.com"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

_local = threading.local()


# --------------------------------------------------------------------------
# 基础工具
# --------------------------------------------------------------------------
def find_token() -> str | None:
    for key in ("GITHUB_TOKEN", "GH_TOKEN"):
        val = os.environ.get(key)
        if val and val.strip():
            return val.strip()
    for path in (os.path.join(ROOT, "scripts", ".gh_token"),
                 os.path.expanduser("~/.gh_token")):
        if os.path.isfile(path):
            with open(path, encoding="utf-8") as fh:
                token = fh.read().strip()
            if token:
                return token
    return None


def git(*args: str) -> str:
    return subprocess.check_output(["git", "-C", ROOT, *args], text=True)


def remote_repo() -> str:
    url = git("remote", "get-url", "origin").strip()
    if url.startswith("git@"):
        part = url.split(":", 1)[1]
    elif "github.com/" in url:
        part = url.split("github.com/", 1)[1]
    else:
        sys.exit(f"[x] 无法从 origin 解析仓库名: {url}")
    part = part.rstrip("/")
    if part.endswith(".git"):
        part = part[:-4]
    return part


def list_files() -> list[tuple[str, str]]:
    """返回 [(git_mode, path)]，只含已入库文件（遵循 .gitignore）。"""
    raw = subprocess.check_output(["git", "-C", ROOT, "ls-files", "-s", "-z"])
    items: list[tuple[str, str]] = []
    for rec in raw.decode("utf-8", "surrogateescape").split("\0"):
        if not rec:
            continue
        meta, path = rec.split("\t", 1)
        mode = meta.split()[0]
        if mode == "160000":          # 子模块，本工程不使用
            continue
        items.append((mode, path))
    return items


def mask(token: str) -> str:
    return f"{token[:11]}...{token[-6:]}({len(token)}位)" if len(token) > 12 else "***"


# --------------------------------------------------------------------------
# HTTP
# --------------------------------------------------------------------------
def session() -> requests.Session:
    sess = getattr(_local, "sess", None)
    if sess is None:
        sess = requests.Session()
        sess.trust_env = False           # 直连 api.github.com，实测远快于走代理
        sess.headers.update({
            "Authorization": f"Bearer {TOKEN}",
            "Accept": "application/vnd.github+json",
            "User-Agent": "amap95-huayang-patcher-api",
        })
        _local.sess = sess
    return sess


def call(method: str, url: str, *, tries: int = 4, **kw):
    last = None
    for attempt in range(tries):
        try:
            resp = session().request(method, url, timeout=(10, 300), **kw)
            if resp.status_code in (200, 201, 204):
                return resp
            if resp.status_code in (403, 429) or resp.status_code >= 500:
                last = f"HTTP {resp.status_code}: {resp.text[:200]}"
                time.sleep(2 ** attempt)
                continue
            raise SystemExit(f"[x] {method} {url} -> HTTP {resp.status_code}: {resp.text[:300]}")
        except requests.RequestException as exc:
            last = str(exc)
            time.sleep(2 ** attempt)
    raise SystemExit(f"[x] {method} {url} 连续失败: {last}")


# --------------------------------------------------------------------------
# 主流程
# --------------------------------------------------------------------------
def upload_blob(mode: str, path: str) -> tuple[str, str]:
    full = os.path.join(ROOT, path)
    if mode == "120000":                 # 符号链接：内容为链接目标
        target = os.readlink(full)
        content = target.encode()
    else:
        with open(full, "rb") as fh:
            content = fh.read()
    body = {"content": base64.b64encode(content).decode(), "encoding": "base64"}
    resp = call("POST", f"{API}/repos/{REPO}/git/blobs", json=body)
    return path, resp.json()["sha"]


def main() -> None:
    parser = argparse.ArgumentParser(description="通过 GitHub Git Data API 同步仓库快照")
    parser.add_argument("-m", "--message", default="sync: 同步工程快照", help="提交信息")
    parser.add_argument("-b", "--branch", default="main", help="目标分支（默认 main）")
    parser.add_argument("-j", "--jobs", type=int, default=4, help="并发上传数（默认 4）")
    parser.add_argument("--keep-history", action="store_true",
                        help="保留远端当前提交为父提交（默认重建为单提交，历史干净）")
    parser.add_argument("--dry-run", action="store_true", help="只打印计划，不推送")
    args = parser.parse_args()

    global TOKEN, REPO
    TOKEN = find_token()
    if not TOKEN:
        sys.exit("[x] 未找到令牌。请先执行: bash scripts/set_token.sh <令牌>")
    REPO = remote_repo()

    files = list_files()
    total_bytes = sum(os.path.getsize(os.path.join(ROOT, p)) for _, p in files)
    print(f"[*] 仓库: {REPO}")
    print(f"[*] 目标分支: {args.branch}")
    print(f"[*] 令牌: {mask(TOKEN)}")
    print(f"[*] 待同步文件: {len(files)} 个，合计 {total_bytes/1048576:.1f} MB")
    print(f"[*] 提交信息: {args.message}")

    if args.dry_run:
        for mode, path in files[:20]:
            print(f"    {mode}  {path}")
        print(f"    ...（共 {len(files)} 个）")
        return

    # ---- 1. 上传 blob ----
    blobs: dict[str, str] = {}
    modes: dict[str, str] = {}
    done = 0
    lock = threading.Lock()
    started = time.time()
    with ThreadPoolExecutor(max_workers=max(1, args.jobs)) as pool:
        futures = {pool.submit(upload_blob, mode, path): path for mode, path in files}
        for fut in as_completed(futures):
            path, sha = fut.result()
            blobs[path] = sha
            with lock:
                done += 1
                if done % 40 == 0 or done == len(files):
                    rate = (time.time() - started) or 1
                    print(f"    blob {done}/{len(files)}  已用 {rate:.0f}s")
    for mode, path in files:
        modes[path] = mode
    print(f"[+] blob 上传完成：{len(blobs)} 个，用时 {time.time()-started:.0f}s")

    # ---- 2. 创建 tree ----
    tree_entries = []
    for mode, path in files:
        m = {"100755": "100755", "100644": "100644", "120000": "120000"}.get(mode, "100644")
        tree_entries.append({"path": path, "mode": m, "type": "blob", "sha": blobs[path]})
    resp = call("POST", f"{API}/repos/{REPO}/git/trees", json={"tree": tree_entries})
    tree_sha = resp.json()["sha"]
    print(f"[+] tree: {tree_sha}")

    # ---- 3. 创建 commit ----
    parents: list[str] = []
    if args.keep_history:
        head = call("GET", f"{API}/repos/{REPO}/git/ref/heads/{args.branch}")
        parents = [head.json()["object"]["sha"]]
    payload = {"message": args.message, "tree": tree_sha, "parents": parents}
    resp = call("POST", f"{API}/repos/{REPO}/git/commits", json=payload)
    commit_sha = resp.json()["sha"]
    print(f"[+] commit: {commit_sha}  （父提交 {len(parents)} 个）")

    # ---- 4. 更新分支引用 ----
    ref = f"refs/heads/{args.branch}"
    probe = session().request("GET", f"{API}/repos/{REPO}/git/ref/heads/{args.branch}", timeout=30)
    if probe.status_code == 200:
        call("PATCH", f"{API}/repos/{REPO}/git/refs/heads/{args.branch}",
             json={"sha": commit_sha, "force": True})
        print(f"[+] 已更新分支 {args.branch}（强制覆盖）")
    else:
        call("POST", f"{API}/repos/{REPO}/git/refs", json={"ref": ref, "sha": commit_sha})
        print(f"[+] 已创建分支 {args.branch}")

    print(f"[+] 完成：https://github.com/{REPO}/commit/{commit_sha}")


if __name__ == "__main__":
    main()
