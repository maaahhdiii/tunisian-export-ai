@echo off
echo ================================================
echo   Tunisian Export AI - Full System Startup
echo ================================================
echo.

:: Change to the root directory
cd /d "%~dp0"

:: Start Python API in a new window
echo [1/2] Starting Python Unified API (port 5000)...
start "Python API" cmd /k "cd data_scraper && python unified_api.py"

:: Wait for Python API to start
timeout /t 3 /nobreak > nul

:: Start Java Web App
echo [2/2] Starting Java Web App (port 8080)...
cd tunisian-export-ai

:: Check if jar exists
if exist "target\*.jar" (
    for %%f in (target\*.jar) do (
        echo Starting: %%f
        java -jar "%%f"
    )
) else (
    echo.
    echo JAR not found! Building first...
    call mvn clean package -DskipTests
    for %%f in (target\*.jar) do (
        echo Starting: %%f
        java -jar "%%f"
    )
)

pause
