#!/usr/bin/env bash
# ==========================================================
#  Wilderness Bound — Best Paper 26.3 Plugin Auto-Downloader
#  Downloads EVERY recommended plugin for Paper 26.3 from:
#   - Official Modrinth API v2 (26.3 compatible Paper builds)
#   - Official GeyserMC & LuckPerms Download APIs
#   - Verified GitHub Releases (StopESP, ProtocolLib, etc.)
#
#  Usage:
#    ./scripts/download-plugins.sh            (full stack: all existing 16 + additions!)
#    ./scripts/download-plugins.sh --core-new (core + requested additions only)
# ==========================================================
set -uo pipefail
cd "$(dirname "$0")/.."

MC_VERSION="${MC_VERSION:-26.3}"
UA="WildernessBound-Setup/1.0 (https://github.com/BT-Studio-dev/Wilderness-Bound)"
MODE="${1:-}"
mkdir -p plugins

OK_COUNT=0
WARN_COUNT=0

echo "=========================================================="
echo "  Wilderness Bound — Downloading Best Paper ${MC_VERSION} Plugins"
echo "=========================================================="

download_jar() {
  local label="$1"
  local url="$2"
  local out="$3"
  if curl -fsSL -H "User-Agent: ${UA}" -o "plugins/${out}" "${url}"; then
    if head -c 2 "plugins/${out}" | grep -q "PK"; then
      echo "  [OK]   ${label} -> plugins/${out}"
      OK_COUNT=$((OK_COUNT + 1))
      return 0
    else
      rm -f "plugins/${out}"
    fi
  fi
  return 1
}

download_modrinth() {
  local label="$1"
  local slug="$2"
  local filename="$3"

  local url tag="${MC_VERSION}"
  # 1. Try exact MC 26.3 + Paper loader release first
  url=$(curl -fsSL -H "User-Agent: ${UA}" \
    "https://api.modrinth.com/v2/project/${slug}/version?loaders=%5B%22paper%22%5D&game_versions=%5B%22${MC_VERSION}%22%5D" 2>/dev/null \
    | jq -r 'first(.[] | select(.files != null and (.files | length > 0)) | .files[0].url) // empty' 2>/dev/null || true)

  # 2. Fallback: any loader listed for 26.3
  if [ -z "${url}" ]; then
    url=$(curl -fsSL -H "User-Agent: ${UA}" \
      "https://api.modrinth.com/v2/project/${slug}/version?game_versions=%5B%22${MC_VERSION}%22%5D" 2>/dev/null \
      | jq -r 'first(.[] | select(.files != null and (.files | length > 0)) | .files[0].url) // empty' 2>/dev/null || true)
    tag="${MC_VERSION}-compat"
  fi

  # 3. Fallback: latest Paper release
  if [ -z "${url}" ]; then
    url=$(curl -fsSL -H "User-Agent: ${UA}" \
      "https://api.modrinth.com/v2/project/${slug}/version?loaders=%5B%22paper%22%5D" 2>/dev/null \
      | jq -r 'first(.[] | select(.files != null and (.files | length > 0)) | .files[0].url) // empty' 2>/dev/null || true)
    tag="latest-paper"
  fi

  if [ -n "${url}" ] && download_jar "${label} (${tag})" "${url}" "${filename}"; then
    return 0
  fi

  echo "  [WARN] ${label} (${slug}) — auto-download failed; download from https://modrinth.com/project/${slug}"
  WARN_COUNT=$((WARN_COUNT + 1))
  return 1
}

download_luckperms() {
  local url
  url=$(curl -fsSL -H "User-Agent: ${UA}" "https://metadata.luckperms.net/data/all" 2>/dev/null \
    | jq -r '.downloads.bukkit // empty' 2>/dev/null || true)
  if [ -n "${url}" ] && download_jar "LuckPerms (official Bukkit jar)" "${url}" "LuckPerms.jar"; then
    return 0
  fi
  download_modrinth "LuckPerms" "luckperms" "LuckPerms.jar"
}

