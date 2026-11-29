param(
    [string]$MavenRepo = "$env:USERPROFILE/.m2/repository",
    [string]$PlaywrightCore = '../refund-11/target/refund-tools/node_modules/playwright-core',
    [string]$Revision
)
$ErrorActionPreference = 'Stop'
$checkout = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
Set-Location -LiteralPath $checkout
if (!$env:JAVA_HOME -or !(Select-String -LiteralPath (Join-Path $env:JAVA_HOME 'release') -Pattern '^JAVA_VERSION="21[."]' -Quiet)) {
    throw 'Set JAVA_HOME to JDK 21'
}
if (!$Revision) { $Revision = git rev-parse 'HEAD^{tree}' }
if ($Revision -notmatch '^[0-9a-f]{40}$') { throw 'Provide the candidate Git tree revision' }
$env:BACKUP_FIXTURE_REVISION = $Revision
$env:BACKUP_SYNTHETIC_FIXTURE = 'true'
$env:SPRING_PROFILES_ACTIVE = 'dev'
$env:SPRING_JPA_HIBERNATE_DDL_AUTO = 'validate'
$env:SPRING_FLYWAY_ENABLED = 'true'
$env:AI_ENABLED = 'false'
$env:AI_HISTORY_ENABLED = 'false'
$env:REFUND_COD_VERIFICATION_ENABLED = 'false'
$env:NOTIFY_SENDING_ENABLED = 'false'
$env:MOMO_ENABLED = 'false'
$env:MOMO_MODE = 'disabled'

& (Resolve-Path 'docs/qa/ACCOUNT/run-fixture.ps1').Path -Checkout $checkout -MavenRepo $MavenRepo `
    -PlaywrightCore $PlaywrightCore -EvidenceDirectory $PSScriptRoot -SkipMigration `
    -Suite 'BanSaoFixture_ManifestTest,BanSaoFixture_MariaDb_Test'

$report = 'target/surefire-reports/TEST-com.beautyshop.integration.BanSaoFixture_MariaDb_Test.xml'
(Select-String -LiteralPath $report -Pattern '\[BACKUP fixture\] PASS [^\r<]+').Matches.Value |
    Set-Content -Encoding utf8 (Join-Path $PSScriptRoot 'restore.txt')
