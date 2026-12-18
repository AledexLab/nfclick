#!/usr/bin/env python3
"""python3 loadtest/summarize.py results/lab0-baseline [DURATION_сек=60]  -> results_table.md + results_table.csv"""
import json, glob, os, re, sys, statistics as st
from collections import defaultdict

d = sys.argv[1]
DURATION = float(sys.argv[2]) if len(sys.argv) > 2 else 60.0   # длительность замера, с
def metric(m, name):
    x = m.get(name, {})
    return x.get("values", x)           # старый и новый формат k6

groups = defaultdict(list)
for f in sorted(glob.glob(os.path.join(d, "*_summary.json"))):
    mt = re.match(r"(S\d)_rps(\d+)_run(\d+)_summary\.json", os.path.basename(f))
    if not mt: continue
    s, rps, run = mt.group(1), int(mt.group(2)), int(mt.group(3))
    m = json.load(open(f))["metrics"]
    dur = metric(m, "http_req_duration{phase:measure}")
    fail = metric(m, "http_req_failed{phase:measure}")
    reqs = metric(m, "http_reqs{phase:measure}")
    if not dur:                           # запасной вариант: без фильтра по фазе
        dur, fail, reqs = metric(m,"http_req_duration"), metric(m,"http_req_failed"), metric(m,"http_reqs")
    groups[(s, rps)].append({
        "throughput": reqs.get("count", 0) / DURATION,
        "p50": dur.get("med"), "p95": dur.get("p(95)"), "p99": dur.get("p(99)"),
        "err": fail.get("value", fail.get("rate", 0.0)) * 100,
    })

def med(v): return st.median(v)
def rng(v): return f"{min(v):.1f}-{max(v):.1f}"
rows = ["| Сценарий | RPS цель | Throughput, req/s | p50, мс | p95, мс | p99, мс | Ошибки, % |",
        "|---|---|---|---|---|---|---|"]
csv = ["scenario,target_rps,throughput,p50_ms,p95_ms,p99_ms,error_pct"]
for (s, rps) in sorted(groups):
    r = groups[(s, rps)]
    g = lambda k: [x[k] for x in r]
    rows.append(f"| {s} | {rps} | {med(g('throughput')):.0f} | {med(g('p50')):.1f} | "
                f"{med(g('p95')):.1f} | {med(g('p99')):.1f} | "
                f"{med(g('err')):.2f} |")
    csv.append(f"{s},{rps},{med(g('throughput')):.1f},{med(g('p50')):.2f},{med(g('p95')):.2f},{med(g('p99')):.2f},{med(g('err')):.3f}")
open(os.path.join(d, "results_table.md"), "w").write("\n".join(rows) + "\n")
open(os.path.join(d, "results_table.csv"), "w").write("\n".join(csv) + "\n")
print("\n".join(rows))
