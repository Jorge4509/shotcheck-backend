# ShotCheck Backend - local runner
# Reads .env, injects variables into the current process, then runs the app.
# Usage: .\run.ps1

$ErrorActionPreference = "Stop"
$envFile = Join-Path $PSScriptRoot ".env"

if (-not (Test-Path $envFile)) {
    Write-Error "Missing .env file at $envFile. Create it from .env.example and set DB_URL/DB_USERNAME/DB_PASSWORD/JWT_SECRET."
    exit 1
}

Write-Host "Loading environment from .env ..." -ForegroundColor Cyan

Get-Content $envFile | ForEach-Object {
    $line = $_.Trim()
    if ([string]::IsNullOrWhiteSpace($line)) { return }
    if ($line.StartsWith("#")) { return }

    $separatorIndex = $line.IndexOf("=")
    if ($separatorIndex -lt 1) { return }

    $name = $line.Substring(0, $separatorIndex).Trim()
    $value = $line.Substring($separatorIndex + 1).Trim()

    # Remove optional surrounding quotes
    if (($value.StartsWith('"') -and $value.EndsWith('"')) -or ($value.StartsWith("'") -and $value.EndsWith("'"))) {
        $value = $value.Substring(1, $value.Length - 2)
    }

    [System.Environment]::SetEnvironmentVariable($name, $value, "Process")
    Write-Host "  + $name" -ForegroundColor DarkGray
}

Write-Host "Starting ShotCheck Backend (Gradle bootRun)..." -ForegroundColor Green
& (Join-Path $PSScriptRoot "gradlew.bat") bootRun
