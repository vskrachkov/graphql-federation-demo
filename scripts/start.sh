#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT_DIR"

mkdir -p .run

if [[ ! -x "${HOME}/.rover/bin/rover" ]]; then
  echo "Rover not found at ~/.rover/bin/rover"
  exit 1
fi

if [[ ! -x "./router/router" ]]; then
  echo "Router binary not found at ./router/router"
  exit 1
fi

./scripts/stop.sh >/dev/null 2>&1 || true

start_process() {
  local name="$1"
  local command="$2"
  local log_file="$3"
  local pid_file="$4"

  sh -c "$command" > "$log_file" 2>&1 &
  echo $! > "$pid_file"
  echo "Started $name (pid $(cat "$pid_file"))"
}

wait_for_url() {
  local name="$1"
  local url="$2"
  for _ in $(seq 1 60); do
    if curl -sf "$url" >/dev/null; then
      echo "$name is ready at $url"
      return 0
    fi
    sleep 2
  done

  echo "Timed out waiting for $name at $url"
  ./scripts/stop.sh >/dev/null 2>&1 || true
  return 1
}

start_process "user-service" "./gradlew :user-service:run" ".run/user-service.log" ".run/user-service.pid"
start_process "post-service" "./gradlew :post-service:run" ".run/post-service.log" ".run/post-service.pid"

wait_for_url "user-service SDL" "http://localhost:8081/sdl"
wait_for_url "post-service SDL" "http://localhost:8082/sdl"

APOLLO_ELV2_LICENSE=accept ~/.rover/bin/rover supergraph compose --config router/supergraph.yaml > router/supergraph.graphql

echo "Composed router/supergraph.graphql"

start_process "router" "./router/router -s router/supergraph.graphql -c router/router.yaml" ".run/router.log" ".run/router.pid"
wait_for_url "router health check" "http://localhost:8088/health"

echo "All services are running"
echo "GraphQL endpoint: http://localhost:4000/"
