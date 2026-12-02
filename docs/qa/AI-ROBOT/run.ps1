$ErrorActionPreference = 'Stop'
$env:JAVA_HOME = Split-Path (Split-Path (Get-Command java).Source)
$env:OPENAI_API_KEY = ''
$fixture = Get-Content -Raw -Encoding utf8 docs/qa/CART-01/run-fixture.ps1
$fixture = $fixture.Replace('C:/Program Files/Java/jdk-21.0.13.10002-hotspot/bin/java.exe', "$env:JAVA_HOME/bin/java.exe").Replace('33381', '33436').Replace('18096', '18436').Replace('$i -lt 40', '$i -lt 120')
$check = Get-Content -Raw -Encoding utf8 docs/qa/05-AI-CHATBOX/check.ps1
$check = $check.Replace('& node docs/qa/05-AI-CHATBOX/browser.mjs $site', '& py docs/qa/AI-ROBOT/browser.py $site')
& ([scriptblock]::Create($fixture.Replace('& node docs/qa/CART-01/browser-check.mjs $site $scratch', $check)))
