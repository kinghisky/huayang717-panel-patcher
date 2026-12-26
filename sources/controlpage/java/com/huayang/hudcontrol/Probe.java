package com.huayang.hudcontrol;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 环境探测：显示设备、HUD 属性、Adayo/AAOP 服务、HUD 车机通道、部署状态。
 *
 * 重构点：
 *   1) 删除从未被调用的 {@code Report#firstSecondary()}（死代码）；
 *   2) 所有正则提为静态常量，避免每行重复 Pattern.compile；
 *   3) pickName / pickKV 由“传参动态编译”改为固定 Pattern，减少运行时开销。
 * 对外可见的 Report / DisplayInfo / parseDisplays / scan 行为保持不变。
 */
public final class Probe {

    public static final class DisplayInfo {
        public int id = -1;
        public String name = "";
        public String device = "";
        public String size = "";

        public boolean looksHud() {
            String s = (name + " " + device).toLowerCase(Locale.US);
            return s.contains("hud") || s.contains("head") || s.contains("whud");
        }

        @Override
        public String toString() {
            return "display#" + id + " " + name + " [" + size + "] dev=" + device;
        }
    }

    public static final class Report {
        public final List<DisplayInfo> displays = new ArrayList<DisplayInfo>();
        public String hudProps = "";
        public String aayoServices = "";
        public String carHud = "";
        public String deployStatus = "";
        public String amapState = "";
        public boolean root = false;

        public boolean hasHudDisplay() {
            for (DisplayInfo d : displays) {
                if (d.looksHud()) {
                    return true;
                }
            }
            return false;
        }
    }

    private static final Pattern P_LEADING_NAME = Pattern.compile("^\\s*\"([^\"]+)\"");
    private static final Pattern P_UNIQUE_ID = Pattern.compile("uniqueId=\"?([^,\\s\"]+)\"?");
    private static final Pattern P_NAME_KV = Pattern.compile("name=\"?([^,\\s\"]+)\"?");
    private static final Pattern P_DISPLAY_DEV = Pattern.compile("mDisplayId=(\\d+)");
    private static final Pattern P_LOCAL_ID = Pattern.compile("local:(\\d+)");
    private static final Pattern P_SIZE = Pattern.compile("(\\d+) x (\\d+)");
    private static final Pattern P_HUD_PROP = Pattern.compile("(?i)hud|display|screen");
    private static final Pattern P_AADO = Pattern.compile("(?i)adayo|aaop|car|hud");
    private static final Pattern P_CARHUD = Pattern.compile("(?i)hud");

    public static Report scan() {
        Report r = new Report();
        r.root = Shell.rootUsable();

        r.displays.addAll(parseDisplays(Shell.run("dumpsys display").out));
        if (r.displays.isEmpty()) {
            r.displays.addAll(parseDisplays(Shell.runRoot("dumpsys display").out));
        }

        r.hudProps = grep(Shell.run("getprop").out, P_HUD_PROP);
        r.aayoServices = grep(Shell.run("service list").out, P_AADO);
        r.carHud = grep(Shell.runRoot("dumpsys car_service").out, P_CARHUD);
        r.deployStatus = readDeployStatus();
        r.amapState = amapState();
        return r;
    }

    public static List<DisplayInfo> parseDisplays(String dumpsys) {
        List<DisplayInfo> list = new ArrayList<DisplayInfo>();
        if (dumpsys == null || dumpsys.isEmpty()) {
            return list;
        }
        // 逐行处理：DisplayDeviceInfo 体内部可能含 { }（如 supportedModes），
        // 按行截取到行尾更稳；name 为行首引号串，id 取自 uniqueId 的 local:N。
        int seq = 0;
        for (String line : dumpsys.split("\n")) {
            int i = line.indexOf("DisplayDeviceInfo{");
            if (i < 0) {
                continue;
            }
            String body = line.substring(i + "DisplayDeviceInfo{".length());
            if (body.endsWith("}")) {
                body = body.substring(0, body.length() - 1);
            }
            DisplayInfo d = new DisplayInfo();
            d.name = pickName(body);
            d.device = pick(P_UNIQUE_ID, body);
            d.size = pickSize(body);
            d.id = pickDisplayId(body, d.device);
            if (d.id < 0) {
                d.id = seq;
            }
            seq++;
            list.add(d);
        }
        if (list.isEmpty()) {
            Matcher m2 = P_DISPLAY_DEV.matcher(dumpsys);
            while (m2.find()) {
                int id = safeInt(m2.group(1), -1);
                if (id < 0) {
                    continue;
                }
                DisplayInfo d = new DisplayInfo();
                d.id = id;
                d.name = "display#" + d.id;
                list.add(d);
            }
        }
        return list;
    }

    /** 安全解析非负整数；溢出或非法时返回 -1，避免异常 dumpsys 行导致探测崩溃。 */
    private static int safeInt(String s, int def) {
        if (s == null) {
            return def;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static String pickName(String body) {
        Matcher q = P_LEADING_NAME.matcher(body);
        if (q.find()) {
            return q.group(1);
        }
        return pick(P_NAME_KV, body);
    }

    private static String pick(Pattern p, String body) {
        Matcher m = p.matcher(body);
        return m.find() ? m.group(1) : "";
    }

    private static int pickDisplayId(String body, String uniqueId) {
        Matcher m = P_DISPLAY_DEV.matcher(body);
        if (m.find()) {
            return safeInt(m.group(1), -1);
        }
        Matcher u = P_LOCAL_ID.matcher(uniqueId);
        if (u.find()) {
            return safeInt(u.group(1), -1);
        }
        return -1;
    }

    private static String pickSize(String body) {
        Matcher m = P_SIZE.matcher(body);
        return m.find() ? m.group(1) + "x" + m.group(2) : "";
    }

    private static String grep(String text, Pattern p) {
        if (text == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String line : text.split("\n")) {
            if (p.matcher(line).find()) {
                sb.append(line.trim()).append('\n');
            }
        }
        return sb.toString();
    }

    private static String readDeployStatus() {
        String[] paths = {
                "/mnt/ota/hudcanvas/status.txt",
                "/mnt/ota/hudcanvas/hook_version",
                "/data/local/tmp/hudcanvas/status.txt"
        };
        StringBuilder sb = new StringBuilder();
        for (String p : paths) {
            Shell.Result rr = Shell.runRoot("cat " + Shell.quote(p));
            sb.append(p).append(": ")
                    .append(rr.ok() && !rr.out.trim().isEmpty() ? rr.out.trim() : "(无)").append('\n');
        }
        return sb.toString();
    }

    private static String amapState() {
        Shell.Result r = Shell.run("pidof com.autonavi.amapauto");
        String pid = r.out.trim();
        Shell.Result v = Shell.runRoot(
                "dumpsys package com.autonavi.amapauto | grep -m2 versionName");
        return "pid=" + (pid.isEmpty() ? "(未运行)" : pid) + " " + v.out.trim();
    }

    private Probe() {
    }
}
