package com.beautyshop.analytics;

import com.beautyshop.analytics.Analytics_Adapter.Loai;
import com.beautyshop.analytics.Analytics_Adapter.TinHieu;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class Analytics_Repository {
    private static final int GIOI_HAN_PHIEN = 120;
    private static final int GIOI_HAN_LUA_CHON = 2400;
    private final JdbcClient jdbc;
    private final JdbcTemplate batch;

    Analytics_Repository(JdbcClient jdbc, JdbcTemplate batch) {
        this.jdbc = jdbc;
        this.batch = batch;
    }

    void taoDongY(String ma, LocalDateTime luc, LocalDateTime hetHan) {
        jdbc.sql("INSERT INTO lua_chon_phan_tich (ma_lua_chon, ngay_dong_y, ngay_het_han) VALUES (?, ?, ?)")
            .params(ma, luc, hetHan).update();
    }

    boolean conDongY(String ma, LocalDateTime luc) {
        return jdbc.sql("SELECT 1 FROM lua_chon_phan_tich WHERE ma_lua_chon = ? AND ngay_het_han > ?")
            .params(ma, luc).query(Integer.class).optional().isPresent();
    }

    void rutDongY(String ma) {
        jdbc.sql("DELETE FROM lua_chon_phan_tich WHERE ma_lua_chon = ?").param(ma).update();
    }

    record ChoGhi(String maSuKien, String luaChon, String phien, LocalDateTime luc, TinHieu tinHieu) {}

    @Transactional
    public int ghiNhom(String ma, String phien, List<ChoGhi> nhom, LocalDateTime hienTai) {
        var ngayDongY = jdbc.sql("""
            SELECT ngay_dong_y FROM lua_chon_phan_tich WHERE ma_lua_chon = ? AND ngay_het_han > ? FOR UPDATE
            """).params(ma, hienTai).query(LocalDateTime.class).optional();
        if (ngayDongY.isEmpty()) return 0;
        int conLai = jdbc.sql("""
            SELECT COUNT(*), COALESCE(SUM(ma_phien = ?), 0) FROM su_kien_phan_tich WHERE ma_lua_chon = ?
            """).params(phien, ma).query((rs, n) -> (int) Math.min(GIOI_HAN_LUA_CHON - rs.getLong(1),
                GIOI_HAN_PHIEN - rs.getLong(2))).single();
        var dong = new ArrayList<Object[]>();
        for (ChoGhi suKien : nhom) {
            if (dong.size() >= conLai) break;
            if (suKien.luc().isBefore(ngayDongY.get())) continue;
            var tin = suKien.tinHieu();
            String khoaDon = null;
            if (tin.loai() == Loai.order_completed) {
                khoaDon = khoaDonHopLe(tin, ngayDongY.get()).orElse(null);
                if (khoaDon == null) continue;
            }
            dong.add(new Object[] {suKien.maSuKien(), ma, phien, suKien.luc(), tin.loai().name(),
                tin.tuyen().name(), tin.sanPham(), tin.bienThe(), khoaDon});
        }
        if (dong.isEmpty()) return 0;
        return batch.batchUpdate("""
            INSERT INTO su_kien_phan_tich
            (ma_su_kien, ma_lua_chon, ma_phien, thoi_diem, loai, tuyen, ma_san_pham, ma_bien_the, ma_don_khu_trung)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE ma_su_kien = ma_su_kien
            """, dong).length;
    }

    private Optional<String> khoaDonHopLe(TinHieu tin, LocalDateTime dongY) {
        return jdbc.sql("""
            SELECT SHA2(CONCAT(HEX(k.bi_mat), ':', d.ma_don_hang), 256)
            FROM don_hang d CROSS JOIN khoa_phan_tich k
            WHERE k.ma_khoa = 1 AND d.ma_don_hang = ? AND d.ma_nguoi_dung = ? AND d.ngay_tao >= ?
              AND d.trang_thai IN ('PENDING_CONFIRMATION', 'CONFIRMED', 'PACKING', 'SHIPPING', 'DELIVERED')
              AND (d.phuong_thuc_thanh_toan = 'COD' OR (d.phuong_thuc_thanh_toan = 'MOMO' AND EXISTS (
                  SELECT 1 FROM lan_thanh_toan t WHERE t.ma_don_hang = d.ma_don_hang AND t.cong_thanh_toan = 'MOMO'
                    AND t.trang_thai = 'PAID' AND t.so_tien = d.tong_thanh_toan AND t.ngay_thanh_toan IS NOT NULL)))
            """).params(tin.don(), tin.chuDon(), dongY).query(String.class).optional();
    }

    void donHetHan(LocalDateTime hienTai, LocalDateTime moc) {
        jdbc.sql("DELETE FROM su_kien_phan_tich WHERE thoi_diem < ? ORDER BY thoi_diem LIMIT 1000").param(moc).update();
        jdbc.sql("DELETE FROM lua_chon_phan_tich WHERE ngay_het_han <= ? ORDER BY ngay_het_han LIMIT 20")
            .param(hienTai).update();
    }

    public record TheoNgay(LocalDate ngay, long phien, long luotXem, long xemSanPham, long themGio, long checkout, long don) {}
    public record SanPham(long ma, String ten, long luotXem) {}
    public record Pheu(long xem, long them, long checkout, long don) {}

    List<TheoNgay> theoNgay(LocalDateTime tu, LocalDateTime den) {
        return jdbc.sql("""
            SELECT DATE(thoi_diem + INTERVAL 7 HOUR) AS ngay, COUNT(DISTINCT ma_phien),
                   SUM(loai = 'page_view'), SUM(loai = 'product_view'), SUM(loai = 'add_to_cart'),
                   SUM(loai = 'checkout_start'), SUM(loai = 'order_completed')
            FROM su_kien_phan_tich WHERE thoi_diem >= ? AND thoi_diem < ? GROUP BY ngay ORDER BY ngay
            """).params(tu, den).query((rs, n) -> new TheoNgay(rs.getObject(1, LocalDate.class), rs.getLong(2),
            rs.getLong(3), rs.getLong(4), rs.getLong(5), rs.getLong(6), rs.getLong(7))).list();
    }

    List<SanPham> xemNhieu(LocalDateTime tu, LocalDateTime den) {
        return jdbc.sql("""
            SELECT e.ma_san_pham, s.ten_san_pham, COUNT(*) AS luot
            FROM su_kien_phan_tich e LEFT JOIN san_pham s ON s.ma_san_pham = e.ma_san_pham
            WHERE e.loai = 'product_view' AND e.thoi_diem >= ? AND e.thoi_diem < ? AND e.ma_san_pham IS NOT NULL
            GROUP BY e.ma_san_pham, s.ten_san_pham ORDER BY luot DESC, e.ma_san_pham LIMIT 10
            """).params(tu, den).query((rs, n) -> new SanPham(rs.getLong(1), rs.getString(2), rs.getLong(3))).list();
    }

    Pheu pheu(LocalDateTime tu, LocalDateTime den) {
        return jdbc.sql("""
            SELECT COUNT(xem), COALESCE(SUM(xem <= them), 0),
                   COALESCE(SUM(xem <= them AND them <= checkout), 0),
                   COALESCE(SUM(xem <= them AND them <= checkout AND checkout <= don), 0)
            FROM (
              SELECT MIN(CASE WHEN loai = 'page_view' THEN thoi_diem END) xem,
                     MIN(CASE WHEN loai = 'add_to_cart' THEN thoi_diem END) them,
                     MIN(CASE WHEN loai = 'checkout_start' THEN thoi_diem END) checkout,
                     MIN(CASE WHEN loai = 'order_completed' THEN thoi_diem END) don
              FROM su_kien_phan_tich WHERE thoi_diem >= ? AND thoi_diem < ? GROUP BY ma_phien
            ) p
            """).params(tu, den).query((rs, n) -> new Pheu(rs.getLong(1), rs.getLong(2), rs.getLong(3), rs.getLong(4))).single();
    }
}
