$dir=Join-Path $PSScriptRoot ('runtime/bson-'+[guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory $dir | Out-Null
$probe=[Net.Sockets.TcpListener]::new([Net.IPAddress]::Loopback,33492);$probe.Start();$probe.Stop()
$mongo=Start-Process (Get-Command mongod.exe).Source -WindowStyle Hidden -PassThru -ArgumentList @('--dbpath',('"'+$dir+'"'),'--bind_ip','127.0.0.1','--port','33492','--wiredTigerCacheSizeGB','0.25') -RedirectStandardOutput (Join-Path $dir 'mongo.log') -RedirectStandardError (Join-Path $dir 'mongo-error.log')
$env:QA_MONGO_PID=[string]$mongo.Id
for($i=0;$i -lt 60;$i++){try{$tcp=[Net.Sockets.TcpClient]::new('127.0.0.1',33492);$tcp.Dispose();break}catch{Start-Sleep -Milliseconds 300}}
$env:QA_BSON_SYNTHETIC='true'
$env:ARCH_01_BSON_PHASE='new-roundtrip'
$env:MONGODB_TEST_URI='mongodb://127.0.0.1:33492/arch_01_copy'
$env:MONGODB_URI=$env:MONGODB_TEST_URI
