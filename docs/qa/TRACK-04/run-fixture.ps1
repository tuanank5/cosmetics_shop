param(
    [Parameter(Mandatory)] [string]$MariaBin,
    [Parameter(Mandatory)] [string]$Mongo,
    [string]$Chrome,
    [string]$Maven = 'mvn.cmd',
    [string]$MavenRepository = (Join-Path $env:USERPROFILE '.m2/repository'),
    [string]$Suites = 'Analytics_MariaDb_Test,DonHangCOD_MariaDb_Test,ThongKe_MariaDb_Test,SauMua_MongoDanhGia_Test,CuaHang_MariaDb_Test,OAuth2Callback_MariaDb_Test,TuVanFaq_MariaDb_Test',
    [switch]$Integration
)

$ErrorActionPreference = 'Stop'
$root = git rev-parse --show-toplevel
if ($LASTEXITCODE) { throw 'Cannot resolve the repository root.' }
Set-Location -LiteralPath $root
$scratch = Join-Path $root ('target/track04-' + [guid]::NewGuid().ToString('N'))
$null = New-Item -ItemType Directory -Path $scratch
$java = Join-Path $env:JAVA_HOME 'bin/java.exe'

function New-Port {
    $socket = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
    $socket.Start()
    try { $socket.LocalEndpoint.Port } finally { $socket.Stop() }
}

function Wait-Port($Process, $Port) {
    $deadline = [DateTime]::UtcNow.AddMinutes(4)
    while (!$Process.HasExited -and [DateTime]::UtcNow -lt $deadline) {
        try {
            $probe = [Net.Sockets.TcpClient]::new('127.0.0.1', $Port)
            $probe.Dispose()
            return
        } catch { Start-Sleep -Milliseconds 250 }
    }
    throw "Fixture service did not open port $Port."
}

$dbPort = New-Port
$mongoPort = New-Port
$webPort = New-Port
$site = "http://127.0.0.1:$webPort"
$secret = [guid]::NewGuid().ToString('N')
$dbDirectory = Join-Path $scratch 'db'
$null = New-Item -ItemType Directory -Path "$scratch/mongo"
& (Join-Path $MariaBin 'mariadb-install-db.exe') "--datadir=$dbDirectory" "--password=$secret" "--port=$dbPort" --silent | Out-Null
if ($LASTEXITCODE) { throw 'Cannot initialize the isolated MariaDB fixture.' }

