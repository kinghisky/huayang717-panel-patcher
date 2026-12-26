package com.huayang.hudhelper;

import android.content.Context;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.List;

import com.huayang.hudcontrol.AmapFrameReceiver;
import com.huayang.hudcontrol.ControlLog;
import com.huayang.hudcontrol.HudProtocol;

/**
 * 副屏画布服务 —— 真实实现（原骨架已填充）。
 *
 * <p>与 {@link HudBridge} 的反射契约保持骨架期口径不变（全部 static，包级可见即可）：
 * <pre>
 *   static boolean setRunning(Context, boolean)   // HudBridge.start / stop
 *   static boolean reattach()                     // HudBridge.reattach
 *   static boolean relayout()                     // Cfg.put 写入画布相关键后调用
 *   static String  status                         // HudBridge.status() 读该静态字段
 *   static HudService inst                        // HudBridge.canvasAttached() 读该静态字段
 *   View           view                           // 实例字段，canvasAttached() 再读它
 * </pre>
 *
 * <p>定位目标屏：按 {@link Cfg} 的 disp_id 取值——
 * {@code -1} 按唯一标识 {@code local:2} 自动查找副屏，并跳过会被镜像铺在主屏上的
 * 虚拟屏 / 投屏屏；找不到可用副屏时落到主屏一角叠加；
 * {@code -2} 直接在主屏一角叠加，画布只占 480×240，其他画面继续显示；
 * {@code >=0} 取该 displayId。命中后用该屏的 WindowManager 挂一层 480×240 悬浮画布，
 * 偏移取 canvas_x / canvas_y。画布不抢焦点、不接收触摸，因此不影响主界面操作。
 *
 * <p>状态口径与真实一致，不伪造：挂载成功为「投屏中（屏N）」或「投屏中（主屏预览）」，
 * 摘除为「已关闭」，找不到屏为「未找到副屏」，权限不足为「挂载失败：需悬浮窗权限」。
 * 副屏悬浮窗靠 appops 授予，属应用层，不涉及系统分区改动。
 */
public final class HudService {

    private static final String TAG = "HudService";

    /** 画布尺寸：副屏 HUD 条。 */
    private static final int CANVAS_W = 480;
    private static final int CANVAS_H = 240;

    /** disp_id 取该值表示在主屏做预览（无副屏时用于自检）。 */
    public static final int DISPLAY_PREVIEW_MAIN = HudProtocol.DISPLAY_PREVIEW_MAIN;

    /** disp_id 取该值表示按唯一标识 local:2 自动查找副屏。 */
    public static final int DISPLAY_AUTO = HudProtocol.DISPLAY_AUTO;

    /** 状态文案，HudBridge.status() 与 HudCanvas 绘制线程跨线程读取。 */
    static volatile String status = "未启动";

    /** 本次挂载是否因找不到可用副屏而落到主屏一角叠加。 */
    private static volatile boolean fellBackToMain;

    /** 服务实例，HudBridge.canvasAttached() 以反射读该静态字段。 */
    static volatile HudService inst;

    /** 副屏画布视图；canvasAttached() 读该实例字段判断是否已挂载。 */
    volatile View view;

    /* ---- 实例态：挂载成功后才有值 ---- */
    private Context appCtx;
    private Display display;
    private volatile WindowManager wm;
    private volatile WindowManager.LayoutParams lp;
    private HudCanvas canvas;
    private Runnable repaint;

    private HudService() {
    }

    /** 启停副屏画布（HudBridge.start / stop 的目标方法）。 */
    static boolean setRunning(Context ctx, boolean on) {
        if (ctx == null) {
            ControlLog.e(TAG, "setRunning：Context 为空");
            return false;
        }
        Cfg.init(ctx);
        if (!on) {
            return stop();
        }
        return start(ctx.getApplicationContext());
    }

