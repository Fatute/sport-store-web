# Run after Maven package. Only compiled application classes and the H2 demo configuration are loaded.
param([string]$BuildDirectory = "$PSScriptRoot/../../target")
$ErrorActionPreference = 'Stop'
$build = (Resolve-Path -LiteralPath $BuildDirectory).Path
$lib = (Resolve-Path -LiteralPath "$build/sport-store-web/WEB-INF/lib").Path
$h2 = (Resolve-Path -LiteralPath "$HOME/.m2/repository/com/h2database/h2/2.3.232/h2-2.3.232.jar").Path
$java = if ($env:JAVA_HOME) { "$env:JAVA_HOME/bin/java.exe" } else { 'java' }
$classes = Join-Path $build ("tx-check-" + [guid]::NewGuid().ToString("N"))
New-Item -ItemType Directory -Path "$classes/META-INF" -Force | Out-Null
Copy-Item -LiteralPath "$build/classes/sportshop" -Destination $classes -Recurse
Copy-Item -LiteralPath "$PSScriptRoot/META-INF/persistence.xml" -Destination "$classes/META-INF/"
& $java -cp "$classes;$lib/*;$h2" "$PSScriptRoot/ServiceCheck.java"
if ($LASTEXITCODE -ne 0) { throw "Transaction checks failed" }
