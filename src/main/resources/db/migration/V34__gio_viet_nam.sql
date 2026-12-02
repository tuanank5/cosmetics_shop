-- V1 through V27 use UTC for business DATETIME values. Marketing validity is already local.
-- Run with writers stopped so the database and application change conventions together.
START TRANSACTION;

UPDATE thu_trang_thai_tai_khoan
SET thoi_diem = TIMESTAMPADD(HOUR, 7, thoi_diem),
    gui_tu = TIMESTAMPADD(HOUR, 7, gui_tu),
    het_lease = TIMESTAMPADD(HOUR, 7, het_lease);

UPDATE thao_tac_doi_tra
SET luc_ghi = TIMESTAMPADD(HOUR, 7, luc_ghi);

UPDATE so_hoan_tien
SET ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao),
    ngay_cap_nhat = TIMESTAMPADD(HOUR, 7, ngay_cap_nhat),
    ngay_thuc_chi = TIMESTAMPADD(HOUR, 7, ngay_thuc_chi);

UPDATE chien_dich_thong_bao
SET ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao),
    ngay_gui = TIMESTAMPADD(HOUR, 7, ngay_gui);

UPDATE thong_bao_nguoi_dung
SET ngay_doc = TIMESTAMPADD(HOUR, 7, ngay_doc);

UPDATE nguoi_dung
SET ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao),
    ngay_xac_minh_email = TIMESTAMPADD(HOUR, 7, ngay_xac_minh_email);

UPDATE san_pham
SET ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao);

UPDATE gio_hang
SET ngay_cap_nhat = TIMESTAMPADD(HOUR, 7, ngay_cap_nhat);

UPDATE phieu_giam_gia
SET bat_dau_luc = TIMESTAMPADD(HOUR, 7, bat_dau_luc),
    ket_thuc_luc = TIMESTAMPADD(HOUR, 7, ket_thuc_luc);

UPDATE don_hang
SET ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao),
    ngay_giao_thanh_cong = TIMESTAMPADD(HOUR, 7, ngay_giao_thanh_cong);

UPDATE tam_giu_phieu_giam_gia
SET ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao);

UPDATE tam_giu_ton_kho
SET het_han_luc = TIMESTAMPADD(HOUR, 7, het_han_luc),
    ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao);

UPDATE lan_thanh_toan
SET ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao),
    ngay_thanh_toan = TIMESTAMPADD(HOUR, 7, ngay_thanh_toan);

UPDATE van_chuyen
SET ngay_gui_hang = TIMESTAMPADD(HOUR, 7, ngay_gui_hang),
    ngay_giao_thanh_cong = TIMESTAMPADD(HOUR, 7, ngay_giao_thanh_cong);

UPDATE danh_gia
SET ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao);

UPDATE yeu_cau_doi_tra
SET ngay_yeu_cau = TIMESTAMPADD(HOUR, 7, ngay_yeu_cau);

UPDATE bai_viet_faq
SET ngay_cap_nhat = TIMESTAMPADD(HOUR, 7, ngay_cap_nhat);

UPDATE bang_chung_doi_tra
SET ngay_gui = TIMESTAMPADD(HOUR, 7, ngay_gui);

UPDATE cuoc_ho_tro
SET cap_nhat = TIMESTAMPADD(HOUR, 7, cap_nhat);

UPDATE tin_ho_tro
SET ngay_gui = TIMESTAMPADD(HOUR, 7, ngay_gui);

UPDATE ghi_nhan_gop_gio_hang
SET ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao);

UPDATE danh_tinh_oauth
SET ngay_lien_ket = TIMESTAMPADD(HOUR, 7, ngay_lien_ket);

UPDATE yeu_cau_dat_lai_mat_khau
SET ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao),
    het_han_luc = TIMESTAMPADD(HOUR, 7, het_han_luc),
    da_su_dung_luc = TIMESTAMPADD(HOUR, 7, da_su_dung_luc);

UPDATE nhat_ky_quan_tri
SET thoi_gian = TIMESTAMPADD(HOUR, 7, thoi_gian);

UPDATE tuy_chon_thu
SET ngay_doi = TIMESTAMPADD(HOUR, 7, ngay_doi);

