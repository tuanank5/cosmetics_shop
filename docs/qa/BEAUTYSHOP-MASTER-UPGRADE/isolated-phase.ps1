param([Parameter(Mandatory=$true)][string]$Phase,
      [Parameter(Mandatory=$true)][string]$Tests,
      [string]$Schema = ('qa_master_' + (Get-Date -Format 'yyyyMMdd_HHmmss')))
$ErrorActionPreference='Stop'
$repo=(& git rev-parse --show-toplevel).Trim()
if ((Resolve-Path .).Path -ne (Resolve-Path $repo).Path) { throw 'Run from repository root.' }
$qa=Join-Path $repo 'docs/qa/BEAUTYSHOP-MASTER-UPGRADE'
$data=Join-Path $qa ('runtime/' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $data | Out-Null
$bin='C:/Program Files/MariaDB 12.2/bin'
$port=33392
$probe=[Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback,$port)
$probe.Start()
$probe.Stop()
$secret=[guid]::NewGuid().ToString('N')
& "$bin/mariadb-install-db.exe" "--datadir=$data" "--password=$secret" "--port=$port" --silent | Out-Null
if ($LASTEXITCODE) { throw 'QA MariaDB init failed.' }
$db=Start-Process "$bin/mariadbd.exe" -WindowStyle Hidden -PassThru -ArgumentList @(
    ('--defaults-file="' + (Join-Path $data 'my.ini') + '"'),'--bind-address=127.0.0.1','--console'
) -RedirectStandardOutput (Join-Path $qa "$Phase-db.log") -RedirectStandardError (Join-Path $qa "$Phase-db-error.log")
try {
    $ready=$false
    for ($i=0; $i -lt 60; $i++) {
        try { $client=[Net.Sockets.TcpClient]::new('127.0.0.1',$port); $client.Dispose(); $ready=$true; break }
        catch { Start-Sleep -Milliseconds 300 }
    }
    if (!$ready) { throw 'QA MariaDB did not start.' }
    $env:MYSQL_PWD=$secret
    & "$bin/mariadb.exe" --no-defaults --skip-ssl --protocol=tcp --host=127.0.0.1 "--port=$port" --user=root --execute='CREATE DATABASE refund_evidence;'
    if ($LASTEXITCODE) { throw 'Independent QA evidence schema creation failed.' }
    $env:QA_DB_USER='root'
    $env:QA_DB_PASSWORD=$secret
    & powershell -NoProfile -File (Join-Path $qa 'run-phase.ps1') -Phase $Phase -Tests $Tests -Schema $Schema -Port $port
    $result=$LASTEXITCODE
} finally {
    if ($db -and !$db.HasExited) { Stop-Process -Id $db.Id }
    $env:QA_DB_PASSWORD=$null
    $env:MYSQL_PWD=$null
}
exit $result
