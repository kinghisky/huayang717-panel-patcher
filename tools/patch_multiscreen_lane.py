#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
patch_multiscreen_lane.py  ——  多屏车道显示开关

把 MultipleScreen.json 里「Screens 真正引用到的」UiConfig 的
IsLaneVisiable 由 0 置 1（开启），或由 1 置 0（关闭）；
未被任何 Mode 引用的 UiConfig（如 *331* 系列、UiConfig591）保持原值，
避免改出"改了也没用"的假开关。

原理
----
车道条由 UiConfigs.<name>.IsLaneVisiable 决定：
  1 = 显示车道   0 = 不显示
但只有被 Screens.<屏>.Modes[].{Cruise|Guide|Preview}.Ui 引用到的 UiConfig
才会在该屏生效。

用法
----
  python3 tools/patch_multiscreen_lane.py 输入.json [输出.json] \
      [--mode on|off] [--scope all|large|small|widget]

    默认输出: 输入文件名_lane_on.json（off 时为 _lane_off.json）
    默认 mode: on；默认 scope: all
    --scope large 只改大屏（UiConfigLarge*），同理 small / widget

只依赖标准库。
"""

import argparse
import collections
import difflib
import json
import os
import sys

LANE = "IsLaneVisiable"
MODE_KEYS = ("Cruise", "Guide", "Preview")
SCOPE_PREFIX = {
    "large": "UiConfigLarge",
    "small": "UiConfigSmall",
    "widget": "UiConfigWidget",
    "all": None,
}


def collect_referenced(cfg):
    """返回 {UiConfig 名: [引用它的 屏.模式, ...]}，顺序按文件出现顺序。"""
    ref = collections.OrderedDict()
    for sname, sv in cfg.get("Screens", {}).items():
        for m in sv.get("Modes", []):
            for mk in MODE_KEYS:
                if mk in m and "Ui" in m[mk]:
                    ref.setdefault(m[mk]["Ui"], []).append("%s.%s" % (sname, mk))
    return ref


def main():
    ap = argparse.ArgumentParser(description="多屏车道显示开关")
    ap.add_argument("src", help="输入 MultipleScreen.json")
    ap.add_argument("dst", nargs="?", default=None, help="输出 json（默认按模式自动命名）")
    ap.add_argument("--mode", choices=["on", "off"], default="on", help="on=开启(0->1); off=关闭(1->0)")
    ap.add_argument("--scope", choices=["all", "large", "small", "widget"], default="all")
    a = ap.parse_args()

    if not os.path.isfile(a.src):
        print("错误: 输入文件不存在: " + a.src)
        return 2

    suffix = "_lane_on.json" if a.mode == "on" else "_lane_off.json"
    dst = a.dst or os.path.splitext(a.src)[0] + suffix
    target_val = 1 if a.mode == "on" else 0

    with open(a.src, encoding="utf-8") as f:
        raw = f.read()
    cfg = json.loads(raw)
    ui = cfg.get("UiConfigs", {})
    ref = collect_referenced(cfg)

    prefix = SCOPE_PREFIX[a.scope]
    targets = [n for n in ref if prefix is None or n.startswith(prefix)]

    changed, missing, already = [], [], []
    for name in targets:
        if name not in ui:
            missing.append(name)
            continue
        old = ui[name].get(LANE)
        if old is None:
            missing.append(name)
            continue
        if old != target_val:
            ui[name][LANE] = target_val
            changed.append((name, old, target_val))
        else:
            already.append(name)

    # 保持原文件的末尾换行状态，使「无需改动」时输出与源文件逐字节相同
    out = json.dumps(cfg, ensure_ascii=False, indent=4)
    if raw.endswith("\n"):
        out += "\n"
    with open(dst, "w", encoding="utf-8", newline="\n") as f:
        f.write(out)

    # 复读校验
    chk = json.loads(open(dst, encoding="utf-8").read())
    verify_ok = all(chk["UiConfigs"][n][LANE] == target_val
                    for n in targets if n in chk["UiConfigs"])
    if not verify_ok:
        print("错误: 复读校验失败，目标项未全部置为 %d" % target_val)
        return 2

    diff = list(difflib.unified_diff(
        raw.splitlines(), out.splitlines(),
        fromfile=os.path.basename(a.src) + "(原)", tofile=os.path.basename(dst) + "(改后)",
        lineterm="", n=0))

    # 未被引用的 UiConfig：仅报告其现值，不做改动
    unreferenced = [k for k in ui if k not in ref]

    print("=" * 64)
    print("mode            : %s (%s)" % (a.mode, "0 -> 1" if a.mode == "on" else "1 -> 0"))
    print("scope           : %s" % a.scope)
    print("被 Screens 引用 : %d 项" % len(ref))
    print("本次纳入        : %d 项" % len(targets))
    print("实际发生改动    : %d 项" % len(changed))
    print("已是目标值      : %d 项" % len(already))
    print("引用但缺失/无键 : %s" % (missing or "无"))
    print("未被引用的配置  : %d 项（保持不动）%s"
          % (len(unreferenced), ("，含 " + ", ".join(unreferenced[:6])) if unreferenced else ""))
    print("输出文件        : %s" % dst)
    print("=" * 64)
    if changed:
        print("逐条对照（前 -> 后）:")
        for name, old, new in changed:
            print("  %-34s %s -> %s" % (name, old, new))
    else:
        print("无需改动：目标项已全部为 %d。" % target_val)

    diff_path = dst + ".diff"
    with open(diff_path, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(diff) + "\n")
    print("\n逐行 diff 已写入: " + diff_path)
    return 0


if __name__ == "__main__":
    sys.exit(main())
