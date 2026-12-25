# ==========================================================
#  Wilderness Bound — Windows PowerShell Paper 26.3 Plugin Downloader
#  Run: powershell -ExecutionPolicy Bypass -File scripts\download-plugins.ps1
# ==========================================================
$ErrorActionPreference = "Continue"
$Root = Split-Path -Parent $PSScriptRoot
Set-Location $Root

$MC_VERSION = "26.3"
$UA = "WildernessBound-Setup/1.0 (https://github.com/BT-Studio-dev/Wilderness-Bound)"
New-Item -ItemType Directory -Force -Path "plugins" | Out-Null

Write-Host "==========================================================" -ForegroundColor Green
Write-Host "  Wilderness Bound - Downloading Best Paper $MC_VERSION Plugins" -ForegroundColor Green
Write-Host "==========================================================" -ForegroundColor Green

function Get-ModrinthPlugin($Name, $Slug, $FileName) {
    try {
        $headers = @{ "User-Agent" = $UA }
        $urls = @(
            "https://api.modrinth.com/v2/project/$Slug/version?loaders=%5B%22paper%22%5D&game_versions=%5B%22$MC_VERSION%22%5D",
            "https://api.modrinth.com/v2/project/$Slug/version?game_versions=%5B%22$MC_VERSION%22%5D",
            "https://api.modrinth.com/v2/project/$Slug/version?loaders=%5B%22paper%22%5D"
        )
        $downloadUrl = $null
        foreach ($u in $urls) {
            try {
                $res = Invoke-RestMethod -Uri $u -Headers $headers -TimeoutSec 15
                if ($res -and $res.Count -gt 0 -and $res[0].files.Count -gt 0) {
                    $downloadUrl = $res[0].files[0].url
                    break
                }
            } catch {}
        }
        if ($downloadUrl) {
            Invoke-WebRequest -Uri $downloadUrl -OutFile "plugins\$FileName" -Headers $headers -TimeoutSec 60
            Write-Host "  [OK]   $Name -> plugins\$FileName" -ForegroundColor Green
        } else {
            Write-Host "  [WARN] $Name ($Slug) -> https://modrinth.com/project/$Slug" -ForegroundColor Yellow
        }
    } catch {
        Write-Host "  [ERR]  $Name : $_" -ForegroundColor Red
    }
}

function Get-DirectJar($Name, $Url, $FileName) {
    try {
        $headers = @{ "User-Agent" = $UA }
        Invoke-WebRequest -Uri $Url -OutFile "plugins\$FileName" -Headers $headers -TimeoutSec 60
        Write-Host "  [OK]   $Name -> plugins\$FileName" -ForegroundColor Green
    } catch {
        Write-Host "  [ERR]  $Name : $_" -ForegroundColor Red
    }
}

Write-Host ""
Write-Host "--- 0. Your Existing 16 Plugins ---" -ForegroundColor Cyan
Get-DirectJar "AuthMe (6.1.0 Paper)"    "https://github.com/AuthMe/AuthMeReloaded/releases/download/6.1.0/AuthMe-6.1.0-Paper.jar" "AuthMe-6.1.0-Paper.jar"
Get-DirectJar "BlueMap (5.31 Paper)"    "https://github.com/BlueMap-Minecraft/BlueMap/releases/download/v5.31/bluemap-5.31-paper.jar" "bluemap-5.31-paper.jar"
Get-ModrinthPlugin "Chunky"             "chunky"             "Chunky.jar"
Get-DirectJar "Floodgate (GeyserMC)"    "https://download.geysermc.org/v2/projects/floodgate/versions/latest/builds/latest/downloads/spigot" "floodgate-spigot.jar"
Get-DirectJar "Geyser (GeyserMC 26.3)"  "https://download.geysermc.org/v2/projects/geyser/versions/latest/builds/latest/downloads/spigot" "Geyser-Spigot.jar"
Get-ModrinthPlugin "GriefPrevention"    "griefprevention"    "GriefPrevention.jar"
Get-DirectJar "SkinsRestorer (15.12.7)" "https://github.com/SkinsRestorer/SkinsRestorer/releases/download/15.12.7/SkinsRestorer.jar" "SkinsRestorer.jar"

