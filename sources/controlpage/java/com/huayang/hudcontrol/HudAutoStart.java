package com.huayang.hudcontrol;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;

import com.huayang.hudhelper.HudBridge;

/**
 * “打开高德即自动投屏”。
 *
 * 时机：不依赖高德自身发出的任何广播。装配一个随进程启动即被系统实例化的
 * ContentProvider（{@link HudAutoStartProvider}），进程一起来就取到 Application
 * 并注册界面生命周期监听；此后每当宿主（高德）界面回到前台，就自动开场副屏画布。
 * 全程免刷补丁、免 root，也不需要改高德自身的 dex。
 *
 * 不触发的三种情况：
 *   1) 该界面属于本插件自身（类名前缀 com.huayang.*，例如控制页）；
 *   2) 该界面不属于宿主包（只认 com.autonavi.amapauto）；
 *   3) 控制页里“打开高德即自动投屏”开关处于关（助手偏好 auto_start，缺省关）。
 *
 * 幂等：画布已挂载时直接返回，不重复 stop/start，避免副屏闪烁。
 */
public final class HudAutoStart {

    private static final String TAG = "AutoStart";

    /** 宿主包名（高德车机版）。只有它的界面到前台才自动投屏。 */
    public static final String HOST_PKG = "com.autonavi.amapauto";
    /** 本插件自身的类名前缀；属于它的界面（如控制页）不触发自动投屏。 */
    public static final String SELF_PREFIX = "com.huayang.";

    /** 是否已安装监听；进程内只装一次。 */
    private static volatile boolean installed;

    private HudAutoStart() {
    }

    /**
     * 幂等安装界面监听。由 {@link HudAutoStartProvider#onCreate()} 调用，
     * 也可由控制页显式调用（例如排查时想确认监听是否已挂上）。
     */
    public static void install(Context ctx) {
        if (installed || ctx == null) {
            return;
        }
        Context appCtx = ctx.getApplicationContext();
        if (!(appCtx instanceof Application)) {
            ControlLog.w(TAG, "上下文不是 Application，跳过自动投屏安装");
            return;
        }
        synchronized (HudAutoStart.class) {
            if (installed) {
                return;
            }
            try {
                ((Application) appCtx).registerActivityLifecycleCallbacks(new Watcher(appCtx));
                installed = true;
                ControlLog.i(TAG, "已安装：打开高德即自动投屏（宿主 " + HOST_PKG + "）");
            } catch (Throwable t) {
                ControlLog.w(TAG, "安装自动投屏失败：" + t);
            }
        }
    }

    /** 是否已安装（供状态显示与诊断）。 */
    public static boolean installed() {
        return installed;
    }

    /** 判断某个界面到前台时是否应当自动投屏。 */
    static boolean shouldAutoStart(Context app, Activity activity) {
        if (activity == null) {
            return false;
        }
        if (activity.getClass().getName().startsWith(SELF_PREFIX)) {
            return false;                          // 本插件界面（控制页等）不触发
        }
        if (!HOST_PKG.equals(activity.getPackageName())) {
            return false;                          // 只认宿主包
        }
        return HudBridge.getAutoStart(app);        // 受“打开高德即自动投屏”开关控制
    }

    /**
     * 统一的「打开副屏」入口：写总开关 + 挂载画布，幂等；
     * 挂载失败时回滚总开关，避免 hud_on 为真却无画布，导致开机自启误判。
     * auto_start、auto_show 与控制页手动开场共用此处，杜绝多头逻辑。
     */
    public static boolean ensureCanvas(Context app, String reason) {
        if (app == null || HudBridge.canvasAttached()) {
            return HudBridge.canvasAttached();
        }
        boolean previous = HudBridge.getEnabled(app);
        boolean enabled = HudBridge.setEnabled(app, true);
        boolean ok = HudBridge.start(app);
        if (!ok) {
            boolean rolled = HudBridge.setEnabled(app, previous);
            ControlLog.w(TAG, reason + "：挂载画布失败，总开关已回滚=" + rolled
                    + "（写入 " + enabled + "）");
        } else {
            ControlLog.i(TAG, reason + "：画布已挂载（总开关 " + enabled + "）");
        }
        return ok;
    }

    /** 统一的「关闭副屏」入口：摘画布 + 关总开关。 */
    public static boolean stopCanvas(Context app, String reason) {
        if (app == null) {
            return false;
        }
        boolean stopped = HudBridge.stop(app);
        boolean enabled = HudBridge.setEnabled(app, false);
        ControlLog.i(TAG, reason + "：画布已收起=" + stopped + "（总开关=" + enabled + "）");
        return stopped;
    }

    /** 高德界面到前台时的自动开场；幂等，画布已在时直接返回。 */
    static void trigger(Context app) {
        ensureCanvas(app, "高德界面出现");
    }

    /** 界面生命周期监听：只处理“宿主界面到前台”，其余回调留空。 */
    private static final class Watcher implements Application.ActivityLifecycleCallbacks {

        private final Context app;

        Watcher(Context app) {
            this.app = app;
        }

        @Override
        public void onActivityResumed(Activity activity) {
            try {
                if (shouldAutoStart(app, activity)) {
                    trigger(app);
                }
            } catch (Throwable t) {
                ControlLog.w(TAG, "自动投屏处理异常：" + t);
            }
        }

        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        }

        @Override
        public void onActivityStarted(Activity activity) {
        }

        @Override
        public void onActivityPaused(Activity activity) {
        }

        @Override
        public void onActivityStopped(Activity activity) {
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
        }

        @Override
        public void onActivityDestroyed(Activity activity) {
        }
    }
}
