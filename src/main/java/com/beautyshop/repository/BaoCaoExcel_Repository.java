package com.beautyshop.repository;

import com.beautyshop.dto.BoLocDanhSachAdmin;
import com.beautyshop.dto.BoLocXuatExcel;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Read-only, explicit projections. No credential or contact columns are selected. */
@Repository
public class BaoCaoExcel_Repository {
    private final JdbcClient jdbc;
    public BaoCaoExcel_Repository(JdbcClient jdbc){this.jdbc=jdbc;}

    public List<Map<String,Object>> products(BoLocDanhSachAdmin loc,Long product,int limit) {
        return jdbc.sql("""
            SELECT s.ma_hien_thi AS ma_sp,b.sku,s.ten_san_pham AS san_pham,b.ten_bien_the AS bien_the,
                t.ten_thuong_hieu AS thuong_hieu,d.ten_danh_muc AS danh_muc,b.gia_ban,
                b.so_luong_trong_kho AS ton,b.so_luong_tam_giu AS giu,b.so_luong_trong_kho-b.so_luong_tam_giu AS kha_dung,
                CASE WHEN s.dang_hoat_dong AND t.dang_hoat_dong AND d.dang_hoat_dong AND b.dang_hoat_dong THEN 'Đang bán' ELSE 'Ngừng bán / chưa có SKU' END AS kinh_doanh
            FROM san_pham s JOIN thuong_hieu t USING(ma_thuong_hieu) JOIN danh_muc d USING(ma_danh_muc)
            LEFT JOIN bien_the_san_pham b USING(ma_san_pham)
            WHERE (:q='' OR LOWER(s.ten_san_pham) LIKE :q ESCAPE '!' OR LOWER(s.duong_dan) LIKE :q ESCAPE '!')
                AND (:active IS NULL OR s.dang_hoat_dong=:active)
                AND (:category IS NULL OR s.ma_danh_muc=:category) AND (:brand IS NULL OR s.ma_thuong_hieu=:brand)
                AND (:product IS NULL OR s.ma_san_pham=:product)
            ORDER BY s.ma_san_pham DESC,b.ma_bien_the LIMIT :limit
            """).param("q",loc.mauTim()).param("active",loc.active(),java.sql.Types.BOOLEAN)
            .param("category",loc.category(),java.sql.Types.BIGINT).param("brand",loc.brand(),java.sql.Types.BIGINT)
            .param("product",product,java.sql.Types.BIGINT).param("limit",limit).query().listOfRows();
    }

    public List<Map<String,Object>> users(BoLocXuatExcel filter,int limit) {
        String role=filter.text("role",20);
        if(!role.isEmpty() && !List.of("CUSTOMER","ADMIN").contains(role))throw BoLocXuatExcel.invalid();
        String q=filter.text("q",190).toLowerCase(java.util.Locale.ROOT);
        return jdbc.sql("""
            SELECT ma_hien_thi,ho_ten,vai_tro,CASE WHEN kich_hoat THEN 'Hoạt động' ELSE 'Đã khóa' END AS trang_thai,ngay_tao
            FROM nguoi_dung WHERE (:q='' OR LOWER(email) LIKE :q ESCAPE '!' OR LOWER(ho_ten) LIKE :q ESCAPE '!' OR LOWER(ma_hien_thi) LIKE :q ESCAPE '!')
              AND (:active IS NULL OR kich_hoat=:active) AND (:role='' OR vai_tro=:role)
            ORDER BY ma_nguoi_dung DESC LIMIT :limit
            """).param("q",q.isEmpty()?"":"%"+q.replace("!","!!").replace("%","!%").replace("_","!_")+"%")
            .param("active",filter.active(),java.sql.Types.BOOLEAN).param("role",role).param("limit",limit).query().listOfRows();
    }

    public List<Map<String,Object>> vouchers(BoLocDanhSachAdmin filter,int limit) {
        return jdbc.sql("""
            SELECT ma_ap_dung,slot,loai_giam_gia,gia_tri_giam,muc_giam_toi_da,don_toi_thieu,gioi_han_su_dung,
                gioi_han_khach,so_luot_da_dung,so_luot_tam_giu,bat_dau_luc,ket_thuc_luc,
                CASE WHEN dang_hoat_dong THEN 'Hoạt động' ELSE 'Ngừng hoạt động' END AS trang_thai
            FROM phieu_giam_gia WHERE (:q='' OR LOWER(ma_ap_dung) LIKE :q ESCAPE '!')
              AND (:active IS NULL OR dang_hoat_dong=:active) ORDER BY ma_phieu_giam_gia DESC LIMIT :limit
            """).param("q",filter.mauTim()).param("active",filter.active(),java.sql.Types.BOOLEAN)
            .param("limit",limit).query().listOfRows();
    }

