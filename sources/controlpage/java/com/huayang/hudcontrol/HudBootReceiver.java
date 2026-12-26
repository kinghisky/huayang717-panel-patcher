package com.huayang.hudcontrol;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.huayang.hudhelper.HudBridge;

/**
 * 开机自启：开机广播到达后注册全局收帧器，并在“副屏总开关”为开时自动恢复画布。
 *
 * 开机广播（BOOT_COMPLETED 及部分机型的 QUICKBOOT_POWERON）属系统保护广播，
 * 静态注册在 Android 8.0+ 的隐式广播限制下仍能收到，因此它是“开机即可常驻收帧”
 * 的可靠入口。需要在清单中声明 RECEIVE_BOOT_COMPLETED 权限。
 */
public final class HudBootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null || intent == null) {
            return;
        }
        String a = intent.getAction();
        if (a != null && !HudProtocol.ACTION_BOOT.equals(a)
                && !HudProtocol.ACTION_BOOT_QUICK.equals(a)) {
            return;
        }
        Context app = context.getApplicationContext();
        AmapFrameReceiver.attach(app);
        ControlLog.i("Boot", "开机自启：全局收帧器已注册");
        MultiPanel.prime(app);
        if (HudBridge.getEnabled(app)) {
            HudAutoStart.ensureCanvas(app, "开机自启恢复副屏");
        }
    }
}
