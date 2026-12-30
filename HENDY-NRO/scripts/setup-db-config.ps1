[CmdletBinding()]
param([switch]$Force)
$ErrorActionPreference = "Stop"
$root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$file = Join-Path $root "data\config\girlkundb.properties"
if ((Test-Path $file) -and -not $Force) { Write-Host "DB config already exists."; exit 0 }
New-Item -ItemType Directory -Force -Path (Split-Path -Parent $file) | Out-Null
function Escape-Value([string]$v) {
    $v=$v.Replace("\","\\").Replace(":","\:").Replace("=","\=").Replace("#","\#").Replace("!","\!")
    if ($v.StartsWith(" ")) { $v="\"+$v }; return $v
}
$hostName=if($env:HENDY_DB_HOST){$env:HENDY_DB_HOST}else{"127.0.0.1"}
$port=if($env:HENDY_DB_PORT){$env:HENDY_DB_PORT}else{"3306"}
$name=if($env:HENDY_DB_NAME){$env:HENDY_DB_NAME}else{"hendy"}
$user=if($env:HENDY_DB_USER){$env:HENDY_DB_USER}else{"hendy_app"}
$pass=$env:HENDY_DB_PASSWORD
if($null -eq $pass){
  if($env:HENDY_DB_ALLOW_EMPTY_PASSWORD -eq "1"){$pass=""}
  else{$secure=Read-Host "MySQL password for $user (hidden input)" -AsSecureString;$ptr=[Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure);try{$pass=[Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)}finally{[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr)}}
}
$p=0
if(-not [int]::TryParse($port,[ref]$p) -or $p -lt 1 -or $p -gt 65535){throw "Invalid HENDY_DB_PORT."}
$content=@("# Local credential file - do not commit","girlkun.database.driver=com.mysql.jdbc.Driver","girlkun.database.host=$(Escape-Value $hostName)","girlkun.database.port=$p","girlkun.database.name=$(Escape-Value $name)","girlkun.database.user=$(Escape-Value $user)","girlkun.database.pass=$(Escape-Value $pass)","girlkun.database.min=2","girlkun.database.max=20","girlkun.database.lifetime=120000","girlkun.database.log=false") -join "`r`n"
[IO.File]::WriteAllText($file,$content+"`r`n",[Text.UTF8Encoding]::new($false))
$pass=$null
Write-Host "Created data/config/girlkundb.properties without displaying the password."
