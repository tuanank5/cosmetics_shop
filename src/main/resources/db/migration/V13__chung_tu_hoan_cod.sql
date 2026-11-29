ALTER TABLE so_hoan_tien
    ADD COLUMN ngay_thuc_chi DATETIME(6) NULL,
    ADD UNIQUE KEY uq_so_hoan_tien_chung_tu (ma_chung_tu),
    ADD CONSTRAINT ck_so_hoan_tien_thuc_chi_cod CHECK (
        cong_thanh_toan <> 'COD' OR trang_thai <> 'SUCCEEDED' OR ngay_thuc_chi IS NOT NULL
    );
