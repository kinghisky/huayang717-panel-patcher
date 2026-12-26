package com.huayang.hudcontrol;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * 控制页入口：收到 SHOW_CONTROL 广播后拉起控制页。
 * 控制页装在高德包内，需以 NEW_TASK 方式从非 Activity 上下文启动。
 */
public final class HudControlReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (context == null) {
            return;
        }
        if (intent != null && intent.getAction() != null
                && !HudProtocol.ACTION_SHOW_CONTROL.equals(intent.getAction())) {
            return;
        }
        try {
            Intent i = new Intent(context, HudControlActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(i);
            ControlLog.i("Entry", "已拉起控制页");
        } catch (Throwable t) {
            ControlLog.e("Entry", "拉起控制页失败：" + t);
        }
    }
}
