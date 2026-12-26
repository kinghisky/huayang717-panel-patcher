#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
apk_repack.py  ——  把解包目录重新打包为 APK

要点：
  1) 默认跳过 META-INF/（旧签名由 apksigner 重新生成）；
  2) 若给定 --from <原始.apk> 或目录内存在 .unpack_meta.json，则逐条目复刻
     原始压缩方式，保证重打包后与源包结构一致；
  3) 未识别的条目（overlay 新加入的）统一使用 DEFLATED；
  4) 默认把所有条目的 ZIP 时间戳固定为 1981-01-01 00:00:02（与原包一致），
     使「同一蓝本 + 同一 overlay」的产物可复现（md5 稳定）；如需保留文件
     真实修改时间，加 --real-mtime。

用法：
  python3 tools/apk_repack.py <srcdir> <out.apk> [--from <orig.apk>] [--keep-meta]
                             [--exclude <前缀>] [--real-mtime]
"""

import argparse
import json
import os
import shutil
import sys
import zipfile

META_NAME = ".unpack_meta.json"
FIXED_TIME = (1981, 1, 1, 1, 1, 2)   # 与原包一致，秒必须为偶数


def load_compress_map(srcdir, from_apk):
    """返回 {name: compress_type}，来源优先级: --from 指定包 > .unpack_meta.json。"""
    cmap = {}
    if from_apk and os.path.isfile(from_apk):
        with zipfile.ZipFile(from_apk) as z:
            for i in z.infolist():
                if not i.filename.endswith("/"):
                    cmap[i.filename] = i.compress_type
        return cmap
    meta = os.path.join(srcdir, META_NAME)
    if os.path.isfile(meta):
        with open(meta, encoding="utf-8") as f:
            for e in json.load(f).get("entries", []):
                cmap[e["name"]] = e.get("compress_type", zipfile.ZIP_DEFLATED)
    return cmap


def add_file(z, full, rel, compress_type, fixed_time):
    """以指定压缩方式写入单个条目；fixed_time 为 None 时保留文件真实 mtime。"""
    if fixed_time is None:
        z.write(full, rel, compress_type=compress_type)
        return
    st = os.stat(full)
    zi = zipfile.ZipInfo(rel, date_time=fixed_time)
    zi.compress_type = compress_type
    zi.external_attr = (st.st_mode & 0xFFFF) << 16
    with open(full, "rb") as f, z.open(zi, "w") as out:
        shutil.copyfileobj(f, out)


def main():
    ap = argparse.ArgumentParser(description="重打包 APK")
    ap.add_argument("srcdir", help="解包目录")
    ap.add_argument("out", help="输出 APK")
    ap.add_argument("--from", dest="from_apk", default=None, help="原始 APK（复刻压缩方式）")
    ap.add_argument("--keep-meta", action="store_true", help="保留 META-INF/")
    ap.add_argument("--exclude", action="append", default=None,
                    help="排除的路径前缀（可多次；默认排除 smali/）")
    ap.add_argument("--real-mtime", action="store_true",
                    help="保留文件真实修改时间（默认固定为 1981-01-01，保证产物可复现）")
    a = ap.parse_args()

    excludes = a.exclude if a.exclude else ["smali/"]
    fixed_time = None if a.real_mtime else FIXED_TIME

    if not os.path.isdir(a.srcdir):
        print("错误: 目录不存在: " + a.srcdir)
        return 2

    cmap = load_compress_map(a.srcdir, a.from_apk)
    os.makedirs(os.path.dirname(os.path.abspath(a.out)), exist_ok=True)

    n = 0
    with zipfile.ZipFile(a.out, "w") as z:
        for dirpath, _dirs, files in os.walk(a.srcdir):
            for fn in sorted(files):
                full = os.path.join(dirpath, fn)
                rel = os.path.relpath(full, a.srcdir).replace(os.sep, "/")
                if rel == META_NAME:
                    continue
                if (not a.keep_meta) and rel.startswith("META-INF/"):
                    continue
                if any(rel.startswith(x) for x in excludes):
                    continue
                ct = cmap.get(rel, zipfile.ZIP_DEFLATED)
                if ct != zipfile.ZIP_STORED:
                    ct = zipfile.ZIP_DEFLATED
                add_file(z, full, rel, ct, fixed_time)
                n += 1

    size = os.path.getsize(a.out)
    print("重打包完成: %d 个条目, %d 字节" % (n, size))
    if fixed_time:
        print("时间戳: 已固定为 %04d-%02d-%02d %02d:%02d:%02d（可复现）" % fixed_time)
    else:
        print("时间戳: 保留文件真实 mtime")
    print("输出: " + os.path.abspath(a.out))
    return 0


if __name__ == "__main__":
    sys.exit(main())
