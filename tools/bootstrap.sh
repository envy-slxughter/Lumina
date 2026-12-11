#!/usr/bin/env bash
# Provisions the Android build toolchain used by this project into a cache outside
# the saved tree. Safe to re-run: every step is skipped when already present.
#
#   tools/bootstrap.sh          # install toolchain
#   tools/bootstrap.sh build    # install toolchain, then assembleDebug
#
set -euo pipefail

CACHE="${ANDROID_BUILD_CACHE:-$HOME/.cache/android-build}"
JDK_DIR="$CACHE/jdk"
GRADLE_DIR="$CACHE/gradle-8.9"
SDK_DIR="$CACHE/sdk"

JDK_URL="https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.13%2B11/OpenJDK17U-jdk_x64_linux_hotspot_17.0.13_11.tar.gz"
GRADLE_URL="https://services.gradle.org/distributions/gradle-8.9-bin.zip"
CMDLINE_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"

mkdir -p "$CACHE"

if [ ! -x "$JDK_DIR/bin/java" ]; then
  echo "==> JDK 17.0.13"
  mkdir -p "$CACHE/jdk-tmp"
  curl -sSL --fail -o "$CACHE/jdk.tar.gz" "$JDK_URL"
  tar xzf "$CACHE/jdk.tar.gz" -C "$CACHE/jdk-tmp"
  rm -rf "$JDK_DIR"
  mv "$CACHE"/jdk-tmp/jdk-17.0.13+11 "$JDK_DIR"
  rm -rf "$CACHE/jdk-tmp" "$CACHE/jdk.tar.gz"
fi

if [ ! -x "$GRADLE_DIR/bin/gradle" ]; then
  echo "==> Gradle 8.9"
  curl -sSL --fail -o "$CACHE/gradle.zip" "$GRADLE_URL"
  unzip -q -o "$CACHE/gradle.zip" -d "$CACHE"
  rm -f "$CACHE/gradle.zip"
fi

if [ ! -x "$SDK_DIR/cmdline-tools/latest/bin/sdkmanager" ]; then
  echo "==> Android command-line tools"
  mkdir -p "$SDK_DIR/cmdline-tools"
  curl -sSL --fail -o "$CACHE/cmdline-tools.zip" "$CMDLINE_URL"
  unzip -q -o "$CACHE/cmdline-tools.zip" -d "$CACHE/cmdline-tmp"
  rm -rf "$SDK_DIR/cmdline-tools/latest"
  mv "$CACHE/cmdline-tmp/cmdline-tools" "$SDK_DIR/cmdline-tools/latest"
  rm -rf "$CACHE/cmdline-tmp" "$CACHE/cmdline-tools.zip"
fi

export JAVA_HOME="$JDK_DIR"
export ANDROID_HOME="$SDK_DIR"
export JAVA_TOOL_OPTIONS="-Djava.net.preferIPv6Addresses=true"
export PATH="$JDK_DIR/bin:$PATH"

SDKMANAGER="$SDK_DIR/cmdline-tools/latest/bin/sdkmanager"
if [ ! -d "$SDK_DIR/platforms/android-35" ] || [ ! -d "$SDK_DIR/build-tools/35.0.0" ]; then
  echo "==> SDK platform 35 + build-tools 35.0.0"
  yes | "$SDKMANAGER" --sdk_root="$SDK_DIR" --licenses >/dev/null 2>&1 || true
  "$SDKMANAGER" --sdk_root="$SDK_DIR" "platform-tools" "platforms;android-35" "build-tools;35.0.0"
fi

echo "==> Toolchain ready in $CACHE"

if [ "${1:-}" = "build" ]; then
  cd "$(dirname "$0")/.."
  exec "$GRADLE_DIR/bin/gradle" assembleDebug --no-daemon --console=plain "$@"
fi
