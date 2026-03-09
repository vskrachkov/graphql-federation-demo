#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR=$(cd "$(dirname "$0")/.." && pwd)
cd "$ROOT_DIR"

cleanup() {
  ./scripts/stop.sh >/dev/null 2>&1 || true
}
trap cleanup EXIT

./scripts/start.sh

query='{"query":"{ posts { id title author { id name username } } }"}'
response=$(curl -s http://localhost:4000/ -H 'content-type: application/json' --data "$query")

echo "$response"

echo "$response" | grep 'Ada Lovelace' >/dev/null
echo "$response" | grep 'Grace Hopper' >/dev/null

echo "Smoke test passed"
