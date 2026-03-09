#!/usr/bin/env bash
set -euo pipefail

stop_pid_file() {
  local name="$1"
  local pid_file="$2"

  if [[ -f "$pid_file" ]]; then
    local pid
    pid=$(cat "$pid_file")
    if kill -0 "$pid" 2>/dev/null; then
      kill "$pid"
      echo "Stopped $name (pid $pid)"
    else
      echo "$name pid file exists, but process is not running: $pid"
    fi
    rm -f "$pid_file"
  fi
}

stop_port() {
  local name="$1"
  local port="$2"
  local pids
  pids=$(lsof -tiTCP:"$port" -sTCP:LISTEN 2>/dev/null || true)
  if [[ -n "$pids" ]]; then
    # shellcheck disable=SC2086
    kill $pids
    echo "Stopped $name on port $port"
  fi
}

stop_pid_file "user-service" ".run/user-service.pid"
stop_pid_file "post-service" ".run/post-service.pid"
stop_pid_file "router" ".run/router.pid"

stop_port "user-service" 8081
stop_port "post-service" 8082
stop_port "router" 4000
stop_port "router health check" 8088
