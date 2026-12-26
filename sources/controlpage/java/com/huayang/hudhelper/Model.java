package com.huayang.hudhelper;

import android.content.Intent;
import android.os.Bundle;

import com.huayang.hudcontrol.ControlLog;
import com.huayang.hudcontrol.HudProtocol;

import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 导航数据模型 —— 真实实现（原骨架已填充）。
 *
 * <p>与 {@link HudBridge} 的反射契约保持骨架期口径不变（全部 static，包级可见即可）：
 * <pre>
 *   static boolean onAmap(Bundle)      // 收一帧高德数据（直投与广播共用一个入口）
 *   static boolean listen(Runnable)    // 注册界面刷新回调
 *   static boolean unlisten(Runnable)  // 摘掉回调，界面销毁前必调
 * </pre>
 *
 * <p>帧口径：extras 至少含 {@link HudProtocol#KEY_TYPE}，取值 10001 引导 /
 * 10019 导航状态 / 13011 路况 / 13012 车道；其余字段名见 {@link HudProtocol} 的 F_*。
 * 广播收包与 {@link HudBridge#feedAmap} 走同一个入口，二者等价。
 *
 * <p>本类把每一帧解析成一组当前状态字段（navigating / curRoad / turnIcon /
 * limitedSpeed / driveWay / lightCountdown / remainDis …），
 * {@link HudCanvas} 在绘制时直接读这些字段，不必再碰 Bundle。
 * 导航状态帧取 9 / 12 时清空引导信息并转回待机态，与助手口径一致。
 */
public final class Model {

    private static final String TAG = "Model";

    /** 界面刷新回调；用写时复制集合，注册/摘除与遍历互不加锁。 */
    private static final CopyOnWriteArrayList<Runnable> LISTENERS =
            new CopyOnWriteArrayList<Runnable>();

    /* ==================== 解析后的当前状态（HudCanvas 直接读） ==================== */

    /** 是否处于导航中。 */
    static volatile boolean navigating;
    /** 最近一次导航状态值。 */
    static volatile int naviState = -1;
    /** 转向图标编码（NEW_ICON）。 */
    static volatile int turnIcon;
    /** 当前路名 / 下一条路名。 */
    static volatile String curRoad;
    static volatile String nextRoad;
    /** 限速值（km/h），无值 -1。 */
    static volatile int limitedSpeed = -1;
    /** 电子眼：距离（米）、限速，无值 -1。 */
    static volatile int cameraDist = -1;
    static volatile int cameraSpeed = -1;
    /** 红绿灯：状态与读秒，无值 -1。 */
    static volatile int lightStatus = -1;
    static volatile int lightCountdown = -1;
    /** 车道 / 引导线串与路况段串。 */
    static volatile String driveWay;
    static volatile String tmcSegment;
    /** 剩余距离（米）与剩余时间（分钟）。 */
    static volatile int remainDis = -1;
    static volatile int remainTime = -1;
    /** 最后一帧时间与累计帧数，供诊断。 */
    static volatile long frameTime = 0L;
    static volatile int frameCount = 0;

    private Model() {
    }

    /** 收一帧高德导航数据（Bundle 直传，避免每次导航帧额外构造 Intent 并复制 extras）。 */
    static boolean onAmap(Bundle ex) {
        if (ex == null || ex.isEmpty()) {
            return false;
        }
        try {
            int type = HudProtocol.intOf(ex, HudProtocol.KEY_TYPE, 0);
            switch (type) {
                case HudProtocol.TYPE_GUIDE:
                    parseGuide(ex);
                    break;
                case HudProtocol.TYPE_NAVI_STATE:
                    parseNaviState(ex);
                    break;
                case HudProtocol.TYPE_DRIVE_WAY:
                    parseDriveWay(ex);
                    break;
                case HudProtocol.TYPE_TMC:
                    parseTmc(ex);
                    break;
                default:
                    ControlLog.d(TAG, "未知帧类型：" + type);
                    break;
            }
            frameTime = System.currentTimeMillis();
            frameCount++;
            notifyListeners();
            return true;
        } catch (Throwable t) {
            ControlLog.e(TAG, "收帧失败：" + t);
            return false;
        }
    }

    /** 兼容旧调用方：从 Intent 中取出 extras 后转交主入口。 */
    static boolean onAmap(Intent it) {
        return it != null && onAmap(it.getExtras());
    }

    /** 注册刷新回调；重复注册同一实例只保留一份。 */
    static boolean listen(Runnable r) {
        if (r == null) {
            return false;
        }
        if (!LISTENERS.contains(r)) {
            LISTENERS.add(r);
        }
        return true;
    }

    /** 摘掉此前注册的刷新回调。 */
    static boolean unlisten(Runnable r) {
        return r != null && LISTENERS.remove(r);
    }

    /* ==================== 帧解析 ==================== */

    private static void parseGuide(Bundle ex) {
        String cur = ex.getString(HudProtocol.F_CUR_ROAD_NAME);
        String next = ex.getString(HudProtocol.F_NEXT_ROAD_NAME);
        if (cur != null && !cur.isEmpty()) {
            curRoad = cur;
        }
        if (next != null && !next.isEmpty()) {
            nextRoad = next;
        }
        turnIcon = intOf(ex, HudProtocol.F_NEW_ICON, turnIcon);
        int lim = intOf(ex, HudProtocol.F_LIMITED_SPEED, -1);
        if (lim > 0) {
            limitedSpeed = lim;
        }
        int cd = intOf(ex, HudProtocol.F_CAMERA_DIST, -1);
        if (cd >= 0) {
            cameraDist = cd;
        }
        int cs = intOf(ex, HudProtocol.F_CAMERA_SPEED, -1);
        if (cs > 0) {
            cameraSpeed = cs;
        }
        int rm = intOf(ex, HudProtocol.F_ROUTE_REMAIN_DIS, -1);
        if (rm >= 0) {
            remainDis = rm;
        }
        int rt = intOf(ex, HudProtocol.F_ROUTE_REMAIN_TIME, -1);
        if (rt >= 0) {
            remainTime = rt;
        }
        String dw = ex.getString(HudProtocol.F_DRIVE_WAY);
        if (dw != null && !dw.isEmpty()) {
            driveWay = dw;
        }
        // 红绿灯：助手的口径是对每一帧都解析，这里保持一致
        int ls = intOf(ex, HudProtocol.F_LIGHT_STATUS, Integer.MIN_VALUE);
        if (ls != Integer.MIN_VALUE) {
            lightStatus = ls;
        }
        int lc = intOf(ex, HudProtocol.F_LIGHT_COUNTDOWN, Integer.MIN_VALUE);
        if (lc != Integer.MIN_VALUE) {
            lightCountdown = lc;
        }
        // 只有真正带引导内容的帧才进入导航绘制态：
        // 单独推红绿灯读秒（feedTrafficLights）不应让待机画布变成空白「导航中」。
        if (cur != null || next != null
                || ex.containsKey(HudProtocol.F_NEW_ICON)
                || lim > 0 || cd >= 0 || cs > 0 || rm >= 0 || rt >= 0 || dw != null) {
            navigating = true;
        }
    }

    private static void parseNaviState(Bundle ex) {
        int st = intOf(ex, HudProtocol.F_NAVI_STATE, -1);
        // 0 与负数是初始化 / 未知心跳帧，不能当作「开始导航」误清待机态
        if (!HudProtocol.isNaviStarted(st) && !HudProtocol.isNaviEnd(st)) {
            return;
        }
        naviState = st;
        if (HudProtocol.isNaviEnd(st)) {
            clearGuide();
            navigating = false;
        } else {
            navigating = true;
        }
    }

    private static void parseDriveWay(Bundle ex) {
        String dw = ex.getString(HudProtocol.F_DRIVE_WAY);
        if (dw != null && !dw.isEmpty()) {
            driveWay = dw;
            navigating = true;
        }
    }

    private static void parseTmc(Bundle ex) {
        String seg = ex.getString(HudProtocol.F_TMC_SEGMENT);
        if (seg != null && !seg.isEmpty()) {
            tmcSegment = seg;
        }
    }

    private static void clearGuide() {
        turnIcon = 0;
        curRoad = null;
        nextRoad = null;
        limitedSpeed = -1;
        cameraDist = -1;
        cameraSpeed = -1;
        lightStatus = -1;
        lightCountdown = -1;
        driveWay = null;
        tmcSegment = null;
        remainDis = -1;
        remainTime = -1;
    }

    /* ==================== 工具 ==================== */

    /** 整型字段解析统一委托协议中心，避免多处实现口径不一致。 */
    private static int intOf(Bundle ex, String key, int def) {
        return HudProtocol.intOf(ex, key, def);
    }

    /** 逐个通知，单个回调抛错不影响其余。 */
    private static void notifyListeners() {
        for (Runnable r : LISTENERS) {
            try {
                r.run();
            } catch (Throwable t) {
                ControlLog.e(TAG, "刷新回调异常：" + t);
            }
        }
    }
}
