#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUT="$ROOT/target/manual-test-classes"
cd "$ROOT"

rm -rf "$OUT"
mkdir -p "$OUT"
mapfile -t SOURCES < <(find src/main/java src/test/java -name '*.java' -print | sort)
javac --release 21 -encoding UTF-8 -d "$OUT" "${SOURCES[@]}"

printf '\n== Backend self-tests ==\n'
java -cp "$OUT" com.mycompany.customer_support_ticket_system.TicketSystemTest

printf '\n== Swing GUI integration tests ==\n'
if command -v xvfb-run >/dev/null 2>&1; then
    xvfb-run -a java -cp "$OUT" com.mycompany.customer_support_ticket_system.gui.GuiTest
elif [[ -n "${DISPLAY:-}" ]]; then
    java -cp "$OUT" com.mycompany.customer_support_ticket_system.gui.GuiTest
else
    echo 'Skipped: GUI tests need a display; install xvfb or set DISPLAY.' >&2
    exit 2
fi
