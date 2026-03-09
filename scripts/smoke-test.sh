#!/usr/bin/env bash
set -euo pipefail

query='{"query":"{ posts { id title author { id name username } } }"}'
response=$(curl -s http://localhost:4000/ -H 'content-type: application/json' --data "$query")

echo "$response"

echo "$response" | grep 'Ada Lovelace' >/dev/null
echo "$response" | grep 'Grace Hopper' >/dev/null
