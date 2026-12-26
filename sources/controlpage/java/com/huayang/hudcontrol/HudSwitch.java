package com.huayang.hudcontrol;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.CompoundButton;

import java.util.ArrayList;
import java.util.List;

/**
 * 自绘开关：不依赖系统 Switch 的主题资源。
 *
 * <p>原生 {@link android.widget.Switch} 注入高德宿主后，会被宿主裁剪过的主题
 * 解析成异常样式（实测在该平板上 thumb 画成圆圈叉号、track 丢失、右侧挤着
 * "关闭/打开"小字）。本控件只用 Canvas 画圆角轨道 + 圆形滑块，配色取自
 * {@link HudTheme}，在任何宿主主题下外观一致。
 *
 * <p>对外保持与 CompoundButton 接近的最小契约：{@link #setChecked(boolean)}、
 * {@link #isChecked()}、{@link #setOnCheckedChangeListener}，且 setChecked
 * 由代码回填时同样回调监听；调用方沿用原有的 binding 抑制逻辑即可。
 */
public final class HudSwitch extends View {

    /** 控件逻辑宽高（dp），onMeasure 用。 */
    private static final int W_DP = 52;
    private static final int H_DP = 30;

    /* 关态轨道/滑块与开态轨道色，与 HudTheme 调色板保持一致 */
    private static final int COLOR_TRACK_OFF = 0xFF39404E;
    private static final int COLOR_THUMB_OFF = 0xFF79839A;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final List<CompoundButton.OnCheckedChangeListener> listeners =
            new ArrayList<CompoundButton.OnCheckedChangeListener>();

    private boolean checked;
    /** 滑块位置 0..1，跟随 checked 做动画，避免硬切。 */
    private float fraction;
    private ValueAnimator animator;
    private boolean pressed;

    public HudSwitch(Context ctx) {
        super(ctx);
        setClickable(true);
        setFocusable(true);
        setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View v) {
                toggle();
            }
        });
        fraction = 0f;
    }

    public void setOnCheckedChangeListener(CompoundButton.OnCheckedChangeListener l) {
        listeners.clear();
        if (l != null) {
            listeners.add(l);
        }
    }

    public boolean isChecked() {
        return checked;
    }

    /** 代码回填（读偏好回显）也走这里；值变化时才回调监听。 */
    public void setChecked(boolean value) {
        if (value == checked) {
            if (fraction != (value ? 1f : 0f)) {
                animateTo(value);
            }
            return;
        }
        checked = value;
        animateTo(value);
        for (CompoundButton.OnCheckedChangeListener l : listeners) {
            l.onCheckedChanged(null, checked);
        }
        invalidate();
    }

    private void toggle() {
        setChecked(!checked);
    }

    private void animateTo(boolean value) {
        if (animator != null) {
            animator.cancel();
        }
        final float target = value ? 1f : 0f;
        if (getVisibility() != VISIBLE || getWidth() == 0) {
            fraction = target;
            return;
        }
        animator = ValueAnimator.ofFloat(fraction, target);
        animator.setDuration(160L);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator a) {
                fraction = (Float) a.getAnimatedValue();
                invalidate();
            }
        });
        animator.start();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        setMeasuredDimension(HudTheme.dp(getContext(), W_DP),
                HudTheme.dp(getContext(), H_DP));
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        boolean now = isPressed() || isFocused();
        if (now != pressed) {
            pressed = now;
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float pad = Math.max(2f, h * 0.08f);
        float radius = (h - pad * 2f) / 2f;

        // 轨道颜色在关(灰)与开(蓝)之间随 fraction 过渡
        int track = blend(COLOR_TRACK_OFF, HudTheme.ACCENT, fraction);
        trackPaint.setColor(track);
        RectF trackRect = new RectF(pad, pad, w - pad, h - pad);
        canvas.drawRoundRect(trackRect, radius, radius, trackPaint);

        // 滑块：直径约为轨道内高；在左(关)右(开)之间移动
        float thumbR = radius - Math.max(1.5f, h * 0.06f);
        float travelMin = pad + radius;
        float travelMax = w - pad - radius;
        float cx = travelMin + (travelMax - travelMin) * fraction;
        float cy = h / 2f;
        thumbPaint.setColor(checked ? 0xFFFFFFFF : COLOR_THUMB_OFF);
        // 按压时略放大，给触感反馈
        float scale = pressed ? 1.08f : 1f;
        canvas.drawCircle(cx, cy, thumbR * scale, thumbPaint);
    }

    /** 两色按比例混合。 */
    private static int blend(int from, int to, float t) {
        if (t <= 0f) {
            return from;
        }
        if (t >= 1f) {
            return to;
        }
        int a = (int) (((to >>> 24) - (from >>> 24)) * t + (from >>> 24));
        int r = (int) (((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * t + (from >> 16 & 0xFF));
        int g = (int) (((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * t + (from >> 8 & 0xFF));
        int b = (int) (((to & 0xFF) - (from & 0xFF)) * t + (from & 0xFF));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}
