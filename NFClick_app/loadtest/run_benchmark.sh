#!/usr/bin/env bash
# ./loadtest/run_benchmark.sh <tag-name> <S1_rps> <S2_rps> <S3_rps> [N] [RUNS]
# Пример: ./loadtest/run_benchmark.sh lab0-baseline 790 420 730 1000000 3
set -euo pipefail
TAG="$1"; R1="$2"; R2="$3"; R3="$4"; N="${5:-1000000}"; RUNS="${6:-3}"
OUT="results/$TAG"; mkdir -p "$OUT"

for PAIR in "S1:$R1" "S2:$R2" "S3:$R3"; do
  S="${PAIR%%:*}"; RPS="${PAIR##*:}"
  for RUN in $(seq 1 "$RUNS"); do
    NAME="${S}_rps${RPS}_run${RUN}"
    echo "== $NAME =="
    ( while true; do
        docker stats --no-stream --format "{{.Name}},{{.CPUPerc}},{{.MemUsage}}" >> "$OUT/${NAME}_docker_stats.csv"
        sleep 1
      done ) & STATS_PID=$!
    k6 run -e SCENARIO="$S" -e RPS="$RPS" -e N="$N" \
      --summary-export "$OUT/${NAME}_summary.json" loadtest/scenarios.js \
      > "$OUT/${NAME}_k6.log" 2>&1 || true
    kill "$STATS_PID" 2>/dev/null || true
    sleep 5
  done
done
python3 loadtest/summarize.py "$OUT" 60
echo "Готово: $OUT"
