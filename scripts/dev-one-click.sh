#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

echo "== CallMate 一键本地启动检查 =="
echo

"$ROOT_DIR/scripts/doctor.sh"
echo

echo "== 运行后端测试 =="
"$ROOT_DIR/scripts/test-backend.sh"
echo

cat <<'EOF'
== 下一步 ==
后端测试已通过。启动后端：

  ./scripts/start-backend.sh

然后用 Android Studio 打开项目：

  File -> Open -> select this repository folder

Android App 里填写后端地址：

  - 模拟器：http://10.0.2.2:8080
  - 真机：http://<你的电脑局域网IP>:8080

测试 Android App 时，请保持后端终端一直运行。
EOF