download_github_latest() {
  local label="$1"
  local repo="$2"
  local filename="$3"
  local asset_regex="${4:-\\.jar$}"
  local direct_fallback="${5:-}"
  local url

  url=$(curl -fsSL -H "User-Agent: ${UA}" "https://api.github.com/repos/${repo}/releases/latest" 2>/dev/null \
    | jq -r --arg re "${asset_regex}" 'first(.assets[] | select(.name | test($re)) | select(.name | (endswith("-plain.jar") | not)) | .browser_download_url) // empty' 2>/dev/null || true)

  if [ -z "${url}" ]; then
    url=$(curl -fsSL -H "User-Agent: ${UA}" "https://api.github.com/repos/${repo}/releases?per_page=1" 2>/dev/null \
      | jq -r --arg re "${asset_regex}" 'first(.[0].assets[] | select(.name | test($re)) | select(.name | (endswith("-plain.jar") | not)) | .browser_download_url) // empty' 2>/dev/null || true)
  fi

  if [ -n "${url}" ] && download_jar "${label} (GitHub ${repo})" "${url}" "${filename}"; then
    return 0
  fi
  if [ -n "${direct_fallback}" ] && download_jar "${label} (Direct GitHub JAR)" "${direct_fallback}" "${filename}"; then
    return 0
  fi

  echo "  [WARN] ${label} — check https://github.com/${repo}/releases"
  WARN_COUNT=$((WARN_COUNT + 1))
  return 1
}

if [ "${MODE}" != "--core-new" ]; then
  echo ""
  echo "--- 0. Your Existing 16 Plugins (AuthMe, BlueMap, Chunky, Geyser, Floodgate, GriefPrevention, SkinsRestorer...) ---"
  download_github_latest "AuthMe"          "AuthMe/AuthMeReloaded"            "AuthMe-6.1.0-Paper.jar"  "^AuthMe-.*Paper.*\\.jar$" "https://github.com/AuthMe/AuthMeReloaded/releases/download/6.1.0/AuthMe-6.1.0-Paper.jar"
  download_github_latest "BlueMap"         "BlueMap-Minecraft/BlueMap"        "bluemap-5.31-paper.jar"  "^bluemap-.*paper\\.jar$"  "https://github.com/BlueMap-Minecraft/BlueMap/releases/download/v5.31/bluemap-5.31-paper.jar"
  download_modrinth      "Chunky"          "chunky"                           "Chunky.jar"
  download_jar "Floodgate (GeyserMC API)"  "https://download.geysermc.org/v2/projects/floodgate/versions/latest/builds/latest/downloads/spigot" "floodgate-spigot.jar" || WARN_COUNT=$((WARN_COUNT + 1))
  download_jar "Geyser (GeyserMC API 26.3)" "https://download.geysermc.org/v2/projects/geyser/versions/latest/builds/latest/downloads/spigot" "Geyser-Spigot.jar" || WARN_COUNT=$((WARN_COUNT + 1))
  download_modrinth      "GriefPrevention" "griefprevention"                  "GriefPrevention.jar"
  download_github_latest "SkinsRestorer"   "SkinsRestorer/SkinsRestorer"      "SkinsRestorer.jar"       "^SkinsRestorer\\.jar$"     "https://github.com/SkinsRestorer/SkinsRestorer/releases/download/15.12.7/SkinsRestorer.jar"
fi

echo ""
echo "--- 1. Core, Permissions & Libraries ---"
if [ -f "plugins/Vault.jar" ]; then
  echo "  [SKIP] VaultUnlocked — existing plugins/Vault.jar detected (keep ONE Vault bridge to avoid conflicts)"
else
  download_modrinth "VaultUnlocked"   "vaultunlocked"   "VaultUnlocked.jar"
fi
download_luckperms
download_modrinth "PlaceholderAPI"  "placeholderapi"  "PlaceholderAPI.jar"
download_github_latest "ViaVersion (5.13.2)"   "ViaVersion/ViaVersion"              "ViaVersion-5.13.2.jar"          "^ViaVersion-[0-9].*\\.jar$"     "https://github.com/ViaVersion/ViaVersion/releases/download/5.13.2/ViaVersion-5.13.2.jar"
download_github_latest "ViaBackwards (5.13.2)" "ViaVersion/ViaBackwards"            "ViaBackwards-5.13.2.jar"        "^ViaBackwards-[0-9].*\\.jar$"   "https://github.com/ViaVersion/ViaBackwards/releases/download/5.13.2/ViaBackwards-5.13.2.jar"
download_github_latest "ViaRewind (4.2.1)"     "ViaVersion/ViaRewind"               "ViaRewind-4.2.1.jar"            "^ViaRewind-[0-9].*\\.jar$"      "https://github.com/ViaVersion/ViaRewind/releases/download/4.2.1/ViaRewind-4.2.1.jar"
download_github_latest "PacketEvents"          "retrooper/packetevents"            "packetevents-spigot-2.15.1.jar" "^packetevents-spigot-.*\\.jar$" "https://github.com/retrooper/packetevents/releases/download/v2.15.1/packetevents-spigot-2.15.1.jar"
download_github_latest "WorldEdit"             "EngineHub/WorldEdit"                "WorldEdit.jar"                  ""                              ""
download_github_latest "WorldGuard"            "EngineHub/WorldGuard"               "WorldGuard.jar"                 ""                              ""

