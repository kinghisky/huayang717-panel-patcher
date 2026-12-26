package com.huayang.hudhelper;

import android.content.Context;
import android.os.Bundle;

import com.huayang.hudcontrol.ControlLog;
import com.huayang.hudcontrol.HudProtocol;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * 副屏绘制桥接层：控制页 -&gt; 华阳 HUD 助手。
 *
 * 把助手并入高德本体后，控制页（com.huayang.hudcontrol）与助手
 * （com.huayang.hudhelper）在同一个 APK、同一个 ClassLoader，属同一个运行期包。
 * 但助手对外要用的那几个接口都是包级私有：
 *   HudService.setRunning / reattach / relayout
 *   Model.onAmap / listen / unlisten
 *   Cfg.init / put / b / i / s
 * 按访问规则只有同包类能直接引用，控制页跨包编译期拿不到它们的符号；
 * 因此本类放进助手包内，用反射关掉访问检查后转发调用：
 *   - 控制页只引用 public 的静态方法，编译期不再依赖助手类；
 *   - 运行时同 APK 同 ClassLoader，反射 setAccessible 即可，不需要任何权限。
 *
 * 重构点：
 *   1) 全部协议常量改为引用 {@link HudProtocol}，消除与 NaviStateFeed 的重复定义；
 *   2) 新增读取侧（getEnabled / getTargetDisplay / getCanvasX / getCanvasY）
 *      与内容开关（setWidgetEnabled / isWidgetEnabled），使界面能双向同步助手真实偏好；
 *   3) 键名统一取 HudProtocol.CK_*，与助手 Cfg 的读取键（hud_on / disp_id / canvas_x / canvas_y）严格一致。
 *
 * 本类不持有 Context，也不起线程；所有助手调用都在调用方线程同步完成。
 */
public final class HudBridge {

    /** 助手服务类：承载副屏画布（480×240 悬浮层）。 */
    private static final String CLS_SERVICE = "com.huayang.hudhelper.HudService";
    /** 导航数据模型类：承载副屏要画的内容。 */
    private static final String CLS_MODEL = "com.huayang.hudhelper.Model";
    /** 助手偏好类：画布位置、目标屏、总开关等。 */
    private static final String CLS_CFG = "com.huayang.hudhelper.Cfg";

    private static final String TAG = "Bridge";

    private HudBridge() {
    }

    /* ==================== 副屏画布：启停 ==================== */

    /** 拉起副屏画布服务：置开关并 startService。 */
    public static boolean start(Context ctx) {
        if (ctx == null || !cfgInit(ctx)) {
            return false;
        }
        return call(CLS_SERVICE, "setRunning",
                new Class<?>[]{Context.class, boolean.class}, ctx, Boolean.TRUE);
    }

    /** 关闭副屏画布服务：清开关并 stopService。 */
    public static boolean stop(Context ctx) {
        if (ctx == null || !cfgInit(ctx)) {
            return false;
        }
        return call(CLS_SERVICE, "setRunning",
                new Class<?>[]{Context.class, boolean.class}, ctx, Boolean.FALSE);
    }

    /** 重新挂载画布：副屏插拔或分辨率变化后调用。 */
    public static boolean reattach() {
        return call(CLS_SERVICE, "reattach", new Class<?>[0]);
    }

    /**
     * 控制页在前台时临时隐藏主屏画布（预览 / overlay），避免挡住控制面板；
     * 挂在真副屏上的画布不受影响。退出控制页时传 false 恢复。
     */
    public static boolean setCanvasHidden(boolean hidden) {
        return call(CLS_SERVICE, "setHiddenByControl",
                new Class<?>[]{boolean.class}, Boolean.valueOf(hidden));
    }

    /* ==================== 副屏偏好：写入（助手 Cfg） ==================== */

    /** 副屏总开关（Boolean），持久化；开机自启据此判断要不要拉起服务。 */
    public static boolean setEnabled(Context ctx, boolean on) {
        return cfgInit(ctx) && cfgPut(HudProtocol.CK_ENABLE, Boolean.valueOf(on));
    }

