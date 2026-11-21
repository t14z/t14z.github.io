#!/usr/bin/env bash
# ============================================================
# build-jar.sh — 通用 Java 可执行 fat-jar 打包脚本
# ------------------------------------------------------------
# 放在工程根目录即可运行，换目录、换工程也能用：
#   * 以脚本所在目录为工程根，不写死任何绝对路径
#   * 自动探测 JDK（JAVA_HOME → PATH），兼容 Windows / Linux / macOS
#   * 自动发现 lib 目录下的依赖并全部打进同一个 jar（fat jar）
#   * 自动从 src/META-INF/MANIFEST.MF 读取 Main-Class
#   * 依赖中的 sources / javadoc 包自动跳过
#
# 用法：
#   ./build-jar.sh                          默认打包，覆盖根目录 tools.jar
#   ./build-jar.sh -o tools_new.jar         指定输出文件名（保留旧 jar）
#   ./build-jar.sh -m fun.yinwj.www.Main    手动指定主类
#   ./build-jar.sh -v                       打包后自动运行 help 验证
#   ./build-jar.sh -k                       保留临时构建目录，便于排查
#   ./build-jar.sh -s src -l lib            指定源码目录 / 依赖目录
#   ./build-jar.sh -h                       显示帮助
# ============================================================

set -euo pipefail

usage() {
  cat <<'EOF'
用法: ./build-jar.sh [选项]
  -o, --output NAME    输出 jar 名（默认 tools.jar，放工程根目录）
  -m, --main CLASS     主类全名（默认从 src/META-INF/MANIFEST.MF 读取）
  -s, --src DIR        源码目录（默认 src）
  -l, --lib DIR        依赖 jar 目录（默认 src/lib）
  -j, --jdk DIR        JDK 根目录（自动探测失败时手动指定）
  -v, --verify         打包后运行 help 命令验证
  -k, --keep           保留临时构建目录 .build-jar
  -h, --help           显示本帮助
EOF
}

# ---------- 1. 定位工程根目录 ----------
# pwd -W 在 Git Bash 下返回 Windows 风格路径（C:/...），避免原生 javac 不认 /c/...
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd -W 2>/dev/null || pwd)"

# ---------- 2. 默认配置 ----------
SRC_DIR="$SCRIPT_DIR/src"
LIB_DIR="$SCRIPT_DIR/src/lib"
OUT_NAME="tools.jar"
BUILD_DIR="$SCRIPT_DIR/.build-jar"
MAIN_CLASS=""
JDK_ROOT=""
VERIFY=0
KEEP_BUILD=0

while [ "$#" -gt 0 ]; do
  case "$1" in
    -o|--output) OUT_NAME="${2:?缺少输出文件名}"; shift 2 ;;
    -m|--main)   MAIN_CLASS="${2:?缺少主类名}"; shift 2 ;;
    -s|--src)    SRC_DIR="$2"; shift 2 ;;
    -l|--lib)    LIB_DIR="$2"; shift 2 ;;
    -j|--jdk)    JDK_ROOT="$2"; shift 2 ;;
    -v|--verify) VERIFY=1; shift ;;
    -k|--keep)   KEEP_BUILD=1; shift ;;
    -h|--help)   usage; exit 0 ;;
    *) echo "未知参数: $1"; usage; exit 1 ;;
  esac
done

