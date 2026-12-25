#!/bin/bash
set -e

# ==============================================================================
# Capture a reference screenshot from the connected Voyah car ("Машина" app)
# Usage:
#   ./scripts/capture_mashina_ref.sh main
#   ./scripts/capture_mashina_ref.sh -s aaeb4f94 driving_modes
# ==============================================================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LIB_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
OUT_DIR="$LIB_DIR/docs/reference/mashina"
SERIAL=""
NAME=""

while [ $# -gt 0 ]; do
    case "$1" in
        -s|--serial)
            SERIAL="$2"
            shift 2
            ;;
        *)
            NAME="$1"
            shift
            ;;
    esac
done

if [ -z "$NAME" ]; then
    NAME="screen_$(date +%Y%m%d_%H%M%S)"
fi

if [ -n "$SERIAL" ]; then
    ADB="adb -s $SERIAL"
else
    FIRST_SERIAL="$(adb devices | awk 'NR>1 && $2=="device" {print $1; exit}')"
    if [ -z "$FIRST_SERIAL" ]; then
        echo "ERROR: No ADB device connected. Connect the Voyah car first." >&2
        exit 1
    fi
    ADB="adb -s $FIRST_SERIAL"
fi

mkdir -p "$OUT_DIR"
TARGET="$OUT_DIR/${NAME}.png"
$ADB exec-out screencap -p > "$TARGET"
echo "Saved: $TARGET ($(du -h "$TARGET" | cut -f1))"
