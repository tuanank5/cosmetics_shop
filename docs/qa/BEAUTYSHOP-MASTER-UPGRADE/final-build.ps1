# Run in a child PowerShell so the caller's environment is preserved.
$ErrorActionPreference='Stop'
$repo=(& git rev-parse --show-toplevel).Trim()
if ((Resolve-Path .).Path -ne (Resolve-Path $repo).Path) { throw 'Run from repository root.' }
$qa='docs/qa/BEAUTYSHOP-MASTER-UPGRADE'
$env:JAVA_HOME=Split-Path (Split-Path (Get-Command java).Source)
$env:DB_URL='jdbc:mariadb://127.0.0.1:1/qa_default_offline'
$env:DB_USER='offline'
$env:DB_PASSWORD=''
$env:MONGODB_TEST_URI='mongodb://127.0.0.1:1/qa_default_offline'
$env:MONGODB_URI=$env:MONGODB_TEST_URI
$env:AI_ENABLED='false'
$env:OPENAI_API_KEY=''
$env:MAIL_PORT='1'
$env:REDIS_PORT='1'
$env:ACCOUNT_MAIL_ENABLED='false'
$env:NOTIFY_SENDING_ENABLED='false'
$env:APP_PROMO_EMAIL_ENABLED='false'
$env:MAVEN_OPTS='-Xmx512m'
$argLine='-DargLine=-Xmx768m -Djava.io.tmpdir=docs/qa/BEAUTYSHOP-MASTER-UPGRADE/runtime/java-tmp'
New-Item -ItemType Directory -Force -Path "$qa/runtime/java-tmp" | Out-Null
("started_utc="+[DateTimeOffset]::UtcNow.ToString('o')) | Set-Content -Encoding utf8 "$qa/final-default-environment.txt"
$ErrorActionPreference='Continue'
& mvn -B -ntp $argLine '-Dspring.test.context.cache.maxSize=3' test *> "$qa/final-default-test.log"
$testExit=$LASTEXITCODE
$lines=[IO.File]::ReadAllLines("$qa/final-default-test.log") | Where-Object { $_ -notmatch '(?i)generated security password|password[=:]|token[=:]|authorization:|cookie:|Set-Cookie|mat_khau_bam|IDENTIFIED BY' }
[IO.File]::WriteAllLines("$qa/final-default-test.log",$lines,[Text.UTF8Encoding]::new($false))
& python "$qa/test-inventory.py" final-default
if ($testExit) { exit $testExit }
& mvn -B -ntp '-DskipTests' package *> "$qa/final-package.log"
$packageExit=$LASTEXITCODE
Select-String -Path "$qa/final-package.log" -Pattern 'BUILD SUCCESS|BUILD FAILURE|Total time:' | ForEach-Object {$_.Line} | Set-Content -Encoding utf8 "$qa/final-package.txt"
exit $packageExit
