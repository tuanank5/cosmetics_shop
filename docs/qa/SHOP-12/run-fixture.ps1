param(
    [string]$MavenRepo = "$env:USERPROFILE/.m2/repository",
    [string]$PlaywrightCore = '../refund-11/target/refund-tools/node_modules/playwright-core',
    [string]$PlaywrightBrowsers = '../refund-11/target/refund-browsers'
)
$ErrorActionPreference = 'Stop'
$checkout = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
Set-Location -LiteralPath $checkout
if (!$env:JAVA_HOME -or !(Select-String -LiteralPath (Join-Path $env:JAVA_HOME 'release') -Pattern '^JAVA_VERSION="21[."]' -Quiet)) {
    throw 'Set JAVA_HOME to JDK 21'
}

$env:PLAYWRIGHT_BROWSERS_PATH = (Resolve-Path -LiteralPath $PlaywrightBrowsers).Path
$env:SHOP_BROWSER_SCRIPT = Join-Path $PSScriptRoot 'browser.cjs'
$env:AI_OPS_BROWSER = (Resolve-Path 'docs/qa/AI-OPS/browser.cjs').Path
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
    -Suite 'ThongTinCuaHang_ControllerTest,ThongTinCuaHang_MariaDb_Test,TuVanFaq_MariaDb_Test,TuVanRag_MariaDb_Test'

$reports = Get-ChildItem -LiteralPath 'target/surefire-reports' -Filter 'TEST-*.xml' | Where-Object {
    $_.Name -match '\.(ThongTinCuaHang_MariaDb_Test|TuVanFaq_MariaDb_Test|TuVanRag_MariaDb_Test)\.xml$'
}
$browser = Select-String -LiteralPath $reports.FullName -Pattern '\[(SHOP-12|AI-OPS) WebKit\] PASS [^<\r]+'
$browser.Matches.Value | Set-Content -Encoding utf8 (Join-Path $PSScriptRoot 'browser.txt')
$shop = $reports | Where-Object Name -like '*ThongTinCuaHang_MariaDb_Test.xml'
$events = @(
    '\(MariaDB [0-9.]+\)', 'Successfully validated 14 migrations',
    'Successfully applied 14 migrations to schema `account_app`, now at version v14',
    "Initialized JPA EntityManagerFactory for persistence unit 'default'"
)
(Select-String -LiteralPath $shop.FullName -Pattern $events).Matches.Value |
    Set-Content -Encoding utf8 (Join-Path $PSScriptRoot 'database.txt')
