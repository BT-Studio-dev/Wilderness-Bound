# Wilderness Bound - download ALL plugin jars into one folder, then zip them.
# 1) Right click -> Run with PowerShell   (or:  powershell -ExecutionPolicy Bypass -File .\GET-ALL-JARS-WINDOWS.ps1)
# 2) It creates  <Desktop>\wb-jars\  containing every jar + wb-jars.zip
# 3) Upload wb-jars.zip to /plugins/ in the panel and UNZIP it -> all jars installed at once.
$ErrorActionPreference = 'Continue'
$dir = Join-Path ([Environment]::GetFolderPath('Desktop')) 'wb-jars'
New-Item -ItemType Directory -Force -Path $dir | Out-Null
$ua = 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) WildernessBound/1.0'
$list = Get-Content (Join-Path $PSScriptRoot 'ALL-JAR-URLS.txt') | Where-Object { $_ -and -not $_.StartsWith('#') }
$ok = 0; $skip = 0; $fail = 0
foreach ($line in $list) {
  $parts = $line -split "`t"
  $name = $parts[0].Trim(); $url = $parts[1].Trim()
  if (-not $name) { continue }
  if ($url -eq 'KEEP-ALREADY-INSTALLED') { Write-Host "KEEP  $name (no direct URL)"; continue }
  $out = Join-Path $dir $name
  if ((Test-Path $out) -and ((Get-Item $out).Length -gt 0)) { Write-Host "SKIP  $name"; $skip++; continue }
  try {
    Invoke-WebRequest -Uri $url -OutFile $out -UseBasicParsing -UserAgent $ua -TimeoutSec 300
    Write-Host ("OK    {0}  ({1:N0} KB)" -f $name, ((Get-Item $out).Length/1KB)); $ok++
  } catch {
    Write-Host "FAIL  $name  ::  $($_.Exception.Message)"; Remove-Item $out -ErrorAction SilentlyContinue; $fail++
  }
}
$zip = Join-Path $dir 'wb-jars.zip'
Remove-Item $zip -ErrorAction SilentlyContinue
Compress-Archive -Path (Join-Path $dir '*.jar') -DestinationPath $zip -Force
Write-Host ""
Write-Host "Downloaded=$ok Skipped=$skip Failed=$fail"
Write-Host "Folder: $dir"
Write-Host "ZIP   : $zip   <-- upload THIS to /plugins/ and unzip"
