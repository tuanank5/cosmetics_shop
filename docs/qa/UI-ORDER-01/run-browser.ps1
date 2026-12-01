# Run from the project root with JAVA_HOME pointing to JDK 21 and a packaged application.
$ErrorActionPreference = 'Stop'
$fixture = Get-Content -Raw -Encoding UTF8 docs/qa/CART-01/run-fixture.ps1
$fixture = $fixture.Replace('C:/Program Files/Java/jdk-21.0.13.10002-hotspot/bin/java.exe', "$env:JAVA_HOME/bin/java.exe")
$fixture = $fixture.Replace('33381', '33392').Replace('18096', '18098').Replace('$i -lt 40', '$i -lt 120')
$fixture = $fixture.Replace("'--app.payment.momo.enabled=false'", "'--app.payment.momo.enabled=true', '--app.payment.momo.mode=mock'")
$entry = '& node docs/qa/CART-01/browser-check.mjs $site $scratch'
if (!$fixture.Contains($entry)) { throw 'CART-01 fixture entry changed' }

$check = @'
    & "$maria/mariadb.exe" @sql cart_01_test --execute="
INSERT INTO nguoi_dung (email, mat_khau_bam, ho_ten, vai_tro)
SELECT 'admin@example.invalid', mat_khau_bam, 'Fixture Admin', 'ADMIN' FROM nguoi_dung WHERE ma_nguoi_dung=1;
INSERT INTO don_hang (ma_don_hang, ma_don_hang_hien_thi, ma_nguoi_dung, ten_nguoi_nhan, sdt_nguoi_nhan,
    dia_chi_khi_dat, tam_tinh, phi_van_chuyen, tong_thanh_toan, trang_thai, phuong_thuc_thanh_toan, ngay_tao, ngay_giao_thanh_cong)
VALUES (401, 'QA-PACKING', 1, 'Fixture Receiver', '0000000000', 'Fixture Address', 100000, 25000, 125000, 'PACKING', 'COD', '2099-01-01 20:00:00', NULL),
       (402, 'QA-DELIVERED', 1, 'Fixture Receiver', '0000000000', '12 Duong Kiem Thu, Phuong Mau, Thanh pho Mau', 100000, 25000, 125000, 'DELIVERED', 'COD', '2099-01-01 20:00:00', '2099-01-02 20:30:00'),
       (403, 'QA-CANCELLED', 1, 'Fixture Receiver', '0000000000', REPEAT('A', 180), 100000, 25000, 125000, 'CANCELLED', 'COD', '2099-01-01 20:00:00', NULL),
       (404, 'QA-MOMO-MOCK', 1, 'Fixture Receiver', '0000000000', 'Fixture Address', 100000, 25000, 125000, 'PENDING_PAYMENT', 'MOMO', '2099-01-01 20:00:00', NULL),
       (405, 'QA-LEGACY', 1, 'Fixture Receiver', '0000000000', 'Fixture Address', 100000, 25000, 125000, 'DELIVERED', 'COD', '2099-01-01 20:00:00', NULL),
       (406, 'QA-CONFIRMATION', 1, 'Fixture Receiver', '0000000000', 'Fixture Address', 100000, 25000, 125000, 'PENDING_CONFIRMATION', 'COD', '2099-01-01 20:00:00', NULL);
INSERT INTO van_chuyen (ma_don_hang, trang_thai, ngay_gui_hang, ngay_giao_thanh_cong)
VALUES (402, 'DELIVERED', '2099-01-02 10:00:00', '2099-01-02 20:30:00');
INSERT INTO chi_tiet_don_hang (ma_don_hang, ma_bien_the, sku_khi_dat, ten_san_pham_khi_dat, ten_bien_the_khi_dat, don_gia, so_luong)
SELECT ma_don_hang, 1, 'FIXTURE-A', 'Fixture Serum', '50 ml', 100000, 1 FROM don_hang WHERE ma_don_hang BETWEEN 401 AND 406;
INSERT INTO lan_thanh_toan (ma_don_hang, ma_yeu_cau, cong_thanh_toan, so_tien, trang_thai, ngay_tao, ngay_thanh_toan)
VALUES (401, 'COD-401', 'COD', 125000, 'UNPAID', '2099-01-01 20:00:00', NULL),
       (402, 'COD-402', 'COD', 125000, 'PAID', '2099-01-01 20:00:00', '2099-01-02 20:30:00'),
       (403, 'COD-403', 'COD', 125000, 'UNPAID', '2099-01-01 20:00:00', NULL),
       (404, '00000000-0000-4000-8000-000000000404', 'MOMO_MOCK', 125000, 'PENDING', '2099-01-01 20:00:00', NULL),
       (405, 'COD-405', 'COD', 125000, 'PAID', '2099-01-01 20:00:00', NULL),
       (406, 'COD-406', 'COD', 125000, 'UNPAID', '2099-01-01 20:00:00', NULL);"
    if ($LASTEXITCODE) { throw 'Admin order fixture seed failed' }
    & node docs/qa/UI-ORDER-01/kiem-tra-responsive.mjs $site
'@
& ([scriptblock]::Create($fixture.Replace($entry, $check)))
