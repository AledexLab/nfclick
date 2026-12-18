#!/usr/bin/env bash
# Время запуска приложения (от docker compose up до первого 200 на /)
set -euo pipefail
docker compose stop app >/dev/null
START=$(date +%s.%N)
docker compose up -d app >/dev/null
until curl -sf -o /dev/null http://localhost:8080/; do sleep 0.2; done
END=$(date +%s.%N)
echo "startup_seconds=$(echo "$END - $START" | bc)"
