[CmdletBinding()]
param([switch]$Offline)

$ErrorActionPreference = 'Stop'
Push-Location (Split-Path -Parent $PSScriptRoot)
try {
    $started = [DateTime]::UtcNow.AddSeconds(-1)
    $gradleArgs = @('runClient', '-PclientTest', '-PskipTechCompatRuntime', '-PskipRestoredCompatRuntime', '--console=plain')
    if ($Offline) { $gradleArgs += '--offline' }
    & .\gradlew.bat @gradleArgs
    if ($LASTEXITCODE -ne 0) { throw "Client test failed ($LASTEXITCODE)" }

    $names = '01-coffee-bar.png', '02-cakes-and-coffee.png', '03-coffee-garden.png'
    $shots = foreach ($name in $names) {
        $shot = Get-Item -LiteralPath (Join-Path 'build/forge-client-test/screenshots' $name)
        if ($shot.LastWriteTimeUtc -lt $started) { throw "Stale screenshot: $name" }
        if ($shot.Length -gt 2000000 -or $shot.Length -lt 10000) {
            throw "Unexpected screenshot size for $name ($($shot.Length) bytes)"
        }
        $shot
    }
    $gallery = New-Item -ItemType Directory -Force -Path 'publish/gallery'
    foreach ($shot in $shots) {
        Copy-Item -LiteralPath $shot.FullName -Destination $gallery.FullName -Force
        Write-Host "$($shot.Name)  $($shot.Length) bytes"
    }
} finally {
    Pop-Location
}
