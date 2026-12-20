#!/usr/bin/env python3
"""Summarize direct REST and gRPC TagScan transport measurements."""
import csv
import glob
import json
import os
import re
import sys


results_dir = sys.argv[1] if len(sys.argv) > 1 else "results/lab3-grpc"
pattern = re.compile(r"(rest|grpc|rest-gateway|grpc-gateway)_rows(\d+)_vus(\d+)_summary\.json$")
rows = []


def values(metrics, name):
    metric = metrics.get(name)
    if metric is None:
        raise ValueError(f"Missing metric {name}")
    return metric.get("values", metric)


for path in sorted(glob.glob(os.path.join(results_dir, "*_summary.json"))):
    match = pattern.search(os.path.basename(path))
    if not match:
        continue
    protocol, row_count, vus = match.groups()
    with open(path, encoding="utf-8") as file:
        metrics = json.load(file)["metrics"]
    latency = values(metrics, "transport_latency_ms")
    payload = values(metrics, "transport_payload_bytes")
    response_rows = values(metrics, "transport_rows")
    first_call = values(metrics, "first_call_latency_ms")
    iterations = values(metrics, "iterations")
    rows.append({
        "protocol": protocol,
        "records": int(row_count),
        "vus": int(vus),
        "throughput_rps": iterations["rate"],
        "requests": int(iterations["count"]),
        "response_rows": round(response_rows["med"]),
        "payload_bytes": round(payload["med"]),
        "p50_ms": latency["med"],
        "p95_ms": latency["p(95)"],
        "p99_ms": latency["p(99)"],
        "first_call_ms": first_call["med"],
    })

if not rows:
    raise SystemExit(f"No benchmark summaries found in {results_dir}")

csv_path = os.path.join(results_dir, "transport_comparison.csv")
with open(csv_path, "w", newline="", encoding="utf-8") as file:
    writer = csv.DictWriter(file, fieldnames=rows[0].keys())
    writer.writeheader()
    writer.writerows(rows)

markdown = [
    "| Протокол | Записей | VU | Throughput, req/s | Строк в ответе | Размер ответа, байт | p50, мс | p95, мс | p99, мс | Первый вызов, мс |",
    "|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|",
]
for row in rows:
    markdown.append(
        f"| {row['protocol'].upper()} | {row['records']} | {row['vus']} | "
        f"{row['throughput_rps']:.2f} | "
        f"{row['response_rows']} | "
        f"{row['payload_bytes']} | {row['p50_ms']:.2f} | {row['p95_ms']:.2f} | "
        f"{row['p99_ms']:.2f} | {row['first_call_ms']:.2f} |"
    )

markdown_path = os.path.join(results_dir, "transport_comparison.md")
with open(markdown_path, "w", encoding="utf-8") as file:
    file.write("\n".join(markdown) + "\n")

by_case = {
    (row["records"], row["vus"], row["protocol"]): row
    for row in rows
}
chart_rows = []
for records in (10, 1000, 10000):
    for vus in (1, 4):
        chart_row = {
            "dataset_vu": f"{records} строк / {vus} VU",
        }
        for protocol, column in (
            ("rest", "rest"),
            ("grpc", "grpc"),
            ("rest-gateway", "rest_gateway"),
            ("grpc-gateway", "grpc_gateway"),
        ):
            chart_row[column] = by_case[(records, vus, protocol)]
        chart_rows.append(chart_row)

for filename, metric in (
    ("grafana-throughput.csv", "throughput_rps"),
    ("grafana-p50.csv", "p50_ms"),
):
    with open(os.path.join(results_dir, filename), "w", newline="", encoding="utf-8") as file:
        fieldnames = ["dataset_vu", "rest", "grpc", "rest_gateway", "grpc_gateway"]
        writer = csv.DictWriter(file, fieldnames=fieldnames)
        writer.writeheader()
        for chart_row in chart_rows:
            writer.writerow({
                "dataset_vu": chart_row["dataset_vu"],
                **{
                    column: row[metric]
                    for column, row in chart_row.items()
                    if column != "dataset_vu"
                },
            })

print("\n".join(markdown))
