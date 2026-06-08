#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "== CallMate 环境检查 =="

if command -v python3 >/dev/null 2>&1; then
  echo "[ok] python3: $(python3 --version)"
else
  echo "[missing] 后端需要 python3"
fi

if command -v java >/dev/null 2>&1 && java -version >/tmp/callmate_java_check.log 2>&1; then
  echo "[ok] java: $(head -n 1 /tmp/callmate_java_check.log)"
else
  echo "[missing] Android 构建需要 Java Runtime/JDK"
fi

if command -v gradle >/dev/null 2>&1; then
  echo "[ok] gradle: $(gradle -v | sed -n '3p' | xargs)"
else
  echo "[info] 未找到 gradle 命令。Android Studio 通常仍可用自带工具打开和同步项目。"
fi

if command -v adb >/dev/null 2>&1; then
  echo "[ok] adb: $(adb version | sed -n '1p')"
else
  echo "[info] PATH 中未找到 adb。可安装 Android Studio platform-tools，或直接使用 Android Studio 的设备管理器。"
fi

echo
echo "项目目录：$ROOT_DIR"
