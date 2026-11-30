package com.beautyshop.repository;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class LuaChonQuanTri_Repository {
    private final JdbcClient jdbc;

    public LuaChonQuanTri_Repository(JdbcClient jdbc) { this.jdbc = jdbc; }

    private static final String PRODUCTS = """
        FROM san_pham s JOIN thuong_hieu t USING (ma_thuong_hieu) JOIN danh_muc d USING (ma_danh_muc)
        """;
    public static final String PUBLIC_PRODUCT = """
        s.dang_hoat_dong AND t.dang_hoat_dong AND d.dang_hoat_dong AND EXISTS
        (SELECT 1 FROM bien_the_san_pham v WHERE v.ma_san_pham=s.ma_san_pham AND v.dang_hoat_dong)
        """;

    public record LuaChon(String value, String label) {}

    public List<LuaChon> tim(String loai, String q, int page, List<String> selected) {
        String source = switch (loai) {
            case "sanPham", "dich" -> {
                boolean dich = loai.equals("dich");
                String value = dich ? "CONCAT('/products/',s.duong_dan)" : "CAST(s.ma_san_pham AS CHAR)";
                yield "SELECT " + value + " val, CONCAT(s.ten_san_pham,' · ',t.ten_thuong_hieu,' #',COALESCE(s.ma_hien_thi,s.ma_san_pham),"
                    + "IF(s.dang_hoat_dong,'',' · Ngừng hoạt động')) label, s.ma_san_pham productId, s.duong_dan extra "
                    + PRODUCTS + (dich ? " WHERE " + PUBLIC_PRODUCT : "");
            }
            case "danhMuc" -> catalog("danh_muc");
            case "thuongHieu" -> catalog("thuong_hieu");
            case "khach", "nguoiDung" -> """
                SELECT CAST(ma_nguoi_dung AS CHAR) val, CONCAT(ho_ten,' · ',COALESCE(ma_hien_thi,ma_nguoi_dung)) label,
                       NULL productId, email extra FROM nguoi_dung WHERE vai_tro='CUSTOMER'
                """ + (loai.equals("nguoiDung") && !selected.isEmpty() ? "" : " AND kich_hoat");
            default -> throw new IllegalArgumentException();
        };
        String sql = "SELECT val,label FROM (" + source + ") choices WHERE ";
        if (!selected.isEmpty()) {
            return jdbc.sql(sql + "val IN (:ids)").param("ids",selected)
                .query((r,n) -> new LuaChon(r.getString(1),r.getString(2))).list();
        }
        return jdbc.sql(sql + """
            (LOCATE(:q,label)>0 OR LOCATE(:q,extra)>0 OR val=:q OR :q='' OR EXISTS
            (SELECT 1 FROM bien_the_san_pham b WHERE b.ma_san_pham=choices.productId AND LOCATE(:q,b.sku)>0))
            ORDER BY label,val LIMIT 20 OFFSET :offset
            """).param("q",q).param("offset",20L*page)
            .query((r,n) -> new LuaChon(r.getString(1),r.getString(2))).list();
    }

    private String catalog(String table) {
        return "SELECT CAST(ma_"+table+" AS CHAR) val, CONCAT(ten_"+table+
            ",' · ',COALESCE(ma_hien_thi,ma_"+table+"),IF(dang_hoat_dong,'',' · Ngừng hoạt động')) label, NULL productId, duong_dan extra FROM "+table;
    }
}
