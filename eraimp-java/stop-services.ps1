# ============================================================================
# ERAIMP microservices stop script
# Stops the 6 Spring Boot services by listening port.
# Usage:  powershell -ExecutionPolicy Bypass -File stop-services.ps1
# ============================================================================

$services = [ordered]@{
  "eraimp-gateway"      = 8080
  "eraimp-notification" = 8097
  "eraimp-resource"     = 8093
  "eraimp-map"          = 8092
  "eraimp-device"       = 8090
  "eraimp-task"         = 8085
}

foreach ($name in $services.Keys) {
  $port = $services[$name]
  $line = netstat -ano | Select-String "LISTENING" | Select-String ":$port " | Select-Object -First 1
  if ($null -eq $line) {
    Write-Host "[SKIP] $name not running (port $port free)"
    continue
  }
  $parts = ($line.ToString().Trim() -split '\s+')
  $procId = $parts[-1]
  try {
    Stop-Process -Id ([int]$procId) -Force -ErrorAction Stop
    Write-Host "[STOP] $name (port $port, pid $procId)"
  } catch {
    Write-Host "[FAIL] cannot stop $name (pid $procId): $($_.Exception.Message)"
  }
}

Write-Host ""
Write-Host "Done."
