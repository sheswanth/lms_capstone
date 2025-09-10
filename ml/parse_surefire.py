#!/usr/bin/env python3
# ml/parse_surefire.py
# Usage:
#   python ml/parse_surefire.py --output test-history/history.jsonl [--commit COMMIT] [--changed "file1 file2 ..."]
# It will parse target/surefire-reports/TEST-*.xml and append JSON lines to history file.

import os, json, argparse, datetime, glob, xml.etree.ElementTree as ET, subprocess, sys

def git_info():
    try:
        commit = subprocess.check_output(["git","rev-parse","--short","HEAD"]).decode().strip()
        changed = subprocess.check_output(["git","diff","--name-only","HEAD~1","HEAD"]).decode().splitlines()
        return commit, changed
    except Exception:
        return None, []

def parse_surefire():
    res=[]
    files = glob.glob("target/surefire-reports/TEST-*.xml")
    for f in files:
        try:
            tree = ET.parse(f)
            root = tree.getroot()
            for tc in root.findall("testcase"):
                classname = tc.get("classname") or ""
                name = tc.get("name") or ""
                time_s = tc.get("time") or "0"
                dur = int(float(time_s)*1000)
                status = "PASS"
                if tc.find("failure") is not None or tc.find("error") is not None:
                    status = "FAIL"
                if tc.find("skipped") is not None:
                    status = "SKIPPED"
                res.append({
                    "test_name": f"{classname}#{name}",
                    "classname": classname,
                    "method": name,
                    "status": status,
                    "duration_ms": dur
                })
        except Exception as e:
            print("Failed parse", f, e, file=sys.stderr)
    return res

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--output", default="test-history/history.jsonl")
    parser.add_argument("--commit", default=None)
    parser.add_argument("--changed", nargs="*", default=None)
    args = parser.parse_args()

    commit = args.commit
    changed = args.changed
    if commit is None or changed is None:
        gcommit, gchanged = git_info()
        if commit is None: commit = gcommit or "unknown"
        if changed is None: changed = gchanged or []

    rows = parse_surefire()
    ts = datetime.datetime.utcnow().isoformat() + "Z"
    os.makedirs(os.path.dirname(args.output), exist_ok=True)
    with open(args.output, "a", encoding="utf-8") as out:
        for r in rows:
            r["commit_hash"] = commit
            r["changed_files"] = changed
            r["timestamp"] = ts
            out.write(json.dumps(r) + "\n")
    print(f"Appended {len(rows)} test results to {args.output}")

if __name__ == "__main__":
    main()
