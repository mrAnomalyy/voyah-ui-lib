# Cross-platform (linux/amd64 and linux/arm64) Storybook snapshot & banner renderer
FROM eclipse-temurin:17-jdk-jammy

ARG GRADLE_VERSION=8.5
ARG CMDLINE_TOOLS_VERSION=11076708
ARG ANDROID_COMPILE_SDK=34
ARG ANDROID_BUILD_TOOLS=34.0.0

ENV DEBIAN_FRONTEND=noninteractive \
    ANDROID_HOME=/opt/android-sdk \
    ANDROID_SDK_ROOT=/opt/android-sdk \
    GRADLE_HOME=/opt/gradle/gradle-${GRADLE_VERSION} \
    PATH=/opt/gradle/gradle-${GRADLE_VERSION}/bin:/opt/android-sdk/cmdline-tools/latest/bin:/opt/android-sdk/build-tools/${ANDROID_BUILD_TOOLS}:${PATH}

# System dependencies and Cyrillic/Latin fonts for ImageMagick banner rendering
RUN apt-get update && apt-get install -y --no-install-recommends \
        ca-certificates \
        curl \
        unzip \
        imagemagick \
        fonts-dejavu-core \
        fonts-liberation \
        fonts-noto-core \
    && rm -rf /var/lib/apt/lists/*

# Install pinned Gradle 8.5 (compatible with AGP 8.2.2)
RUN mkdir -p /opt/gradle \
    && curl -fsSL "https://services.gradle.org/distributions/gradle-${GRADLE_VERSION}-bin.zip" -o /tmp/gradle.zip \
    && unzip -q /tmp/gradle.zip -d /opt/gradle \
    && rm -f /tmp/gradle.zip

# Install minimal Android SDK command-line tools, platform-34, and build-tools 34.0.0
RUN mkdir -p "${ANDROID_HOME}/cmdline-tools" \
    && curl -fsSL "https://dl.google.com/android/repository/commandlinetools-linux-${CMDLINE_TOOLS_VERSION}_latest.zip" -o /tmp/cmdline-tools.zip \
    && unzip -q /tmp/cmdline-tools.zip -d "${ANDROID_HOME}/cmdline-tools" \
    && mv "${ANDROID_HOME}/cmdline-tools/cmdline-tools" "${ANDROID_HOME}/cmdline-tools/latest" \
    && rm -f /tmp/cmdline-tools.zip \
    && yes | sdkmanager --licenses > /dev/null \
    && sdkmanager "platforms;android-${ANDROID_COMPILE_SDK}" "build-tools;${ANDROID_BUILD_TOOLS}" \
    && rm -rf /root/.android/cache

WORKDIR /workspace

ENV OUT_DIR=/workspace/docs/storybook \
    SKIP_BANNER=0

CMD ["bash", "-lc", "set -euo pipefail; mkdir -p \"$OUT_DIR\"; gradle -p /workspace/tools/snapshot-runner --no-daemon testDebugUnitTest -Dvoyah.snapshot.out=\"$OUT_DIR\"; if [ \"$SKIP_BANNER\" != \"1\" ]; then /workspace/scripts/generate_landing_banner.sh --dir \"$OUT_DIR\" --out \"$OUT_DIR/hero_landing.png\"; fi"]
