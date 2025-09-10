#!/usr/bin/env python3
# ml/prioritize.py
# Usage:
#  python ml/prioritize.py --changed-file src/main/... --top 100
# prints prioritized test names (one per line)

import json, argparse, collections, sys
from collections import defaultdict

parser = argparse.ArgumentParser()
parser.add_argument("--history", default="test-history/history.jsonl")
parser.add_argument("--changed-file", action="append", default=[])
parser.add_argument("--top", type=int, default=100)
args = parser.parse_args()

# Read history and compute simple stats per test
stats = defaultdict(lambda: {"runs":0,"fails":0,"last_status":"PASS","changed_overlap":0})
with open(args.history) as fh:
    for line in fh:
        obj = json.loads(line)
        t = obj["test_name"]
        stats[t]["runs"] += 1
        if obj.get("status","PASS") != "PASS":
            stats[t]["fails"] += 1
        stats[t]["last_status"] = obj.get("status","PASS")
        # if historical run had any changed file in common with commit, count overlap
        if args.changed_file:
            hist_changed = obj.get("changed_files") or []
            for cf in args.changed_file:
                if cf in hist_changed:
                    stats[t]["changed_overlap"] += 1

candidates = []
for t, s in stats.items():
    runs = s["runs"]
    fail_rate = s["fails"]/runs if runs>0 else 0
    last = 1 if s["last_status"]!="PASS" else 0
    overlap = s["changed_overlap"]
    # simple score: weight overlap heavily, then fail_rate and last_result
    score = overlap*5 + fail_rate*3 + last*1
    candidates.append((score, t, runs, s["fails"], overlap))

candidates.sort(reverse=True)
top = args.top
for sc, t, runs, fails, overlap in candidates[:top]:
    print(t)
