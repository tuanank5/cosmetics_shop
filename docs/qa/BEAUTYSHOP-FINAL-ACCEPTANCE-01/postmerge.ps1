$runner=Join-Path $PSScriptRoot 'run.ps1'
& powershell -NoProfile -File $runner -Phase postmerge-default-r2 -Package
if($LASTEXITCODE){exit $LASTEXITCODE}
& powershell -NoProfile -File $runner -Isolated -Phase postmerge-commerce -Extra postmerge-flags.ps1 -Tests 'BusinessPlus_MariaDb_Test,Analytics_MariaDb_Test,HoTroChung_MariaDb_Test,ThongTinCuaHang_MariaDb_Test,ThongBaoKhuyenMai_MariaDb_Test,NhapCatalog_MariaDb_Test'
if($LASTEXITCODE){exit $LASTEXITCODE}
& powershell -NoProfile -File $runner -Isolated -Phase postmerge-export -Tests 'ExportAcceptance_MariaDb_Test,ExportLimitsTest'
exit $LASTEXITCODE
