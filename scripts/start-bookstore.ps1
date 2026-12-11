[CmdletBinding()]
param(
    [switch]$Build,
    [switch]$NoClient,
    [switch]$Stop,
    [switch]$OpenBrowser,
    [switch]$Help,
    [int]$Port = 8080
)

$ErrorActionPreference = "Stop"

$Root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$RunDir = Join-Path $Root ".run"
$ServerPidFile = Join-Path $RunDir "server.pid"
$ClientPidFile = Join-Path $RunDir "client.pid"

function Write-Step([string]$Message) {
    Write-Host "[bookstore] $Message" -ForegroundColor Cyan
}

function Write-Ok([string]$Message) {
    Write-Host "[bookstore] $Message" -ForegroundColor Green
}

function Write-Warn([string]$Message) {
    Write-Host "[bookstore] $Message" -ForegroundColor Yellow
}

function Stop-ProcessFromPidFile([string]$PidFile, [string]$Label) {
    if (-not (Test-Path $PidFile)) {
        return
    }
    $raw = (Get-Content $PidFile -ErrorAction SilentlyContinue | Select-Object -First 1)
    if ($null -eq $raw) {
        Remove-Item $PidFile -Force -ErrorAction SilentlyContinue
        return
    }
    $processId = 0
    if (-not [int]::TryParse($raw.Trim(), [ref]$processId)) {
        Remove-Item $PidFile -Force -ErrorAction SilentlyContinue
        return
    }
    $process = Get-Process -Id $processId -ErrorAction SilentlyContinue
    if ($null -ne $process) {
        Stop-Process -Id $processId -Force
        Write-Ok "Stopped $Label (PID $processId)"
    } else {
        Write-Step "$Label is not running (PID $processId)"
    }
    Remove-Item $PidFile -Force -ErrorAction SilentlyContinue
}

function Find-Jar([string]$Directory, [string]$Pattern) {
    if (-not (Test-Path $Directory)) {
        return $null
    }
    return Get-ChildItem $Directory -Filter $Pattern -File |
        Where-Object { $_.Name -notlike "original-*" } |
        Sort-Object LastWriteTime -Descending |
        Select-Object -First 1
}

if ($Help) {
    Write-Host @"
Usage: scripts/start-bookstore.ps1 [options]

Options:
  -Build         Force Maven build before starting
  -NoClient      Start only the Spring Boot server
  -OpenBrowser   Open the customer page in the default browser
  -Stop          Stop server/client started by this script
  -Port <n>      Server port, default 8080
  -Help          Show this help

Examples:
  .\start-bookstore.bat
  .\start-bookstore.bat -Build
  .\start-bookstore.bat -NoClient
  .\start-bookstore.bat -Stop
"@
    exit 0
}

if (-not (Test-Path $RunDir)) {
    New-Item -ItemType Directory -Path $RunDir | Out-Null
}

if ($Stop) {
    Stop-ProcessFromPidFile $ClientPidFile "staff client"
    Stop-ProcessFromPidFile $ServerPidFile "server"
    exit 0
}

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw "java was not found on PATH. Install JDK 21/25 and try again."
}
$javaExe = (Get-Command java).Source
if ($env:JAVA_HOME) {
    $jdkJava = Join-Path $env:JAVA_HOME "bin\java.exe"
    if (Test-Path $jdkJava) {
        $javaExe = $jdkJava
    }
}
if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    throw "mvn was not found on PATH. Install Maven and try again."
}

$mysqlListener = Get-NetTCPConnection -LocalPort 3306 -State Listen -ErrorAction SilentlyContinue
if (-not $mysqlListener) {
    Write-Warn "MySQL is not listening on port 3306. Start MySQL80 first."
    exit 1
}

$localConfig = Join-Path $Root "server\src\main\resources\application-local.yml"
if (-not (Test-Path $localConfig)) {
    Write-Warn "application-local.yml not found. The server may fail to connect to MySQL."
    Write-Warn "Copy application-local.yml.example and fill in the local database password."
}

$serverJar = Find-Jar (Join-Path $Root "server\target") "bookstore-server-*.jar"
$clientJar = Find-Jar (Join-Path $Root "staff-client\target") "staff-client-*.jar"

