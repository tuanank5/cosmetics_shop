param(
    [Parameter(Mandatory)] [string]$MariaBin,
    [string]$Maven = 'mvn.cmd',
    [string]$MavenRepository = (Join-Path $env:USERPROFILE '.m2/repository'),
    [string]$Chrome,
    [string]$Mongo,
    [switch]$Integration
)

$ErrorActionPreference = 'Stop'
$root = git rev-parse --show-toplevel
if ($LASTEXITCODE) { throw 'Cannot resolve the Git repository root.' }
Set-Location -LiteralPath $root
$scratch = Join-Path $root ('target/wish03-' + [guid]::NewGuid().ToString('N'))
$null = New-Item -ItemType Directory -Path $scratch
$java = Join-Path $env:JAVA_HOME 'bin/java.exe'

function New-FixturePort {
    $listener = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
    $listener.Start()
    try { $listener.LocalEndpoint.Port } finally { $listener.Stop() }
}

function Wait-FixturePort($Process, $Port) {
    for ($i = 0; $i -lt 750 -and !$Process.HasExited; $i++) {
        try {
            $probe = [Net.Sockets.TcpClient]::new('127.0.0.1', $Port)
            $probe.Dispose()
            return
        } catch { Start-Sleep -Milliseconds 200 }
    }
    throw "Fixture service did not open port $Port."
}

$dbPort = New-FixturePort
$webPort = New-FixturePort
$mongoPort = New-FixturePort
$site = "http://127.0.0.1:$webPort"
$dbSecret = [guid]::NewGuid().ToString('N')
$dbData = Join-Path $scratch 'db'
& (Join-Path $MariaBin 'mariadb-install-db.exe') "--datadir=$dbData" "--password=$dbSecret" "--port=$dbPort" --silent | Out-Null
if ($LASTEXITCODE) { throw 'Could not initialize the MariaDB fixture.' }

