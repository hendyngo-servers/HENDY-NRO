[CmdletBinding()]
param([string]$SevenZipPath="")
$ErrorActionPreference="Stop"
$ProjectRoot=Split-Path -Parent $MyInvocation.MyCommand.Path
$DataRoot=Join-Path $ProjectRoot "data\girlkun"
$ArchiveRoot=Join-Path $DataRoot "recovered-archives"
if([string]::IsNullOrWhiteSpace($SevenZipPath)){
  $cmd=Get-Command 7z -ErrorAction SilentlyContinue
  if($cmd){$SevenZipPath=$cmd.Source}
  else{
    $p1=Join-Path $env:ProgramFiles "7-Zip\7z.exe"
    $p2=Join-Path ([Environment]::GetEnvironmentVariable("ProgramFiles(x86)")) "7-Zip\7z.exe"
    if(Test-Path $p1){$SevenZipPath=$p1}elseif(Test-Path $p2){$SevenZipPath=$p2}
  }
}
if(-not $SevenZipPath -or -not(Test-Path $SevenZipPath)){throw "Install 7-Zip and rerun scripts/extract-game-assets.ps1."}
$mapArchive=Join-Path $ArchiveRoot "map1.rar"
$resArchive=Join-Path $ArchiveRoot "res-x2.rar"
$itemArchive=Join-Path $ArchiveRoot "item-bg-temp.rar"
foreach($a in @($mapArchive,$resArchive,$itemArchive)){if(-not(Test-Path $a)){throw "Missing recovered archive: $a"}}
$temp=Join-Path $env:TEMP ("NROHENDY-assets-"+[Guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Force -Path $temp | Out-Null
try{
  $mapTemp=Join-Path $temp "map1"
  New-Item -ItemType Directory -Force -Path $mapTemp | Out-Null
  & $SevenZipPath x -y "-o$mapTemp" $mapArchive | Out-Null
  if($LASTEXITCODE -ne 0){throw "Could not extract map1.rar."}
  $mapSource=Join-Path $mapTemp "map"
  foreach($folder in @("tile_map_data","eff_map","item_bg_map_data")){
    $src=Join-Path $mapSource $folder
    if(Test-Path $src){
      $dst=Join-Path (Join-Path $DataRoot "map") $folder
      New-Item -ItemType Directory -Force -Path $dst | Out-Null
      Copy-Item -Path (Join-Path $src "*") -Destination $dst -Recurse -Force
    }
  }
  foreach($metadata in @("tile_set_info","tile_set_info1","tile_set_info_cu")){
    $src=Join-Path $mapSource $metadata
    if(Test-Path $src){Copy-Item $src (Join-Path $ArchiveRoot ("map1-"+$metadata)) -Force}
  }
  $resRoot=Join-Path $DataRoot "res"
  New-Item -ItemType Directory -Force -Path $resRoot | Out-Null
  & $SevenZipPath x -y "-o$resRoot" $resArchive | Out-Null
  if($LASTEXITCODE -ne 0){throw "Could not extract res-x2.rar."}
  & $SevenZipPath x -y "-o$DataRoot" $itemArchive | Out-Null
  if($LASTEXITCODE -ne 0){throw "Could not extract item-bg-temp.rar."}
}finally{Remove-Item -LiteralPath $temp -Recurse -Force -ErrorAction SilentlyContinue}
$manifestPath=Join-Path $DataRoot "map\map_manifest.json"
$tilePath=Join-Path $DataRoot "map\tile_map_data"
if(Test-Path $manifestPath){
  $items=Get-Content -Raw $manifestPath | ConvertFrom-Json
  $available=@{}
  if(Test-Path $tilePath){
    Get-ChildItem -File $tilePath | ForEach-Object{$id=0;if([int]::TryParse($_.Name,[ref]$id)){$available[$id]=$true}}
  }
  $missing=@($items | Where-Object{-not $available.ContainsKey([int]$_.id)} | ForEach-Object{[int]$_.id} | Sort-Object)
  Write-Host "Map manifest entries: $($items.Count); binary files: $($available.Count)."
  if($missing.Count){Write-Warning "Missing tile_map_data IDs: $($missing -join ', ')";Write-Warning "Do not claim every map is playable."}
  else{Write-Host "PASS: every manifest map has binary data."}
}
Write-Host "Asset extraction done. Run runtime tests before opening the server publicly."
