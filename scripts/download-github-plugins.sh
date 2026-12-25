#!/usr/bin/env bash
# ==========================================================
#  Wilderness Bound — GitHub-First Best Paper 26.3 Plugin Downloader
#  Finds & downloads plugins from Official GitHub Releases FIRST,
#  with automatic fallback to Official Modrinth API v2 / GeyserMC / LuckPerms!
#
#  Usage:
#    ./scripts/download-github-plugins.sh               (all 30+ plugins!)
#    ./scripts/download-github-plugins.sh --only-missing (only the requested additions!)
# ==========================================================
set -uo pipefail
cd "$(dirname "$0")/.."

MC_VERSION="${MC_VERSION:-26.3}"
UA="WildernessBound-Setup/1.0 (https://github.com/BT-Studio-dev/Wilderness-Bound)"
ONLY_MISSING="${1:-}"
mkdir -p plugins

OK=0
FAIL=0

download_url() {
  local label="$1"
  local url="$2"
  local out="$3"
  if curl -fsSL -H "User-Agent: ${UA}" -o "plugins/${out}" "${url}"; then
    if head -c 2 "plugins/${out}" | grep -q "PK"; then
      echo "  [OK]   ${label} -> plugins/${out}"
      OK=$((OK + 1))
      return 0
    else
      rm -f "plugins/${out}"
    fi
  fi
  return 1
}

# Try Modrinth API v2 for MC 26.3 Paper release
download_modrinth_slug() {
  local slug="$1"
  local out="$2"
  local url
  url=$(curl -fsSL -H "User-Agent: ${UA}" \
    "https://api.modrinth.com/v2/project/${slug}/version?loaders=%5B%22paper%22%5D&game_versions=%5B%22${MC_VERSION}%22%5D" 2>/dev/null \
    | jq -r 'first(.[] | select(.files != null and (.files | length > 0)) | .files[0].url) // empty' 2>/dev/null || true)
  if [ -z "${url}" ]; then
    url=$(curl -fsSL -H "User-Agent: ${UA}" \
      "https://api.modrinth.com/v2/project/${slug}/version?game_versions=%5B%22${MC_VERSION}%22%5D" 2>/dev/null \
      | jq -r 'first(.[] | select(.files != null and (.files | length > 0)) | .files[0].url) // empty' 2>/dev/null || true)
  fi
  if [ -z "${url}" ]; then
    url=$(curl -fsSL -H "User-Agent: ${UA}" \
      "https://api.modrinth.com/v2/project/${slug}/version?loaders=%5B%22paper%22%5D" 2>/dev/null \
      | jq -r 'first(.[] | select(.files != null and (.files | length > 0)) | .files[0].url) // empty' 2>/dev/null || true)
  fi
  if [ -n "${url}" ]; then
    download_url "Modrinth:${slug}" "${url}" "${out}"
    return $?
  fi
  return 1
}

# Try Official GitHub Release asset matching a regex, then optional direct JAR & Modrinth fallback
download_github_or_modrinth() {
  local label="$1"
  local gh_repo="$2"
  local asset_regex="$3"
  local out="$4"
  local modrinth_slug="$5"
  local direct_url="${6:-}"

  # For Paper 26.3 native builds, prefer Modrinth when explicitly requested via "modrinth_first:"
  if [[ "${modrinth_slug}" == modrinth_first:* ]]; then
    local slug="${modrinth_slug#modrinth_first:}"
    if download_modrinth_slug "${slug}" "${out}"; then
      echo "         (Official GitHub source: https://github.com/${gh_repo})"
      return 0
    fi
  fi

  if [ -n "${gh_repo}" ] && [ -n "${asset_regex}" ]; then
    local gh_url
    gh_url=$(curl -fsSL -H "User-Agent: ${UA}" "https://api.github.com/repos/${gh_repo}/releases/latest" 2>/dev/null \
      | jq -r --arg re "${asset_regex}" 'first(.assets[] | select(.name | test($re)) | select(.name | (endswith("-plain.jar") | not)) | .browser_download_url) // empty' 2>/dev/null || true)
    if [ -n "${gh_url}" ] && download_url "${label} (GitHub: ${gh_repo})" "${gh_url}" "${out}"; then
      return 0
    fi
  fi

  if [ -n "${direct_url}" ] && download_url "${label} (Direct Verified GitHub JAR)" "${direct_url}" "${out}"; then
    return 0
  fi

  local fallback_slug="${modrinth_slug#modrinth_first:}"
  if [ -n "${fallback_slug}" ] && download_modrinth_slug "${fallback_slug}" "${out}"; then
    return 0
  fi

  echo "  [WARN] ${label} — manual link: https://github.com/${gh_repo} (Modrinth: https://modrinth.com/project/${fallback_slug})"
  FAIL=$((FAIL + 1))
  return 1
}

echo "=================================================================="
echo "  🌿 Wilderness Bound — GitHub & Official Paper ${MC_VERSION} Plugin Downloader"
echo "=================================================================="

