#!/usr/bin/env bash
# ==========================================================
#  Wilderness Bound — Paper 26.3 Startup Script (Linux/macOS)
# ==========================================================
set -euo pipefail
cd "$(dirname "$0")"

# 1. Check Java 25 (required for Minecraft / Paper 26.3)
if ! command -v java >/dev/null 2>&1; then
  echo "[Wilderness Bound] ERROR: Java not found! Paper 26.3 requires Java 25."
  echo "Install Eclipse Temurin / OpenJDK 25 and try again."
  exit 1
fi

JAVA_MAJOR=$(java -version 2>&1 | awk -F[\".] '/version/ {print ($2 == "1") ? $3 : $2}')
if [ "${JAVA_MAJOR:-0}" -lt 25 ]; then
  echo "[Wilderness Bound] WARNING: Detected Java ${JAVA_MAJOR}. Paper 26.3 requires Java 25!"
fi

# 2. Auto-download latest stable Paper 26.3 server.jar if missing
if [ ! -f "paper.jar" ]; then
  echo "[Wilderness Bound] paper.jar not found — downloading latest stable Paper 26.3..."
  bash scripts/download-paper.sh
fi

# 3. Deploy any pre-built Wilderness Bound configs into ./plugins/ if not yet present
if [ -f "scripts/apply-configs.sh" ]; then
  bash scripts/apply-configs.sh --if-missing
fi

# 4. Launch Paper 26.3
echo "[Wilderness Bound] Starting Paper 26.3 server..."
exec java @user_jvm_args.txt -jar paper.jar --nogui "$@"
