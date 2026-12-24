#!/usr/bin/env bash
# ==========================================================
#  Wilderness Bound — Install & Verify Lobby Schematic (lobby.schem)
#  Usage:
#    ./scripts/setup-lobby-schematic.sh [optional-path-to-lobby-file]
#  Handles 'lobby.scheme' -> 'lobby.schem' rename automatically!
# ==========================================================
set -euo pipefail
cd "$(dirname "$0")/.."

SRC="${1:-}"

if [ -z "$SRC" ]; then
  if [ -f "schematics/lobby.schem" ]; then
    SRC="schematics/lobby.schem"
  elif [ -f "schematics/lobby.scheme" ]; then
    SRC="schematics/lobby.scheme"
  elif [ -f "lobby.schem" ]; then
    SRC="lobby.schem"
  elif [ -f "lobby.scheme" ]; then
    SRC="lobby.scheme"
  else
    echo "[Wilderness Bound] Usage: ./scripts/setup-lobby-schematic.sh /path/to/lobby.scheme"
    echo "  Place your file at ./schematics/lobby.schem (or ./lobby.scheme) and run again."
    exit 1
  fi
fi

if [ ! -f "$SRC" ]; then
  echo "[ERROR] File not found: $SRC"
  exit 1
fi

DEST_DIR="plugins/WorldEdit/schematics"
mkdir -p "$DEST_DIR" schematics

# WorldEdit 7.4.7 ONLY reads .schem or .schematic (never .scheme!)
cp "$SRC" "schematics/lobby.schem"
cp "$SRC" "${DEST_DIR}/lobby.schem"

SIZE=$(wc -c < "${DEST_DIR}/lobby.schem")
MAGIC=$(od -An -tx1 -N2 "${DEST_DIR}/lobby.schem" | tr -d ' \n')

echo "[Wilderness Bound] Installed lobby schematic -> ${DEST_DIR}/lobby.schem (${SIZE} bytes)"
if [ "$MAGIC" = "1f8b" ]; then
  echo "  [OK] Valid GZIP / Sponge .schem header detected (0x1f8b)!"
else
  echo "  [WARN] Header is 0x${MAGIC} (expected 0x1f8b for modern .schem or NBT 0x0a for legacy .schematic)."
  echo "         If WorldEdit fails to load it, verify it was exported with //schem save lobby."
fi

echo ""
echo "Next steps in Minecraft (as OP):"
echo "  1. In console:  /worldedit reload"
echo "  2. Stand at your desired lobby origin (e.g. 0, 100, 0) in Creative and run:"
echo "       //schem load lobby"
echo "       //paste -a"
echo "  3. Stand on your lobby spawn point and run:"
echo "       hlobbyspawn setspawn"
echo "       setworldspawn"
echo "       lobby setspawn"
echo "  4. See schematics/lobby-paste-commands.txt for WorldGuard protection flags & FancyNpcs!"
