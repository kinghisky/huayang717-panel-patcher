package com.huayang.hudcontrol;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;

/**
 * 命令执行器：优先 root（su -c），失败回落普通 shell。
 * 纯 Java 实现，{@link Runner} 接口可替换，便于脱离设备做离线自检。
 *
 * 重构点：进程等待由“每 40ms 轮询 exitValue”改为 {@code Process#waitFor(long,TimeUnit)}
 * （API 26+），在旧系统上整体捕获异常回退到轮询，既不 busy-wait，又不牺牲兼容性。
 */
public final class Shell {

    /** 可替换的执行接口，便于测试或改用 Binder / socket。 */
    public interface Runner {
        Result exec(String cmd);
    }

    public static final class Result {
        public final int code;
        public final String out;
        public final String err;

        public Result(int code, String out, String err) {
            this.code = code;
            this.out = out == null ? "" : out;
            this.err = err == null ? "" : err;
        }

        public boolean ok() {
            return code == 0;
        }

        public String all() {
            return out + (err.isEmpty() ? "" : "\n" + err);
        }
    }

    private static volatile Runner runner = new DefaultRunner();
    private static volatile boolean rootKnown = false;
    private static volatile boolean rootUsable = false;

    public static void setRunner(Runner r) {
        runner = (r == null) ? new DefaultRunner() : r;
    }

    public static Result run(String cmd) {
        return runner.exec(cmd);
    }

    /** 需要 root 的命令：只探测一次（线程安全），可用才用 su。 */
    public static Result runRoot(String cmd) {
        ensureRootKnown();
        return rootUsable ? runner.exec("su -c " + quote(cmd)) : runner.exec(cmd);
    }

    public static boolean rootUsable() {
        ensureRootKnown();
        return rootUsable;
    }

    private static synchronized void ensureRootKnown() {
        if (rootKnown) {
            return;
        }
        Result t = runner.exec("su -c id");
        boolean ok = t.ok() && t.out.contains("uid=0");
        if (!ok) {
            Result t2 = runner.exec("id");
            ok = t2.ok() && t2.out.contains("uid=0");
        }
        rootUsable = ok;
        rootKnown = true;
    }

    /** 仅供离线自检重置 root 缓存（正常业务无需调用）。 */
    public static void resetRootCache() {
        synchronized (Shell.class) {
            rootKnown = false;
            rootUsable = false;
        }
    }

    public static String quote(String s) {
        return "'" + s.replace("'", "'\\''") + "'";
    }

    /** 默认执行器：Runtime.exec + sh -c，合并读取 stdout / stderr，带超时。 */
    public static final class DefaultRunner implements Runner {

        private final long timeoutMs;

        public DefaultRunner() {
            this(12000L);
        }

        public DefaultRunner(long timeoutMs) {
            this.timeoutMs = timeoutMs;
        }

        @Override
        public Result exec(String cmd) {
            try {
                ProcessBuilder pb = new ProcessBuilder("sh", "-c", cmd);
                pb.redirectErrorStream(false);
                final Process p = pb.start();
                StringBuilder out = new StringBuilder();
                StringBuilder err = new StringBuilder();
                Thread to = drain(p.getInputStream(), out);
                Thread te = drain(p.getErrorStream(), err);
                boolean done = waitFor(p, timeoutMs);
                if (!done) {
                    p.destroy();
                    // 旧系统无 destroyForcibly，仅杀 sh 可能留下子进程
                    try {
                        p.destroyForcibly();
                    } catch (NoSuchMethodError ignored) {
                    } catch (Throwable ignored) {
                    }
                }
                // 等读取线程收尾后再读取 StringBuilder，避免并发读写丢失尾部输出
                try {
                    to.join(done ? 500 : 300);
                    te.join(done ? 500 : 300);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                if (!done) {
                    return new Result(124, out.toString(), "timeout: " + cmd);
                }
                return new Result(p.exitValue(), out.toString(), err.toString());
            } catch (Exception e) {
                return new Result(127, "", String.valueOf(e));
            }
        }

        private static boolean waitFor(Process p, long ms) {
            try {
                return p.waitFor(ms, TimeUnit.MILLISECONDS);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return false;
            } catch (Throwable notSupported) {
                return pollExit(p, ms);
            }
        }

        /** 旧系统回退：低频轮询退出码。 */
        private static boolean pollExit(Process p, long ms) {
            long end = System.currentTimeMillis() + ms;
            while (System.currentTimeMillis() < end) {
                try {
                    p.exitValue();
                    return true;
                } catch (IllegalThreadStateException e) {
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return false;
                    }
                }
            }
            return false;
        }

        private static Thread drain(final InputStream in, final StringBuilder sb) {
            Thread t = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
                        String line;
                        while ((line = r.readLine()) != null) {
                            sb.append(line).append('\n');
                        }
                    } catch (Exception ignored) {
                    }
                }
            });
            t.setDaemon(true);
            t.start();
            return t;
        }
    }

    private Shell() {
    }
}
