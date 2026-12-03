$base=$env:DB_URL.Substring(0,$env:DB_URL.LastIndexOf('/')+1)
& 'C:/Program Files/MariaDB 12.2/bin/mariadb.exe' --no-defaults --skip-ssl --protocol=tcp --host=127.0.0.1 --port=33491 --user=root -e 'CREATE DATABASE openai04_qa CHARACTER SET utf8mb4;'
if($LASTEXITCODE){throw 'OpenAI QA fixture not created'}
$env:DB_URL=$base+'openai04_qa'