$db = $mongoProcess = $web = $null
try {
    $db = Start-Process (Join-Path $MariaBin 'mariadbd.exe') -WindowStyle Hidden -PassThru -ArgumentList @(
        ('--defaults-file="' + (Join-Path $dbData 'my.ini') + '"'), '--bind-address=127.0.0.1', '--console'
    ) -RedirectStandardOutput "$scratch/db.log" -RedirectStandardError "$scratch/db-error.log"
    Wait-FixturePort $db $dbPort

    if ($Mongo) {
        $mongoData = New-Item -ItemType Directory -Path "$scratch/mongo"
        $mongoProcess = Start-Process $Mongo -WindowStyle Hidden -PassThru -ArgumentList @(
            '--dbpath', ('"' + $mongoData.FullName + '"'), '--bind_ip', '127.0.0.1', '--port', $mongoPort
        ) -RedirectStandardOutput "$scratch/mongo.log" -RedirectStandardError "$scratch/mongo-error.log"
        Wait-FixturePort $mongoProcess $mongoPort
    }

    $env:MYSQL_PWD = $dbSecret
    $sql = @('--skip-ssl', '--protocol=tcp', '--host=127.0.0.1', "--port=$dbPort", '--user=root')
    $mysql = Join-Path $MariaBin 'mariadb.exe'
    & $mysql @sql --execute='CREATE DATABASE wish_03_qa CHARACTER SET utf8mb4;'
    if ($LASTEXITCODE) { throw 'Could not create the MariaDB fixture schema.' }
    $env:DB_URL = "jdbc:mariadb://127.0.0.1:$dbPort/wish_03_qa"
    $env:DB_USER = 'root'
    $env:DB_PASSWORD = $dbSecret
    $env:MONGODB_URI = "mongodb://127.0.0.1:$mongoPort/wish_03_qa?serverSelectionTimeoutMS=500"
    $env:MONGODB_TEST_URI = "mongodb://127.0.0.1:$mongoPort/beautyshop_test_mongo?serverSelectionTimeoutMS=500"
    $env:REDIS_PORT = '1'
    $env:MAIL_HOST = '127.0.0.1'
    $env:MAIL_PORT = '1'
    $env:AUTH_PUBLIC_URL = $site
    $env:APP_UPLOADS_SKU_DIR = "$scratch/uploads"

    if ($Integration) {
        $env:P01_MARIADB_TEST = 'true'
        $suites = @('WishlistBadge_MariaDb_Test', 'OAuth2Callback_MariaDb_Test', 'DanhMucSanPhamThuongHieu_MariaDb_Test',
            'ThongBaoKhuyenMai_MariaDb_Test', 'DonHangCOD_MariaDb_Test', 'TuVanFaq_MariaDb_Test', 'TuVanRag_MariaDb_Test')
        if ($Mongo) {
            $env:P23_MONGO_TEST = 'true'
            $suites += 'SauMua_MongoDanhGia_Test'
        }
        & $Maven -B "-Dmaven.repo.local=$MavenRepository" "-Dtest=$($suites -join ',')" test
        exit $LASTEXITCODE
    }

    if (!$Chrome) { throw 'Pass the Chrome executable path for UI smoke tests.' }
    $web = Start-Process $java -WindowStyle Hidden -PassThru -ArgumentList @(
        '-Xmx512m', '-jar', 'target/beautyshop-0.0.1-SNAPSHOT.jar', "--server.port=$webPort",
        '--server.address=127.0.0.1', '--spring.profiles.active=dev',
        '--app.ai.enabled=false', '--app.payment.momo.enabled=false'
    ) -RedirectStandardOutput "$scratch/web.log" -RedirectStandardError "$scratch/web-error.log"
    Wait-FixturePort $web $webPort

    $identity = [guid]::NewGuid().ToString('N')
    $env:WISH03_FIXTURE_A = "${identity}-a@example.invalid"
    $env:WISH03_FIXTURE_B = "${identity}-b@example.invalid"
    $env:WISH03_FIXTURE_PASS = [guid]::NewGuid().ToString('N')
    @'
import org.springframework.security.crypto.bcrypt.BCrypt;
class FixtureHash {
    public static void main(String[] args) {
        System.out.println(BCrypt.hashpw(System.getenv("WISH03_FIXTURE_PASS"), BCrypt.gensalt()));
    }
}
'@ | Set-Content -Encoding ascii "$scratch/FixtureHash.java"
    $crypto = Get-ChildItem (Join-Path $MavenRepository 'org/springframework/security/spring-security-crypto') `
        -Filter 'spring-security-crypto-*.jar' -Recurse | Where-Object Name -NotMatch '-(sources|javadoc)\.jar$' | Select-Object -First 1
    if (!$crypto) { throw 'Could not find BCrypt in the Maven cache.' }
    $hash = & $java -cp $crypto.FullName "$scratch/FixtureHash.java"
    if ($LASTEXITCODE) { throw 'Could not generate the temporary fixture password.' }
    @"
INSERT INTO nguoi_dung (email, mat_khau_bam, ho_ten, vai_tro) VALUES
  ('$env:WISH03_FIXTURE_A', '$hash', 'Fixture A', 'CUSTOMER'),
  ('$env:WISH03_FIXTURE_B', '$hash', 'Fixture B', 'CUSTOMER'),
  ('${identity}-admin@example.invalid', '$hash', 'Fixture Admin', 'ADMIN');
INSERT INTO danh_muc (ten_danh_muc, duong_dan) VALUES ('Fixture Category', 'fixture-category');
INSERT INTO thuong_hieu (ten_thuong_hieu, duong_dan) VALUES ('Fixture Brand', 'fixture-brand');
INSERT INTO san_pham (ma_danh_muc, ma_thuong_hieu, ten_san_pham, duong_dan) VALUES
  (1, 1, 'Fixture Serum', 'fixture-serum'), (1, 1, 'Fixture Cream', 'fixture-cream');
INSERT INTO bien_the_san_pham (ma_san_pham, sku, ten_bien_the, gia_ban, so_luong_trong_kho) VALUES
  (1, 'QA-1', '30 ml', 100000, 10), (1, 'QA-2', '50 ml', 150000, 10), (2, 'QA-3', '30 ml', 120000, 10);
INSERT INTO gio_hang (ma_nguoi_dung) VALUES (1);
INSERT INTO chi_tiet_gio_hang (ma_gio_hang, ma_bien_the, so_luong) VALUES (1, 1, 3);
INSERT INTO chien_dich_thong_bao (ma_chien_dich, ma_admin, tieu_de, noi_dung, duong_dan, kieu_nguoi_nhan,
  ngay_tao, ngay_gui, so_nguoi_nhan, correlation_gui)
  VALUES ('10000000-0000-0000-0000-000000000000', 3, 'QA', 'QA', '/products', 'SELECTED',
    UTC_TIMESTAMP(6), UTC_TIMESTAMP(6), 1, '20000000-0000-0000-0000-000000000000');
INSERT INTO thong_bao_nguoi_dung (ma_chien_dich, ma_nguoi_dung) VALUES ('10000000-0000-0000-0000-000000000000', 1);
"@ | & $mysql @sql wish_03_qa
    if ($LASTEXITCODE) { throw 'Could not seed the browser fixture.' }
    & node docs/qa/WISH-03/browser-check.mjs $site $scratch $Chrome
    exit $LASTEXITCODE
} finally {
    foreach ($process in @($web, $mongoProcess, $db)) {
        if ($process -and !$process.HasExited) { Stop-Process -Id $process.Id }
    }
    Remove-Item Env:MYSQL_PWD, Env:DB_PASSWORD, Env:WISH03_FIXTURE_A, Env:WISH03_FIXTURE_B, Env:WISH03_FIXTURE_PASS `
        -ErrorAction SilentlyContinue
}
