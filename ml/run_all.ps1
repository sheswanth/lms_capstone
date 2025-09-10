<#
run_all.ps1 (automatic)
Usage:
  # 1) Use changed files (recommended)
  .\ml\run_all.ps1 -ChangedFiles "src\main\java\com\example\lms\service\LoginService.java" -Top 50

  # 2) Or just run with no args to use history-based top N
  .\ml\run_all.ps1

Description:
  - Always regenerates tests_to_run.txt (no manual editing)
  - Steps:
      1) Parse surefire reports -> test-history\history.jsonl
      2) Run flaky detection -> ml\flaky_report.csv
      3) Generate tests_to_run.txt using ml\prioritize.py (from changed files if provided, otherwise from history)
      4) Run each test in tests_to_run.txt, retry flaky tests up to 2 times
      5) Append new test results to history.jsonl
Notes:
  - Run from project root (folder containing pom.xml)
  - Requires Python in PATH and the ml/*.py scripts in ml/
#>

param(
    [string[]]$ChangedFiles,
    [int]$Top = 50,
    [string]$HistoryFile = "test-history\history.jsonl",
    [string]$FlakyCsv = "ml\flaky_report.csv",
    [string]$TestsFile = "tests_to_run.txt"
)

# Helper
function Run-AndCheck([string] $cmd) {
    Write-Host ">>> $cmd"
    iex $cmd
    if ($LASTEXITCODE -ne 0) {
        Write-Warning "$cmd returned exit code $LASTEXITCODE"
    }
}

# 1) Parse surefire -> history
Write-Host "Step 1: Parse surefire reports -> $HistoryFile"
Run-AndCheck "python ml\parse_surefire.py --output `"$HistoryFile`""

# 2) Flaky detection
Write-Host "Step 2: Run flaky detection"
Run-AndCheck "python ml\flaky_detector.py `"$HistoryFile`""
Write-Host "Flaky report: $FlakyCsv"

# 3) ALWAYS regenerate tests_to_run.txt
if (Test-Path $TestsFile) {
    Remove-Item $TestsFile -Force
    Write-Host "Removed existing $TestsFile to regenerate."
}

if ($ChangedFiles -and $ChangedFiles.Count -gt 0) {
    # build changed args safely
    $changedArgs = $ChangedFiles | ForEach-Object { "--changed-file `"$($_)`"" } | Out-String
    $changedArgs = $changedArgs -replace "`r?`n"," "
    $cmd = "python ml\prioritize.py $changedArgs --top $Top > `"$TestsFile`""
    Write-Host "Step 3: Generating prioritized tests from changed files -> $TestsFile"
    Run-AndCheck $cmd
} else {
    Write-Host "Step 3: No changed files provided. Generating prioritized tests from history -> $TestsFile"
    Run-AndCheck "python ml\prioritize.py --top $Top > `"$TestsFile`""
}

if (-Not (Test-Path $TestsFile)) {
    Write-Warning "Failed to create $TestsFile. Aborting."
    exit 1
}

# 4) Load flaky tests into hash
$flakySet = @{}
if (Test-Path $FlakyCsv) {
    Write-Host "Loading flaky tests from $FlakyCsv"
    Import-Csv -Path $FlakyCsv | ForEach-Object {
        if ($_.is_flaky -eq "True" -or $_.is_flaky -eq "true" -or $_.is_flaky -eq "1") {
            $flakySet[$_.test_name] = $true
        }
    }
}

# 5) Run prioritized tests (retry flaky up to 2)
$tests = Get-Content $TestsFile | Where-Object { -not [string]::IsNullOrWhiteSpace($_) }
Write-Host "Step 4: Running prioritized tests (count: $($tests.Count))..."
foreach ($t in $tests) {
    $t = $t.Trim()
    Write-Host "`n--- Running test: $t ---"
    mvn -Dtest="$t" test
    if ($LASTEXITCODE -eq 0) {
        Write-Host "PASS : $t"
        continue
    }

    if ($flakySet.ContainsKey($t)) {
        Write-Host "FAIL: $t (marked flaky). Retrying up to 2 times..."
        $attempt = 1
        $passed = $false
        while ($attempt -le 2) {
            Write-Host "Retry #$attempt for $t"
            mvn -Dtest="$t" test
            if ($LASTEXITCODE -eq 0) { $passed = $true; break }
            $attempt++
        }
        if ($passed) {
            Write-Host "PASS after retry: $t"
            continue
        } else {
            Write-Host "Still failing after retries: $t. Stopping run."
            exit 1
        }
    } else {
        Write-Host "FAIL (not flaky): $t. Stopping run."
        exit 1
    }
}

# 6) Append latest results to history
Write-Host "`nStep 5: Append new surefire results to history"
Run-AndCheck "python ml\parse_surefire.py --output `"$HistoryFile`""

Write-Host "`n✅ run_all completed successfully."