if ($Build -or $null -eq $serverJar -or (-not $NoClient -and $null -eq $clientJar)) {
    Write-Step "Building project with Maven..."
    Push-Location $Root
    try {
        & mvn -DskipTests package
        if ($LASTEXITCODE -ne 0) {
            throw "Maven build failed with exit code $LASTEXITCODE"
        }
    } finally {
        Pop-Location
    }
    $serverJar = Find-Jar (Join-Path $Root "server\target") "bookstore-server-*.jar"
    $clientJar = Find-Jar (Join-Path $Root "staff-client\target") "staff-client-*.jar"
}

if ($null -eq $serverJar) {
    throw "Server jar not found under server\target. Run with -Build."
}
if (-not $NoClient -and $null -eq $clientJar) {
    throw "Staff client jar not found under staff-client\target. Run with -Build."
}

$baseUrl = "http://127.0.0.1:$Port"
$listener = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue
$serverAlreadyRunning = $false

if ($listener) {
    try {
        $health = Invoke-WebRequest "$baseUrl/api/auth/health" -UseBasicParsing -TimeoutSec 2
        if ($health.StatusCode -eq 200) {
            $serverAlreadyRunning = $true
            Write-Ok "Server is already running at $baseUrl"
        }
    } catch {
        # Port is occupied by something else.
    }
    if (-not $serverAlreadyRunning) {
        throw "Port $Port is already in use by another process."
    }
}

if (-not $serverAlreadyRunning) {
    $serverOut = Join-Path $RunDir "server.out.log"
    $serverErr = Join-Path $RunDir "server.err.log"
    $serverArguments = @("-jar", $serverJar.FullName, "--server.port=$Port")
    $serverProcess = Start-Process -FilePath $javaExe `
        -ArgumentList $serverArguments `
        -WorkingDirectory $Root `
        -WindowStyle Hidden `
        -RedirectStandardOutput $serverOut `
        -RedirectStandardError $serverErr `
        -PassThru
    Set-Content -Path $ServerPidFile -Value $serverProcess.Id
    Write-Step "Starting server (PID $($serverProcess.Id))..."

    $healthy = $false
    for ($i = 0; $i -lt 60; $i++) {
        Start-Sleep -Seconds 1
        try {
            $health = Invoke-WebRequest "$baseUrl/api/auth/health" -UseBasicParsing -TimeoutSec 2
            if ($health.StatusCode -eq 200) {
                $healthy = $true
                break
            }
        } catch {
            # Wait for Spring Boot startup.
        }
    }

    if (-not $healthy) {
        Write-Warn "Server did not become healthy within 60 seconds."
        if (Test-Path $serverErr) {
            Get-Content $serverErr -Tail 30
        }
        Stop-ProcessFromPidFile $ServerPidFile "server"
        exit 1
    }
    Write-Ok "Server started: $baseUrl"
}

if (-not $NoClient) {
    $clientOut = Join-Path $RunDir "client.out.log"
    $clientErr = Join-Path $RunDir "client.err.log"
    $oldApiUrl = $env:BOOKSTORE_API_URL
    $env:BOOKSTORE_API_URL = $baseUrl
    try {
        $clientProcess = Start-Process -FilePath $javaExe `
            -ArgumentList @("-jar", $clientJar.FullName) `
            -WorkingDirectory $Root `
            -RedirectStandardOutput $clientOut `
            -RedirectStandardError $clientErr `
            -PassThru
    } finally {
        if ($null -eq $oldApiUrl) {
            Remove-Item Env:\BOOKSTORE_API_URL -ErrorAction SilentlyContinue
        } else {
            $env:BOOKSTORE_API_URL = $oldApiUrl
        }
    }
    Set-Content -Path $ClientPidFile -Value $clientProcess.Id
    Write-Ok "Staff client started (PID $($clientProcess.Id))"
}

Write-Host ""
Write-Ok "Customer: $baseUrl/web/books"
Write-Ok "Staff API: $baseUrl/api"
Write-Step "Stop with: .\start-bookstore.bat -Stop"

if ($OpenBrowser) {
    Start-Process "$baseUrl/web/books"
}
