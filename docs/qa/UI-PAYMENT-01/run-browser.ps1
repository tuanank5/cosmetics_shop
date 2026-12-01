# Run from the project root with JAVA_HOME pointing to JDK 21 and a packaged application.
$ErrorActionPreference = 'Stop'
$fixture = Get-Content -Raw -Encoding UTF8 docs/qa/CART-01/run-fixture.ps1
$fixture = $fixture.Replace('C:/Program Files/Java/jdk-21.0.13.10002-hotspot/bin/java.exe', "$env:JAVA_HOME/bin/java.exe")
$fixture = $fixture.Replace('33381', '33391').Replace('18096', '18097').Replace('$i -lt 40', '$i -lt 120')
$entry = '& node docs/qa/CART-01/browser-check.mjs $site $scratch'
if (!$fixture.Contains($entry)) { throw 'CART-01 fixture entry changed' }

$check = @'
    & "$maria/mariadb.exe" @sql cart_01_test --execute="
INSERT INTO nguoi_dung (email, mat_khau_bam, ho_ten, vai_tro)
SELECT 'admin@example.invalid', mat_khau_bam, 'Fixture Admin', 'ADMIN' FROM nguoi_dung WHERE ma_nguoi_dung=1;
INSERT INTO don_hang (ma_don_hang, ma_don_hang_hien_thi, ma_nguoi_dung, ten_nguoi_nhan, sdt_nguoi_nhan,
    dia_chi_khi_dat, tam_tinh, tong_thanh_toan, trang_thai, phuong_thuc_thanh_toan)
VALUES (301, 'PAYMENT-301', 1, 'Fixture', '0000000000', 'Fixture', 150000, 150000, 'PENDING_CONFIRMATION', 'MOMO'),
       (303, 'PAYMENT-303', 1, 'Fixture', '0000000000', 'Fixture', 150000, 150000, 'PENDING_CONFIRMATION', 'COD');
INSERT INTO lan_thanh_toan (ma_don_hang, ma_yeu_cau, ma_giao_dich_cong, cong_thanh_toan, so_tien,
    trang_thai, ngay_tao, ngay_thanh_toan)
VALUES (301, '00000000-0000-4000-8000-000000000001', NULL, 'MOMO_MOCK', 150000, 'FAILED', '2026-11-27 20:01:02', NULL),
       (301, '00000000-0000-4000-8000-000000000002', '78012345', 'MOMO_MOCK', 150000, 'PAID', '2026-11-27 20:02:00', '2026-11-27 20:05:00'),
       (301, '00000000-0000-4000-8000-000000000003', '78012346', 'MOMO_MOCK', 150000, 'REFUND_PENDING', '2026-11-27 20:03:00', '2026-11-27 20:06:00'),
       (301, '00000000-0000-4000-8000-000000000004', '78012347', 'MOMO_MOCK', 150000, 'REFUNDED', '2026-11-27 20:04:00', '2026-11-27 20:07:00'),
       (301, 'COD-301', NULL, 'COD', 150000, 'UNPAID', '2026-11-27 20:05:00', NULL);"
    if ($LASTEXITCODE) { throw 'Payment history fixture seed failed' }
    & node docs/qa/UI-PAYMENT-01/kiem-tra-responsive.mjs $site
'@
& ([scriptblock]::Create($fixture.Replace($entry, $check)))
