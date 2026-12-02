-- Snapshot lịch sử. Không dùng bảng này để xác thực hoặc cấp quyền.
CREATE TABLE luu_tru_oauth_v6 (
    ma_nguoi_dung BIGINT NOT NULL PRIMARY KEY,
    vai_tro VARCHAR(20) NOT NULL,
    nha_cung_cap VARCHAR(20) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    ma_dinh_danh_nha_cung_cap VARCHAR(255) CHARACTER SET ascii COLLATE ascii_bin NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Lưu cả Admin và các liên kết đã gỡ hoặc đổi chủ trong mô hình mới.
INSERT INTO luu_tru_oauth_v6 (ma_nguoi_dung, vai_tro, nha_cung_cap, ma_dinh_danh_nha_cung_cap)
SELECT ma_nguoi_dung, vai_tro, nha_cung_cap_oauth, ma_danh_tinh_oauth
FROM nguoi_dung
WHERE nha_cung_cap_oauth IS NOT NULL OR ma_danh_tinh_oauth IS NOT NULL;

ALTER TABLE nguoi_dung
    DROP CONSTRAINT ck_nguoi_dung_danh_tinh_oauth,
    DROP INDEX uq_nguoi_dung_danh_tinh_oauth,
    DROP COLUMN nha_cung_cap_oauth,
    DROP COLUMN ma_danh_tinh_oauth;