$db = $mongoProcess = $app = $null
try {
    $db = Start-Process (Join-Path $MariaBin 'mariadbd.exe') -PassThru -WindowStyle Hidden -ArgumentList @(
        ('--defaults-file="' + (Join-Path $dbDirectory 'my.ini') + '"'), '--bind-address=127.0.0.1',
        '--innodb-flush-log-at-trx-commit=2', '--console'
    ) -RedirectStandardOutput "$scratch/db.log" -RedirectStandardError "$scratch/db-error.log"
    $mongoProcess = Start-Process $Mongo -PassThru -WindowStyle Hidden -ArgumentList @(
        '--dbpath', ('"' + "$scratch/mongo" + '"'), '--bind_ip', '127.0.0.1', '--port', $mongoPort
    ) -RedirectStandardOutput "$scratch/mongo.log" -RedirectStandardError "$scratch/mongo-error.log"
    Wait-Port $db $dbPort
    Wait-Port $mongoProcess $mongoPort

    $env:MYSQL_PWD = $secret
    $sql = @('--skip-ssl', '--protocol=tcp', '--host=127.0.0.1', "--port=$dbPort", '--user=root')
    $mysql = Join-Path $MariaBin 'mariadb.exe'
    & $mysql @sql --execute='CREATE DATABASE track_04_qa CHARACTER SET utf8mb4;'
    if ($LASTEXITCODE) { throw 'Cannot create fixture schema.' }
    $env:DB_URL = "jdbc:mariadb://127.0.0.1:$dbPort/track_04_qa"
    $env:DB_USER = 'root'
    $env:DB_PASSWORD = $secret
    $env:MONGODB_URI = "mongodb://127.0.0.1:$mongoPort/track_04_qa"
    $env:MONGODB_TEST_URI = "mongodb://127.0.0.1:$mongoPort/beautyshop_test_mongo"
    $env:AUTH_PUBLIC_URL = $site
    $env:REDIS_PORT = '1'
    $env:MAIL_HOST = '127.0.0.1'
    $env:MAIL_PORT = '1'
    $env:APP_UPLOADS_SKU_DIR = "$scratch/uploads"

    if ($Integration) {
        $env:P01_MARIADB_TEST = 'true'
        $env:P23_MONGO_TEST = 'true'
        & $Maven -B "-Dmaven.repo.local=$MavenRepository" "-Dtest=$Suites" test
        exit $LASTEXITCODE
    }

    if (!$Chrome) { throw 'Pass the Chrome executable path for UI smoke tests.' }
    $app = Start-Process $java -PassThru -WindowStyle Hidden -ArgumentList @(
        '-Xmx512m', '-jar', 'target/beautyshop-0.0.1-SNAPSHOT.jar', '--spring.profiles.active=dev',
        '--server.address=127.0.0.1', "--server.port=$webPort", '--app.ai.enabled=false', '--app.payment.momo.enabled=false'
    ) -RedirectStandardOutput "$scratch/app.log" -RedirectStandardError "$scratch/app-error.log"
    Wait-Port $app $webPort

    $env:TRACK04_FIXTURE_ADMIN = ([guid]::NewGuid().ToString('N') + '@example.invalid')
    $env:TRACK04_FIXTURE_PASS = [guid]::NewGuid().ToString('N')
    @'
import org.springframework.security.crypto.bcrypt.BCrypt;
class FixtureHash {
    public static void main(String[] args) {
        System.out.println(BCrypt.hashpw(System.getenv("TRACK04_FIXTURE_PASS"), BCrypt.gensalt()));
    }
}
'@ | Set-Content -Encoding ascii "$scratch/FixtureHash.java"
    $crypto = Get-ChildItem (Join-Path $MavenRepository 'org/springframework/security/spring-security-crypto') `
        -Filter 'spring-security-crypto-*.jar' -Recurse | Where-Object Name -NotMatch '-(sources|javadoc)\.jar$' | Select-Object -First 1
    if (!$crypto) { throw 'Missing BCrypt in Maven cache.' }
    $hash = & $java -cp $crypto.FullName "$scratch/FixtureHash.java"
    if ($LASTEXITCODE) { throw 'Could not generate a fixture password.' }
    @"
INSERT INTO nguoi_dung (email, mat_khau_bam, ho_ten, vai_tro) VALUES ('$env:TRACK04_FIXTURE_ADMIN', '$hash', 'Fixture Admin', 'ADMIN');
INSERT INTO danh_muc (ten_danh_muc, duong_dan) VALUES ('Fixture', 'fixture');
INSERT INTO thuong_hieu (ten_thuong_hieu, duong_dan) VALUES ('Fixture', 'fixture');
INSERT INTO san_pham (ma_danh_muc, ma_thuong_hieu, ten_san_pham, duong_dan) VALUES (1, 1, 'Serum fixture', 'serum-fixture');
INSERT INTO bien_the_san_pham (ma_san_pham, sku, ten_bien_the, gia_ban, so_luong_trong_kho) VALUES (1, 'TRACK-QA-SKU', '30 ml', 100000, 10);
"@ | & $mysql @sql track_04_qa
    if ($LASTEXITCODE) { throw 'Could not seed fixture records.' }
    & node docs/qa/TRACK-04/browser-check.mjs $site $scratch $Chrome
    exit $LASTEXITCODE
} finally {
    foreach ($process in @($app, $mongoProcess, $db)) {
        if ($process -and !$process.HasExited) { Stop-Process -Id $process.Id }
    }
    Remove-Item Env:DB_PASSWORD, Env:MYSQL_PWD, Env:TRACK04_FIXTURE_ADMIN, Env:TRACK04_FIXTURE_PASS -ErrorAction SilentlyContinue
}
