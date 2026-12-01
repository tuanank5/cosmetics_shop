$ErrorActionPreference='Stop'
$tag=[guid]::NewGuid().ToString('N').Substring(0,8)
$redis=docker run -d --name "beautyshop-ui-redis-$tag" -p '127.0.0.1::6379' redis:7-alpine
if ($LASTEXITCODE) {throw 'QA Redis did not start'}
try {
    $mail=docker run -d --name "beautyshop-ui-mail-$tag" -p '127.0.0.1::1025' -p '127.0.0.1::8025' axllent/mailpit:v1.27
    if ($LASTEXITCODE) {throw 'QA Mailpit did not start'}
    $redisPort=(docker port $redis 6379/tcp).Split(':')[-1]
    $smtpPort=(docker port $mail 1025/tcp).Split(':')[-1]
    $mailPort=(docker port $mail 8025/tcp).Split(':')[-1]
    $env:QA09_MAILPIT_URL="http://127.0.0.1:$mailPort"
    $env:SUPPORT_ALLOWED_ORIGINS='http://127.0.0.1:18409'
    $env:SHOP_PREVIEW_ENABLED='true'
    $fixture=Get-Content -Raw -Encoding utf8 docs/qa/CART-01/run-fixture.ps1
    $fixture=$fixture.Replace('C:/Program Files/Java/jdk-21.0.13.10002-hotspot/bin/java.exe', "$env:JAVA_HOME/bin/java.exe").Replace('33381','33409').Replace('18096','18409').Replace('$i -lt 40','$i -lt 110')
    $fixture=$fixture.Replace('$env:REDIS_PORT = ''1''',('$env:REDIS_PORT = '+$redisPort)).Replace('$env:MAIL_PORT = ''1''',('$env:MAIL_PORT = '+$smtpPort))
    $fixture=$fixture.Replace("'--app.ai.enabled=false'","'--app.ai.enabled=false','--app.ai.vector.native=true'")
    $entry='& node docs/qa/CART-01/browser-check.mjs $site $scratch'
    & ([scriptblock]::Create($fixture.Replace($entry,(Get-Content -Raw -Encoding utf8 docs/qa/09-INTEGRATION/check.ps1))))
} finally {
    if ($mail) { docker stop $mail | Out-Null }
    docker stop $redis | Out-Null
}
