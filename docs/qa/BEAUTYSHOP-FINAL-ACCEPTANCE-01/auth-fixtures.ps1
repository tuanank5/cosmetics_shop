$base=$env:DB_URL.Substring(0,$env:DB_URL.LastIndexOf('/')+1)
& 'C:/Program Files/MariaDB 12.2/bin/mariadb.exe' --no-defaults --skip-ssl --protocol=tcp --host=127.0.0.1 --port=33491 --user=root -e 'CREATE DATABASE auth_02_v5 CHARACTER SET utf8mb4; CREATE DATABASE auth_02_v6 CHARACTER SET utf8mb4; CREATE DATABASE auth_02_test CHARACTER SET utf8mb4;'
if($LASTEXITCODE){throw 'Auth QA creation failed'}
$env:DB_URL=$base+'auth_02_test'
$env:AUTH_02_MIGRATION_FIXTURE='true'
