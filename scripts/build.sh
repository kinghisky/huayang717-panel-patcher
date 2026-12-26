#!/usr/bin/env bash
# =============================================================================
# build.sh —— 华阳 7.1.7 官方包适配构建
#
#   基包：华阳 7.1.7 官方包（com.autonavi.amapauto / 7.1.7.601234）
#   产出：开启车道显示 + 并入多屏控制面板（含三指手势入口）的可安装包
#
# 用法：
#   bash scripts/build.sh <基包.apk>
#
# 可选环境变量：
#   JAVA_HOME    JDK17 根目录
#   BUILD_TOOLS  build-tools 目录（需含 d8 / zipalign / apksigner）
#   PLATFORM     android-34/android.jar 路径
#   PYTHON       python3 解释器路径
# =============================================================================
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PY="${PYTHON:-python3}"

log() { printf '[%s] %s\n' "$(date +%H:%M:%S)" "$*"; }
die() { printf '[错误] %s\n' "$*" >&2; exit 2; }

# ---------- 0. 参数 ----------------------------------------------------------
BASE="${1:-${BASE_APK:-}}"
if [ -z "$BASE" ] || [ ! -f "$BASE" ]; then
  die "用法: bash scripts/build.sh <基包.apk>（华阳 7.1.7 官方包）"
fi
BASE="$(cd "$(dirname "$BASE")" && pwd)/$(basename "$BASE")"

# ---------- 1. 读配置 --------------------------------------------------------
cfg() {
  "$PY" - "$ROOT/config/pipeline.json" "$1" <<'PY'
import json, sys
d = json.load(open(sys.argv[1], encoding="utf-8"))
cur = d
for k in sys.argv[2].split("."):
    cur = cur[k]
print(cur)
PY
}

WORK="$ROOT/$(cfg paths.work)"
DIST="$ROOT/$(cfg paths.dist)"
UNPACK="$ROOT/$(cfg paths.unpack_dir)"
UNSIGNED="$ROOT/$(cfg paths.unsigned_apk)"
ALIGNED="$ROOT/$(cfg paths.aligned_apk)"
OUT="$ROOT/$(cfg paths.output_apk)"
KEY="$ROOT/$(cfg sign.key)"
CERT="$ROOT/$(cfg sign.cert)"

MAIN_DEX="$ROOT/$(cfg modules.main_dex)"
PANEL_DEX="$ROOT/$(cfg modules.panel_dex)"
CTRL_JAVA="$ROOT/$(cfg modules.control_java)"
LANE_JSON="$ROOT/$(cfg modules.lane_json)"

