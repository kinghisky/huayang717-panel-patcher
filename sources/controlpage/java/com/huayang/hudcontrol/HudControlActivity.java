package com.huayang.hudcontrol;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.method.ScrollingMovementMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.huayang.hudhelper.HudBridge;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * HUD 控制页：随高德包一同交付，作为独立 Activity 由广播或入口拉起。
 *
 * 界面全部程序化构建，不依赖布局资源，便于独立编译与离线自检。
 *
 * 分区（按操作频率自上而下）：
 *   1) 状态卡：环境探测摘要；
 *   2) 副屏控制：总开关（Switch）、目标屏与画布坐标（横排三格）、应用按钮；
 *   3) 主操作：手动开场 / 收场（单行、等权、高亮），其下一行只读导航提示；
 *   4) 显示内容：内容开关两列网格，勾选即时生效；
 *   5) 维护：两列网格（重新探测 / 原生多屏设置 / 导出报告 / 清空日志）；
 *   6) 日志：滚动回显。
 *
 * 与助手设置的对接（本类的核心职责）
 * ------------------------------------
 * 界面上的每一项都只是“视图”，真正的存储是助手 SharedPreferences("hud"):
 *   总开关   -> hud_on（Boolean）        由 HudAutoStart.ensureCanvas / stopCanvas 统一写入并启停
 *   目标屏   -> disp_id（Int，-1 为自动）
 *   画布 X/Y -> canvas_x / canvas_y（Int）
 *   内容项   -> w_&lt;widgetId&gt;_on（Boolean），widgetId 取自 HudProtocol.W_*
 * 键名转换全部由 {@link HudSettings} 承担，本类不直接拼助手键，
 * 因此不会出现“界面写的是另一套键、助手根本不读”的空写问题。
 *
 * 线程约定
 * ------------------------------------
 * 写设置一律在主线程完成：写助手 Cfg 会触发其 changed() 重绘，
 * 且总开关走 HudService.setRunning（内含 startService），
 * 助手原本就在主线程调用这些入口，子线程调用可能触碰其界面回调。
 * 只有环境探测、导出报告这类要起子进程的动作才放后台线程。
 */
public final class HudControlActivity extends Activity implements NaviStateFeed.Listener {

    /** 方向微调：单次步长默认值与上下限。 */
    private static final int STEP_DEFAULT = 20;
    private static final int STEP_MIN = 1;
    private static final int STEP_MAX = 200;
    /** 画布坐标允许范围（与 applyCanvas 的范围一致，±4096）。 */
    private static final int COORD_LIMIT = 4096;
    /** 按住方向键时的连走间隔（毫秒）。 */
    private static final long REPEAT_MS = 100L;

    /** widget id -> 中文名；新 id 未在此登记时界面直接显示 id。 */
    private static final Map<String, String> WIDGET_LABELS = buildWidgetLabels();

    private static Map<String, String> buildWidgetLabels() {
        Map<String, String> m = new LinkedHashMap<String, String>();
        m.put(HudProtocol.W_TURN, "转向引导");
        m.put(HudProtocol.W_LANE, "车道信息");
        m.put(HudProtocol.W_LIGHT, "红绿灯读秒");
        m.put(HudProtocol.W_CAMERA, "电子眼限速");
        m.put(HudProtocol.W_OVERSPEED, "超速提醒");
        m.put(HudProtocol.W_TRIP, "行程信息");
        m.put(HudProtocol.W_TMC, "路况光柱");
        // 以下为可选内容项，登记后加入 HudSettings.WIDGET_IDS 即自动出现在界面。
        m.put(HudProtocol.W_ROAD, "路名");
        m.put(HudProtocol.W_SAPA, "服务区");
        m.put(HudProtocol.W_EXIT, "出口指引");
        m.put(HudProtocol.W_INTERVAL, "区间测速");
        m.put(HudProtocol.W_COMPASS, "罗盘");
        m.put(HudProtocol.W_CLOCK, "时钟");
        m.put(HudProtocol.W_GEAR, "档位");
        m.put(HudProtocol.W_TURNSIG, "转向灯");
        return Collections.unmodifiableMap(m);
    }

    private NaviStateFeed naviFeed;

    /** 内容开关视图，key 为 widgetId。 */
    private final Map<String, CheckBox> widgetToggles = new LinkedHashMap<String, CheckBox>();

    private HudSwitch enableSwitch;
    /** 打开高德即自动投屏开关；映射助手 auto_start。 */
    private HudSwitch autoStartSwitch;
    /** 导航开始自动出场开关；映射助手 auto_show。 */
    private HudSwitch autoShowSwitch;
    private EditText displayEdit;
    private EditText canvasXEdit;
    private EditText canvasYEdit;
    /** 方向微调：步长输入、中心坐标回显，以及按住连走用的主线程任务。 */
    private EditText stepEdit;
    private TextView movePosView;
    private Handler uiHandler;
    private Runnable repeatTask;
    private int repDx;
    private int repDy;
    private Button startBtn;
    private Button stopBtn;
    private TextView naviHint;
    private TextView statusView;
    private TextView heroStatus;
    private TextView logView;

    /** 屏幕适配参数：onCreate 探测一次，全程复用（决定分栏、列数、触控尺寸）。 */
    private HudLayout ui;
    /** 实时状态指示条：副屏 / 画布 / 导航 / 服务四项，由刷新节拍更新。 */
    private HudStatusBar statusBar;
    /** 实时状态刷新节拍；onResume 启动、onPause 停止。 */
    private Runnable tickTask;
    /** 实时状态刷新间隔（毫秒）。 */
    private static final long TICK_MS = 1000L;

