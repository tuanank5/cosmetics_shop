$runner=Join-Path $PSScriptRoot 'run.ps1'
$jobs=@(
    @{phase='rag-browser-r2';extra='all-browser-flags.ps1';tests='TuVanRag_MariaDb_Test'},
    @{phase='openai-http-r2';extra='openai-website-flags.ps1';tests='OpenAiWebsiteTest'},
    @{phase='openai04-r2';extra='openai04-fixture.ps1';tests='OpenAi04WebsiteTest'},
    @{phase='mongo-recovery-r2';extra='mongo-flags.ps1';tests='MongoDanhGia_Store_Test#khoiDongKhiMongoTatRoiTaoIndexTruocGhiSauPhucHoi'},
    @{phase='popular';extra='popular-flags.ps1';tests='GoiYPhoBienDemoReport_Test'}
)
foreach($job in $jobs) {
    & powershell -NoProfile -File $runner -Isolated -Phase $job.phase -Extra $job.extra -Tests $job.tests
    Write-Output ($job.phase+' exit='+$LASTEXITCODE)
}
