$base=$env:DB_URL.Substring(0,$env:DB_URL.LastIndexOf('/')+1)
$bin='C:/Program Files/MariaDB 12.2/bin/mariadb.exe'
$names=@('refund_fresh','refund_upgrade','auth_02_test','auth_02_v5','auth_02_v6','beautyshop_demo_setup','beautyshop_demo_setup_unmanaged','beautyshop_demo_setup_drift','beautyshop_demo_setup_v17','beautyshop_demo_setup_v18','beautyshop_demo_setup_v19_sku')
foreach($v in @(1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,20,21)){$names+="beautyshop_demo_setup_v$v"}
$query=($names | ForEach-Object {"CREATE DATABASE $_ CHARACTER SET utf8mb4;"}) -join ' '
& $bin --no-defaults --skip-ssl --protocol=tcp --host=127.0.0.1 --port=33491 --user=root -e $query
if($LASTEXITCODE){throw 'Migration fixtures not created'}
$env:REFUND_MIGRATION_FIXTURE='true'
$env:REFUND_FRESH_URL=$base+'refund_fresh'
$env:REFUND_UPGRADE_URL=$base+'refund_upgrade'
$env:LOCAL_BOOTSTRAP_MIGRATION_FIXTURE='true'
$env:SKU_AUTO_CODE_MIGRATION_FIXTURE='true'
$env:PRODUCT_IMAGE_MIGRATION_FIXTURE='true'
$env:DB_URL=$base+'beautyshop_demo_setup'
