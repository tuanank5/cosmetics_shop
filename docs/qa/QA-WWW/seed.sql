-- Executed after Flyway on the disposable qa_www_http database.
INSERT INTO nguoi_dung (email, mat_khau_bam, ho_ten, vai_tro) VALUES
('buyer@qa-www.example.invalid', '__FIXTURE_HASH__', 'QA WWW Buyer', 'CUSTOMER'),
('other@qa-www.example.invalid', '__FIXTURE_HASH__', 'QA WWW Other', 'CUSTOMER'),
('admin@qa-www.example.invalid', '__FIXTURE_HASH__', 'QA WWW Admin', 'ADMIN');
INSERT INTO dia_chi_nguoi_dung (ma_nguoi_dung, ten_nguoi_nhan, so_dien_thoai, dia_chi_chi_tiet, la_mac_dinh)
SELECT ma_nguoi_dung, 'QA Fixture', '0000000000', 'QA fixture only', TRUE
FROM nguoi_dung WHERE email = 'buyer@qa-www.example.invalid';

INSERT INTO danh_muc (ten_danh_muc, duong_dan) VALUES ('QA WWW', 'qa-www');
INSERT INTO thuong_hieu (ten_thuong_hieu, duong_dan) VALUES ('QA WWW', 'qa-www');
INSERT INTO san_pham (ma_danh_muc, ma_thuong_hieu, ten_san_pham, duong_dan)
SELECT d.ma_danh_muc, t.ma_thuong_hieu, 'QA-WWW-Serum', 'qa-www-serum'
FROM danh_muc d CROSS JOIN thuong_hieu t WHERE d.duong_dan = 'qa-www' AND t.duong_dan = 'qa-www';
INSERT INTO bien_the_san_pham (ma_san_pham, sku, ten_bien_the, gia_ban, so_luong_trong_kho)
SELECT ma_san_pham, 'QA-WWW-SKU', '30 ml', 150000, 20 FROM san_pham WHERE duong_dan = 'qa-www-serum';

INSERT INTO phieu_giam_gia
(ma_ap_dung, loai_giam_gia, gia_tri_giam, don_toi_thieu, gioi_han_su_dung, bat_dau_luc, ket_thuc_luc)
VALUES
('QA-WWW-EDIT', 'FIXED', 10000, 0, 10, UTC_TIMESTAMP() - INTERVAL 1 DAY, UTC_TIMESTAMP() + INTERVAL 20 DAY),
('QA-WWW-EXPIRED', 'FIXED', 10000, 0, 10, UTC_TIMESTAMP() - INTERVAL 3 DAY, UTC_TIMESTAMP() - INTERVAL 2 DAY);
