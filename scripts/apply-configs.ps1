# ==========================================================
#  Wilderness Bound — Deploy ALL 32 Pre-Built Plugin Configs (Windows PowerShell)
#  Usage:
#    .\scripts\apply-configs.ps1             (overwrite configs with Wilderness Bound presets)
#    .\scripts\apply-configs.ps1 -IfMissing  (only deploy missing files)
# ==========================================================
param(
    [switch]$IfMissing
)

$ErrorActionPreference = "Stop"
$RepoRoot = Split-Path -Parent $PSScriptRoot
Set-Location $RepoRoot

if (-not (Test-Path "plugins")) {
    New-Item -ItemType Directory -Path "plugins" | Out-Null
}

Write-Host "[Wilderness Bound] Deploying ALL plugin configs from .\configs\ -> .\plugins\ ..." -ForegroundColor Green

$count = 0
Get-ChildItem -Path "configs" -Directory | ForEach-Object {
    $pluginName = $_.Name
    $srcDir = $_.FullName
    $destDir = Join-Path "plugins" $pluginName
    if (-not (Test-Path $destDir)) {
        New-Item -ItemType Directory -Path $destDir | Out-Null
    }

    if ($IfMissing) {
        Get-ChildItem -Path $srcDir -Recurse -File | ForEach-Object {
            $rel = $_.FullName.Substring($srcDir.Length).TrimStart('\', '/')
            $destFile = Join-Path $destDir $rel
            if (-not (Test-Path $destFile)) {
                New-Item -ItemType Directory -Force -Path (Split-Path -Parent $destFile) | Out-Null
                Copy-Item -Path $_.FullName -Destination $destFile
            }
        }
        Write-Host "  [OK] $pluginName (missing files only)" -ForegroundColor Cyan
    } else {
        Copy-Item -Path (Join-Path $srcDir "*") -Destination $destDir -Recurse -Force
        Write-Host "  [OK] $pluginName -> plugins\$pluginName" -ForegroundColor Cyan
    }
    $count++
}

Write-Host "[Wilderness Bound] Done! Deployed configs for $count plugins." -ForegroundColor Green

# Copy any WorldEdit schematics (.schem / .schematic / .scheme -> .schem)
if (Test-Path "schematics") {
    $weSchem = Join-Path "plugins" "WorldEdit\\schematics"
    New-Item -ItemType Directory -Force -Path $weSchem | Out-Null
    Get-ChildItem -Path "schematics" -File | ForEach-Object {
        if ($_.Extension -eq ".schem" -or $_.Extension -eq ".schematic") {
            Copy-Item -Path $_.FullName -Destination (Join-Path $weSchem $_.Name) -Force
            Write-Host "  [OK] schematic -> plugins\WorldEdit\schematics\$($_.Name)" -ForegroundColor Cyan
        } elseif ($_.Extension -eq ".scheme") {
            $fixed = [System.IO.Path]::ChangeExtension($_.Name, ".schem")
            Copy-Item -Path $_.FullName -Destination (Join-Path $weSchem $fixed) -Force
            Write-Host "  [OK] schematic (renamed .scheme -> .schem) -> plugins\WorldEdit\schematics\$fixed" -ForegroundColor Cyan
        }
    }
}

Write-Host "Now restart your Paper 26.3 server and run scripts\setup-luckperms-commands.txt in console!" -ForegroundColor Yellow
