#!/usr/bin/env bash
# ./loadtest/run_benchmark_another.sh <tag-name> <low_rps> <mid_rps> <high_rps> [N]
# Пример: ./loadtest/run_benchmark_another.sh lab0-baseline 100 400 800 1000000
set -euo pipefail
TAG="$1"; LOW="$2"; MID="$3"; HIGH="$4"; N="${5:-1000000}"
OUT="results/$TAG"; mkdir -p "$OUT"

for S in S1 S2 S3; do
  for RPS in "$LOW" "$MID" "$HIGH"; do
    for RUN in 1 2 3; do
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
done
python3 loadtest/summarize.py "$OUT" 15
echo "Готово: $OUT"
