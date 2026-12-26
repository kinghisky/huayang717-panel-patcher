package com.huayang.hudcontrol;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.widget.Switch;

/**
 * 控制页视觉主题：深色座舱风（深海军蓝底 + 青蓝强调的座舱配色）。
 *
 * 取色自参考面板实测：深海军蓝 #080F1B、卡片层 #111D2D、输入层 #0C1726、强调青蓝 #35C5E8。
 *
 * 所有形状均由代码构造，不引用任何布局 / 图片资源——本页作为类随高德包注入，
 * 包内资源表里没有本页的条目，无法使用 R.* 资源 ID。
 */
public final class HudTheme {

    /* ---- 调色板 ---- */
    public static final int BG_WINDOW = Color.parseColor("#080F1B");
    public static final int BG_CARD = Color.parseColor("#111D2D");
    public static final int BG_FIELD = Color.parseColor("#0C1726");
    public static final int BG_RAISED = Color.parseColor("#1B2B40");
    public static final int DIVIDER = Color.parseColor("#26384D");

    public static final int TEXT_MAIN = Color.parseColor("#F4F8FC");
    public static final int TEXT_BODY = Color.parseColor("#D0DCE9");
    public static final int TEXT_SUB = Color.parseColor("#91A6BC");
    public static final int TEXT_LOG = Color.parseColor("#7FA0B9");

    public static final int ACCENT = Color.parseColor("#35C5E8");
    public static final int ACCENT_DEEP = Color.parseColor("#174B66");
    public static final int GREEN = Color.parseColor("#19A985");
    public static final int RED = Color.parseColor("#D65C67");

    private static final int TRACK_OFF = Color.parseColor("#39404E");
    private static final int THUMB_OFF = Color.parseColor("#79839A");
    private static final int RIPPLE = 0x33FFFFFF;

    private HudTheme() {
    }

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    /** 纯色圆角块。 */
    public static GradientDrawable round(Context c, int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    /** 圆角描边块：输入框用它从卡片里"挖"出一块更深的区域。 */
    public static GradientDrawable roundStroke(Context c, int color, float radiusDp, int strokeColor) {
        GradientDrawable g = round(c, color, radiusDp);
        g.setStroke(Math.max(1, dp(c, 1)), strokeColor);
        return g;
    }

    /** 给任意形状套一层按压水波，改善触感。 */
    public static Drawable ripple(Drawable content) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            return new RippleDrawable(ColorStateList.valueOf(RIPPLE), content, null);
        }
        return content;
    }

    /** 次要按钮：抬升层底色 + 水波。 */
    public static Drawable buttonSecondary(Context c) {
        return ripple(round(c, BG_RAISED, 12f));
    }

    /** 主操作按钮：实心强调色 + 水波。 */
    public static Drawable buttonPrimary(Context c, int color) {
        return ripple(round(c, color, 12f));
    }

    /** 方向盘按键：输入层底色 + 水波。 */
    public static Drawable buttonPad(Context c) {
        return ripple(round(c, BG_FIELD, 12f));
    }

    /** 内容开关（chip）：选中实心蓝、未选深底，圆角胶囊。 */
    public static Drawable chip(Context c) {
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_checked}, round(c, ACCENT_DEEP, 18f));
        s.addState(new int[]{}, round(c, BG_FIELD, 18f));
        return s;
    }

    /** 内容开关文字色：选中亮白、未选灰。 */
    public static ColorStateList chipText() {
        return new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{TEXT_MAIN, TEXT_SUB});
    }

    /** 透明块：用于隐藏 CheckBox 自带方框，只留自绘胶囊底。 */
    public static Drawable transparent() {
        return new ColorDrawable(Color.TRANSPARENT);
    }

    /** 开关着色：开为蓝、关为灰。 */
    public static void styleSwitch(Switch sw) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            sw.setThumbTintList(new ColorStateList(
                    new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                    new int[]{ACCENT, THUMB_OFF}));
            sw.setTrackTintList(new ColorStateList(
                    new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                    new int[]{ACCENT_DEEP, TRACK_OFF}));
        }
    }
}
