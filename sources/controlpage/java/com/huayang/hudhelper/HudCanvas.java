package com.huayang.hudhelper;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

import com.huayang.hudcontrol.HudProtocol;

/**
 * 副屏 HUD 画布 —— 480×240 悬浮条的实际绘制实现。
 *
 * <p>由 {@link HudService} 挂到目标屏（副屏或主屏预览）上，绘制内容来自
 * {@link Model} 解析出的当前帧状态；每个元素画不画，取决于 {@link Cfg} 里
 * 对应的内容开关 {@code w_<id>_on}：
 * <pre>
 *   W_TURN      转向箭头（几何绘制，不依赖字体与图标资源）
 *   W_ROAD      当前 / 下一条路名
 *   W_LANE      车道条（按 EXTRA_DRIVE_WAY 逐位渲染）
 *   W_LIGHT     红绿灯读秒
 *   W_CAMERA    电子眼距离与限速
 *   W_OVERSPEED 限速圆牌
 *   W_TRIP      剩余距离与剩余时间
 *   W_TMC       路况段横条
 * </pre>
 *
 * <p>未收到导航数据时显示待机提示，并在底栏回显画布状态，便于在没有副屏的
 * 设备上确认画布是否真的上了屏。全部元素为纯 Canvas 绘制，不需要 navres 图标
 * 与字体资源，也不依赖系统 HUD 补丁。
 */
public class HudCanvas extends View {

    private static final int W = 480;
    private static final int H = 240;

