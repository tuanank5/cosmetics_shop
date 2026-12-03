[CmdletBinding()]
param(
    [string]$MariaBin,
    [switch]$FixtureOnly,
    [switch]$ManualPostman
)

$ErrorActionPreference = 'Stop'
$root = (& git -C $PSScriptRoot rev-parse --show-toplevel).Trim()
if ($LASTEXITCODE -ne 0) { throw 'Cannot resolve the BeautyShop repository.' }
Push-Location -LiteralPath $root
$savedEnvironment = @{}
$db = $null
$web = $null
$failed = $false
$started = Get-Date
$runId = $started.ToString('yyyyMMdd-HHmmss') + '-' + [guid]::NewGuid().ToString('N').Substring(0,8)
$qa = Join-Path $root "docs/qa/QA-WWW/run-$runId"
$work = Join-Path $root "target/qa-www-$runId"
$tools = Join-Path $root 'target/qa-www-tools'
$null = New-Item -ItemType Directory -Force $qa,$work,"$work/tmp"
$phases = [ordered]@{ baseline='SKIP'; package='SKIP'; mariaDb='SKIP'; collection='SKIP'; newman='SKIP' }

function Set-RunEnv([string]$name, [string]$value) {
    if (!$savedEnvironment.ContainsKey($name)) {
        $savedEnvironment[$name] = [Environment]::GetEnvironmentVariable($name, 'Process')
    }
    [Environment]::SetEnvironmentVariable($name, $value, 'Process')
}

function Free-Port {
    $listener = [Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback, 0)
    $listener.Start()
    try { $listener.LocalEndpoint.Port } finally { $listener.Stop() }
}

function Wait-Endpoint($process, [string]$address) {
    for ($attempt = 0; $attempt -lt 150 -and !$process.HasExited; $attempt++) {
        try {
            if ($address -match '^http') {
                $null = Invoke-WebRequest -UseBasicParsing $address -TimeoutSec 2
            } else {
                $client = [Net.Sockets.TcpClient]::new('127.0.0.1', [int]$address)
                $client.Dispose()
            }
            return
        } catch { Start-Sleep -Milliseconds 400 }
    }
    throw "Fixture endpoint did not become ready. See $work."
}

function Invoke-Maven([string]$phase, [string[]]$options) {
    $log = Join-Path $work "$phase.log"
    $suffix = "$runId-$phase"
    $oldPreference = $ErrorActionPreference
    try {
        $ErrorActionPreference = 'Continue'
        & $maven -B -ntp "-Dsurefire.reportNameSuffix=$suffix" @options *> $log
        $code = $LASTEXITCODE
    } finally { $ErrorActionPreference = $oldPreference }

    $evidence = Select-String -LiteralPath $log -Pattern '^\[(INFO|WARNING|ERROR)\] Tests run:|^\[INFO\] BUILD '
    $evidence.Line | Set-Content -Encoding UTF8 -LiteralPath (Join-Path $qa "$phase.txt")
    $evidence | Select-Object -Last 2 | ForEach-Object Line | Write-Host
    $cases = @(Get-ChildItem -Path "target/surefire-reports/TEST-*-$suffix.xml" -ErrorAction SilentlyContinue | ForEach-Object {
        [xml]$suite = Get-Content -LiteralPath $_.FullName -Raw -Encoding UTF8
        foreach ($case in $suite.testsuite.testcase) {
            if (!$case) { continue }
            $status = if ($case.failure -or $case.error) { 'FAIL' } elseif ($case.skipped) { 'SKIP' } else { 'PASS' }
            $suffixPattern = '\s*\(' + [regex]::Escape($suffix) + '\)$'
            [pscustomobject]@{ Class = ($case.classname -replace $suffixPattern, ''); Method = $case.name; Result = $status }
        }
    })
    if ($cases.Count) {
        $cases | Export-Csv -NoTypeInformation -Encoding UTF8 -LiteralPath (Join-Path $qa "$phase-junit.csv")
    }
    return $code
}

