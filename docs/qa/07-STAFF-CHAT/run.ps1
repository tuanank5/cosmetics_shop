$fixture=Get-Content -Raw -Encoding utf8 docs/qa/CART-01/run-fixture.ps1
$fixture=$fixture.Replace('C:/Program Files/Java/jdk-21.0.13.10002-hotspot/bin/java.exe', "$env:JAVA_HOME/bin/java.exe").Replace('33381','33407').Replace('18096','18407').Replace('$i -lt 40','$i -lt 110')
$env:SUPPORT_ALLOWED_ORIGINS='http://127.0.0.1:18407'
$entry='& node docs/qa/CART-01/browser-check.mjs $site $scratch'
& ([scriptblock]::Create($fixture.Replace($entry,(Get-Content -Raw -Encoding utf8 docs/qa/07-STAFF-CHAT/check.ps1))))
