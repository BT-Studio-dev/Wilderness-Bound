#!/usr/bin/env bash
# ==========================================================
#  Wilderness Bound — Download Paper 26.3 (Fill API v3 + SHA-256)
# ==========================================================
set -euo pipefail
cd "$(dirname "$0")/.."

VERSION="${PAPER_VERSION:-26.3}"
USER_AGENT="WildernessBound-Setup/1.0 (https://github.com/BT-Studio-dev/Wilderness-Bound)"
API_URL="https://fill.papermc.io/v3/projects/paper/versions/${VERSION}/builds"

echo "[Wilderness Bound] Fetching stable Paper ${VERSION} build metadata from Fill v3 API..."

BUILDS_JSON=$(curl -fsSL -H "User-Agent: ${USER_AGENT}" "${API_URL}")
STABLE_BUILD=$(echo "${BUILDS_JSON}" | jq -c 'first(.[] | select(.channel == "STABLE"))')

if [ -z "${STABLE_BUILD}" ] || [ "${STABLE_BUILD}" = "null" ]; then
  echo "[Wilderness Bound] No STABLE build found for ${VERSION}; falling back to latest build..."
  STABLE_BUILD=$(echo "${BUILDS_JSON}" | jq -c '.[0]')
fi

BUILD_ID=$(echo "${STABLE_BUILD}" | jq -r '.id')
DOWNLOAD_URL=$(echo "${STABLE_BUILD}" | jq -r '.downloads."server:default".url')
EXPECTED_SHA256=$(echo "${STABLE_BUILD}" | jq -r '.downloads."server:default".checksums.sha256')

echo "[Wilderness Bound] Downloading Paper ${VERSION} Build #${BUILD_ID}..."
curl -fL -H "User-Agent: ${USER_AGENT}" -o paper.jar.tmp "${DOWNLOAD_URL}"

echo "[Wilderness Bound] Verifying SHA-256 checksum..."
ACTUAL_SHA256=$(sha256sum paper.jar.tmp | awk '{print $1}')
if [ "${EXPECTED_SHA256}" != "null" ] && [ -n "${EXPECTED_SHA256}" ] && [ "${ACTUAL_SHA256}" != "${EXPECTED_SHA256}" ]; then
  echo "[Wilderness Bound] ERROR: SHA-256 mismatch!"
  echo "  Expected: ${EXPECTED_SHA256}"
  echo "  Actual:   ${ACTUAL_SHA256}"
  rm -f paper.jar.tmp
  exit 1
fi

mv paper.jar.tmp paper.jar
echo "[Wilderness Bound] Paper ${VERSION} Build #${BUILD_ID} installed -> ./paper.jar (SHA-256 verified!)"