echo ""
echo "--- 2. NPCs (FancyNpcs) ---"
download_modrinth "FancyNpcs"       "fancynpcs"       "FancyNpcs.jar"

echo ""
echo "--- 3. Lobby & GUIs (HLobbySpawn + DeluxeMenus) ---"
download_modrinth "HLobbySpawn"     "hlobbyspawn"     "HLobbySpawn.jar"
download_modrinth "DeluxeMenus"     "deluxemenus"     "DeluxeMenus.jar"

echo ""
echo "--- 4. TAB, Animated Scoreboard, Rank Icons & Player Tags (5 YouTube Videos!) ---"
download_modrinth "TAB"             "tab-was-taken"   "TAB.jar"
download_modrinth "LPC"             "4o7Lp9aB"        "LPC.jar"
download_modrinth "SupremeTags"     "supremetags"     "SupremeTags.jar"
download_modrinth "NBT-API"         "nbtapi"          "NBTAPI.jar"

echo ""
echo "--- 5. Money Shop & Economy (OpenEco + EconomyShopGUI + EssentialsX) ---"
download_modrinth "OpenEco"         "openeco"         "OpenEco.jar"
download_modrinth "EconomyShopGUI"  "economyshopgui"  "EconomyShopGUI.jar"
download_modrinth "EssentialsX"     "essentialsx"     "EssentialsX.jar"

echo ""
echo "--- 6. Ban & Moderation (LibertyBans + CoreProtect) ---"
download_modrinth "LibertyBans"     "libertybans"     "LibertyBans.jar"
download_modrinth "CoreProtect"     "coreprotect"     "CoreProtect.jar"

echo ""
echo "--- 7. Anti-Chesting-Hacker / Anti-Cheat Stack ---"
download_github_latest "ProtocolLib (26.3)"  "dmulloy2/ProtocolLib"              "ProtocolLib.jar"       "^ProtocolLib\\.jar$"           "https://github.com/dmulloy2/ProtocolLib/releases/download/dev-build/ProtocolLib.jar"
download_modrinth      "GrimAC"              "grimac"                           "GrimAC.jar"
download_modrinth      "RaycastedAntiESP"    "raycasted-anti-esp"               "RaycastedAntiESP.jar"
download_github_latest "StopESP"             "TejasLamba2006/StopESP"            "StopESP.jar"           "^StopESP-.*\\.jar$"            "https://github.com/TejasLamba2006/StopESP/releases/download/v1.0.0/StopESP-1.0.0.jar"
download_github_latest "Orebfuscator (26.3)" "Imprex-Development/orebfuscator"   "Orebfuscator.jar"      "^orebfuscator-bukkit-.*\\.jar$" "https://github.com/Imprex-Development/orebfuscator/releases/download/5.6.2/orebfuscator-bukkit-5.6.2.jar"
# DISABLED: AntiXRAY has no Paper 26.3 build (all releases are API 26.4) -> download_github_latest "AntiXRAY"            "henriquescrrrr/carrageis-antixray" "AntiXRAY.jar"          "^antixray-.*\\.jar$"           "https://github.com/henriquescrrrr/carrageis-antixray/releases/download/v2.2.0-mc26.4/antixray-2.2.0%2Bmc26.4.jar"

echo ""
echo "=========================================================="
echo "  Download Summary: ${OK_COUNT} downloaded, ${WARN_COUNT} need manual check"
echo "=========================================================="
echo "  (Note: Paper 26.3 also has built-in Anti-XRay engine-mode 2 enabled in config/paper-world-defaults.yml!)"
echo "  (Note: For full GitHub-first download including Vault.jar & all 16 existing plugins, run ./scripts/download-github-plugins.sh)"
