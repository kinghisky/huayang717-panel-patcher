package com.huayang.hudcontrol;

import android.content.Context;

import com.huayang.hudhelper.HudBridge;

/**
 * 导航态与控制页手动开场 / 收场入口。
 *
 * <p>本类不再单独注册 {@code ACTION_AMAP} 广播：唯一广播入口是
 * {@link AmapFrameReceiver}，它在收到导航状态帧边沿时回调 {@link #onNaviState(boolean)}。
 * 这样全模块只有一套收帧器、一套自动启停策略，避免双接收器重复解析、
 * 以及「auto_show 自动收场」与「手动收场」互相覆盖。
 *
 * <p>画布的实际启停统一走 {@link HudAutoStart#ensureCanvas} /
 * {@link HudAutoStart#stopCanvas}，保证总开关 hud_on 与画布挂载状态一致。
 */
public final class NaviStateFeed {

    /** 导航态变化回调，供界面同步提示与按钮可用性。 */
    public interface Listener {
        void onNaviChanged(boolean inNavi);
    }

    /** 导航态是全进程唯一的，跨界面重建保持。 */
    private static volatile boolean inNavi = false;

    private final Context ctx;
    private volatile Listener listener;

    public NaviStateFeed(Context context) {
        this.ctx = context.getApplicationContext();
    }

    public void setListener(Listener l) {
        this.listener = l;
    }

    /** onResume 调用：挂到全局收帧器，重复调用安全。 */
    public synchronized void register() {
        AmapFrameReceiver.setNaviFeed(this);
        ControlLog.i("Feed", "已接入全局收帧器的导航态通知");
        Listener l = listener;
        if (l != null) {
            l.onNaviChanged(inNavi);
        }
    }

    /** onPause / onDestroy 调用：摘掉观察者，重复调用安全；保留 listener 以便 onResume 续接。 */
    public synchronized void unregister() {
        AmapFrameReceiver.setNaviFeed(null);
        ControlLog.i("Feed", "已断开导航态通知");
    }

    /** 由 {@link AmapFrameReceiver} 在导航开始 / 结束边沿调用。 */
    public void onNaviState(boolean active) {
        if (inNavi == active) {
            return;
        }
        inNavi = active;
        ControlLog.i("Feed", "导航态变化：" + (active ? "进行中" : "已结束"));
        notifyChanged();
    }

    /** 控制页按钮：手动开场（无条件，不受导航态影响）。 */
    public void feedStart() {
        inNavi = true;
        boolean ok = HudAutoStart.ensureCanvas(ctx, "手动开场");
        boolean fed = HudBridge.feedNaviState(HudProtocol.STATE_RUNNING);
        ControlLog.i("Feed", "手动开场 result=" + ok + " feed=" + fed);
        notifyChanged();
    }

    /** 控制页按钮：手动收场（无条件，不受导航态影响）。 */
    public void feedEnd() {
        inNavi = false;
        boolean fed = HudBridge.feedNaviState(HudProtocol.STATE_QUIT);
        boolean ok = HudAutoStart.stopCanvas(ctx, "手动收场");
        ControlLog.i("Feed", "手动收场 result=" + ok + " feed=" + fed);
        notifyChanged();
    }

    /** 当前是否处于导航中。 */
    public boolean inNavi() {
        return inNavi;
    }

    private void notifyChanged() {
        Listener l = listener;
        if (l != null) {
            l.onNaviChanged(inNavi);
        }
    }
}
