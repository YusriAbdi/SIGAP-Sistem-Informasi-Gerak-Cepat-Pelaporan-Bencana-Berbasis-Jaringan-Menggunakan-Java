$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (Test-Path bin) { Remove-Item bin -Recurse -Force }
New-Item -ItemType Directory -Path bin | Out-Null
$sources = @(Get-ChildItem config,model,repository,manager,server,client,data -Recurse -Filter *.java | ForEach-Object { $_.FullName })
& javac --release 17 -encoding UTF-8 -d bin $sources
if ($LASTEXITCODE -ne 0) { throw 'Compile gagal.' }
Write-Host 'BUILD SUCCESS'