    /** 指定目标副屏 displayId；传 -1 表示按唯一标识自动查找。 */
    public static boolean setTargetDisplay(Context ctx, int displayId) {
        return cfgInit(ctx) && cfgPut(HudProtocol.CK_DISPLAY, Integer.valueOf(displayId));
    }

    /** 画布 X 偏移；写入即触发助手重排。 */
    public static boolean setCanvasX(Context ctx, int x) {
        return cfgInit(ctx) && cfgPut(HudProtocol.CK_CANVAS_X, Integer.valueOf(x));
    }

    /** 画布 Y 偏移；写入即触发助手重排。 */
    public static boolean setCanvasY(Context ctx, int y) {
        return cfgInit(ctx) && cfgPut(HudProtocol.CK_CANVAS_Y, Integer.valueOf(y));
    }

    /**
     * 内容开关：写 w_&lt;widgetId&gt;_on。
     * widgetId 取 HudProtocol 的 W_* 常量，助手据此决定某个 HUD 元素是否绘制。
     */
    public static boolean setWidgetEnabled(Context ctx, String widgetId, boolean on) {
        if (widgetId == null || widgetId.isEmpty()) {
            return false;
        }
        return cfgInit(ctx)
                && cfgPut(HudProtocol.widgetOnKey(widgetId), Boolean.valueOf(on));
    }

    /* ==================== 副屏偏好：读取（助手 Cfg） ==================== */

    /** 读副屏总开关。 */
    public static boolean getEnabled(Context ctx) {
        Object v = cfgGet(ctx, "b", new Class<?>[]{String.class, boolean.class},
                HudProtocol.CK_ENABLE, Boolean.FALSE);
        return v instanceof Boolean && (Boolean) v;
    }

    /** 读目标副屏 displayId，缺省 -1。 */
    public static int getTargetDisplay(Context ctx) {
        Object v = cfgGet(ctx, "i", new Class<?>[]{String.class, int.class},
                HudProtocol.CK_DISPLAY, Integer.valueOf(-1));
        return v instanceof Integer ? (Integer) v : -1;
    }

    /** 读画布 X 偏移，缺省 0。 */
    public static int getCanvasX(Context ctx) {
        Object v = cfgGet(ctx, "i", new Class<?>[]{String.class, int.class},
                HudProtocol.CK_CANVAS_X, Integer.valueOf(0));
        return v instanceof Integer ? (Integer) v : 0;
    }

    /** 读画布 Y 偏移，缺省 0。 */
    public static int getCanvasY(Context ctx) {
        Object v = cfgGet(ctx, "i", new Class<?>[]{String.class, int.class},
                HudProtocol.CK_CANVAS_Y, Integer.valueOf(0));
        return v instanceof Integer ? (Integer) v : 0;
    }

    /** 读某内容开关状态。 */
    public static boolean isWidgetEnabled(Context ctx, String widgetId, boolean def) {
        if (widgetId == null || widgetId.isEmpty()) {
            return def;
        }
        Object v = cfgGet(ctx, "b", new Class<?>[]{String.class, boolean.class},
                HudProtocol.widgetOnKey(widgetId), Boolean.valueOf(def));
        return v instanceof Boolean ? (Boolean) v : def;
    }

    /**
     * 读“导航开始自动出场”开关，缺省 false。
     * 只有为真时，全局收帧器收到导航开始帧且画布未挂载，才会自动挂上副屏画布。
     * 缺省关，避免打开高德（导航状态帧一到）就被自动投屏；助手未并入或读不到该键时同样返回 false。
     */
    public static boolean getAutoShow(Context ctx) {
        Object v = cfgGet(ctx, "b", new Class<?>[]{String.class, boolean.class},
                HudProtocol.CK_AUTO_SHOW, Boolean.FALSE);
        return (v instanceof Boolean) && (Boolean) v;
    }

    /** 写“导航开始自动出场”开关。 */
    public static boolean setAutoShow(Context ctx, boolean on) {
        return cfgInit(ctx) && cfgPut(HudProtocol.CK_AUTO_SHOW, Boolean.valueOf(on));
    }

