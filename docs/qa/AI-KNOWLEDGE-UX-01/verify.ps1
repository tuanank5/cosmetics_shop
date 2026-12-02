[CmdletBinding()]
param([ValidateSet('Full','Package')][string]$Mode='Full')
$ErrorActionPreference='Stop'
$uxRoot=(& git rev-parse --show-toplevel)
if($LASTEXITCODE -ne 0 -or [IO.Path]::GetFullPath($uxRoot) -ine [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))) {throw 'Run in the current repository root.'}
if((& git branch --show-current) -cne 'feat/ai-knowledge-bulk-01') {throw 'Unexpected branch.'}
$uxTemp=Join-Path $uxRoot 'target/qa-ai-knowledge-ux-01-temp'
New-Item -ItemType Directory -Force $uxTemp | Out-Null
$env:JAVA_HOME=Split-Path (Split-Path (Get-Command java.exe).Source)
$env:MAVEN_OPTS='-Xmx256m -XX:ActiveProcessorCount=2 -Djava.io.tmpdir=target/qa-ai-knowledge-ux-01-temp'
if($Mode -eq 'Full') {
    if(!$env:DB_USER -or !$env:DB_PASSWORD) {throw 'DB_USER and DB_PASSWORD must be supplied through the environment.'}
    $env:MYSQL_PWD=$env:DB_PASSWORD
    try {
        & 'C:/Program Files/MariaDB 12.2/bin/mariadb.exe' --no-defaults --skip-ssl --host=127.0.0.1 --port=3306 "--user=$env:DB_USER" --batch --execute='CREATE DATABASE IF NOT EXISTS qa_ai_knowledge_bulk_01_20261203 CHARACTER SET utf8mb4; CREATE DATABASE IF NOT EXISTS qa_ai_knowledge_bulk_02_20261203 CHARACTER SET utf8mb4'
        if($LASTEXITCODE -ne 0) {throw 'Cannot provision dedicated QA schemas.'}
    } finally {$env:MYSQL_PWD=$null}
    $env:QA_KNOWLEDGE_BULK='true'
}
$env:DB_NAME='qa_ai_knowledge_bulk_02_20261203'
$env:DB_URL='jdbc:mariadb://127.0.0.1:3306/qa_ai_knowledge_bulk_02_20261203'
$uxArgs=@('-o','-B','-s','docs/qa/AI-KNOWLEDGE-BULK-01/maven-cache-settings.xml',
    '-Dmaven.repo.local=target/qa-ai-knowledge-m2',
    '-DargLine=-Xmx512m -XX:ActiveProcessorCount=2 -XX:ReservedCodeCacheSize=128m -Dspring.test.context.cache.maxSize=8 -Djava.io.tmpdir=target/qa-ai-knowledge-ux-01-temp -XX:ErrorFile=docs/qa/AI-KNOWLEDGE-UX-01/hs_err_pid%p.log')
$uxArgs+=if($Mode -eq 'Full') {@('test')} else {@('-DskipTests','package')}
$uxLog=Join-Path $PSScriptRoot ($Mode.ToLowerInvariant()+'-tests.txt')
if(Test-Path -LiteralPath $uxLog) {throw 'Evidence exists; preserve it before rerunning.'}
$ErrorActionPreference='Continue'
& mvn @uxArgs 2>&1 | Out-File -LiteralPath $uxLog -Encoding utf8
$uxExit=$LASTEXITCODE
Get-Content -LiteralPath $uxLog -Tail 20
exit $uxExit
