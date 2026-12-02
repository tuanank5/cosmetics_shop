CREATE TABLE kien_thuc_san_pham (
    ma BIGINT PRIMARY KEY AUTO_INCREMENT,
    ma_san_pham BIGINT NOT NULL,
    truong VARCHAR(48) NOT NULL,
    noi_dung TEXT NOT NULL,
    url_nguon VARCHAR(1200) NOT NULL,
    thi_truong VARCHAR(12) NOT NULL,
    ngay_doi_chieu DATE NOT NULL,
    trang_thai VARCHAR(12) NOT NULL DEFAULT 'DRAFT',
    bam CHAR(64) NOT NULL,
    ngay_duyet DATETIME(6),
    nguoi_duyet VARCHAR(190),
    UNIQUE KEY uq_kien_thuc (ma_san_pham, truong, bam),
    INDEX ix_duyet (ma_san_pham, trang_thai, truong),
    FOREIGN KEY (ma_san_pham) REFERENCES san_pham(ma_san_pham)
);

CREATE TABLE dong_bo_tri_thuc (
    slug VARCHAR(190) PRIMARY KEY,
    phien_ban BIGINT NOT NULL DEFAULT 1,
    trang_thai VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    lan_thu INT NOT NULL DEFAULT 0,
    hen_luc DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    khoa CHAR(36),
    loi VARCHAR(255),
    so_doan INT NOT NULL DEFAULT 0,
    mo_hinh VARCHAR(120),
    cap_nhat DATETIME(6)
);
CREATE INDEX ix_dong_bo_hen ON dong_bo_tri_thuc (trang_thai, hen_luc);

DELIMITER //
CREATE TRIGGER rag_sp_them AFTER INSERT ON san_pham FOR EACH ROW
BEGIN
    INSERT INTO dong_bo_tri_thuc(slug) VALUES (NEW.duong_dan) ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=UTC_TIMESTAMP(6), khoa=NULL, loi=NULL;
END//
CREATE TRIGGER rag_sp_sua AFTER UPDATE ON san_pham FOR EACH ROW
BEGIN
    IF NOT (BINARY OLD.duong_dan <=> BINARY NEW.duong_dan AND BINARY OLD.ten_san_pham <=> BINARY NEW.ten_san_pham AND OLD.ma_thuong_hieu=NEW.ma_thuong_hieu AND OLD.ma_danh_muc=NEW.ma_danh_muc AND OLD.dang_hoat_dong=NEW.dang_hoat_dong) THEN
        INSERT INTO dong_bo_tri_thuc(slug) VALUES (NEW.duong_dan) ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=UTC_TIMESTAMP(6), khoa=NULL, loi=NULL;
        IF BINARY OLD.duong_dan <> BINARY NEW.duong_dan THEN
            INSERT INTO dong_bo_tri_thuc(slug) VALUES (OLD.duong_dan) ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=UTC_TIMESTAMP(6), khoa=NULL, loi=NULL;
        END IF;
    END IF;
END//
CREATE TRIGGER rag_sp_xoa AFTER DELETE ON san_pham FOR EACH ROW
BEGIN
    INSERT INTO dong_bo_tri_thuc(slug) VALUES (OLD.duong_dan) ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=UTC_TIMESTAMP(6), khoa=NULL, loi=NULL;
END//
CREATE TRIGGER rag_bt_them AFTER INSERT ON bien_the_san_pham FOR EACH ROW
BEGIN
    INSERT INTO dong_bo_tri_thuc(slug) SELECT duong_dan FROM san_pham WHERE ma_san_pham=NEW.ma_san_pham ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=UTC_TIMESTAMP(6), khoa=NULL, loi=NULL;
END//
CREATE TRIGGER rag_bt_sua AFTER UPDATE ON bien_the_san_pham FOR EACH ROW
BEGIN
    IF OLD.dang_hoat_dong<>NEW.dang_hoat_dong OR OLD.ma_san_pham<>NEW.ma_san_pham OR BINARY OLD.sku<>BINARY NEW.sku THEN
        INSERT INTO dong_bo_tri_thuc(slug) SELECT duong_dan FROM san_pham WHERE ma_san_pham IN (NEW.ma_san_pham,OLD.ma_san_pham) ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=UTC_TIMESTAMP(6), khoa=NULL, loi=NULL;
    END IF;
END//
CREATE TRIGGER rag_bt_xoa AFTER DELETE ON bien_the_san_pham FOR EACH ROW
BEGIN
    INSERT INTO dong_bo_tri_thuc(slug) SELECT duong_dan FROM san_pham WHERE ma_san_pham=OLD.ma_san_pham ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=UTC_TIMESTAMP(6), khoa=NULL, loi=NULL;
END//
CREATE TRIGGER rag_thuong_hieu AFTER UPDATE ON thuong_hieu FOR EACH ROW
BEGIN
    IF OLD.dang_hoat_dong<>NEW.dang_hoat_dong OR BINARY OLD.ten_thuong_hieu<>BINARY NEW.ten_thuong_hieu THEN
        INSERT INTO dong_bo_tri_thuc(slug) SELECT duong_dan FROM san_pham WHERE ma_thuong_hieu=NEW.ma_thuong_hieu ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=UTC_TIMESTAMP(6), khoa=NULL, loi=NULL;
    END IF;
END//
CREATE TRIGGER rag_danh_muc AFTER UPDATE ON danh_muc FOR EACH ROW
BEGIN
    IF OLD.dang_hoat_dong<>NEW.dang_hoat_dong OR BINARY OLD.ten_danh_muc<>BINARY NEW.ten_danh_muc THEN
        INSERT INTO dong_bo_tri_thuc(slug) SELECT duong_dan FROM san_pham WHERE ma_danh_muc=NEW.ma_danh_muc ON DUPLICATE KEY UPDATE phien_ban=phien_ban+1, trang_thai='PENDING', lan_thu=0, hen_luc=UTC_TIMESTAMP(6), khoa=NULL, loi=NULL;
    END IF;
END//
DELIMITER ;

INSERT INTO dong_bo_tri_thuc(slug) SELECT duong_dan FROM san_pham;
