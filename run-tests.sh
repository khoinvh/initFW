#!/usr/bin/env bash
# Runs the tests and builds an Allure report with History you can click through.
#
#   ./run-tests.sh                                  # regression
#   ./run-tests.sh -Dsuite=testng-smoke.xml         # any Maven/-D options pass through
#   ./run-tests.sh -Dshard=1/3                      # only this machine's third of the tests
#   ./run-tests.sh --open -Dbrowser=firefox         # also open the report when done
#
# Output
#   reports/<run-id>/index.html     one self-contained HTML report per run (last 20 kept)
#   reports/index.html              opens the latest run
#   target/allure-report/index.html copy of the latest report
#   allure-history/                 trend data carried from run to run
#
# In a report, open a test > History tab: each earlier run is listed with its status and time.
# Click one to open that run's report on the same test (steps, error, screenshot, log), e.g. to
# find the first run where it started failing.
#
# Exits with the test result, so CI still fails when a test fails.
set -u
cd "$(dirname "$0")"

OPEN=false
ARGS=()
for a in "$@"; do
  if [ "$a" = "--open" ]; then OPEN=true; else ARGS+=("$a"); fi
done

./mvnw -B clean test ${ARGS[@]+"${ARGS[@]}"}
STATUS=$?

if REPORT=$(scripts/make-report.sh | tail -1); then
  mkdir -p target/allure-report
  cp "$REPORT" target/allure-report/index.html
  echo
  echo "Report: $REPORT  (latest: reports/index.html)"
  if [ "$OPEN" = true ]; then
    case "$(uname)" in
      Darwin) open "$REPORT" ;;
      Linux)  xdg-open "$REPORT" >/dev/null 2>&1 || true ;;
    esac
  fi
fi

exit $STATUS