    /**
     * 读“打开高德即自动投屏”开关，缺省 false。
     * 只有为真时，宿主界面回到前台才会自动开场副屏画布；缺省关，避免自动投屏抢屏。
     * 助手未并入或读不到该键时同样返回 false（不触发）。
     */
    public static boolean getAutoStart(Context ctx) {
        Object v = cfgGet(ctx, "b", new Class<?>[]{String.class, boolean.class},
                HudProtocol.CK_AUTO_START, Boolean.FALSE);
        return (v instanceof Boolean) && (Boolean) v;
    }

    /** 写“打开高德即自动投屏”开关。 */
    public static boolean setAutoStart(Context ctx, boolean on) {
        return cfgInit(ctx) && cfgPut(HudProtocol.CK_AUTO_START, Boolean.valueOf(on));
    }

    /* ==================== 导航数据：直接投喂（免广播） ==================== */

    /**
     * 把一帧高德数据直接投给副屏绘制管线。
     * 与走广播完全等价（全局收帧器也是把 extras 直接交给 Model.onAmap），
     * 但同进程直调省掉广播 / Binder 往返与 Intent 二次拷贝，高频帧下开销更低。
     * extras 里至少要有 KEY_TYPE。
     */
    public static boolean feedAmap(Bundle extras) {
        if (extras == null) {
            return false;
        }
        return call(CLS_MODEL, "onAmap", new Class<?>[]{Bundle.class}, extras);
    }

    /** 引导帧：转向、路名、限速、摄像头、服务区等。 */
    public static boolean feedGuide(Bundle guide) {
        Bundle b = new Bundle();
        b.putInt(HudProtocol.KEY_TYPE, HudProtocol.TYPE_GUIDE);
        if (guide != null) {
            b.putAll(guide);
        }
        return feedAmap(b);
    }

    /** 导航状态帧；state 取 9 或 12 表示导航结束，助手会清掉引导信息。 */
    public static boolean feedNaviState(int state) {
        Bundle b = new Bundle();
        b.putInt(HudProtocol.KEY_TYPE, HudProtocol.TYPE_NAVI_STATE);
        b.putInt(HudProtocol.F_NAVI_STATE, state);
        return feedAmap(b);
    }

    /** 车道 / 引导线帧。 */
    public static boolean feedDriveWay(String driveWay) {
        Bundle b = new Bundle();
        b.putInt(HudProtocol.KEY_TYPE, HudProtocol.TYPE_DRIVE_WAY);
        b.putString(HudProtocol.F_DRIVE_WAY, driveWay);
        return feedAmap(b);
    }

    /** 路况段帧。 */
    public static boolean feedTmc(String segment) {
        Bundle b = new Bundle();
        b.putInt(HudProtocol.KEY_TYPE, HudProtocol.TYPE_TMC);
        b.putString(HudProtocol.F_TMC_SEGMENT, segment);
        return feedAmap(b);
    }

    /**
     * 红绿灯读秒帧。
     * 助手对收到的每一帧都会走一遍红绿灯解析，因此本方法单独调用即可，
     * 也可以把这两个字段直接挂到引导帧上一起推。
     */
    public static boolean feedTrafficLights(int status, int countdownSec) {
        Bundle b = new Bundle();
        b.putInt(HudProtocol.KEY_TYPE, HudProtocol.TYPE_GUIDE);
        b.putInt(HudProtocol.F_LIGHT_STATUS, status);
        b.putInt(HudProtocol.F_LIGHT_COUNTDOWN, countdownSec);
        return feedAmap(b);
    }

    /* ==================== 状态回读与刷新回调 ==================== */

    /**
     * 注册副屏数据变化回调；助手在主线程触发。
     * 控制页销毁时务必用 unlistenModel 摘掉，避免持有已销毁的界面。
     */
    public static boolean listenModel(Runnable r) {
        if (r == null) {
            return false;
        }
        return call(CLS_MODEL, "listen", new Class<?>[]{Runnable.class}, r);
    }