Write-Host ""
Write-Host "--- 1-7. Wilderness Bound Full Paper 26.3 Stack ---" -ForegroundColor Cyan
$Plugins = @(
    @("LuckPerms",          "luckperms",          "LuckPerms.jar"),
    @("WorldEdit",          "worldedit",          "WorldEdit.jar"),
    @("WorldGuard",         "worldguard",         "WorldGuard.jar"),
    @("FancyNpcs",          "fancynpcs",          "FancyNpcs.jar"),
    @("HLobbySpawn",        "hlobbyspawn",        "HLobbySpawn.jar"),
    @("DeluxeMenus",        "deluxemenus",        "DeluxeMenus.jar"),
    @("LPC",                "4o7Lp9aB",           "LPC.jar"),
    @("NBT-API",            "nbtapi",             "NBTAPI.jar"),
    @("EconomyShopGUI",     "economyshopgui",     "EconomyShopGUI.jar"),
    @("CoreProtect",        "coreprotect",        "CoreProtect.jar"),
    @("GrimAC",             "grimac",             "GrimAC.jar"),
    @("RaycastedAntiESP",   "raycasted-anti-esp", "RaycastedAntiESP.jar")
)

foreach ($p in $Plugins) {
    Get-ModrinthPlugin $p[0] $p[1] $p[2]
}

Get-DirectJar "StopESP (v1.0.0 Paper 26.3)"       "https://github.com/TejasLamba2006/StopESP/releases/download/v1.0.0/StopESP-1.0.0.jar" "StopESP.jar"
Get-DirectJar "ProtocolLib (Paper 26.3 dev-build)" "https://github.com/dmulloy2/ProtocolLib/releases/download/dev-build/ProtocolLib.jar" "ProtocolLib.jar"
Get-DirectJar "PacketEvents (v2.15.1)"            "https://github.com/retrooper/packetevents/releases/download/v2.15.1/packetevents-spigot-2.15.1.jar" "packetevents-spigot.jar"
Get-DirectJar "Orebfuscator (5.6.2 Paper 26.3)"   "https://github.com/Imprex-Development/orebfuscator/releases/download/5.6.2/orebfuscator-bukkit-5.6.2.jar" "Orebfuscator.jar"
# DISABLED: AntiXRAY has no Paper 26.3 build (all releases are API 26.4) -> Get-DirectJar "AntiXRAY (2.2.0 MC 26.4)"         "https://github.com/henriquescrrrr/carrageis-antixray/releases/download/v2.2.0-mc26.4/antixray-2.2.0%2Bmc26.4.jar" "AntiXRAY.jar"
Get-DirectJar "ViaVersion (5.13.2)"              "https://github.com/ViaVersion/ViaVersion/releases/download/5.13.2/ViaVersion-5.13.2.jar" "ViaVersion.jar"
Get-DirectJar "ViaBackwards (5.13.2)"            "https://github.com/ViaVersion/ViaBackwards/releases/download/5.13.2/ViaBackwards-5.13.2.jar" "ViaBackwards.jar"
Get-DirectJar "ViaRewind (4.2.1)"                "https://github.com/ViaVersion/ViaRewind/releases/download/4.2.1/ViaRewind-4.2.1.jar" "ViaRewind.jar"
Get-DirectJar "TAB (6.3.0)"                      "https://github.com/NEZNAMY/TAB/releases/download/6.3.0/TAB.v6.3.0.jar" "TAB.v6.3.0.jar"
Get-DirectJar "PlaceholderAPI (2.12.3)"          "https://github.com/PlaceholderAPI/PlaceholderAPI/releases/download/2.12.3/PlaceholderAPI-2.12.3.jar" "PlaceholderAPI-2.12.3.jar"
Get-DirectJar "SupremeTags (3.0.4)"              "https://github.com/ScapeCodes/SupremeTags/releases/download/3.0.4/SupremeTags-3.0.4.jar" "SupremeTags-3.0.4.jar"
Get-DirectJar "OpenEco (1.8.0)"                  "https://github.com/Alexteens24/OpenEco/releases/download/dev-snapshot/OpenEco-1.8.0-snapshot.jar" "OpenEco.jar"
Get-DirectJar "LibertyBans (1.1.4)"              "https://github.com/A248/LibertyBans/releases/download/1.1.4/LibertyBans_Release-1.1.4.jar" "LibertyBans.jar"
Get-DirectJar "EssentialsX (2.22.1)"             "https://github.com/EssentialsX/Essentials/releases/download/2.22.1/EssentialsX-2.22.1.jar" "EssentialsX.jar"

if (Test-Path "plugins\Vault.jar") {
    Write-Host "  [SKIP] VaultUnlocked - existing plugins\Vault.jar detected" -ForegroundColor Yellow
} else {
    Get-DirectJar "Vault (1.7.3)" "https://github.com/MilkBowl/Vault/releases/download/1.7.3/Vault.jar" "Vault.jar"
}

Write-Host ""
Write-Host "Done! Next: copy configs\* into plugins\ and run start.bat (Java 25 required)" -ForegroundColor Cyan
