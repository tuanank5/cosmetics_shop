CREATE TABLE cuoc_ho_tro_chung (
    ma_cuoc CHAR(36) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    ma_khach_hang BIGINT NOT NULL UNIQUE,
    trang_thai VARCHAR(16) NOT NULL DEFAULT 'MOI',
    cap_nhat DATETIME(6) NOT NULL DEFAULT UTC_TIMESTAMP(6),
    CONSTRAINT ck_cuoc_ho_tro_chung_trang_thai CHECK (trang_thai IN ('MOI', 'DA_TRA_LOI', 'DA_XU_LY')),
    INDEX idx_cuoc_ho_tro_chung_cap_nhat (cap_nhat, ma_cuoc),
    FOREIGN KEY (ma_khach_hang) REFERENCES nguoi_dung(ma_nguoi_dung)
) ENGINE=InnoDB;

CREATE TABLE tin_ho_tro_chung (
    ma_tin BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_cuoc CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    ma_nguoi_gui BIGINT NOT NULL,
    tu_admin BOOLEAN NOT NULL,
    ma_gui CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    noi_dung VARCHAR(1000) NOT NULL,
    ngay_gui DATETIME(6) NOT NULL DEFAULT UTC_TIMESTAMP(6),
    UNIQUE (ma_cuoc, ma_nguoi_gui, ma_gui),
    INDEX idx_tin_ho_tro_chung_cursor (ma_cuoc, ma_tin),
    INDEX idx_tin_ho_tro_chung_chua_doc (ma_cuoc, tu_admin, ma_tin),
    INDEX idx_tin_ho_tro_chung_tan_suat (ma_nguoi_gui, ngay_gui),
    FOREIGN KEY (ma_cuoc) REFERENCES cuoc_ho_tro_chung(ma_cuoc),
    FOREIGN KEY (ma_nguoi_gui) REFERENCES nguoi_dung(ma_nguoi_dung)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE doc_tin_ho_tro_chung (
    ma_cuoc CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    ma_nguoi_doc BIGINT NOT NULL,
    ma_tin_cuoi BIGINT NOT NULL,
    PRIMARY KEY (ma_cuoc, ma_nguoi_doc),
    FOREIGN KEY (ma_cuoc) REFERENCES cuoc_ho_tro_chung(ma_cuoc),
    FOREIGN KEY (ma_nguoi_doc) REFERENCES nguoi_dung(ma_nguoi_dung)
) ENGINE=InnoDB;

CREATE TABLE trang_thai_ho_tro_chung (
    ma_su_kien BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_cuoc CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    ma_nguoi_thuc_hien BIGINT NOT NULL,
    trang_thai_cu VARCHAR(16) NOT NULL,
    trang_thai_moi VARCHAR(16) NOT NULL,
    thoi_diem DATETIME(6) NOT NULL DEFAULT UTC_TIMESTAMP(6),
    INDEX idx_trang_thai_ho_tro_chung_cuoc (ma_cuoc, ma_su_kien),
    FOREIGN KEY (ma_cuoc) REFERENCES cuoc_ho_tro_chung(ma_cuoc),
    FOREIGN KEY (ma_nguoi_thuc_hien) REFERENCES nguoi_dung(ma_nguoi_dung)
) ENGINE=InnoDB;
