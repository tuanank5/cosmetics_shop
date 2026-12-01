param([Parameter(Mandatory)][string]$MavenRepo, [string]$Playwright)

$ErrorActionPreference = 'Stop'
$checkout = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
$repo = (Resolve-Path $MavenRepo).Path
if ($Playwright) { $env:PRODUCT_IMAGE_PLAYWRIGHT = (Resolve-Path $Playwright).Path }
$container = 'beautyshop-product-image-' + [Guid]::NewGuid().ToString('N')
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
        'CREATE DATABASE beautyshop_demo_setup_v18 CHARACTER SET utf8mb4;' |
            & docker exec -i $container sh -c 'MYSQL_PWD=$MARIADB_ROOT_PASSWORD mariadb --user=root'
        if ($LASTEXITCODE -ne 0) { throw 'Could not create schema for the V18 upgrade' }
        & docker exec $container mariadb --version | Set-Content -Encoding UTF8 "$PSScriptRoot/mariadb.txt"
        $binding = & docker port $container 3306/tcp
        if ($binding -notmatch '^127\.0\.0\.1:(\d+)$') { throw 'Expected a loopback-only MariaDB port' }
        $env:DB_URL = "jdbc:mariadb://127.0.0.1:$($Matches[1])/beautyshop_demo_setup"
        $env:DB_USER = 'root'
        $env:DB_PASSWORD = $env:MARIADB_ROOT_PASSWORD
        $env:P01_MARIADB_TEST = 'true'
        $env:LOCAL_BOOTSTRAP_MIGRATION_FIXTURE = 'true'
        $env:PRODUCT_IMAGE_MIGRATION_FIXTURE = 'true'
        $env:MONGODB_TEST_URI = 'mongodb://127.0.0.1:1/product_image_qa?serverSelectionTimeoutMS=300&connectTimeoutMS=300'
        $tests = 'AnhDaiDienSanPham_MariaDb_Test,BienTheSanPham_MariaDb_Test,DanhMucSanPhamThuongHieu_MariaDb_Test,' +
            'CuaHang_MariaDb_Test,LocalDatabaseMigration_MariaDb_Test#nangCapV18GiuDuongDanAnhBienThe'
        $ErrorActionPreference = 'Continue'
        & mvn.cmd -o -B -ntp "-Dmaven.repo.local=$repo" "-Dtest=$tests" test 2>&1 |
            ForEach-Object {
                if ("$_" -match 'Tests run: \d+|BUILD (SUCCESS|FAILURE)|Successfully applied .* version v19|browser QA failed at') { "$_" }
            } | Add-Content -Encoding UTF8 "$PSScriptRoot/mariadb.txt"
        if ($LASTEXITCODE -ne 0) { throw 'MariaDB test failed. See target/surefire-reports' }
    } finally {
        & docker stop $container | Out-Null
    }
} finally {
    Remove-Item Env:MARIADB_ROOT_PASSWORD, Env:DB_PASSWORD -ErrorAction SilentlyContinue
    Pop-Location
}
