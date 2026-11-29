param(
    [Parameter(Mandatory)][string]$Checkout,
    [Parameter(Mandatory)][string]$MavenRepo,
    [ValidatePattern('^[0-9a-f]{40}$')][string]$Revision = '3ea897b4fe9905d4007d0ead38278f38e8bf806b',
    [ValidatePattern('^[A-Za-z0-9-]+$')][string]$EvidenceTag,
    [switch]$FocusedOnly
)
$ErrorActionPreference = 'Stop'
$qa = $PSScriptRoot
$repo = (Resolve-Path $MavenRepo).Path
Set-Location (Resolve-Path $Checkout)
if ((git rev-parse HEAD) -ne $Revision -or (git status --porcelain --untracked-files=no)) {
    throw 'Expected clean candidate sources'
}
if ($EvidenceTag) {
    $qa = (New-Item -ItemType Directory (Join-Path $qa $EvidenceTag)).FullName
} elseif ($Revision -ne '3ea897b4fe9905d4007d0ead38278f38e8bf806b') {
    throw 'Select a new evidence directory for this revision'
}
$scratch = (New-Item -Type Directory -Path ('target/base-db-' + [guid]::NewGuid().ToString('N'))).FullName
$maria = 'C:/Program Files/MariaDB 12.2/bin'
$env:DATA_01_MONGOD = (Get-Command mongod.exe).Source
$dbPort = 33432
$mongoPort = 28132
if ($FocusedOnly) {
    $dbPort = 33433
    $mongoPort = 28133
}
foreach ($port in @($dbPort,$mongoPort)) {
    $probe = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback,$port)
    $probe.Start()
    $probe.Stop()
}
$env:DB_USER = 'root'
$env:DB_PASSWORD = [guid]::NewGuid().ToString('N')
$env:MYSQL_PWD = $env:DB_PASSWORD
$env:MONGODB_URI = "mongodb://127.0.0.1:$mongoPort/beautyshop_test_mongo"
$env:MONGODB_TEST_URI = $env:MONGODB_URI
$baseUrl = "jdbc:mariadb://127.0.0.1:$dbPort"
$env:REDIS_PORT = '1'
$env:MAIL_PORT = '1'
$env:MAIL_HOST = '127.0.0.1'
$env:APP_UPLOADS_SKU_DIR = "$scratch/uploads"
$env:AUTH_PUBLIC_URL = 'http://127.0.0.1:18132'
$sql = @('--skip-ssl','--protocol=tcp','--host=127.0.0.1',"--port=$dbPort",'--user=root')
function Run-Suite([string]$name, [string[]]$options) {
    $ErrorActionPreference = 'Continue' # Windows PowerShell wraps Maven stderr warnings as NativeCommandError.
    & mvn.cmd -o -B -ntp "-Dmaven.repo.local=$repo" @options test 2>&1 |
        ForEach-Object { if ("$_" -match 'Tests run: \d+, Failures: \d+, Errors: \d+, Skipped: \d+|BUILD (SUCCESS|FAILURE)|Successfully applied \d+ migrations? to schema|^\[DTO-01\]|^\[ERROR\] (Failed to execute|dependency:)') { "$_" } } |
        Set-Content -Encoding UTF8 "$qa/$name.txt"
    if ($LASTEXITCODE) { $script:failed = $true }
}
function Wait-Fixture($process,$port) {
    for ($i = 0; $i -lt 80 -and !$process.HasExited; $i++) {
        try {
            $client = [Net.Sockets.TcpClient]::new('127.0.0.1',$port)
            $client.Dispose()
            return
        } catch { Start-Sleep -Milliseconds 250 }
    }
    throw "Fixture failed to listen on $port"
}
& "$maria/mariadb-install-db.exe" "--datadir=$scratch/db" "--password=$env:DB_PASSWORD" "--port=$dbPort" --silent | Out-Null
if ($LASTEXITCODE) { throw 'MariaDB initialization failed' }
try {
    $db = Start-Process "$maria/mariadbd.exe" -WindowStyle Hidden -PassThru -ArgumentList @(
        ('--defaults-file="' + "$scratch/db/my.ini" + '"'),'--bind-address=127.0.0.1')
    Wait-Fixture $db $dbPort
    $null = New-Item -Type Directory "$scratch/mongo"
    $mongo = Start-Process $env:DATA_01_MONGOD -WindowStyle Hidden -PassThru -ArgumentList @(
        '--dbpath',('"' + "$scratch/mongo" + '"'),'--bind_ip','127.0.0.1','--port',$mongoPort,'--quiet')
    Wait-Fixture $mongo $mongoPort
    $schemas = @('auth_02_test','auth_02_v5','auth_02_v6','beautyshop_demo_setup','beautyshop_demo_base')
    $schemas += (1..6 | ForEach-Object { "beautyshop_demo_setup_v$_" })
    $schemas += @('beautyshop_demo_setup_unmanaged','beautyshop_demo_setup_drift')
    foreach ($schema in $schemas) {
        & "$maria/mariadb.exe" @sql "--execute=CREATE DATABASE $schema CHARACTER SET utf8mb4"
        if ($LASTEXITCODE) { throw 'Cannot create empty fixture' }
    }
    $env:DB_URL = "$baseUrl/auth_02_test"
    $env:P01_MARIADB_TEST = $env:P23_MONGO_TEST = $env:AUTH_02_MIGRATION_FIXTURE = 'true'
    if ($FocusedOnly) {
        Run-Suite 'focused' @('-Dtest=DanhMucSanPhamThuongHieu_MariaDb_Test,DocView_MariaDb_Test,ThongKe_MariaDb_Test')
        if ($failed) { exit 1 }
        return
    }
    Run-Suite 'integration' @('-Ddata01.backup=true')
    if ($failed) {
        foreach ($suite in @('DanhMucSanPhamThuongHieu_MariaDb_Test','DocView_MariaDb_Test','ThongKe_MariaDb_Test')) {
            $schema = 'base_' + $suite.Split('_')[0].ToLowerInvariant()
            & "$maria/mariadb.exe" @sql "--execute=CREATE DATABASE $schema CHARACTER SET utf8mb4"
            if ($LASTEXITCODE) { throw 'Cannot isolate retest schema' }
            $env:DB_URL = "$baseUrl/$schema"
            Run-Suite "retest-$suite" @("-Dtest=$suite")
        }
    }
    Remove-Item Env:P01_MARIADB_TEST,Env:P23_MONGO_TEST,Env:AUTH_02_MIGRATION_FIXTURE
    $env:LOCAL_BOOTSTRAP_MIGRATION_FIXTURE = 'true'
    $env:DB_URL = "$baseUrl/beautyshop_demo_setup"
    Run-Suite 'legacy' @('-Dtest=LocalDatabaseMigration_MariaDb_Test')
    Remove-Item Env:LOCAL_BOOTSTRAP_MIGRATION_FIXTURE
    $env:ARCH_01_BSON_PHASE = 'new-roundtrip'
    $env:MONGODB_TEST_URI = "mongodb://127.0.0.1:$mongoPort/arch_01_copy"
    & mongoimport.exe "--uri=$env:MONGODB_TEST_URI" --collection=danh_gia --file=docs/qa/ARCH-01/legacy-fixture.jsonl --quiet
    if ($LASTEXITCODE) { throw 'BSON import failed' }
    Run-Suite 'bson' @('-Dtest=ReviewBsonCompatibilityTest',"-Dspring.data.mongodb.uri=$env:MONGODB_TEST_URI")
    Remove-Item Env:ARCH_01_BSON_PHASE
    $env:DB_URL = "$baseUrl/beautyshop_demo_base"
    $env:MONGODB_URI = $env:MONGODB_TEST_URI = "mongodb://127.0.0.1:$mongoPort/beautyshop_demo_base"
    $web = Start-Process "$env:JAVA_HOME/bin/java.exe" -WindowStyle Hidden -PassThru -ArgumentList @(
        '-jar','target/beautyshop-0.0.1-SNAPSHOT.jar','--spring.profiles.active=dev','--server.port=18132','--server.address=127.0.0.1')
    Wait-Fixture $web 18132
    $ready = Invoke-WebRequest -UseBasicParsing 'http://127.0.0.1:18132/login' -TimeoutSec 30
    if ($ready.StatusCode -ne 200) { throw 'JAR failed readiness' }
    & ./scripts/seed-demo.ps1 -Database beautyshop_demo_base -User root -Port $dbPort -Client "$maria/mariadb.exe" -WithOrders | Out-Null
    $env:P21_DEMO_REPORT = 'true'
    Run-Suite 'p21' @('-Dtest=GoiYPhoBienDemoReport_Test')
} finally {
    foreach ($process in @($web,$mongo,$db)) {
        if ($process -and !$process.HasExited) { Stop-Process -Id $process.Id }
    }
}
if ($failed) { exit 1 }
