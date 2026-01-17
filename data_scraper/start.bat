@echo off
REM Tunisia Export Data Platform - Startup Script
REM Starts the Flask API server with AI-powered search

echo ========================================
echo Tunisia Export Data Platform
echo AI-Powered Search for Export Data
echo ========================================
echo.

REM Check if Python is installed
python --version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Python is not installed or not in PATH
    echo Please install Python from https://www.python.org/
    pause
    exit /b 1
)

echo [1/3] Checking Python packages...
pip show sentence-transformers >nul 2>&1
if errorlevel 1 (
    echo.
    echo AI packages not found. Installing required packages...
    pip install sentence-transformers faostat flask flask-cors pandas requests
    echo.
)

echo [2/3] Starting Flask API server...
echo.
echo Server will start on: http://localhost:5000
echo Web Interface: file:///%CD%\index.html
echo.
echo Press Ctrl+C to stop the server
echo ========================================
echo.

REM Start the Flask server
python web_api.py

pause
