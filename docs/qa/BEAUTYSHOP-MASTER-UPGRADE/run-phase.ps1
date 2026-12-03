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
$env:MAVEN_OPTS = '-Xmx512m'
@("schema=$Schema","MariaDB=127.0.0.1:$Port",'AI=MOCK/OFF; live key not passed',"tests=$Tests",("started_utc="+[DateTimeOffset]::UtcNow.ToString('o'))) | Set-Content -Encoding UTF8 (Join-Path $qa "$Phase-environment.txt")
$ErrorActionPreference = 'Continue'
& mvn -B -ntp '-DargLine=-Xmx768m' '-Dspring.test.context.cache.maxSize=3' "-Dtest=$Tests" test *> (Join-Path $qa "$Phase-test.log")
$result = $LASTEXITCODE
$log = Join-Path $qa "$Phase-test.log"
# Do not retain request headers or credentials from failed MockMvc diagnostics.
$safe = [IO.File]::ReadAllLines($log) | Where-Object { $_ -notmatch '(?i)generated security password|password[=:]|token[=:]|authorization:|cookie:|Set-Cookie|mat_khau_bam|IDENTIFIED BY' }
[IO.File]::WriteAllLines($log, $safe, [Text.UTF8Encoding]::new($false))
& python (Join-Path $qa 'test-inventory.py') $Phase
Select-String -Path $log -Pattern '^\[(INFO|WARNING|ERROR)\] Tests run:|BUILD SUCCESS|BUILD FAILURE' | Select-Object -Last 6 | ForEach-Object { $_.Line }
exit $result
