[CmdletBinding()]
param(
    [string]$MinMem = "512M",
    [string]$MaxMem = "2048M",
    [switch]$Rebuild,
    [switch]$RunTests
)

$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ProjectRoot

if (-not (Test-Path "log")) {
    New-Item -ItemType Directory -Path "log" | Out-Null
}

$javaCmd = Get-Command java -ErrorAction SilentlyContinue
if (-not $javaCmd) {
    Write-Error "Java 17+ was not found in PATH. Install a JDK and retry."
    exit 1
}

if ($RunTests) {
    Write-Host "[HENDY-NRO] Running protocol and game logic tests..." -ForegroundColor Cyan
    ant test
    exit $LASTEXITCODE
}

$jarPath = Join-Path $ProjectRoot "dist\HENDY-NRO.jar"
if ($Rebuild -or -not (Test-Path $jarPath)) {
    Write-Host "[HENDY-NRO] Building dist\HENDY-NRO.jar..." -ForegroundColor Cyan
    ant clean jar
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Ant build failed with exit code $LASTEXITCODE."
        exit $LASTEXITCODE
    }
}

$jvmArgs = @(
    "-server",
    "-Xms$MinMem",
    "-Xmx$MaxMem",
    "-XX:+UseG1GC",
    "-Dfile.encoding=UTF-8",
    "-jar", $jarPath
)

Write-Host "[HENDY-NRO] Launching server with memory bounds $MinMem - $MaxMem..." -ForegroundColor Green
& java @jvmArgs
$code = $LASTEXITCODE
Write-Host "[HENDY-NRO] Server stopped (exit code $code)." -ForegroundColor Yellow
exit $code
