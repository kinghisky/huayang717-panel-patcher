package com.huayang.hudcontrol;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * 多屏显示设置面板中「HUD」页签的页面内容 —— 由华阳助手接管。
 *
 * <p>原先这一页是定制平台的 HUD 部署 / 参数页，与本助手的功能重叠且口径不一致，
 * 现改为本助手的入口页：给出说明并提供通往 {@link HudControlActivity}（助手控制页）
 * 的按钮。页签位置、面板其余页签与原有布局机制均保持不变。
 */
public final class PanelHudPage {

    private PanelHudPage() {
    }

    /** 构建面板「HUD」页签的页面视图；面板把它塞进自己的翻页容器。 */
    public static View build(final Context ctx) {
        int pad = HudTheme.dp(ctx, 18);

        LinearLayout page = new LinearLayout(ctx);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(HudTheme.BG_WINDOW);
        page.setPadding(pad, pad, pad, HudTheme.dp(ctx, 28));

        // 头部卡片：品牌眉标 + 标题 + 副标题
        LinearLayout hero = new LinearLayout(ctx);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(pad, pad, pad, pad);
        hero.setBackground(HudTheme.roundStroke(ctx, HudTheme.BG_CARD, 20f, HudTheme.DIVIDER));
        page.addView(hero, matchWrap());

        TextView eyebrow = new TextView(ctx);
        eyebrow.setText("HUAYANG  /  HUD ASSISTANT");
        eyebrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        eyebrow.setLetterSpacing(0.12f);
        eyebrow.setTextColor(HudTheme.ACCENT);
        hero.addView(eyebrow);

        TextView title = new TextView(ctx);
        title.setText("HUD 控制助手");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25);
        title.setTextColor(HudTheme.TEXT_MAIN);
        title.setTypeface(title.getTypeface(), Typeface.BOLD);
        title.setPadding(0, HudTheme.dp(ctx, 7), 0, 0);
        hero.addView(title);

        TextView sub = new TextView(ctx);
        sub.setText("多屏显示 · 导航联动 · 智能座舱");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        sub.setTextColor(HudTheme.TEXT_SUB);
        sub.setPadding(0, HudTheme.dp(ctx, 5), 0, 0);
        hero.addView(sub);

        // 说明卡：这一页由助手接管
        TextView hint = new TextView(ctx);
        hint.setText("本页已由华阳 HUD 助手接管。副屏启停、目标屏与坐标、"
                + "显示组件等全部集中在助手控制页，点下方按钮打开。");
        hint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        hint.setTextColor(HudTheme.TEXT_BODY);
        hint.setLineSpacing(HudTheme.dp(ctx, 4), 1.05f);
        hint.setPadding(pad, pad, pad, pad);
        hint.setBackground(HudTheme.round(ctx, HudTheme.BG_FIELD, 12f));
        LinearLayout.LayoutParams hlp = matchWrap();
        hlp.topMargin = HudTheme.dp(ctx, 16);
        page.addView(hint, hlp);

        // 主操作：打开助手控制页
        Button open = new Button(ctx);
        open.setText("打开 HUD 控制页");
        open.setAllCaps(false);
        open.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        open.setTextColor(HudTheme.TEXT_MAIN);
        open.setTypeface(open.getTypeface(), Typeface.BOLD);
        open.setBackground(HudTheme.buttonPrimary(ctx, HudTheme.ACCENT_DEEP));
        open.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openControl(ctx);
            }
        });
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, HudTheme.dp(ctx, 52));
        olp.topMargin = HudTheme.dp(ctx, 16);
        page.addView(open, olp);

        // 脚注
        TextView footer = new TextView(ctx);
        footer.setText("HUAYANG HUD  ·  SMART DISPLAY SYSTEM");
        footer.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        footer.setTextColor(HudTheme.TEXT_SUB);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, HudTheme.dp(ctx, 18), 0, HudTheme.dp(ctx, 4));
        page.addView(footer, matchWrap());

        ScrollView scroller = new ScrollView(ctx);
        scroller.setFillViewport(true);
        scroller.setClipToPadding(false);
        scroller.setBackgroundColor(HudTheme.BG_WINDOW);
        scroller.addView(page);
        return scroller;
    }

    /** 拉起助手控制页；控制页装在高德包内，以 NEW_TASK 方式从面板上下文启动。 */
    private static void openControl(Context ctx) {
        if (ctx == null) {
            return;
        }
        try {
            Intent i = new Intent(ctx, HudControlActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(i);
            ControlLog.i("Panel", "已从面板 HUD 页打开助手控制页");
        } catch (Throwable t) {
            ControlLog.e("Panel", "打开助手控制页失败：" + t);
        }
    }

    private static LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
}
