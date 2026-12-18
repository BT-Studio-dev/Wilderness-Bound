<#
.SYNOPSIS
  Packages your locally downloaded Lobby and PvP Arena maps (.schem/.schematic or .zip)
  into a single ready-to-upload zip for Altare / Pterodactyl (Windows PowerShell).
.EXAMPLE
  powershell -ExecutionPolicy Bypass -File scripts\pack-maps.ps1 -Lobby .\lobby.zip -Pvp .\pvp.schem
#>
[CmdletBinding()]
param(
    [string]$Bundle = '',
    [string]$Lobby = '',
    [string]$Pvp = '',
    [switch]$WorldMode,
    [string]$Out = 'wilderness-bound-with-maps.zip'
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

if (-not $Lobby -and -not $Pvp) {
    throw 'Provide at least -Lobby or -Pvp (path to .schem, .schematic, or .zip).'
}

$Work = Join-Path ([System.IO.Path]::GetTempPath()) ("wb-maps-" + [guid]::NewGuid().ToString('N'))
$Stage = Join-Path $Work 'stage'
$SchemDir = Join-Path $Stage 'plugins\WorldEdit\schematics'
New-Item -ItemType Directory -Path $SchemDir -Force | Out-Null

try {
    if ($Bundle) {
        if (-not (Test-Path $Bundle)) { throw "Bundle not found: $Bundle" }
        Write-Host "==> Unpacking base bundle: $Bundle"
        $bTmp = Join-Path $Work 'bundle'
        Expand-Archive -Path $Bundle -DestinationPath $bTmp -Force
        $inner = Join-Path $bTmp 'wilderness-bound-paper-26.3.zip'
        if (Test-Path $inner) {
            Write-Host '    (Detected outer GitHub Actions artifact zip — unwrapping inner zip)'
            Expand-Archive -Path $inner -DestinationPath $Stage -Force
        } else {
            Copy-Item -Path (Join-Path $bTmp '*') -Destination $Stage -Recurse -Force
        }
    }

    function Add-Map([string]$Role, [string]$Src) {
        if (-not $Src) { return }
        if (-not (Test-Path $Src)) { throw "$Role map not found: $Src" }
        Write-Host "==> Processing $Role map: $Src"
        $ext = [System.IO.Path]::GetExtension($Src).ToLowerInvariant()
        if ($ext -in '.schem', '.schematic') {
            Copy-Item -Path $Src -Destination (Join-Path $SchemDir "$Role$ext") -Force
            Write-Host "    [ok] plugins/WorldEdit/schematics/$Role$ext"
            return
        }
        if ($ext -eq '.zip') {
            $mTmp = Join-Path $Work "map_$Role"
            Expand-Archive -Path $Src -DestinationPath $mTmp -Force
            if (-not $WorldMode) {
                $schem = Get-ChildItem -Path $mTmp -Recurse -File |
                    Where-Object { $_.Extension.ToLowerInvariant() -in '.schem', '.schematic' -and $_.FullName -notmatch '__MACOSX' } |
                    Select-Object -First 1
                if ($schem) {
                    $sExt = $schem.Extension.ToLowerInvariant()
                    Copy-Item -Path $schem.FullName -Destination (Join-Path $SchemDir "$Role$sExt") -Force
                    Write-Host "    [ok] extracted $($schem.Name) -> plugins/WorldEdit/schematics/$Role$sExt"
                    return
                }
            }
            $region = Get-ChildItem -Path $mTmp -Recurse -Directory -Filter 'region' |
                Where-Object { $_.FullName -notmatch '__MACOSX' } |
                Select-Object -First 1
            if ($region) {
                $wRoot = $region.Parent.FullName
                $dimDst = Join-Path $Stage "survival\dimensions\minecraft\$Role"
                New-Item -ItemType Directory -Path $dimDst -Force | Out-Null
                foreach ($sub in 'region', 'entities', 'poi') {
                    $sPath = Join-Path $wRoot $sub
                    if (Test-Path $sPath) {
                        Copy-Item -Path $sPath -Destination $dimDst -Recurse -Force
                    }
                }
                Write-Host "    [ok] extracted world data -> survival/dimensions/minecraft/$Role/"
                return
            }
            throw "No .schem/.schematic file or region/ world folder found inside $Src"
        }
        throw "Unsupported $Role file: $Src (expected .schem, .schematic, or .zip)"
    }

    Add-Map -Role 'lobby' -Src $Lobby
    Add-Map -Role 'pvp' -Src $Pvp

    if (Test-Path $Out) { Remove-Item -Path $Out -Force }
    Write-Host "==> Creating $Out"
    Add-Type -AssemblyName System.IO.Compression
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    $outFull = [System.IO.Path]::GetFullPath($Out)
    $stagePrefix = $Stage.TrimEnd('\', '/') + [System.IO.Path]::DirectorySeparatorChar
    # Write forward-slash (/) entry names so Linux hosts (Altare/Pterodactyl) extract folders cleanly on PowerShell 5.1.
    $zip = [System.IO.Compression.ZipFile]::Open($outFull, [System.IO.Compression.ZipArchiveMode]::Create)
    try {
        foreach ($f in Get-ChildItem -Path $Stage -Recurse -File -Force) {
            $entryName = $f.FullName.Substring($stagePrefix.Length).Replace('\', '/')
            [System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $f.FullName, $entryName, [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
        }
    } finally {
        $zip.Dispose()
    }
    $sizeMb = [math]::Round((Get-Item $outFull).Length / 1MB, 2)
    Write-Host "Done! Saved $outFull ($sizeMb MB)"
    Write-Host 'Upload this zip to Altare -> Files (or SFTP), click Unarchive, then follow scripts/paste-maps-commands.txt.'
} finally {
    if (Test-Path $Work) { Remove-Item -Path $Work -Recurse -Force -ErrorAction SilentlyContinue }
}
