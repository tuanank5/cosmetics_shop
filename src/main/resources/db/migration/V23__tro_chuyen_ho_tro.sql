CREATE TABLE cuoc_ho_tro (
    ma_yeu_cau BIGINT PRIMARY KEY,
    da_xu_ly BOOLEAN NOT NULL DEFAULT FALSE,
    cap_nhat DATETIME(6) NOT NULL DEFAULT UTC_TIMESTAMP(6),
    INDEX idx_ho_tro_inbox (da_xu_ly, cap_nhat),
    FOREIGN KEY (ma_yeu_cau) REFERENCES yeu_cau_doi_tra(ma_yeu_cau_doi_tra)
) ENGINE=InnoDB;

CREATE TABLE tin_ho_tro (
    ma_tin BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_yeu_cau BIGINT NOT NULL,
    ma_nguoi_gui BIGINT NOT NULL,
    tu_nhan_vien BOOLEAN NOT NULL,
    ma_gui CHAR(36) NOT NULL,
    noi_dung VARCHAR(1000) NOT NULL,
    ngay_gui DATETIME(6) NOT NULL DEFAULT UTC_TIMESTAMP(6),
    UNIQUE (ma_yeu_cau, ma_nguoi_gui, ma_gui),
    INDEX idx_tin_ho_tro_cursor (ma_yeu_cau, ma_tin),
    INDEX idx_tin_ho_tro_rate (ma_nguoi_gui, ngay_gui),
    FOREIGN KEY (ma_yeu_cau) REFERENCES cuoc_ho_tro(ma_yeu_cau),
    FOREIGN KEY (ma_nguoi_gui) REFERENCES nguoi_dung(ma_nguoi_dung)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE doc_tin_ho_tro (
    ma_yeu_cau BIGINT NOT NULL,
    ma_nguoi_doc BIGINT NOT NULL,
    ma_tin_cuoi BIGINT NOT NULL,
    PRIMARY KEY (ma_yeu_cau, ma_nguoi_doc),
    FOREIGN KEY (ma_yeu_cau) REFERENCES cuoc_ho_tro(ma_yeu_cau),
    FOREIGN KEY (ma_nguoi_doc) REFERENCES nguoi_dung(ma_nguoi_dung)
) ENGINE=InnoDB;
