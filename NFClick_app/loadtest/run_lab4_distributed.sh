#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

COMPOSE=(docker compose -f docker-compose.yml -f docker-compose.lab4.yml)
RESULTS="results/lab4-distributed"
APP_URL="http://localhost:8080"
VUS="${VUS:-4}"
DURATION="${DURATION:-20s}"
SEED_ROWS="${SEED_ROWS:-500}"
ORIGINAL_TRANSPORT="${TAGSCAN_TRANSPORT:-rest}"
K6_PID=""
PARTITIONED=false
PAUSED_CONTAINER=""
DATA_SEEDED=false
LB_CONTAINER=""
MONITORING_WAS_RUNNING=false

mkdir -p "$RESULTS"

has_existing_measurements() {
    local artifact
    for artifact in "$RESULTS"/*; do
        [[ -f "$artifact" ]] || continue
        case "$artifact" in
            *.csv)
                if awk 'NR > 1 && /[^[:space:]]/ { found = 1 } END { exit !found }' "$artifact"; then
                    return 0
                fi
                ;;
            *)
                return 0
                ;;
        esac
    done
    return 1
}

if has_existing_measurements; then
    echo "Lab 4 result files already exist in $RESULTS; preserve or move them before a new run." >&2
    exit 1
fi

if ! command -v k6 >/dev/null 2>&1; then
    echo "k6 is required to run the Lab 4 benchmark." >&2
    exit 1
fi

if ! docker info >/dev/null 2>&1; then
    echo "Docker Engine is unavailable; start Docker Desktop before running the Lab 4 experiment." >&2
    exit 1
fi

echo "timestamp,replicas,container,cpu_pct,memory_usage" > "$RESULTS/docker_stats_raw.csv"

if [[ -n "$(docker compose --profile monitoring ps -q grafana 2>/dev/null || true)" ]]; then
    MONITORING_WAS_RUNNING=true
fi

cleanup() {
    local exit_code=$?
    if [[ -n "$K6_PID" ]] && kill -0 "$K6_PID" 2>/dev/null; then
        kill "$K6_PID" 2>/dev/null || true
        wait "$K6_PID" 2>/dev/null || true
    fi
    if [[ -n "$PAUSED_CONTAINER" ]]; then
        docker unpause "$PAUSED_CONTAINER" >/dev/null 2>&1 || true
    fi
    if [[ "$PARTITIONED" == true ]] && [[ -n "$LB_CONTAINER" ]]; then
        docker network connect --alias tagscan-lb nfclick-lab4-mesh "$LB_CONTAINER" 2>/dev/null || true
    fi
    TAGSCAN_TRANSPORT="$ORIGINAL_TRANSPORT" "${COMPOSE[@]}" up -d \
        app tagscan-service tagscan-2 tagscan-3 tagscan-4 tagscan-lb >/dev/null 2>&1 || true
    if [[ "$DATA_SEEDED" == true ]]; then
        "${COMPOSE[@]}" exec -T db psql -U nfclick -d nfclick -v ON_ERROR_STOP=1 \
            -c "DELETE FROM scans_table WHERE idempotency_key LIKE 'lab4-bench-%' OR idempotency_key LIKE 'lab4-protocol-%' OR idempotency_key = 'lab4-partition-probe';" \
            >/dev/null 2>&1 || true
    fi
    if [[ "$MONITORING_WAS_RUNNING" == true ]]; then
        "${COMPOSE[@]}" --profile monitoring up -d grafana benchmark-results >/dev/null 2>&1 || true
    fi
    exit "$exit_code"
}
trap cleanup EXIT

read_haproxy_stats() {
    "${COMPOSE[@]}" exec -T tagscan-lb wget -qO- "http://127.0.0.1:8404/$1"
}

utc_timestamp_ms() {
    python3 -c 'from datetime import datetime, timezone; print(datetime.now(timezone.utc).isoformat(timespec="milliseconds").replace("+00:00", "Z"))'
}

"${COMPOSE[@]}" up -d db
for attempt in $(seq 1 60); do
    if "${COMPOSE[@]}" exec -T db pg_isready -U nfclick -d nfclick >/dev/null 2>&1; then
        break
    fi
    if [[ "$attempt" == 60 ]]; then
        echo "PostgreSQL did not become ready." >&2
        exit 1
    fi
    sleep 1
done

existing_seed_rows=$("${COMPOSE[@]}" exec -T db psql -U nfclick -d nfclick -At \
    -c "SELECT count(*) FROM scans_table WHERE idempotency_key LIKE 'lab4-bench-%' OR idempotency_key LIKE 'lab4-protocol-%' OR idempotency_key = 'lab4-partition-probe';")
if [[ "$existing_seed_rows" != "0" ]]; then
    echo "Lab 4 test keys already exist; refusing to overwrite or delete them." >&2
    exit 1
fi

"${COMPOSE[@]}" stop grafana benchmark-results >/dev/null 2>&1 || true
"${COMPOSE[@]}" up -d --build app tagscan-service tagscan-2 tagscan-3 tagscan-4 tagscan-lb db
"${COMPOSE[@]}" up -d --force-recreate tagscan-lb

for attempt in $(seq 1 90); do
    if read_haproxy_stats stats >/dev/null 2>&1; then
        break
    fi
    if [[ "$attempt" == 90 ]]; then
        echo "HAProxy stats endpoint did not become ready." >&2
        exit 1
    fi
    sleep 1
done

for attempt in $(seq 1 90); do
    if curl -fsS --max-time 3 "$APP_URL/" >/dev/null 2>&1 \
        && curl -fsS --max-time 5 "$APP_URL/api/scans" >/dev/null 2>&1; then
        break
    fi
    if [[ "$attempt" == 90 ]]; then
        echo "Application gateway did not become ready." >&2
        exit 1
    fi
    sleep 1
done

"${COMPOSE[@]}" exec -T db psql -U nfclick -d nfclick -v ON_ERROR_STOP=1 \
    -c "INSERT INTO scans_table (tag_uid, device_id, scan_date, idempotency_key)
        SELECT 'LAB4-' || lpad(g::text, 8, '0'), 'lab4-benchmark', now(),
               'lab4-bench-' || g
        FROM generate_series(1, ${SEED_ROWS}) AS g;"
DATA_SEEDED=true

wait_for_replicas() {
    local expected="$1"
    for attempt in $(seq 1 180); do
        local active
        active=$(read_haproxy_stats 'stats;csv' \
            | grep -E '^tagscan_http_nodes,tagscan[1-4],' \
            | grep -c ',UP' || true)
        if [[ "$active" == "$expected" ]]; then
            return 0
        fi
        sleep 1
    done
    echo "Expected $expected healthy TagScan backends, found ${active:-0}." >&2
    return 1
}

warm_up_replicas() {
    local replicas="$1"
    local requests=$((replicas * 2))
    for request in $(seq 1 "$requests"); do
        curl -fsS --max-time 30 http://localhost:8082/api/scans >/dev/null
    done
}

run_load() {
    local replicas="$1"
    local run="$2"
    local label="scale_${replicas}_run${run}"
    local summary="$RESULTS/${label}_summary.json"
    local log="$RESULTS/${label}.log"

    k6 run \
        -e "APP_URL=$APP_URL" \
        -e "VUS=$VUS" \
        -e "DURATION=$DURATION" \
        -e "RUN_ID=$label" \
        --summary-export "$summary" \
        loadtest/lab4_distributed.js > "$log" 2>&1 &
    K6_PID=$!
    while kill -0 "$K6_PID" 2>/dev/null; do
        local timestamp
        timestamp=$(date -u +%Y-%m-%dT%H:%M:%SZ)
        docker stats --no-stream --format '{{.Name}},{{.CPUPerc}},{{.MemUsage}}' \
            | grep 'tagscan' | grep -v 'tagscan-lb' \
            | while IFS= read -r stat; do
                printf '%s,%s,%s\n' "$timestamp" "$replicas" "$stat"
            done >> "$RESULTS/docker_stats_raw.csv" || true
        sleep 1
    done
    wait "$K6_PID"
    K6_PID=""
}

for replicas in 1 2 4; do
    case "$replicas" in
        1) "${COMPOSE[@]}" stop tagscan-2 tagscan-3 tagscan-4 >/dev/null ;;
        2)
            "${COMPOSE[@]}" up -d tagscan-2 >/dev/null
            "${COMPOSE[@]}" stop tagscan-3 tagscan-4 >/dev/null
            ;;
        4) "${COMPOSE[@]}" up -d tagscan-2 tagscan-3 tagscan-4 >/dev/null ;;
    esac
    wait_for_replicas "$replicas"
    warm_up_replicas "$replicas"
    for run in 1 2; do
        echo "Measuring $replicas replicas, run $run..."
        run_load "$replicas" "$run"
    done
done

"${COMPOSE[@]}" up -d tagscan-2 tagscan-3 tagscan-4 >/dev/null
wait_for_replicas 4

for transport in rest grpc; do
    TAGSCAN_TRANSPORT="$transport" "${COMPOSE[@]}" up -d --force-recreate app >/dev/null
    for attempt in $(seq 1 180); do
        if curl -fsS --max-time 5 "$APP_URL/api/scans" >/dev/null 2>&1; then
            break
        fi
        if [[ "$attempt" == 180 ]]; then
            echo "$transport gateway did not become ready." >&2
            exit 1
        fi
        sleep 1
    done
    protocol_initial_status=$(curl -sS -o /dev/null -w '%{http_code}' --max-time 15 \
        -X POST "$APP_URL/api/scans" \
        -H 'Content-Type: application/json' \
        -H "Idempotency-Key: lab4-protocol-$transport" \
        -H "X-Request-ID: lab4-protocol-$transport" \
        -d '{"tag_uid":"LAB4-PROTOCOL","device_id":"lab4-protocol"}')
    protocol_replay_status=$(curl -sS -o /dev/null -w '%{http_code}' --max-time 15 \
        -X POST "$APP_URL/api/scans" \
        -H 'Content-Type: application/json' \
        -H "Idempotency-Key: lab4-protocol-$transport" \
        -H "X-Request-ID: lab4-protocol-$transport" \
        -d '{"tag_uid":"LAB4-PROTOCOL","device_id":"lab4-protocol"}')
    protocol_conflict_status=$(curl -sS -o /dev/null -w '%{http_code}' --max-time 15 \
        -X POST "$APP_URL/api/scans" \
        -H 'Content-Type: application/json' \
        -H "Idempotency-Key: lab4-protocol-$transport" \
        -H "X-Request-ID: lab4-protocol-conflict-$transport" \
        -d '{"tag_uid":"LAB4-OTHER","device_id":"lab4-protocol"}')
    protocol_rows=$("${COMPOSE[@]}" exec -T db psql -U nfclick -d nfclick -At \
        -c "SELECT count(*) FROM scans_table WHERE idempotency_key = 'lab4-protocol-$transport';")
    if [[ "$protocol_initial_status" != "201" && "$protocol_initial_status" != "504" ]] \
        || [[ "$protocol_replay_status" != "201" || "$protocol_conflict_status" != "409" \
        || "$protocol_rows" != "1" ]]; then
        echo "$transport idempotency check failed: HTTP $protocol_initial_status/$protocol_replay_status/$protocol_conflict_status, rows $protocol_rows." >&2
        exit 1
    fi
    echo "$transport register/replay/conflict: $protocol_initial_status/$protocol_replay_status/$protocol_conflict_status, rows=$protocol_rows"
done
TAGSCAN_TRANSPORT="$ORIGINAL_TRANSPORT" "${COMPOSE[@]}" up -d --force-recreate app >/dev/null
for attempt in $(seq 1 60); do
    if curl -fsS --max-time 5 "$APP_URL/api/scans" >/dev/null 2>&1; then
        break
    fi
    if [[ "$attempt" == 60 ]]; then
        echo "Gateway did not recover with its original transport." >&2
        exit 1
    fi
    sleep 1
done

slow_node_summary="$RESULTS/slow_node_summary.json"
k6 run \
    -e "APP_URL=$APP_URL" \
    -e "VUS=$VUS" \
    -e "DURATION=25s" \
    -e "RUN_ID=slow-node" \
    --summary-export "$slow_node_summary" \
    --out "json=$RESULTS/slow_node_timeline.json" \
    loadtest/lab4_distributed.js > "$RESULTS/slow_node.log" 2>&1 &
K6_PID=$!
sleep 5
PAUSED_CONTAINER=$("${COMPOSE[@]}" ps -q tagscan-2)
echo "event,time" > "$RESULTS/slow_node_events.csv"
docker pause "$PAUSED_CONTAINER" >/dev/null
printf 'node_paused,%s\n' "$(utc_timestamp_ms)" >> "$RESULTS/slow_node_events.csv"

for attempt in $(seq 1 30); do
    active=$(read_haproxy_stats 'stats;csv' \
        | grep -E '^tagscan_http_nodes,tagscan[1-4],' \
        | grep -c ',UP' || true)
    if [[ "$active" == "3" ]]; then
        printf 'node_excluded,%s\n' "$(utc_timestamp_ms)" >> "$RESULTS/slow_node_events.csv"
        break
    fi
    if [[ "$attempt" == 30 ]]; then
        echo "HAProxy did not exclude the unresponsive TagScan instance." >&2
        exit 1
    fi
    sleep 1
done

sleep 5
docker unpause "$PAUSED_CONTAINER" >/dev/null
printf 'node_resumed,%s\n' "$(utc_timestamp_ms)" >> "$RESULTS/slow_node_events.csv"
PAUSED_CONTAINER=""

for attempt in $(seq 1 60); do
    active=$(read_haproxy_stats 'stats;csv' \
        | grep -E '^tagscan_http_nodes,tagscan[1-4],' \
        | grep -c ',UP' || true)
    if [[ "$active" == "4" ]]; then
        printf 'node_healthy,%s\n' "$(utc_timestamp_ms)" >> "$RESULTS/slow_node_events.csv"
        break
    fi
    if [[ "$attempt" == 60 ]]; then
        echo "Unpaused TagScan instance did not return to the backend pool." >&2
        exit 1
    fi
    sleep 1
done
wait "$K6_PID"
K6_PID=""

failure_summary="$RESULTS/failure_summary.json"
k6 run \
    -e "APP_URL=$APP_URL" \
    -e "VUS=$VUS" \
    -e "DURATION=40s" \
    -e "RUN_ID=failure" \
    --summary-export "$failure_summary" \
    --out "json=$RESULTS/failure_timeline.json" \
    loadtest/lab4_distributed.js > "$RESULTS/failure.log" 2>&1 &
K6_PID=$!
sleep 5
echo "event,time" > "$RESULTS/failure_events.csv"
docker compose -f docker-compose.yml -f docker-compose.lab4.yml kill -s SIGKILL tagscan-2
printf 'instance_killed,%s\n' "$(utc_timestamp_ms)" >> "$RESULTS/failure_events.csv"

for attempt in $(seq 1 180); do
    active=$(read_haproxy_stats 'stats;csv' \
        | grep -E '^tagscan_http_nodes,tagscan[1-4],' \
        | grep -c ',UP' || true)
    if [[ "$active" == "4" ]]; then
        printf 'instance_healthy,%s\n' "$(utc_timestamp_ms)" >> "$RESULTS/failure_events.csv"
        if [[ "$attempt" -gt 30 ]]; then
            echo "Warning: replica recovery exceeded the locally chosen 30-second target." >&2
        fi
        break
    fi
    if [[ "$attempt" == 180 ]]; then
        echo "Killed TagScan instance did not recover within 180 seconds." >&2
        exit 1
    fi
    sleep 1
done
wait "$K6_PID"
K6_PID=""

LB_CONTAINER=$("${COMPOSE[@]}" ps -q tagscan-lb)
docker network disconnect nfclick-lab4-mesh "$LB_CONTAINER"
PARTITIONED=true
partition_status=$(curl -sS -o "$RESULTS/partition_response.txt" -w '%{http_code}' \
    --max-time 8 -X POST "$APP_URL/api/scans" \
    -H 'Content-Type: application/json' \
    -H 'Idempotency-Key: lab4-partition-probe' \
    -H 'X-Request-ID: lab4-partition-probe' \
    -d '{"tag_uid":"LAB4-PARTITION","device_id":"lab4-probe"}' || true)
partition_rows=$("${COMPOSE[@]}" exec -T db psql -U nfclick -d nfclick -At \
    -c "SELECT count(*) FROM scans_table WHERE idempotency_key = 'lab4-partition-probe';")
if [[ "$partition_status" != "503" && "$partition_status" != "504" ]] || [[ "$partition_rows" != "0" ]]; then
    echo "Partition policy check failed: HTTP $partition_status, stored rows $partition_rows." >&2
    exit 1
fi
docker network connect --alias tagscan-lb nfclick-lab4-mesh "$LB_CONTAINER"
PARTITIONED=false

for attempt in $(seq 1 30); do
    if curl -fsS --max-time 5 "$APP_URL/api/scans" >/dev/null 2>&1; then
        break
    fi
    if [[ "$attempt" == 30 ]]; then
        echo "Gateway did not recover after restoring the service network." >&2
        exit 1
    fi
    sleep 1
done

replay_status=$(curl -sS -o /dev/null -w '%{http_code}' --max-time 8 \
    -X POST "$APP_URL/api/scans" \
    -H 'Content-Type: application/json' \
    -H 'Idempotency-Key: lab4-partition-probe' \
    -H 'X-Request-ID: lab4-partition-probe' \
    -d '{"tag_uid":"LAB4-PARTITION","device_id":"lab4-probe"}')
replay_rows=$("${COMPOSE[@]}" exec -T db psql -U nfclick -d nfclick -At \
    -c "SELECT count(*) FROM scans_table WHERE idempotency_key = 'lab4-partition-probe';")
if [[ "$replay_status" != "201" || "$replay_rows" != "1" ]]; then
    echo "Idempotent recovery check failed: HTTP $replay_status, stored rows $replay_rows." >&2
    exit 1
fi

printf 'partition_http_status,rows_before_recovery,replay_http_status,rows_after_replay\n%s,%s,%s,%s\n' \
    "$partition_status" "$partition_rows" "$replay_status" "$replay_rows" \
    > "$RESULTS/partition_summary.csv"

python3 loadtest/summarize_lab4.py "$RESULTS"
echo "Lab 4 results written to $RESULTS"
