param(
    [string]$MavenRepo = 'target/v07/m2',
    [string]$BaselineJar,
    [switch]$Capture,
    [switch]$SkipProviderRegression,
    [string]$MariaBin = 'C:/Program Files/MariaDB 12.2/bin'
)

$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '../../..')
$repo = (Resolve-Path $MavenRepo).Path
$qa = (New-Item -ItemType Directory ('target/openai04-' + [guid]::NewGuid().ToString('N'))).FullName
$env:TEMP = $qa
$env:TMP = $qa
$env:JAVA_TOOL_OPTIONS = "-Djava.io.tmpdir=$qa"
if (!(Select-String -LiteralPath "$env:JAVA_HOME/release" -Pattern '^JAVA_VERSION="21[."]' -Quiet)) {
    throw 'Select JDK 21 in JAVA_HOME.'
}
$java = Join-Path $env:JAVA_HOME 'bin/java.exe'

if ($BaselineJar) {
    $jarPath = (Resolve-Path $BaselineJar).Path
    Push-Location $qa
    try {
        & "$env:JAVA_HOME/bin/jar.exe" xf $jarPath BOOT-INF/classes
        if ($LASTEXITCODE) { throw 'Could not extract baseline class files.' }
    } finally { Pop-Location }
}

function Invoke-Maven([string]$test, [string]$log) {
    $ErrorActionPreference = 'Continue'
    mvn.cmd -o -B -ntp "-Dmaven.repo.local=$repo" "-Dtest=$test" test *> (Join-Path $qa "$log.log")
    $result = $LASTEXITCODE
    Select-String -LiteralPath (Join-Path $qa "$log.log") -Pattern '^\[(INFO|ERROR)\] (Tests run:|BUILD )|^PASS phase|^PASS cart|AI retrieval=|AI catalog intent=|AI selection=' |
        ForEach-Object { $_.Line }
    if ($result) { throw "Maven failed. See $qa/$log.log" }
}

