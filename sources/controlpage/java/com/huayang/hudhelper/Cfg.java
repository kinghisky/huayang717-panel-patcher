package com.huayang.hudhelper;

import android.content.Context;
import android.content.SharedPreferences;

import com.huayang.hudcontrol.ControlLog;
import com.huayang.hudcontrol.HudProtocol;

/**
 * 助手偏好 —— 可直接生效的实现（非骨架）。
 *
 * <p>这一层不依赖任何系统补丁，也不涉及副屏绘制，只是把控制页写下的键值
 * 落到 {@code SharedPreferences("hud")}，再把真实值读回界面。因此本类给出
 * 完整实现：装包后控制页的开关、目标屏、画布坐标都能真实保存与回显。
 *
 * <p>与 {@link HudBridge} 的反射契约（全部 static，包级可见即可）：
 * <pre>
 *   static boolean init(Context)              // 写/读前的初始化
 *   static boolean put(String, Object)        // 写入（值类型 Boolean/Integer/String/Float/Long）
 *   static boolean b(String, boolean)         // 读 Boolean
 *   static int     i(String, int)             // 读 Int
 *   static String  s(String, String)          // 读 String
 * </pre>
 *
 * <p>键名一律取 {@link HudProtocol#CK_ENABLE} 等常量，与助手本体严格一致：
 * {@code hud_on / disp_id / canvas_x / canvas_y / w_<id>_on}，因此日后把真实
 * 助手本体并入同一包时，可以无缝沿用同一份偏好，不必迁移数据。
 */
public final class Cfg {

    private static final String TAG = "Cfg";

    /** 偏好实例；惰性初始化，双检锁。 */
    private static volatile SharedPreferences sp;

    private Cfg() {
    }

    /** 初始化；HudBridge 每次写入或读取前都会先调它。 */
    static boolean init(Context ctx) {
        if (ctx == null) {
            return false;
        }
        if (sp == null) {
            synchronized (Cfg.class) {
                if (sp == null) {
                    try {
                        sp = ctx.getApplicationContext().getSharedPreferences(
                                HudProtocol.PREF_NAME, Context.MODE_PRIVATE);
                    } catch (Throwable t) {
                        ControlLog.e(TAG, "初始化偏好失败：" + t);
                        return false;
                    }
                }
            }
        }
        return sp != null;
    }

    /** 写入一个键；值类型按 Boolean / Integer / Long / Float / String 分派。 */
    static boolean put(String key, Object value) {
        if (sp == null || key == null || value == null) {
            return false;
        }
        try {
            SharedPreferences.Editor ed = sp.edit();
            if (value instanceof Boolean) {
                ed.putBoolean(key, (Boolean) value);
            } else if (value instanceof Integer) {
                ed.putInt(key, (Integer) value);
            } else if (value instanceof Long) {
                ed.putLong(key, (Long) value);
            } else if (value instanceof Float) {
                ed.putFloat(key, (Float) value);
            } else if (value instanceof String) {
                ed.putString(key, (String) value);
            } else {
                ControlLog.e(TAG, "不支持的偏好值类型：" + value.getClass().getName());
                return false;
            }
            boolean ok = ed.commit();
            // 写入失败时不能触发重排：否则界面以为生效，画布仍停在旧位置
            if (ok) {
                onChanged(key);
            }
            return ok;
        } catch (Throwable t) {
            ControlLog.e(TAG, "写入偏好失败 " + key + "：" + t);
            return false;
        }
    }

    /** 读 Boolean。 */
    static boolean b(String key, boolean def) {
        if (sp == null || key == null) {
            return def;
        }
        return sp.getBoolean(key, def);
    }

    /** 读 Int。 */
    static int i(String key, int def) {
        if (sp == null || key == null) {
            return def;
        }
        return sp.getInt(key, def);
    }

    /** 读 String。 */
    static String s(String key, String def) {
        if (sp == null || key == null) {
            return def;
        }
        return sp.getString(key, def);
    }

    /**
     * 影响画面布局的键写入后立即重排，与助手本体「改坐标即生效」的行为一致。
     * 总开关 hud_on 不在此列：启停由 {@link HudBridge#start} / {@link HudBridge#stop} 显式驱动。
     */
    private static void onChanged(String key) {
        if (HudProtocol.CK_CANVAS_X.equals(key)
                || HudProtocol.CK_CANVAS_Y.equals(key)
                || HudProtocol.CK_DISPLAY.equals(key)) {
            HudService.relayout();
        }
    }
}
