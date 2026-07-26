#!/usr/bin/env bash
# 整体启动：backend (store-server) + frontend (Vite)
# 若检测到已在运行，先停止旧进程再重新启动
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
LOG_DIR="${ROOT_DIR}/.run/logs"
PID_DIR="${ROOT_DIR}/.run/pids"
BACKEND_JAR="${ROOT_DIR}/backend/store-server/target/store-server-1.0.0-SNAPSHOT.jar"

BACKEND_PORT="${BACKEND_PORT:-8080}"
FRONTEND_PORT="${FRONTEND_PORT:-5173}"
BACKEND_HEALTH_URL="http://127.0.0.1:${BACKEND_PORT}/api/health"
MAX_WAIT_SECONDS="${MAX_WAIT_SECONDS:-120}"

mkdir -p "${LOG_DIR}" "${PID_DIR}"

stop_pid_file() {
  local name="$1"
  local pid_file="${PID_DIR}/${name}.pid"
  if [[ ! -f "${pid_file}" ]]; then
    return 0
  fi
  local pid
  pid="$(cat "${pid_file}")"
  if kill -0 "${pid}" 2>/dev/null; then
    echo "[start] ${name} 已在运行 (PID ${pid})，正在停止..."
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

wait_http() {
  local url="$1"
  local label="$2"
  local max="$3"
  local pid_file="${4:-}"
  local elapsed=0
  echo -n "[start] 等待 ${label} 就绪"
  until curl -sf "${url}" >/dev/null 2>&1; do
    if [[ -n "${pid_file}" && -f "${pid_file}" ]]; then
      local pid
      pid="$(cat "${pid_file}")"
      if ! kill -0 "${pid}" 2>/dev/null; then
        echo ""
        echo "[start] ${label} 进程已退出 (PID ${pid})，启动失败"
        return 1
      fi
    fi
    if (( elapsed >= max )); then
      echo ""
      echo "[start] 等待 ${label} 超时 (${max}s)，请检查: ${url}"
      return 1
    fi
    echo -n "."
    sleep 1
    elapsed=$((elapsed + 1))
  done
  echo " OK (${elapsed}s)"
}

# ---------- 后端 ----------
stop_pid_file "backend"

if [[ "$(uname)" == "Darwin" ]]; then
  export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 17 2>/dev/null || true)}"
fi
if [[ -z "${JAVA_HOME:-}" ]]; then
  echo "[start] 请设置 JAVA_HOME 为 JDK 17"
  exit 1
fi

echo "[start] 构建后端..."
BUILD_START=$(date +%s)
(cd "${ROOT_DIR}/backend" && mvn -q package -DskipTests -pl store-server -am)
echo "[start] 后端构建完成 ($(( $(date +%s) - BUILD_START ))s)"

if [[ ! -f "${BACKEND_JAR}" ]]; then
  echo "[start] 未找到后端 JAR: ${BACKEND_JAR}"
  exit 1
fi

echo "[start] 启动后端 (端口 ${BACKEND_PORT})..."
: > "${LOG_DIR}/backend.log"
nohup "${JAVA_HOME}/bin/java" -jar "${BACKEND_JAR}" \
  --server.port="${BACKEND_PORT}" \
  >> "${LOG_DIR}/backend.log" 2>&1 &
echo $! > "${PID_DIR}/backend.pid"

if ! wait_http "${BACKEND_HEALTH_URL}" "后端" "${MAX_WAIT_SECONDS}" "${PID_DIR}/backend.pid"; then
  echo "[start] 后端启动失败，日志: ${LOG_DIR}/backend.log"
  tail -n 30 "${LOG_DIR}/backend.log" || true
  exit 1
fi

# ---------- 前端 ----------
stop_pid_file "frontend"

if [[ ! -d "${ROOT_DIR}/frontend/node_modules" ]]; then
  echo "[start] 安装前端依赖..."
  (cd "${ROOT_DIR}/frontend" && npm install)
fi

echo "[start] 启动前端 Vite (端口 ${FRONTEND_PORT})..."
: > "${LOG_DIR}/frontend.log"
(
  cd "${ROOT_DIR}/frontend"
  nohup npm run dev -- --host 127.0.0.1 --port "${FRONTEND_PORT}" \
    > "${LOG_DIR}/frontend.log" 2>&1 &
  echo $! > "${PID_DIR}/frontend.pid"
)

if ! wait_http "http://127.0.0.1:${FRONTEND_PORT}/" "前端" 60 "${PID_DIR}/frontend.pid"; then
  echo "[start] 前端启动失败，日志: ${LOG_DIR}/frontend.log"
  tail -n 30 "${LOG_DIR}/frontend.log" || true
  exit 1
fi

cat <<EOF

========================================
  线上商城 Demo 已启动
========================================
  前端页面   http://127.0.0.1:${FRONTEND_PORT}
  Swagger    http://127.0.0.1:${BACKEND_PORT}/swagger-ui.html
  健康检查   ${BACKEND_HEALTH_URL}
  H2 控制台  http://127.0.0.1:${BACKEND_PORT}/h2-console

  日志目录   ${LOG_DIR}
  停止服务   ./scripts/stop.sh
========================================
EOF
