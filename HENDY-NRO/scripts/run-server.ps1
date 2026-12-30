$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $ProjectRoot
if ([string]::IsNullOrWhiteSpace($env:HENDY_DB_PASSWORD)) {
    throw "Set HENDY_DB_PASSWORD in the current PowerShell session before starting HENDY-NRO."
}
mvn -B -ntp package
if ($LASTEXITCODE -ne 0) { throw "Maven package failed with exit code $LASTEXITCODE" }

$RuntimeRoot = Join-Path $env:TEMP ("hendy-nro-runtime-" + [guid]::NewGuid().ToString("N"))
try {
    python scripts/prepare-runtime.py --output $RuntimeRoot
    if ($LASTEXITCODE -ne 0) { throw "Runtime configuration preparation failed." }
    $Jars = @()
    $Jars += (Join-Path $ProjectRoot "legacy\Arriety_HENDY.jar")
    $Jars += (Get-ChildItem (Join-Path $ProjectRoot "target\dependency") -Filter "*.jar" | ForEach-Object { $_.FullName })
    $Jars += (Get-ChildItem (Join-Path $ProjectRoot "lib") -Filter "*.jar" -Recurse -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName })
    $Classpath = ((Join-Path $ProjectRoot "target\classes") + ";" + ($Jars -join ";"))
    Push-Location $RuntimeRoot
    try {
        & java -server -Xms512M -Xmx2048M -Dfile.encoding=UTF-8 -cp $Classpath com.girlkun.server.ServerManager
        if ($LASTEXITCODE -ne 0) { throw "HENDY-NRO exited with code $LASTEXITCODE" }
    } finally {
        Pop-Location
    }
} finally {
    if (Test-Path $RuntimeRoot) { Remove-Item -Recurse -Force $RuntimeRoot }
}
