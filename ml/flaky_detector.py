#!/usr/bin/env python3
# ml/flaky_detector.py
# Usage: python ml/flaky_detector.py test-history/history.jsonl > ml/flaky_report.csv

import json, sys, csv
from collections import defaultdict, deque

history_file = sys.argv[1] if len(sys.argv)>1 else "test-history/history.jsonl"
N = 20   # lookback runs per test
min_runs = 5
low = 0.1
high = 0.8

d = defaultdict(lambda: deque(maxlen=N))
with open(history_file) as fh:
    for line in fh:
        obj = json.loads(line)
        t = obj["test_name"]
        status = obj.get("status","PASS")
        d[t].append(status)

rows=[]
for t, q in d.items():
    runs = len(q)
    fails = sum(1 for s in q if s!="PASS")
    fail_rate = fails / runs if runs>0 else 0.0
    is_flaky = (runs >= min_runs) and (fail_rate > low) and (fail_rate < high)
    rows.append((t, runs, fails, round(fail_rate,3), is_flaky))

# write CSV
out = "ml/flaky_report.csv"
with open(out, "w", newline="") as csvf:
    w = csv.writer(csvf)
    w.writerow(["test_name","recent_runs","recent_fails","fail_rate","is_flaky"])
    for r in sorted(rows, key=lambda x: x[3], reverse=True):
        w.writerow(r)

print("Wrote", out)
