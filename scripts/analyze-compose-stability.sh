#!/usr/bin/env bash

# Persona UI — Compose Stability Analysis Script
# Generates fresh Compose compiler metrics and stability reports across all Persona UI modules.
#
# Usage:
#   ./scripts/analyze-compose-stability.sh

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
REPORTS_DIR="$REPO_ROOT/build/compose-reports"
METRICS_DIR="$REPO_ROOT/build/compose-metrics"

cd "$REPO_ROOT"

if [ "$#" -gt 0 ]; then
    GRADLE_TASKS=("$@")
else
    GRADLE_TASKS=(":composeStabilityReports")
fi

echo "🔍 Analyzing Persona UI Compose Stability..."
echo "   Tasks: ${GRADLE_TASKS[*]}"
echo ""

rm -rf "$REPORTS_DIR" "$METRICS_DIR"

./gradlew "${GRADLE_TASKS[@]}" \
    -PenableComposeCompilerMetrics=true \
    -PenableComposeCompilerReports=true \
    --rerun-tasks \
    --no-daemon \
    2>&1 | awk '!/^>/'

echo ""
echo "📈 Analysis Results:"
echo "==================="
echo ""

if [ ! -d "$REPORTS_DIR" ]; then
    echo "⚠️  No reports found at $REPORTS_DIR."
    exit 1
fi

REPORTS_FILES=()
while IFS= read -r file; do
    REPORTS_FILES+=("$file")
done < <(find "$REPORTS_DIR" -type f -name "*-composables.txt" ! -name "*_test-composables.txt" | sort)

if [ "${#REPORTS_FILES[@]}" -eq 0 ]; then
    echo "⚠️  No *-composables.txt files found."
    exit 1
fi

MODULE_COUNT=0
TOTAL_COMPOSABLES=0
RESTARTABLE_COMPOSABLES=0
SKIPPABLE_COMPOSABLES=0
NON_SKIPPABLE_LINES=()

for file in "${REPORTS_FILES[@]}"; do
    MODULE_NAME="$(basename "$(dirname "$file")")"
    MODULE_COUNT=$((MODULE_COUNT + 1))

    TOTAL_IN_MODULE=$(grep -cE '(^| )fun ' "$file" || true)
    RESTARTABLE=$(grep -cE '^restartable ' "$file" || true)
    SKIPPABLE=$(grep -cE '^restartable skippable ' "$file" || true)
    NON_SKIPPABLE=$((RESTARTABLE - SKIPPABLE))

    echo "📦 Module: $MODULE_NAME"
    echo "   • Composables:   $TOTAL_IN_MODULE ($RESTARTABLE restartable)"
    echo "   ✅ Skippable:     $SKIPPABLE"
    echo "   ⚠️  Non-skippable: $NON_SKIPPABLE"
    echo ""

    if [ "$NON_SKIPPABLE" -gt 0 ]; then
        while IFS= read -r sig; do
            NON_SKIPPABLE_LINES+=("[$MODULE_NAME] $sig")
        done < <(grep -E '^restartable ' "$file" | grep -vE '^restartable skippable ' || true)
    fi

    TOTAL_COMPOSABLES=$((TOTAL_COMPOSABLES + TOTAL_IN_MODULE))
    RESTARTABLE_COMPOSABLES=$((RESTARTABLE_COMPOSABLES + RESTARTABLE))
    SKIPPABLE_COMPOSABLES=$((SKIPPABLE_COMPOSABLES + SKIPPABLE))
done

echo "📊 Overall Statistics:"
echo "   Modules Evaluated:       $MODULE_COUNT"
echo "   Total Composables:       $TOTAL_COMPOSABLES"
echo "   Restartable Composables: $RESTARTABLE_COMPOSABLES"
if [ "$RESTARTABLE_COMPOSABLES" -gt 0 ]; then
    PCT=$(( (SKIPPABLE_COMPOSABLES * 100) / RESTARTABLE_COMPOSABLES ))
    echo "   Skippable:               $SKIPPABLE_COMPOSABLES (${PCT}%)"
else
    echo "   Skippable:               0 (N/A)"
fi
echo "   Non-skippable:           $((RESTARTABLE_COMPOSABLES - SKIPPABLE_COMPOSABLES))"

if [ "${#NON_SKIPPABLE_LINES[@]}" -gt 0 ]; then
    echo ""
    echo "❌ Non-skippable Composables detected:"
    for line in "${NON_SKIPPABLE_LINES[@]}"; do
        echo "   • $line"
    done
    exit 1
fi