UPDATE lich_su_dong_y
SET ngay_doi = TIMESTAMPADD(HOUR, 7, ngay_doi);

UPDATE thu_quang_cao
SET thu_lai = TIMESTAMPADD(HOUR, 7, thu_lai),
    bat_dau = TIMESTAMPADD(HOUR, 7, bat_dau);

UPDATE tac_vu_sao_luu
SET ngay_tao = TIMESTAMPADD(HOUR, 7, ngay_tao),
    cap_nhat = TIMESTAMPADD(HOUR, 7, cap_nhat);

UPDATE nhat_ky_sao_luu
SET ngay = TIMESTAMPADD(HOUR, 7, ngay);

UPDATE lan_gui_quang_cao
SET bat_dau = TIMESTAMPADD(HOUR, 7, bat_dau);

UPDATE chi_muc_tu_van_json
SET cap_nhat = TIMESTAMPADD(HOUR, 7, cap_nhat);

UPDATE kien_thuc_san_pham
SET ngay_duyet = TIMESTAMPADD(HOUR, 7, ngay_duyet);

UPDATE dong_bo_tri_thuc
SET hen_luc = TIMESTAMPADD(HOUR, 7, hen_luc),
    cap_nhat = TIMESTAMPADD(HOUR, 7, cap_nhat);

COMMIT;

ALTER TABLE nguoi_dung
    ALTER COLUMN ngay_tao SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE san_pham
    ALTER COLUMN ngay_tao SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE gio_hang
    ALTER COLUMN ngay_cap_nhat SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE don_hang
    ALTER COLUMN ngay_tao SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE tam_giu_phieu_giam_gia
    ALTER COLUMN ngay_tao SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE tam_giu_ton_kho
    ALTER COLUMN ngay_tao SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE lan_thanh_toan
    ALTER COLUMN ngay_tao SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE danh_gia
    ALTER COLUMN ngay_tao SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE yeu_cau_doi_tra
    ALTER COLUMN ngay_yeu_cau SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE bai_viet_faq
    ALTER COLUMN ngay_cap_nhat SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE bang_chung_doi_tra
    ALTER COLUMN ngay_gui SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE cuoc_ho_tro
    ALTER COLUMN cap_nhat SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE tin_ho_tro
    ALTER COLUMN ngay_gui SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE ghi_nhan_gop_gio_hang
    ALTER COLUMN ngay_tao SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));

ALTER TABLE thu_quang_cao
    ALTER COLUMN thu_lai SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));
ALTER TABLE dong_bo_tri_thuc
    ALTER COLUMN hen_luc SET DEFAULT (TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)));

-- Business codes already use the Vietnamese calendar. Keep existing codes and sequence values.
DROP FUNCTION dinh_dang_ma_nghiep_vu;
CREATE FUNCTION dinh_dang_ma_nghiep_vu(tien_to VARCHAR(8), ngay_viet_nam DATETIME(6), thu_tu BIGINT)
RETURNS VARCHAR(40) DETERMINISTIC NO SQL
RETURN CONCAT(tien_to, DATE_FORMAT(ngay_viet_nam, '%d%m%Y'), '-',
              LPAD(thu_tu, GREATEST(5, CHAR_LENGTH(thu_tu)), '0'));

DROP TRIGGER cap_ma_danh_muc;
CREATE TRIGGER cap_ma_danh_muc BEFORE INSERT ON danh_muc FOR EACH ROW
SET NEW.ma_hien_thi = dinh_dang_ma_nghiep_vu('DM', TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), NEXT VALUE FOR thu_tu_dm);

DROP TRIGGER cap_ma_thuong_hieu;
CREATE TRIGGER cap_ma_thuong_hieu BEFORE INSERT ON thuong_hieu FOR EACH ROW
SET NEW.ma_hien_thi = dinh_dang_ma_nghiep_vu('TH', TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), NEXT VALUE FOR thu_tu_th);

-- Keep queue deadlines in the same timezone as the worker.
DELIMITER //
DROP TRIGGER rag_sp_them//
CREATE TRIGGER rag_sp_them AFTER INSERT ON san_pham FOR EACH ROW
BEGIN
    INSERT INTO dong_bo_tri_thuc(slug) VALUES (NEW.duong_dan) ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), khoa=NULL, loi=NULL;
