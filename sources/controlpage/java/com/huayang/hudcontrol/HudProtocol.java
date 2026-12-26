package com.huayang.hudcontrol;

import android.os.Bundle;

/**
 * HUD 协议常量中心（单一来源）。
 *
 * 重构前，广播动作、KEY_TYPE、帧字段名、导航状态值、助手偏好键分散在
 * HudBridge 与 NaviStateFeed 两处各自定义，改一处漏一处就会造成上下行不一致。
 * 本类把这些常量收拢到一处，桥接层与控制层统一引用，杜绝重复定义。
 *
 * 常量取值均已对照助手反汇编（HudService / Model / Cfg / Widgets）逐个核实：
 *   - Cfg 存储为 SharedPreferences("hud")，键名见表内 CK_*；
 *   - 内容开关按 Widget 维度存 w_&lt;widgetId&gt;_on（见 Widgets$W 的 id 字段）；
 *   - 导航状态帧的结束判定为 STATE_QUIT / STATE_ARRIVE。
 */
public final class HudProtocol {

    private HudProtocol() {
    }

    /* ==================== 广播动作 ==================== */

    /** 高德发送导航数据的广播动作；助手 HudService 注册收包用的就是它。 */
    public static final String ACTION_AMAP = "AUTONAVI_STANDARD_BROADCAST_SEND";
    /** 拉起控制页。 */
    public static final String ACTION_SHOW_CONTROL = "com.huayang.hudcontrol.action.SHOW_CONTROL";
    /** 高德原生多屏设置面板入口（定制平台定制形态注册了该接收）。 */
    public static final String ACTION_NATIVE_PANEL =
            "com.autonavi.amapauto.action.SHOW_MULTISCREEN_SETTINGS";
    /** 开机完成：用于注册全局收帧器并恢复副屏。 */
    public static final String ACTION_BOOT = "android.intent.action.BOOT_COMPLETED";
    /** 部分机型（HTC 等）的快速开机广播。 */
    public static final String ACTION_BOOT_QUICK = "android.intent.action.QUICKBOOT_POWERON";

    /* ==================== 帧类型（KEY_TYPE） ==================== */

    /** 帧类型键名。 */
    public static final String KEY_TYPE = "KEY_TYPE";
    /** 引导帧：转向、路名、限速、摄像头、服务区等。 */
    public static final int TYPE_GUIDE = 10001;
    /** 导航状态帧。 */
    public static final int TYPE_NAVI_STATE = 10019;
    /** 路况帧。 */
    public static final int TYPE_TMC = 13011;
    /** 车道 / 引导线帧。 */
    public static final int TYPE_DRIVE_WAY = 13012;

    /* ==================== 导航状态值 ==================== */

    /** 退出导航：助手据此清空引导。 */
    public static final int STATE_QUIT = 9;
    /** 到达终点：助手据此清空引导。 */
    public static final int STATE_ARRIVE = 12;
    /** 导航进行中：手动开场使用，刻意避开 9 / 12。 */
    public static final int STATE_RUNNING = 2;

    /** 是否属于导航结束状态（助手只认这两个值清引导）。 */
    public static boolean isNaviEnd(int state) {
        return state == STATE_QUIT || state == STATE_ARRIVE;
    }

    /** 是否属于明确的「导航进行中」状态；0 与负数是初始化/心跳帧，不算开始。 */
    public static boolean isNaviStarted(int state) {
        return state > 0 && !isNaviEnd(state);
    }

    /**
     * 从 Bundle 安全取整型；高德同名字段在不同版本可能是 Number 或 String。
     * 全模块共用一份解析逻辑，避免各接收器口径不一致。
     */
    public static int intOf(Bundle ex, String key, int def) {
        if (ex == null || key == null) {
            return def;
        }
        Object o = ex.get(key);
        if (o instanceof Number) {
            return ((Number) o).intValue();
        }
        if (o instanceof String) {
            String s = ((String) o).trim();
            if (s.isEmpty()) {
                return def;
            }
            try {
                return Integer.parseInt(s);
            } catch (Throwable ignored) {
                return def;
            }
        }
        return def;
    }

    /* ==================== 帧字段名 ==================== */

    /** 导航状态字段。 */
    public static final String F_NAVI_STATE = "EXTRA_STATE";
    /** 车道 / 引导线字段。 */
    public static final String F_DRIVE_WAY = "EXTRA_DRIVE_WAY";
    /** 路况段字段。 */
    public static final String F_TMC_SEGMENT = "EXTRA_TMC_SEGMENT";
    /** 红绿灯状态字段（助手对每一帧都会解析）。 */
    public static final String F_LIGHT_STATUS = "EXTRA_TRAFFICLIGHTSTATUS";
    /** 红绿灯读秒字段。 */
    public static final String F_LIGHT_COUNTDOWN = "EXTRA_REDLIGHTCOUNTDOWNSECONDS";

