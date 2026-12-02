[CmdletBinding()]
param(
    [ValidateSet('Full','Regression','Package')][string]$Mode='Full',
    [string]$JavaHome='C:/Program Files/Eclipse Adoptium/jdk-21.0.13.9-hotspot',
    [string]$MariaDbClient='C:/Program Files/MariaDB 12.2/bin/mariadb.exe',
    [ValidatePattern('^[a-z0-9-]+$')][string]$RunLabel
)
$ErrorActionPreference='Stop'
$taskRoot=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$taskPom=Join-Path $taskRoot ('.qa-ai-knowledge-bulk-02'+$(if($RunLabel){'-'+$RunLabel}else{''})+'-pom.xml')
$taskPomText=[IO.File]::ReadAllText((Join-Path $taskRoot 'pom.xml')).Replace('<build>',
    '<build><directory>${project.basedir}/target/qa-ai-knowledge-bulk-02</directory>')
if((Test-Path -LiteralPath $taskPom) -and [IO.File]::ReadAllText($taskPom) -cne $taskPomText) {
    throw 'Existing BULK-02 POM differs; refusing to overwrite it.'
}
if(!$env:DB_USER -or !$env:DB_PASSWORD) {throw 'Set DB_USER and DB_PASSWORD in the process environment.'}
$taskEnvNames=@('JAVA_HOME','Path','MAVEN_OPTS','MYSQL_PWD','DB_URL','DB_NAME','QA_KNOWLEDGE_BULK','QA_KNOWLEDGE','QA_SHOPPING_ADVISOR')
$taskEnv=@{}
foreach($taskName in $taskEnvNames) {$taskEnv[$taskName]=[Environment]::GetEnvironmentVariable($taskName)}
Push-Location $taskRoot
try {
    $env:JAVA_HOME=$JavaHome
    $env:Path="$JavaHome/bin;$env:Path"
    $env:DB_NAME=if($Mode -eq 'Regression') {'qa_data_ai02_bulk_02_20261203'} else {'qa_ai_knowledge_bulk_02_20261203'}
    # The existing BULK-01 integration class pins this same QA URL before any fixture writes.
    $env:DB_URL="jdbc:mariadb://127.0.0.1:3306/$env:DB_NAME"
    $env:QA_KNOWLEDGE_BULK=if($Mode -eq 'Full') {'true'} else {'false'}
    $env:QA_KNOWLEDGE=if($Mode -eq 'Regression') {'true'} else {'false'}
    $env:QA_SHOPPING_ADVISOR=$env:QA_KNOWLEDGE
    if($Mode -ne 'Package') {
        $env:MYSQL_PWD=$env:DB_PASSWORD
        & $MariaDbClient --no-defaults --skip-ssl --host=127.0.0.1 --port=3306 "--user=$env:DB_USER" --batch --execute="CREATE DATABASE IF NOT EXISTS $env:DB_NAME CHARACTER SET utf8mb4"
        if($LASTEXITCODE -ne 0) {throw 'Could not access the named QA schema.'}
        if($Mode -eq 'Full') {
            & $MariaDbClient --no-defaults --skip-ssl --host=127.0.0.1 --port=3306 "--user=$env:DB_USER" --batch --execute='CREATE DATABASE IF NOT EXISTS qa_ai_knowledge_bulk_01_20261203 CHARACTER SET utf8mb4'
            if($LASTEXITCODE -ne 0) {throw 'Could not access the pinned BULK-01 QA schema.'}
        }
        $env:MYSQL_PWD=$null
    }
    if(!(Test-Path -LiteralPath $taskPom)) {
        [IO.File]::WriteAllText($taskPom,$taskPomText,[Text.UTF8Encoding]::new($false))
    }
    New-Item -ItemType Directory -Force (Join-Path $taskRoot 'target/qa-ai-knowledge-bulk-02-temp') | Out-Null
    $env:MAVEN_OPTS="$env:MAVEN_OPTS -Xmx256m -XX:ActiveProcessorCount=2 -Djava.io.tmpdir=target/qa-ai-knowledge-bulk-02-temp"
    $taskArgs=@('-o','-B','-s','docs/qa/AI-KNOWLEDGE-BULK-01/maven-cache-settings.xml',
        '-Dmaven.repo.local=target/qa-ai-knowledge-m2','-f',$taskPom,
        '-DargLine=-Xmx512m -XX:ActiveProcessorCount=2 -XX:ReservedCodeCacheSize=128m -Dspring.test.context.cache.maxSize=8 -Djava.io.tmpdir=target/qa-ai-knowledge-bulk-02-temp -XX:ErrorFile=docs/qa/AI-KNOWLEDGE-BULK-02/hs_err_pid%p.log')
    $taskArgs+=switch($Mode) {
        'Full' {@('test')}
        'Regression' {@('-Dtest=KienThucMariaDbTest,ShoppingAdvisorMariaDbTest','test')}
        'Package' {@('-DskipTests','package')}
    }
    $taskLog=Join-Path $PSScriptRoot ($Mode.ToLowerInvariant()+$(if($RunLabel){'-'+$RunLabel}else{''})+'-tests.txt')
    if(Test-Path -LiteralPath $taskLog) {throw 'Evidence already exists; choose a new task evidence directory instead of overwriting it.'}
    try {
        $ErrorActionPreference='Continue'
        & mvn @taskArgs *> $taskLog
        $taskExit=$LASTEXITCODE
    } finally {$ErrorActionPreference='Stop'}
    Get-Content -LiteralPath $taskLog -Tail 20
    if($taskExit -ne 0) {throw "Maven failed; see $taskLog"}
} finally {
    foreach($taskName in $taskEnvNames) {[Environment]::SetEnvironmentVariable($taskName,$taskEnv[$taskName])}
    # Keep the new POM as an untracked local build artifact. Never delete or overwrite pre-existing data.
    Pop-Location
}
