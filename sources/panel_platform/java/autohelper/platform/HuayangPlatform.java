package autohelper.platform;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * 华阳平台对等适配层。
 *
 * 用途：把面板模块（autohelper）里原本对接安波福（Aptiv）平台的专有后端，
 * 替换为华阳 7.1.7 车机上承担同一功能的高德原生实现。
 *
 * 设计原则：
 * 1) 全部走反射，编译期不依赖华阳/安波福任何平台类；
 * 2) 运行环境与本工程同 ClassLoader（com.autonavi.amapauto），可直接触达 com.autonavi.*；
 * 3) 华阳分支失败一律静默并返回失败值，由调用点回退，不改变既有业务逻辑。
 */
public final class HuayangPlatform {

    private static final String TAG = "HyPanel";

    /** 华阳日夜模式：自动 */
    public static final int MODE_AUTO = 0;
    /** 华阳日夜模式：白天 */
    public static final int MODE_DAY = 1;
    /** 华阳日夜模式：夜间 */
    public static final int MODE_NIGHT = 2;

    /** 华阳日夜协议号（DayNightModeAction 内部使用） */
    private static final int DAY_NIGHT_PROTO = 0x2740;

    /** 华阳多屏运动服务包名：三指切屏交还系统 */
    private static final String MOTION_PKG = "me.efficient.tool.virtualdisplay";

    /** 华阳车控车速属性 ASAS_CAR_SPEED */
    private static final int PROP_SPEED = 0x114002d0;

    private static volatile Object sCar = null;
    private static volatile Object sCarProp = null;
    private static volatile boolean sSpeedReady = false;
    private static volatile Boolean sMotionAvailable = null;

    private HuayangPlatform() {
    }

    /* ==================== HUD ==================== */

    /**
     * HUD 是否可用。
     * 华阳车机没有安波福式的「远端 HUD 面板部署」通道，本工程 HUD 由助手承担，
     * 因此这里恒返回 false，面板侧 HUD 页据此走助手替代路径。
     */
    public static boolean hudKnown(Context ctx) {
        return false;
    }

    /* ==================== 车速 ==================== */

    /**
     * 华阳车速（km/h，浮点）。
     * 走华阳标准车控通道 CarPropertyManager 读 ASAS_CAR_SPEED；不可用时返回 -1.0f，
     * 与安波福侧 AptivSpeedSource.a() 的失败语义一致。
     */
    public static float oemSpeed() {
        try {
            ensureSpeed();
            if (sCarProp == null) {
                return -1f;
            }
            Object value = sCarProp.getClass()
                    .getMethod("getProperty", int.class, int.class)
                    .invoke(sCarProp, Integer.valueOf(PROP_SPEED), Integer.valueOf(0));
            if (value == null) {
                return -1f;
            }
            Object raw = value.getClass().getMethod("getValue").invoke(value);
            if (raw instanceof Float) {
                return ((Float) raw).floatValue();
            }
            if (raw instanceof Number) {
                return ((Number) raw).floatValue();
            }
        } catch (Throwable t) {
            Log.w(TAG, "huayang speed unavailable: " + t);
        }
        return -1f;
    }

    private static void ensureSpeed() {
        if (sSpeedReady) {
            return;
        }
        sSpeedReady = true;
        try {
            Context app = app();
            if (app == null) {
                return;
            }
            Class<?> carCls = Class.forName("android.car.Car");
            Object car = carCls.getMethod("createCar", Context.class)
                    .invoke(null, app);
            sCar = car;
            Object mgr = carCls.getMethod("getCarManager", String.class)
                    .invoke(car, "property");
            sCarProp = mgr;
            Log.i(TAG, "huayang car property manager ready");
        } catch (Throwable t) {
            Log.w(TAG, "huayang car unavailable: " + t);
        }
    }

    /* ==================== 日夜模式 ==================== */

