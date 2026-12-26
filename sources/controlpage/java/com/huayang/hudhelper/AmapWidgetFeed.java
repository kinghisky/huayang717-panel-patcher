package com.huayang.hudhelper;

import java.lang.reflect.Field;
import java.util.List;

import com.huayang.hudcontrol.ControlLog;

/**
 * 车机 widget JNI 回调 -&gt; HUD 画布的数据适配器。
 *
 * <p>主 dex 里的 {@code com.autonavi.amapauto.widget.jni.AndroidWidgetNavi} /
 * {@code AndroidWidgetCruise} 在编译期拿不到本包类符号，因此插桩只传最宽的
 * {@code Object} / {@code List} 类型；本类在助手包内用反射把传入的
 * {@code LaneInfo} / {@code LightBarItem} 拆出来，再转成 {@link HudBridge}
 * 的喂帧调用。整段逻辑全部 try/catch 兜底，任何异常都不向高德主流程外抛。</p>
 *
 * <p>车道编码与 {@code HudCanvas.drawLanes} 约定一致：每个字符代表一条车道，
 * {@code '0'} = 无效 / 未点亮，{@code '1'} = 普通点亮，{@code '2'} = 推荐车道（高亮）。</p>
 */
public final class AmapWidgetFeed {

    private static final String TAG = "WidgetFeed";

    private AmapWidgetFeed() {
    }

    /**
     * 导航车道：入参为 {@code com.autonavi.amapauto.widget.jni.LaneInfo}。
     * 取 {@code frontLane} 作为前方车道序列，{@code recommend} 标出推荐车道。
     */
    public static void onLane(Object laneInfo) {
        try {
            if (laneInfo == null) {
                return;
            }
            int[] front = (int[]) get(laneInfo, "frontLane");
            boolean[] rec = (boolean[]) get(laneInfo, "recommend");
            String dw = encode(front, rec);
            if (dw != null && !dw.isEmpty()) {
                HudBridge.feedDriveWay(dw);
                ControlLog.i(TAG, "车道 -> " + dw);
            }
        } catch (Throwable t) {
            ControlLog.w(TAG, "onLane 失败: " + t);
        }
    }

    /**
     * 红绿灯：入参为 {@code List<LightBarItem>} 与 total / rest。
     * 取首个灯条的 {@code status} 作灯色，秒数优先用 rest，其次用灯条 length。
     */
    public static void onTmc(Object items, int total, int rest) {
        try {
            int status = -1;
            int len = -1;
            if (items instanceof List) {
                List<?> list = (List<?>) items;
                if (!list.isEmpty() && list.get(0) != null) {
                    Object first = list.get(0);
                    status = number(get(first, "status"), -1);
                    len = number(get(first, "length"), -1);
                }
            }
            int sec = -1;
            if (plausibleSec(rest)) {
                sec = rest;
            } else if (plausibleSec(len)) {
                sec = len;
            }
            if (sec >= 0) {
                HudBridge.feedTrafficLights(status, sec);
                ControlLog.i(TAG, "红绿灯 -> status=" + status + " sec=" + sec);
            }
        } catch (Throwable t) {
            ControlLog.w(TAG, "onTmc 失败: " + t);
        }
    }

    /** 导航结束：清掉 HUD 上的车道与读秒，避免残影。 */
    public static void onLaneHide() {
        try {
            HudBridge.feedDriveWay("");
        } catch (Throwable t) {
            ControlLog.w(TAG, "onLaneHide 失败: " + t);
        }
    }

    /* ==================== 内部工具 ==================== */

    /** 反射读一个字段，失败返回 null。字段本身 public，无需破访问检查。 */
    private static Object get(Object obj, String name) {
        if (obj == null || name == null) {
            return null;
        }
        try {
            Field f = obj.getClass().getField(name);
            return f.get(obj);
        } catch (Throwable t) {
            try {
                Class<?> c = obj.getClass();
                while (c != null) {
                    try {
                        Field f = c.getDeclaredField(name);
                        f.setAccessible(true);
                        return f.get(obj);
                    } catch (NoSuchFieldException e) {
                        c = c.getSuperclass();
                    }
                }
            } catch (Throwable ignore) {
                // 落到统一返回 null
            }
            return null;
        }
    }

    private static int number(Object v, int def) {
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        return def;
    }

    /** 秒数合理性：0~120 之间才当作倒计时秒数，避免把条数 / 距离当秒用。 */
    private static boolean plausibleSec(int v) {
        return v > 0 && v <= 120;
    }

    /**
     * 把 frontLane + recommend 编成车道串：逐条车道一个字符。
     * frontLane 为空时返回 null，由调用方跳过推送。
     */
    private static String encode(int[] front, boolean[] rec) {
        if (front == null || front.length == 0) {
            return null;
        }
        int n = Math.min(front.length, 8);
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            char ch;
            if (front[i] == 0) {
                ch = '0';
            } else if (rec != null && i < rec.length && rec[i]) {
                ch = '2';
            } else {
                ch = '1';
            }
            sb.append(ch);
        }
        return sb.toString();
    }
}
