#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""在 7.1.7 基类 pd(BaseNativeActivity) 的 dispatchTouchEvent 开头注入手势入口，
与 9.5 工程 overlay/smali/kc.smali 的注入模式一致：
命中三指手势时直接消费事件，否则走原 super 逻辑。"""
import re, sys, shutil, os

TARGET = sys.argv[1]  # pd.smali 路径

NEW_METHOD = """\
.method public dispatchTouchEvent(Landroid/view/MotionEvent;)Z
    .registers 4

    invoke-static {p0, p1}, Lautohelper/multiplescreen/GestureBridge;->onTouch(Landroid/app/Activity;Landroid/view/MotionEvent;)Z

    move-result v0

    if-eqz v0, :cond_hy0

    const/4 v0, 0x1

    return v0

    :cond_hy0
    .line 1
    :try_start_0
    invoke-super {p0, p1}, Landroid/app/Activity;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    .line 4
    move-result p1
    :try_end_4
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_4} :catch_hy5

    .line 5
    return p1

    .line 6
    :catch_hy5
    const/4 p1, 0x1

    .line 7
    return p1
.end method"""

src = open(TARGET, encoding="utf-8").read()
shutil.copyfile(TARGET, TARGET + ".orig")

# 匹配原 dispatchTouchEvent 方法整体
pat = re.compile(
    r"\.method public dispatchTouchEvent\(Landroid/view/MotionEvent;\)Z.*?\.end method",
    re.S,
)
m = pat.search(src)
if not m:
    print("ERROR: 未找到 dispatchTouchEvent 方法")
    sys.exit(2)

print("--- 原方法 ---")
print(m.group(0))
src2 = src[:m.start()] + NEW_METHOD + src[m.end():]
open(TARGET, "w", encoding="utf-8").write(src2)

# 校验
check = open(TARGET, encoding="utf-8").read()
assert "Lautohelper/multiplescreen/GestureBridge;->onTouch" in check
assert check.count(".method public dispatchTouchEvent") == 1
print("--- 已注入, GestureBridge 引用数 =", check.count("GestureBridge;->onTouch"), "---")
