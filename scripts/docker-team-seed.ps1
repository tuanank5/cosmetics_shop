[CmdletBinding()]
param(
    [Parameter(Position = 0)]
    [ValidateSet('catalog', 'full')]
    [string] $Mode = 'catalog'
)

$ErrorActionPreference = 'Stop'
if (!$env:TEAM_DB_PASSWORD) { throw 'Set TEAM_DB_PASSWORD in .env.team.' }
$env:DB_PASSWORD = $env:TEAM_DB_PASSWORD
$target = @{
    Database = $env:TEAM_DB_NAME
    User = $env:TEAM_DB_USER
    Client = 'mariadb'
    DockerTeam = $true
}

& (Join-Path $PSScriptRoot 'internal/seed-demo-catalog.ps1') @target
if ($Mode -eq 'full') {
    & (Join-Path $PSScriptRoot 'seed-demo-orders.ps1') @target
}
