package com.huayang.hudcontrol;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;

import com.huayang.hudhelper.HudBridge;

/**
 * 全局高德帧接收器（导航数据同步的核心）。
 *
 * 职责（本模块唯一的 ACTION_AMAP 广播入口）：
 *   1) 收下高德发出的每一帧导航数据（动作 AUTONAVI_STANDARD_BROADCAST_SEND），
 *      原样透传给绘制管线（HudBridge.feedAmap -> Model.onAmap），画布挂着即刷新；
 *   2) 遇到导航状态帧时，仅当“导航开始自动出场”开关（auto_show，缺省关）为开，
 *      才按“开始 / 结束”边沿自动启停副屏画布；缺省下不介入，投屏只由控制页决定；
 *   3) 把导航态边沿通知给控制页（{@link NaviStateFeed}），后者不再单独注册广播。
 *
 * 注册方式（双通道，互为补充）：
 *   - 静态注册：写入 AndroidManifest.xml，随包常驻（同 UID 广播可直达）；
 *   - 动态注册：{@link #attach(Context)} 幂等注册一次，由 HudService 挂载画布、
 *     控制页 onResume、开机自启广播三处调用，保证在途帧不断。
 *
 * 线程约定：onReceive 在主线程执行；HudBridge.feedAmap / HudBridge.start 也都在
 * 主线程完成（写悬浮窗必须在主线程），与助手原本的调用线程一致，不额外开线程。
 */
public final class AmapFrameReceiver extends BroadcastReceiver {

    private static final String TAG = "Frame";

    /** 动态注册的单例实例；attach 幂等，避免重复注册。 */
    private static AmapFrameReceiver live;
    /** 导航态观察者（控制页生命周期内注册，进程内唯一）。 */
    private static volatile NaviStateFeed naviFeed;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        String action = intent.getAction();
        if (action != null && !HudProtocol.ACTION_AMAP.equals(action)) {
            return;
        }
        Context app = context.getApplicationContext();

        // 1) 任何帧都透传给绘制管线：画布挂着时立即刷新
        Bundle ex = intent.getExtras();
        boolean fed = ex != null && HudBridge.feedAmap(ex);
        int type = HudProtocol.intOf(ex, HudProtocol.KEY_TYPE, -1);

        // 2) 导航状态帧：按边沿通知导航态，仅在 auto_show 打开时自动启停画布
        if (type == HudProtocol.TYPE_NAVI_STATE) {
            int state = HudProtocol.intOf(ex, HudProtocol.F_NAVI_STATE, -1);
            if (state > 0) {
                boolean autoShow = HudBridge.getAutoShow(app);
                if (HudProtocol.isNaviEnd(state)) {
                    if (autoShow) {
                        HudAutoStart.stopCanvas(app, "导航结束自动收场");
                    }
                    notifyNavi(false);
                } else {
                    if (autoShow) {
                        HudAutoStart.ensureCanvas(app, "导航开始自动出场");
                    }
                    notifyNavi(true);
                }
            }
        }
        ControlLog.i(TAG, "收帧 type=" + type + " fed=" + fed);
    }

    /** 控制页注册/注销导航态观察者。 */
    public static synchronized void setNaviFeed(NaviStateFeed feed) {
        naviFeed = feed;
    }

    private static void notifyNavi(boolean inNavi) {
        NaviStateFeed feed = naviFeed;
        if (feed != null) {
            feed.onNaviState(inNavi);
        }
    }

    /**
     * 幂等注册全局收帧器。
     * 与静态注册及 NaviStateFeed 保持一致，采用 RECEIVER_NOT_EXPORTED：
     * 高德与本模块同 UID，可正常收包，同时拒绝外部应用伪造导航帧触发启停。
     */
    public static synchronized void attach(Context ctx) {
        if (ctx == null || live != null) {
            return;
        }
        Context app = ctx.getApplicationContext();
        try {
            AmapFrameReceiver r = new AmapFrameReceiver();
            IntentFilter f = new IntentFilter(HudProtocol.ACTION_AMAP);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                app.registerReceiver(r, f, Context.RECEIVER_NOT_EXPORTED);
            } else {
                app.registerReceiver(r, f);
            }
            live = r;
            ControlLog.i(TAG, "全局收帧器已注册：" + HudProtocol.ACTION_AMAP);
            MultiPanel.prime(app);
        } catch (Throwable t) {
            ControlLog.w(TAG, "注册全局收帧器失败：" + t);
        }
    }

    /** 反注册；一般无需调用，保留给诊断与测试。 */
    public static synchronized void detach(Context ctx) {
        if (ctx == null || live == null) {
            return;
        }
        try {
            ctx.getApplicationContext().unregisterReceiver(live);
        } catch (Throwable t) {
            ControlLog.w(TAG, "反注册全局收帧器异常：" + t);
        }
        live = null;
    }

    /** 是否已注册（供状态卡显示）。 */
    public static synchronized boolean attached() {
        return live != null;
    }
}
