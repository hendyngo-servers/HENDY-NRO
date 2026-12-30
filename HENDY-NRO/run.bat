@echo off
setlocal
title NROHENDY Game Server
set "JAR_PATH=dist\NROHENDY.jar"
set "MIN_MEM=512M"
set "MAX_MEM=2048M"
if not exist "log" mkdir "log"
where java >nul 2>nul
if errorlevel 1 (echo [ERROR] JDK 17+ required.& pause & exit /b 1)
where ant >nul 2>nul
if errorlevel 1 (echo [ERROR] Apache Ant 1.10+ required.& pause & exit /b 1)
if not exist "data\config\girlkundb.properties" (
  powershell -NoProfile -ExecutionPolicy Bypass -File "scripts\setup-db-config.ps1"
  if errorlevel 1 (echo [ERROR] DB config setup failed.& pause & exit /b 1)
)
if not exist "%JAR_PATH%" (
  call ant clean jar
  if errorlevel 1 (echo [ERROR] Build failed.& pause & exit /b 1)
)
if not exist "data\girlkun\map\tile_map_data" echo [WARNING] Binary map data is not restored yet.
echo [INFO] Starting NROHENDY...
java -server -Xms%MIN_MEM% -Xmx%MAX_MEM% -Dfile.encoding=UTF-8 -jar "%JAR_PATH%"
set "EXIT_CODE=%ERRORLEVEL%"
echo [INFO] Server stopped with code %EXIT_CODE%.
pause
exit /b %EXIT_CODE%
