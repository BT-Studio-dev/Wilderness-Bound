<#
.SYNOPSIS
  Wilderness-Bound installer & updater (Windows PowerShell 5.1+ / PowerShell 7+).
  Reads plugins.json and downloads Paper 26.3 server.jar + plugins/*.jar.
#>
[CmdletBinding()]
param(
    [switch]$WithOptional,
    [switch]$PaperOnly,
    [switch]$PluginsOnly,
    [switch]$SkipExisting,
    [switch]$DryRun
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
# Ensure TLS 1.2 is enabled on Windows PowerShell 5.1 / Windows 7 for HTTPS API calls.
[Net.ServicePointManager]::SecurityProtocol = [Net.ServicePointManager]::SecurityProtocol -bor [Net.SecurityProtocolType]::Tls12

$RootDir = Split-Path -Parent $PSScriptRoot
$ManifestPath = Join-Path $RootDir 'plugins.json'
$PluginsDir = Join-Path $RootDir 'plugins'
$Manifest = Get-Content -Raw -Path $ManifestPath | ConvertFrom-Json
$UserAgent = $Manifest.user_agent

if (-not (Test-Path $PluginsDir)) {
    New-Item -ItemType Directory -Path $PluginsDir | Out-Null
}

function Get-Json([string]$Url, [switch]$GitHub) {
    $headers = @{ 'User-Agent' = $UserAgent; 'Accept' = 'application/json' }
    if ($GitHub) {
        $headers['Accept'] = 'application/vnd.github+json'
        if ($env:GITHUB_TOKEN) {
            $headers['Authorization'] = "Bearer $($env:GITHUB_TOKEN)"
        }
    }
    return Invoke-RestMethod -Uri $Url -Headers $headers -Method Get
}

function Save-Artifact([string]$Url, [string]$Dest, [string]$Algo = '', [string]$ExpectedHash = '') {
    if ($DryRun) {
        Write-Host "  [dry-run] -> $Dest"
        Write-Host "            url: $Url"
        if ($ExpectedHash) { Write-Host "            ${Algo}: $ExpectedHash" }
        return
    }
    $tmp = "$Dest.tmp.$PID"
    try {
        Invoke-WebRequest -Uri $Url -Headers @{ 'User-Agent' = $UserAgent } -OutFile $tmp -UseBasicParsing
        if ($Algo -and $ExpectedHash) {
            $actual = (Get-FileHash -Path $tmp -Algorithm $Algo.ToUpperInvariant()).Hash.ToLowerInvariant()
            if ($actual -ne $ExpectedHash.ToLowerInvariant()) {
                throw "$Algo mismatch for $(Split-Path -Leaf $Dest)! Expected $ExpectedHash, got $actual"
            }
            Write-Host "  [ok] $Algo verified"
        }
        Move-Item -Path $tmp -Destination $Dest -Force
        $sizeMb = [math]::Round((Get-Item $Dest).Length / 1MB, 2)
        Write-Host "  [saved] $Dest (${sizeMb} MB)"
    } finally {
        if (Test-Path $tmp) { Remove-Item -Path $tmp -Force -ErrorAction SilentlyContinue }
    }
}

if (-not $PluginsOnly) {
    $srv = $Manifest.server
    $dest = Join-Path $RootDir $srv.output
    Write-Host "==> Paper $($srv.version) ($($srv.channel))"
    if ($SkipExisting -and (Test-Path $dest)) {
        Write-Host "  [skip] $dest already exists"
    } else {
        $builds = Get-Json "https://fill.papermc.io/v3/projects/$($srv.project)/versions/$($srv.version)/builds"
        $build = $builds | Where-Object { $_.channel -eq $srv.channel } | Select-Object -First 1
        if (-not $build) { throw "No $($srv.channel) build found for Paper $($srv.version)" }
        $dl = $build.downloads.'server:default'
        Write-Host "  build #$($build.id)"
        Save-Artifact -Url $dl.url -Dest $dest -Algo 'sha256' -ExpectedHash $dl.checksums.sha256
    }
}

if (-not $PaperOnly) {
    foreach ($p in $Manifest.plugins) {
        if ($p.optional -and -not $WithOptional) { continue }
        $dest = Join-Path $PluginsDir $p.output
        Write-Host "==> $($p.name) ($($p.source))"
        if ($SkipExisting -and (Test-Path $dest)) {
            Write-Host "  [skip] $dest already exists"
            continue
        }

        $url = ''; $algo = ''; $hash = ''
        switch ($p.source) {
            'geyser-v2' {
                $meta = Get-Json "https://download.geysermc.org/v2/projects/$($p.project)/versions/$($p.version)/builds/latest"
                $dl = $meta.downloads.($p.download)
                $algo = 'sha256'; $hash = $dl.sha256
                $url = "https://download.geysermc.org/v2/projects/$($p.project)/versions/$($meta.version)/builds/$($meta.build)/downloads/$($p.download)"
                Write-Host "  version $($meta.version) (build #$($meta.build))"
            }
            'luckperms' {
                $meta = Get-Json 'https://metadata.luckperms.net/data/all'
                $url = $meta.downloads.($p.platform)
                Write-Host "  version $($meta.version)"
            }
            'github-release' {
                $incPre = $p.PSObject.Properties['include_prerelease'] -and [bool]$p.include_prerelease
                if ($incPre) {
                    $rel = (Get-Json "https://api.github.com/repos/$($p.repo)/releases?per_page=10" -GitHub) | Where-Object { -not $_.draft } | Select-Object -First 1
                } else {
                    $rel = Get-Json "https://api.github.com/repos/$($p.repo)/releases/latest" -GitHub
                }
                $asset = $rel.assets | Where-Object { $_.name -match $p.asset_regex } | Select-Object -First 1
                if (-not $asset) { throw "No asset matching /$($p.asset_regex)/ in $($p.repo)@$($rel.tag_name)" }
                $url = $asset.browser_download_url
                if ($asset.PSObject.Properties['digest'] -and $asset.digest -like 'sha256:*') {
                    $algo = 'sha256'; $hash = $asset.digest.Substring(7)
                }
                Write-Host "  release $($rel.tag_name) ($($asset.name))"
            }
            'modrinth' {
                $loadersJson = ConvertTo-Json -InputObject @($p.loaders) -Compress
                $gvJson = "[`"$($p.game_version)`"]"
                $qLoaders = [uri]::EscapeDataString($loadersJson)
                $qGv = [uri]::EscapeDataString($gvJson)
                $versions = Get-Json "https://api.modrinth.com/v2/project/$($p.project)/version?loaders=$qLoaders&game_versions=$qGv"
                $chosen = $versions | Sort-Object `
                    @{ Expression = { if ($_.version_type -eq 'release') { 0 } elseif ($_.version_type -eq 'beta') { 1 } else { 2 } } }, `
                    @{ Expression = { if ($_.loaders -contains 'paper') { 0 } elseif ($_.loaders -contains 'spigot') { 1 } else { 2 } } }, `
                    @{ Expression = { -([datetime]$_.date_published).Ticks } } |
                    Select-Object -First 1
                if (-not $chosen) { throw "No Modrinth file for $($p.project) (mc=$($p.game_version))" }
                $file = ($chosen.files | Where-Object { $_.primary } | Select-Object -First 1)
                if (-not $file) { $file = $chosen.files[0] }
                $url = $file.url; $algo = 'sha512'; $hash = $file.hashes.sha512
                Write-Host "  version $($chosen.version_number) [$($chosen.version_type)] ($($file.filename))"
            }
            'jenkins' {
                $build = Get-Json "$($p.job_url)/lastSuccessfulBuild/api/json"
                $artifact = $build.artifacts | Where-Object { $_.fileName -match $p.asset_regex } | Select-Object -First 1
                if (-not $artifact) { throw "No artifact matching /$($p.asset_regex)/ in $($p.job_url)#$($build.number)" }
                $url = "$($p.job_url)/$($build.number)/artifact/$($artifact.relativePath)"
                Write-Host "  build #$($build.number) ($($artifact.fileName))"
            }
            default { throw "Unsupported source: $($p.source)" }
        }
        Save-Artifact -Url $url -Dest $dest -Algo $algo -ExpectedHash $hash
    }
}

Write-Host ''
Write-Host 'Done! Set eula=true in eula.txt, configure Bedrock port 19132 (TCP+UDP), then run start.bat with Java 25.'
