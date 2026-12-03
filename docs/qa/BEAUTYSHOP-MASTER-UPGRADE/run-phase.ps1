param(
    [Parameter(Mandatory=$true)][string]$Phase,
    [Parameter(Mandatory=$true)][string]$Tests,
    [string]$Schema = ('qa_master_' + (Get-Date -Format 'yyyyMMdd_HHmmss')),
    [int]$Port = 3306
)
$ErrorActionPreference = 'Stop'
$repo = (& git rev-parse --show-toplevel).Trim()
if ((Resolve-Path .).Path -ne (Resolve-Path $repo).Path) { throw 'Run from repository root.' }
if ($Schema -cnotmatch '^qa_(master|data_ai02)_[a-z0-9_]+$') { throw 'QA schema required.' }
$qa = Join-Path $repo 'docs/qa/BEAUTYSHOP-MASTER-UPGRADE'
$env:JAVA_HOME = Split-Path (Split-Path (Get-Command java).Source)
# Only caller-supplied QA credentials; never import demo environment settings.
$env:DB_USER = if ($env:QA_DB_USER) { $env:QA_DB_USER } elseif ($env:DB_USER) { $env:DB_USER } else { 'root' }
$env:DB_PASSWORD = if ($env:QA_DB_PASSWORD) { $env:QA_DB_PASSWORD } elseif ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { '' }
$env:MYSQL_PWD = $env:DB_PASSWORD
$maria = 'C:/Program Files/MariaDB 12.2/bin/mariadb.exe'
$collation = & $maria --no-defaults --skip-ssl --protocol=tcp --host=127.0.0.1 "--port=$Port" "--user=$env:DB_USER" --batch --skip-column-names --execute="SELECT COLLATION(CONVERT('' USING utf8mb4))"
if ($LASTEXITCODE -or $collation -cnotmatch '^utf8mb4_[a-z0-9_]+$') { throw 'Cannot determine server collation.' }
& $maria --no-defaults --skip-ssl --protocol=tcp --host=127.0.0.1 "--port=$Port" "--user=$env:DB_USER" --batch --execute="CREATE DATABASE $Schema CHARACTER SET utf8mb4 COLLATE $collation"
if ($LASTEXITCODE) { throw 'Cannot create fresh QA schema; existing schemas are never overwritten.' }
$env:DB_URL = "jdbc:mariadb://127.0.0.1:${Port}/$Schema"
$env:P01_MARIADB_TEST = 'true'
$env:AI_ENABLED = 'false'
$env:OPENAI_API_KEY = ''
$env:ACCOUNT_MAIL_ENABLED = 'false'
$env:NOTIFY_SENDING_ENABLED = 'false'
$env:APP_PROMO_EMAIL_ENABLED = 'false'
$env:MAIL_HOST = '127.0.0.1'
$env:MAIL_PORT = '1'
$env:REDIS_PORT = '1'
$env:MONGODB_TEST_URI = "mongodb://127.0.0.1:27017/${Schema}?serverSelectionTimeoutMS=500&connectTimeoutMS=500"
$env:MONGODB_URI = $env:MONGODB_TEST_URI
$env:APP_UPLOADS_SKU_DIR = Join-Path $qa "$Phase-uploads"
$javaTmp=Join-Path $qa 'runtime/java-tmp'
New-Item -ItemType Directory -Force -Path $javaTmp | Out-Null
$argLine='-Xmx768m -Djava.io.tmpdir=docs/qa/BEAUTYSHOP-MASTER-UPGRADE/runtime/java-tmp'
if($Tests.Contains('ThuTaiKhoan_MariaDb_Test')){$env:ACCOUNT_OUTBOX_DB_URL=$env:DB_URL}
$env:MAVEN_OPTS = '-Xmx512m'
@("schema=$Schema","MariaDB=127.0.0.1:$Port",'AI=MOCK/OFF; live key not passed',"tests=$Tests",("started_utc="+[DateTimeOffset]::UtcNow.ToString('o'))) | Set-Content -Encoding UTF8 (Join-Path $qa "$Phase-environment.txt")
$ErrorActionPreference = 'Continue'
& mvn -B -ntp "-DargLine=$argLine" '-Dspring.test.context.cache.maxSize=3' "-Dtest=$Tests" test *> (Join-Path $qa "$Phase-test.log")
$result = $LASTEXITCODE
if ($env:MASTER_QUERY_PLANS -eq 'true' -and $result -eq 0) {
    $sql=@'
EXPLAIN SELECT trang_thai,ma_van_don,don_vi_van_chuyen,ghi_chu,thoi_diem
FROM lich_su_van_chuyen WHERE ma_don_hang=1 ORDER BY ma_moc DESC;
EXPLAIN SELECT ma_admin,bam_payload,so_dong FROM bien_nhan_cap_nhat_sku WHERE ma_bien_nhan='00000000-0000-0000-0000-000000000000';
'@
    & $maria --no-defaults --skip-ssl --protocol=tcp --host=127.0.0.1 "--port=$Port" "--user=$env:DB_USER" "--database=$Schema" --batch "--execute=$sql" | Set-Content -Encoding utf8 (Join-Path $qa "$Phase-explain.tsv")
    if($LASTEXITCODE){$result=1}
}
$log = Join-Path $qa "$Phase-test.log"
# Do not retain request headers or credentials from failed MockMvc diagnostics.
$safe = [IO.File]::ReadAllLines($log) | Where-Object { $_ -notmatch '(?i)generated security password|password[=:]|token[=:]|authorization:|cookie:|Set-Cookie|mat_khau_bam|IDENTIFIED BY' }
[IO.File]::WriteAllLines($log, $safe, [Text.UTF8Encoding]::new($false))
& python (Join-Path $qa 'test-inventory.py') $Phase
Select-String -Path $log -Pattern '^\[(INFO|WARNING|ERROR)\] Tests run:|BUILD SUCCESS|BUILD FAILURE' | Select-Object -Last 6 | ForEach-Object { $_.Line }
exit $result
