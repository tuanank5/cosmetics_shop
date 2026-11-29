param(
    [Parameter(Mandatory)][string]$MavenRepo,
    [Parameter(Mandatory)][string]$PlaywrightCore,
    [Parameter(Mandatory)][string]$EvidenceDirectory,
    [string]$MongoShellDirectory = "$env:LOCALAPPDATA/Programs/mongosh"
)
$ErrorActionPreference='Stop'
$checkout=(Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
Set-Location $checkout
$repo=(Resolve-Path $MavenRepo).Path
$core=(Resolve-Path $PlaywrightCore).Path
$evidence=[IO.Path]::GetFullPath($EvidenceDirectory)
if (-not $evidence.StartsWith($checkout+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)) {
    throw 'Evidence must be inside this checkout'
}
if (Test-Path $evidence) { throw 'Choose a fresh evidence directory' }
$null=New-Item -ItemType Directory $evidence
$raw=New-Item -ItemType Directory (Join-Path $checkout ('target/history-gates-'+[guid]::NewGuid().ToString('N'))) -Force
$env:PATH="$(Resolve-Path $MongoShellDirectory);$env:PATH"
$env:AI_HISTORY_CLEANUP_ENABLED='false'
$env:AI_ENABLED='false'
$env:MONGODB_TEST_URI='mongodb://127.0.0.1:1/history_fixture_offline'
foreach($flag in @('AI_HISTORY_IT','P01_MARIADB_TEST','P23_MONGO_TEST')) {
    Remove-Item -LiteralPath "Env:$flag" -ErrorAction SilentlyContinue
}
function Maven-Gate($phase,$arguments) {
    $dest=Join-Path $raw.FullName "$phase.log"
    # Windows PowerShell represents Maven/JDK stderr warnings as NativeCommandError records.
    $ErrorActionPreference='Continue'
    & mvn.cmd -o -B -ntp "-Dmaven.repo.local=$repo" @arguments *> $dest
    $code=$LASTEXITCODE
    $ErrorActionPreference='Stop'
    if ($code) {throw "Inspect $dest"}
    return $dest
}
$default=Maven-Gate 'default' @('test')
python "$PSScriptRoot/collect-tests.py" default $default $evidence
if ($LASTEXITCODE) {throw 'Default evidence mismatch'}
$env:AI_HISTORY_IT='true'
$env:AI_OPS_BROWSER=(Resolve-Path 'docs/qa/AI-OPS/browser.cjs').Path
$suites='LichSuTuVan_Mongo_Test,AiMetricsHttpTest,TuVan_ControllerTest,OAuth2Callback_MariaDb_Test,TuVanFaq_MariaDb_Test,TuVanRag_MariaDb_Test,NoiDungTuVanTest'
& powershell.exe -NoProfile -ExecutionPolicy Bypass -File 'docs/qa/ACCOUNT/run-fixture.ps1' -Checkout $checkout -MavenRepo $repo -PlaywrightCore $core -EvidenceDirectory $raw.FullName -SkipMigration -Suite $suites
if ($LASTEXITCODE) {throw "Inspect $($raw.FullName)/integration.txt"}
python "$PSScriptRoot/collect-tests.py" integration "$($raw.FullName)/integration.txt" $evidence
if ($LASTEXITCODE) {throw 'Integration evidence mismatch'}
$package=Maven-Gate 'package' @('-DskipTests','package')
$lines=@(Get-Content $package | Where-Object { $_ -match '^\[INFO\] (BUILD SUCCESS|Total time:|Finished at:|Tests are skipped)' })
if ($lines -notcontains '[INFO] BUILD SUCCESS') {throw 'Incomplete package'}
[IO.File]::WriteAllText((Join-Path $evidence 'package.log'),($lines -join "`n")+"`n",[Text.UTF8Encoding]::new($false))
