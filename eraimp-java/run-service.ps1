# ============================================================================
# ERAIMP detached process launcher (used by scheduled tasks)
# Starts one process hidden with logs redirected, then exits so the
# scheduled task completes while the service keeps running.
# ============================================================================
param(
  [Parameter(Mandatory=$true)][string]$Name,
  [ValidateSet("java", "node")][string]$Type = "java",
  [string]$Jar,
  [string]$WorkDir,
  [string]$Script,
  [string]$LogDir = "d:\ERAIMP\eraimp-java\logs"
)

New-Item -ItemType Directory -Force -Path $LogDir | Out-Null

if ($Type -eq "node") {
  Start-Process -FilePath "d:\ERAIMP\.tools\node18\node.exe" `
    -ArgumentList "`"$Script`"" `
    -WorkingDirectory $WorkDir -WindowStyle Hidden `
    -RedirectStandardOutput "$LogDir\$Name.out.log" `
    -RedirectStandardError "$LogDir\$Name.err.log"
} else {
  Start-Process -FilePath "java" `
    -ArgumentList "-Dfile.encoding=UTF-8", "-jar", "`"$Jar`"" `
    -WorkingDirectory $WorkDir -WindowStyle Hidden `
    -RedirectStandardOutput "$LogDir\$Name.out.log" `
    -RedirectStandardError "$LogDir\$Name.err.log"
}
