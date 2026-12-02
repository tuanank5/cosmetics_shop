param([Parameter(Mandatory)][string]$MariaBin, [int]$DbPort=33457, [int]$WebPort=18457, [string]$RecoveryBackup, [switch]$Regression)
$ErrorActionPreference='Stop'
$prefix='qa_v17_'+[guid]::NewGuid().ToString('N').Substring(0,10)+'_'
$dir=(New-Item -Force -ItemType Directory "logs/flyway-v17/$prefix").FullName
$qa='docs/qa/FLYWAY-V17-PERMANENT-FIX'
$MariaBin=(Resolve-Path $MariaBin).Path
$env:JAVA_HOME=Split-Path (Split-Path (Get-Command java).Source)
$env:TEMP=$dir
$env:TMP=$dir
foreach($port in @($DbPort,$WebPort)){
    $probe=[Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback,$port)
    $probe.Start()
    $probe.Stop()
}
$env:BEAUTYSHOP_DB_ADMIN_PASSWORD=[guid]::NewGuid().ToString('N')
& "$MariaBin/mariadb-install-db.exe" "--datadir=$dir/db" "--password=$env:BEAUTYSHOP_DB_ADMIN_PASSWORD" "--port=$DbPort" --silent | Out-Null
if($LASTEXITCODE){throw 'MariaDB init failed'}
$db=Start-Process "$MariaBin/mariadbd.exe" -WindowStyle Hidden -PassThru -ArgumentList @(
    ('--defaults-file="'+(Join-Path $dir 'db/my.ini')+'"'), '--bind-address=127.0.0.1','--console'
) -RedirectStandardOutput "$dir/db.log" -RedirectStandardError "$dir/db-error.log"
try {
    $client="$MariaBin/mariadb.exe"
    $env:MYSQL_PWD=$env:BEAUTYSHOP_DB_ADMIN_PASSWORD
    $sql=@('--no-defaults','--skip-ssl','--protocol=tcp','--host=127.0.0.1',"--port=$DbPort",'--user=root','-NB')
    $ready=$false
    for($i=0;$i -lt 60 -and !$db.HasExited;$i++){
        try {
            & $client @sql --execute='SELECT 1' 2>$null | Out-Null
            if(!$LASTEXITCODE){$ready=$true;break}
        } catch {}
        Start-Sleep -Milliseconds 250
    }
    if(!$ready){throw "Fixture not ready. Inspect $dir"}
    $version,$collation=(& $client @sql --execute="SELECT VERSION(), COLLATION(CONVERT('' USING utf8mb4))") -split "`t"
    if($LASTEXITCODE -or $collation -notmatch '^utf8mb4_[a-z0-9_]+$' -or $collation -eq 'utf8mb4_unicode_ci'){
        throw 'Fixture requires a utf8mb4 default other than utf8mb4_unicode_ci.'
    }
    $evidence="$qa/$(($version -split '-')[0]).txt"
    & $client @sql --execute="SELECT VERSION(), @@character_set_server, @@collation_server, COLLATION(CONVERT('' USING utf8mb4))" | Set-Content $evidence
    $env:DB_PORT="$DbPort"
    $env:DB_NAME=$prefix+'fresh'
    $env:DB_URL="jdbc:mariadb://127.0.0.1:$DbPort/$env:DB_NAME"
    $env:DB_USER='root'
    $env:DB_PASSWORD=$env:BEAUTYSHOP_DB_ADMIN_PASSWORD
    $env:MONGODB_URI='mongodb://127.0.0.1:1/v17_qa?serverSelectionTimeoutMS=200'
    $env:MONGODB_TEST_URI=$env:MONGODB_URI
    $env:APP_UPLOADS_SKU_DIR="$dir/uploads"
    $env:REDIS_PORT='1'
    $env:AI_ENABLED='false'
    $env:MOMO_ENABLED='false'
    & ./scripts/provision-db.ps1 -Client $client | Add-Content $evidence
    try {
        & ./scripts/provision-db.ps1 -Client $client
        throw 'Expected provisioning to reject an existing schema.'
    } catch {
        if($_.Exception.Message -notmatch 'already exists'){throw}
        'Existing schema rejected' | Add-Content $evidence
    }
    foreach($suffix in 'empty_bad','upgrade','failed'){
        $selected=if($suffix -eq 'upgrade'){$collation}else{'utf8mb4_unicode_ci'}
        & $client @sql --execute="CREATE DATABASE $prefix$suffix CHARACTER SET utf8mb4 COLLATE $selected"
        if($LASTEXITCODE){throw 'Fixture schema creation failed'}
    }
    $dockerSchema=$prefix+'docker_init'
    & $client @sql --execute="CREATE DATABASE $dockerSchema"
    if($LASTEXITCODE){throw 'Could not create entrypoint fixture'}
    $initSql=(Resolve-Path 'scripts/01-beautyshop-collation.sql').Path
    $init=Start-Process $client -ArgumentList ($sql+@($dockerSchema)) -NoNewWindow -Wait -PassThru -RedirectStandardInput $initSql
    if($init.ExitCode){throw 'Docker initialization SQL failed'}
    $initCollation=& $client @sql $dockerSchema --execute='SELECT @@collation_database'
    if($LASTEXITCODE -or $initCollation -ne $collation){throw 'Docker initialization collation mismatch'}
    "Docker init SQL on native MariaDB: $initCollation" | Add-Content $evidence
    $env:V17_COLLATION_FIXTURE_URL="jdbc:mariadb://127.0.0.1:$DbPort/$prefix"
    $env:V17_COLLATION_FIXTURE='true'
    $ErrorActionPreference='Continue'
    mvn -B '-Dtest=MariaDbCollationPreflight_MariaDb_Test' test *> "$dir/test.log"
    $testExit=$LASTEXITCODE
    $ErrorActionPreference='Stop'
    Select-String "$dir/test.log" -Pattern '^\[(INFO|ERROR)\] (Tests run:|BUILD )'|ForEach-Object Line|Add-Content $evidence
    if($testExit){throw "Fixture tests failed. Inspect $dir/test.log"}
    $appPassword=[guid]::NewGuid().ToString('N')
    $schemaGrant=$env:DB_NAME.Replace('_','\_')
    & $client @sql --execute="CREATE USER 'v17_app'@'localhost' IDENTIFIED BY '$appPassword'; GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, DROP, INDEX, REFERENCES, CREATE ROUTINE, ALTER ROUTINE, EXECUTE, TRIGGER ON ``$schemaGrant``.* TO 'v17_app'@'localhost';"
    if($LASTEXITCODE){throw 'Could not provision schema-scoped fixture account'}
    $env:DB_USER='v17_app'
    $env:DB_PASSWORD=$appPassword
    $java="$env:JAVA_HOME/bin/java.exe"
    $jar='target/beautyshop-0.0.1-SNAPSHOT.jar'
    $app=Start-Process $java -WindowStyle Hidden -PassThru -ArgumentList @('-jar',$jar,'--spring.profiles.active=dev',
        '--server.address=127.0.0.1',"--server.port=$WebPort") -RedirectStandardOutput "$dir/web.log" -RedirectStandardError "$dir/web-error.log"
    $http=$false
    for($i=0;$i -lt 90 -and !$app.HasExited;$i++){
        try {
            $http=(Invoke-WebRequest -UseBasicParsing "http://127.0.0.1:$WebPort/" -TimeoutSec 2).StatusCode -eq 200
            if($http){break}
        } catch {}
        Start-Sleep -Milliseconds 500
    }
    if(!$http){throw "Spring Boot did not start. Inspect $dir/web.log"}
    'Spring Boot dev with schema-scoped grants, Hibernate validate, Tomcat, GET / 200' | Add-Content $evidence
    & $client @sql $env:DB_NAME --execute="SELECT DEFAULT_CHARACTER_SET_NAME,DEFAULT_COLLATION_NAME FROM information_schema.SCHEMATA WHERE SCHEMA_NAME=DATABASE(); SELECT COUNT(*),MAX(version * 1) FROM flyway_schema_history WHERE success=1; SELECT version,checksum,success FROM flyway_schema_history WHERE version IN ('14','17'); SELECT TABLE_NAME,REFERENCED_TABLE_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='thu_quang_cao' AND COLUMN_NAME='ma_chien_dich' AND REFERENCED_TABLE_NAME='chien_dich_thong_bao';" | Add-Content $evidence
    if($LASTEXITCODE){throw 'Metadata query failed'}
    $ErrorActionPreference='Continue'
    & $java -jar $jar --migrate-only *> "$dir/validate.log"
    $validation=$LASTEXITCODE
    $ErrorActionPreference='Stop'
    if($validation){throw 'CLI migrate/validate failed'}
    'CLI migrate/validate PASS on the same schema' | Add-Content $evidence
    $initAfterMigration=Start-Process $client -ArgumentList ($sql+@($env:DB_NAME)) -NoNewWindow -Wait -PassThru -RedirectStandardInput $initSql -RedirectStandardError "$dir/nonempty-init.log"
    if(!$initAfterMigration.ExitCode -or !(Select-String -LiteralPath "$dir/nonempty-init.log" -SimpleMatch -Pattern 'requires an empty selected schema' -Quiet)){
        throw 'Init SQL should reject a populated schema.'
    }
    'Docker init SQL rejects migrated schema' | Add-Content $evidence
    if($Regression){
        $env:P01_MARIADB_TEST='true'
        $ErrorActionPreference='Continue'
        mvn -B '-Dtest=DonHangCOD_MariaDb_Test,Momo_MariaDb_Test,PhieuGiamGia_MariaDb_Test,KiemDinhDoiTra_MariaDb_Test,OAuth2Callback_MariaDb_Test' test *> "$dir/regression.log"
        $regressionExit=$LASTEXITCODE
        $ErrorActionPreference='Stop'
        Select-String "$dir/regression.log" -Pattern '^\[(INFO|WARNING|ERROR)\] (Tests run:|BUILD )' | ForEach-Object Line | Set-Content "$qa/regression.txt"
        if($regressionExit){throw "Regression suite failed. Inspect $dir/regression.log"}
    }
    if($RecoveryBackup){
        $backup=(Resolve-Path -LiteralPath $RecoveryBackup).Path
        $clone=$prefix+'restore'
        & $client @sql --execute="CREATE DATABASE $clone CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci"
        if($LASTEXITCODE){throw 'Restore schema creation failed'}
        $restore=Start-Process $client -ArgumentList ($sql+@($clone)) -NoNewWindow -Wait -PassThru -RedirectStandardInput $backup -RedirectStandardOutput "$dir/restore.log" -RedirectStandardError "$dir/restore-error.log"
        "Isolated dump restore exit=$($restore.ExitCode); sha256=$((Get-FileHash -LiteralPath $backup).Hash)" | Add-Content $evidence
        if($restore.ExitCode){throw 'Restore failed. Inspect isolated restore-error.log privately.'}
        & $client @sql $clone --column-names --execute="SELECT version,checksum,success FROM flyway_schema_history WHERE version='17'; SELECT COUNT(*) AS tables_including_sequences FROM information_schema.TABLES WHERE TABLE_SCHEMA=DATABASE(); SELECT COUNT(*) AS users FROM nguoi_dung; SELECT COUNT(*) AS orders FROM don_hang; SELECT COUNT(*) AS campaigns FROM chien_dich_thong_bao; SELECT COUNT(*) AS foreign_keys FROM information_schema.REFERENTIAL_CONSTRAINTS WHERE CONSTRAINT_SCHEMA=DATABASE();" | Add-Content $evidence
        if($LASTEXITCODE){throw 'Restore metadata inspection failed'}
        $env:DB_URL="jdbc:mariadb://127.0.0.1:$DbPort/$clone"
        $env:DB_USER='root'
        $env:DB_PASSWORD=$env:BEAUTYSHOP_DB_ADMIN_PASSWORD
        $ErrorActionPreference='Continue'
        & $java -jar $jar --migrate-only *> "$dir/restore-preflight.log"
        $blocked=$LASTEXITCODE
        $ErrorActionPreference='Stop'
        if(!$blocked -or !(Select-String -LiteralPath "$dir/restore-preflight.log" -SimpleMatch -Pattern 'BEAUTYSHOP_DB_V17_FAILED' -Quiet)){
            throw 'Expected the restored failed V17 to block migration.'
        }
        'Restored copy blocked by preflight before migration' | Add-Content $evidence
    }
} finally {
    if($app -and !$app.HasExited){Stop-Process -Id $app.Id}
    if(!$db.HasExited){Stop-Process -Id $db.Id}
}
