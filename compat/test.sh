#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
javac -encoding UTF-8 -d "$TMP" ../app/src/main/java/io/github/donghfu/checkin/*.java \
  tests/fixtures/android/graphics/Rect.java tests/fixtures/android/view/accessibility/AccessibilityNodeInfo.java src/WakePolicy.java src/CalendarPlan.java tests/*.java
for test in RulesTest PageTest WakePolicyTest CalendarTest; do java -cp "$TMP" "io.github.donghfu.checkin.$test"; done