# ---------- 2. 工具链探测 ----------------------------------------------------
detect_jdk() {
  local d
  if [ -n "${JAVA_HOME:-}" ] && [ -x "$JAVA_HOME/bin/javac" ]; then echo "$JAVA_HOME"; return 0; fi
  for d in /usr/lib/jvm/* /opt/*jdk* "/opt/android"/*jdk* "$HOME"/*jdk*; do
    [ -x "$d/bin/javac" ] && { echo "$d"; return 0; }
  done
  return 1
}
detect_bt() {
  local b
  if [ -n "${BUILD_TOOLS:-}" ] && [ -x "$BUILD_TOOLS/apksigner" ]; then echo "$BUILD_TOOLS"; return 0; fi
  for b in "${ANDROID_SDK_ROOT:-/nonexistent}"/build-tools/* \
           "${ANDROID_HOME:-/nonexistent}"/build-tools/* \
           /opt/android*/build-tools/* /opt/*/build-tools/*; do
    [ -x "$b/apksigner" ] && { echo "$b"; return 0; }
  done
  return 1
}

JDK="$(detect_jdk || true)"
[ -n "$JDK" ] || die "未找到 JDK17，请设置 JAVA_HOME"
BT="$(detect_bt || true)"
[ -n "$BT" ] || die "未找到 build-tools，请设置 BUILD_TOOLS"

PLATFORM="${PLATFORM:-}"
if [ ! -f "$PLATFORM" ]; then
  PLATFORM=""
  for p in "${ANDROID_SDK_ROOT:-/nonexistent}"/platforms/android-34/android.jar \
           "${ANDROID_HOME:-/nonexistent}"/platforms/android-34/android.jar; do
    [ -f "$p" ] && { PLATFORM="$p"; break; }
  done
fi
[ -f "$PLATFORM" ] || die "未找到 android.jar，请设置 PLATFORM"

for f in "$MAIN_DEX" "$PANEL_DEX" "$LANE_JSON" "$KEY" "$CERT" \
         "$ROOT/prebuilt/libAutoHelper.so" "$ROOT/prebuilt/libc++_shared.so"; do
  [ -f "$f" ] || die "缺少素材: $f"
done

log "JDK         : $JDK"
log "build-tools : $BT"
log "android.jar : $PLATFORM"

# ---------- 3. 校验基包 ------------------------------------------------------
WANT="$(cfg base.md5)"
ACT="$(md5sum "$BASE" | awk '{print $1}')"
log "基包        : $BASE"
log "基包 MD5    : $ACT"
[ "$ACT" = "$WANT" ] || die "基包 MD5 不匹配（期望 $WANT）；请确认使用的是华阳 7.1.7 官方包"

# ---------- 4. 解包 ----------------------------------------------------------
log "STEP 1/6 解包基包"
rm -rf "$UNPACK"
mkdir -p "$WORK" "$DIST"
"$PY" "$ROOT/tools/apk_unpack.py" "$BASE" "$UNPACK"
[ -f "$UNPACK/AndroidManifest.xml" ] || die "解包失败：未生成 AndroidManifest.xml"

# ---------- 5. 编译控制页 dex -------------------------------------------------
log "STEP 2/6 编译控制页 dex"
CT="$(mktemp -d)"
trap 'rm -rf "$CT"' EXIT
mkdir -p "$CT/classes" "$CT/dex"
find "$CTRL_JAVA" -name '*.java' | sort > "$CT/sources.txt"
[ -s "$CT/sources.txt" ] || die "未找到控制页源码: $CTRL_JAVA"
"$JDK/bin/javac" -source 8 -target 8 -encoding UTF-8 -nowarn \
  -bootclasspath "$PLATFORM" -classpath "$PLATFORM" \
  -d "$CT/classes" @"$CT/sources.txt"
# shellcheck disable=SC2046
"$BT/d8" --min-api 21 --lib "$PLATFORM" --output "$CT/dex" \
  $(find "$CT/classes" -name '*.class')
log "  控制页 dex: $(stat -c%s "$CT/dex/classes.dex") 字节"

# ---------- 6. 装配 overlay ---------------------------------------------------
log "STEP 3/6 装配 overlay"
mkdir -p "$UNPACK/lib/arm64-v8a" "$UNPACK/assets/res/HmiRes"
cp "$MAIN_DEX"  "$UNPACK/classes.dex"
cp "$PANEL_DEX" "$UNPACK/classes2.dex"
cp "$CT/dex/classes.dex" "$UNPACK/classes3.dex"
cp "$ROOT/prebuilt/libAutoHelper.so" "$UNPACK/lib/arm64-v8a/"
cp "$ROOT/prebuilt/libc++_shared.so" "$UNPACK/lib/arm64-v8a/"
cp "$LANE_JSON" "$UNPACK/assets/res/HmiRes/MultipleScreen.json"
log "  dex 3 个 / so $(ls "$UNPACK/lib/arm64-v8a" | wc -l) 个"

log "STEP 4/6 注入清单组件"
"$PY" "$ROOT/tools/axml_edit.py" "$UNPACK/AndroidManifest.xml" "$UNPACK/AndroidManifest.xml.inj"
mv -f "$UNPACK/AndroidManifest.xml.inj" "$UNPACK/AndroidManifest.xml"

# ---------- 7. 重打包 --------------------------------------------------------
log "STEP 5/6 重打包"
"$PY" "$ROOT/tools/apk_repack.py" "$UNPACK" "$UNSIGNED" --from "$BASE"

# ---------- 8. 对齐 + 签名 ----------------------------------------------------
log "STEP 6/6 对齐 + 签名"
export PATH="$JDK/bin:$PATH"
"$BT/zipalign" -p -f 4 "$UNSIGNED" "$ALIGNED"
"$BT/apksigner" sign --key "$KEY" --cert "$CERT" \
  --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true \
  --out "$OUT" "$ALIGNED"
"$BT/apksigner" verify --print-certs "$OUT"

log "完成: $OUT ($(stat -c%s "$OUT") 字节)"
log "安装: adb install -r \"$OUT\""
