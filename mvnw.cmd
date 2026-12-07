@echo off
setlocal

set "MAVEN_VERSION=3.10.2"
set "SCRIPT_DIR=%~dp0"
set "MAVEN_DIR=%SCRIPT_DIR%.mvn\wrapper\dists\apache-maven-%MAVEN_VERSION%"
set "MAVEN_CMD=%MAVEN_DIR%\bin\mvn.cmd"

if exist "%MAVEN_CMD%" (
    call "%MAVEN_CMD%" %*
    exit /b %ERRORLEVEL%
)

where powershell.exe >nul 2>nul
if errorlevel 1 (
    echo Maven Wrapper requires Windows PowerShell or a pre-existing Maven installation. 1>&2
    exit /b 1
)

powershell.exe -NoProfile -ExecutionPolicy Bypass -Command ^
    "$ErrorActionPreference = 'Stop'; " ^
    "$base = [Environment]::ExpandEnvironmentVariables('%SCRIPT_DIR%'); " ^
    "$props = Join-Path $base '.mvn\wrapper\maven-wrapper.properties'; " ^
    "$properties = @{}; " ^
    "Get-Content $props | Where-Object { $_ -match '^[^#].*=.*' } | ForEach-Object { $pair = $_.Split('=', 2); $properties[$pair[0].Trim()] = $pair[1].Trim() }; " ^
    "$distributionUrl = $properties['distributionUrl']; " ^
    "$dists = Join-Path $base '.mvn\wrapper\dists'; " ^
    "$archive = Join-Path $dists 'apache-maven-%MAVEN_VERSION%-bin.zip'; " ^
    "New-Item -ItemType Directory -Force -Path $dists | Out-Null; " ^
    "Write-Host 'Downloading Maven %MAVEN_VERSION%...'; " ^
    "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; " ^
    "Invoke-WebRequest -Uri $distributionUrl -OutFile $archive; " ^
    "Expand-Archive -Path $archive -DestinationPath $dists -Force; " ^
    "Remove-Item -Force $archive"

if not exist "%MAVEN_CMD%" (
    echo Maven Wrapper could not install Maven %MAVEN_VERSION%. 1>&2
    exit /b 1
)

call "%MAVEN_CMD%" %*
exit /b %ERRORLEVEL%
