@echo off
setlocal enabledelayedexpansion
title HENDY-NRO Game Server

set "JAR_PATH=dist\HENDY-NRO.jar"
set "MIN_MEM=512M"
set "MAX_MEM=2048M"
set "LOG_DIR=log"

if not exist "%LOG_DIR%" mkdir "%LOG_DIR%"

where java >nul 2>nul
if errorlevel 1 (
    echo [ERROR] Java runtime not found in PATH. Please install JDK 17 or newer.
    pause
    exit /b 1
)

if not exist "%JAR_PATH%" (
    echo [INFO] %JAR_PATH% not found. Attempting Ant build...
    where ant >nul 2>nul
    if errorlevel 1 (
        echo [ERROR] Build artifact missing and Apache Ant is not installed.
        pause
        exit /b 1
    )
    call ant jar
    if errorlevel 1 (
        echo [ERROR] Build failed. Check compiler output above.
        pause
        exit /b 1
    )
)

echo [INFO] Starting HENDY-NRO server (-Xms%MIN_MEM% -Xmx%MAX_MEM%)...
java -server -Xms%MIN_MEM% -Xmx%MAX_MEM% -Dfile.encoding=UTF-8 -jar "%JAR_PATH%"
set "EXIT_CODE=%ERRORLEVEL%"

echo [INFO] Server exited with code %EXIT_CODE%.
pause
exit /b %EXIT_CODE%