    private static boolean start(Context app) {
        if (app == null) {
            return false;
        }
        // 原子切换：先找到目标屏并挂上新画布，成功后才摘旧画布；
        // 副屏暂拔 / addView 失败时保留原画布，避免「先摘后挂」导致 HUD 永久消失。
        final HudService old = inst;

        Display d = findDisplay(app);
        if (d == null) {
            fail("未找到副屏", old, "未找到可用副屏；当前显示设备：" + describeDisplays(app)
                    + "；可把 disp_id 设为 " + DISPLAY_PREVIEW_MAIN + " 在主屏预览");
            return false;
        }

        WindowManager wm;
        try {
            wm = wmOf(app, d);
        } catch (Throwable t) {
            fail("窗口服务不可用", old, "取 WindowManager 失败：" + t);
            return false;
        }
        if (wm == null) {
            fail("窗口服务不可用", old, "WindowManager 为空");
            return false;
        }

        HudCanvas canvas = new HudCanvas(app);
        WindowManager.LayoutParams lp = buildLp();
        try {
            wm.addView(canvas, lp);
        } catch (Throwable t) {
            String msg = String.valueOf(t);
            boolean perm = msg.contains("permission") || msg.contains("Permission")
                    || msg.contains("SYSTEM_ALERT_WINDOW");
            fail(perm ? "挂载失败：需悬浮窗权限" : "挂载失败", old, "挂载画布失败：" + t);
            return false;
        }

        HudService svc = new HudService();
        svc.appCtx = app;
        svc.display = d;
        svc.wm = wm;
        svc.lp = lp;
        svc.canvas = canvas;
        svc.repaint = new Runnable() {
            public void run() {
                canvas.postInvalidateOnAnimation();
            }
        };
        svc.view = canvas;

        inst = svc;
        Model.listen(svc.repaint);
        // 画布挂着期间持续收帧：注册全局收帧器（幂等），高德导航帧一到即刷新画布
        AmapFrameReceiver.attach(svc.appCtx);
        status = (d.getDisplayId() == Display.DEFAULT_DISPLAY)
                ? (fellBackToMain ? "未找到副屏 · 主屏一角叠加" : "投屏中（主屏预览）")
                : ("投屏中（屏" + d.getDisplayId() + "）");
        canvas.postInvalidateOnAnimation();
        ControlLog.w(TAG, "画布已挂载 " + CANVAS_W + "×" + CANVAS_H
                + " @" + lp.x + "," + lp.y
                + " 屏=" + d.getDisplayId() + "/" + d.getName() + " " + status);
        if (old != null) {
            detach(old);
        }
        return true;
    }

    /** 挂载失败时记录原因；若旧画布仍在，保留原状态文案以免误导。 */
    private static void fail(String st, HudService keep, String msg) {
        ControlLog.e(TAG, msg);
        if (keep == null) {
            status = st;
        }
    }

    private static boolean stop() {
        HudService s = inst;
        inst = null;
        if (s == null) {
            status = "已关闭";
            return true;
        }
        detach(s);
        status = "已关闭";
        ControlLog.w(TAG, "画布已摘除");
        return true;
    }

    private static void detach(HudService s) {
        if (s.repaint != null) {
            Model.unlisten(s.repaint);
        }
        try {
            if (s.wm != null && s.view != null) {
                s.wm.removeView(s.view);
            }
        } catch (Throwable t) {
            ControlLog.e(TAG, "摘除画布失败：" + t);
        }
        s.view = null;
        s.canvas = null;
        s.repaint = null;
    }

    /** 副屏插拔或分辨率变化后重新挂载（HudBridge.reattach 的目标方法）。 */
    static boolean reattach() {
        HudService s = inst;
        if (s == null || s.appCtx == null) {
            ControlLog.w(TAG, "reattach：画布未挂载，忽略");
            return false;
        }
        int oldId = s.display == null ? -99 : s.display.getDisplayId();
        boolean ok = start(s.appCtx);
        int newId = (inst == null || inst.display == null) ? -99 : inst.display.getDisplayId();
        ControlLog.w(TAG, "reattach：屏 " + oldId + " -> " + newId + "，结果=" + ok);
        return ok;
    }

    /** 画布位置或目标屏变更后重排；由 {@link Cfg#put} 写入相关键时调用。 */
    static boolean relayout() {
        HudService s = inst;
        if (s == null) {
            return false;
        }
        return s.applyLayout();
    }