    private final Paint bg = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shape = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);

    public HudCanvas(Context ctx) {
        super(ctx);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        text.setTypeface(Typeface.DEFAULT_BOLD);
        text.setColor(Color.WHITE);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        setMeasuredDimension(W, H);
    }

    @Override
    protected void onDraw(Canvas c) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            w = W;
            h = H;
        }

        bg.setStyle(Paint.Style.FILL);
        bg.setColor(Color.argb(0xD8, 0x08, 0x0C, 0x12));
        c.drawRoundRect(new RectF(1, 1, w - 1, h - 1), 14, 14, bg);

        if (!Model.navigating) {
            drawStandby(c, w, h);
            drawFooter(c, w, h);
            return;
        }

        if (on(HudProtocol.W_TURN, false)) {
            drawArrow(c, 76, 72, 62, Model.turnIcon);
        }
        if (on(HudProtocol.W_ROAD, true)) {
            drawRoads(c);
        }
        if (on(HudProtocol.W_OVERSPEED, false) && Model.limitedSpeed > 0) {
            drawLimit(c, 432, 58, 34, Model.limitedSpeed);
        }
        if (on(HudProtocol.W_TMC, false)) {
            drawTmc(c, w);
        }
        if (on(HudProtocol.W_LIGHT, true) && Model.lightCountdown >= 0) {
            drawLight(c, 432, 128, Model.lightCountdown);
        }
        if (on(HudProtocol.W_LANE, true)) {
            drawLanes(c, 20, 150, w - 40, 44, Model.driveWay);
        }
        if (on(HudProtocol.W_CAMERA, false) && Model.cameraDist >= 0) {
            drawCamera(c);
        }
        if (on(HudProtocol.W_TRIP, true)) {
            drawTrip(c, w);
        }
        drawFooter(c, w, h);
    }

    /* ==================== 各元素 ==================== */

    /** 待机提示：没导航数据时也要能看出画布已经上屏。 */
    private void drawStandby(Canvas c, int w, int h) {
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(24);
        text.setColor(Color.argb(0xDD, 0x8F, 0xC9, 0xFF));
        c.drawText("HUD 画布已挂载，等待导航数据", w / 2f, h / 2f - 6, text);
        text.setTextSize(16);
        text.setColor(Color.argb(0x99, 0xC8, 0xD4, 0xE0));
        c.drawText("内容开关与目标屏可在控制页调整", w / 2f, h / 2f + 22, text);
        text.setColor(Color.WHITE);
    }

    /** 转向箭头：几何绘制，按 NEW_ICON 编码旋转。 */
    private void drawArrow(Canvas c, float cx, float cy, float size, int icon) {
        c.save();
        c.translate(cx, cy);
        c.rotate(angleOf(icon));
        shape.setStyle(Paint.Style.STROKE);
        shape.setStrokeWidth(size * 0.16f);
        shape.setStrokeCap(Paint.Cap.ROUND);
        shape.setColor(Color.WHITE);

        Path path = new Path();
        path.moveTo(0, size * 0.52f);
        path.lineTo(0, -size * 0.06f);
        c.drawPath(path, shape);

        path.reset();
        path.moveTo(-size * 0.30f, -size * 0.02f);
        path.lineTo(0, -size * 0.46f);
        path.lineTo(size * 0.30f, -size * 0.02f);
        c.drawPath(path, shape);
        c.restore();
    }

    /**
     * NEW_ICON 到箭头朝向的近似映射；仅用于本预览画布，
     * 真实图标资源在助手 navres 内，这里不依赖它。
     */
    private static float angleOf(int icon) {
        switch (icon) {
            case 1:
                return -45f;    // 左前
            case 2:
                return -90f;    // 左转
            case 3:
                return -135f;   // 左后
            case 4:
                return 45f;     // 右前
            case 5:
                return 90f;     // 右转
            case 6:
                return 135f;    // 右后
            case 8:
                return 180f;    // 掉头
            case 7:
            case 19:
            default:
                return 0f;      // 直行
        }
    }

    /** 当前 / 下一条路名。 */
    private void drawRoads(Canvas c) {
        text.setTextAlign(Paint.Align.LEFT);
        String cur = Model.curRoad;
        if (cur != null && !cur.isEmpty()) {
            text.setTextSize(34);
            text.setColor(Color.WHITE);
            c.drawText(ellipsis(cur, 8), 148, 76, text);
        }
        String next = Model.nextRoad;
        if (next != null && !next.isEmpty()) {
            text.setTextSize(24);
            text.setColor(Color.argb(0xCC, 0xA8, 0xC8, 0xF0));
            c.drawText("下一路口：" + ellipsis(next, 9), 148, 112, text);
        }
        text.setColor(Color.WHITE);
    }

    /** 限速圆牌。 */
    private void drawLimit(Canvas c, float cx, float cy, float r, int v) {
        shape.setStyle(Paint.Style.FILL);
        shape.setColor(Color.WHITE);
        c.drawCircle(cx, cy, r, shape);
        shape.setStyle(Paint.Style.STROKE);
        shape.setStrokeWidth(r * 0.18f);
        shape.setColor(Color.argb(0xFF, 0xE5, 0x39, 0x35));
        c.drawCircle(cx, cy, r, shape);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(r * 0.95f);
        text.setColor(Color.argb(0xFF, 0x14, 0x14, 0x14));
        c.drawText(String.valueOf(v), cx, cy + r * 0.34f, text);
        text.setColor(Color.WHITE);
    }

    /** 红绿灯读秒。 */
    private void drawLight(Canvas c, float cx, float cy, int sec) {
        shape.setStyle(Paint.Style.STROKE);
        shape.setStrokeWidth(6f);
        shape.setColor(Color.argb(0xFF, 0xE5, 0x39, 0x35));
        c.drawCircle(cx, cy, 20, shape);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(26);
        text.setColor(Color.argb(0xFF, 0xFF, 0xD1, 0x54));
        c.drawText(String.valueOf(sec), cx, cy + 10, text);
        text.setColor(Color.WHITE);
    }

    /**
     * 车道条：逐位渲染。
     * '0' 或空格 = 未点亮；'1' = 普通点亮；'2' = 推荐车道（高亮着色）。
     */
    private void drawLanes(Canvas c, float x, float y, float totalW, float hgt, String dw) {
        if (dw == null || dw.isEmpty()) {
            return;
        }
        int n = Math.min(dw.length(), 8);
        float gap = 6f;
        float bw = Math.min(52f, (totalW - (n - 1) * gap) / n);
        for (int i = 0; i < n; i++) {
            char ch = dw.charAt(i);
            boolean lit = ch != '0' && ch != ' ';
            boolean rec = ch == '2';
            RectF r = new RectF(x + i * (bw + gap), y, x + i * (bw + gap) + bw, y + hgt);
            shape.setStyle(Paint.Style.FILL);
            if (rec) {
                shape.setColor(Color.argb(0xFF, 0x1E, 0xB9, 0x8A));
            } else if (lit) {
                shape.setColor(Color.argb(0xFF, 0x2E, 0x7D, 0xFF));
            } else {
                shape.setColor(Color.argb(0x55, 0x8A, 0x96, 0xA4));
            }
            c.drawRoundRect(r, 6, 6, shape);
            if (lit) {
                drawArrow(c, r.centerX(), r.centerY(), 26, 7);
            }
        }
    }

    /** 电子眼：距离 + 限速。 */
    private void drawCamera(Canvas c) {
        text.setTextAlign(Paint.Align.LEFT);
        text.setTextSize(20);
        text.setColor(Color.argb(0xFF, 0xFF, 0xB0, 0x3A));
        String s = "电子眼 " + distance(Model.cameraDist);
        if (Model.cameraSpeed > 0) {
            s += "  限" + Model.cameraSpeed;
        }
        c.drawText(s, 20, 196, text);
        text.setColor(Color.WHITE);
    }

    /** 剩余距离与剩余时间。 */
    private void drawTrip(Canvas c, int w) {
        String s = "";
        if (Model.remainDis >= 0) {
            s = "剩余 " + distance(Model.remainDis);
        }
        if (Model.remainTime >= 0) {
            s += (s.isEmpty() ? "" : "  ") + Model.remainTime + " 分钟";
        }
        if (s.isEmpty()) {
            return;
        }
        text.setTextAlign(Paint.Align.RIGHT);
        text.setTextSize(20);
        text.setColor(Color.argb(0xDD, 0xC8, 0xE0, 0xFF));
        c.drawText(s, w - 20, 196, text);
        text.setColor(Color.WHITE);
    }

    /** 路况段横条：按串长度画一条彩色条，仅示意当前有路况数据。 */
    private void drawTmc(Canvas c, int w) {
        if (Model.tmcSegment == null || Model.tmcSegment.isEmpty()) {
            return;
        }
        int segs = Math.min(Model.tmcSegment.length(), 12);
        float totalW = w - 300;
        float segW = totalW / Math.max(segs, 1);
        for (int i = 0; i < segs; i++) {
            char ch = Model.tmcSegment.charAt(i);
            int col;
            if (ch == '0' || ch == ' ') {
                col = Color.argb(0x66, 0x8A, 0x96, 0xA4);   // 畅通
            } else if (ch == '2') {
                col = Color.argb(0xFF, 0xE5, 0x39, 0x35);   // 拥堵
            } else {
                col = Color.argb(0xFF, 0xFF, 0xB3, 0x00);   // 缓行
            }
            shape.setStyle(Paint.Style.FILL);
            shape.setColor(col);
            c.drawRect(148 + i * segW, 126, 148 + (i + 1) * segW - 2, 136, shape);
        }
    }

    /** 底栏：画布尺寸与实时状态，便于自检。 */
    private void drawFooter(Canvas c, int w, int h) {
        text.setTextAlign(Paint.Align.CENTER);
        text.setTextSize(13);
        text.setColor(Color.argb(0x88, 0x9F, 0xB4, 0xC8));
        c.drawText("华阳 HUD " + w + "×" + h + "  |  " + HudService.status, w / 2f, h - 8, text);
        text.setColor(Color.WHITE);
    }

    /* ==================== 工具 ==================== */

    /** 读内容开关，键名取协议常量。 */
    private boolean on(String widgetId, boolean def) {
        return Cfg.b(HudProtocol.widgetOnKey(widgetId), def);
    }

    /** 距离格式化：<1000 米用米，否则用公里。 */
    private static String distance(int meters) {
        if (meters < 1000) {
            return meters + " 米";
        }
        return String.format(java.util.Locale.US, "%.1f 公里", meters / 1000.0);
    }

    /** 超长文本截断，避免画出边界。 */
    private static String ellipsis(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max) + "…";
    }
}
