$ErrorActionPreference = 'Stop'
$env:JAVA_HOME='C:/Program Files/Eclipse Adoptium/jdk-21.0.13.9-hotspot'
$env:Path='C:/Program Files/MongoDB/Server/6.0/bin;C:/Program Files/MongoDB/Tools/100/bin;'+$env:Path
$env:BACKUP_FIXTURE_REVISION=git rev-parse 'HEAD^{tree}'
$env:BACKUP_SYNTHETIC_FIXTURE='true'
$env:ADMIN_PLUS_ARCHIVE_TEST='true'
$env:PYTHONDONTWRITEBYTECODE='1'
$env:SPRING_PROFILES_ACTIVE='dev,qa'
$env:NOTIFY_BROWSER_SCRIPT=(Join-Path $PSScriptRoot 'browser.cjs')
$pkg=Get-ChildItem "$env:LOCALAPPDATA/ms-playwright/.links"|Get-Content|Select-Object -First 1
& docs/qa/ACCOUNT/run-fixture.ps1 -Checkout . -MavenRepo target/core01-m2 -PlaywrightCore $pkg -EvidenceDirectory $PSScriptRoot -SkipMigration -Suite 'BanSaoFixture_ManifestTest,BanSaoFixture_MariaDb_Test,ThongBaoKhuyenMai_MariaDb_Test,ThuTaiKhoan_MariaDb_Test,PhieuGiamGia_MariaDb_Test,KhuyenMaiEmail_MariaDb_Test,XacThuc_MariaDb_Test#adminTimPhanTrangKhoaMoVaThuHoiPhienCu'