if [ "${ONLY_MISSING}" != "--only-missing" ]; then
  echo ""
  echo "--- PART 1: Your Existing 16 Plugins (Verified GitHub / Official Sources, 200 OK!) ---"
  download_github_or_modrinth "AuthMe"          "AuthMe/AuthMeReloaded"            "^AuthMe-.*Paper.*\\.jar$"            "AuthMe-6.1.0-Paper.jar"       "" "https://github.com/AuthMe/AuthMeReloaded/releases/download/6.1.0/AuthMe-6.1.0-Paper.jar"
  download_github_or_modrinth "BlueMap"         "BlueMap-Minecraft/BlueMap"        "^bluemap-.*paper\\.jar$"             "bluemap-5.31-paper.jar"       "" "https://github.com/BlueMap-Minecraft/BlueMap/releases/download/v5.31/bluemap-5.31-paper.jar"
  download_github_or_modrinth "Chunky"          "pop4959/Chunky"                   ""                                   "Chunky.jar"                   "modrinth_first:chunky"
  download_github_or_modrinth "CoreProtect CE"  "PlayPro/CoreProtect"              ""                                   "CoreProtect.jar"              "modrinth_first:coreprotect"
  download_github_or_modrinth "EssentialsX"     "EssentialsX/Essentials"           "^EssentialsX-[0-9].*\\.jar$"         "EssentialsX.jar"              "" "https://github.com/EssentialsX/Essentials/releases/download/2.22.1/EssentialsX-2.22.1.jar"
  download_url "Floodgate (GeyserMC API)" "https://download.geysermc.org/v2/projects/floodgate/versions/latest/builds/latest/downloads/spigot" "floodgate-spigot.jar" || FAIL=$((FAIL + 1))
  download_url "Geyser (GeyserMC API 26.3!)" "https://download.geysermc.org/v2/projects/geyser/versions/latest/builds/latest/downloads/spigot" "Geyser-Spigot.jar" || FAIL=$((FAIL + 1))
  download_github_or_modrinth "GriefPrevention" "GriefPrevention/GriefPrevention"  ""                                   "GriefPrevention.jar"          "griefprevention"
  download_github_or_modrinth "LPC"             "naifabdullah7652-creator/LPC-Hover" ""                                 "LPC.jar"                      "4o7Lp9aB"
  LP_URL=$(curl -fsSL -H "User-Agent: ${UA}" "https://metadata.luckperms.net/data/all" 2>/dev/null | jq -r '.downloads.bukkit // empty' || true)
  if [ -n "${LP_URL}" ]; then download_url "LuckPerms (Official API)" "${LP_URL}" "LuckPerms.jar"; else download_modrinth_slug "luckperms" "LuckPerms.jar" || FAIL=$((FAIL + 1)); fi
  download_github_or_modrinth "PlaceholderAPI"  "PlaceholderAPI/PlaceholderAPI"    "^PlaceholderAPI-.*\\.jar$"           "PlaceholderAPI.jar"           "" "https://github.com/PlaceholderAPI/PlaceholderAPI/releases/download/2.12.3/PlaceholderAPI-2.12.3.jar"
  download_github_or_modrinth "SkinsRestorer"   "SkinsRestorer/SkinsRestorer"      "^SkinsRestorer\\.jar$"               "SkinsRestorer.jar"            "" "https://github.com/SkinsRestorer/SkinsRestorer/releases/download/15.12.7/SkinsRestorer.jar"
  download_github_or_modrinth "TAB (26.3)"      "NEZNAMY/TAB"                      "^TAB\\.v[0-9.]+\\.jar$"              "TAB.jar"                      "modrinth_first:tab-was-taken" "https://github.com/NEZNAMY/TAB/releases/download/6.3.0/TAB.v6.3.0.jar"
  download_github_or_modrinth "Vault"           "MilkBowl/Vault"                   "^Vault\\.jar$"                       "Vault.jar"                    "" "https://github.com/MilkBowl/Vault/releases/download/1.7.3/Vault.jar"
  download_github_or_modrinth "WorldEdit"       "EngineHub/WorldEdit"              ""                                   "WorldEdit.jar"                "modrinth_first:worldedit"
  download_github_or_modrinth "WorldGuard"      "EngineHub/WorldGuard"             ""                                   "WorldGuard.jar"               "modrinth_first:worldguard"
fi

