# PowerShell script to download missing plugin .jar files (Paper 26.3)
param(
    [string]$PluginsDir = (Join-Path $PSScriptRoot "..\plugins")
)

New-Item -ItemType Directory -Force -Path $PluginsDir | Out-Null

$jars = @(
    @{ Name = "StopESP-1.0.0.jar";              Url = "https://github.com/TejasLamba2006/StopESP/releases/download/v1.0.0/StopESP-1.0.0.jar" },
    @{ Name = "ProtocolLib.jar";                Url = "https://github.com/dmulloy2/ProtocolLib/releases/download/dev-build/ProtocolLib.jar" },
    @{ Name = "packetevents-spigot-2.15.1.jar"; Url = "https://github.com/retrooper/packetevents/releases/download/v2.15.1/packetevents-spigot-2.15.1.jar" },
    @{ Name = "orebfuscator-bukkit-5.6.2.jar";  Url = "https://github.com/Imprex-Development/orebfuscator/releases/download/5.6.2/orebfuscator-bukkit-5.6.2.jar" },
    @{ Name = "ViaVersion-5.13.2.jar";          Url = "https://github.com/ViaVersion/ViaVersion/releases/download/5.13.2/ViaVersion-5.13.2.jar" },
    @{ Name = "ViaBackwards-5.13.2.jar";        Url = "https://github.com/ViaVersion/ViaBackwards/releases/download/5.13.2/ViaBackwards-5.13.2.jar" },
    @{ Name = "ViaRewind-4.2.1.jar";            Url = "https://github.com/ViaVersion/ViaRewind/releases/download/4.2.1/ViaRewind-4.2.1.jar" },
# DISABLED: AntiXRAY has no Paper 26.3 build (all releases are API 26.4) -> @{ Name = "antixray-2.2.0+mc26.4.jar";      Url = "https://github.com/henriquescrrrr/carrageis-antixray/releases/download/v2.2.0-mc26.4/antixray-2.2.0%2Bmc26.4.jar" }
)

foreach ($j in $jars) {
    $dest = Join-Path $PluginsDir $j.Name
    Write-Host "Downloading $($j.Name) ..."
    try {
        Invoke-WebRequest -Uri $j.Url -OutFile $dest -UserAgent "WildernessBound-Setup/1.0"
        Write-Host "  [OK] $($j.Name) ($((Get-Item $dest).Length) bytes)"
    } catch {
        Write-Warning "  [FAIL] Could not download $($j.Name): $_"
    }
}

Write-Host "Done! Build WildernessBoundCore.jar with ./scripts/build-core-plugin.sh (requires JDK 25 + Gradle)."
