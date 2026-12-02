package com.beautyshop.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class TriThuc_Repository {
    private final JdbcClient jdbc;
    TriThuc_Repository(JdbcClient jdbc) { this.jdbc = jdbc; }

    public List<Faq> faqCongKhai() {
        return jdbc.sql("""
            SELECT ma_faq, cau_hoi, cau_tra_loi, url_nguon, ngay_cap_nhat
            FROM bai_viet_faq WHERE dang_hoat_dong = TRUE AND url_nguon IS NOT NULL
            ORDER BY ma_faq
            """).query((rs, row) -> new Faq(rs.getLong(1), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getObject(5, LocalDateTime.class))).list();
    }

    public List<SanPham> sanPhamCongKhai() {
        return jdbc.sql("""
            SELECT s.duong_dan, s.ten_san_pham, t.ten_thuong_hieu, d.ten_danh_muc
            FROM san_pham s
            JOIN thuong_hieu t ON t.ma_thuong_hieu = s.ma_thuong_hieu
            JOIN danh_muc d ON d.ma_danh_muc = s.ma_danh_muc
            WHERE s.dang_hoat_dong AND t.dang_hoat_dong AND d.dang_hoat_dong
              AND EXISTS (SELECT 1 FROM bien_the_san_pham b WHERE b.ma_san_pham = s.ma_san_pham AND b.dang_hoat_dong)
            ORDER BY s.ma_san_pham
            """).query((rs, row) -> new SanPham(rs.getString(1), rs.getString(2),
                rs.getString(3), rs.getString(4))).list();
    }

    public List<TheSanPham> theCongKhai() {
        return docTheCongKhai(false);
    }

    public List<TheSanPham> bienTheCongKhai() {
        return docTheCongKhai(true);
    }

    public record KienThuc(String slug, String ten, String truong, String noiDung, String url) {}

    public List<KienThuc> daDuyet() {
        return jdbc.sql("""
            SELECT s.duong_dan,s.ten_san_pham,k.truong,k.noi_dung,k.url_nguon
            FROM kien_thuc_san_pham k JOIN san_pham s USING(ma_san_pham)
            JOIN danh_muc d USING(ma_danh_muc) JOIN thuong_hieu t USING(ma_thuong_hieu)
            WHERE k.trang_thai='APPROVED' AND s.dang_hoat_dong AND d.dang_hoat_dong AND t.dang_hoat_dong
            AND EXISTS(SELECT 1 FROM bien_the_san_pham b WHERE b.ma_san_pham=s.ma_san_pham AND b.dang_hoat_dong)
            ORDER BY s.ma_san_pham,k.truong
            """).query((r,i) -> new KienThuc(r.getString(1),r.getString(2),r.getString(3),
                r.getString(4),r.getString(5))).list();
    }

    private List<TheSanPham> docTheCongKhai(boolean tatCaBienThe) {
        return docTheCongKhai(tatCaBienThe,null,new BoLoc(null,null,false,false,false,null,null));
    }

    public List<TheSanPham> theTheoSku(List<String> skus,java.math.BigDecimal giaToiDa) {
        return locThe(skus,new BoLoc(null,giaToiDa,false,false,false,null,null));
    }
    public record BoLoc(java.math.BigDecimal min,java.math.BigDecimal max,boolean tren,boolean duoi,
                        boolean conHang,String brand,String category) {}
    public List<TheSanPham> locThe(List<String> skus,BoLoc loc) {
        if(skus.isEmpty() || skus.size()>16) return List.of();
        return docTheCongKhai(true,skus,loc);
    }

    private List<TheSanPham> docTheCongKhai(boolean tatCaBienThe,List<String> skus,BoLoc loc) {
        String filter=skus==null?"":" AND b.sku IN (:skus)";
        if(loc.min()!=null)filter+=loc.tren()?" AND b.gia_ban>:min":" AND b.gia_ban>=:min";
        if(loc.max()!=null)filter+=loc.duoi()?" AND b.gia_ban<:max":" AND b.gia_ban<=:max";
        if(loc.conHang())filter+=" AND b.so_luong_trong_kho>b.so_luong_tam_giu";
        if(loc.brand()!=null)filter+=" AND t.ten_thuong_hieu=:brand";
        if(loc.category()!=null)filter+=" AND d.ten_danh_muc=:category";
        var query=jdbc.sql("""
            WITH hien_hanh AS (
                SELECT s.ma_san_pham, b.sku, s.ten_san_pham, t.ten_thuong_hieu,
                    COALESCE(b.url_hinh_anh,s.url_anh_dai_dien) anh,b.gia_ban,
                    b.so_luong_trong_kho-b.so_luong_tam_giu ton,s.duong_dan,b.ma_bien_the,
                    b.ten_bien_the,(SELECT k.noi_dung FROM kien_thuc_san_pham k WHERE
                    k.ma_san_pham=s.ma_san_pham AND k.truong='skin_types_vi' AND k.trang_thai='APPROVED') loai_da_phu_hop,
                    (SELECT k.noi_dung FROM kien_thuc_san_pham k WHERE k.ma_san_pham=s.ma_san_pham
                      AND k.truong='skin_concerns_vi' AND k.trang_thai='APPROVED') van_de_da,
                    ROW_NUMBER() OVER(PARTITION BY s.ma_san_pham ORDER BY
                    (b.so_luong_trong_kho>b.so_luong_tam_giu) DESC,b.gia_ban,b.ma_bien_the) vi_tri
                FROM san_pham s JOIN bien_the_san_pham b USING(ma_san_pham)
                JOIN thuong_hieu t USING(ma_thuong_hieu) JOIN danh_muc d USING(ma_danh_muc)
                WHERE s.dang_hoat_dong AND b.dang_hoat_dong AND t.dang_hoat_dong AND d.dang_hoat_dong %s)
            SELECT * FROM hien_hanh WHERE :tatCa OR vi_tri=1 ORDER BY ma_san_pham,vi_tri
            """.formatted(filter)).param("tatCa", tatCaBienThe);
        if(skus!=null)query=query.param("skus",skus);
        if(loc.min()!=null)query=query.param("min",loc.min());
        if(loc.max()!=null)query=query.param("max",loc.max());
        if(loc.brand()!=null)query=query.param("brand",loc.brand());
        if(loc.category()!=null)query=query.param("category",loc.category());
        return query.query((rs,row) -> new TheSanPham(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getString(4),
                AnhBienTheHienThi.hopLe(rs.getString(5)),rs.getBigDecimal(6),rs.getInt(7),rs.getString(8),rs.getLong(9),
                rs.getString(10),rs.getString(11),rs.getString(12))).list().stream()
                .filter(sp -> sp.slug().matches("[a-z0-9]+(?:-[a-z0-9]+)*")).toList();
    }

    public List<Long> banChay() {
        return jdbc.sql(ThongKe_Repository.DON_DA_THU + """
            SELECT b.ma_san_pham FROM don_da_thu d JOIN chi_tiet_don_hang c USING(ma_don_hang)
            JOIN bien_the_san_pham b USING(ma_bien_the) WHERE d.ngay_thu >= TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 30 DAY
            GROUP BY b.ma_san_pham ORDER BY SUM(c.so_luong) DESC,b.ma_san_pham
            """).query(Long.class).list();
    }

    public List<Long> yeuThich() {
        return jdbc.sql("SELECT ma_san_pham FROM san_pham_yeu_thich GROUP BY ma_san_pham ORDER BY COUNT(*) DESC,ma_san_pham")
            .query(Long.class).list();
    }

    public record TheSanPham(long id,String sku,String name,String brand,String imageUrl,java.math.BigDecimal priceVnd,
        int availability,String slug,long variantId,String variant,String skin,String concerns) {
        public TheSanPham(long id,String sku,String name,String brand,String imageUrl,java.math.BigDecimal priceVnd,
                int availability,String slug,long variantId,String variant,String skin){
            this(id,sku,name,brand,imageUrl,priceVnd,availability,slug,variantId,variant,skin,null);
        }
        public String getProductUrl() { return "/products/" + slug + "?variant=" + variantId; }
    }

    public record Faq(long ma, String cauHoi, String cauTraLoi, String url, LocalDateTime ngayCapNhat) {}
    public record SanPham(String slug, String ten, String thuongHieu, String danhMuc) {}
}
