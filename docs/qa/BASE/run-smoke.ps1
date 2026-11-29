param(
    [Parameter(Mandatory)][string]$Checkout,
    [ValidatePattern('^[0-9a-f]{40}$')][string]$Revision = '3ea897b4fe9905d4007d0ead38278f38e8bf806b',
    [ValidatePattern('^[A-Za-z0-9-]+$')][string]$EvidenceTag
)
$ErrorActionPreference = 'Stop'
$env:BASE_SCRIPTS = $PSScriptRoot
$env:BASE_QA = $PSScriptRoot
Set-Location (Resolve-Path $Checkout)
if ((git rev-parse HEAD) -ne $Revision -or (git status --porcelain --untracked-files=no)) {
    throw 'Expected clean candidate sources'
}
if ($EvidenceTag) {
    $env:BASE_QA = (New-Item -ItemType Directory (Join-Path $PSScriptRoot $EvidenceTag)).FullName
} elseif ($Revision -ne '3ea897b4fe9905d4007d0ead38278f38e8bf806b') {
    throw 'Select a new evidence directory for this revision'
}
$jar = Get-FileHash 'target/beautyshop-0.0.1-SNAPSHOT.jar'
$env:BASE_JAR_HASH = $jar.Hash
$env:TEMP = (New-Item -Type Directory ('target/base-webkit-' + [guid]::NewGuid().ToString('N'))).FullName
$env:TMP = $env:TEMP
# Reuse the CART-01 fixture to build the login, cart and catalog data around the packaged JAR.
$fixture = Get-Content -Encoding UTF8 -Raw docs/qa/CART-01/run-fixture.ps1
$fixture = $fixture.Replace('C:/Program Files/Java/jdk-21.0.13.10002-hotspot/bin/java.exe',"$env:JAVA_HOME/bin/java.exe")
$fixture = $fixture.Replace('docs/qa/CART-01/browser-check.mjs','"$env:BASE_SCRIPTS/browser-smoke.cjs"')
$httpCheck = @'
    & python "$env:BASE_SCRIPTS/http-smoke.py" $site
    if ($LASTEXITCODE) { throw 'HTTP smoke failed' }
'@
$fixture = $fixture.Replace('    & node ', $httpCheck + [Environment]::NewLine + '    & node ')
& ([ScriptBlock]::Create($fixture))
