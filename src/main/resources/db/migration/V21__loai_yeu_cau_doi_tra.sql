-- NULL dành cho hồ sơ trước khi có phân loại, giữ cách đối soát V11.
ALTER TABLE yeu_cau_doi_tra ADD COLUMN loai_yeu_cau VARCHAR(24) NULL,
    ADD CONSTRAINT ck_loai_yeu_cau_doi_tra CHECK (loai_yeu_cau IN ('DOI_HANG', 'TRA_TOAN_BO'));

CREATE TABLE bang_chung_doi_tra (
    ma_tep CHAR(36) PRIMARY KEY,
    ma_yeu_cau BIGINT NOT NULL,
    mime VARCHAR(32) NOT NULL,
    so_byte BIGINT NOT NULL,
    sha256 CHAR(64) NOT NULL,
    ngay_gui DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (ma_yeu_cau) REFERENCES yeu_cau_doi_tra(ma_yeu_cau_doi_tra)
) ENGINE=InnoDB;

CREATE TABLE nhat_ky_xu_ly_doi_tra (
    ma_thao_tac CHAR(36) PRIMARY KEY,
    ghi_chu VARCHAR(500) NOT NULL,
    ma_bien_the BIGINT NULL,
    ton_truoc INT NULL,
    ton_sau INT NULL,
    FOREIGN KEY (ma_thao_tac) REFERENCES thao_tac_doi_tra(ma_thao_tac),
    FOREIGN KEY (ma_bien_the) REFERENCES bien_the_san_pham(ma_bien_the)
) ENGINE=InnoDB;