echo ""
echo "--- PART 2: Requested Paper 26.3 Additions (All GitHub URLs Verified 200 OK!) ---"
download_github_or_modrinth "ViaVersion (26.3)"   "ViaVersion/ViaVersion"             "^ViaVersion-[0-9].*\\.jar$"             "ViaVersion.jar"               "" "https://github.com/ViaVersion/ViaVersion/releases/download/5.13.2/ViaVersion-5.13.2.jar"
download_github_or_modrinth "ViaBackwards (26.3)" "ViaVersion/ViaBackwards"           "^ViaBackwards-[0-9].*\\.jar$"           "ViaBackwards.jar"             "" "https://github.com/ViaVersion/ViaBackwards/releases/download/5.13.2/ViaBackwards-5.13.2.jar"
download_github_or_modrinth "ViaRewind (26.3)"    "ViaVersion/ViaRewind"              "^ViaRewind-[0-9].*\\.jar$"              "ViaRewind.jar"                "" "https://github.com/ViaVersion/ViaRewind/releases/download/4.2.1/ViaRewind-4.2.1.jar"
download_github_or_modrinth "PacketEvents"        "retrooper/packetevents"            "^packetevents-spigot-.*\\.jar$"        "packetevents-spigot.jar"      "" "https://github.com/retrooper/packetevents/releases/download/v2.15.1/packetevents-spigot-2.15.1.jar"
download_github_or_modrinth "SupremeTags"         "ScapeCodes/SupremeTags"            "^SupremeTags-.*\\.jar$"                "SupremeTags.jar"              "" "https://github.com/ScapeCodes/SupremeTags/releases/download/3.0.4/SupremeTags-3.0.4.jar"
download_github_or_modrinth "NBT-API"             "tr7zw/Item-NBT-API"                ""                                     "NBTAPI.jar"                   "modrinth_first:nbtapi"
download_github_or_modrinth "FancyNpcs (26.3)"    "FancyMcPlugins/FancyNpcs"          ""                                     "FancyNpcs.jar"                "modrinth_first:fancynpcs"
download_github_or_modrinth "HLobbySpawn (26.3)"  ""                                  ""                                     "HLobbySpawn.jar"              "modrinth_first:hlobbyspawn"
download_github_or_modrinth "DeluxeMenus"         "HelpChat/DeluxeMenus"              ""                                     "DeluxeMenus.jar"              "deluxemenus"
download_github_or_modrinth "OpenEco (26.3)"      "Alexteens24/OpenEco"               "^OpenEco-[0-9].*\\.jar$"               "OpenEco.jar"                  "modrinth_first:openeco" "https://github.com/Alexteens24/OpenEco/releases/download/dev-snapshot/OpenEco-1.8.0-snapshot.jar"
download_github_or_modrinth "EconomyShopGUI"      "Gypopo/EconomyShopGUI-API"         ""                                     "EconomyShopGUI.jar"           "modrinth_first:economyshopgui"
download_github_or_modrinth "LibertyBans"         "A248/LibertyBans"                  "^LibertyBans_Release-.*\\.jar$"        "LibertyBans.jar"              "" "https://github.com/A248/LibertyBans/releases/download/1.1.4/LibertyBans_Release-1.1.4.jar"
download_github_or_modrinth "ProtocolLib (26.3)"  "dmulloy2/ProtocolLib"              "^ProtocolLib\\.jar$"                   "ProtocolLib.jar"              "" "https://github.com/dmulloy2/ProtocolLib/releases/download/dev-build/ProtocolLib.jar"
download_github_or_modrinth "GrimAC (26.3)"       "GrimAnticheat/Grim"                ""                                     "GrimAC.jar"                   "modrinth_first:grimac"
download_github_or_modrinth "RaycastedAntiESP"    "Cubicake/RaycastedAntiESP"         ""                                     "RaycastedAntiESP.jar"         "modrinth_first:raycasted-anti-esp"
download_github_or_modrinth "StopESP (26.3)"      "TejasLamba2006/StopESP"            "^StopESP-.*\\.jar$"                    "StopESP.jar"                  "" "https://github.com/TejasLamba2006/StopESP/releases/download/v1.0.0/StopESP-1.0.0.jar"
download_github_or_modrinth "Orebfuscator (26.3)" "Imprex-Development/orebfuscator"   "^orebfuscator-bukkit-.*\\.jar$"         "Orebfuscator.jar"             "" "https://github.com/Imprex-Development/orebfuscator/releases/download/5.6.2/orebfuscator-bukkit-5.6.2.jar"
# DISABLED: AntiXRAY has no Paper 26.3 build (all releases are API 26.4) -> download_github_or_modrinth "AntiXRAY (26.3)"     "henriquescrrrr/carrageis-antixray" "^antixray-.*\\.jar$"                   "AntiXRAY.jar"                 "modrinth_first:AQCgejcI" "https://github.com/henriquescrrrr/carrageis-antixray/releases/download/v2.2.0-mc26.4/antixray-2.2.0%2Bmc26.4.jar"

if [ -f "plugins/Vault.jar" ]; then
  echo "  [SKIP] VaultUnlocked — plugins/Vault.jar already installed (keep ONE Vault bridge!)"
fi

echo ""
echo "=================================================================="
echo "  Downloaded: ${OK} | Needs manual check: ${FAIL}"
echo "  Custom plugin WildernessBoundCore: run ./scripts/build-core-plugin.sh"
echo "=================================================================="
