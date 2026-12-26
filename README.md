# huayang717-panel-patcher

华阳 **7.1.7 官方版**（`com.autonavi.amapauto` / `7.1.7.601234`）的应用层适配工程：在官方包上**开启车道显示**并**并入多屏控制面板（含三指手势入口）**；面板模块已做**华阳对等替换**——把安波福平台专有后端逐项换成华阳车机承担同一功能的原生实现，不是整包生搬。

不改系统分区、不刷 QNX、不替换原厂资源，纯应用层改动，可直接覆盖安装、卸载即回滚。

> 面板对等替换的逐项对照见 [`docs/华阳对等替换说明.md`](docs/华阳对等替换说明.md)。

---

## 一、基包

| 项 | 值 |
|---|---|
| 包名 | `com.autonavi.amapauto` |
| versionName | `7.1.7.601234` |
| versionCode | `16011481` |
| 文件大小 | 236,335,490 字节 |
| MD5 | `649e576974faf716466fabec1f9811dd` |
| 原厂签名 | v1（原厂密钥） |

## 二、本包改了哪 4 处

1. **三指手势入口**：在基类 `pd`（`BaseNativeActivity`）的 `dispatchTouchEvent` 方法开头注入 `GestureBridge.onTouch`，三指按住约 2~3 秒稳定呼出控制页；返回 true 时直接 `return 1`，否则原样走 `invoke-super` 与原有 `try/catch SecurityException`。注入形态与 9.5 主线 `kc` 逐字一致。
2. **车道显示开启**：`assets/res/HmiRes/MultipleScreen.json` 中 `IsLaneVisiable` 由 0 置 1，95 处全部置 1（对应 `UiConfigWidgetGuideMode/Mode3~5`、`UiConfigWidgetPreviewMode3`、`UiConfigWidgetCruiseMode4~5` 等被引用项）。
3. **多屏控制面板**：新增 `classes2.dex`（`autohelper` 多屏面板模块，含手势栈）与 `classes3.dex`（`com.huayang.hudcontrol` 控制页）；`AndroidManifest.xml` 注入 1 个 Activity / 3 个 Receiver / 1 个 Provider / 1 个 Service 与 3 项权限。
4. **原生库**：新增 `libAutoHelper.so` 及基包内缺失的运行依赖 `libc++_shared.so`。
5. **面板华阳对等替换**：面板模块内部的安波福专有后端已逐项替换为华阳对等实现 —— HUD 判定改由本工程助手承担；油耗 / 车速脉冲注入改走华阳通道；车速读取改读华阳车控属性 `ASAS_CAR_SPEED`；大灯主题跟随由华阳系统接管；三指切屏交还华阳系统多屏运动服务。`settings` 内安波福车速 / 油耗调用点已清零（原 6 处 → 0 处）。

## 三、与原包逐条差异

| 条目 | 原包 | 本包 |
|---|---|---|
| `classes.dex` | 6,462,264 字节 / 6,476 类 | 6,614,124 字节（注入手势入口） |
| `classes2.dex` | 无 | 1,125,492 字节（面板模块，851 类） |
| `classes3.dex` | 无 | 99,868 字节（控制页，64 类） |
| `lib/arm64-v8a/*.so` | 70 个 | 72 个（+`libAutoHelper.so`、+`libc++_shared.so`） |
| `assets/res/HmiRes/MultipleScreen.json` | 车道 95 处为 0 | 车道 95 处为 1 |
| `AndroidManifest.xml` | 36,140 字节 | 39,140 字节 |
| 签名 | v1 | 平台密钥 v1 + v2 + v3 |

注入的清单组件：

- Activity：`com.huayang.hudcontrol.HudControlActivity`
- Receiver：`HudControlReceiver`、`AmapFrameReceiver`、`HudBootReceiver`
- Provider：`HudAutoStartProvider`，authority `com.autonavi.amapauto.hud.autostart`（与原包 4 个 authority 均不冲突）
- Service：`autohelper.floatmap.FloatMapControlService`
- 权限：`RECEIVE_BOOT_COMPLETED`、`RECORD_AUDIO`、`android.car.permission.CAR_VENDOR_EXTENSION`

## 四、签名

用平台测试密钥（AOSP test-keys）签名，v1 + v2 + v3 全开。证书 SHA-256 指纹：

```
C8:A2:E9:BC:59:7C:2F:B6:DC:66:BE:E2:93:FC:13:F2:FC:47:EC:77:BC:6B:2B:0D:52:C1:1F:51:19:2A:B8
```

与 9.5 主线三个阶段包同一套密钥，可与它们互相覆盖安装。

## 五、目录结构

```
huayang717-panel-patcher/
├── config/pipeline.json          构建配置（基包指纹、路径、签名、模块清单）
├── prebuilt/
│   ├── classes_main_patched.dex  已注入手势入口的主 dex（6,476 类）
│   ├── panel_classes2.dex        autohelper 多屏面板模块
│   ├── libAutoHelper.so          面板模块原生库
│   ├── libc++_shared.so          libAutoHelper 运行依赖
│   └── patched_pd.smali          注入后的 pd.smali（留档、可核对）
├── sources/controlpage/java/     控制页与助手源码（com.huayang.hudcontrol / hudhelper）
├── assets/MultipleScreen_lane_on.json   车道开启版多屏配置
├── tools/                        apk_unpack / apk_repack / axml_edit / patch_multiscreen_lane
├── scripts/
│   ├── build.sh                  一键构建
│   └── patch_pd.py               三指手势注入脚本（重建主 dex 用）
├── keys/                         平台签名密钥（platform.pk8 / platform.x509.pem）
└── docs/适配说明.md              逐处改动与重建方法
```

## 六、构建

```bash
export JAVA_HOME=/path/to/jdk-17
export BUILD_TOOLS=/path/to/build-tools/34.0.0
export PLATFORM=/path/to/platforms/android-34/android.jar
bash scripts/build.sh /path/to/hy717.apk
```

产物：`dist/huayang717_lane_panel_signed.apk`。脚本会先校验基包 MD5，不匹配直接中止。

## 七、安装与回滚

```bash
adb install -r dist/huayang717_lane_panel_signed.apk   # 覆盖安装
adb uninstall com.autonavi.amapauto                    # 卸载，再装回原厂包即回滚
```

首次启动后请在系统设置里授予麦克风权限（语音相关功能需要）。

> 覆盖安装前请先备份原厂包与用户数据；本包与原厂包同包名，无法与原厂签名包互装，需先卸载原厂包再安装。
