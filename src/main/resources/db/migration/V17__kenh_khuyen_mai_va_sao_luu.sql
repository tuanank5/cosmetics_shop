ALTER TABLE chien_dich_thong_bao
    ADD kenh VARCHAR(8) NOT NULL DEFAULT 'WEB',
    ADD loai VARCHAR(40) NOT NULL DEFAULT 'Khuyến mãi',
    ADD ma_phieu BIGINT NULL REFERENCES phieu_giam_gia(ma_phieu_giam_gia),
    ADD hieu_luc_tu DATETIME NULL,
    ADD hieu_luc_den DATETIME NULL,
    ADD loc_xac_minh BOOLEAN NOT NULL DEFAULT FALSE,
    ADD loc_dong_y BOOLEAN NOT NULL DEFAULT FALSE;

CREATE TABLE tuy_chon_thu (
    ma_nguoi_dung BIGINT PRIMARY KEY REFERENCES nguoi_dung(ma_nguoi_dung),
    dong_y BOOLEAN NOT NULL, email_bam CHAR(64) NOT NULL,
    ngay_doi DATETIME(6) NOT NULL, nguon VARCHAR(20) NOT NULL, chinh_sach VARCHAR(16) NOT NULL
);
CREATE TABLE lich_su_dong_y (
    ma BIGINT PRIMARY KEY AUTO_INCREMENT, ma_nguoi_dung BIGINT NOT NULL REFERENCES nguoi_dung(ma_nguoi_dung),
    dong_y BOOLEAN NOT NULL, email_bam CHAR(64) NOT NULL, ngay_doi DATETIME(6) NOT NULL,
    nguon VARCHAR(20) NOT NULL, chinh_sach VARCHAR(16) NOT NULL
);
CREATE TABLE chan_thu_quang_cao (email_bam CHAR(64) PRIMARY KEY);
CREATE TABLE thu_quang_cao (
    ma BIGINT PRIMARY KEY AUTO_INCREMENT, ma_chien_dich CHAR(36) NOT NULL REFERENCES chien_dich_thong_bao(ma_chien_dich),
    ma_nguoi_dung BIGINT NOT NULL REFERENCES nguoi_dung(ma_nguoi_dung), email_bam CHAR(64) NOT NULL,
    trang_thai VARCHAR(24) NOT NULL DEFAULT 'QUEUED', lan_thu INT NOT NULL DEFAULT 0,
    thu_lai DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), bat_dau DATETIME(6), huy_bam CHAR(64) UNIQUE,
    UNIQUE (ma_chien_dich,ma_nguoi_dung), KEY ix_thu_gui(trang_thai,thu_lai), KEY ix_thu_han(email_bam,bat_dau)
);
CREATE TABLE dieu_phoi_thu (ma INT PRIMARY KEY);
INSERT INTO dieu_phoi_thu VALUES (1);
CREATE TABLE tac_vu_sao_luu (
    ma CHAR(36) PRIMARY KEY, ma_admin BIGINT NOT NULL REFERENCES nguoi_dung(ma_nguoi_dung),
    ngay_tao DATETIME(6) NOT NULL, cap_nhat DATETIME(6) NOT NULL, trang_thai VARCHAR(16) NOT NULL,
    dung_luong BIGINT, flyway VARCHAR(30), nguon VARCHAR(160), sha256 CHAR(64), ghi_chu VARCHAR(200)
);
CREATE TABLE nhat_ky_sao_luu (
    ma BIGINT PRIMARY KEY AUTO_INCREMENT, tac_vu CHAR(36) NOT NULL REFERENCES tac_vu_sao_luu(ma),
    ma_admin BIGINT NOT NULL, thao_tac VARCHAR(24) NOT NULL, ngay DATETIME(6) NOT NULL
);
CREATE TABLE dieu_phoi_sao_luu (ma INT PRIMARY KEY);
INSERT INTO dieu_phoi_sao_luu VALUES (1);
CREATE TABLE lan_gui_quang_cao (
    ma BIGINT PRIMARY KEY AUTO_INCREMENT, ma_thu BIGINT NOT NULL REFERENCES thu_quang_cao(ma),
    bat_dau DATETIME(6) NOT NULL, KEY ix_lan_gui_gio(bat_dau)
);
