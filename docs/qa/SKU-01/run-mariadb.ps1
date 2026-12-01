param([Parameter(Mandatory)][string]$MavenRepo)

$ErrorActionPreference = 'Stop'
$checkout = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
$repo = (Resolve-Path $MavenRepo).Path
$container = 'beautyshop-sku-' + [Guid]::NewGuid().ToString('N')
$env:MARIADB_ROOT_PASSWORD = [Guid]::NewGuid().ToString('N')
Push-Location $checkout
try {
    & docker run --rm --detach --name $container --publish '127.0.0.1::3306' `
        --env MARIADB_ROOT_PASSWORD --env MARIADB_DATABASE=beautyshop_demo_setup mariadb:11.4 | Out-Null
    if ($LASTEXITCODE -ne 0) { throw 'Could not start MariaDB QA' }
    try {
        $ErrorActionPreference = 'Continue'
        $ready = $false
        for ($i = 0; $i -lt 45; $i++) {
            & docker exec $container healthcheck.sh --connect --innodb_initialized 2>$null | Out-Null
            if ($LASTEXITCODE -eq 0) { $ready = $true; break }
            Start-Sleep -Seconds 1
        }
        $ErrorActionPreference = 'Stop'
        if (!$ready) { throw 'MariaDB QA did not become ready' }
        'CREATE DATABASE beautyshop_demo_setup_v19_sku CHARACTER SET utf8mb4; CREATE DATABASE core01_qa_01 CHARACTER SET utf8mb4;' |
            & docker exec -i $container sh -c 'MYSQL_PWD=$MARIADB_ROOT_PASSWORD mariadb --user=root'
        if ($LASTEXITCODE -ne 0) { throw 'Could not create migration fixtures' }
        & docker exec $container mariadb --version | Set-Content -Encoding UTF8 "$PSScriptRoot/mariadb.txt"
        $binding = & docker port $container 3306/tcp
        if ($binding -notmatch '^127\.0\.0\.1:(\d+)$') { throw 'Expected a loopback-only MariaDB port' }
        $baseUrl = "jdbc:mariadb://127.0.0.1:$($Matches[1])"
        $env:DB_URL = "$baseUrl/beautyshop_demo_setup"
        $env:DB_USER = 'root'
        $env:DB_PASSWORD = $env:MARIADB_ROOT_PASSWORD
        $env:P01_MARIADB_TEST = 'true'
        $env:LOCAL_BOOTSTRAP_MIGRATION_FIXTURE = 'true'
        $env:SKU_AUTO_CODE_MIGRATION_FIXTURE = 'true'
        $env:CORE01_FRESH_URL = "$baseUrl/core01_qa_01"
        $env:MONGODB_TEST_URI = 'mongodb://127.0.0.1:1/sku_qa?serverSelectionTimeoutMS=300&connectTimeoutMS=300'
        $tests = 'BienTheSanPham_MariaDb_Test,DonHangCOD_MariaDb_Test,CatalogDonHang_MariaDb_Test,' +
            'CuaHang_MariaDb_Test,MaNghiepVu_MariaDb_Test,LocalDatabaseMigration_MariaDb_Test#nangCapV19CapMaSanPhamCuVaGiuSku'
        $ErrorActionPreference = 'Continue'
        & mvn.cmd -o -B -ntp "-Dmaven.repo.local=$repo" "-Dtest=$tests" test 2>&1 |
            ForEach-Object {
                if ("$_" -match 'Tests run: \d+|BUILD (SUCCESS|FAILURE)|Successfully applied .* version v20') { "$_" }
            } | Add-Content -Encoding UTF8 "$PSScriptRoot/mariadb.txt"
        if ($LASTEXITCODE -ne 0) { throw 'MariaDB test failed. See target/surefire-reports' }
    } finally {
        & docker stop $container | Out-Null
    }
} finally {
    Remove-Item Env:MARIADB_ROOT_PASSWORD, Env:DB_PASSWORD -ErrorAction SilentlyContinue
    Pop-Location
}
