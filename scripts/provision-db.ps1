[CmdletBinding()]
param(
    [string]$AdminUser = 'root',
    [string]$Client = 'mariadb'
)

$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'local-env.ps1')
$imported = [Collections.Generic.List[string]]::new()
$previousPassword = [Environment]::GetEnvironmentVariable('MYSQL_PWD')
try {
    Import-BeautyShopLocalEnv (Join-Path $PSScriptRoot '../.env') $imported
    $url = Get-BeautyShopLocalDatabaseUrl
    if ($url -cnotmatch '^jdbc:mariadb://(?:localhost|127\.0\.0\.1)(?::([0-9]{1,5}))?/([A-Za-z0-9_]{1,64})$') {
        throw 'Provisioning requires a loopback DB_URL with a schema and no query parameters.'
    }
    $port = if ($Matches[1]) { [int]$Matches[1] } else { 3306 }
    $schema = $Matches[2]
    if ($port -lt 1 -or $port -gt 65535) { throw 'Invalid MariaDB port.' }
    $maria = Get-Command $Client -CommandType Application
    if ([string]::IsNullOrEmpty($env:BEAUTYSHOP_DB_ADMIN_PASSWORD)) {
        throw 'Set BEAUTYSHOP_DB_ADMIN_PASSWORD for this provisioning process.'
    }
    $env:MYSQL_PWD = $env:BEAUTYSHOP_DB_ADMIN_PASSWORD
    $options = @('--no-defaults', '--skip-ssl', '--protocol=tcp', '--host=127.0.0.1', "--port=$port",
        "--user=$AdminUser", '--batch', '--skip-column-names')
    $metadata = & $maria.Source @options --execute="SELECT VERSION(), COLLATION(CONVERT('' USING utf8mb4)), EXISTS(SELECT 1 FROM information_schema.SCHEMATA WHERE SCHEMA_NAME='$schema')"
    if ($LASTEXITCODE -ne 0) { throw 'Could not inspect MariaDB.' }
    $version, $collation, $exists = $metadata -split "`t"
    if ($version -notmatch 'MariaDB' -or $collation -cnotmatch '^utf8mb4_[a-z0-9_]+$') {
        throw 'Could not determine the effective MariaDB utf8mb4 collation.'
    }
    if ($exists -ne '0') { throw "Schema $schema already exists. Choose a new name or consult the Flyway runbook." }
    # CREATE without IF NOT EXISTS also fails if another process creates the schema first.
    & $maria.Source @options --execute="CREATE DATABASE ``$schema`` CHARACTER SET utf8mb4 COLLATE $collation"
    if ($LASTEXITCODE -ne 0) { throw 'Schema creation failed.' }
    Write-Output "Created $schema on $version with utf8mb4 / $collation. See docs/deployment/01-local-db-and-flyway.md for schema-scoped grants."
} finally {
    [Environment]::SetEnvironmentVariable('MYSQL_PWD', $previousPassword)
    Clear-BeautyShopLocalEnv $imported
}
