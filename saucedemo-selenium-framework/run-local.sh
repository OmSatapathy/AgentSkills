#!/usr/bin/env bash
# =============================================================================
# run-local.sh — Execute tests locally (headed or headless)
#
# Usage:
#   ./run-local.sh                      # headed Chrome
#   HEADLESS=true ./run-local.sh        # headless Chrome
#   BROWSER=firefox ./run-local.sh      # Firefox
# =============================================================================

set -euo pipefail

BROWSER="${BROWSER:-chrome}"
HEADLESS="${HEADLESS:-false}"

echo "=============================================="
echo " SauceDemo Selenium — LOCAL RUN"
echo " Browser : $BROWSER"
echo " Headless: $HEADLESS"
echo "=============================================="

mvn clean test \
    -Plocal \
    -Dexecution.env=local \
    -Dbrowser="$BROWSER" \
    -Dheadless="$HEADLESS"

echo ""
echo "Reports saved to: reports/"
echo "Logs    saved to: logs/"
