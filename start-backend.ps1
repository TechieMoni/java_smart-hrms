$ErrorActionPreference = "Stop"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-27.0.1.1"
$env:PATH = "C:\Users\Sam sudhan\Tools\apache-maven-3.9.11\bin;C:\Program Files\Java\jdk-27.0.1.1\bin;" + $env:PATH
if (-not $env:ORACLE_HOST) { $env:ORACLE_HOST = "localhost" }
if (-not $env:ORACLE_PORT) { $env:ORACLE_PORT = "1521" }
if (-not $env:ORACLE_SERVICE) { $env:ORACLE_SERVICE = "FREEPDB1" }
if (-not $env:ORACLE_USERNAME) { $env:ORACLE_USERNAME = "PDBADMIN" }
if (-not $env:ORACLE_PASSWORD) {
  $env:ORACLE_PASSWORD = [System.Environment]::GetEnvironmentVariable("ORACLE_PASSWORD", "User")
}
if (-not $env:ORACLE_PASSWORD) { throw "Set ORACLE_PASSWORD before starting the backend." }
Set-Location "$PSScriptRoot\backend"
mvn spring-boot:run