function Record-Phase([string]$phase, [int]$code) {
    if ($code -eq 0) { $phases[$phase] = 'PASS' } else {
        $phases[$phase] = 'FAIL'
        $script:failed = $true
    }
}

try {
    # Inherited app settings are deliberately absent from the fixture and default Maven tests.
    $testSwitches = @(Get-ChildItem -Path src/test -Recurse -Filter *.java | Select-String 'EnabledIfEnvironmentVariable\(named\s*=\s*"([^"]+)"' |
        ForEach-Object { $_.Matches[0].Groups[1].Value })
    Get-ChildItem Env: | Where-Object {
        $_.Name -in $testSwitches -or $_.Name -match '^(SPRING_|DB_|MONGO|REDIS|MAIL_|MYSQL_|MOMO|OAUTH|GOOGLE_|GITHUB_|OPENAI|AI_|OLLAMA|APP_|AUTH_|ACCOUNT_MAIL|NOTIFY_|PROMO_|REFUND_|P01_|P23_|JAVA_TOOL_OPTIONS$|JDK_JAVA_OPTIONS$|_JAVA_OPTIONS$|MAVEN_ARGS$|MAVEN_OPTS$|NODE_OPTIONS$)'
    } | ForEach-Object { Set-RunEnv $_.Name $null }
    Set-RunEnv 'TEMP' "$work/tmp"
    Set-RunEnv 'TMP' "$work/tmp"
    Set-RunEnv 'AI_ENABLED' 'false'
    Set-RunEnv 'MOMO_ENABLED' 'false'
    Set-RunEnv 'ACCOUNT_MAIL_ENABLED' 'false'
    Set-RunEnv 'NOTIFY_SENDING_ENABLED' 'false'
    Set-RunEnv 'APP_PROMO_EMAIL_ENABLED' 'false'
    Set-RunEnv 'MONGODB_URI' 'mongodb://127.0.0.1:1/qa_www_http?serverSelectionTimeoutMS=500'
    Set-RunEnv 'MONGODB_TEST_URI' 'mongodb://127.0.0.1:1/qa_www_it?serverSelectionTimeoutMS=500'
    Set-RunEnv 'REDIS_PORT' '1'
    Set-RunEnv 'MAIL_HOST' '127.0.0.1'
    Set-RunEnv 'MAIL_PORT' '1'
    Set-RunEnv 'APP_UPLOADS_SKU_DIR' "$work/uploads"
    $java = (Get-Command java.exe).Source
    $maven = (Get-Command mvn.cmd).Source
    Set-RunEnv 'JAVA_HOME' (Split-Path (Split-Path $java))
    if (!$FixtureOnly -and !$ManualPostman) {
        Record-Phase baseline (Invoke-Maven baseline @('test'))
    }
    $packageCode = Invoke-Maven package @('-DskipTests','package')
    Record-Phase package $packageCode

    if (!$ManualPostman) {
        try {
            $node = (Get-Command node.exe).Source
            $npm = (Get-Command npm.cmd).Source
            Set-RunEnv 'npm_config_cache' (Join-Path $root 'target/qa-www-npm-cache')
            if (!(Test-Path "$tools/node_modules/newman") -or !(Test-Path "$tools/node_modules/ajv-draft-04")) {
                & $npm install --prefix $tools --ignore-scripts --no-audit --no-fund newman@6.2.1 ajv-draft-04@1.0.0
                if ($LASTEXITCODE -ne 0) { throw 'Newman/Ajv installation failed.' }
            }
            if (!(Test-Path "$tools/collection-schema.json")) {
                Invoke-WebRequest -UseBasicParsing -Uri 'https://schema.getpostman.com/json/collection/v2.1.0/collection.json' -OutFile "$tools/collection-schema.json"
            }
            Set-RunEnv 'QA_WWW_TOOL_DIR' $tools
            & $node docs/qa/QA-WWW/run-newman.cjs --validate
            Record-Phase collection $LASTEXITCODE
        } catch {
            Write-Warning "Collection validation unavailable. $($_.Exception.Message)"
            $failed = $true
        }
    }

    if (!$MariaBin) {
        $localMaria = Get-Command mariadbd.exe -ErrorAction SilentlyContinue
        $MariaBin = if ($localMaria) { Split-Path $localMaria.Source } else {
            (Get-ChildItem "$env:ProgramFiles/MariaDB */bin/mariadbd.exe" -ErrorAction SilentlyContinue |
                Sort-Object FullName -Descending | Select-Object -First 1).DirectoryName
        }
    }
    if (!$MariaBin -or !(Test-Path "$MariaBin/mariadb-install-db.exe")) {
        Write-Warning 'MariaDB Windows binaries are missing. Install MariaDB or pass -MariaBin.'
        $failed = $true
    } elseif ($packageCode -eq 0) {
        $dbPort = Free-Port
        $webPort = Free-Port
        while ($webPort -eq $dbPort) { $webPort = Free-Port }
        $site = "http://127.0.0.1:$webPort"
        $dbPassword = [guid]::NewGuid().ToString('N')
        & "$MariaBin/mariadb-install-db.exe" "--datadir=$work/db" "--password=$dbPassword" "--port=$dbPort" --silent | Out-Null
        if ($LASTEXITCODE -ne 0) { throw 'Disposable MariaDB initialization failed.' }
        $db = Start-Process "$MariaBin/mariadbd.exe" -WindowStyle Hidden -PassThru -ArgumentList @(
            ('--defaults-file="' + "$work/db/my.ini" + '"'), '--bind-address=127.0.0.1', '--console'
        ) -RedirectStandardOutput "$work/db.log" -RedirectStandardError "$work/db-error.log"
        Wait-Endpoint $db "$dbPort"
        Set-RunEnv 'MYSQL_PWD' $dbPassword
        $sqlOptions = @('--no-defaults','--skip-ssl','--protocol=tcp','--host=127.0.0.1',"--port=$dbPort",'--user=root',
            '--batch','--skip-column-names','--skip-print-query-on-error')
        'CREATE DATABASE qa_www_it CHARACTER SET utf8mb4; CREATE DATABASE qa_www_http CHARACTER SET utf8mb4;' |
            & "$MariaBin/mariadb.exe" @sqlOptions
        if ($LASTEXITCODE -ne 0) { throw 'Disposable database creation failed.' }
        Set-RunEnv 'DB_USER' 'root'
        Set-RunEnv 'DB_PASSWORD' $dbPassword
        Set-RunEnv 'AUTH_PUBLIC_URL' $site
        if (!$ManualPostman -and !$FixtureOnly) {
            Set-RunEnv 'DB_URL' "jdbc:mariadb://127.0.0.1:$dbPort/qa_www_it"
            Set-RunEnv 'P01_MARIADB_TEST' 'true'
            $suites = 'DonHangCOD_MariaDb_Test,AdminOrderList_MariaDb_Test,CuaHang_MariaDb_Test,Momo_MariaDb_Test,PhieuGiamGia_MariaDb_Test,ThongKe_MariaDb_Test'
            Record-Phase mariaDb (Invoke-Maven mariaDb @("-Dtest=$suites",'test'))
            Set-RunEnv 'P01_MARIADB_TEST' $null
        }

        if ($ManualPostman -or $phases.collection -eq 'PASS') {
            Set-RunEnv 'DB_URL' "jdbc:mariadb://127.0.0.1:$dbPort/qa_www_http"
            $null = New-Item -ItemType Directory -Force "$work/product-images"
            Set-RunEnv 'BEAUTYSHOP_PRODUCT_IMAGES_DIR' "$work/product-images"
            $jar = Join-Path $work 'beautyshop-test.jar'
            Copy-Item -LiteralPath 'target/beautyshop-0.0.1-SNAPSHOT.jar' -Destination $jar
            $web = Start-Process $java -WindowStyle Hidden -PassThru -ArgumentList @(
                '-Xmx512m', '-jar', ('"' + $jar + '"'), "--server.port=$webPort", '--server.address=127.0.0.1',
                '--spring.profiles.active=dev', '--app.payment.momo.enabled=true', '--app.payment.momo.mode=mock'
            ) -RedirectStandardOutput "$work/web.log" -RedirectStandardError "$work/web-error.log"
            Wait-Endpoint $web "$site/login"
            $password = [guid]::NewGuid().ToString('N')
            if ($ManualPostman) {
                $secure = Read-Host 'Choose a temporary password (12-72 UTF-8 bytes) for the three QA accounts' -AsSecureString
                try { $password = [Net.NetworkCredential]::new('', $secure).Password } finally { $secure.Dispose() }
                if ($password.Length -lt 12 -or [Text.Encoding]::UTF8.GetByteCount($password) -gt 72) {
                    throw 'Invalid fixture password length.'
                }
            }
            Set-RunEnv 'QA_WWW_PASSWORD' $password
            Set-RunEnv 'QA_WWW_SITE' $site
            Add-Type -AssemblyName System.IO.Compression.FileSystem
            $zip = [IO.Compression.ZipFile]::OpenRead($jar)
            try {
                $crypto = $zip.Entries | Where-Object FullName -Match '^BOOT-INF/lib/spring-security-crypto-[^/]+\.jar$' | Select-Object -First 1
                $cryptoPath = Join-Path $work 'fixture-crypto.jar'
                [IO.Compression.ZipFileExtensions]::ExtractToFile($crypto, $cryptoPath)
            } finally { $zip.Dispose() }
            $hash = & $java -cp $cryptoPath docs/qa/QA-WWW/FixtureHash.java
            if ($LASTEXITCODE -ne 0 -or $hash -notmatch '^\$2[aby]\$[0-9]{2}\$[./A-Za-z0-9]{53}$') { throw 'Fixture hash generation failed.' }
            $seed = Get-Content -LiteralPath 'docs/qa/QA-WWW/seed.sql' -Raw -Encoding UTF8
            $seed.Replace('__FIXTURE_HASH__', $hash) | & "$MariaBin/mariadb.exe" @sqlOptions qa_www_http
            if ($LASTEXITCODE -ne 0) { throw 'HTTP fixture seed failed.' }
            if ($ManualPostman) {
                Write-Host "QA baseUrl = $site. Set qaFixture=true and use the password supplied at the prompt."
                $null = Read-Host 'Press Enter when finished with Postman to dispose of the fixture'
            } else {
                & $node docs/qa/QA-WWW/run-newman.cjs (Join-Path $qa 'newman.json')
                Record-Phase newman $LASTEXITCODE
            }
        }
    }
} catch {
    Write-Warning $_.Exception.Message
    $failed = $true
} finally {
    foreach ($process in @($web, $db)) {
        if ($process -and !$process.HasExited) {
            Stop-Process -Id $process.Id -ErrorAction SilentlyContinue
            $process.WaitForExit(5000) | Out-Null
        }
    }
    # Delete only the unique database directory created by this run.
    $dbDirectory = Get-Item -LiteralPath "$work/db" -ErrorAction SilentlyContinue
    if ($dbDirectory) {
        $expected = [IO.Path]::GetFullPath((Join-Path $root "target/qa-www-$runId/db"))
        if ($dbDirectory.FullName -eq $expected -and !$dbDirectory.Attributes.HasFlag([IO.FileAttributes]::ReparsePoint)) {
            Remove-Item -LiteralPath $dbDirectory.FullName -Recurse -Force -ErrorAction SilentlyContinue
            if (Test-Path -LiteralPath $dbDirectory.FullName) {
                Write-Warning 'Disposable database cleanup failed.'
                $failed = $true
            }
        }
    }
    foreach ($entry in $savedEnvironment.GetEnumerator()) {
        [Environment]::SetEnvironmentVariable($entry.Key, $entry.Value, 'Process')
    }
    [ordered]@{ started=$started.ToString('o'); finished=(Get-Date).ToString('o'); phases=$phases } |
        ConvertTo-Json | Set-Content -Encoding UTF8 -LiteralPath (Join-Path $qa 'run.json')
    Write-Host "QA evidence: docs/qa/QA-WWW/run-$runId"
    Pop-Location
}
if ($failed) { exit 1 }
