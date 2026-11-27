#!/bin/sh
# Preserve the Gradle exit code while exporting reports, including failed runs.
set -u
./gradlew --no-daemon "$@"
test_status=$?

run_dir="/reports/$(date -u +%Y%m%dT%H%M%SZ)"
mkdir -p "$run_dir" || exit 1
for artifact in allure-results reports artifacts test-results; do
    if [ -d "build/$artifact" ]; then
        cp -R "build/$artifact" "$run_dir/" || exit 1
    fi
done
printf '\nReports exported to %s\n' "$run_dir"
exit "$test_status"