abs_path() {
  case "$1" in
    /*|[A-Za-z]:/*) echo "$1" ;;
    *) echo "$SCRIPT_DIR/$1" ;;
  esac
}
SRC_DIR="$(abs_path "$SRC_DIR")"
LIB_DIR="$(abs_path "$LIB_DIR")"
OUT_PATH="$SCRIPT_DIR/$OUT_NAME"

# ---------- 3. 探测 JDK ----------
# 把各种路径写法统一转成 Git Bash 能访问、原生 javac 也认的 C:/... 形式
to_native_path() {
  if command -v cygpath >/dev/null 2>&1; then cygpath -m "$1"; else echo "$1"; fi
}
# 判断一个目录是否为有效 JDK 根（javac 必须存在）
is_jdk() { [ -f "$1/bin/javac" ] || [ -f "$1/bin/javac.exe" ]; }

JDK_BIN=""
candidates=()
[ -n "$JDK_ROOT" ] && candidates+=("$JDK_ROOT")                       # 命令行指定
[ -n "${JAVA_HOME:-}" ] && candidates+=("$JAVA_HOME")                 # 环境变量
jc="$(command -v javac 2>/dev/null || true)"                           # PATH
[ -n "$jc" ] && candidates+=("$(dirname "$(dirname "$jc")")")
# 兜底扫描：环境变量指向旧路径时也能找到真 JDK（覆盖常见 Windows 安装位置）
candidates+=(
  "/c/Program Files/Java"/jdk-*
  "/c/Program Files/Eclipse Adoptium"/jdk-*
  "/c/Program Files/Android/Android Studio/jbr"
  "$HOME/.jdks"/*
)
for c in "${candidates[@]}"; do
  c="$(to_native_path "$c")"
  if is_jdk "$c"; then JDK_BIN="$c/bin"; break; fi
done
if [ -z "$JDK_BIN" ]; then
  echo "错误：未找到 JDK，请用 -j 指定 JDK 根目录，或设置 JAVA_HOME" >&2
  exit 1
fi

JAVAC="$JDK_BIN/javac"; [ -x "$JAVAC.exe" ] && JAVAC="$JAVAC.exe"
JAR="$JDK_BIN/jar";     [ -x "$JAR.exe" ]     && JAR="$JAR.exe"
JAVA="$JDK_BIN/java";   [ -x "$JAVA.exe" ]    && JAVA="$JAVA.exe"

echo "工程目录: $SCRIPT_DIR"
echo "JDK     : $JDK_BIN"
echo "源码目录: $SRC_DIR"
echo "依赖目录: $LIB_DIR"

# ---------- 4. 自动读取主类 ----------
MF="$SRC_DIR/META-INF/MANIFEST.MF"
if [ -z "$MAIN_CLASS" ] && [ -f "$MF" ]; then
  MAIN_CLASS="$(sed -n 's/^Main-Class:[[:space:]]*//p' "$MF" | tr -d '\r' | head -1)"
fi
if [ -z "$MAIN_CLASS" ]; then
  echo "错误：未指定主类，请用 -m 指定或在 $MF 中写 Main-Class" >&2
  exit 1
fi
echo "主类    : $MAIN_CLASS"

# ---------- 5. 收集依赖 ----------
# Windows 原生 javac 用分号分隔 classpath，Unix 用冒号
SEP=':'
case "$(uname -s 2>/dev/null)" in
  MINGW*|MSYS*|CYGWIN*) SEP=';' ;;
esac
DEPS=()
while IFS= read -r -d '' j; do
  case "$j" in *sources*|*javadoc*) continue ;; esac
  DEPS+=("$(to_native_path "$j")")
done < <(find "$LIB_DIR" -maxdepth 1 -name '*.jar' -print0 2>/dev/null || true)
echo "依赖包  : ${#DEPS[@]} 个"

if [ "${#DEPS[@]}" -gt 0 ]; then
  CP="$(IFS="$SEP"; echo "${DEPS[*]}")"
  CP_ARGS=(-cp "$CP")
else
  CP_ARGS=()
fi

# ---------- 6. 准备构建目录 ----------
rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR/classes" "$BUILD_DIR/stage"

# ---------- 7. 编译源码 ----------
SOURCES=()
while IFS= read -r -d '' f; do SOURCES+=("$f"); done < <(find "$SRC_DIR" -name '*.java' -print0)
if [ "${#SOURCES[@]}" -eq 0 ]; then
  echo "错误：$SRC_DIR 下没有找到 .java 文件" >&2
  exit 1
fi
echo "编译    : ${#SOURCES[@]} 个源文件"
"$JAVAC" -encoding UTF-8 "${CP_ARGS[@]}" -d "$BUILD_DIR/classes" "${SOURCES[@]}"

# ---------- 8. 解包依赖，剔除各自的 META-INF（避免清单/签名冲突）----------
for j in "${DEPS[@]}"; do
  (cd "$BUILD_DIR/stage" && "$JAR" xf "$j")
  rm -rf "$BUILD_DIR/stage/META-INF"
done

# ---------- 9. 合并主程序 class，写清单 ----------
cp -r "$BUILD_DIR/classes/." "$BUILD_DIR/stage/"
printf 'Manifest-Version: 1.0\nMain-Class: %s\n\n' "$MAIN_CLASS" > "$BUILD_DIR/MANIFEST.MF"

# ---------- 10. 打包 fat jar ----------
(cd "$BUILD_DIR/stage" && "$JAR" cfm "$OUT_PATH" "$BUILD_DIR/MANIFEST.MF" .)
echo "完成    : $OUT_PATH ($(du -h "$OUT_PATH" | cut -f1))"

# ---------- 11. 可选验证 ----------
if [ "$VERIFY" = 1 ]; then
  echo "验证运行（help）:"
  "$JAVA" -Dfile.encoding=UTF-8 -jar "$OUT_PATH" help
fi

# ---------- 12. 清理临时目录 ----------
if [ "$KEEP_BUILD" = 0 ]; then
  rm -rf "$BUILD_DIR"
else
  echo "保留构建目录: $BUILD_DIR"
fi
