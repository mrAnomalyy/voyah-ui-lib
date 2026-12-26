#!/bin/bash
set -e

# ==============================================================================
# Pure Android SDK Build Script for voyah-ui-lib (dev.anomalyy.voyahlibui)
# Zero Gradle: aapt2 + javac (-source 8 -target 8) + jar + zip (.aar)
# ==============================================================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LIB_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
WORKSPACE_ROOT="$(cd "$LIB_DIR/.." && pwd)"
FALLBACK_TOOLS_DIR="$WORKSPACE_ROOT/suspension-vorozhei/tools"

# 1. Detect JAVA_HOME (Android Studio JBR, Homebrew OpenJDK, or system java_home)
if [ -n "$JAVA_HOME" ] && [ -x "$JAVA_HOME/bin/javac" ]; then
    :
elif [ -d "/Applications/Android Studio.app/Contents/jbr/Contents/Home" ]; then
    export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
elif [ -d "/opt/homebrew/opt/openjdk" ]; then
    export JAVA_HOME="/opt/homebrew/opt/openjdk"
elif command -v /usr/libexec/java_home >/dev/null 2>&1; then
    export JAVA_HOME="$(/usr/libexec/java_home 2>/dev/null || true)"
fi

if [ -n "$JAVA_HOME" ] && [ -d "$JAVA_HOME/bin" ]; then
    export PATH="$JAVA_HOME/bin:$PATH"
fi

# 2. Detect Android SDK aapt2 and android.jar
SDK_ROOT=""
if [ -n "$ANDROID_HOME" ] && [ -d "$ANDROID_HOME" ]; then
    SDK_ROOT="$ANDROID_HOME"
elif [ -n "$ANDROID_SDK_ROOT" ] && [ -d "$ANDROID_SDK_ROOT" ]; then
    SDK_ROOT="$ANDROID_SDK_ROOT"
elif [ -d "$HOME/Library/Android/sdk" ]; then
    SDK_ROOT="$HOME/Library/Android/sdk"
fi

AAPT2=""
if [ -n "$SDK_ROOT" ] && [ -d "$SDK_ROOT/build-tools" ]; then
    for bt_dir in $(ls -1 "$SDK_ROOT/build-tools" 2>/dev/null | sort -V); do
        if [ -x "$SDK_ROOT/build-tools/$bt_dir/aapt2" ]; then
            AAPT2="$SDK_ROOT/build-tools/$bt_dir/aapt2"
        fi
    done
fi
if [ -z "$AAPT2" ] && [ -x "$FALLBACK_TOOLS_DIR/aapt2" ]; then
    AAPT2="$FALLBACK_TOOLS_DIR/aapt2"
fi

ANDROID_JAR=""
if [ -n "$SDK_ROOT" ] && [ -d "$SDK_ROOT/platforms" ]; then
    # Prefer API 28+ platform android.jar if installed, otherwise latest available
    for api_dir in $(ls -1 "$SDK_ROOT/platforms" 2>/dev/null | sort -V); do
        if [ -f "$SDK_ROOT/platforms/$api_dir/android.jar" ]; then
            ANDROID_JAR="$SDK_ROOT/platforms/$api_dir/android.jar"
        fi
    done
fi
if [ -z "$ANDROID_JAR" ] && [ -f "$FALLBACK_TOOLS_DIR/android.jar" ]; then
    ANDROID_JAR="$FALLBACK_TOOLS_DIR/android.jar"
fi

if [ -z "$AAPT2" ] || [ ! -x "$AAPT2" ]; then
    echo "ERROR: aapt2 not found in Android SDK or $FALLBACK_TOOLS_DIR" >&2
    exit 1
fi
if [ -z "$ANDROID_JAR" ] || [ ! -f "$ANDROID_JAR" ]; then
    echo "ERROR: android.jar not found in Android SDK or $FALLBACK_TOOLS_DIR" >&2
    exit 1
fi

BUILD_DIR="$LIB_DIR/build"
SRC_DIR="$LIB_DIR/src/main/java"
RES_DIR="$LIB_DIR/src/main/res"
MANIFEST="$LIB_DIR/AndroidManifest.xml"

if [ ! -f "$MANIFEST" ]; then
    echo "ERROR: AndroidManifest.xml not found at $MANIFEST" >&2
    exit 1
fi

echo "========================================================"
echo "  Building voyah-ui-lib (dev.anomalyy.voyahlibui)"
echo "  Java:        $(javac -version 2>&1)"
echo "  aapt2:       $AAPT2"
echo "  android.jar: $ANDROID_JAR"
echo "========================================================"

rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR/gen" "$BUILD_DIR/classes" "$BUILD_DIR/aar_stage"

# Step 1: Compile resources
echo "[1/5] Compiling resources with aapt2..."
"$AAPT2" compile --dir "$RES_DIR" -o "$BUILD_DIR/compiled_res.zip"

# Step 2: Link library resources, generate R.java and R.txt
echo "[2/5] Linking library resources with aapt2..."
"$AAPT2" link \
    --proto-format \
    --non-final-ids \
    --auto-add-overlay \
    --min-sdk-version 28 \
    --target-sdk-version 30 \
    -I "$ANDROID_JAR" \
    --manifest "$MANIFEST" \
    --java "$BUILD_DIR/gen" \
    --output-text-symbols "$BUILD_DIR/R.txt" \
    -o "$BUILD_DIR/voyah-ui-lib-res.apk" \
    "$BUILD_DIR/compiled_res.zip"

# Step 3: Compile Java 8 sources + generated R.java
echo "[3/5] Compiling Java sources (Java 8)..."
JAVA_FILES=$(find "$SRC_DIR" "$BUILD_DIR/gen" -name "*.java")
javac -cp "$ANDROID_JAR" \
    -source 8 -target 8 \
    -encoding UTF-8 \
    -d "$BUILD_DIR/classes" \
    $JAVA_FILES

# Step 4: Package voyah-ui-lib.jar
echo "[4/5] Packaging voyah-ui-lib.jar..."
jar cf "$BUILD_DIR/voyah-ui-lib.jar" -C "$BUILD_DIR/classes" .

# Step 5: Package standard Android library voyah-ui-lib.aar
echo "[5/5] Packaging voyah-ui-lib.aar..."
cp "$MANIFEST" "$BUILD_DIR/aar_stage/AndroidManifest.xml"
cp "$BUILD_DIR/voyah-ui-lib.jar" "$BUILD_DIR/aar_stage/classes.jar"
cp "$BUILD_DIR/R.txt" "$BUILD_DIR/aar_stage/R.txt"
cp -R "$RES_DIR" "$BUILD_DIR/aar_stage/res"

(cd "$BUILD_DIR/aar_stage" && zip -qr "$BUILD_DIR/voyah-ui-lib.aar" .)

echo "--------------------------------------------------------"
echo "  BUILD SUCCESSFUL!"
echo "  JAR: $BUILD_DIR/voyah-ui-lib.jar ($(du -h "$BUILD_DIR/voyah-ui-lib.jar" | cut -f1))"
echo "  AAR: $BUILD_DIR/voyah-ui-lib.aar ($(du -h "$BUILD_DIR/voyah-ui-lib.aar" | cut -f1))"
echo "--------------------------------------------------------"
