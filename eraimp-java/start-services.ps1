# ============================================================================
# ERAIMP microservices startup script
# Starts 6 Spring Boot services (skips any already running):
#   gateway(8080) / task(8085) / device(8090) / map(8092)
#   resource(8093) / notification(8097)
# Prerequisites: MySQL(3306) and Redis(6379) must be running.
# Usage:  powershell -ExecutionPolicy Bypass -File start-services.ps1
# ============================================================================

$root   = "d:\ERAIMP\eraimp-java"
$logDir = Join-Path $root "logs"

# service name -> port (gateway starts last)
$services = [ordered]@{
  "eraimp-task"         = 8085
  "eraimp-scheduling"   = 8087
  "eraimp-device"       = 8090
  "eraimp-map"          = 8092
  "eraimp-resource"     = 8093
  "eraimp-notification" = 8097
  "eraimp-gateway"      = 8080
}

function Test-PortListening([int]$port) {
  $null -ne (netstat -ano | Select-String "LISTENING" | Select-String ":$port ")
}

function Wait-Port([int]$port, [int]$timeoutSec) {
  $deadline = (Get-Date).AddSeconds($timeoutSec)
  while ((Get-Date) -lt $deadline) {
    if (Test-PortListening $port) { return $true }
    Start-Sleep -Seconds 2
  }
  return (Test-PortListening $port)
}

# ---------- 1. check dependencies (MySQL / Redis) ----------
foreach ($dep in @(@{Name="MySQL"; Port=3306}, @{Name="Redis"; Port=6379})) {
  if (Test-PortListening $dep.Port) { continue }
  Write-Host "[WARN] $($dep.Name) (port $($dep.Port)) is not running, trying to start service..."
  foreach ($svcName in @("MySQL80", "MySQL", "Redis")) {
    $svc = Get-Service -Name $svcName -ErrorAction SilentlyContinue
    if ($svc -and $svc.Status -ne "Running") {
      try { Start-Service $svcName -ErrorAction Stop } catch { }
    }
  }
  if (Wait-Port $dep.Port 30) {
    Write-Host "[OK]   $($dep.Name) is up"
  } else {
    Write-Host "[FAIL] $($dep.Name) (port $($dep.Port)) is still down. Start it first, then re-run this script."
    exit 1
  }
}

# ---------- 2. check java ----------
if ($null -eq (Get-Command java -ErrorAction SilentlyContinue)) {
  Write-Host "[FAIL] java not found in PATH"
  exit 1
}

# ---------- 3. start services ----------
New-Item -ItemType Directory -Force -Path $logDir | Out-Null

foreach ($name in $services.Keys) {
  $port = $services[$name]
  if (Test-PortListening $port) {
    Write-Host "[SKIP] $name already running on port $port"
    continue
  }
  $jar = Join-Path $root "$name\target\$name-1.0.0-SNAPSHOT.jar"
  if (-not (Test-Path $jar)) {
    Write-Host "[FAIL] jar not found: $jar (run mvn package first)"
    continue
  }
  Start-Process -FilePath "java" `
    -ArgumentList "-jar", "`"$jar`"" `
    -WorkingDirectory (Join-Path $root $name) `
    -RedirectStandardOutput "$logDir\$name.out.log" `
    -RedirectStandardError "$logDir\$name.err.log" `
    -WindowStyle Hidden
  Write-Host "[START] $name -> port $port"
}

# ---------- 4. wait and verify ----------
Write-Host ""
Write-Host "Waiting for services to come up (max 120s)..."
$allUp = $true
foreach ($name in $services.Keys) {
  $port = $services[$name]
  if (Wait-Port $port 120) {
    Write-Host "[UP]   $name :$port"
  } else {
    Write-Host "[DOWN] $name :$port (check $logDir\$name.out.log)"
    $allUp = $false
  }
}

Write-Host ""
if ($allUp) {
  Write-Host "All ERAIMP services are UP. Logs: $logDir"
} else {
  Write-Host "Some services failed to start. Check logs in $logDir"
  exit 2
}
