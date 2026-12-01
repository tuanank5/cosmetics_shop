ALTER TABLE san_pham
    ADD COLUMN url_anh_dai_dien VARCHAR(255) NULL,
    ADD INDEX idx_san_pham_url_anh_dai_dien (url_anh_dai_dien);