    /** 探测报告：后台线程产出、主线程与后台按钮都要读，故加 volatile。 */
    private volatile Probe.Report lastReport;

    /** 绑定期间置真：抑制 setChecked 反弹成写入（读回来的值只回填、不落盘）。 */
    private boolean binding;
    /** 探测请求序号：只让最新一次探测结果回填状态卡，避免并发乱序覆盖。 */
    private final AtomicInteger scanSeq = new AtomicInteger();
    /** 后台维护按钮防重入，避免连点叠加多个导出/探测子进程。 */
    private final AtomicBoolean workerRunning = new AtomicBoolean(false);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 先探测屏幕特征：分栏、列数、触控尺寸、字号缩放都由它决定
        ui = HudLayout.from(this);
        setTitle("华阳 HUD 多屏控制");
        uiHandler = new Handler(Looper.getMainLooper());
        naviFeed = new NaviStateFeed(this);
        naviFeed.setListener(this);
        setContentView(buildUi());
        getWindow().getDecorView().setBackgroundColor(HudTheme.BG_WINDOW);
        refreshNaviState(naviFeed.inNavi());
        refreshAll();
        ControlLog.i("UI", "屏幕适配：" + ui.describe());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 打开控制页即接入全局收帧（幂等）：此后即使退到后台，帧也不再断
        AmapFrameReceiver.attach(this);
        // 控制页在前台时，隐藏可能挂在主屏（预览 / overlay）上的画布，
        // 避免 HUD 悬浮条压住控制面板开关；真副屏画布不受影响
        HudBridge.setCanvasHidden(true);
        naviFeed.register();
        refreshNaviState(naviFeed.inNavi());
        startTicker();
    }

    @Override
    protected void onPause() {
        // 页面不可见即停掉按住连走，避免退后台后画布仍在持续位移
        stopRepeat();
        stopTicker();
        // 离开控制页即恢复主屏画布可见
        HudBridge.setCanvasHidden(false);
        naviFeed.unregister();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        // 兜底：onPause 未到达时仍保证注销，避免接收器泄漏。
        stopRepeat();
        stopTicker();
        HudBridge.setCanvasHidden(false);
        naviFeed.unregister();
        super.onDestroy();
    }

    /* ==================== 实时状态指示 ==================== */

    /** 启动实时状态刷新：周期更新副屏 / 画布 / 导航 / 服务四项。 */
    private void startTicker() {
        if (uiHandler == null) {
            return;
        }
        if (tickTask == null) {
            tickTask = new Runnable() {
                @Override
                public void run() {
                    updateLiveStatus();
                    if (uiHandler != null && tickTask != null) {
                        uiHandler.postDelayed(tickTask, TICK_MS);
                    }
                }
            };
        }
        uiHandler.removeCallbacks(tickTask);
        uiHandler.post(tickTask);
    }

    private void stopTicker() {
        if (uiHandler != null && tickTask != null) {
            uiHandler.removeCallbacks(tickTask);
        }
    }

    /** 把最新状态写进顶部指示条：数据来自助手桥接与最近一次环境探测。 */
    private void updateLiveStatus() {
        if (statusBar == null) {
            return;
        }
        boolean found = hudDisplayFound();
        boolean attached = HudBridge.canvasAttached();
        boolean navi = naviFeed != null && naviFeed.inNavi();
        String svc = safe(HudBridge.status());
        boolean svcOk = !svc.contains("未");
        statusBar.setState(0, "副屏", found ? "已发现" : "未发现",
                found ? HudStatusBar.LV_OK : HudStatusBar.LV_WARN);
        statusBar.setState(1, "画布", attached ? "投屏中" : "已收起",
                attached ? HudStatusBar.LV_OK : HudStatusBar.LV_IDLE);
        statusBar.setState(2, "导航", navi ? "进行中" : "未导航",
                navi ? HudStatusBar.LV_INFO : HudStatusBar.LV_IDLE);
        statusBar.setState(3, "服务", svcOk ? "运行中" : "未启动",
                svcOk ? HudStatusBar.LV_OK : HudStatusBar.LV_WARN);
    }

    /** 最近一次探测里是否发现 HUD 副屏。 */
    private boolean hudDisplayFound() {
        Probe.Report r = lastReport;
        if (r == null || r.displays == null) {
            return false;
        }
        for (Probe.DisplayInfo d : r.displays) {
            if (d.looksHud()) {
                return true;
            }
        }
        return false;
    }

    /* ==================== 界面构建 ==================== */

    /**
     * 界面主轴：按屏幕档位决定单栏堆叠或双栏并排。
     *
     * <p>12.3 英寸 1920x720 车机（超宽横屏）落"宽屏/超宽"档，六个分区摊到左右两栏
     * （左：设备状态 / 智能投屏 / 副屏布局；右：显示组件 / 系统工具 / 运行日志），
     * 大幅减少滚动；手机 / 平板竖屏维持单栏，行为与旧版一致。
     */
    private View buildUi() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(HudTheme.BG_WINDOW);
        page.setPadding(ui.pad, ui.pad, ui.pad, ui.dp(28));

        // 顶部通栏：品牌头部 + 实时状态指示条
        page.addView(buildHero());

        // 六个分区各自构建，再依档位分栏
        LinearLayout gStatus = buildStatusSection();
        LinearLayout gCtrl = buildControlSection();
        LinearLayout gCanvas = buildCanvasSection();
        LinearLayout gContent = buildContentSection();
        LinearLayout gMaint = buildMaintainSection();
        LinearLayout gLog = buildLogSection();

        if (ui.split) {
            LinearLayout cols = new LinearLayout(this);
            cols.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout left = column(false);
            left.addView(gStatus);
            left.addView(gCtrl);
            left.addView(gCanvas);
            LinearLayout right = column(true);
            right.addView(gContent);
            right.addView(gMaint);
            right.addView(gLog);
            cols.addView(left);
            cols.addView(right);
            page.addView(cols);
            ControlLog.i("UI", "双栏布局：左(状态/投屏/布局) 右(组件/工具/日志)");
        } else {
            page.addView(gStatus);
            page.addView(gCtrl);
            page.addView(gCanvas);
            page.addView(gContent);
            page.addView(gMaint);
            page.addView(gLog);
        }

        TextView footer = helperText("HUAYANG HUD  •  SMART DISPLAY SYSTEM");
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, ui.dp(18), 0, ui.dp(4));
        page.addView(footer);

        ScrollView scroller = new ScrollView(this);
        scroller.setFillViewport(true);
        scroller.setClipToPadding(false);
        scroller.setBackgroundColor(HudTheme.BG_WINDOW);
        scroller.addView(page);
        return scroller;
    }

    /** 双栏布局的一栏：等高权重；右栏留出栏间距。 */
    private LinearLayout column(boolean right) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        int half = ui.gutter / 2;
        lp.leftMargin = right ? half : 0;
        lp.rightMargin = right ? 0 : half;
        col.setLayoutParams(lp);
        return col;
    }

    /** 顶部品牌头部 + 实时状态指示条（通栏）。 */
    private View buildHero() {
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        int hp = ui.dp(18);
        hero.setPadding(hp, hp, hp, hp);
        hero.setBackground(HudTheme.roundStroke(this, HudTheme.BG_CARD, 20f,
                HudTheme.DIVIDER));

        TextView eyebrow = new TextView(this);
        eyebrow.setText("HUAYANG  /  SMART COCKPIT");
        eyebrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(10));
        eyebrow.setLetterSpacing(0.12f);
        eyebrow.setTextColor(HudTheme.ACCENT);
        hero.addView(eyebrow);

        TextView title = new TextView(this);
        title.setText("HUD 控制中心");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(25));
        title.setTextColor(HudTheme.TEXT_MAIN);
        title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
        title.setPadding(0, ui.dp(7), 0, 0);
        hero.addView(title);

        TextView sub = new TextView(this);
        sub.setText("多屏显示 · 导航联动 · 智能座舱");
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(12));
        sub.setTextColor(HudTheme.TEXT_SUB);
        sub.setPadding(0, ui.dp(5), 0, ui.dp(12));
        hero.addView(sub);

        // 实时状态指示条：副屏 / 画布 / 导航 / 服务
        statusBar = new HudStatusBar(this);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hero.addView(statusBar, slp);
        return hero;
    }

    /** 01 设备状态：环境探测摘要。 */
    private LinearLayout buildStatusSection() {
        LinearLayout gStatus = section("01", "设备状态", "DEVICE STATUS");
        statusView = new TextView(this);
        statusView.setText("正在检测显示设备与 HUD 服务…");
        statusView.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(12));
        statusView.setTextColor(HudTheme.TEXT_BODY);
        statusView.setLineSpacing(dp(4), 1.05f);
        statusView.setPadding(dp(12), dp(10), dp(12), dp(10));
        statusView.setBackground(HudTheme.round(this, HudTheme.BG_FIELD, 12f));
        gStatus.addView(statusView);
        return gStatus;
    }

    /** 02 智能投屏：总开关 / 自动投屏 / 自动出场。 */
    private LinearLayout buildControlSection() {
        LinearLayout gCtrl = section("02", "智能投屏", "HUD CONTROL");
        buildEnableRow(gCtrl);
        addDivider(gCtrl);
        buildAutoStartRow(gCtrl);
        addDivider(gCtrl);
        buildAutoShowRow(gCtrl);
        return gCtrl;
    }

    /** 03 副屏布局：目标屏与坐标 / 方向微调 / 主操作。 */
    private LinearLayout buildCanvasSection() {
        LinearLayout gCanvas = section("03", "副屏布局", "DISPLAY & POSITION");
        buildCanvasRow(gCanvas);
        buildMovePad(gCanvas);
        buildNaviRow(gCanvas);
        return gCanvas;
    }

    /** 04 显示组件：内容开关网格，列数随屏幕档位。 */
    private LinearLayout buildContentSection() {
        LinearLayout gContent = section("04", "显示组件", "HUD WIDGETS");
        gContent.addView(helperText("选择需要显示在副屏上的信息组件，修改后即时生效。"));
        gContent.addView(grid(buildWidgetGrid(), ui.columns));
        return gContent;
    }

    /** 05 系统工具：维护与诊断按钮。 */
    private LinearLayout buildMaintainSection() {
        LinearLayout gMaint = section("05", "系统工具", "TOOLS & DIAGNOSTICS");
        gMaint.addView(twoColumn(buildMaintainGrid()));
        return gMaint;
    }

    /** 06 运行日志：滚动回显。 */
    private LinearLayout buildLogSection() {
        LinearLayout gLog = section("06", "运行日志", "SYSTEM LOG");
        logView = new TextView(this);
        logView.setText("等待运行记录…");
        logView.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(10));
        logView.setTextColor(HudTheme.TEXT_LOG);
        logView.setTypeface(android.graphics.Typeface.MONOSPACE);
        logView.setLineSpacing(dp(3), 1f);
        logView.setPadding(dp(12), dp(12), dp(12), dp(12));
        logView.setBackground(HudTheme.round(this, HudTheme.BG_FIELD, 12f));
        logView.setMovementMethod(new ScrollingMovementMethod());
        gLog.addView(logView);
        return gLog;
    }

    private TextView helperText(String value) {
        TextView tv = new TextView(this);
        tv.setText(value);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(11));
        tv.setTextColor(HudTheme.TEXT_SUB);
        tv.setPadding(0, dp(3), 0, dp(8));
        return tv;
    }

    private void addDivider(LinearLayout parent) {
        View line = new View(this);
        line.setBackgroundColor(HudTheme.DIVIDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lp.topMargin = ui.gutter / 2;
        lp.bottomMargin = ui.gutter / 2;
        parent.addView(line, lp);
    }

    /** 总开关：直接映射助手 hud_on 的启停，切换即时生效、无需重启。 */
    private void buildEnableRow(LinearLayout root) {
        enableSwitch = new HudSwitch(this);
        enableSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean checked) {
                if (binding) {
                    return;
                }
                applySetting(HudSettings.K_ENABLE, checked ? "1" : "0");
                refreshNaviState(naviFeed.inNavi());
            }
        });
        root.addView(switchRow("HUD 总开关", "副屏启停，切换即时生效", enableSwitch));
    }

    /** 打开高德即自动投屏开关：映射助手 auto_start，切换后高德界面一到前台即开场。 */
    private void buildAutoStartRow(LinearLayout root) {
        autoStartSwitch = new HudSwitch(this);
        autoStartSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean checked) {
                if (binding) {
                    return;
                }
                applySetting(HudSettings.K_AUTO_START, checked ? "1" : "0");
            }
        });
        root.addView(switchRow("打开高德即自动投屏", "高德界面一到前台即自动开场", autoStartSwitch));
    }

    /** 导航开始自动出场开关：映射助手 auto_show，切换后导航一开始即自动出场。 */
    private void buildAutoShowRow(LinearLayout root) {
        autoShowSwitch = new HudSwitch(this);
        autoShowSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean checked) {
                if (binding) {
                    return;
                }
                applySetting(HudSettings.K_AUTO_SHOW, checked ? "1" : "0");
            }
        });
        root.addView(switchRow("导航开始自动出场", "导航开始时自动展开副屏", autoShowSwitch));
    }

    /** 目标屏与画布坐标：三格横排，并排一个应用按钮，避免误触即写。 */
    private void buildCanvasRow(LinearLayout root) {
        LinearLayout posRow = new LinearLayout(this);
        posRow.setOrientation(LinearLayout.HORIZONTAL);
        posRow.setPadding(0, dp(10), 0, dp(2));
        displayEdit = numField("-1", "-2 预览 / -1 自动");
        canvasXEdit = numField("0", "0");
        canvasYEdit = numField("0", "0");
        posRow.addView(labeled("目标屏 id (-2 主屏一角 / -1 自动)", displayEdit));
        posRow.addView(labeled("画布 X", canvasXEdit));
        posRow.addView(labeled("画布 Y", canvasYEdit));
        root.addView(posRow);
        root.addView(helperText("无副屏的平板：填 -2，HUD 只占主屏一角 480×240，其他画面继续显示；填 -1 自动找副屏，找不到时同样落到主屏一角。"));

        root.addView(actionButton("应用屏幕与坐标", new Runnable() {
            @Override
            public void run() {
                applyCanvas();
            }
        }));
    }

    /**
     * 方向微调区：四向按钮 + 步长 + 复位。
     *
     * 手填坐标不好试位置，这里改成"按键即挪"：每按一次按步长平移一格，
     * 按住则连走。每次都直接写助手 canvas_x / canvas_y，由 Cfg.put 触发的
     * relayout 立刻重排副屏浮层，所见即所得。
     */
    private void buildMovePad(LinearLayout root) {
        LinearLayout pad = new LinearLayout(this);
        pad.setOrientation(LinearLayout.VERTICAL);
        pad.setPadding(0, dp(8), 0, 0);

        // 3×3 方向盘：上行 ↑；中行 ← 坐标回显 →；下行 ↓。
        pad.addView(padRow(spacer(), moveButton("↑", 0, -1), spacer()));

        movePosView = new TextView(this);
        movePosView.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(13));
        movePosView.setGravity(Gravity.CENTER);
        movePosView.setTextColor(HudTheme.TEXT_BODY);
        LinearLayout mid = new LinearLayout(this);
        mid.setOrientation(LinearLayout.HORIZONTAL);
        mid.addView(moveButton("←", -1, 0));
        mid.addView(movePosView, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        mid.addView(moveButton("→", 1, 0));
        pad.addView(mid);

        pad.addView(padRow(spacer(), moveButton("↓", 0, 1), spacer()));
        root.addView(pad);

        // 步长越小越好对准；按住可连续微调，故默认 20 px 兼顾快慢。
        LinearLayout opt = new LinearLayout(this);
        opt.setOrientation(LinearLayout.HORIZONTAL);
        stepEdit = numField(String.valueOf(STEP_DEFAULT), "步长 px");
        opt.addView(labeled("单次步长 (px)", stepEdit));
        opt.addView(actionButton("复位到 0,0", new Runnable() {
            @Override
            public void run() {
                applyPos(0, 0);
            }
        }));
        root.addView(opt);

        updateMovePosLabel(HudBridge.getCanvasX(getApplicationContext()),
                HudBridge.getCanvasY(getApplicationContext()));
    }

    private LinearLayout padRow(View a, View b, View c) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.addView(a);
        row.addView(b);
        row.addView(c);
        return row;
    }

    private View spacer() {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return v;
    }

    /** 单个方向键：按下即走一格，按住连走，抬手/取消立即停。 */
    private Button moveButton(String label, final int dx, final int dy) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(20));
        b.setTextColor(HudTheme.TEXT_MAIN);
        b.setBackground(HudTheme.buttonPad(this));
        b.setStateListAnimator(null);
        // 方向盘按键做得比普通按钮更高：行车中盲按时容错更大
        int h = ui.touchMin * 3 / 2;
        b.setMinHeight(h);
        b.setMinimumHeight(h);
        b.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        b.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent e) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        v.setPressed(true);
                        moveBy(dx, dy);        // 按下就走，不必等长按
                        startRepeat(dx, dy);   // 按住则持续走
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.setPressed(false);
                        stopRepeat();
                        return true;
                    default:
                        return false;
                }
            }
        });
        return b;
    }

    /** 按步长平移：起点优先取输入框，缺省回落助手实际值，越界即夹紧。 */
    private void moveBy(int dx, int dy) {
        Context app = getApplicationContext();
        int step = stepPx();
        int baseX = HudSettings.parseInt(text(canvasXEdit, ""), HudBridge.getCanvasX(app));
        int baseY = HudSettings.parseInt(text(canvasYEdit, ""), HudBridge.getCanvasY(app));
        applyPos(clamp(baseX + dx * step), clamp(baseY + dy * step));
    }

    /** 写入新坐标：一次提交两个键，助手 relayout 即时把浮层挪过去。 */
    private void applyPos(int x, int y) {
        Context app = getApplicationContext();
        Map<String, String> vals = new LinkedHashMap<String, String>();
        vals.put(HudSettings.K_CANVAS_X, String.valueOf(x));
        vals.put(HudSettings.K_CANVAS_Y, String.valueOf(y));
        int ok = HudSettings.apply(app, vals);
        // 写入失败时回显真实值，避免输入框与实际画布位置脱节
        if (ok == vals.size()) {
            syncPosFields(x, y);
        } else {
            syncPosFields(HudBridge.getCanvasX(app), HudBridge.getCanvasY(app));
        }
        ControlLog.i("UI", "微调坐标 -> " + x + "," + y
                + "（步长 " + stepPx() + "，写入 " + ok + "/2）");
        echoLog();
    }

    private void syncPosFields(int x, int y) {
        canvasXEdit.setText(String.valueOf(x));
        canvasYEdit.setText(String.valueOf(y));
        updateMovePosLabel(x, y);
    }

    private void updateMovePosLabel(int x, int y) {
        if (movePosView != null) {
            movePosView.setText("X=" + x + "　Y=" + y);
        }
    }

    private int stepPx() {
        int s = HudSettings.parseInt(text(stepEdit, String.valueOf(STEP_DEFAULT)), STEP_DEFAULT);
        return clamp(s, STEP_MIN, STEP_MAX);
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : (v > hi ? hi : v);
    }

    private static int clamp(int v) {
        return clamp(v, -COORD_LIMIT, COORD_LIMIT);
    }

    /** 按住开始连走：首格已在 ACTION_DOWN 走出，这里只负责后续节拍。 */
    private void startRepeat(int dx, int dy) {
        stopRepeat();
        repDx = dx;
        repDy = dy;
        repeatTask = new Runnable() {
            @Override
            public void run() {
                moveBy(repDx, repDy);
                if (repeatTask != null && uiHandler != null) {
                    uiHandler.postDelayed(repeatTask, REPEAT_MS);
                }
            }
        };
        uiHandler.postDelayed(repeatTask, REPEAT_MS);
    }

    private void stopRepeat() {
        if (repeatTask != null && uiHandler != null) {
            uiHandler.removeCallbacks(repeatTask);
            repeatTask = null;
        }
    }

    /** 主操作：开场 / 收场，单行等权；下方只读提示当前副屏与服务状态。 */
    private void buildNaviRow(LinearLayout root) {
        LinearLayout naviRow = new LinearLayout(this);
        naviRow.setOrientation(LinearLayout.HORIZONTAL);
        naviRow.setPadding(0, dp(10), 0, 0);
        startBtn = primaryButton("手动开场", HudTheme.GREEN, new Runnable() {
            @Override
            public void run() {
                naviFeed.feedStart();
                ControlLog.i("UI", "点击手动开场");
                refreshNaviState(naviFeed.inNavi());
            }
        });
        stopBtn = primaryButton("手动收场", HudTheme.RED, new Runnable() {
            @Override
            public void run() {
                naviFeed.feedEnd();
                ControlLog.i("UI", "点击手动收场");
                refreshNaviState(naviFeed.inNavi());
            }
        });
        LinearLayout.LayoutParams slp = (LinearLayout.LayoutParams) startBtn.getLayoutParams();
        slp.rightMargin = dp(6);
        naviRow.addView(startBtn);
        naviRow.addView(stopBtn);
        root.addView(naviRow);

        naviHint = new TextView(this);
        naviHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(11));
        naviHint.setTextColor(HudTheme.TEXT_SUB);
        naviHint.setPadding(0, dp(8), 0, 0);
        root.addView(naviHint);
    }

    /** 内容开关网格：项数取自 HudSettings.WIDGET_IDS，与协议单一来源一致。 */
    private View[] buildWidgetGrid() {
        String[] ids = HudSettings.WIDGET_IDS;
        View[] views = new View[ids.length];
        for (int i = 0; i < ids.length; i++) {
            views[i] = widgetToggle(ids[i]);
        }
        return views;
    }

    private CheckBox widgetToggle(final String widgetId) {
        CheckBox cb = new CheckBox(this);
        cb.setText(widgetLabel(widgetId));
        cb.setTag(widgetId);
        cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(13));
        cb.setTextColor(HudTheme.chipText());
        cb.setGravity(Gravity.CENTER);
        cb.setSingleLine(true);
        cb.setMinimumHeight(ui.touchMin);
        cb.setPadding(dp(8), dp(10), dp(8), dp(10));
        cb.setBackground(HudTheme.chip(this));
        cb.setButtonDrawable(HudTheme.transparent());
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton b, boolean checked) {
                if (binding) {
                    return;
                }
                applySetting(HudSettings.widgetKey(widgetId), checked ? "1" : "0");
            }
        });
        widgetToggles.put(widgetId, cb);
        return cb;
    }

    /** 维护区：探测与导出要起子进程走后台，面板与清日志在主线程即可。 */
    private View[] buildMaintainGrid() {
        return new View[]{
                actionButton("重新探测", new Runnable() {
                    @Override
                    public void run() {
                        rescanAsync();
                    }
                }),
                actionButton("打开原生多屏设置", new Runnable() {
                    @Override
                    public void run() {
                        HudActions.openNativePanel(HudControlActivity.this);
                    }
                }),
                workerButton("导出诊断报告", new Runnable() {
                    @Override
                    public void run() {
                        exportAsync();
                    }
                }),
                actionButton("清空日志", new Runnable() {
                    @Override
                    public void run() {
                        ControlLog.clear();
                        echoLog();
                    }
                }),
        };
    }

    private static String widgetLabel(String widgetId) {
        String name = WIDGET_LABELS.get(widgetId);
        return name != null ? name : widgetId;
    }

    /** 分区卡片：深色圆角容器，标题用强调色；返回其内部供追加内容。 */
    private LinearLayout section(String number, String text, String english) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(HudTheme.roundStroke(this, HudTheme.BG_CARD, 18f,
                HudTheme.DIVIDER));
        card.setPadding(dp(15), dp(14), dp(15), dp(15));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = ui.gutter;
        card.setLayoutParams(lp);

        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.setGravity(Gravity.CENTER_VERTICAL);

        TextView index = new TextView(this);
        index.setText(number);
        index.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(11));
        index.setTextColor(HudTheme.ACCENT);
        index.setTypeface(index.getTypeface(), android.graphics.Typeface.BOLD);
        index.setGravity(Gravity.CENTER);
        index.setBackground(HudTheme.round(this, HudTheme.BG_RAISED, 8f));
        index.setPadding(dp(8), dp(6), dp(8), dp(6));
        heading.addView(index);

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setPadding(dp(10), 0, 0, 0);
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(15));
        title.setTextColor(HudTheme.TEXT_MAIN);
        title.setTypeface(title.getTypeface(), android.graphics.Typeface.BOLD);
        titles.addView(title);

        TextView caption = new TextView(this);
        caption.setText(english);
        caption.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(9));
        caption.setTextColor(HudTheme.TEXT_SUB);
        caption.setLetterSpacing(0.10f);
        caption.setPadding(0, dp(2), 0, 0);
        titles.addView(caption);
        heading.addView(titles);
        card.addView(heading);

        View line = new View(this);
        line.setBackgroundColor(HudTheme.DIVIDER);
        LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lineLp.topMargin = dp(12);
        lineLp.bottomMargin = dp(7);
        card.addView(line, lineLp);
        return card;
    }

    /** 开关行：左侧标题 + 描述，右侧自绘开关；行高按屏幕档位放大，整行点按即切换。 */
    private LinearLayout switchRow(String title, String desc, final HudSwitch sw) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(2), dp(9), dp(2), dp(9));
        row.setMinimumHeight(ui.touchMin);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(14));
        t.setTextColor(HudTheme.TEXT_MAIN);
        col.addView(t);
        if (desc != null) {
            TextView d = new TextView(this);
            d.setText(desc);
            d.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(11));
            d.setTextColor(HudTheme.TEXT_SUB);
            d.setPadding(0, dp(2), 0, 0);
            col.addView(d);
        }
        row.addView(col, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // 开关本体较小，外面套一层触控垫，点按右端也可切换
        LinearLayout holder = new LinearLayout(this);
        holder.setOrientation(LinearLayout.HORIZONTAL);
        holder.setGravity(Gravity.CENTER_VERTICAL);
        holder.setMinimumHeight(ui.touchMin);
        holder.setPadding(ui.gutter / 2, 0, ui.gutter / 2, 0);
        holder.addView(sw);
        row.addView(holder);

        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sw.setChecked(!sw.isChecked());
            }
        });
        return row;
    }

    private View labeled(String text, EditText field) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(4);
        lp.rightMargin = dp(4);
        col.setLayoutParams(lp);
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        tv.setTextColor(HudTheme.TEXT_SUB);
        tv.setPadding(dp(2), 0, 0, dp(4));
        col.addView(tv);
        col.addView(field);
        return col;
    }

    private EditText numField(String def, String hint) {
        EditText et = new EditText(this);
        et.setText(def);
        et.setHint(hint);
        et.setHintTextColor(HudTheme.TEXT_SUB);
        et.setTextColor(HudTheme.TEXT_MAIN);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(14));
        et.setGravity(Gravity.CENTER);
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        et.setBackground(HudTheme.roundStroke(this, HudTheme.BG_FIELD, 10f, HudTheme.DIVIDER));
        et.setMinimumHeight(ui.touchMin);
        et.setPadding(dp(8), dp(11), dp(8), dp(11));
        et.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return et;
    }

    /** 主线程动作按钮：用于写设置、发广播、清日志。 */
    private Button actionButton(String text, final Runnable action) {
        Button b = secondaryButton(text);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                action.run();
            }
        });
        return b;
    }

    /** 后台动作按钮：用于探测、导出报告这类要起子进程的动作。 */
    private Button workerButton(String text, final Runnable action) {
        Button b = secondaryButton(text);
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!workerRunning.compareAndSet(false, true)) {
                    return;
                }
                new Thread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            action.run();
                        } finally {
                            workerRunning.set(false);
                        }
                    }
                }, "hud-worker").start();
            }
        });
        return b;
    }

    /** 次要按钮统一样式：抬升层圆角底 + 水波；高度按屏幕档位放大到触控目标。 */
    private Button secondaryButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(13));
        b.setTextColor(HudTheme.TEXT_BODY);
        b.setBackground(HudTheme.buttonSecondary(this));
        b.setStateListAnimator(null);
        b.setMinHeight(ui.touchMin);
        b.setMinimumHeight(ui.touchMin);
        b.setPadding(dp(10), dp(12), dp(10), dp(12));
        return b;
    }

    private Button primaryButton(String text, int color, final Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, ui.sp(15));
        b.setTextColor(Color.WHITE);
        b.setBackground(HudTheme.buttonPrimary(this, color));
        b.setStateListAnimator(null);
        b.setMinHeight(ui.touchMin);
        b.setMinimumHeight(ui.touchMin);
        b.setPadding(0, dp(14), 0, dp(14));
        b.setLayoutParams(new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 不开线程：链路最终进助手 Model.onAmap（含回调），须在主线程。
                action.run();
            }
        });
        return b;
    }

    /** 两列网格（维护区沿用）。 */
    private View twoColumn(View[] items) {
        return grid(items, 2);
    }

    /**
     * 自适应网格：按列数把控件排成若干行，末行不足补空占位保持列宽一致。
     *
     * <p>列数由 {@link HudLayout#columns} 决定——车机 1920 横屏取 4 列、
     * 平板取 3 列、手机取 2 列，同一套代码在不同屏宽下自动换列。
     */
    private View grid(View[] items, int columns) {
        int cols = Math.max(1, columns);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row = null;
        int filled = 0;
        for (int i = 0; i < items.length; i++) {
            if (filled == 0) {
                row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.topMargin = dp(8);
                row.setLayoutParams(rlp);
                col.addView(row);
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            // 列间距由左右各半的 gutter 形成，保持首尾与卡片边缘对齐
            lp.leftMargin = filled == 0 ? 0 : ui.gutter / 2;
            lp.rightMargin = filled == cols - 1 ? 0 : ui.gutter / 2;
            items[i].setLayoutParams(lp);
            row.addView(items[i]);
            filled++;
            if (filled == cols) {
                filled = 0;
            }
        }
        if (filled != 0 && row != null) {
            for (int k = filled; k < cols; k++) {
                View pad = new View(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lp.leftMargin = ui.gutter / 2;
                pad.setLayoutParams(lp);
                row.addView(pad);
            }
        }
        return col;
    }

    /* ==================== 写入：统一走主线程 ==================== */

    /**
     * 写一项界面设置。键到助手键的翻译在 {@link HudSettings} 内完成，
     * 本类只负责触发与回显。
     */
    private void applySetting(String key, String val) {
        boolean ok = HudSettings.write(getApplicationContext(), key, val);
        if (ok) {
            ControlLog.i("UI", "已写入 " + key + "=" + val);
        } else {
            ControlLog.w("UI", "写入失败 " + key + "=" + val + "（助手未并入或键未登记）");
        }
        echoLog();
    }

    /** 批量写屏幕与坐标：一次提交，并校验范围避免画布被移出可视区。 */
    private void applyCanvas() {
        int disp = HudSettings.parseInt(text(displayEdit, "-1"), -1);
        int cx = HudSettings.parseInt(text(canvasXEdit, "0"), 0);
        int cy = HudSettings.parseInt(text(canvasYEdit, "0"), 0);
        if (disp < HudProtocol.DISPLAY_PREVIEW_MAIN || disp > 63
                || cx < -4096 || cx > 4096 || cy < -4096 || cy > 4096) {
            ControlLog.w("UI", "屏幕或坐标超出允许范围（display -2~63，坐标 -4096~4096），未写入");
            echoLog();
            return;
        }
        Map<String, String> vals = new LinkedHashMap<String, String>();
        vals.put(HudSettings.K_DISPLAY, String.valueOf(disp));
        vals.put(HudSettings.K_CANVAS_X, String.valueOf(cx));
        vals.put(HudSettings.K_CANVAS_Y, String.valueOf(cy));
        HudSettings.apply(getApplicationContext(), vals);
        refreshNaviState(naviFeed.inNavi());
        echoLog();
    }

    /* ==================== 读取与刷新 ==================== */

    /** 主线程调用：读助手当前值回填界面，并起一次后台环境探测。 */
    private void refreshAll() {
        bindValues(HudSettings.read(getApplicationContext()));
        echoLog();
        rescanAsync();
    }

    /** 后台重扫环境，只回填最新一次请求的结果。 */
    private void rescanAsync() {
        final int seq = scanSeq.incrementAndGet();
        final HudControlActivity self = this;
        new Thread(new Runnable() {
            @Override
            public void run() {
                final Probe.Report rep = Probe.scan();
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (self.isFinishing() || seq != scanSeq.get()) {
                            return;
                        }
                        bindStatus(rep);
                        echoLog();
                    }
                });
            }
        }, "hud-scan").start();
    }

    /** 后台导出诊断报告，完成后回主线程刷新日志。 */
    private void exportAsync() {
        final HudControlActivity self = this;
        Probe.Report rep = lastReport;
        if (rep == null) {
            ControlLog.w("UI", "尚无探测结果，先点“重新探测”");
        } else {
            HudActions.exportReport(rep);
        }
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (!self.isFinishing()) {
                    echoLog();
                }
            }
        });
    }

    /** 把助手当前值回填到控件；期间抑制监听器，避免回填被当成用户写入。 */
    private void bindValues(Map<String, String> cur) {
        binding = true;
        try {
            enableSwitch.setChecked(HudSettings.truthy(cur.get(HudSettings.K_ENABLE)));
            autoStartSwitch.setChecked(HudSettings.truthy(cur.get(HudSettings.K_AUTO_START)));
            autoShowSwitch.setChecked(HudSettings.truthy(cur.get(HudSettings.K_AUTO_SHOW)));
            for (Map.Entry<String, CheckBox> e : widgetToggles.entrySet()) {
                String key = HudSettings.widgetKey(e.getKey());
                e.getValue().setChecked(HudSettings.truthy(cur.get(key)));
            }
            setIf(cur, HudSettings.K_DISPLAY, displayEdit);
            setIf(cur, HudSettings.K_CANVAS_X, canvasXEdit);
            setIf(cur, HudSettings.K_CANVAS_Y, canvasYEdit);
            updateMovePosLabel(HudSettings.parseInt(cur.get(HudSettings.K_CANVAS_X), 0),
                    HudSettings.parseInt(cur.get(HudSettings.K_CANVAS_Y), 0));
        } finally {
            binding = false;
        }
    }

    private static void setIf(Map<String, String> cur, String key, EditText et) {
        String v = cur.get(key);
        if (v != null && !et.getText().toString().equals(v)) {
            et.setText(v);
        }
    }

    private void bindStatus(Probe.Report rep) {
        if (rep == null) {
            return;
        }
        lastReport = rep;
        // 状态条由刷新节拍驱动；探测完成时立即推一次，省得等下一个节拍
        updateLiveStatus();
        StringBuilder sb = new StringBuilder();
        sb.append("root=").append(rep.root)
                .append("　显示数=").append(rep.displays.size())
                .append("　HUD屏=").append(rep.hasHudDisplay() ? "疑似存在" : "未发现").append('\n');
        List<Probe.DisplayInfo> ds = rep.displays;
        for (int i = 0; i < ds.size() && i < 6; i++) {
            sb.append("  ").append(ds.get(i)).append('\n');
        }
        sb.append(rep.amapState);
        statusView.setText(sb.toString());
    }

    /* ==================== 导航态联动 ==================== */

    /** 导航态变化回调（自动边沿或手动操作都会走到这里）。 */
    @Override
    public void onNaviChanged(final boolean inNavi) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                refreshNaviState(inNavi);
            }
        });
    }

    /** 副屏按钮可用性以真实画布挂载态为准，提示同时区分「导航态」与「画布态」。 */
    private void refreshNaviState(boolean in) {
        if (startBtn == null) {
            return;
        }
        boolean attached = HudBridge.canvasAttached();
        startBtn.setEnabled(!attached);
        stopBtn.setEnabled(attached);
        naviHint.setText("导航=" + (in ? "进行中" : "未导航")
                + "　当前副屏=" + (attached ? "已展开" : "已收起")
                + "　|　服务=" + safe(HudBridge.status()));
    }

    /* ==================== 小工具 ==================== */

    private void echoLog() {
        if (logView != null) {
            logView.setText(ControlLog.dump());
        }
    }

    private static String text(EditText et, String def) {
        String s = et.getText().toString().trim();
        return s.isEmpty() ? def : s;
    }

    private static String safe(String s) {
        return s == null || s.isEmpty() ? "(未知)" : s;
    }

    private int dp(int v) {
        float d = getResources().getDisplayMetrics().density;
        return Math.round(v * d);
    }
}