    public List<Map<String,Object>> returns(Long order,int limit) {
        return jdbc.sql("""
            SELECT y.ma_hien_thi AS ho_so,d.ma_don_hang_hien_thi AS don,y.trang_thai,y.loai_yeu_cau AS loai,y.ngay_yeu_cau,
                c.sku_khi_dat AS sku,r.so_luong
            FROM yeu_cau_doi_tra y JOIN don_hang d USING(ma_don_hang)
            JOIN chi_tiet_doi_tra r USING(ma_yeu_cau_doi_tra) JOIN chi_tiet_don_hang c USING(ma_chi_tiet_don_hang)
            WHERE (:don IS NULL OR y.ma_don_hang=:don) ORDER BY y.ma_yeu_cau_doi_tra DESC,r.ma_chi_tiet_doi_tra LIMIT :limit
            """).param("don",order,java.sql.Types.BIGINT).param("limit",limit).query().listOfRows();
    }

    public List<Map<String,Object>> refunds(Long order,int limit) {
        return jdbc.sql("""
            SELECT d.ma_don_hang_hien_thi AS don,t.ma_hien_thi AS lan,h.ma_yeu_cau_hoan AS yeu_cau,h.cong_thanh_toan,
                h.trang_thai,h.nguon_thuc_thu,h.so_tien_thuc_thu,h.so_tien_yeu_cau,h.ngay_tao,h.ngay_thuc_chi,
                CASE WHEN h.ma_chung_tu IS NOT NULL THEN 'Có' ELSE 'Chưa có' END AS chung_tu
            FROM so_hoan_tien h JOIN lan_thanh_toan t USING(ma_lan_thanh_toan) JOIN don_hang d USING(ma_don_hang)
            WHERE (:don IS NULL OR d.ma_don_hang=:don) ORDER BY h.ngay_tao DESC,h.ma_yeu_cau_hoan LIMIT :limit
            """).param("don",order,java.sql.Types.BIGINT).param("limit",limit).query().listOfRows();
    }

    public List<Map<String,Object>> knowledge(BoLocXuatExcel filter,int limit) {
        String state=filter.text("state",20),field=filter.text("field",48),sku=filter.text("sku",100),name=filter.text("name",200);
        if(!state.isEmpty() && !List.of("DRAFT","APPROVED","REJECTED","SUPERSEDED").contains(state))throw BoLocXuatExcel.invalid();
        return jdbc.sql("""
            SELECT s.ma_hien_thi AS ma_sp,s.ten_san_pham,k.truong,k.noi_dung,k.url_nguon,k.thi_truong,k.ngay_doi_chieu,k.trang_thai,k.ngay_duyet
            FROM kien_thuc_san_pham k JOIN san_pham s USING(ma_san_pham)
            WHERE (:state='' OR k.trang_thai=:state) AND (:field='' OR k.truong=:field)
              AND (:name='' OR LOCATE(:name,s.ten_san_pham)>0)
              AND (:sku='' OR EXISTS(SELECT 1 FROM bien_the_san_pham b WHERE b.ma_san_pham=k.ma_san_pham AND LOCATE(:sku,b.sku)>0))
            ORDER BY k.ma_san_pham,k.truong,k.ma DESC LIMIT :limit
            """).param("state",state).param("field",field).param("name",name).param("sku",sku)
            .param("limit",limit).query().listOfRows();
    }

    public List<Map<String,Object>> jobs(BoLocXuatExcel filter,int limit) {
        String state=filter.text("jobState",20);
        if(!state.isEmpty() && !List.of("PENDING","RUNNING","READY","RETRY","FAILED","DISABLED","INACTIVE").contains(state))throw BoLocXuatExcel.invalid();
        return jdbc.sql("""
            SELECT j.slug,s.ten_san_pham,j.phien_ban,j.trang_thai,j.lan_thu,j.so_doan,j.mo_hinh,j.hen_luc,j.cap_nhat
            FROM dong_bo_tri_thuc j LEFT JOIN san_pham s ON s.duong_dan=j.slug
            WHERE (:state='' OR j.trang_thai=:state) ORDER BY j.slug LIMIT :limit
            """).param("state",state).param("limit",limit).query().listOfRows();
    }

    public List<Map<String,Object>> ordered(java.time.LocalDateTime from,java.time.LocalDateTime to,int limit) {
        return jdbc.sql("""
            SELECT DATE(ngay_tao+INTERVAL 7 HOUR) AS ngay,trang_thai,COUNT(*) AS so_don,SUM(tam_tinh) AS truoc_giam,
                SUM(so_tien_giam) AS giam_hang,SUM(giam_van_chuyen) AS giam_ship,SUM(tong_thanh_toan) AS gia_tri_dat
            FROM don_hang WHERE ngay_tao>=:a AND ngay_tao<:b
            GROUP BY ngay,trang_thai ORDER BY ngay,trang_thai LIMIT :limit
            """).param("a",from).param("b",to).param("limit",limit).query().listOfRows();
    }

    public java.time.LocalDate earliest() {
        return jdbc.sql("SELECT COALESCE(DATE(MIN(luc)+INTERVAL 7 HOUR),CURRENT_DATE) FROM (SELECT MIN(ngay_tao) luc FROM don_hang UNION ALL SELECT MIN(ngay_thanh_toan) FROM lan_thanh_toan UNION ALL SELECT MIN(ngay_thuc_chi) FROM so_hoan_tien) x")
            .query(java.time.LocalDate.class).single();
    }
}
