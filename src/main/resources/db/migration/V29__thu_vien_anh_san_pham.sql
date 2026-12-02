CREATE TABLE anh_san_pham (
    ma_anh_san_pham BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    ma_san_pham BIGINT NOT NULL,
    url_hinh_anh VARCHAR(255) NOT NULL,
    thu_tu INT NOT NULL CHECK (thu_tu BETWEEN 1 AND 3),
    anh_chinh BOOLEAN NOT NULL CHECK (anh_chinh IN (0, 1)),
    ma_san_pham_co_anh_chinh BIGINT GENERATED ALWAYS AS (
        CASE WHEN anh_chinh = 1 THEN ma_san_pham ELSE NULL END
    ) PERSISTENT,
    CONSTRAINT fk_anh_san_pham FOREIGN KEY (ma_san_pham) REFERENCES san_pham(ma_san_pham),
    UNIQUE KEY uq_anh_san_pham_url (url_hinh_anh),
    UNIQUE KEY uq_anh_san_pham_thu_tu (ma_san_pham, thu_tu),
    UNIQUE KEY uq_anh_san_pham_anh_chinh (ma_san_pham_co_anh_chinh)
);