function Invoke-Baseline {
    [xml]$result = Get-Content -Raw -LiteralPath 'target/surefire-reports/TEST-com.beautyshop.ai.OpenAi04WebsiteTest.xml'
    $cp = ($result.testsuite.properties.property | Where-Object name -eq 'java.class.path').value
    if (!$cp -or !$cp.Contains('target')) { throw 'Cannot resolve the test runtime classpath.' }
    # Put baseline Spring classes and templates ahead of the compiled test classpath.
    $base = Join-Path $qa 'BOOT-INF/classes'
    $jars = $cp -split ';' | Where-Object { $_ -notmatch '[/\\]target[/\\]classes$' }
    $engine = $jars | Where-Object { $_ -match 'junit-platform-engine-[^/\\]+\.jar$' } | Select-Object -First 1
    $junitLauncher = $engine.Replace('junit-platform-engine', 'junit-platform-launcher')
    if (!(Test-Path -LiteralPath $junitLauncher)) { throw 'JUnit launcher is missing from Maven cache.' }
    $cp = ($jars + $junitLauncher) -join ';'
    $launcher = Join-Path $qa 'BaselineLauncher.java'
    @'
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

class BaselineLauncher {
    public static void main(String[] args) {
        var launcher = LauncherFactory.create();
        var summary = new SummaryGeneratingListener();
        launcher.registerTestExecutionListeners(summary);
        launcher.execute(LauncherDiscoveryRequestBuilder.request().selectors(
            DiscoverySelectors.selectClass("com.beautyshop.ai.OpenAi04WebsiteTest")).build());
        var output = new java.io.PrintWriter(System.out, true);
        summary.getSummary().printTo(output);
        summary.getSummary().printFailuresTo(output);
        System.exit(summary.getSummary().getTestsSucceededCount() == 1 ? 0 : 1);
    }
}
'@ | Set-Content -Encoding ASCII -LiteralPath $launcher
    $argFile = Join-Path $qa 'baseline.args'
    $argContent = '-cp "' + "$base;$cp".Replace('\', '/') + '" "' + $launcher.Replace('\', '/') + '"'
    [IO.File]::WriteAllText($argFile, $argContent)
    $ErrorActionPreference = 'Continue'
    & $java "@$argFile" *> (Join-Path $qa 'baseline.log')
    $code = $LASTEXITCODE
    Select-String -LiteralPath (Join-Path $qa 'baseline.log') -Pattern '^PASS phase|tests successful|tests failed' | ForEach-Object { $_.Line }
    if ($code) { throw "Baseline fixture failed. See $qa/baseline.log" }
}

function Invoke-Fixture([scriptblock]$run) {
    $data = Join-Path $qa ('db-' + [guid]::NewGuid().ToString('N'))
    $probe = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
    $probe.Start()
    $port = $probe.LocalEndpoint.Port
    $probe.Stop()
    $secret = [guid]::NewGuid().ToString('N')
    & "$MariaBin/mariadb-install-db.exe" "--datadir=$data" "--password=$secret" "--port=$port" --silent | Out-Null
    if ($LASTEXITCODE) { throw 'Could not initialize private MariaDB fixture.' }
    $server = Start-Process "$MariaBin/mariadbd.exe" -WindowStyle Hidden -PassThru -ArgumentList @(
        ('--defaults-file="' + (Join-Path $data 'my.ini') + '"'), '--bind-address=127.0.0.1', '--console'
    ) -RedirectStandardOutput "$data/stdout.log" -RedirectStandardError "$data/stderr.log"
    try {
        $env:MYSQL_PWD = $secret
        $client = @('--skip-ssl','--protocol=tcp','--host=127.0.0.1',"--port=$port",'--user=root')
        $actual = $null
        for ($i=0; $i -lt 80 -and !$actual -and !$server.HasExited; $i++) {
            try { $actual = & "$MariaBin/mariadb.exe" @client --batch --skip-column-names --execute='SELECT @@datadir' 2>$null } catch {}
            if (!$actual) { Start-Sleep -Milliseconds 250 }
        }
        if (!$actual -or (Get-Item -LiteralPath $actual).FullName.TrimEnd('\') -ne $data) {
            throw 'MariaDB data directory did not match the private fixture.'
        }
        & "$MariaBin/mariadb.exe" @client '--execute=CREATE DATABASE openai04_qa CHARACTER SET utf8mb4; CREATE DATABASE openai04_adapter CHARACTER SET utf8mb4; CREATE DATABASE openai04_ollama CHARACTER SET utf8mb4; CREATE DATABASE openai04_native CHARACTER SET utf8mb4;'
        if ($LASTEXITCODE) { throw 'Could not create fixture schemas.' }
        $env:DB_USER = 'root'
        $env:DB_PASSWORD = $secret
        $env:SPRING_PROFILES_ACTIVE = 'dev'
        $env:SPRING_FLYWAY_ENABLED = 'true'
        $env:SPRING_JPA_HIBERNATE_DDL_AUTO = 'validate'
        $env:MONGODB_URI = 'mongodb://127.0.0.1:1/openai04?serverSelectionTimeoutMS=1000'
        $env:APP_ACCOUNT_MAIL_ENABLED = 'false'
        $env:APP_AI_OPENAI_API_KEY = ''
        & $run
    } finally {
        if (!$server.HasExited) { & "$MariaBin/mariadb-admin.exe" @client shutdown | Out-Null }
    }
}

Invoke-Fixture {
    $env:DB_URL = "jdbc:mariadb://127.0.0.1:$port/openai04_qa"
    if ($Capture) { $env:OPENAI04_CAPTURE = 'after' }
    Invoke-Maven 'OpenAi04WebsiteTest' 'website'
    Remove-Item Env:OPENAI04_CAPTURE -ErrorAction SilentlyContinue
    $env:QA_VECTOR_NATIVE = 'true'
    $env:DB_URL = "jdbc:mariadb://127.0.0.1:$port/openai04_native"
    Invoke-Maven 'VectorMariaDbTest' 'native'
    $env:QA_VECTOR_NATIVE = 'false'
    Invoke-Maven 'VectorMariaDbTest' 'json'
    Remove-Item Env:QA_VECTOR_NATIVE
    if ($SkipProviderRegression) { return }
    $env:QA_OPENAI_WEBSITE = 'true'
    $env:DB_URL = "jdbc:mariadb://127.0.0.1:$port/openai04_adapter"
    Invoke-Maven 'OpenAiWebsiteTest' 'adapter'
    Remove-Item Env:QA_OPENAI_WEBSITE
    $env:P01_MARIADB_TEST = 'true'
    $env:DB_URL = "jdbc:mariadb://127.0.0.1:$port/openai04_ollama"
    Invoke-Maven 'TuVanRag_MariaDb_Test' 'ollama'
    Remove-Item Env:P01_MARIADB_TEST
}
if ($BaselineJar) {
    Invoke-Fixture {
        $env:DB_URL = "jdbc:mariadb://127.0.0.1:$port/openai04_qa"
        $env:OPENAI04_CAPTURE = 'before'
        Invoke-Baseline
        Remove-Item Env:OPENAI04_CAPTURE
    }
}
"Logs: $qa"
