[CmdletBinding()]
param([int]$Port = 18090)

$ErrorActionPreference = 'Stop'
$repo = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
$imported = [Collections.Generic.List[string]]::new()
$previousMysqlPassword = $env:MYSQL_PWD
Push-Location $repo
try {
    if (!(Test-Path -LiteralPath 'target/ui02-accordion-build/beautyshop-0.0.1-SNAPSHOT.jar')) {
        throw 'Run verify-maven.ps1 successfully before starting the preview.'
    }
    . (Join-Path $repo 'scripts/local-env.ps1')
    Import-BeautyShopLocalEnv (Join-Path $repo '.env') $imported
    $database = Get-BeautyShopDemoDatabase
    $client = Get-ChildItem 'C:/Program Files/MariaDB*/bin/mariadb.exe' | Select-Object -First 1
    if (!$client) { throw 'MariaDB client unavailable.' }
    $env:MYSQL_PWD = $env:DB_PASSWORD
    $version = & $client.FullName --protocol=TCP --host=127.0.0.1 --skip-ssl `
        ("--port=" + $database.Port) ("--user=" + $database.User) ("--database=" + $database.Database) `
        --batch --skip-column-names '--execute=SELECT version FROM flyway_schema_history WHERE success=1 ORDER BY installed_rank DESC LIMIT 1;'
    if ($LASTEXITCODE -ne 0 -or "$version".Trim() -ne '16') {
        throw 'UI-02 only previews an existing demo schema at V16; it does not upgrade a database.'
    }
    $env:MYSQL_PWD = $previousMysqlPassword
    'Existing demo schema: V16; Flyway enabled with target 16; JPA validate.' |
        Set-Content -Encoding UTF8 (Join-Path $PSScriptRoot 'dev-preflight.txt')
    $env:DB_URL = 'jdbc:mariadb://127.0.0.1:' + $database.Port + '/' + $database.Database
    $java = 'C:/Program Files/Eclipse Adoptium/jdk-21.0.13.9-hotspot/bin/java.exe'
    $ErrorActionPreference = 'Continue'
    & $java ('-Djava.io.tmpdir=' + (Join-Path $PSScriptRoot 'runtime')) -jar `
        target/ui02-accordion-build/beautyshop-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev `
        --server.address=127.0.0.1 ("--server.port=" + $Port) --spring.flyway.target=16 `
        --app.account.mail-enabled=false --app.payment.momo.enabled=false --app.ai.enabled=false `
        --app.history.enabled=false --app.history.cleanup-enabled=false --app.notify.sending-enabled=false `
        *> (Join-Path $PSScriptRoot 'dev.log')
} finally {
    $env:MYSQL_PWD = $previousMysqlPassword
    Clear-BeautyShopLocalEnv $imported
    Pop-Location
}
