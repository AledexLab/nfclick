#!/usr/bin/env python3
"""Summarize Lab 4 scaling and failure-injection results."""
import csv
import glob
import json
import math
import os
import re
import statistics
import sys
from collections import defaultdict
from datetime import datetime, timedelta, timezone


results_dir = sys.argv[1] if len(sys.argv) > 1 else "results/lab4-distributed"
pattern = re.compile(r"scale_(\d+)_run(\d+)_summary\.json$")
samples = defaultdict(list)


def metric_values(summary, name):
    try:
        metric = summary["metrics"][name]
        return metric.get("values", metric)
    except KeyError as error:
        raise ValueError(f"{summary.get('state', 'summary')}: missing {name}") from error


def metric_rate(summary, name):
    values = metric_values(summary, name)
    if "rate" in values:
        return values["rate"]
    if "value" in values:
        return values["value"]
    raise ValueError(f"{summary.get('state', 'summary')}: missing rate value for {name}")


for path in sorted(glob.glob(os.path.join(results_dir, "scale_*_summary.json"))):
    match = pattern.search(os.path.basename(path))
    if not match:
        continue
    replicas, run = map(int, match.groups())
    with open(path, encoding="utf-8") as file:
        summary = json.load(file)
    duration = metric_values(summary, "http_req_duration")
    requests = metric_values(summary, "http_reqs")
    samples[replicas].append({
        "run": run,
        "requests": int(requests["count"]),
        "throughput_rps": requests["rate"],
        "p50_ms": duration["med"],
        "p95_ms": duration["p(95)"],
        "p99_ms": duration["p(99)"],
        "error_pct": metric_rate(summary, "http_req_failed") * 100,
    })

if not samples.get(1):
    raise SystemExit(f"No scale_1 run summaries found in {results_dir}")

baseline_rps = statistics.mean(row["throughput_rps"] for row in samples[1])
scaling_rows = []
for replicas in sorted(samples):
    runs = samples[replicas]
    scaling_rows.append({
        "replicas": replicas,
        "throughput_rps": statistics.mean(row["throughput_rps"] for row in runs),
        "ideal_linear_rps": baseline_rps * replicas,
        "p50_ms": statistics.mean(row["p50_ms"] for row in runs),
        "p95_ms": statistics.mean(row["p95_ms"] for row in runs),
        "p99_ms": statistics.mean(row["p99_ms"] for row in runs),
        "error_pct": statistics.mean(row["error_pct"] for row in runs),
        "requests": sum(row["requests"] for row in runs),
        "runs": len(runs),
    })

scaling_path = os.path.join(results_dir, "scaling.csv")
with open(scaling_path, "w", newline="", encoding="utf-8") as file:
    writer = csv.DictWriter(file, fieldnames=scaling_rows[0].keys())
    writer.writeheader()
    writer.writerows(scaling_rows)


def parse_memory_mib(value):
    match = re.search(r"([\d.]+)\s*([KMGT]?i?B)", value, re.IGNORECASE)
    if not match:
        raise ValueError(f"Unrecognized Docker memory value: {value}")
    amount = float(match.group(1))
    unit = match.group(2).lower()
    powers = {"b": 0, "kib": 1, "kb": 1, "mib": 2, "mb": 2,
              "gib": 3, "gb": 3, "tib": 4, "tb": 4}
    return amount * (1024 ** (powers[unit] - 2))


raw_stats_path = os.path.join(results_dir, "docker_stats_raw.csv")
if os.path.exists(raw_stats_path):
    grouped = defaultdict(lambda: {"cpu": 0.0, "memory": 0.0})
    with open(raw_stats_path, newline="", encoding="utf-8") as file:
        for row in csv.DictReader(file):
            sample = grouped[(row["replicas"], row["timestamp"])]
            sample["cpu"] += float(row["cpu_pct"].rstrip("%"))
            sample["memory"] += parse_memory_mib(row["memory_usage"])
    by_replicas = defaultdict(lambda: {"cpu": [], "memory": []})
    for (replicas, _timestamp), values in grouped.items():
        by_replicas[int(replicas)]["cpu"].append(values["cpu"])
        by_replicas[int(replicas)]["memory"].append(values["memory"])
    resource_path = os.path.join(results_dir, "resource_summary.csv")
    with open(resource_path, "w", newline="", encoding="utf-8") as file:
        fields = ["replicas", "avg_cpu_pct", "max_cpu_pct", "avg_memory_mib", "max_memory_mib"]
        writer = csv.DictWriter(file, fieldnames=fields)
        writer.writeheader()
        for replicas, values in sorted(by_replicas.items()):
            writer.writerow({
                "replicas": replicas,
                "avg_cpu_pct": statistics.mean(values["cpu"]),
                "max_cpu_pct": max(values["cpu"]),
                "avg_memory_mib": statistics.mean(values["memory"]),
                "max_memory_mib": max(values["memory"]),
            })


def parse_time(value):
    return datetime.fromisoformat(value.replace("Z", "+00:00")).astimezone(timezone.utc)


