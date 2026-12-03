$ErrorActionPreference='Continue'
$runner=Join-Path $PSScriptRoot 'run.ps1'
$jobs=@(
    @{phase='export-original';tests='AdminExcel_MariaDb_Test'},
    @{phase='auth-upgrade';tests='XacThucMigration_MariaDb_Test';extra='auth-fixtures.ps1'},
    @{phase='collation';tests='MariaDbCollationPreflight_MariaDb_Test,MaNghiepVu_MariaDb_Test,FlywayV34Acceptance_MariaDb_Test';extra='collation-fixtures.ps1'},
    @{phase='oauth-schema';tests='DanhTinhOAuthSchema_MariaDb_Test';extra='oauth-schema.ps1'},
    @{phase='knowledge';tests='KienThucMariaDbTest,KienThucBulkMariaDbTest,KienThucHaiAdminMariaDbTest,ShoppingAdvisorMariaDbTest,DongBoTuDongMariaDbTest,KnowledgeImportCliMariaDbTest,VectorMariaDbTest';extra='knowledge-flags.ps1';schema='qa_data_ai02_accept_20261203'},
    @{phase='mongo-off';tests='MongoTat_MariaDb_Test'},
    @{phase='marketing-upgrade';tests='KhuyenMaiEmail_MariaDb_Test#nangCapV16KhongBatConsentCu+doiTraNhieuMucChiNhapPhanDuBanVaGiuNguyenThanhToan+haiYeuCauDongThoiKhongVuotSoLuongDaMua'}
)
foreach($job in $jobs) {
    $args=@('-NoProfile','-File',$runner,'-Isolated','-Phase',$job.phase,'-Tests',$job.tests)
    if($job.extra){$args+=@('-Extra',$job.extra)}
    if($job.schema){$args+=@('-Schema',$job.schema)}
    & powershell @args
    Write-Output ($job.phase+' exit='+$LASTEXITCODE)
}
