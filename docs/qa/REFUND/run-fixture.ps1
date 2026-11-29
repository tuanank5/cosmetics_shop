param(
    [string]$MariaBin = 'C:/Program Files/MariaDB 12.2/bin',
    [string]$MavenRepo = "$env:USERPROFILE/.m2/repository",
    [switch]$WithoutBrowser,
    [switch]$Integrated,
    [string]$PlaywrightCore = 'target/refund-tools/node_modules/playwright-core',
    [string]$PlaywrightBrowsers = 'target/refund-browsers'
)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
Set-Location $root
$evidence = if ($Integrated) { (Resolve-Path 'docs/qa/NOTIFY').Path } else { $PSScriptRoot }
if (!$env:JAVA_HOME -or !(Select-String -LiteralPath (Join-Path $env:JAVA_HOME 'release') -Pattern '^JAVA_VERSION="21[."]' -Quiet)) {
    throw 'Set JAVA_HOME to JDK 21'
}
$runtime = (New-Item -ItemType Directory "target/refund-fixture-$([guid]::NewGuid().ToString('N'))").FullName
$env:TEMP = (New-Item -ItemType Directory (Join-Path $runtime 'temp')).FullName
$env:TMP = $env:TEMP
$db = Join-Path $runtime 'db'
$listener = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
$listener.Start()
$port = $listener.LocalEndpoint.Port
$listener.Stop()
$secret = [guid]::NewGuid().ToString('N')
& "$MariaBin/mariadb-install-db.exe" "--datadir=$db" "--port=$port" "--password=$secret" --silent | Out-Null
if ($LASTEXITCODE) { throw 'MariaDB fixture init failed' }
$server = Start-Process "$MariaBin/mariadbd.exe" -WindowStyle Hidden -PassThru -ArgumentList @(
    ('--defaults-file="' + (Join-Path $db 'my.ini') + '"'), '--bind-address=127.0.0.1', '--console'
) -RedirectStandardOutput (Join-Path $runtime 'server.log') -RedirectStandardError (Join-Path $runtime 'server.err')
try {
    $env:MYSQL_PWD = $secret
    $client = @('--skip-ssl', '--protocol=tcp', '--host=127.0.0.1', "--port=$port", '--user=root')
    $found = $false
    for ($i=0; $i -lt 60; $i++) {
        if ($server.HasExited) { throw 'MariaDB fixture exited' }
        try {
            & "$MariaBin/mariadb.exe" @client --execute='SELECT 1' 2>$null | Out-Null
            if (!$LASTEXITCODE) { $found = $true; break }
        } catch { }
        Start-Sleep -Milliseconds 250
    }
    if (!$found) { throw 'MariaDB fixture unavailable' }
    $actual = & "$MariaBin/mariadb.exe" @client --batch --skip-column-names --execute='SELECT @@datadir'
    if ($LASTEXITCODE -or (Get-Item -LiteralPath $actual).FullName.TrimEnd('\') -ne $db) { throw 'Unexpected fixture datadir' }
    & "$MariaBin/mariadb.exe" @client --execute='SELECT VERSION() AS mariadb, @@bind_address AS bind_address' |
        Set-Content -Encoding utf8 (Join-Path $evidence 'mariadb.txt')
    foreach ($name in @('refund_app','refund_fresh','refund_upgrade','refund_kpi','refund_evidence')) {
        & "$MariaBin/mariadb.exe" @client "--execute=CREATE DATABASE $name CHARACTER SET utf8mb4"
        if ($LASTEXITCODE) { throw 'Fixture schema initialization failed' }
    }
    Remove-Item Env:MYSQL_PWD
    $env:DB_USER = 'root'
    $env:DB_PASSWORD = $secret
    $env:DB_URL = "jdbc:mariadb://127.0.0.1:$port/refund_app"
    $env:REFUND_FRESH_URL = "jdbc:mariadb://127.0.0.1:$port/refund_fresh"
    $env:REFUND_UPGRADE_URL = "jdbc:mariadb://127.0.0.1:$port/refund_upgrade"
    $env:REFUND_MIGRATION_FIXTURE = 'true'
    $env:P01_MARIADB_TEST = 'true'
    $env:SPRING_PROFILES_ACTIVE = 'dev'
    $env:SPRING_JPA_HIBERNATE_DDL_AUTO = 'validate'
    $env:SPRING_FLYWAY_ENABLED = 'true'
    $env:APP_ACCOUNT_MAIL_ENABLED = 'false'
    $env:MAIL_HOST = '127.0.0.1'
    $env:MAIL_PORT = '1'
    $env:MONGODB_TEST_URI = 'mongodb://127.0.0.1:1/refund_fixture?serverSelectionTimeoutMS=300'
    $env:REDIS_HOST = '127.0.0.1'
    $env:REDIS_PORT = '1'
    $env:MOMO_ENABLED = 'false'
    $env:MOMO_MODE = 'disabled'
    if (!$WithoutBrowser) {
        $env:BASE_PLAYWRIGHT = (Resolve-Path $PlaywrightCore).Path
        $env:PLAYWRIGHT_BROWSERS_PATH = (Resolve-Path $PlaywrightBrowsers).Path
        $env:REFUND_BROWSER_SCRIPT = Join-Path $PSScriptRoot 'browser.cjs'
        if ($Integrated) { $env:NOTIFY_BROWSER_SCRIPT = Join-Path $evidence 'browser.cjs' }
    }
    function Invoke-Suite([string]$suite, [string]$log, [string]$xml) {
        $ErrorActionPreference = 'Continue'
        & mvn.cmd -o -B -ntp "-Dmaven.repo.local=$MavenRepo" "-Dtest=$suite" test 2>&1 |
            Tee-Object -FilePath (Join-Path $runtime $log) |
            ForEach-Object {
                if ("$_" -match 'Tests run: [0-9]+, Failures:|BUILD (SUCCESS|FAILURE)|default-compile|\[(REFUND|NOTIFY) WebKit\]|Successfully (applied|validated)|Current version of schema|Migrating schema|Initialized JPA EntityManagerFactory|^\[ERROR\]   [A-Za-z].*(Test|Exception|Error)') {
                    "$_".TrimEnd()
                }
            } | Set-Content -Encoding utf8 (Join-Path $evidence $log)
        $code = $LASTEXITCODE
        $xmlDir = (New-Item -ItemType Directory (Join-Path $root "target/$xml-$([guid]::NewGuid().ToString('N'))")).FullName
        foreach ($class in $suite.Split(',')) {
            Get-ChildItem target/surefire-reports -Filter "TEST-*.$class.xml" | Copy-Item -Destination $xmlDir
        }
        Set-Content -Encoding utf8 (Join-Path $root "target/$xml.txt") $xmlDir
        if ($code) { throw "Maven fixture failed. Review $runtime/$log" }
    }
    Invoke-Suite 'HoanTienMigration_MariaDb_Test' 'migration.txt' 'refund-migration-xml'
    $env:DB_URL = "jdbc:mariadb://127.0.0.1:$port/refund_kpi"
    Invoke-Suite 'ThongKe_MariaDb_Test' 'kpi.txt' 'refund-kpi-xml'
    $env:DB_URL = "jdbc:mariadb://127.0.0.1:$port/refund_app"
    $suite = 'HoanTien_MariaDb_Test,DonHangCOD_MariaDb_Test,Momo_MariaDb_Test,PhieuGiamGia_MariaDb_Test,KiemDinhDoiTra_MariaDb_Test,CatalogDonHang_MariaDb_Test,Audit_MariaDb_Test'
    if ($Integrated) { $suite += ',ThongBaoKhuyenMai_MariaDb_Test' }
    Invoke-Suite $suite 'integration.txt' 'refund-integration-xml'
    Select-String -LiteralPath (Join-Path $evidence 'integration.txt') -Pattern '\[(REFUND|NOTIFY) WebKit\]' |
        ForEach-Object { $_.Line } | Set-Content -Encoding utf8 (Join-Path $evidence 'browser.txt')
    if ($WithoutBrowser) { Add-Content -Encoding utf8 (Join-Path $evidence 'browser.txt') 'NOT RUN: WithoutBrowser' }
} finally {
    if (!$server.HasExited) { Stop-Process -Id $server.Id }
}
