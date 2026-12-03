param([string]$Phase='default', [string]$Tests='', [string]$Schema='', [switch]$Isolated, [switch]$Package, [string]$Extra='')
$ErrorActionPreference='Stop'
$repo=(& git rev-parse --show-toplevel).Trim()
if ((Resolve-Path .).Path -ne (Resolve-Path $repo).Path) { throw 'Run from repository root.' }
$qa=Join-Path $repo 'docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01'
New-Item -ItemType Directory -Force "$qa/runtime/java-tmp" | Out-Null
$env:TEMP=Join-Path $qa 'runtime/java-tmp'
$env:TMP=$env:TEMP
$env:JAVA_HOME=Split-Path (Split-Path (Get-Command java).Source)
$env:MAVEN_OPTS='-Xmx512m'
$env:MASTER_QA_TASK='BEAUTYSHOP-FINAL-ACCEPTANCE-01'
$env:AI_ENABLED='false'
$env:OPENAI_API_KEY=''
$env:ACCOUNT_MAIL_ENABLED='false'
$env:NOTIFY_SENDING_ENABLED='false'
$env:APP_PROMO_EMAIL_ENABLED='false'
$env:REDIS_PORT='1'
$env:MAIL_PORT='1'
$env:DB_URL='jdbc:mariadb://127.0.0.1:1/qa_default_offline'
$env:DB_USER='offline'
$env:DB_PASSWORD=''
$env:MONGODB_TEST_URI='mongodb://127.0.0.1:1/qa_default_offline'
$env:MONGODB_URI=$env:MONGODB_TEST_URI
$db=$null
$env:QA_MONGO_PID=$null
try {
    if($Isolated) {
        if(!$Schema){$Schema='qa_master_accept_'+(Get-Date -Format yyyyMMdd_HHmmss)}
        if($Schema -cnotmatch '^qa_(master|data_ai02)_[a-z0-9_]+$'){throw 'QA schema required'}
        $data=Join-Path $qa ('runtime/'+[guid]::NewGuid().ToString('N'))
        New-Item -ItemType Directory $data | Out-Null
        $port=33491
        $probe=[Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback,$port); $probe.Start(); $probe.Stop()
        $secret=[guid]::NewGuid().ToString('N')
        $bin='C:/Program Files/MariaDB 12.2/bin'
        & "$bin/mariadb-install-db.exe" "--datadir=$data" "--password=$secret" "--port=$port" --silent | Out-Null
        if($LASTEXITCODE){throw 'QA init failed'}
        $db=Start-Process "$bin/mariadbd.exe" -WindowStyle Hidden -PassThru -ArgumentList @(
            ('--defaults-file="'+(Join-Path $data 'my.ini')+'"'),'--bind-address=127.0.0.1','--console'
        ) -RedirectStandardOutput "$qa/$Phase-db.log" -RedirectStandardError "$qa/$Phase-db-error.log"
        for($i=0;$i -lt 60;$i++) {try{$tcp=[Net.Sockets.TcpClient]::new('127.0.0.1',$port);$tcp.Dispose();break}catch{Start-Sleep -Milliseconds 300}}
        $env:MYSQL_PWD=$secret
        $env:DB_USER='root';$env:DB_PASSWORD=$secret
        $collation=& "$bin/mariadb.exe" --no-defaults --skip-ssl --protocol=tcp --host=127.0.0.1 "--port=$port" --user=root -N -e "SELECT COLLATION(CONVERT('' USING utf8mb4))"
        if($LASTEXITCODE -or $collation -cnotmatch '^utf8mb4_[a-z0-9_]+$'){throw 'Collation probe failed'}
        & "$bin/mariadb.exe" --no-defaults --skip-ssl --protocol=tcp --host=127.0.0.1 "--port=$port" --user=root -e "CREATE DATABASE $Schema CHARACTER SET utf8mb4 COLLATE $collation; CREATE DATABASE refund_evidence;"
        if($LASTEXITCODE){throw 'CREATE failed'}
        $env:DB_URL="jdbc:mariadb://127.0.0.1:${port}/$Schema"
        $env:P01_MARIADB_TEST='true'
        $env:MONGODB_TEST_URI="mongodb://127.0.0.1:27017/${Schema}?serverSelectionTimeoutMS=500&connectTimeoutMS=500"
        $env:MONGODB_URI=$env:MONGODB_TEST_URI
        if($Extra){& (Join-Path $qa $Extra)}
        @("schema=$Schema",("test_schema="+$env:DB_URL.Substring($env:DB_URL.LastIndexOf('/')+1)),"server=127.0.0.1:$port",'provider_live_calls=0',"tests=$Tests") | Set-Content -Encoding UTF8 "$qa/$Phase-environment.txt"
    }
    [DateTimeOffset]::UtcNow.ToString('o') | Set-Content -Encoding UTF8 "$qa/$Phase-started.txt"
    $mavenArgs=@('-B','-ntp','-DargLine=-Xmx768m -Djava.io.tmpdir=docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/runtime/java-tmp','-Dspring.test.context.cache.maxSize=3')
    if($Tests){$mavenArgs+="-Dtest=$Tests"}
    $ErrorActionPreference='Continue'
    & mvn @mavenArgs test *> "$qa/$Phase-test.log"
    $result=$LASTEXITCODE
    & python -X utf8 "$qa/results.py" $Phase
    if($Isolated -and !$result) {
        & "$bin/mariadb.exe" --no-defaults --skip-ssl --protocol=tcp --host=127.0.0.1 "--port=$port" --user=root "--database=$Schema" -B -e "SELECT 'KNOWLEDGE' AS kind,trang_thai,COUNT(*) AS count FROM kien_thuc_san_pham GROUP BY trang_thai; SELECT 'JOBS' AS kind,trang_thai,COUNT(*) AS count FROM dong_bo_tri_thuc GROUP BY trang_thai; SELECT 'JSON_VECTORS' AS kind,COUNT(*) AS count FROM chi_muc_tu_van_json;" 2>$null | Set-Content -Encoding UTF8 "$qa/$Phase-data-counts.tsv"
    }
    if($Package -and !$result){
        & mvn -B -ntp '-DskipTests' package *> "$qa/$Phase-package.log"
        $result=$LASTEXITCODE
        Select-String -Path "$qa/$Phase-package.log" -Pattern 'BUILD SUCCESS|BUILD FAILURE|Total time:' | ForEach-Object {$_.Line} | Set-Content -Encoding UTF8 "$qa/$Phase-package.txt"
    }
} finally {
    if($db -and !$db.HasExited){Stop-Process -Id $db.Id}
    if($env:QA_MONGO_PID){Stop-Process -Id ([int]$env:QA_MONGO_PID) -ErrorAction SilentlyContinue}
    $env:MYSQL_PWD=$null
    $env:DB_PASSWORD=$null
}
exit $result
