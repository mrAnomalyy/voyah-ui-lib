#!/bin/bash
set -euo pipefail

# ==============================================================================
# Render Storybook Screenshots & Hero Banner in Docker (no car/emulator needed)
# Works with Colima, Docker Desktop, OrbStack, or Linux Docker / CI.
#
# Usage:
#   ./scripts/render_storybook_docker.sh
#   ./scripts/render_storybook_docker.sh --rebuild
#   ./scripts/render_storybook_docker.sh --out docs/storybook --no-banner
# ==============================================================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
IMAGE_NAME="voyah-ui-lib-renderer:latest"
GRADLE_CACHE_VOLUME="voyah-ui-lib-gradle-cache"

REBUILD=0
OUT_DIR="docs/storybook"
NO_BANNER=0

while [ $# -gt 0 ]; do
    case "$1" in
        --rebuild)
            REBUILD=1
            shift
            ;;
        --out)
            if [ $# -lt 2 ]; then
                echo "ERROR: --out requires a directory path." >&2
                exit 1
            fi
            OUT_DIR="$2"
            shift 2
            ;;
        --no-banner)
            NO_BANNER=1
            shift
            ;;
        -h|--help)
            echo "Usage: $0 [--rebuild] [--out <dir>] [--no-banner]"
            exit 0
            ;;
        *)
            echo "ERROR: Unknown option: $1" >&2
            exit 1
            ;;
    esac
done

if ! command -v docker >/dev/null 2>&1; then
    echo "ERROR: 'docker' CLI is not installed or not in PATH." >&2
    echo "On macOS, install Colima + Docker CLI (e.g. 'brew install colima docker') or Docker Desktop / OrbStack." >&2
    exit 1
fi

if ! docker info >/dev/null 2>&1; then
    echo "ERROR: Docker daemon is not reachable." >&2
    echo "On macOS with Colima, start it with: colima start" >&2
    echo "If using Docker Desktop or OrbStack, make sure the app is running." >&2
    exit 1
fi

# Resolve output path relative to repo root so it maps cleanly inside /workspace
case "$OUT_DIR" in
    /*)
        case "$OUT_DIR" in
            "$REPO_ROOT"/*)
                CONTAINER_OUT="/workspace/${OUT_DIR#$REPO_ROOT/}"
                HOST_OUT="$OUT_DIR"
                ;;
            *)
                echo "ERROR: --out path must be inside the repository ($REPO_ROOT): $OUT_DIR" >&2
                exit 1
                ;;
        esac
        ;;
    *)
        CLEAN_OUT="${OUT_DIR#./}"
        CONTAINER_OUT="/workspace/$CLEAN_OUT"
        HOST_OUT="$REPO_ROOT/$CLEAN_OUT"
        ;;
esac

if [ "$REBUILD" -eq 1 ] || ! docker image inspect "$IMAGE_NAME" >/dev/null 2>&1; then
    echo "Building Docker image: $IMAGE_NAME"
    docker build -t "$IMAGE_NAME" "$REPO_ROOT"
else
    echo "Using existing Docker image: $IMAGE_NAME (pass --rebuild to force rebuild)"
fi

echo "Rendering Storybook screenshots into: $HOST_OUT"
docker run --rm \
    -v "$REPO_ROOT:/workspace" \
    -v "$GRADLE_CACHE_VOLUME:/root/.gradle" \
    -e "OUT_DIR=$CONTAINER_OUT" \
    -e "SKIP_BANNER=$NO_BANNER" \
    "$IMAGE_NAME"

if [ -d "$HOST_OUT" ]; then
    PNG_FILES="$(find "$HOST_OUT" -maxdepth 1 -type f -name "*.png" | sort)"
    PNG_COUNT="$(printf '%s\n' "$PNG_FILES" | grep -c '\.png$' || true)"
    echo "Generated $PNG_COUNT PNG file(s) in $HOST_OUT:"
    printf '%s\n' "$PNG_FILES" | while IFS= read -r f; do
        [ -n "$f" ] && echo "  - $(basename "$f")"
    done
else
    echo "WARNING: Output directory does not exist after run: $HOST_OUT" >&2
    exit 1
fi
