#!/usr/bin/env bash
# ==========================================================
#  Wilderness Bound — Build Custom WildernessBoundCore Plugin (Java 25 / Paper 26.3)
# ==========================================================
set -euo pipefail
cd "$(dirname "$0")/.."

echo "[Wilderness Bound] Building custom WildernessBoundCore-1.0.0.jar (Paper 26.3 / Java 25)..."
cd plugins-src/WildernessBoundCore

if [ -f "./gradlew" ]; then
  chmod +x ./gradlew
  ./gradlew build --no-daemon "$@"
elif command -v gradle >/dev/null 2>&1; then
  gradle build --no-daemon "$@"
else
  echo "[Wilderness Bound] ERROR: Gradle not found! Install Gradle 9+ with Java 25 or run:"
  echo "  cd plugins-src/WildernessBoundCore && gradle wrapper && ./gradlew build"
  exit 1
fi

mkdir -p ../../plugins
cp build/libs/WildernessBoundCore-*.jar ../../plugins/
echo "[Wilderness Bound] Built & installed -> ./plugins/WildernessBoundCore-1.0.0.jar"
