#!/usr/bin/env bash
set -euo pipefail

OUT="results/lab3-grpc"
PREFIX="lab3-grpc-benchmark-20261220-2205"
PHASE_FILE="$OUT/current_phase.csv"
ORIGINAL_TRANSPORT="$(docker inspect nfclick_app-app-1 \
  --format '{{range .Config.Env}}{{println .}}{{end}}' 2>/dev/null \
  | sed -n 's/^TAGSCAN_TRANSPORT=//p' | head -n 1)"
ORIGINAL_TRANSPORT="${ORIGINAL_TRANSPORT:-rest}"
mkdir -p "$OUT"

cleanup() {
  local cleanup_status=0
  if [[ -n "${STATS_PID:-}" ]]; then
    kill "$STATS_PID" 2>/dev/null || true
    wait "$STATS_PID" 2>/dev/null || true
  fi
  rm -f "$PHASE_FILE"
  if ! docker compose exec -T db psql -v ON_ERROR_STOP=1 -U nfclick -d nfclick \
      -c "DELETE FROM scans_table WHERE idempotency_key LIKE '${PREFIX}-%';"; then
    echo "Failed to clean up Lab 3 benchmark rows with prefix ${PREFIX}." >&2
    cleanup_status=1
  fi
  if ! TAGSCAN_TRANSPORT="$ORIGINAL_TRANSPORT" docker compose up -d --no-deps app; then
    echo "Failed to restore TAGSCAN_TRANSPORT=${ORIGINAL_TRANSPORT}." >&2
    cleanup_status=1
  fi
  return "$cleanup_status"
}
trap cleanup EXIT

docker compose build app tagscan-service
docker compose up -d --no-deps app tagscan-service
for attempt in $(seq 1 60); do
  if curl -fsS --max-time 2 http://localhost:8081/api/scans >/dev/null 2>&1; then
    break
  fi
  sleep 2
done
curl -fsS --max-time 5 http://localhost:8081/api/scans >/dev/null

docker compose exec -T db psql -v ON_ERROR_STOP=1 -U nfclick -d nfclick \
  -c "DELETE FROM scans_table WHERE idempotency_key LIKE '${PREFIX}-%';" >/dev/null

echo "timestamp,protocol,records,vus,container,cpu_percent,memory_usage" > "$OUT/docker_stats.csv"
printf 'idle,0,0\n' > "$PHASE_FILE"
(
  while [[ -f "$PHASE_FILE" ]]; do
    IFS=, read -r protocol records vus < "$PHASE_FILE" || true
    timestamp="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
    stats="$(docker stats --no-stream --format '{{.Name}}|{{.CPUPerc}}|{{.MemUsage}}' 2>/dev/null || true)"
    while IFS='|' read -r container cpu memory; do
      [[ -n "$container" ]] && printf '%s,%s,%s,%s,%s,%s,%s\n' \
        "$timestamp" "$protocol" "$records" "$vus" "$container" "$cpu" "$memory" \
        >> "$OUT/docker_stats.csv"
    done <<< "$stats"
    sleep 1
  done
) &
STATS_PID=$!

insert_rows() {
  local start="$1"
  local end="$2"
  docker compose exec -T db psql -v ON_ERROR_STOP=1 -U nfclick -d nfclick \
    -c "INSERT INTO scans_table (tag_uid, device_id, scan_date, idempotency_key)
        SELECT 'lab3-' || lpad(i::text, 8, '0'),
               'grpc-bench-reader',
               CURRENT_TIMESTAMP,
               '${PREFIX}-' || i
        FROM generate_series(${start}, ${end}) AS i;" >/dev/null
}

run_dataset() {
  local rows="$1"
  local protocol vus
  for protocol in rest grpc; do
    for vus in 1 4; do
      run_measurement "$protocol" "$rows" "$vus"
    done
  done
}

run_measurement() {
  local protocol="$1"
  local rows="$2"
  local vus="$3"
  local name="${protocol}_rows${rows}_vus${vus}"
  printf '%s,%s,%s\n' "$protocol" "$rows" "$vus" > "$PHASE_FILE"
  echo "== $name =="
  k6 run \
    -e PROTOCOL="$protocol" \
    -e VUS="$vus" \
    -e ITERATIONS_PER_VU=10 \
    --summary-export "$OUT/${name}_summary.json" \
    loadtest/measure_tagscan_protocols.js \
    > "$OUT/${name}_k6.log" 2>&1
}

run_gateway_comparisons() {
  local transport="$1"
  local rows vus protocol
  protocol="${transport}-gateway"
  TAGSCAN_TRANSPORT="$transport" docker compose up -d --no-deps --force-recreate app
  for attempt in $(seq 1 60); do
    if curl -fsS --max-time 2 http://localhost:8080/ >/dev/null 2>&1; then
      break
    fi
    sleep 2
  done
  curl -fsS --max-time 5 http://localhost:8080/ >/dev/null
  for rows in 10 1000 10000; do
    docker compose exec -T db psql -v ON_ERROR_STOP=1 -U nfclick -d nfclick \
      -c "DELETE FROM scans_table WHERE idempotency_key LIKE '${PREFIX}-%';" >/dev/null
    insert_rows 1 "$rows"
    for vus in 1 4; do
      run_measurement "$protocol" "$rows" "$vus"
    done
  done
}

insert_rows 1 10
run_dataset 10
insert_rows 11 1000
run_dataset 1000
insert_rows 1001 10000
run_dataset 10000
run_gateway_comparisons rest
run_gateway_comparisons grpc

python3 loadtest/summarize_grpc.py "$OUT"
echo "Готово: результаты в $OUT"