    /**
     * 下发华阳日夜模式。
     * 复刻华阳原生 DayNightModeAction（p30）：构造 Intent 带 EXTRA_DAY_NIGHT_MODE，
     * 实例化后执行其 c()；失败再直调协议层 nativeDayNightMode。
     */
    public static boolean applyDayNight(Context ctx, int mode) {
        try {
            Intent i = new Intent();
            i.putExtra("EXTRA_DAY_NIGHT_MODE", mode);
            Class<?> pc = Class.forName("p30");
            Object p = pc.getConstructor(Intent.class).newInstance(i);
            pc.getMethod("c").invoke(p);
            Log.i(TAG, "huayang daynight applied mode=" + mode);
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "huayang daynight via action failed: " + t);
        }
        try {
            Class<?> ape = Class.forName(
                    "com.autonavi.amapauto.jni.protocol.AndroidProtocolExe");
            ape.getMethod("nativeDayNightMode", int.class, int.class)
                    .invoke(null, Integer.valueOf(-1), Integer.valueOf(mode));
            Log.i(TAG, "huayang daynight via protocol mode=" + mode);
            return true;
        } catch (Throwable t2) {
            Log.w(TAG, "huayang daynight via protocol failed: " + t2);
        }
        return false;
    }

    /* ==================== 悬浮窗 ==================== */

    /**
     * 华阳悬浮窗控制。
     *
     * @param mode 0=显示（回到自动位），其余=收起
     */
    public static boolean floatWindow(Context ctx, int mode) {
        try {
            Class<?> f = Class.forName("com.autonavi.autofloat.FloatWindowManagerNative");
            if (mode == 0) {
                f.getMethod("showFloatWindow", int.class)
                        .invoke(null, Integer.valueOf(0));
            } else {
                f.getMethod("hideFloatWindow").invoke(null);
            }
            return true;
        } catch (Throwable t) {
            Log.w(TAG, "huayang float window failed: " + t);
        }
        return false;
    }

    /* ==================== 投屏注入开关 ==================== */

    /**
     * 华阳侧的「油耗注入」开关。
     * 华阳没有安波福式油耗注入服务，这里只登记状态并记日志，避免绑定安波福服务。
     */
    public static void setFuelInject(Context ctx, boolean on) {
        Log.i(TAG, "huayang fuel inject -> " + on + " (no aptiv fuel service)");
    }

    /**
     * 华阳侧的「车速脉冲注入」开关。
     * 华阳没有安波福式脉冲注入通道，这里只登记状态并记日志。
     */
    public static void setPulseInject(boolean on) {
        Log.i(TAG, "huayang pulse inject -> " + on + " (no aptiv pulse service)");
    }

    /* ==================== 平台指纹 ==================== */

    /**
     * 是否运行在华阳车机。
     * 以华阳特有的混淆入口类 p30（DayNightModeAction）作为平台指纹。
     */
    public static boolean isHuayang() {
        try {
            Class.forName("p30");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /* ==================== 三指切屏 ==================== */

    /**
     * 华阳多屏运动服务是否可用。
     * 可用表示由车机系统统一处理分屏，应用只把触摸交还系统，不再绑定安波福服务。
     */
    public static boolean motionAttach(Context ctx) {
        Boolean cached = sMotionAvailable;
        if (cached != null) {
            return cached.booleanValue();
        }
        boolean ok = probeMotion(ctx);
        sMotionAvailable = Boolean.valueOf(ok);
        Log.i(TAG, ok
                ? "huayang motion service available, hand touch back to system"
                : "huayang motion service unavailable, fallback");
        return ok;
    }

    public static void reset() {
        sMotionAvailable = null;
    }

    private static boolean probeMotion(Context ctx) {
        if (ctx == null) {
            return false;
        }
        try {
            Object pm = ctx.getApplicationContext().getPackageManager();
            Class<?> iCls = Class.forName("android.content.Intent");
            Object qi = iCls.getMethod("setPackage", String.class)
                    .invoke(iCls.getConstructor().newInstance(), MOTION_PKG);
            // 仅探测包是否存在
            Class<?> pmCls = Class.forName("android.content.pm.PackageManager");
            Object info = pmCls.getMethod("getPackageInfo", String.class, int.class)
                    .invoke(pm, MOTION_PKG, Integer.valueOf(0));
            if (info != null) {
                return true;
            }
        } catch (Throwable t) {
            Log.w(TAG, "huayang motion probe failed: " + t);
        }
        return false;
    }

    /* ==================== 工具 ==================== */

    private static Context app() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object ctx = at.getMethod("currentApplication").invoke(null);
            if (ctx instanceof Context) {
                return (Context) ctx;
            }
        } catch (Throwable t) {
            Log.w(TAG, "currentApplication failed: " + t);
        }
        return null;
    }
}
