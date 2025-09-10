#!/bin/bash
# ml/run_prioritized.sh tests_to_run.txt
set -e
tests_file=${1:-tests_to_run.txt}
flaky_csv=ml/flaky_report.csv

# make an associative array of flaky tests
declare -A is_flaky
if [ -f "$flaky_csv" ]; then
  tail -n +2 "$flaky_csv" | while IFS=, read -r test runs fails rate flaky; do
    # CSV fields: test_name,recent_runs,recent_fails,fail_rate,is_flaky
    # Note: if test name contains commas this will be fragile; keep test names simple.
    if [[ "$flaky" == "True" || "$flaky" == "true" || "$flaky" == "1" ]]; then
      is_flaky["$test"]=1
    fi
  done
fi

while IFS= read -r test; do
  echo "Running test: $test"
  mvn -Dtest="$test" -DfailIfNoTests=false test
  if [ $? -ne 0 ]; then
    if [ "${is_flaky[$test]}" == "1" ]; then
      echo "Detected flaky test $test — retrying up to 2 times"
      attempt=1
      while [ $attempt -le 2 ]; do
        echo "Retry #$attempt for $test"
        mvn -Dtest="$test" -DfailIfNoTests=false test && break
        attempt=$((attempt+1))
      done
      if [ $attempt -gt 2 ]; then
        echo "Test $test failed after retries — marking failed"
        exit 1
      fi
    else
      echo "Test $test failed — stopping"
      exit 1
    fi
  fi
done < "$tests_file"
