$runner=Join-Path $PSScriptRoot 'run.ps1'
$jobs=@(
    @{phase='migration-consent-sku-r2';tests='BusinessPlus_MariaDb_Test,Analytics_MariaDb_Test';extra='migration-browser-flags.ps1';schema='qa_master_pr53_20261203'},
    @{phase='export';tests='AdminExcel_MariaDb_Test'},
    @{phase='export-acceptance';tests='ExportAcceptance_MariaDb_Test,ExportLimitsTest'},
    @{phase='commerce';tests='DonHangCOD_MariaDb_Test,PhieuGiamGia_MariaDb_Test,Momo_MariaDb_Test,KiemDinhDoiTra_MariaDb_Test,HoanTien_MariaDb_Test,CatalogDonHang_MariaDb_Test'},
    @{phase='knowledge';tests='KienThucMariaDbTest,KienThucBulkMariaDbTest,KienThucHaiAdminMariaDbTest,ShoppingAdvisorMariaDbTest,DongBoTuDongMariaDbTest,KnowledgeImportCliMariaDbTest,VectorMariaDbTest';extra='knowledge-flags.ps1';schema='qa_data_ai02_pr53_20261203'}
)
foreach($job in $jobs){
    $parameters=@('-NoProfile','-File',$runner,'-Isolated','-Phase',$job.phase,'-Tests',$job.tests)
    if($job.extra){$parameters+=@('-Extra',$job.extra)}
    if($job.schema){$parameters+=@('-Schema',$job.schema)}
    & powershell @parameters
    if($LASTEXITCODE){exit $LASTEXITCODE}
}
