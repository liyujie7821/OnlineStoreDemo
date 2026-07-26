#!/usr/bin/env bash
# 停止整体项目（backend + frontend）
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PID_DIR="${ROOT_DIR}/.run/pids"

stop_pid_file() {
  local name="$1"
  local pid_file="${PID_DIR}/${name}.pid"
  if [[ ! -f "${pid_file}" ]]; then
    return 0
  fi
  local pid
  pid="$(cat "${pid_file}")"
  if kill -0 "${pid}" 2>/dev/null; then
    echo "[stop] 停止 ${name} (PID ${pid})..."
    # 先尝试优雅退出，再强杀子进程（npm/vite 场景）
    pkill -P "${pid}" 2>/dev/null || true
    kill "${pid}" 2>/dev/null || true
    for _ in $(seq 1 10); do
      kill -0 "${pid}" 2>/dev/null || break
      sleep 1
    done
    if kill -0 "${pid}" 2>/dev/null; then
      kill -9 "${pid}" 2>/dev/null || true
      pkill -9 -P "${pid}" 2>/dev/null || true
    fi
  fi
  rm -f "${pid_file}"
}

# 前端先停，避免代理报错
stop_pid_file "frontend"
stop_pid_file "backend"

echo "[stop] 全部服务已停止"
