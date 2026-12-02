CREATE TABLE bien_nhan_nhap_catalog (
    ma_bien_nhan BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ma_yeu_cau CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    bam_tap_tin CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    ma_nguoi_thuc_hien BIGINT NOT NULL,
    thoi_gian DATETIME(6) NOT NULL,
    bao_cao JSON NOT NULL,
    CONSTRAINT uq_nhap_catalog_yeu_cau UNIQUE (ma_yeu_cau),
    CONSTRAINT uq_nhap_catalog_bam UNIQUE (bam_tap_tin)
);
