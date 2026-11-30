$ErrorActionPreference='Stop'
$imported=[Collections.Generic.List[string]]::new()
. ./scripts/local-env.ps1
Import-BeautyShopLocalEnv (Join-Path (Get-Location) '.env') $imported
$db=Get-BeautyShopDemoDatabase
$env:MYSQL_PWD=$env:DB_PASSWORD
$client=Get-ChildItem 'C:/Program Files/MariaDB*/bin/mariadb.exe'|Select -First 1
& $client.FullName --protocol=TCP --host=127.0.0.1 --skip-ssl ("--port="+$db.Port) ("--user="+$db.User) ("--database="+$db.Database) --batch '--execute=select b.sku,b.ma_san_pham from bien_the_san_pham b join san_pham s using(ma_san_pham) where s.dang_hoat_dong and b.dang_hoat_dong order by b.sku' | Set-Content docs/qa/IMG-38/active-skus.tsv
