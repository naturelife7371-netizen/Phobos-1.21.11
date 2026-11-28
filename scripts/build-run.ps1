param(
    [switch]$BuildOnly,
    [string]$LogName = "runclient-next.log"
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot"
$log = Join-Path $env:TEMP ("opencode\" + $LogName)

Set-Location $root

& .\gradlew.bat clean build --no-daemon --console=plain 2>&1 | Tee-Object -FilePath $log
if ($LASTEXITCODE -ne 0) {
    Write-Error "Build failed; see $log"
    exit $LASTEXITCODE
}

if (-not $BuildOnly) {
    $runLog = Join-Path $env:TEMP ("opencode\" + $LogName.Replace(".log", "-game.log"))
    & .\gradlew.bat runClient --no-daemon --console=plain 2>&1 | Tee-Object -FilePath $runLog
}
