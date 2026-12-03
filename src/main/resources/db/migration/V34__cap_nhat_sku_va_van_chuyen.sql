CREATE TABLE bien_nhan_cap_nhat_sku (
    ma_bien_nhan CHAR(36) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    ma_admin BIGINT NOT NULL,
    bam_payload CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    so_dong INT NOT NULL,
    ngay_tao DATETIME(6) NOT NULL DEFAULT UTC_TIMESTAMP(6),
    CONSTRAINT fk_cap_nhat_sku_admin FOREIGN KEY (ma_admin) REFERENCES nguoi_dung(ma_nguoi_dung),
    CONSTRAINT ck_cap_nhat_sku_so_dong CHECK (so_dong BETWEEN 1 AND 300)
);

ALTER TABLE van_chuyen
    ADD COLUMN ma_van_don VARCHAR(100) NULL,
    ADD COLUMN don_vi_van_chuyen VARCHAR(100) NULL,
    ADD COLUMN ban_giao_luc DATETIME(6) NULL,
    ADD COLUMN ngay_du_kien DATE NULL,
    ADD COLUMN ghi_chu_giao_that_bai VARCHAR(500) NULL,
    ADD COLUMN phien_ban BIGINT NOT NULL DEFAULT 0;

CREATE TABLE lich_su_van_chuyen (
    ma_moc BIGINT PRIMARY KEY AUTO_INCREMENT,
    ma_don_hang BIGINT NOT NULL,
    ma_admin BIGINT NOT NULL,
    trang_thai VARCHAR(30) NOT NULL,
    ma_van_don VARCHAR(100) NULL,
    don_vi_van_chuyen VARCHAR(100) NULL,
    ghi_chu VARCHAR(500) NULL,
    thoi_diem DATETIME(6) NOT NULL DEFAULT UTC_TIMESTAMP(6),
    INDEX ix_lich_su_van_chuyen (ma_don_hang,ma_moc),
    CONSTRAINT fk_lich_su_van_chuyen_don FOREIGN KEY (ma_don_hang) REFERENCES don_hang(ma_don_hang),
    CONSTRAINT fk_lich_su_van_chuyen_admin FOREIGN KEY (ma_admin) REFERENCES nguoi_dung(ma_nguoi_dung)
);
