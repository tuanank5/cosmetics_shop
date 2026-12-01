$fixture=Get-Content -Raw -Encoding utf8 docs/qa/CART-01/run-fixture.ps1
$fixture=$fixture.Replace('C:/Program Files/Java/jdk-21.0.13.10002-hotspot/bin/java.exe', "$env:JAVA_HOME/bin/java.exe").Replace('33381','33406').Replace('18096','18406').Replace('$i -lt 40','$i -lt 110').Replace("'--spring.profiles.active=dev'","'--spring.profiles.active=prod','--app.shop.policies-approved=true'")
& ([scriptblock]::Create($fixture.Replace('& node docs/qa/CART-01/browser-check.mjs $site $scratch','& node docs/qa/06-SHOP/browser.mjs $site')))
