param([switch]$UpgradeOnly)

$ErrorActionPreference='Stop'
$env:JAVA_HOME='C:/Program Files/Eclipse Adoptium/jdk-21.0.13.9-hotspot'
$env:MARIADB_ROOT_PASSWORD=[guid]::NewGuid().ToString('N')
$env:MARIADB_DATABASE='qa_beautyshop_final'
$containers=@()
$runId=[guid]::NewGuid().ToString("N").Substring(0,8)
function Start-Fixture($name,$mapping,$image,$opts=@()) {
    $id=docker run -d --name "$name-$runId" -p $mapping @opts $image
    if ($LASTEXITCODE) {throw "Could not start $name"}
    $script:containers+= $id
    return $id
}
function LocalPort($id,$port) { (docker port $id "$port/tcp").Split(':')[-1] }
function Run-Tests($file, $selection) {
    $ErrorActionPreference='Continue'
    mvn -B '-Dspring.test.context.cache.maxSize=12' "-Dtest=$selection" test 2>&1 | Select-String 'Tests run:|BUILD ' |
        Set-Content -Encoding utf8 "docs/qa/09-INTEGRATION/$file"
    return $LASTEXITCODE
}
try {
    $db=Start-Fixture 'beautyshop-qa09-mariadb' '127.0.0.1::3306' 'mariadb:11.4' @('-e','MARIADB_ROOT_PASSWORD','-e','MARIADB_DATABASE','--health-cmd','healthcheck.sh --connect --innodb_initialized','--health-interval','2s','--health-retries','30')
    $mongo=Start-Fixture 'beautyshop-qa09-mongo' '127.0.0.1::27017' 'mongo:7.0'
    $redis=Start-Fixture 'beautyshop-qa09-redis' '127.0.0.1::6379' 'redis:7-alpine'
    $smtp=Start-Fixture 'beautyshop-qa09-mail' '127.0.0.1::1025' 'axllent/mailpit:v1.27'
    $dbPort=LocalPort $db 3306
    $env:DB_USER='root'
    $env:DB_PASSWORD=$env:MARIADB_ROOT_PASSWORD
    $env:DB_URL="jdbc:mariadb://127.0.0.1:$dbPort/qa_beautyshop_final"
    $env:REDIS_HOST='127.0.0.1'
    $env:REDIS_PORT=LocalPort $redis 6379
    $env:MONGODB_TEST_URI="mongodb://127.0.0.1:$(LocalPort $mongo 27017)/beautyshop_test_mongo"
    $env:MONGODB_URI=$env:MONGODB_TEST_URI
    $env:MAIL_HOST='127.0.0.1'
    $env:MAIL_PORT=LocalPort $smtp 1025
    $env:MAIL_SMTP_AUTH='false'
    $env:MAIL_SMTP_STARTTLS='false'
    $env:APP_PROMO_EMAIL_ENABLED='false'
    $env:ACCOUNT_MAIL_ENABLED='false'
    $env:OPENAI_API_KEY=''
    $env:AI_ENABLED='false'
    $env:SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE='6'
    $env:SPRING_DATASOURCE_HIKARI_MINIMUM_IDLE='0'
    $env:P01_MARIADB_TEST='true'
    $env:P23_MONGO_TEST='true'
    $env:QA_VECTOR_NATIVE='false'
    $schema=@('refund_evidence','refund_fresh','refund_upgrade','beautyshop_demo_setup_unmanaged','beautyshop_demo_setup_drift','beautyshop_demo_setup_v17','beautyshop_demo_setup_v18','beautyshop_demo_setup_v19_sku')
    $schema+=@(1..15 + 20,21 | ForEach-Object {"beautyshop_demo_setup_v$_"})
    $sql=($schema | ForEach-Object {"CREATE DATABASE $_ CHARACTER SET utf8mb4;"}) -join ' '
    $ready=$false
    for ($try=0; $try -lt 45; $try++) {
        if ((docker inspect --format '{{.State.Health.Status}}' $db) -eq 'healthy') {
            $ready=$true
            break
        }

        Start-Sleep -Seconds 1
    }
    if (!$ready) {throw 'QA MariaDB did not accept TCP'}
    $sql | docker exec -i $db sh -c 'export MYSQL_PWD="$MARIADB_ROOT_PASSWORD"; exec mariadb --skip-ssl -h127.0.0.1 -uroot'
    if($LASTEXITCODE){throw 'Create isolated QA schemas failed'}
    $env:REFUND_MIGRATION_FIXTURE='true'
    $env:REFUND_FRESH_URL="jdbc:mariadb://127.0.0.1:$dbPort/refund_fresh"
    $env:REFUND_UPGRADE_URL="jdbc:mariadb://127.0.0.1:$dbPort/refund_upgrade"
    $env:SHOP_PREVIEW_ENABLED='true'
    $dbExit=0
    if (!$UpgradeOnly) {
        $dbExit=Run-Tests 'integration-db.txt' '*_MariaDb_Test,VectorMariaDbTest,SauMua_MongoDanhGia_Test,MongoDanhGia_Store_Test'
    }
    $env:DB_URL="jdbc:mariadb://127.0.0.1:$dbPort/beautyshop_demo_setup"
    $env:LOCAL_BOOTSTRAP_MIGRATION_FIXTURE='true'
    $env:SKU_AUTO_CODE_MIGRATION_FIXTURE='true'
    $env:PRODUCT_IMAGE_MIGRATION_FIXTURE='true'
    $upgradeExit=Run-Tests 'upgrade.txt' 'LocalDatabaseMigration_MariaDb_Test'
    if ($dbExit -or $upgradeExit) {throw "DB regressions integration=$dbExit upgrade=$upgradeExit"}
} finally {
    foreach ($container in $containers) {docker stop $container | Out-Null}
}
