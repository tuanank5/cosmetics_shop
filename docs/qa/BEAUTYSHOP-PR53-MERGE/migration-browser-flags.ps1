$env:MASTER_ANALYTICS_BROWSER='true'
$env:MASTER_UI_BROWSER='true'
$qa='docs/qa/BEAUTYSHOP-PR53-MERGE'
$cp=(Resolve-Path target/classes).Path.Replace('\','/')+';'+(Get-Content -Raw target/data-ai-classpath.txt).Trim().Replace('\','/')
@('--class-path',('"'+$cp+'"'),"$qa/MigrationProbe.java") | Set-Content -Encoding ASCII "$qa/runtime/probe.args"
& java "@$qa/runtime/probe.args" *> "$qa/migration-probe.log"
if($LASTEXITCODE){throw 'Fresh/upgrade migration probe failed; see local QA log'}
