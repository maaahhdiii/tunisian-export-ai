@echo off
setlocal enabledelayedexpansion

:: ============================================================================
:: Tunisia Agricultural Export AI System - Model Training Script
:: ============================================================================

title Tunisia Export AI - Model Training

echo.
echo ============================================================================
echo         LSTM MODEL TRAINING
echo         Tunisia Agricultural Export AI System
echo ============================================================================
echo.

:: Set project directory
set "PROJECT_DIR=%~dp0"
cd /d "%PROJECT_DIR%"

:: Check Java
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo ERROR: Java not found!
    pause
    exit /b 1
)

:: Check Maven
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

:: Check for force flag
set FORCE_FLAG=
if "%1"=="--force" set FORCE_FLAG=--force

:: Run training
echo.
echo Starting LSTM model training...
echo This may take several minutes depending on your hardware.
echo.

call mvn exec:java -Dexec.mainClass="tn.isg.economics.training.ModelTrainer" -Dexec.args="%FORCE_FLAG%"

echo.
echo ============================================================================
echo    Training complete! Models saved to: models\lstm\
echo ============================================================================
echo.

pause

