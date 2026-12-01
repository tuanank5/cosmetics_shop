-- Đọc fixture soTienThangThuVaThangHoanDocLap sau khi chạy trên schema QA riêng.
-- Ngày trên ledger có thể thuộc kỳ khác ngày thu.
SELECT t.ma_lan_thanh_toan,
       t.trang_thai AS trang_thai_hien_tai,
       t.ngay_thanh_toan AS ngay_thu_utc,
       h.ngay_thuc_chi AS ngay_hoan_utc,
       CASE WHEN t.trang_thai = 'PAID' THEN t.so_tien ELSE 0 END AS thu_theo_loc_cu,
       t.so_tien AS tong_thu_da_xac_minh,
       CASE WHEN h.trang_thai = 'SUCCEEDED' AND h.ma_chung_tu IS NOT NULL
                 AND h.ngay_thuc_chi IS NOT NULL THEN h.so_tien_yeu_cau ELSE 0 END AS hoan_da_chi
FROM lan_thanh_toan t
JOIN so_hoan_tien h USING (ma_lan_thanh_toan)
WHERE t.ngay_thanh_toan >= '2001-11-01' AND t.ngay_thanh_toan < '2001-12-01'
  AND t.so_tien = 999000 AND h.nguon_thuc_thu = 'COD_RECORDED';
