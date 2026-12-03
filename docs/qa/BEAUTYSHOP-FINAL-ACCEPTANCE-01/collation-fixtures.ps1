$base=$env:DB_URL.Substring(0,$env:DB_URL.LastIndexOf('/')+1)
$env:V17_COLLATION_FIXTURE='true'
$env:V17_COLLATION_FIXTURE_URL=$base+'qa_v17_abc123_'
& 'C:/Program Files/MariaDB 12.2/bin/mariadb.exe' --no-defaults --skip-ssl --protocol=tcp --host=127.0.0.1 --port=33491 --user=root -e 'CREATE DATABASE qa_v17_abc123_empty_bad CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; CREATE DATABASE qa_v17_abc123_failed CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; CREATE DATABASE qa_v17_abc123_upgrade CHARACTER SET utf8mb4; CREATE DATABASE core01_qa_20261203_0910 CHARACTER SET utf8mb4;'
if($LASTEXITCODE){throw 'Collation fixtures not created'}
$env:CORE01_FRESH_URL=$base+'core01_qa_20261203_0910'
