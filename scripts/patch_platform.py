#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""把面板模块里对接安波福（Aptiv）平台的专有后端，替换为华阳平台对等实现。
"""
import os
import re
import shutil

SRC = "hy_panel_hy/panel_smali"
PLAT = "hy_panel_hy/platform_smali"

# ---------- A. 并入华阳适配层 ----------
def merge_platform():
    for dp, _, fns in os.walk(PLAT):
        for fn in fns:
            if not fn.endswith(".smali"):
                continue
            s = os.path.join(dp, fn)
            rel = os.path.relpath(s, PLAT)
            d = os.path.join(SRC, rel)
            os.makedirs(os.path.dirname(d), exist_ok=True)
            shutil.copy2(s, d)
            print("MERGE", rel)


# ---------- 逐行替换 ----------
def sub_lines(rel, pairs):
    p = os.path.join(SRC, rel)
    t = open(p, encoding="utf-8").read()
    for a, b in pairs:
        n = t.count(a)
        if n == 0:
            print("MISS  %s : %s" % (rel, a[:70]))
            continue
        t = t.replace(a, b)
        print("OK    %s  替换 %d 处 -> %s" % (rel, n, b.split(";->")[-1][:44]))
    open(p, "w", encoding="utf-8").write(t)


# ---------- 整方法体替换 ----------
def sub_method(rel, method_re, new_text):
    p = os.path.join(SRC, rel)
    t = open(p, encoding="utf-8").read()
    m = re.search(method_re, t, re.S)
    if not m:
        print("MISS-METHOD %s : %s" % (rel, method_re[:60]))
        return
    t = t[:m.start()] + new_text + t[m.end():]
    open(p, "w", encoding="utf-8").write(t)
    print("OK    %s  方法体整体替换" % rel)


merge_platform()

# ------- B1. HudStore.aptivKnown -> 华阳 HUD 判定 -------
sub_method(
    "autohelper/settings/HudStore.smali",
    r"\.method public static aptivKnown\(Landroid/content/Context;\)Z.*?\.end method",
    """.method public static aptivKnown(Landroid/content/Context;)Z
    .registers 2

    invoke-static {p0}, Lautohelper/platform/HuayangPlatform;->hudKnown(Landroid/content/Context;)Z

    move-result v0

    return v0
.end method""")

# ------- B2. MainScreenSettings：油耗 / 车速脉冲注入 -------
sub_lines("autohelper/settings/MainScreenSettings.smali", [
    ("invoke-static {v1, v2}, Lautohelper/vehicle/fuel/AptivFuelSource;->setEnabled(Landroid/content/Context;Z)V",
     "invoke-static {v1, v2}, Lautohelper/platform/HuayangPlatform;->setFuelInject(Landroid/content/Context;Z)V"),
    ("invoke-static {v4, v1}, Lautohelper/vehicle/fuel/AptivFuelSource;->setEnabled(Landroid/content/Context;Z)V",
     "invoke-static {v4, v1}, Lautohelper/platform/HuayangPlatform;->setFuelInject(Landroid/content/Context;Z)V"),
    ("invoke-static {v0}, Lautohelper/vehicle/AptivSpeedSource;->setPulseInjectEnabled(Z)V",
     "invoke-static {v0}, Lautohelper/platform/HuayangPlatform;->setPulseInject(Z)V"),
    ("invoke-static {v1}, Lautohelper/vehicle/AptivSpeedSource;->setPulseInjectEnabled(Z)V",
     "invoke-static {v1}, Lautohelper/platform/HuayangPlatform;->setPulseInject(Z)V"),
    ("invoke-static {p0}, Lautohelper/vehicle/AptivSpeedSource;->setPulseInjectEnabled(Z)V",
     "invoke-static {p0}, Lautohelper/platform/HuayangPlatform;->setPulseInject(Z)V"),
])

# ------- B3. OemGuideSpeed：车速读取 -------
sub_lines("autohelper/settings/OemGuideSpeed.smali", [
    ("invoke-static {}, Lautohelper/vehicle/AptivSpeedSource;->a()F",
     "invoke-static {}, Lautohelper/platform/HuayangPlatform;->oemSpeed()F"),
])

# ------- B4. HeadlightThemeFollow.bind：华阳上由系统接管日夜 -------
_bind_head = """    .line 201
    sget-object v0, Lautohelper/daynight/HeadlightThemeFollow;->LOCK:Ljava/lang/Object;"""
_bind_new = """    invoke-static {}, Lautohelper/platform/HuayangPlatform;->isHuayang()Z

    move-result v0

    if-eqz v0, :cond_hy_daynight

    const-string v0, "HeadlightThemeFollow"

    const-string v1, "huayang platform: daynight handled by system"

    invoke-static {v0, v1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    return-void

    :cond_hy_daynight

    .line 201
    sget-object v0, Lautohelper/daynight/HeadlightThemeFollow;->LOCK:Ljava/lang/Object;"""
_p_daynight = os.path.join(SRC, "autohelper/daynight/HeadlightThemeFollow.smali")
_t_daynight = open(_p_daynight, encoding="utf-8").read()
if _bind_new in _t_daynight:
    print("SKIP  HeadlightThemeFollow（已注入）")
elif _bind_head in _t_daynight:
    _t_daynight = _t_daynight.replace(_bind_head, _bind_new, 1)
    open(_p_daynight, "w", encoding="utf-8").write(_t_daynight)
    print("OK    HeadlightThemeFollow.bind 前置华阳分支")
else:
    print("MISS  HeadlightThemeFollow.bind 未匹配")

print("done")
