CREATE TABLE chien_dich_thong_bao (
    ma_chien_dich CHAR(36) PRIMARY KEY,
    ma_admin BIGINT NOT NULL,
    tieu_de VARCHAR(120) NOT NULL,
    noi_dung VARCHAR(2000) NOT NULL,
    duong_dan VARCHAR(160) NOT NULL,
    kieu_nguoi_nhan VARCHAR(20) NOT NULL,
    ngay_tao DATETIME(6) NOT NULL,
    ngay_gui DATETIME(6) NULL,
    so_nguoi_nhan BIGINT NULL,
    correlation_gui CHAR(36) NULL UNIQUE,
    FOREIGN KEY (ma_admin) REFERENCES nguoi_dung(ma_nguoi_dung),
    CHECK (kieu_nguoi_nhan IN ('ALL_ACTIVE', 'SELECTED')),
    CHECK ((ngay_gui IS NULL AND so_nguoi_nhan IS NULL AND correlation_gui IS NULL)
        OR (ngay_gui IS NOT NULL AND so_nguoi_nhan IS NOT NULL AND so_nguoi_nhan > 0 AND correlation_gui IS NOT NULL))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE muc_tieu_thong_bao (
    ma_chien_dich CHAR(36) NOT NULL,
    ma_nguoi_dung BIGINT NOT NULL,
    PRIMARY KEY (ma_chien_dich, ma_nguoi_dung),
    FOREIGN KEY (ma_chien_dich) REFERENCES chien_dich_thong_bao(ma_chien_dich),
    FOREIGN KEY (ma_nguoi_dung) REFERENCES nguoi_dung(ma_nguoi_dung)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE thong_bao_nguoi_dung (
    ma_chien_dich CHAR(36) NOT NULL,
    ma_nguoi_dung BIGINT NOT NULL,
    ngay_doc DATETIME(6) NULL,
    PRIMARY KEY (ma_chien_dich, ma_nguoi_dung),
    KEY ix_thong_bao_hop_thu (ma_nguoi_dung, ngay_doc, ma_chien_dich),
    FOREIGN KEY (ma_chien_dich) REFERENCES chien_dich_thong_bao(ma_chien_dich),
    FOREIGN KEY (ma_nguoi_dung) REFERENCES nguoi_dung(ma_nguoi_dung)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
