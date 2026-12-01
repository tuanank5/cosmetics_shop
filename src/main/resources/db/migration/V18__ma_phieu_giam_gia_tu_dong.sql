CREATE TABLE thu_tu_phieu_giam_gia_ngay (
    ngay DATE PRIMARY KEY,
    thu_tu BIGINT NOT NULL
) ENGINE=InnoDB;

-- Giữ dấu vết yêu cầu kể cả khi voucher đã được xóa.
CREATE TABLE yeu_cau_tao_phieu_giam_gia (
    ma_yeu_cau CHAR(36) CHARACTER SET ascii COLLATE ascii_bin PRIMARY KEY,
    ma_phieu_giam_gia BIGINT NULL
) ENGINE=InnoDB;
