package com.huayang.hudcontrol;

import android.content.Context;

import com.huayang.hudhelper.HudBridge;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 设置门面：界面开关 &lt;-&gt; 助手真实偏好。
 *
 * 这是本次重构修掉的核心逻辑缺陷。重构前，控制页把开关写进高德偏好 XML
 * （hud_enable / hud_target_display / hud_canvas_x …，需 root，且助手根本不读这些键），
 * 而真正驱动副屏出图的是助手的 SharedPreferences("hud")（hud_on / disp_id / canvas_x …）。
 * 两条存储互不相干，界面上勾选的开关对副屏没有任何作用——即"断链"。
 *
 * 现在统一经 {@link HudBridge} 落到助手偏好：
 *   - 控制类设置：总开关、目标屏、画布 X/Y；
 *   - 内容类设置：以 "w:" 前缀 + widgetId 标识，落到 w_&lt;widgetId&gt;_on。
 * 写助手 Cfg 会触发其 changed() 回调，副屏即时重绘，无需写文件、无需 root、无需重启。
 */
public final class HudSettings {

    /* ---- 控制类设置项键 ---- */
    public static final String K_ENABLE = "enable";
    public static final String K_DISPLAY = "display";
    public static final String K_CANVAS_X = "canvasX";
    public static final String K_CANVAS_Y = "canvasY";
    /** 打开高德即自动投屏。 */
    public static final String K_AUTO_START = "autoStart";
    /** 导航开始自动出场。 */
    public static final String K_AUTO_SHOW = "autoShow";

    /** 内容开关键前缀：完整键为 "w:" + widgetId。 */
    public static final String K_WIDGET_PREFIX = "w:";

    /** 内容开关的键。 */
    public static String widgetKey(String widgetId) {
        return K_WIDGET_PREFIX + widgetId;
    }

    /** 界面默认值（与助手 Widgets 默认开启动项保持一致的开）。 */
    public static Map<String, String> defaults() {
        Map<String, String> m = new LinkedHashMap<String, String>();
        m.put(K_ENABLE, "0");
        m.put(K_DISPLAY, "-1");
        m.put(K_CANVAS_X, "0");
        m.put(K_CANVAS_Y, "0");
        // 打开高德即自动投屏，缺省关；只有控制页把该开关打开后才会自动开场。
        m.put(K_AUTO_START, "0");
        // 导航开始自动出场，缺省关；缺省下投屏完全由控制页「HUD 总开关」决定。
        m.put(K_AUTO_SHOW, "0");
        // 默认值必须逐项对齐助手 Widgets$W 构造实参里的 defOn，否则界面默认态与副屏实际出图相反。
        // 实测 defOn：light=true、lane=true、trip=true；turn=false、camera=false、overspeed=false、tmc=false。
        m.put(widgetKey(HudProtocol.W_TURN), "0");
        m.put(widgetKey(HudProtocol.W_LANE), "1");
        m.put(widgetKey(HudProtocol.W_LIGHT), "1");
        m.put(widgetKey(HudProtocol.W_CAMERA), "0");
        m.put(widgetKey(HudProtocol.W_OVERSPEED), "0");
        m.put(widgetKey(HudProtocol.W_TRIP), "1");
        m.put(widgetKey(HudProtocol.W_TMC), "0");
        return m;
    }

    /** 界面呈现的内容开关（顺序即界面顺序）。 */
    public static final String[] WIDGET_IDS = {
            HudProtocol.W_TURN,
            HudProtocol.W_LANE,
            HudProtocol.W_LIGHT,
            HudProtocol.W_CAMERA,
            HudProtocol.W_OVERSPEED,
            HudProtocol.W_TRIP,
            HudProtocol.W_TMC,
    };

    /** 读当前生效值（经 HudBridge 读助手 Cfg，缺失回落默认）。 */
    public static Map<String, String> read(Context ctx) {
        Map<String, String> defs = defaults();
        Map<String, String> cur = new LinkedHashMap<String, String>(defs);
        cur.put(K_ENABLE, HudBridge.getEnabled(ctx) ? "1" : "0");
        cur.put(K_DISPLAY, String.valueOf(HudBridge.getTargetDisplay(ctx)));
        cur.put(K_CANVAS_X, String.valueOf(HudBridge.getCanvasX(ctx)));
        cur.put(K_CANVAS_Y, String.valueOf(HudBridge.getCanvasY(ctx)));
        cur.put(K_AUTO_START, HudBridge.getAutoStart(ctx) ? "1" : "0");
        cur.put(K_AUTO_SHOW, HudBridge.getAutoShow(ctx) ? "1" : "0");
        for (String id : WIDGET_IDS) {
            String key = widgetKey(id);
            boolean def = truthy(defs.get(key));
            cur.put(key, HudBridge.isWidgetEnabled(ctx, id, def) ? "1" : "0");
        }
        return cur;
    }

    /** 逐项写入，返回成功写入的键数。 */
    public static int apply(Context ctx, Map<String, String> values) {
        if (values == null) {
            return 0;
        }
        int ok = 0;
        for (Map.Entry<String, String> e : values.entrySet()) {
            if (write(ctx, e.getKey(), e.getValue())) {
                ok++;
            } else {
                ControlLog.w("Hud", "写入失败：" + e.getKey());
            }
        }
        ControlLog.i("Hud", "已写入 " + ok + "/" + values.size() + " 项");
        return ok;
    }

    /** 写单项设置；键不识别时返回 false。 */
    public static boolean write(Context ctx, String key, String val) {
        if (K_ENABLE.equals(key)) {
            // 总开关即副屏启停：统一走 HudAutoStart，保证 hud_on 与画布挂载状态一致（失败回滚）。
            return truthy(val)
                    ? HudAutoStart.ensureCanvas(ctx, "控制页总开关开启")
                    : HudAutoStart.stopCanvas(ctx, "控制页总开关关闭");
        }
        if (K_DISPLAY.equals(key)) {
            return HudBridge.setTargetDisplay(ctx, parseInt(val, -1));
        }
        if (K_CANVAS_X.equals(key)) {
            return HudBridge.setCanvasX(ctx, parseInt(val, 0));
        }
        if (K_CANVAS_Y.equals(key)) {
            return HudBridge.setCanvasY(ctx, parseInt(val, 0));
        }
        if (K_AUTO_START.equals(key)) {
            return HudBridge.setAutoStart(ctx, truthy(val));
        }
        if (K_AUTO_SHOW.equals(key)) {
            return HudBridge.setAutoShow(ctx, truthy(val));
        }
        if (key != null && key.startsWith(K_WIDGET_PREFIX)) {
            String id = key.substring(K_WIDGET_PREFIX.length());
            // 只允许协议格式的 widgetId，避免拼出任意偏好键
            if (!validWidgetId(id)) {
                return false;
            }
            return HudBridge.setWidgetEnabled(ctx, id, truthy(val));
        }
        return false;
    }

    /** widgetId 仅允许小写字母、数字与下划线，长度不超过 32。 */
    public static boolean validWidgetId(String id) {
        if (id == null || id.isEmpty() || id.length() > 32) {
            return false;
        }
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || c == '_';
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    /* ---- 纯函数，供界面与离线自检复用 ---- */

    public static boolean truthy(String s) {
        if (s == null) {
            return false;
        }
        String v = s.trim();
        return "1".equals(v) || "true".equalsIgnoreCase(v) || "on".equalsIgnoreCase(v);
    }

    public static int parseInt(String s, int def) {
        if (s == null) {
            return def;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private HudSettings() {
    }
}
