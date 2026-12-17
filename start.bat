@echo off
setlocal
cd /d "%~dp0"

REM Wilderness-Bound launcher — Paper 26.3 (Java 25 required)
REM Uses 3072M heap so a 4 GB RAM machine/container keeps ~1 GB for JVM/Geyser/OS overhead.

set "SERVER_JAR=server.jar"
set "MIN_RAM=3072M"
set "MAX_RAM=3072M"

if not exist "%SERVER_JAR%" (
  echo Error: %SERVER_JAR% not found. Run: powershell -ExecutionPolicy Bypass -File scripts\install.ps1
  pause
  exit /b 1
)

java -Xms%MIN_RAM% -Xmx%MAX_RAM% ^
  -XX:+UseCompactObjectHeaders ^
  -XX:+AlwaysPreTouch ^
  -XX:+DisableExplicitGC ^
  -XX:+PerfDisableSharedMem ^
  -XX:+UnlockExperimentalVMOptions ^
  -XX:+UseG1GC ^
  -XX:G1HeapRegionSize=8M ^
  -XX:G1MaxNewSizePercent=40 ^
  -XX:G1MixedGCCountTarget=4 ^
  -XX:G1MixedGCLiveThresholdPercent=90 ^
  -XX:G1NewSizePercent=30 ^
  -XX:G1RSetUpdatingPauseTimePercent=5 ^
  -XX:G1ReservePercent=20 ^
  -XX:InitiatingHeapOccupancyPercent=15 ^
  -XX:MaxTenuringThreshold=1 ^
  -XX:SurvivorRatio=32 ^
  -Dusing.aikars.flags=https://mcflags.emc.gs ^
  -Daikars.new.flags=true ^
  -Dpaper.playerconnection.keepalive=60 ^
  -jar "%SERVER_JAR%" --nogui

endlocal
