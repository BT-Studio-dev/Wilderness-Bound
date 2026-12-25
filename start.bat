@echo off
REM ==========================================================
REM  Wilderness Bound — Paper 26.3 Startup Script (Windows)
REM ==========================================================
cd /d "%~dp0"

if not exist "paper.jar" (
    echo [Wilderness Bound] paper.jar not found! Please run:
    echo   powershell -ExecutionPolicy Bypass -File scripts\download-plugins.ps1
    echo or download Paper 26.3 via scripts\download-paper.sh
    pause
    exit /b 1
)

echo [Wilderness Bound] Deploying Wilderness Bound plugin configs (if missing)...
if exist "scripts\apply-configs.sh" (
    bash scripts\apply-configs.sh --if-missing 2>nul
)

echo [Wilderness Bound] Starting Paper 26.3 (Java 25 required)...
java @user_jvm_args.txt -jar paper.jar --nogui %*
pause
