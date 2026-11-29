$ErrorActionPreference = 'Stop'
$repo = (Resolve-Path (Join-Path $PSScriptRoot '../../..')).Path
Set-Location -LiteralPath $repo
$images = (New-Item -ItemType Directory -Force 'docs/ui/screenshots/REPORT-01').FullName
$profile = (New-Item -ItemType Directory -Force 'target/report-01-browser-public').FullName
$chrome = Join-Path $env:ProgramFiles 'Google/Chrome/Application/chrome.exe'
$paths = [ordered]@{home='/'; catalog='/products'; login='/login'; register='/register'; forgot='/forgot-password'; cart='/cart'; chat='/chat'; skin='/tu-van-da'}
$results = foreach ($name in $paths.Keys) {
    $route = $paths[$name]
    $url = "http://localhost:8080$route"
    $page = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 12
    $output = Join-Path $images "$name.png"
    $arguments = @('--headless', '--disable-gpu', '--no-first-run', '--disable-background-networking', '--disable-extensions', '--window-size=1366,1024', '--hide-scrollbars', '--virtual-time-budget=1600', "--user-data-dir=`"$profile`"", "--screenshot=`"$output`"", $url)
    $browser = Start-Process -FilePath $chrome -ArgumentList $arguments -WindowStyle Hidden -Wait -PassThru
    [pscustomobject]@{ screen=$name; path=$route; http=$page.StatusCode; image=(Test-Path -LiteralPath $output); exit=$browser.ExitCode }
}
$results | ConvertTo-Json | Set-Content -Encoding UTF8 'docs/qa/REPORT-01/screenshots.json'
$results
