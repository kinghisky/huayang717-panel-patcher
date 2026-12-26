package com.huayang.hudcontrol;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * 实时 HUD 状态指示条：一排状态胶囊，逐项显示「副屏 / 画布 / 导航 / 服务」。
 *
 * <p>每项由一枚状态圆点 + 名称 + 当前值组成，圆点颜色随状态量级变化：
 * 灰=未就绪、青=进行中、绿=就绪、橙=告警。控件只负责呈现，
 * 状态由控制页的刷新节拍写入（见 {@code HudControlActivity#updateLiveStatus}）。
 *
 * <p>不引用任何资源 ID，配色与形状取自 {@link HudTheme}；四等分排列，
 * 窄屏与超宽车机屏均能自适应。
 */
public final class HudStatusBar extends LinearLayout {

    /** 状态量级：未就绪。 */
    public static final int LV_IDLE = 0;
    /** 状态量级：进行中 / 信息。 */
    public static final int LV_INFO = 1;
    /** 状态量级：就绪 / 正常。 */
    public static final int LV_OK = 2;
    /** 状态量级：告警 / 缺失。 */
    public static final int LV_WARN = 3;

    private static final int COLS = 4;
    private static final int DOT_IDLE = 0xFF5A6B80;
    private static final int DOT_WARN = 0xFFE8A33D;

    private final View[] dots = new View[COLS];
    private final TextView[] names = new TextView[COLS];
    private final TextView[] values = new TextView[COLS];
    private final int[] levels = new int[COLS];

    public HudStatusBar(Context c) {
        super(c);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setBackground(HudTheme.round(c, HudTheme.BG_RAISED, 26f));
        int pad = dp(c, 9);
        setPadding(pad, pad, pad, pad);
        for (int i = 0; i < COLS; i++) {
            addView(buildChip(c, i), new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            levels[i] = LV_IDLE;
            dots[i].setBackground(dotDrawable(LV_IDLE));
        }
    }

    private View buildChip(Context c, int i) {
        LinearLayout chip = new LinearLayout(c);
        chip.setOrientation(HORIZONTAL);
        chip.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(c);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(c, 9), dp(c, 9));
        dlp.rightMargin = dp(c, 7);
        chip.addView(dot, dlp);

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(VERTICAL);

        TextView name = new TextView(c);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9);
        name.setTextColor(HudTheme.TEXT_SUB);
        name.setSingleLine(true);
        texts.addView(name);

        TextView value = new TextView(c);
        value.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        value.setTextColor(HudTheme.TEXT_MAIN);
        value.setSingleLine(true);
        value.setTypeface(value.getTypeface(), android.graphics.Typeface.BOLD);
        texts.addView(value);

        chip.addView(texts);
        dots[i] = dot;
        names[i] = name;
        values[i] = value;
        return chip;
    }

    /**
     * 写入某一项状态。
     *
     * @param i     下标 0~3
     * @param name  项目名（如「画布」）
     * @param value 当前值（如「投屏中」）
     * @param level 状态量级，见 LV_*
     */
    public void setState(int i, String name, String value, int level) {
        if (i < 0 || i >= COLS) {
            return;
        }
        if (!name.equals(names[i].getText().toString())) {
            names[i].setText(name);
        }
        String v = value == null ? "" : value;
        if (!v.contentEquals(values[i].getText())) {
            values[i].setText(v);
        }
        if (level != levels[i]) {
            dots[i].setBackground(dotDrawable(level));
            levels[i] = level;
        }
    }

    private GradientDrawable dotDrawable(int level) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(colorOf(level));
        return g;
    }

    private static int colorOf(int level) {
        switch (level) {
            case LV_OK:
                return HudTheme.GREEN;
            case LV_INFO:
                return HudTheme.ACCENT;
            case LV_WARN:
                return DOT_WARN;
            default:
                return DOT_IDLE;
        }
    }

    private static int dp(Context c, int v) {
        float d = c.getResources().getDisplayMetrics().density;
        return Math.round(v * d);
    }
}
