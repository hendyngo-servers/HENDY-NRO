$ErrorActionPreference = "Stop"
$ProjectRoot = Split-Path -Parent $PSScriptRoot
Set-Location $ProjectRoot
$Mysql = Get-Command mysql.exe -ErrorAction SilentlyContinue
if (-not $Mysql) { throw "mysql.exe was not found. Install MySQL/MariaDB client tools or use phpMyAdmin." }
$HostName = if ($env:MYSQL_HOST) { $env:MYSQL_HOST } else { "127.0.0.1" }
$Port = if ($env:MYSQL_PORT) { $env:MYSQL_PORT } else { "3306" }
$Database = if ($env:MYSQL_DATABASE) { $env:MYSQL_DATABASE } else { "hendy" }
$User = if ($env:MYSQL_USER) { $env:MYSQL_USER } else { "root" }
$Secure = Read-Host "MySQL password (temporary MYSQL_PWD environment variable)" -AsSecureString
$Pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($Secure)
try {
    $env:MYSQL_PWD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($Pointer)
    & mysql.exe --host=$HostName --port=$Port --user=$User --execute="CREATE DATABASE IF NOT EXISTS `"$Database`" CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
    if ($LASTEXITCODE -ne 0) { throw "Database creation failed." }
    Get-Content -Raw -Encoding UTF8 "Hendy.sql" | & mysql.exe --host=$HostName --port=$Port --user=$User $Database
    if ($LASTEXITCODE -ne 0) { throw "Hendy.sql import failed." }
    Write-Host "HENDY-NRO schema imported. Run ant db-preflight to verify."
} finally {
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($Pointer)
}
