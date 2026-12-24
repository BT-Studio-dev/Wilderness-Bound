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
    @("PlaceholderAPI",     "placeholderapi",     "PlaceholderAPI.jar"),
    @("PacketEvents",       "packetevents",       "packetevents.jar"),
    @("ViaVersion",         "viaversion",         "ViaVersion.jar"),
    @("ViaBackwards",       "viabackwards",       "ViaBackwards.jar"),
    @("WorldEdit",          "worldedit",          "WorldEdit.jar"),
    @("WorldGuard",         "worldguard",         "WorldGuard.jar"),
    @("FancyNpcs",          "fancynpcs",          "FancyNpcs.jar"),
    @("HLobbySpawn",        "hlobbyspawn",        "HLobbySpawn.jar"),
    @("DeluxeMenus",        "deluxemenus",        "DeluxeMenus.jar"),
    @("TAB",                "tab-was-taken",      "TAB.jar"),
    @("LPC",                "4o7Lp9aB",           "LPC.jar"),
    @("SupremeTags",        "supremetags",        "SupremeTags.jar"),
    @("NBT-API",            "nbtapi",             "NBTAPI.jar"),
    @("OpenEco",            "openeco",            "OpenEco.jar"),
    @("EconomyShopGUI",     "economyshopgui",     "EconomyShopGUI.jar"),
    @("EssentialsX",        "essentialsx",        "EssentialsX.jar"),
    @("LibertyBans",        "libertybans",        "LibertyBans.jar"),
    @("CoreProtect",        "coreprotect",        "CoreProtect.jar"),
    @("ProtocolLib",        "protocollib",        "ProtocolLib.jar"),
    @("GrimAC",             "grimac",             "GrimAC.jar"),
    @("RaycastedAntiESP",   "raycasted-anti-esp", "RaycastedAntiESP.jar"),
    @("AntiXRAY",           "AQCgejcI",           "AntiXRAY.jar"),
    @("Orebfuscator",       "orebfuscator",       "Orebfuscator.jar")
)

foreach ($p in $Plugins) {
    Get-ModrinthPlugin $p[0] $p[1] $p[2]
}

Get-DirectJar "StopESP (v1.0.0 Paper 26.3)" "https://github.com/TejasLamba2006/StopESP/releases/download/v1.0.0/StopESP-1.0.0.jar" "StopESP.jar"

if (Test-Path "plugins\Vault.jar") {
    Write-Host "  [SKIP] VaultUnlocked - existing plugins\Vault.jar detected" -ForegroundColor Yellow
} else {
    Get-DirectJar "Vault (1.7.3)" "https://github.com/MilkBowl/Vault/releases/download/1.7.3/Vault.jar" "Vault.jar"
}

Write-Host ""
Write-Host "Done! Next: copy configs\* into plugins\ and run start.bat (Java 25 required)" -ForegroundColor Cyan
