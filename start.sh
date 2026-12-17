#!/usr/bin/env bash
set -euo pipefail

# Wilderness-Bound launcher — Paper 26.3 (Java 25 required)
# Tuned for a 4 GB (4096 MB) RAM plan / container & 125% CPU (1.25 vCPU).
# Leaves ~1 GB headroom outside the JVM heap for metaspace, Netty, Geyser, and OS/container
# overhead to prevent the Linux/Pterodactyl OOM killer from stopping the server.

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

JAVA_BIN="${JAVA_BIN:-java}"
SERVER_JAR="${SERVER_JAR:-server.jar}"
MIN_RAM="${MIN_RAM:-3072M}"
MAX_RAM="${MAX_RAM:-3072M}"
# Set ALWAYS_PRETOUCH=false if running inside a strict container that kills pre-touched heap on startup.
ALWAYS_PRETOUCH="${ALWAYS_PRETOUCH:-true}"

if ! command -v "$JAVA_BIN" >/dev/null 2>&1; then
  echo "Error: '$JAVA_BIN' not found. Paper 26.3 requires Java 25 (e.g. Eclipse Temurin 25)." >&2
  exit 1
fi

java_ver_raw="$("$JAVA_BIN" -version 2>&1 | head -n 1)"
java_major="$(echo "$java_ver_raw" | sed -nE 's/.*"([0-9]+)(\.[0-9]+)*.*".*/\1/p')"
if [[ -n "$java_major" && "$java_major" -lt 25 ]]; then
  echo "Error: Paper 26.3 requires Java 25 or newer, found: ${java_ver_raw}" >&2
  exit 1
fi

if [[ ! -f "$SERVER_JAR" ]]; then
  echo "Error: ${SERVER_JAR} not found. Run ./scripts/install.sh first." >&2
  exit 1
fi

# Official Paper 26.3 Fill API recommended flags (including Java 25 Compact Object Headers).
JVM_FLAGS=(
  "-Xms${MIN_RAM}"
  "-Xmx${MAX_RAM}"
  "-XX:+UseCompactObjectHeaders"
  "-XX:+DisableExplicitGC"
  "-XX:+PerfDisableSharedMem"
  "-XX:+UnlockExperimentalVMOptions"
  "-XX:+UseG1GC"
  "-XX:G1HeapRegionSize=8M"
  "-XX:G1MaxNewSizePercent=40"
  "-XX:G1MixedGCCountTarget=4"
  "-XX:G1MixedGCLiveThresholdPercent=90"
  "-XX:G1NewSizePercent=30"
  "-XX:G1RSetUpdatingPauseTimePercent=5"
  "-XX:G1ReservePercent=20"
  "-XX:InitiatingHeapOccupancyPercent=15"
  "-XX:MaxTenuringThreshold=1"
  "-XX:SurvivorRatio=32"
  "-Dusing.aikars.flags=https://mcflags.emc.gs"
  "-Daikars.new.flags=true"
  "-Dpaper.playerconnection.keepalive=60"
  "-Dterminal.jline=false"
  "-Dterminal.ansi=true"
)

if [[ "$ALWAYS_PRETOUCH" == "true" ]]; then
  JVM_FLAGS+=("-XX:+AlwaysPreTouch")
fi

exec "$JAVA_BIN" "${JVM_FLAGS[@]}" -jar "$SERVER_JAR" --nogui
