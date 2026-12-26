package com.huayang.hudcontrol;

import android.content.Context;
import android.content.Intent;

import java.nio.charset.Charset;

/**
 * 控制页触发的独立动作：打开高德原生多屏设置、导出诊断报告。
 *
 * 重构点：
 *   1) openNativePanel 由“am broadcast 子进程”改为 {@code context.sendBroadcast}，
 *      省掉 fork，且同进程内即可投递；
 *   2) 移除 notifyApply / restartAmap——配置既已改为写助手 Cfg，写入即触发
 *      changed() 重绘，既不需要重载广播，也不需要重启高德（force-stop 自身本就不成立）。
 */
public final class HudActions {

    /** 打开高德原生多屏设置面板。返回是否成功投递 Intent。 */
    public static boolean openNativePanel(Context ctx) {
        if (ctx == null) {
            return false;
        }
        try {
            ctx.sendBroadcast(new Intent(HudProtocol.ACTION_NATIVE_PANEL));
            ControlLog.i("Hud", "已请求打开原生多屏设置");
            return true;
        } catch (Throwable t) {
            ControlLog.e("Hud", "打开原生面板失败：" + t);
            return false;
        }
    }

    /** 导出探测报告到 /sdcard/Download/Navigation，返回落盘路径。 */
    public static String exportReport(Probe.Report report) {
        StringBuilder sb = new StringBuilder();
        sb.append("== HUD 控制页诊断报告 ==\n");
        sb.append("root=").append(report == null ? false : report.root).append('\n');
        if (report != null) {
            sb.append("-- displays --\n");
            for (Probe.DisplayInfo d : report.displays) {
                sb.append(d).append('\n');
            }
            sb.append("-- hud props --\n").append(report.hudProps);
            sb.append("-- aayo services --\n").append(report.aayoServices);
            sb.append("-- car hud --\n").append(report.carHud);
            sb.append("-- deploy status --\n").append(report.deployStatus);
            sb.append("-- amap --\n").append(report.amapState);
        }
        sb.append("-- log --\n").append(ControlLog.dump());
        String dir = "/sdcard/Download/Navigation";
        String path = dir + "/hud_control_report.txt";
        Shell.Result mk = Shell.runRoot("mkdir -p " + Shell.quote(dir));
        if (!mk.ok()) {
            ControlLog.e("Hud", "无法创建报告目录：" + dir + "  " + mk.all().trim());
            return "";
        }
        // 用 base64 传输正文，避免 heredoc 定界符被正文内容意外截断
        String b64 = android.util.Base64.encodeToString(
                sb.toString().getBytes(Charset.forName("UTF-8")), android.util.Base64.NO_WRAP);
        Shell.Result wr = Shell.runRoot(
                "echo " + Shell.quote(b64) + " | base64 -d > " + Shell.quote(path)
                        + " && echo EXPORT_OK");
        if (!wr.ok() || !wr.out.contains("EXPORT_OK")) {
            ControlLog.e("Hud", "报告写入失败：" + path + "  " + wr.all().trim());
            return "";
        }
        ControlLog.i("Hud", "报告已导出：" + path);
        return path;
    }

    private HudActions() {
    }
}
