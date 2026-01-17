@echo off
setlocal enabledelayedexpansion

:: ============================================================================
:: Tunisia Agricultural Export AI System - Console Mode
:: ============================================================================

title Tunisia Export AI - Console Mode

echo.
echo ============================================================================
echo         CONSOLE MODE
echo         Tunisia Agricultural Export AI System
echo ============================================================================
echo.

:: Set project directory
set "PROJECT_DIR=%~dp0"
cd /d "%PROJECT_DIR%"

:: Check dependencies
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo ERROR: Java not found!
    pause
    exit /b 1
)

where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo ERROR: Maven not found!
    pause
    exit /b 1
)

:: Build if needed
if not exist "target\classes" (
    echo Building project...
    call mvn compile -q -DskipTests
)

echo.
call mvn exec:java -Dexec.mainClass="tn.isg.economics.Main"

pause