slow_summary_path = os.path.join(results_dir, "slow_node_summary.json")
slow_events_path = os.path.join(results_dir, "slow_node_events.csv")
if os.path.exists(slow_summary_path) and os.path.exists(slow_events_path):
    with open(slow_summary_path, encoding="utf-8") as file:
        summary = json.load(file)
    duration = metric_values(summary, "http_req_duration")
    requests = metric_values(summary, "http_reqs")
    with open(slow_events_path, newline="", encoding="utf-8") as file:
        events = {row["event"]: parse_time(row["time"]) for row in csv.DictReader(file)}
    with open(os.path.join(results_dir, "slow_node_metrics.csv"), "w", newline="", encoding="utf-8") as file:
        fields = [
            "requests", "throughput_rps", "p50_ms", "p95_ms", "p99_ms",
            "error_pct", "exclusion_seconds", "recovery_seconds",
        ]
        writer = csv.DictWriter(file, fieldnames=fields)
        writer.writeheader()
        writer.writerow({
            "requests": requests["count"],
            "throughput_rps": requests["rate"],
            "p50_ms": duration["med"],
            "p95_ms": duration["p(95)"],
            "p99_ms": duration["p(99)"],
            "error_pct": metric_rate(summary, "http_req_failed") * 100,
            "exclusion_seconds": (events["node_excluded"] - events["node_paused"]).total_seconds(),
            "recovery_seconds": (events["node_healthy"] - events["node_resumed"]).total_seconds(),
        })


failure_path = os.path.join(results_dir, "failure_timeline.json")
events_path = os.path.join(results_dir, "failure_events.csv")
if os.path.exists(failure_path) and os.path.exists(events_path):
    events = []
    with open(events_path, newline="", encoding="utf-8") as file:
        events = list(csv.DictReader(file))
    fault_start = parse_time(next(event["time"] for event in events if event["event"] == "instance_killed"))
    fault_end = parse_time(next(event["time"] for event in events if event["event"] == "instance_healthy"))
    failure_summary_path = os.path.join(results_dir, "failure_summary.json")
    if os.path.exists(failure_summary_path):
        with open(failure_summary_path, encoding="utf-8") as file:
            summary = json.load(file)
        duration = metric_values(summary, "http_req_duration")
        requests = metric_values(summary, "http_reqs")
        with open(os.path.join(results_dir, "failure_metrics.csv"), "w", newline="", encoding="utf-8") as file:
            fields = ["requests", "throughput_rps", "p50_ms", "p95_ms", "p99_ms", "error_pct", "recovery_seconds"]
            writer = csv.DictWriter(file, fieldnames=fields)
            writer.writeheader()
            writer.writerow({
                "requests": requests["count"],
                "throughput_rps": requests["rate"],
                "p50_ms": duration["med"],
                "p95_ms": duration["p(95)"],
                "p99_ms": duration["p(99)"],
                "error_pct": metric_rate(summary, "http_req_failed") * 100,
                "recovery_seconds": (fault_end - fault_start).total_seconds(),
            })
    buckets = defaultdict(lambda: {"durations": [], "requests": 0, "failures": 0})
    with open(failure_path, encoding="utf-8") as file:
        for line in file:
            point = json.loads(line)
            if point.get("type") != "Point":
                continue
            metric = point.get("metric")
            if metric not in {"http_req_duration", "http_req_failed", "http_reqs"}:
                continue
            data = point["data"]
            stamp = parse_time(data["time"])
            bucket = stamp.replace(microsecond=0)
            values = buckets[bucket]
            if metric == "http_req_duration":
                values["durations"].append(float(data["value"]))
            elif metric == "http_req_failed":
                values["requests"] += 1
                values["failures"] += int(bool(data["value"]))

    timeline_path = os.path.join(results_dir, "failure_timeline.csv")
    with open(timeline_path, "w", newline="", encoding="utf-8") as file:
        fields = ["time", "p99_ms", "error_pct", "fault_active", "requests"]
        writer = csv.DictWriter(file, fieldnames=fields)
        writer.writeheader()
        for bucket, values in sorted(buckets.items()):
            durations = sorted(values["durations"])
            p99_index = max(0, math.ceil(len(durations) * 0.99) - 1)
            bucket_end = bucket + timedelta(seconds=1)
            fault_active = (
                fault_start < bucket_end and fault_end > bucket
            ) or (
                fault_start == fault_end and bucket <= fault_start < bucket_end
            )
            writer.writerow({
                "time": bucket.isoformat().replace("+00:00", "Z"),
                "p99_ms": durations[p99_index] if durations else 0,
                "error_pct": 100 * values["failures"] / values["requests"] if values["requests"] else 0,
                "fault_active": int(fault_active),
                "requests": values["requests"],
            })

print("replicas,throughput_rps,ideal_linear_rps,p50_ms,p95_ms,p99_ms,error_pct,requests,runs")
for row in scaling_rows:
    print(",".join(str(row[key]) for key in scaling_rows[0]))
