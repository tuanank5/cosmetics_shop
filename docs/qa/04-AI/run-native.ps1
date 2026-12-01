$fixture=Get-Content -Raw -Encoding utf8 docs/qa/CART-01/run-fixture.ps1
$fixture=$fixture.Replace('C:/Program Files/Java/jdk-21.0.13.10002-hotspot/bin/java.exe', "$env:JAVA_HOME/bin/java.exe").Replace('33381','33404').Replace('18096','18404').Replace('$i -lt 40','$i -lt 110').Replace("'--app.ai.enabled=false'","'--app.ai.enabled=true','--app.ai.openai.api-key=','--app.ai.vector.native=true'")
$entry='& node docs/qa/CART-01/browser-check.mjs $site $scratch'
$check=Get-Content -Raw -Encoding utf8 docs/qa/04-AI/check-native.ps1
& ([scriptblock]::Create($fixture.Replace($entry,$check)))
