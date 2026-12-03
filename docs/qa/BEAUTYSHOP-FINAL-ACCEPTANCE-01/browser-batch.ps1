$runner=Join-Path $PSScriptRoot 'run.ps1'
$jobs=@(
    @{phase='browser-images-auth';extra='all-browser-flags.ps1';tests='AnhDaiDienSanPham_MariaDb_Test#trinhDuyetThucUploadXemTruocVaResponsive,ThuVienAnhSanPham_MariaDb_Test#trinhDuyet1440Va390,NhapCatalog_MariaDb_Test#smokeTrinhDuyet1440Va390,OAuth2Callback_MariaDb_Test#webKitKhoaMoBaPhuongThuc+webkitDatLaiMatKhauVaXacThucLaiGoogleTrenHaiTab'},
    @{phase='browser-refund-notify';extra='all-browser-flags.ps1';tests='HoanTien_MariaDb_Test#webKitRefundSsr,ThongBaoKhuyenMai_MariaDb_Test#webKitSoanGuiVaDocHaiTabKhongJs,TuVanFaq_MariaDb_Test#webKitFaqVaTrangThaiChuaKiem,TuVanRag_MariaDb_Test#webKitReindexAdmin'},
    @{phase='openai-http';extra='openai-website-flags.ps1';tests='OpenAiWebsiteTest'},
    @{phase='openai04';extra='openai04-fixture.ps1';tests='OpenAi04WebsiteTest'},
    @{phase='mongo-recovery';extra='mongo-flags.ps1';tests='MongoDanhGia_Store_Test#khoiDongKhiMongoTatRoiTaoIndexTruocGhiSauPhucHoi'}
)
foreach($job in $jobs) {
    & powershell -NoProfile -File $runner -Isolated -Phase $job.phase -Extra $job.extra -Tests $job.tests
    Write-Output ($job.phase+' exit='+$LASTEXITCODE)
}
