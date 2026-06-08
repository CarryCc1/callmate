#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT_DIR"

export CALLMATE_HOST="${CALLMATE_HOST:-0.0.0.0}"
export CALLMATE_PORT="${CALLMATE_PORT:-8080}"

echo "Starting CallMate backend on http://${CALLMATE_HOST}:${CALLMATE_PORT}"
echo "For Android emulator, use backend URL: http://10.0.2.2:${CALLMATE_PORT}"
echo "For a real phone, use your Mac LAN IP, for example: http://192.168.x.x:${CALLMATE_PORT}"
echo

python3 -m backend.callmate_adapter.server
