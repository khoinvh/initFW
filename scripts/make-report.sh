#!/usr/bin/env bash
# Builds one Allure report from allure-results, with History that links to earlier runs' reports.
# Used by run-tests.sh locally and by the CI "report" job (after merging the results of all machines).
#
# Settings (env vars, all optional):
#   RESULTS       allure-results folder            default target/allure-results
#   REPORTS_DIR   where run reports are kept       default reports   (one <run-id>/index.html per run)
#   HISTORY_DIR   history carried between runs     default allure-history
#   KEEP          run reports to keep              default 20 (Allure History shows at most 20)
#   RUN_ID        name of this run's folder        default date-time, e.g. 20261219-085602
#   EXECUTOR_NAME, BUILD_NAME, BUILD_URL           shown in the report's Executors box
#
# History links are relative (../<run-id>/index.html), so REPORTS_DIR works wherever it is put:
# on disk, unzipped from a CI artifact, or on a web server.
#
# Prints the report path on the last line.
set -eu
cd "$(dirname "$0")/.."

RESULTS=${RESULTS:-target/allure-results}
REPORTS_DIR=${REPORTS_DIR:-reports}
HISTORY_DIR=${HISTORY_DIR:-allure-history}
KEEP=${KEEP:-20}
RUN_ID=${RUN_ID:-$(date +%Y%m%d-%H%M%S)}
RUN_DIR=$REPORTS_DIR/$RUN_ID

# ---------------------------------------------------------------- Allure CLI
ALLURE_BIN=$(ls -d .allure/allure-*/bin/allure 2>/dev/null | tail -1 || true)
if [ -z "$ALLURE_BIN" ]; then
  ./mvnw -B -q allure:report >/dev/null   # first time only: downloads the Allure CLI into .allure/
  ALLURE_BIN=$(ls -d .allure/allure-*/bin/allure 2>/dev/null | tail -1 || true)
fi
if [ -z "$ALLURE_BIN" ]; then
  echo "Allure CLI not found; open the results with ./mvnw allure:serve" >&2
  exit 1
fi

# ---------------------------------------------------------------- previous history
mkdir -p "$RESULTS" "$REPORTS_DIR"
if [ -d "$HISTORY_DIR" ]; then
  mkdir -p "$RESULTS/history"
  cp -R "$HISTORY_DIR/." "$RESULTS/history/"
fi

# ---------------------------------------------------------------- executor: run name + link to this run's report
BUILD_ORDER=$(( $(ls -d "$REPORTS_DIR"/[0-9]*/ 2>/dev/null | wc -l) + 1 ))
cat > "$RESULTS/executor.json" <<JSON
{
  "name": "${EXECUTOR_NAME:-Local run}",
  "type": "local",
  "buildName": "${BUILD_NAME:-Run $RUN_ID}",
  "buildOrder": $BUILD_ORDER,
  "buildUrl": "${BUILD_URL:-}",
  "reportName": "BaseFW - run $RUN_ID",
  "reportUrl": "../$RUN_ID/index.html"
}
JSON

# ---------------------------------------------------------------- report
"$ALLURE_BIN" generate --single-file --clean -o "$RUN_DIR" "$RESULTS" >/dev/null

# history for the next run, taken from this exact report so the links match its test ids
rm -rf "$HISTORY_DIR.tmp"
python3 scripts/extract_history.py "$RUN_DIR/index.html" "$HISTORY_DIR.tmp" >/dev/null
rm -rf "$HISTORY_DIR" && mv "$HISTORY_DIR.tmp" "$HISTORY_DIR"

# keep only the last $KEEP run reports
ls -d "$REPORTS_DIR"/[0-9]*/ | sort | awk -v k="$KEEP" '{a[NR]=$0} END {for (i=1; i<=NR-k; i++) print a[i]}' | xargs rm -rf

# REPORTS_DIR/index.html always opens the latest run
cat > "$REPORTS_DIR/index.html" <<HTML
<!DOCTYPE html><meta charset="utf-8"><title>Latest test report</title>
<meta http-equiv="refresh" content="0; url=$RUN_ID/index.html">
<a href="$RUN_ID/index.html">Latest report: $RUN_ID</a>
HTML

echo "$RUN_DIR/index.html"
