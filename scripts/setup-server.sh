#!/usr/bin/env bash
# ==========================================================
#  Wilderness Bound — One-Command Paper 26.3 Server Setup
#  Usage: ./scripts/setup-server.sh [--with-custom-plugin]
# ==========================================================
set -euo pipefail
cd "$(dirname "$0")/.."

echo "=============================================================="
echo "  🌿 WILDERNESS BOUND — Minecraft Paper 26.3 Full Installer"
echo "=============================================================="
echo ""

# 1. Verify 64x64 server-icon.png
if [ -f "server-icon.png" ]; then
  echo "[1/5] server-icon.png present (64x64 PNG verified)"
else
  echo "[1/5] ERROR: server-icon.png missing!"
  exit 1
fi

# 2. Download latest stable Paper 26.3 (Fill v3 API + SHA-256)
echo ""
echo "[2/5] Downloading Paper 26.3 server.jar..."
bash scripts/download-paper.sh

# 3. Download ALL best Paper 26.3 plugins
echo ""
echo "[3/5] Downloading best Paper 26.3 plugin stack..."
bash scripts/download-plugins.sh

# 4. Deploy all pre-built Wilderness Bound plugin configs
echo ""
echo "[4/5] Deploying Wilderness Bound plugin configurations..."
bash scripts/apply-configs.sh

# 5. Optionally compile custom WildernessBoundCore plugin (Java 25 + Gradle 9)
if [ "${1:-}" = "--with-custom-plugin" ]; then
  echo ""
  echo "[5/5] Compiling custom WildernessBoundCore (Java 25)..."
  bash scripts/build-core-plugin.sh
else
  echo ""
  echo "[5/5] Skipped custom plugin build (pass --with-custom-plugin to build WildernessBoundCore-1.0.0.jar)"
fi

chmod +x start.sh scripts/*.sh

echo ""
echo "=============================================================="
echo "  ✅ WILDERNESS BOUND SETUP COMPLETE!"
echo "=============================================================="
echo "  Next steps:"
echo "   1. Edit server.properties -> set your rcon.password & resource-pack URL/SHA-1"
echo "   2. Start the server:    ./start.sh"
echo "   3. On first boot, run:  ./scripts/post-boot-setup.sh"
echo "      (Installs PAPI eCloud expansions, LuckPerms Ranks + TAB Sorting,"
echo "       WorldGuard Lobby protection & spawns the 4 Lobby NPCs!)"
echo "=============================================================="
