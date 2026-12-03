#!/usr/bin/env bash
# Run from the extracted offline-validation artifact, with the private KP-Core path.
set -euo pipefail
core="$(realpath "${1:?Usage: bash offline-coverage.sh /path/to/KP-CORE-v5.2.jar}")"
expected="$(awk '$2=="KP-CORE-v5.2.jar" {print $1}' dependencies.sha256)"
actual="$(sha256sum "$core" | cut -d' ' -f1)"
if [[ -z "$expected" || "$actual" != "$expected" ]]; then
    echo "KP-Core SHA-256 mismatch" >&2; exit 1
fi
rm -rf build/offline-check
mkdir -p build/offline-check/classes build/offline-check/tests
out=build/offline-check
find src -name '*.java' | sort > "$out/sources.txt"
find tests -name '*.java' | sort > "$out/tests.txt"
javac --release 21 -encoding UTF-8 -cp "$core:deps/*" \
    -processorpath deps/lombok-1.18.36.jar -d "$out/classes" @"$out/sources.txt"
for f in plugin.yml config.yml 1v1.yml settings.yml messages.yml kits.yml; do cp "$f" "$out/classes/"; done
javac --release 21 -proc:none -encoding UTF-8 -cp "$out/classes:$core:deps/*:tools/*" \
    -d "$out/tests" @"$out/tests.txt"
test_status=0
java -javaagent:tools/org.jacoco.agent-0.8.13-runtime.jar=destfile="$out/coverage.exec",append=false \
    -cp "$out/classes:$out/tests:$core:deps/*:tools/junit-platform-console-standalone-1.11.4.jar" \
    org.junit.platform.console.ConsoleLauncher execute --scan-classpath="$out/tests" \
    --reports-dir="$out/test-results" --details=summary --disable-banner || test_status=$?
java -jar tools/org.jacoco.cli-0.8.13-nodeps.jar report "$out/coverage.exec" \
    --classfiles "$out/classes" --sourcefiles src --html "$out/html" --xml "$out/coverage.xml" --csv "$out/coverage.csv"
python3 - "$out/coverage.csv" <<'PY'
import csv, sys
with open(sys.argv[1], newline='') as file:
    rows = list(csv.DictReader(file))
covered = sum(int(row['LINE_COVERED']) for row in rows)
missed = sum(int(row['LINE_MISSED']) for row in rows)
total = covered + missed
print(f'Whole-project line coverage: {covered}/{total} ({100*covered/total:.2f}%)')
if missed or not total:
    print('100% line coverage gate FAILED.', file=sys.stderr)
    sys.exit(1)
PY
exit "$test_status"
