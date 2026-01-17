@echo off
title Tunisia Agricultural Export AI - Web Server
color 0B

echo.
echo ============================================================
echo    TUNISIA AGRICULTURAL EXPORT AI - WEB SERVER
echo ============================================================
echo.

cd /d "%~dp0"

echo Building project...
call mvn compile -q
if %errorlevel% neq 0 (
    echo [ERROR] Build failed!
    pause
    exit /b %errorlevel%
)

set PORT=8080
netstat -ano | findstr ":%PORT% " >nul 2>&1
if %errorlevel% equ 0 (
    set PORT=9090
    netstat -ano | findstr ":%PORT% " >nul 2>&1
    if %errorlevel% equ 0 (
        set PORT=9091
    )
)

echo.
echo Starting web server on port %PORT%...
echo Open: http://localhost:%PORT%
echo.

call mvn exec:java "-Dexec.mainClass=tn.isg.economics.web.SimpleWebServer" "-Dexec.args=%PORT%"
pause