END//
DROP TRIGGER rag_sp_sua//
CREATE TRIGGER rag_sp_sua AFTER UPDATE ON san_pham FOR EACH ROW
BEGIN
    IF NOT (BINARY OLD.duong_dan <=> BINARY NEW.duong_dan AND BINARY OLD.ten_san_pham <=> BINARY NEW.ten_san_pham AND OLD.ma_thuong_hieu=NEW.ma_thuong_hieu AND OLD.ma_danh_muc=NEW.ma_danh_muc AND OLD.dang_hoat_dong=NEW.dang_hoat_dong) THEN
        INSERT INTO dong_bo_tri_thuc(slug) VALUES (NEW.duong_dan) ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), khoa=NULL, loi=NULL;
        IF BINARY OLD.duong_dan <> BINARY NEW.duong_dan THEN
            INSERT INTO dong_bo_tri_thuc(slug) VALUES (OLD.duong_dan) ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), khoa=NULL, loi=NULL;
        END IF;
    END IF;
END//
DROP TRIGGER rag_sp_xoa//
CREATE TRIGGER rag_sp_xoa AFTER DELETE ON san_pham FOR EACH ROW
BEGIN
    INSERT INTO dong_bo_tri_thuc(slug) VALUES (OLD.duong_dan) ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), khoa=NULL, loi=NULL;
END//
DROP TRIGGER rag_bt_them//
CREATE TRIGGER rag_bt_them AFTER INSERT ON bien_the_san_pham FOR EACH ROW
BEGIN
    INSERT INTO dong_bo_tri_thuc(slug) SELECT duong_dan FROM san_pham WHERE ma_san_pham=NEW.ma_san_pham ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), khoa=NULL, loi=NULL;
END//
DROP TRIGGER rag_bt_sua//
CREATE TRIGGER rag_bt_sua AFTER UPDATE ON bien_the_san_pham FOR EACH ROW
BEGIN
    IF OLD.dang_hoat_dong<>NEW.dang_hoat_dong OR OLD.ma_san_pham<>NEW.ma_san_pham OR BINARY OLD.sku<>BINARY NEW.sku THEN
        INSERT INTO dong_bo_tri_thuc(slug) SELECT duong_dan FROM san_pham WHERE ma_san_pham IN (NEW.ma_san_pham,OLD.ma_san_pham) ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), khoa=NULL, loi=NULL;
    END IF;
END//
DROP TRIGGER rag_bt_xoa//
CREATE TRIGGER rag_bt_xoa AFTER DELETE ON bien_the_san_pham FOR EACH ROW
BEGIN
    INSERT INTO dong_bo_tri_thuc(slug) SELECT duong_dan FROM san_pham WHERE ma_san_pham=OLD.ma_san_pham ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), khoa=NULL, loi=NULL;
END//
DROP TRIGGER rag_thuong_hieu//
CREATE TRIGGER rag_thuong_hieu AFTER UPDATE ON thuong_hieu FOR EACH ROW
BEGIN
    IF OLD.dang_hoat_dong<>NEW.dang_hoat_dong OR BINARY OLD.ten_thuong_hieu<>BINARY NEW.ten_thuong_hieu THEN
        INSERT INTO dong_bo_tri_thuc(slug) SELECT duong_dan FROM san_pham WHERE ma_thuong_hieu=NEW.ma_thuong_hieu ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), khoa=NULL, loi=NULL;
    END IF;
END//
DROP TRIGGER rag_danh_muc//
CREATE TRIGGER rag_danh_muc AFTER UPDATE ON danh_muc FOR EACH ROW
BEGIN
    IF OLD.dang_hoat_dong<>NEW.dang_hoat_dong OR BINARY OLD.ten_danh_muc<>BINARY NEW.ten_danh_muc THEN
        INSERT INTO dong_bo_tri_thuc(slug) SELECT duong_dan FROM san_pham WHERE ma_danh_muc=NEW.ma_danh_muc ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), khoa=NULL, loi=NULL;
    END IF;
END//
DELIMITER ;