    /** 引导帧内常用字段（与高德广播字段同名）。 */
    public static final String F_CUR_ROAD_NAME = "CUR_ROAD_NAME";
    public static final String F_NEXT_ROAD_NAME = "NEXT_ROAD_NAME";
    public static final String F_NEW_ICON = "NEW_ICON";
    public static final String F_EXIT_NAME = "EXIT_NAME_INFO";
    public static final String F_EXIT_DIR = "EXIT_DIRECTION_INFO";
    public static final String F_CAMERA_DIST = "CAMERA_DIST";
    public static final String F_CAMERA_SPEED = "CAMERA_SPEED";
    public static final String F_CAMERA_TYPE = "CAMERA_TYPE";
    public static final String F_LIMITED_SPEED = "LIMITED_SPEED";
    public static final String F_ROUTE_REMAIN_TIME = "ROUTE_REMAIN_TIME";
    public static final String F_ROUTE_REMAIN_DIS = "ROUTE_REMAIN_DIS";
    public static final String F_SAPA_NAME = "SAPA_NAME";
    public static final String F_SAPA_DIST = "SAPA_DIST";

    /* ==================== 助手偏好键（SharedPreferences "hud"） ==================== */

    /** 副屏总开关（Boolean）。 */
    public static final String CK_ENABLE = "hud_on";
    /** 目标副屏 displayId（Int，-1 表示按唯一标识自动查找）。 */
    public static final String CK_DISPLAY = "disp_id";
    /** 画布 X 偏移（Int）。 */
    public static final String CK_CANVAS_X = "canvas_x";
    /** 画布 Y 偏移（Int）。 */
    public static final String CK_CANVAS_Y = "canvas_y";
    /** 导航开始自动出场（Boolean，缺省 false）；关掉后只由控制页手动开场。 */
    public static final String CK_AUTO_SHOW = "auto_show";
    /** 打开高德即自动投屏（Boolean，缺省 false）；仅控制页开关打开后才自动开场。 */
    public static final String CK_AUTO_START = "auto_start";

    /** 助手 SharedPreferences 文件名。 */
    public static final String PREF_NAME = "hud";

    /** 内容开关的键前缀 / 后缀：完整键为 w_&lt;widgetId&gt;_on。 */
    public static final String WIDGET_KEY_PREFIX = "w_";
    public static final String WIDGET_KEY_SUFFIX_ON = "_on";

    /** 拼出内容开关的偏好键。 */
    public static String widgetOnKey(String widgetId) {
        return WIDGET_KEY_PREFIX + widgetId + WIDGET_KEY_SUFFIX_ON;
    }

    /* ==================== 副屏唯一标识 ==================== */

    /** 副屏唯一标识；助手默认按它查找 HDMI 副屏。 */
    public static final String DISPLAY_UID = "local:2";

    /** disp_id=-1：按唯一标识自动查找副屏。 */
    public static final int DISPLAY_AUTO = -1;
    /** disp_id=-2：在主屏做预览（无副屏时用于自检画布）。 */
    public static final int DISPLAY_PREVIEW_MAIN = -2;

    /* ==================== 内容开关的 widget id ==================== */
    /* 取自助手 Widgets$W 实际注册的 id，写入 w_<id>_on 即真正生效。 */

    public static final String W_MAP = "map";
    public static final String W_TURN = "turn";
    public static final String W_LANE = "lane";
    public static final String W_LIGHT = "light";
    public static final String W_CAMERA = "camera";
    public static final String W_OVERSPEED = "overspeed";
    public static final String W_TRIP = "trip";
    public static final String W_TMC = "tmc";
    public static final String W_ROAD = "road";
    public static final String W_SAPA = "sapa";
    public static final String W_EXIT = "exit";
    public static final String W_INTERVAL = "interval";
    public static final String W_COMPASS = "compass";
    public static final String W_CLOCK = "clock";
    public static final String W_GEAR = "gear";
    public static final String W_TURNSIG = "turnsig";
    public static final String W_FUEL = "fuel";
    public static final String W_OTEMP = "otemp";
    public static final String W_TPMS = "tpms";
    public static final String W_DOOR = "door";
    public static final String W_BSD = "bsd";
    public static final String W_RADAR = "radar";
    public static final String W_DMS = "dms";
    public static final String W_HVAC = "hvac";
    public static final String W_BLIND360 = "blind360";
    public static final String W_LYRIC = "lyric";
    public static final String W_SONG = "song";
    public static final String W_VOLUME = "volume";
    public static final String W_MIRROR = "mirror";
}
