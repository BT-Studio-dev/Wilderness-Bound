#!/usr/bin/env bash
# Downloads the missing .jar files for StopESP, ProtocolLib (Paper 26.3), PacketEvents,
# Orebfuscator (5.6.2), ViaVersion (5.13.2), ViaBackwards (5.13.2), ViaRewind (4.2.1), and AntiXRAY.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"
PLUGINS_DIR="${1:-$ROOT_DIR/plugins}"
mkdir -p "$PLUGINS_DIR"

download_jar() {
  local name="$1"
  local url="$2"
  local dest="$PLUGINS_DIR/$name"
  echo "Downloading $name ..."
  if curl -fSL --retry 2 -A "WildernessBound-Setup/1.0" -o "$dest.tmp" "$url"; then
    if head -c 2 "$dest.tmp" | grep -q "PK"; then
      mv "$dest.tmp" "$dest"
      echo "  [OK] $name ($(wc -c < "$dest") bytes)"
    else
      echo "  [WARN] $name did not look like a valid JAR (PK header missing); removing temp file."
      rm -f "$dest.tmp"
    fi
  else
    echo "  [FAIL] Could not download $name from $url"
    rm -f "$dest.tmp"
    return 1
  fi
}

download_jar "StopESP-1.0.0.jar"                "https://github.com/TejasLamba2006/StopESP/releases/download/v1.0.0/StopESP-1.0.0.jar"
download_jar "ProtocolLib.jar"                  "https://github.com/dmulloy2/ProtocolLib/releases/download/dev-build/ProtocolLib.jar"
download_jar "packetevents-spigot-2.15.1.jar"   "https://github.com/retrooper/packetevents/releases/download/v2.15.1/packetevents-spigot-2.15.1.jar"
download_jar "orebfuscator-bukkit-5.6.2.jar"    "https://github.com/Imprex-Development/orebfuscator/releases/download/5.6.2/orebfuscator-bukkit-5.6.2.jar"
download_jar "ViaVersion-5.13.2.jar"            "https://github.com/ViaVersion/ViaVersion/releases/download/5.13.2/ViaVersion-5.13.2.jar"
download_jar "ViaBackwards-5.13.2.jar"          "https://github.com/ViaVersion/ViaBackwards/releases/download/5.13.2/ViaBackwards-5.13.2.jar"
download_jar "ViaRewind-4.2.1.jar"              "https://github.com/ViaVersion/ViaRewind/releases/download/4.2.1/ViaRewind-4.2.1.jar"
# DISABLED: AntiXRAY has no Paper 26.3 build (all releases are API 26.4) -> download_jar "antixray-2.2.0+mc26.4.jar"        "https://github.com/henriquescrrrr/carrageis-antixray/releases/download/v2.2.0-mc26.4/antixray-2.2.0%2Bmc26.4.jar"

echo ""
echo "Done! Remember: WildernessBoundCore is custom Java 25 source code in plugins-src/WildernessBoundCore/."
echo "Build it with: ./scripts/build-core-plugin.sh (requires JDK 25 + Gradle) or remove empty plugins/WildernessBoundCore/."
