package com.beautyshop.service;

import com.beautyshop.repository.ThongBaoKhuyenMai_Repository.ChienDich;
import jakarta.mail.internet.InternetAddress;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class ThuQuangCao_Service {
    private final JdbcClient jdbc;
    public ThuQuangCao_Service(JdbcClient jdbc) { this.jdbc = jdbc; }

    public Map<String,Object> tuyChon(long chu) {
        return jdbc.sql("SELECT dong_y,ngay_doi FROM tuy_chon_thu WHERE ma_nguoi_dung=?")
            .param(chu).query().listOfRows().stream().findFirst().orElse(Map.of());
    }

    @Transactional
    public void tuyChon(long chu, boolean dongY, String nguon) {
        String bam = jdbc.sql("SELECT SHA2(LOWER(email),256) FROM nguoi_dung WHERE ma_nguoi_dung=? AND vai_tro='CUSTOMER' FOR UPDATE")
            .param(chu).query(String.class).single();
        jdbc.sql("""
            INSERT INTO tuy_chon_thu VALUES(?,?,?,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),?,'2026-11')
            ON DUPLICATE KEY UPDATE dong_y=VALUES(dong_y), email_bam=VALUES(email_bam),
            ngay_doi=VALUES(ngay_doi), nguon=VALUES(nguon), chinh_sach=VALUES(chinh_sach)
            """).params(chu,dongY,bam,nguon).update();
        jdbc.sql("""
            INSERT INTO lich_su_dong_y(ma_nguoi_dung,dong_y,email_bam,ngay_doi,nguon,chinh_sach)
            VALUES(?,?,?,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),?,'2026-11')
            """).params(chu,dongY,bam,nguon).update();
        if (!dongY) jdbc.sql("UPDATE thu_quang_cao SET trang_thai='CANCELLED' WHERE ma_nguoi_dung=? AND trang_thai IN ('QUEUED','RETRY_PENDING','PROCESSING')")
            .param(chu).update();
    }

    @Transactional
    public void huy(String token) {
        if (!token.matches("[A-Za-z0-9_-]{43}")) return;
        jdbc.sql("""
            SELECT n.ma_nguoi_dung FROM thu_quang_cao t JOIN nguoi_dung n USING(ma_nguoi_dung)
            WHERE t.huy_bam=SHA2(?,256) AND t.email_bam=SHA2(LOWER(n.email),256) FOR UPDATE
            """).param(token).query(Long.class).optional().ifPresent(chu -> tuyChon(chu,false,"EMAIL"));
    }

    public static boolean emailHopLe(String email) {
        try {
            var diaChi = new InternetAddress(email,true);
            diaChi.validate();
            return email.equals(diaChi.getAddress()) && email.contains("@") && !email.contains(" ");
        } catch (Exception ex) { return false; }
    }

    public static final String DIEU_KIEN = """
        n.vai_tro='CUSTOMER' AND n.kich_hoat AND n.ngay_xac_minh_email IS NOT NULL
        AND u.dong_y AND u.email_bam=SHA2(LOWER(n.email),256)
        AND NOT EXISTS(SELECT 1 FROM chan_thu_quang_cao b WHERE b.email_bam=u.email_bam)
        """;

    public List<Long> duDieuKien(List<Long> ids) {
        if (ids.isEmpty()) return List.of();
        return jdbc.sql("""
            SELECT n.ma_nguoi_dung,n.email FROM nguoi_dung n JOIN tuy_chon_thu u USING(ma_nguoi_dung)
            WHERE n.ma_nguoi_dung IN (:ids) AND
            """ + DIEU_KIEN + """
             AND NOT EXISTS (SELECT 1 FROM thu_quang_cao t WHERE t.email_bam=u.email_bam
                AND t.bat_dau > TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 1 DAY)
             ORDER BY n.ma_nguoi_dung
            """).param("ids",ids).query((r,i)->emailHopLe(r.getString(2)) ? r.getLong(1) : 0L)
            .list().stream().filter(id->id>0).toList();
    }

    public void xepHang(ChienDich cd, List<Long> nhan) {
        if (!nhan.isEmpty()) jdbc.sql("""
            INSERT INTO thu_quang_cao(ma_chien_dich,ma_nguoi_dung,email_bam,thu_lai)
            SELECT :cd,ma_nguoi_dung,SHA2(LOWER(email),256),TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) FROM nguoi_dung WHERE ma_nguoi_dung IN (:nhan)
            """).param("cd",cd.maChienDich()).param("nhan",nhan).update();
    }

    public Map<String,Object> voucher(Long ma) {
        if (ma==null) return Map.of();
        return jdbc.sql("""
            SELECT ma_ap_dung,bat_dau_luc,ket_thuc_luc FROM phieu_giam_gia
            WHERE ma_phieu_giam_gia=? AND dang_hoat_dong AND ket_thuc_luc>TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))
            """).param(ma).query().listOfRows().stream().findFirst().orElseThrow(()->new IllegalArgumentException("Mã giảm giá đã hết hạn, bị tắt hoặc không tồn tại."));
    }
    public Map<String,Object> thongKe(ChienDich cd) {
        return jdbc.sql("""
            SELECT COUNT(*) tong, COUNT(IF(n.kich_hoat,1,NULL)) hoat_dong,
              COUNT(IF(n.ngay_xac_minh_email IS NOT NULL,1,NULL)) xac_minh,
              COUNT(IF(u.dong_y AND u.email_bam=SHA2(LOWER(n.email),256),1,NULL)) dong_y,
              COUNT(IF(NOT n.kich_hoat,1,NULL)) khoa,
              COUNT(IF(n.kich_hoat AND n.ngay_xac_minh_email IS NULL,1,NULL)) thieu_xac_minh,
              COUNT(IF(n.kich_hoat AND n.ngay_xac_minh_email IS NOT NULL AND
                NOT COALESCE(u.dong_y AND u.email_bam=SHA2(LOWER(n.email),256),FALSE),1,NULL)) thieu_dong_y,
              COUNT(IF(n.kich_hoat AND n.ngay_xac_minh_email IS NOT NULL AND u.dong_y AND
                EXISTS(SELECT 1 FROM thu_quang_cao t WHERE t.email_bam=u.email_bam AND t.bat_dau>TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 1 DAY),1,NULL)) gioi_han
            FROM nguoi_dung n LEFT JOIN tuy_chon_thu u USING(ma_nguoi_dung) WHERE n.vai_tro='CUSTOMER'
            AND (:allCustomers OR EXISTS(SELECT 1 FROM muc_tieu_thong_bao m WHERE m.ma_chien_dich=:ma AND m.ma_nguoi_dung=n.ma_nguoi_dung))
            """).param("allCustomers",cd.kieuNguoiNhan().name().equals("ALL_ACTIVE")).param("ma",cd.maChienDich()).query().singleRow();
    }
    public int huyHang(String ma,long actor) {
        return jdbc.sql("""
            UPDATE thu_quang_cao t JOIN chien_dich_thong_bao c USING(ma_chien_dich)
            SET t.trang_thai='CANCELLED' WHERE t.ma_chien_dich=? AND c.ma_admin=? AND t.trang_thai IN ('QUEUED','RETRY_PENDING','PROCESSING')
            """).params(ma,actor).update();
    }
    public List<Map<String,Object>> ketQua(String cd) {
        return jdbc.sql("SELECT trang_thai,COUNT(*) tong FROM thu_quang_cao WHERE ma_chien_dich=? GROUP BY trang_thai")
            .param(cd).query().listOfRows();
    }
}
