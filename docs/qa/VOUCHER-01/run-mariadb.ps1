param([Parameter(Mandatory)][string]$MavenRepo)

$ErrorActionPreference = 'Stop'
$checkout = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
$mavenRepo = (Resolve-Path $MavenRepo).Path
$container = 'beautyshop-voucher01-' + [Guid]::NewGuid().ToString('N')
$env:MARIADB_ROOT_PASSWORD = [Guid]::NewGuid().ToString('N')
Push-Location $checkout
try {
    & docker run --rm --detach --name $container --publish '127.0.0.1::3306' `
        --env MARIADB_ROOT_PASSWORD --env MARIADB_DATABASE=account_app mariadb:11.4 | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Could not start MariaDB QA' }
    try {
        $ready = $false
        $ErrorActionPreference = 'Continue'
        for ($i = 0; $i -lt 45; $i++) {
            & docker exec $container healthcheck.sh --connect --innodb_initialized 2>$null | Out-Null
            if ($LASTEXITCODE -eq 0) { $ready = $true; break }
            Start-Sleep -Seconds 1
        }
        $ErrorActionPreference = 'Stop'
        if (!$ready) { throw 'MariaDB QA did not become ready' }

        $schemas = @(1..15 | ForEach-Object { "beautyshop_demo_setup_v$_" })
        $schemas += 'beautyshop_demo_setup_v17', 'beautyshop_demo_setup_unmanaged', 'beautyshop_demo_setup_drift',
            'refund_fresh', 'refund_upgrade', 'core01_qa_01'
        $sql = ($schemas | ForEach-Object { "CREATE DATABASE $_ CHARACTER SET utf8mb4;" }) -join ' '
        $sql | & docker exec -i $container sh -c 'MYSQL_PWD=$MARIADB_ROOT_PASSWORD mariadb --user=root'
        if ($LASTEXITCODE -ne 0) { throw 'Could not create MariaDB QA schemas' }
        & docker exec $container mariadb --version | Set-Content -Encoding UTF8 "$PSScriptRoot/mariadb.txt"

        $binding = & docker port $container 3306/tcp
        if ($binding -notmatch '^127\.0\.0\.1:(\d+)$') { throw 'Expected a loopback-only MariaDB port' }
        $baseUrl = "jdbc:mariadb://127.0.0.1:$($Matches[1])"
        $env:DB_URL = "$baseUrl/account_app"
        $env:DB_USER = 'root'
        $env:DB_PASSWORD = $env:MARIADB_ROOT_PASSWORD
        $env:P01_MARIADB_TEST = 'true'
        $env:SPRING_PROFILES_ACTIVE = 'dev,qa'
        $env:REFUND_MIGRATION_FIXTURE = 'true'
        $env:REFUND_FRESH_URL = "$baseUrl/refund_fresh"
        $env:REFUND_UPGRADE_URL = "$baseUrl/refund_upgrade"
        $env:CORE01_FRESH_URL = "$baseUrl/core01_qa_01"
        $env:LOCAL_BOOTSTRAP_MIGRATION_FIXTURE = 'true'
        $env:MONGODB_TEST_URI = 'mongodb://127.0.0.1:1/voucher_01_qa?serverSelectionTimeoutMS=300&connectTimeoutMS=300'

        $ErrorActionPreference = 'Continue'
        $tests = 'PhieuGiamGia_MariaDb_Test,DonHangCOD_MariaDb_Test,MaNghiepVu_MariaDb_Test,' +
            'HoanTienMigration_MariaDb_Test,KhuyenMaiEmail_MariaDb_Test'
        $summary = 'Tests run: \d+|BUILD (SUCCESS|FAILURE)|Successfully applied .* version v18'
        & mvn.cmd -o -B -ntp "-Dmaven.repo.local=$mavenRepo" "-Dtest=$tests" test 2>&1 |
            ForEach-Object {
                if ("$_" -match $summary) { "$_" -replace '`upgrade_qa_[a-f0-9]+`','`upgrade_qa`' }
            } | Add-Content -Encoding UTF8 "$PSScriptRoot/mariadb.txt"
        if ($LASTEXITCODE -ne 0) { throw 'MariaDB test failed. See target/surefire-reports' }

        $env:DB_URL = "$baseUrl/beautyshop_demo_setup"
        & mvn.cmd -o -B -ntp "-Dmaven.repo.local=$mavenRepo" '-Dtest=LocalDatabaseMigration_MariaDb_Test' test 2>&1 |
            ForEach-Object { if ("$_" -match 'Tests run: \d+|BUILD (SUCCESS|FAILURE)') { "$_" } } |
            Set-Content -Encoding UTF8 "$PSScriptRoot/migration.txt"
        if ($LASTEXITCODE -ne 0) { throw 'Migration test failed. See target/surefire-reports' }
    } finally {
        & docker stop $container | Out-Null
    }
} finally {
    Remove-Item Env:MARIADB_ROOT_PASSWORD, Env:DB_PASSWORD -ErrorAction SilentlyContinue
    Pop-Location
}
