#!/usr/bin/env bash
# =============================================================================
# run-lambdatest.sh — Execute tests on LambdaTest cloud grid
#
# Prerequisites:
#   export LT_USERNAME=<your-username>
#   export LT_ACCESS_KEY=<your-access-key>
#
# Usage:
#   ./run-lambdatest.sh
#   LT_BUILD_NAME="Sprint-42" ./run-lambdatest.sh
# =============================================================================

set -euo pipefail

# Guard: ensure credentials are set
if [[ -z "${LT_USERNAME:-}" || -z "${LT_ACCESS_KEY:-}" ]]; then
    echo "ERROR: LT_USERNAME and LT_ACCESS_KEY must be set."
    echo "  export LT_USERNAME=your_username"
    echo "  export LT_ACCESS_KEY=your_access_key"
    exit 1
fi

BUILD_NAME="${LT_BUILD_NAME:-SauceDemo-Local-$(date +%Y%m%d-%H%M)}"

echo "=============================================="
echo " SauceDemo Selenium — LAMBDATEST CLOUD RUN"
echo " Build    : $BUILD_NAME"
echo " User     : $LT_USERNAME"
echo "=============================================="

mvn clean test \
    -PlambdaTest \
    -Dexecution.env=lambdatest \
    -DLT_USERNAME="$LT_USERNAME" \
    -DLT_ACCESS_KEY="$LT_ACCESS_KEY" \
    -Dlt.build.name="$BUILD_NAME"

echo ""
echo "Results available at: https://automation.lambdatest.com/build"
echo "Reports saved to    : reports/"