    /** 摘掉此前注册的刷新回调。 */
    public static boolean unlistenModel(Runnable r) {
        if (r == null) {
            return false;
        }
        return call(CLS_MODEL, "unlisten", new Class<?>[]{Runnable.class}, r);
    }

    /** 副屏服务状态文案："未启动" / "投屏中" / "已关闭"。 */
    public static String status() {
        try {
            Field f = field(CLS_SERVICE, "status");
            return f == null ? "" : String.valueOf(f.get(null));
        } catch (Throwable t) {
            return "";
        }
    }

    /** 副屏画布是否已挂载（服务在跑且画布非空）。 */
    public static boolean canvasAttached() {
        try {
            Field inst = field(CLS_SERVICE, "inst");
            if (inst == null) {
                return false;
            }
            Object svc = inst.get(null);
            if (svc == null) {
                return false;
            }
            Field view = field(CLS_SERVICE, "view");
            return view != null && view.get(svc) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    /* ==================== 反射内核 ==================== */

    /** 已记录过的失败键，避免助手缺类时反复刷屏日志。 */
    private static final java.util.Set<String> REPORTED =
            java.util.Collections.synchronizedSet(new java.util.HashSet<String>());

    private static void reportOnce(String key, String msg) {
        if (REPORTED.add(key)) {
            ControlLog.e(TAG, msg);
        }
    }

    private static boolean cfgInit(Context ctx) {
        if (ctx == null) {
            return false;
        }
        return call(CLS_CFG, "init", new Class<?>[]{Context.class}, ctx);
    }

    private static boolean cfgPut(String key, Object value) {
        return call(CLS_CFG, "put", new Class<?>[]{String.class, Object.class}, key, value);
    }

    /** 读助手 Cfg 的 b/i（Boolean / Int）取值；失败返回 null。 */
    private static Object cfgGet(Context ctx, String name, Class<?>[] types, Object... args) {
        if (ctx == null || !cfgInit(ctx)) {
            return null;
        }
        return callGet(CLS_CFG, name, types, args);
    }

    /**
     * 调一个助手包级私有静态方法。
     * 找不到类或调用抛错都返回 false 并记一条日志（同类错误只记一次），不向上抛，
     * 免得控制页因助手缺类而崩溃；若被调方法返回 Boolean，则如实透传 false。
     */
    private static boolean call(String cls, String name, Class<?>[] types, Object... args) {
        Class<?> c = find(cls);
        if (c == null) {
            return false;
        }
        try {
            Method m = c.getDeclaredMethod(name, types);
            m.setAccessible(true);
            Object ret = m.invoke(null, args);
            // 助手的 setRunning / Cfg.put 等返回 boolean 表示成败，不能忽略
            return !(ret instanceof Boolean) || (Boolean) ret;
        } catch (Throwable t) {
            reportOnce(cls + "." + name, cls + "." + name + " 调用失败：" + t);
            return false;
        }
    }

    /** 同 call，但返回被调方法的返回值；失败返回 null。 */
    private static Object callGet(String cls, String name, Class<?>[] types, Object... args) {
        Class<?> c = find(cls);
        if (c == null) {
            return null;
        }
        try {
            Method m = c.getDeclaredMethod(name, types);
            m.setAccessible(true);
            return m.invoke(null, args);
        } catch (Throwable t) {
            reportOnce(cls + "." + name, cls + "." + name + " 读取失败：" + t);
            return null;
        }
    }

    private static Field field(String cls, String name) {
        Class<?> c = find(cls);
        if (c == null) {
            return null;
        }
        try {
            Field f = c.getDeclaredField(name);
            f.setAccessible(true);
            return f;
        } catch (Throwable t) {
            reportOnce(cls + "#" + name, cls + "#" + name + " 字段缺失：" + t);
            return null;
        }
    }

    private static Class<?> find(String name) {
        try {
            return Class.forName(name);
        } catch (Throwable t) {
            reportOnce("class:" + name,
                    "找不到助手类 " + name + "，确认已并入同一 APK：" + t);
            return null;
        }
    }
}
