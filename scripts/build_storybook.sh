#!/bin/bash
set -e

# ==============================================================================
# Pure Android SDK Build Script for VOYAH UI Storybook APK
# Zero Gradle: aapt2 + javac (-source 8 -target 8) + d8 + zipalign + apksigner
# ==============================================================================

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
LIB_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
SB_DIR="$LIB_DIR/storybook"
SB_BUILD="$LIB_DIR/build/storybook"

# 1. Detect JAVA_HOME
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

# 2. Detect Android SDK build-tools and platform android.jar
SDK_ROOT=""
if [ -n "$ANDROID_HOME" ] && [ -d "$ANDROID_HOME" ]; then
    SDK_ROOT="$ANDROID_HOME"
elif [ -n "$ANDROID_SDK_ROOT" ] && [ -d "$ANDROID_SDK_ROOT" ]; then
    SDK_ROOT="$ANDROID_SDK_ROOT"
elif [ -d "$HOME/Library/Android/sdk" ]; then
    SDK_ROOT="$HOME/Library/Android/sdk"
fi

BT_DIR=""
if [ -n "$SDK_ROOT" ] && [ -d "$SDK_ROOT/build-tools" ]; then
    for d in $(ls -1 "$SDK_ROOT/build-tools" 2>/dev/null | sort -V); do
        if [ -x "$SDK_ROOT/build-tools/$d/aapt2" ] && [ -x "$SDK_ROOT/build-tools/$d/d8" ]; then
            BT_DIR="$SDK_ROOT/build-tools/$d"
        fi
    done
fi

ANDROID_JAR=""
if [ -n "$SDK_ROOT" ] && [ -d "$SDK_ROOT/platforms" ]; then
    for api_dir in $(ls -1 "$SDK_ROOT/platforms" 2>/dev/null | sort -V); do
        if [ -f "$SDK_ROOT/platforms/$api_dir/android.jar" ]; then
            ANDROID_JAR="$SDK_ROOT/platforms/$api_dir/android.jar"
        fi
    done
fi

if [ -z "$BT_DIR" ] || [ ! -d "$BT_DIR" ]; then
    echo "ERROR: Android build-tools (aapt2, d8, zipalign, apksigner) not found under $SDK_ROOT" >&2
    exit 1
fi
if [ -z "$ANDROID_JAR" ] || [ ! -f "$ANDROID_JAR" ]; then
    echo "ERROR: android.jar not found under $SDK_ROOT/platforms" >&2
    exit 1
fi

AAPT2="$BT_DIR/aapt2"
D8="$BT_DIR/d8"
ZIPALIGN="$BT_DIR/zipalign"
APKSIGNER="$BT_DIR/apksigner"

KEYSTORE="$HOME/.android/debug.keystore"
if [ ! -f "$KEYSTORE" ]; then
    echo "Generating debug keystore at $KEYSTORE..."
    mkdir -p "$HOME/.android"
    keytool -genkeypair -v -keystore "$KEYSTORE" -storepass android -alias androiddebugkey \
        -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=Android Debug,O=Android,C=US"
fi

echo "========================================================"
echo "  Building voyah-ui-storybook.apk"
echo "  Java:        $(javac -version 2>&1)"
echo "  build-tools: $BT_DIR"
echo "  android.jar: $ANDROID_JAR"
echo "========================================================"

rm -rf "$SB_BUILD"
mkdir -p "$SB_BUILD/gen" "$SB_BUILD/classes" "$SB_BUILD/dex"

# Step 1: Compile library resources
echo "[1/6] Compiling resources..."
"$AAPT2" compile --dir "$LIB_DIR/src/main/res" -o "$SB_BUILD/lib_res.zip"

# Step 2: Link APK & generate R.java (both storybook and dev.anomalyy.voyahlibui)
echo "[2/6] Linking resources..."
"$AAPT2" link \
    --auto-add-overlay \
    -I "$ANDROID_JAR" \
    --manifest "$SB_DIR/AndroidManifest.xml" \
    --extra-packages dev.anomalyy.voyahlibui \
    --java "$SB_BUILD/gen" \
    -o "$SB_BUILD/unsigned.apk" \
    "$SB_BUILD/lib_res.zip"

# Step 3: Compile Java 8 sources (library + storybook + generated R.java)
echo "[3/6] Compiling Java sources..."
JAVA_FILES=$(find "$LIB_DIR/src/main/java" "$SB_DIR/src" "$SB_BUILD/gen" -name "*.java")
javac -cp "$ANDROID_JAR" \
    -source 8 -target 8 \
    -encoding UTF-8 \
    -d "$SB_BUILD/classes" \
    $JAVA_FILES

# Step 4: Dex with d8
echo "[4/6] Running d8..."
CLASS_FILES=$(find "$SB_BUILD/classes" -name "*.class")
"$D8" --min-api 28 --lib "$ANDROID_JAR" --output "$SB_BUILD/dex" $CLASS_FILES

# Step 5: Add classes.dex and zipalign
echo "[5/6] Packaging & aligning APK..."
cp "$SB_BUILD/unsigned.apk" "$SB_BUILD/with_dex.apk"
(cd "$SB_BUILD/dex" && zip -q "$SB_BUILD/with_dex.apk" classes.dex)
"$ZIPALIGN" -f -p 4 "$SB_BUILD/with_dex.apk" "$SB_BUILD/aligned.apk"

# Step 6: Sign APK
echo "[6/6] Signing APK..."
"$APKSIGNER" sign \
    --ks "$KEYSTORE" \
    --ks-key-alias androiddebugkey \
    --ks-pass pass:android \
    --key-pass pass:android \
    --out "$SB_BUILD/voyah-ui-storybook.apk" \
    "$SB_BUILD/aligned.apk"

echo "--------------------------------------------------------"
echo "  STORYBOOK BUILD SUCCESSFUL!"
echo "  APK: $SB_BUILD/voyah-ui-storybook.apk ($(du -h "$SB_BUILD/voyah-ui-storybook.apk" | cut -f1))"
echo "--------------------------------------------------------"
