package com.huayang.hudcontrol;

/**
 * 分级日志缓冲，固定上限、环形覆盖，供界面回显与离线自检。
 *
 * 重构点：原来用 ArrayList 且满员时 {@code lines.remove(0)}，每条新日志都要
 * 搬移整个列表（O(n)）。改为定长环形数组，写入与淘汰均为 O(1)，且不再产生
 * 列表扩容抖动；上限与对外 API 保持不变。
 */
public final class ControlLog {

    public static final int LEVEL_DEBUG = 0;
    public static final int LEVEL_INFO = 1;
    public static final int LEVEL_WARN = 2;
    public static final int LEVEL_ERROR = 3;

    private static final int MAX = 400;
    /** 单行上限：避免 dumpsys 长行或超长异常把 400 行缓冲一次性挤爆。 */
    private static final int MAX_LINE_LEN = 500;

    private static final String[] RING = new String[MAX];
    /** 当前最旧一行所在下标；count 为 0 时无意义。 */
    private static int head = 0;
    /** 当前有效行数。 */
    private static int count = 0;

    public static synchronized void log(int level, String tag, String msg) {
        String body = msg == null ? "(null)" : msg.replace('\r', ' ').replace('\n', ' ');
        if (body.length() > MAX_LINE_LEN) {
            body = body.substring(0, MAX_LINE_LEN) + " ...(已截断)";
        }
        String line = "[" + prefix(level) + "][" + tag + "] " + body;
        if (count < MAX) {
            RING[(head + count) % MAX] = line;
            count++;
        } else {
            RING[head] = line;
            head = (head + 1) % MAX;
        }
    }

    private static String prefix(int level) {
        switch (level) {
            case LEVEL_WARN:
                return "W";
            case LEVEL_ERROR:
                return "E";
            case LEVEL_DEBUG:
                return "D";
            default:
                return "I";
        }
    }

    public static void d(String tag, String msg) {
        log(LEVEL_DEBUG, tag, msg);
    }

    public static void i(String tag, String msg) {
        log(LEVEL_INFO, tag, msg);
    }

    public static void w(String tag, String msg) {
        log(LEVEL_WARN, tag, msg);
    }

    public static void e(String tag, String msg) {
        log(LEVEL_ERROR, tag, msg);
    }

    /** 按时间顺序导出全部缓冲日志。 */
    public static synchronized String dump() {
        StringBuilder sb = new StringBuilder(count * 40);
        for (int i = 0; i < count; i++) {
            sb.append(RING[(head + i) % MAX]).append('\n');
        }
        return sb.toString();
    }

    public static synchronized void clear() {
        for (int i = 0; i < MAX; i++) {
            RING[i] = null;
        }
        head = 0;
        count = 0;
    }

    public static synchronized int size() {
        return count;
    }

    private ControlLog() {
    }
}
