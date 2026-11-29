ALTER TABLE lan_thanh_toan ADD UNIQUE KEY uq_lan_thanh_toan_so_hoan
    (ma_lan_thanh_toan, cong_thanh_toan, so_tien);

CREATE TABLE so_hoan_tien (
    ma_yeu_cau_hoan CHAR(36) NOT NULL PRIMARY KEY,
    ma_lan_thanh_toan BIGINT NOT NULL,
    cong_thanh_toan VARCHAR(20) NOT NULL,
    so_tien_thuc_thu DECIMAL(15,0) NOT NULL,
    so_tien_yeu_cau DECIMAL(15,0) NOT NULL,
    trang_thai VARCHAR(20) NOT NULL,
    nguon_thuc_thu VARCHAR(20) NOT NULL,
    correlation_id CHAR(36) NOT NULL,
    khoa_idempotency CHAR(36) NOT NULL,
    ma_nguoi_tao BIGINT NOT NULL,
    ma_nguoi_cap_nhat BIGINT NOT NULL,
    ngay_tao DATETIME(6) NOT NULL,
    ngay_cap_nhat DATETIME(6) NOT NULL,
    ma_chung_tu VARCHAR(80) NULL,
    UNIQUE KEY uq_so_hoan_tien_lan (ma_lan_thanh_toan),
    UNIQUE KEY uq_so_hoan_tien_idempotency (khoa_idempotency),
    UNIQUE KEY uq_so_hoan_tien_correlation (correlation_id),
    CONSTRAINT fk_so_hoan_tien_lan FOREIGN KEY (ma_lan_thanh_toan, cong_thanh_toan, so_tien_thuc_thu)
        REFERENCES lan_thanh_toan (ma_lan_thanh_toan, cong_thanh_toan, so_tien),
    CONSTRAINT fk_so_hoan_tien_nguoi_tao FOREIGN KEY (ma_nguoi_tao) REFERENCES nguoi_dung(ma_nguoi_dung),
    CONSTRAINT fk_so_hoan_tien_nguoi_cap_nhat FOREIGN KEY (ma_nguoi_cap_nhat) REFERENCES nguoi_dung(ma_nguoi_dung),
    CONSTRAINT ck_so_hoan_tien_toan_phan CHECK (so_tien_yeu_cau > 0 AND so_tien_yeu_cau = so_tien_thuc_thu),
    CONSTRAINT ck_so_hoan_tien_nguon CHECK (
        (cong_thanh_toan = 'COD' AND nguon_thuc_thu = 'COD_RECORDED')
        OR (cong_thanh_toan = 'MOMO' AND nguon_thuc_thu = 'PROVIDER_VERIFIED')
        OR (cong_thanh_toan = 'MOMO_MOCK' AND nguon_thuc_thu = 'MOCK')
    ),
    CONSTRAINT ck_so_hoan_tien_trang_thai CHECK (
        trang_thai IN ('PENDING', 'FAILED')
        OR (trang_thai = 'SUCCEEDED' AND nguon_thuc_thu <> 'MOCK'
            AND ma_chung_tu IS NOT NULL AND ma_chung_tu REGEXP '^[A-Za-z0-9][A-Za-z0-9._:/-]{0,79}$')
    )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
