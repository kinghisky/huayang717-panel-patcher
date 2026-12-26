package com.huayang.hudcontrol.huayang;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;

import com.huayang.hudcontrol.ControlLog;

/**
 * 华阳多屏运动服务桥接 —— 把面板模块里「应用主动切屏」这条定制平台专有通路，
 * 换成「华阳车机由系统统一处理」的对应通路。
 *
 * <p>背景：面板模块（autohelper）里三指手势识别完成后，由 {@code ThreeFingerControl.doSwitch}
 * 通过定制平台的服务 {@code com.aptiv.multidisplay} 下发切屏指令。华阳车机没有这个服务，
 * 而是由系统的多屏运动服务 {@code me.efficient.tool.virtualdisplay} 统一接管分屏动作，
 * 应用侧只负责把触摸交回系统。
 *
 * <p>因此本类只做一件事：探测华阳多屏运动服务是否可用。可用即说明运行在华阳平台，
 * 切屏动作直接交还系统，不再尝试绑定定制平台服务，避免无谓的三秒等待与异常日志。
 *
 * <p>结果缓存，探测失败只记日志，不影响主流程。
 */
public final class MotionServiceClient {

    private static final String TAG = "HuayangMotion";

    /** 华阳多屏运动服务：包名。 */
    public static final String PKG = "me.efficient.tool.virtualdisplay";

    /** 华阳多屏运动服务：服务 action。 */
    public static final String ACTION = "me.efficient.tool.baselib.services.MultiScreenMotionService";

    /** 华阳多屏运动服务：服务类名。 */
    public static final String CLS = "me.efficient.tool.baselib.services.MultiScreenMotionService";

    /** 探测结果缓存；null 表示尚未探测。 */
    private static volatile Boolean available;

    private MotionServiceClient() {
    }

    /**
     * 华阳多屏运动服务是否可用。
     *
     * @return true 表示运行在华阳平台，切屏应交由系统处理
     */
    public static boolean attach(Context ctx) {
        Boolean cached = available;
        if (cached != null) {
            return cached;
        }
        boolean ok = probe(ctx);
        available = ok;
        ControlLog.i(TAG, ok
                ? "华阳多屏运动服务可用，三指切屏交还系统"
                : "华阳多屏运动服务不可用，回退通用通路");
        return ok;
    }

    /** 复位缓存，供诊断页重新探测。 */
    public static void reset() {
        available = null;
    }

    private static boolean probe(Context ctx) {
        if (ctx == null) {
            return false;
        }
        PackageManager pm;
        try {
            pm = ctx.getApplicationContext().getPackageManager();
        } catch (Throwable t) {
            ControlLog.w(TAG, "取 PackageManager 失败：" + t);
            return false;
        }
        try {
            Intent byAction = new Intent(ACTION);
            byAction.setPackage(PKG);
            ResolveInfo ri = pm.resolveService(byAction, PackageManager.MATCH_DEFAULT_ONLY);
            if (ri != null && ri.serviceInfo != null) {
                return true;
            }
        } catch (Throwable t) {
            ControlLog.w(TAG, "按 action 探测失败：" + t);
        }
        try {
            Intent byName = new Intent();
            byName.setClassName(PKG, CLS);
            ResolveInfo ri = pm.resolveService(byName, PackageManager.MATCH_DEFAULT_ONLY);
            return ri != null && ri.serviceInfo != null;
        } catch (Throwable t) {
            ControlLog.w(TAG, "按类名探测失败：" + t);
        }
        return false;
    }
}
