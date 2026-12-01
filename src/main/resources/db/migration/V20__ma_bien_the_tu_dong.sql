-- Dùng cùng ngày tạo, hàm và sequence với trigger sản phẩm của V15.
UPDATE san_pham
SET ma_hien_thi = dinh_dang_ma_nghiep_vu('SP', ngay_tao, NEXT VALUE FOR thu_tu_sp)
WHERE ma_hien_thi IS NULL OR ma_hien_thi = '';

ALTER TABLE san_pham ADD COLUMN so_thu_tu_bien_the BIGINT NOT NULL DEFAULT 0;

-- Kế thừa mốc của SKU đã dùng quy ước này trong dữ liệu cũ, kể cả SKU ngừng bán.
UPDATE san_pham s
JOIN (
    SELECT p.ma_san_pham,
           MAX(CAST(SUBSTRING(b.sku, CHAR_LENGTH(p.ma_hien_thi) + 4) AS UNSIGNED)) AS thu_tu_cu
    FROM san_pham p
    JOIN bien_the_san_pham b ON b.ma_san_pham = p.ma_san_pham
    WHERE LEFT(b.sku, CHAR_LENGTH(p.ma_hien_thi) + 3) = CONCAT(p.ma_hien_thi, '-BT')
      AND SUBSTRING(b.sku, CHAR_LENGTH(p.ma_hien_thi) + 4) REGEXP '^[0-9]{3,18}$'
    GROUP BY p.ma_san_pham
) cu ON cu.ma_san_pham = s.ma_san_pham
SET s.so_thu_tu_bien_the = cu.thu_tu_cu;
