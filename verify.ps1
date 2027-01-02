$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
try {
    $log = Join-Path $PSScriptRoot 'verify.log'
    & .\gradlew.bat jar runGameTestServer runClient -PedenJarTest -PedenTest --max-workers=3 @args 2>&1 | Tee-Object -FilePath $log
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed with exit code $LASTEXITCODE" }
    foreach ($marker in 'All \d+ required tests passed', 'Eden Ring code source .*\.jar', 'Eden client code source .*\.jar', 'Eden round trip passed', 'Eden world reload passed', 'Eden features exercised 52', 'Eden conversion passed', 'Eden guide pages visited 34', 'Eden client tests passed') {
        if (!(Select-String -Path $log -Pattern $marker -Quiet)) { throw "Missing verification marker $marker" }
    }
    if (Select-String -Path $log -Pattern 'WARN.*(ModelManager|ModelBakery|BlockStateModelLoader).*edenring:|ERROR.*(edenring:|mod edenring)' -Quiet) {
        throw 'Eden Ring resource errors, see verify.log'
    }
    $offLog = Join-Path $PSScriptRoot 'verify-no-diskwing.log'
    & .\gradlew.bat runGameTestServer -PedenJarTest -PedenNoDiskwing --max-workers=3 @args 2>&1 | Tee-Object -FilePath $offLog
    if ($LASTEXITCODE -ne 0 -or !(Select-String -Path $offLog -Pattern 'All \d+ required tests passed' -Quiet)) {
        throw 'Diskwing disabled test failed'
    }
} finally {
    Pop-Location
}
