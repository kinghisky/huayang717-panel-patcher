package com.huayang.hudcontrol;

import android.content.Context;
import android.content.res.Configuration;
import android.util.DisplayMetrics;

/**
 * 屏幕适配层：探测当前屏幕特征，输出控制页的布局档位。
 *
 * <p>面向车机（典型 12.3 英寸 1920x720、8:3 超宽横屏）与手机 / 平板统一适配：
 * 以「当前方向下的可用宽度（dp）」分四档，档位决定是否分栏、网格列数、
 * 触控最小尺寸、内边距与字号缩放。横屏且足够宽时启用双栏主布局，
 * 把原本一长条的纵向表单摊到左右两栏，减少行车中的滚动操作。
 *
 * <p>本类为纯计算，不持有 Context；{@link #of} 可脱离 Android 运行环境调用，
 * 便于离线自检直接构造样本校验分档结果。
 */
public final class HudLayout {

    /* ---- 形态档位 ---- */
    /** 紧凑：竖屏 / 窄幅（可用宽度 &lt; 640dp）。 */
    public static final int TIER_COMPACT = 0;
    /** 标准：常规横屏（640 ~ 1080dp）。 */
    public static final int TIER_STANDARD = 1;
    /** 宽屏：1080 ~ 1600dp。 */
    public static final int TIER_WIDE = 2;
    /** 超宽：≥ 1600dp（1920x720 车机即落此档）。 */
    public static final int TIER_ULTRA = 3;

    /** 启用双栏主布局所需的最小可用宽度（dp）。 */
    public static final int SPLIT_MIN_DP = 900;
    /** 超宽判定阈值：长边 / 短边 ≥ 该比例（1920x720 ≈ 2.67）。 */
    public static final float ULTRA_WIDE_RATIO = 2.2f;

    /* ---- 屏幕特征 ---- */
    public final int widthPx;
    public final int heightPx;
    public final float density;
    /** 当前方向下的可用宽度（dp），分档依据。 */
    public final int usableDp;
    public final int tier;
    public final boolean landscape;
    public final boolean ultraWide;

    /* ---- 布局参数 ---- */
    /** 是否采用双栏主布局。 */
    public final boolean split;
    /** 内容开关网格列数。 */
    public final int columns;
    /** 触控目标最小边长（px），车机上更大以防颠簸误触。 */
    public final int touchMin;
    /** 卡片间距（px）。 */
    public final int gutter;
    /** 页面内边距（px）。 */
    public final int pad;
    /** 字号缩放系数。 */
    public final float textScale;

    private HudLayout(int widthPx, int heightPx, float density, int usableDp, int tier,
                      boolean landscape, boolean ultraWide, boolean split, int columns,
                      int touchMin, int gutter, int pad, float textScale) {
        this.widthPx = widthPx;
        this.heightPx = heightPx;
        this.density = density;
        this.usableDp = usableDp;
        this.tier = tier;
        this.landscape = landscape;
        this.ultraWide = ultraWide;
        this.split = split;
        this.columns = columns;
        this.touchMin = touchMin;
        this.gutter = gutter;
        this.pad = pad;
        this.textScale = textScale;
    }

    /** 从运行环境探测。 */
    public static HudLayout from(Context ctx) {
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        Configuration cf = ctx.getResources().getConfiguration();
        return of(dm.widthPixels, dm.heightPixels, dm.density, cf.screenWidthDp);
    }

    /**
     * 纯计算入口：给定像素尺寸、密度与配置宽度（dp），算出布局档位。
     * 配置宽度缺失（&le; 0）时回退到 widthPixels / density。
     */
    public static HudLayout of(int widthPx, int heightPx, float density, int screenWidthDp) {
        float d = density <= 0f ? 1f : density;
        int swDp = screenWidthDp > 0 ? screenWidthDp : Math.round(widthPx / d);
        int usable = swDp;
        boolean landscape = widthPx >= heightPx;
        int longSide = Math.max(widthPx, heightPx);
        int shortSide = Math.max(1, Math.min(widthPx, heightPx));
        boolean ultra = ((float) longSide / shortSide) >= ULTRA_WIDE_RATIO;

        int tier;
        if (usable >= 1600) {
            tier = TIER_ULTRA;
        } else if (usable >= 1080) {
            tier = TIER_WIDE;
        } else if (usable >= 640) {
            tier = TIER_STANDARD;
        } else {
            tier = TIER_COMPACT;
        }

        boolean split = landscape && usable >= SPLIT_MIN_DP;
        int columns = tier >= TIER_WIDE ? 4 : (tier == TIER_STANDARD ? 3 : 2);

        int touchDp = tier >= TIER_WIDE ? 58 : (tier == TIER_STANDARD ? 54 : 48);
        int gutterDp = tier >= TIER_ULTRA ? 18 : (tier >= TIER_WIDE ? 14 : 12);
        int padDp = tier >= TIER_ULTRA ? 24 : (tier >= TIER_WIDE ? 20 : 16);
        float scale = tier >= TIER_ULTRA ? 1.18f : (tier >= TIER_WIDE ? 1.10f : 1f);

        return new HudLayout(widthPx, heightPx, d, usable, tier, landscape, ultra, split,
                columns, px(d, touchDp), px(d, gutterDp), px(d, padDp), scale);
    }

    private static int px(float density, int dp) {
        return Math.round(dp * density);
    }

    /** dp 转 px。 */
    public int dp(int v) {
        return Math.round(v * density);
    }

    /** 基础字号按档位缩放。 */
    public float sp(float v) {
        return v * textScale;
    }

    public String tierName() {
        switch (tier) {
            case TIER_ULTRA:
                return "超宽";
            case TIER_WIDE:
                return "宽屏";
            case TIER_STANDARD:
                return "标准";
            default:
                return "紧凑";
        }
    }

    /** 供日志与自检输出的一行摘要。 */
    public String describe() {
        return widthPx + "x" + heightPx + " @" + Math.round(density * 160) + "dpi"
                + " / " + usableDp + "dp / " + tierName()
                + (ultraWide ? "超宽屏" : (landscape ? "横屏" : "竖屏"))
                + " / " + (split ? "双栏" : "单栏")
                + " / 网格 " + columns + " 列"
                + " / 触控 " + touchMin + "px";
    }
}
