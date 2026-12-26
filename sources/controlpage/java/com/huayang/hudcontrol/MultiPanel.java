package com.huayang.hudcontrol;

import android.content.Context;

/**
 * 原生多屏显示设置面板（autohelper 模块的 MapSettingsDialog）桥接。
 *
 * 该面板由广播 com.autonavi.amapauto.action.SHOW_MULTISCREEN_SETTINGS 拉起，
 * 但需要先调用 autohelper.settings.MapSettings.initialize(Context) 注册其内部接收器。
 * 全程反射调用：模块未并入时静默失败，绝不影响助手主流程。
 */
public final class MultiPanel {

    private static final String CLS = "autohelper.settings.MapSettings";

    private static volatile boolean primed;

    private MultiPanel() {
    }

    /** 幂等：为原生多屏面板做一次初始化，注册其广播接收器。 */
    public static void prime(Context ctx) {
        if (ctx == null || primed) {
            return;
        }
        Context app = ctx.getApplicationContext();
        loadNative();
        try {
            Class<?> c = Class.forName(CLS);
            c.getMethod("initialize", Context.class).invoke(null, app);
            primed = true;
            ControlLog.i("Panel", "原生多屏面板已就绪");
        } catch (Throwable t) {
            ControlLog.w("Panel", "原生多屏面板不可用：" + t);
        }
    }

    /** 提前装入面板依赖的原生库（libAutoHelper.so）；失败仅记日志，不影响主流程。 */
    private static void loadNative() {
        try {
            System.loadLibrary("AutoHelper");
            ControlLog.i("Panel", "原生库 libAutoHelper.so 已加载");
        } catch (Throwable t) {
            ControlLog.w("Panel", "原生库 libAutoHelper.so 加载失败：" + t);
        }
    }
}
