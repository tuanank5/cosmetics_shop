$env:QA_VECTOR_NATIVE='true'
mvn -B "-Dtest=VectorMariaDbTest" test | Select-String 'Tests run:|BUILD ' | Set-Content docs/qa/04-AI/mariadb12.txt
if($LASTEXITCODE){throw 'Vector test failed'}
$r=Invoke-WebRequest -UseBasicParsing "$site/chat" -SessionVariable chatSession
$csrf=[regex]::Match($r.Content,'name="_csrf" value="([^"]+)"').Groups[1].Value
$r=Invoke-WebRequest -UseBasicParsing "$site/chat" -WebSession $chatSession -Method Post -Body @{_csrf=$csrf;cauHoi='Doi tra trong bao lau?'}
if($r.StatusCode -ne 200 -or !$r.Content.Contains('7 ngày')){throw 'FAQ HTTP assertion failed'}
'PASS GET /chat, POST /chat, FAQ 7 ngày khi thiếu key' | Set-Content -Encoding utf8 docs/qa/04-AI/http.txt
$out = Join-Path (Get-Location) 'docs/ui/screenshots/04-AI'
New-Item -ItemType Directory -Force $out | Out-Null
$chrome = 'C:/Program Files/Google/Chrome/Application/chrome.exe'
$pic = Join-Path $out 'chat-faq.png'
$profile = Join-Path $scratch 'chrome-04'
$browser = Start-Process $chrome -WindowStyle Hidden -PassThru -ArgumentList @('--headless=new','--disable-gpu','--no-first-run','--window-size=390,844',('--user-data-dir="' + $profile + '"'),('--screenshot="' + $pic + '"'),"$site/chat")
if (!$browser.WaitForExit(30000) -or !(Test-Path $pic)) { throw 'Chrome smoke failed' }
