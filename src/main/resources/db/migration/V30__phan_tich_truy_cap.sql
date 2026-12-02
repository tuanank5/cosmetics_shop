CREATE TABLE lua_chon_phan_tich (
    ma_lua_chon CHAR(64) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    ngay_dong_y DATETIME(6) NOT NULL,
    ngay_het_han DATETIME(6) NOT NULL,
    KEY ix_lua_chon_phan_tich_het_han (ngay_het_han)
) ENGINE=InnoDB;

CREATE TABLE khoa_phan_tich (
    ma_khoa TINYINT PRIMARY KEY CHECK (ma_khoa = 1),
    bi_mat BINARY(32) NOT NULL
) ENGINE=InnoDB;

INSERT INTO khoa_phan_tich (ma_khoa, bi_mat) VALUES (1, RANDOM_BYTES(32));

CREATE TABLE su_kien_phan_tich (
    ma_su_kien CHAR(36) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    ma_lua_chon CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    ma_phien CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    thoi_diem DATETIME(6) NOT NULL,
    loai VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    tuyen VARCHAR(24) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    ma_san_pham BIGINT NULL,
    ma_bien_the BIGINT NULL,
    ma_don_khu_trung CHAR(64) CHARACTER SET ascii COLLATE ascii_bin NULL,
    UNIQUE KEY uq_su_kien_phan_tich_don (ma_don_khu_trung),
    KEY ix_su_kien_phan_tich_thoi_diem (thoi_diem),
    KEY ix_su_kien_phan_tich_phien (ma_lua_chon, ma_phien),
    KEY ix_su_kien_phan_tich_san_pham (loai, thoi_diem, ma_san_pham),
    CONSTRAINT fk_su_kien_phan_tich_lua_chon FOREIGN KEY (ma_lua_chon)
        REFERENCES lua_chon_phan_tich(ma_lua_chon) ON DELETE CASCADE
) ENGINE=InnoDB;
