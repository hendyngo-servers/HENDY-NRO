[CmdletBinding()]
param([string]$MinMem="512M",[string]$MaxMem="2048M",[switch]$Rebuild,[switch]$RunTests,[switch]$TestDatabase)
$ErrorActionPreference="Stop"
$ProjectRoot=Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ProjectRoot
$java=Get-Command java -ErrorAction SilentlyContinue
if(-not $java){throw "JDK 17+ is required."}
$version=(& java -version 2>&1 | Out-String)
if($version -match 'version "([0-9]+)'){if([int]$Matches[1] -lt 17){throw "JDK 17+ is required."}}
if(-not (Get-Command ant -ErrorAction SilentlyContinue)){throw "Apache Ant 1.10+ was not found."}
if(-not (Test-Path "log")){New-Item -ItemType Directory -Path "log" | Out-Null}
if($RunTests){& ant test;exit $LASTEXITCODE}
if($TestDatabase){if(-not(Test-Path "data/config/girlkundb.properties")){throw "Run scripts/setup-db-config.ps1 first."};& ant db-test;exit $LASTEXITCODE}
if(-not(Test-Path "data/config/girlkundb.properties")){
  & powershell -NoProfile -ExecutionPolicy Bypass -File ".\scripts\setup-db-config.ps1"
  if($LASTEXITCODE -ne 0){exit $LASTEXITCODE}
}
$jar=Join-Path $ProjectRoot "dist\NROHENDY.jar"
if($Rebuild -or -not(Test-Path $jar)){& ant clean jar;if($LASTEXITCODE -ne 0){exit $LASTEXITCODE}}
if(-not(Test-Path "data\girlkun\map\tile_set_info")){Write-Warning "Map tile_set_info is missing; restore it before gameplay testing."}
if(-not(Test-Path "data\girlkun\map\tile_map_data")){Write-Warning "Binary tile_map_data is missing; run extract-game-assets.ps1."}
& java "-server" "-Xms$MinMem" "-Xmx$MaxMem" "-XX:+UseG1GC" "-Dfile.encoding=UTF-8" "-jar" $jar
exit $LASTEXITCODE
