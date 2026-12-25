$ErrorActionPreference = 'Stop'

$sourceRoot = Join-Path $PSScriptRoot 'src\main\java'
$testRoot = Join-Path $PSScriptRoot 'src\test\java'
$outputDir = Join-Path $PSScriptRoot 'out-test'

New-Item -ItemType Directory -Force -Path $outputDir | Out-Null
$sources = @(
    Get-ChildItem $sourceRoot -Filter '*.java' -Recurse | ForEach-Object { $_.FullName }
    Get-ChildItem $testRoot -Filter '*.java' -Recurse | ForEach-Object { $_.FullName }
)

javac -d $outputDir $sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

java -cp $outputDir com.aryansoni.elevator.ElevatorProjectTests
exit $LASTEXITCODE
