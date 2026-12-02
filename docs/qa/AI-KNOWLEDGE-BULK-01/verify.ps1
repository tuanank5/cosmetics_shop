[CmdletBinding()]
param(
    [ValidateSet('Full','Regression','Package')][string]$Mode='Full',
    [string]$JavaHome='C:/Program Files/Eclipse Adoptium/jdk-21.0.13.9-hotspot',
    [string]$MariaDbClient='C:/Program Files/MariaDB 12.2/bin/mariadb.exe',
    [string]$CacheSettings,
    [string]$Tests
)
$ErrorActionPreference='Stop'
$bulkRoot=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$bulkPomPath=Join-Path $bulkRoot '.qa-ai-knowledge-pom.xml'
$bulkSourcePom=Join-Path $bulkRoot 'pom.xml'
if (!(Test-Path -LiteralPath $bulkSourcePom)) { throw 'Run this script from the original repository.' }
if (!$env:DB_USER -or !$env:DB_PASSWORD) { throw 'Set DB_USER and DB_PASSWORD in the process environment; never write credentials into evidence.' }
$bulkDatabase=if($Mode -eq 'Regression') {'qa_data_ai02_bulk_20261203'} else {'qa_ai_knowledge_bulk_01_20261203'}
$bulkExpectedPom=[IO.File]::ReadAllText($bulkSourcePom).Replace('<build>','<build><directory>${project.basedir}/target/qa-ai-knowledge-bulk-01</directory>')
if ((Test-Path -LiteralPath $bulkPomPath) -and [IO.File]::ReadAllText($bulkPomPath) -cne $bulkExpectedPom) {
    throw 'Existing QA build configuration differs; refusing to overwrite it.'
}
$bulkEnvNames=@('JAVA_HOME','Path','MAVEN_OPTS','MYSQL_PWD','DB_URL','DB_NAME','QA_KNOWLEDGE_BULK','QA_KNOWLEDGE','QA_SHOPPING_ADVISOR')
$bulkSavedEnv=@{}
foreach($bulkName in $bulkEnvNames) { $bulkSavedEnv[$bulkName]=[Environment]::GetEnvironmentVariable($bulkName) }
Push-Location $bulkRoot
try {
    $env:JAVA_HOME=$JavaHome
    $env:Path="$JavaHome/bin;$env:Path"
    $env:DB_NAME=$bulkDatabase
    $env:DB_URL="jdbc:mariadb://127.0.0.1:3306/$bulkDatabase"
    $env:QA_KNOWLEDGE_BULK=if($Mode -eq 'Full') {'true'} else {'false'}
    $env:QA_KNOWLEDGE=if($Mode -eq 'Regression') {'true'} else {'false'}
    $env:QA_SHOPPING_ADVISOR=$env:QA_KNOWLEDGE
    if($Mode -ne 'Package') {
        $env:MYSQL_PWD=$env:DB_PASSWORD
        # Only named QA schemas; utf8mb4 uses the server default required by the existing preflight.
        & $MariaDbClient --no-defaults --skip-ssl --host=127.0.0.1 --port=3306 "--user=$env:DB_USER" --batch --execute="CREATE DATABASE IF NOT EXISTS $bulkDatabase CHARACTER SET utf8mb4"
        if($LASTEXITCODE -ne 0) { throw 'Could not provision the isolated QA schema.' }
        $env:MYSQL_PWD=$null
    }
    [IO.File]::WriteAllText($bulkPomPath,$bulkExpectedPom,[Text.UTF8Encoding]::new($false))
    $bulkTemp=Join-Path $bulkRoot 'target/qa-ai-knowledge-temp'
    New-Item -ItemType Directory -Force $bulkTemp | Out-Null
    # Relative paths avoid cmd.exe quote loss in workspace names containing spaces.
    $env:MAVEN_OPTS="$env:MAVEN_OPTS -Djava.io.tmpdir=target/qa-ai-knowledge-temp"
    $bulkArguments=@('-B','-f',$bulkPomPath,'-DargLine=-Djava.io.tmpdir=target/qa-ai-knowledge-temp')
    if($CacheSettings) { $bulkArguments+=@('-s',$CacheSettings,'-Dmaven.repo.local=target/qa-ai-knowledge-m2') }
    $bulkArguments+=switch($Mode) {
        'Package' { @('-DskipTests','package') }
        'Regression' { @('-Dtest=KienThucMariaDbTest,ShoppingAdvisorMariaDbTest','test') }
        'Full' { @('test') }
    }
    if($Tests) { $bulkArguments+="-Dtest=$Tests" }
    $bulkLog=Join-Path $PSScriptRoot ($Mode.ToLowerInvariant()+$(if($Tests){'-targeted'}else{''})+'-tests.txt')
    # Windows PowerShell wraps harmless native stderr warnings as ErrorRecords.
    $bulkPreference=$ErrorActionPreference
    try {
        $ErrorActionPreference='Continue'
        & mvn @bulkArguments *> $bulkLog
        $bulkExit=$LASTEXITCODE
    } finally { $ErrorActionPreference=$bulkPreference }
    Get-Content -LiteralPath $bulkLog -Tail 22
    if($bulkExit -ne 0) { throw "Maven failed; see $bulkLog" }
} finally {
    if ((Test-Path -LiteralPath $bulkPomPath) -and [IO.File]::ReadAllText($bulkPomPath) -ceq $bulkExpectedPom) {
        Remove-Item -LiteralPath $bulkPomPath
    }
    foreach($bulkName in $bulkEnvNames) { [Environment]::SetEnvironmentVariable($bulkName,$bulkSavedEnv[$bulkName]) }
    Pop-Location
}