    /**
     * 控制页在前台时临时隐藏画布：仅隐藏挂在主屏（预览 / overlay）上的画布，
     * 避免它悬浮在控制面板上遮挡开关；挂在真副屏上的画布不动（不挡主界面）。
     * 退出控制页时调 {@link #setHiddenByControl(boolean) setHiddenByControl(false)} 恢复。
     */
    static void setHiddenByControl(boolean hidden) {
        final HudService s = inst;
        if (s == null || s.view == null || s.display == null) {
            return;
        }
        if (s.display.getDisplayId() != Display.DEFAULT_DISPLAY) {
            return;
        }
        final int vis = hidden ? View.GONE : View.VISIBLE;
        if (s.view.getVisibility() == vis) {
            return;
        }
        Runnable r = new Runnable() {
            @Override
            public void run() {
                try {
                    if (s.view != null) {
                        s.view.setVisibility(vis);
                    }
                } catch (Throwable t) {
                    ControlLog.e(TAG, "控制页临时显隐画布失败：" + t);
                }
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            r.run();
        } else {
            new Handler(Looper.getMainLooper()).post(r);
        }
    }

    private boolean applyLayout() {
        final WindowManager w = wm;
        final View v = view;
        final WindowManager.LayoutParams p = lp;
        if (w == null || v == null || p == null) {
            return false;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            // updateViewLayout 必须在创建视图的主线程执行，否则异常被吞导致重排静默失败
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    applyLayoutOnMain(w, v, p);
                }
            });
            return true;
        }
        return applyLayoutOnMain(w, v, p);
    }

    private static boolean applyLayoutOnMain(WindowManager w, View v, WindowManager.LayoutParams p) {
        try {
            p.x = Cfg.i(HudProtocol.CK_CANVAS_X, 0);
            p.y = Cfg.i(HudProtocol.CK_CANVAS_Y, 0);
            w.updateViewLayout(v, p);
            ControlLog.w(TAG, "画布重排 @" + p.x + "," + p.y);
            return true;
        } catch (Throwable t) {
            ControlLog.e(TAG, "重排失败：" + t);
            return false;
        }
    }

    /* ==================== 显示设备定位 ==================== */

    private static Display findDisplay(Context ctx) {
        fellBackToMain = false;
        DisplayManager dm = (DisplayManager) ctx.getSystemService(Context.DISPLAY_SERVICE);
        if (dm == null) {
            ControlLog.e(TAG, "无 DisplayManager");
            return null;
        }
        int want = Cfg.i(HudProtocol.CK_DISPLAY, DISPLAY_AUTO);
        Display[] all = dm.getDisplays();
        if (want == DISPLAY_PREVIEW_MAIN) {
            // 显式「主屏一角叠加」：画布只占 480×240，桌面与其他画面继续显示。
            return dm.getDisplay(Display.DEFAULT_DISPLAY);
        }
        if (want >= 0) {
            for (Display d : all) {
                if (d.getDisplayId() == want) {
                    return d;
                }
            }
            return null;
        }
        // -1 自动：候选取「可作副屏」的屏，全程跳过会被镜像铺在主屏上的虚拟屏 / 投屏屏，
        // 避免把画布挂到这类屏上后，用户看到「整块屏只剩一角有画面」。
        List<Display> cands = sideCandidates(dm, all);
        if (!cands.isEmpty()) {
            String uid = HudProtocol.DISPLAY_UID;
            if (uid != null) {
                for (Display d : cands) {
                    if (uid.equals(d.getName())) {
                        return d;                      // 唯一标识精确命中
                    }
                }
                for (Display d : cands) {
                    if (d.getName() != null && d.getName().contains(uid)) {
                        return d;                      // 名字包含唯一标识
                    }
                }
            }
            return cands.get(0);                       // 首个可用副屏
        }
        // 没有任何可用副屏：退到主屏一角叠加，画布只占 480×240，其他画面继续显示。
        fellBackToMain = true;
        ControlLog.w(TAG, "未找到可用副屏，改为在主屏一角叠加；当前显示设备："
                + describeDisplays(ctx));
        return dm.getDisplay(Display.DEFAULT_DISPLAY);
    }

    /**
     * 收集可作副屏的候选显示设备：先取系统标记为「可作演示屏」的那批
     * （{@code DISPLAY_CATEGORY_PRESENTATION}，镜像型虚拟屏不会出现在其中），
     * 再补上其余非主屏且非镜像型的屏。同一 displayId 只保留一次。
     */
    private static List<Display> sideCandidates(DisplayManager dm, Display[] all) {
        List<Display> out = new ArrayList<Display>();
        try {
            Display[] pres = dm.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION);
            if (pres != null) {
                for (Display d : pres) {
                    addCandidate(out, d);
                }
            }
        } catch (Throwable t) {
            ControlLog.w(TAG, "枚举演示屏失败：" + t);
        }
        if (all != null) {
            for (Display d : all) {
                addCandidate(out, d);
            }
        }
        return out;
    }

    private static void addCandidate(List<Display> out, Display d) {
        if (!isSideCandidate(d)) {
            return;
        }
        for (Display s : out) {
            if (s.getDisplayId() == d.getDisplayId()) {
                return;
            }
        }
        out.add(d);
    }

    /** 可作副屏：非主屏，且不是会被镜像铺在主屏上的虚拟 / 投屏屏。 */
    private static boolean isSideCandidate(Display d) {
        return d != null
                && d.getDisplayId() != Display.DEFAULT_DISPLAY
                && !isMirrorLike(d);
    }

    /**
     * 是否为「镜像型」显示设备：类型 3 / 4 / 5 依次是 Wi-Fi 投屏 / 覆盖显示 / 虚拟屏。
     * 这类屏在物理屏上是以一块窗口的形式镜像呈现的，把 480×240 画布挂上去，用户会以为
     * 「整个屏只剩一角有画面」，故一律不作副屏候选。
     *
     * <p>{@code Display.getType()} 在 SDK 中为 @hide，此处用反射读取；个别 ROM 上取不到时
     * 返回 -1，按「不是镜像屏」处理，不影响正常副屏的选取。
     */
    private static boolean isMirrorLike(Display d) {
        int type = typeOf(d);
        return type == 3 || type == 4 || type == 5;
    }

    private static int typeOf(Display d) {
        if (d == null) {
            return -1;
        }
        try {
            java.lang.reflect.Method m = Display.class.getMethod("getType");
            Object v = m.invoke(d);
            if (v instanceof Integer) {
                return ((Integer) v).intValue();
            }
        } catch (Throwable ignored) {
            // @hide API 在个别 ROM 上不可达；取不到就不做类型过滤
        }
        return -1;
    }

    private static WindowManager wmOf(Context ctx, Display d) {
        if (d == null || d.getDisplayId() == Display.DEFAULT_DISPLAY) {
            return (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
        }
        Context dc = ctx.createDisplayContext(d);
        return (WindowManager) dc.getSystemService(Context.WINDOW_SERVICE);
    }

    private static WindowManager.LayoutParams buildLp() {
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                CANVAS_W, CANVAS_H, type, flags, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = Cfg.i(HudProtocol.CK_CANVAS_X, 0);
        lp.y = Cfg.i(HudProtocol.CK_CANVAS_Y, 0);
        try {
            lp.setTitle("huayang-hud");
        } catch (Throwable ignored) {
            // setTitle 在个别 ROM 上不可用，忽略即可
        }
        return lp;
    }

    /** 枚举显示设备，供诊断日志与报告使用。 */
    @SuppressWarnings("deprecation")
    static String describeDisplays(Context ctx) {
        DisplayManager dm = (DisplayManager) ctx.getSystemService(Context.DISPLAY_SERVICE);
        if (dm == null) {
            return "(无 DisplayManager)";
        }
        StringBuilder sb = new StringBuilder();
        for (Display d : dm.getDisplays()) {
            if (sb.length() > 0) {
                sb.append("; ");
            }
            sb.append("id=").append(d.getDisplayId())
              .append(" name=").append(d.getName())
              .append(" ").append(d.getWidth()).append("x").append(d.getHeight())
              .append(" type=").append(typeOf(d));
        }
        return sb.length() == 0 ? "(无显示设备)" : sb.toString();
    }
}
