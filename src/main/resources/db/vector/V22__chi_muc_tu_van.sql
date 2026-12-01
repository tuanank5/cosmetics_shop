CREATE TABLE chi_muc_tu_van (
    ma_vector BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_doan VARCHAR(320) NOT NULL UNIQUE,
    loai_nguon VARCHAR(16) NOT NULL,
    ma_nguon VARCHAR(300) NOT NULL,
    sku VARCHAR(150),
    slug VARCHAR(255),
    thu_tu INT NOT NULL,
    bam_noi_dung CHAR(64) NOT NULL,
    cap_nhat DATETIME(6) NOT NULL,
    mo_hinh VARCHAR(120) NOT NULL,
    so_chieu INT NOT NULL,
    cong_khai BOOLEAN NOT NULL,
    vector_nguon VECTOR(1536) NOT NULL,
    VECTOR INDEX (vector_nguon) DISTANCE=cosine
);
