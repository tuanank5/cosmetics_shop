package com.beautyshop.repository;

import com.beautyshop.dto.VanChuyen_Form;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class VanChuyen_Repository {
    private final JdbcClient jdbc;
    public VanChuyen_Repository(JdbcClient jdbc){this.jdbc=jdbc;}
    public record ThongTin(String trangThai,String maVanDon,String donViVanChuyen,LocalDateTime banGiaoLuc,LocalDate ngayDuKien,String ghiChuGiaoThatBai,long phienBan) {
        public LocalDateTime gioBanGiao(){return banGiaoLuc==null?null:banGiaoLuc.atOffset(ZoneOffset.UTC).atZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime();}
    }
    public record Event(String trangThai,String maVanDon,String donViVanChuyen,String ghiChu,LocalDateTime thoiDiem) {
        public LocalDateTime gioVietNam(){return thoiDiem.atOffset(ZoneOffset.UTC).atZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh")).toLocalDateTime();}
    }
    public Optional<ThongTin> find(long order) {
        return jdbc.sql("SELECT trang_thai,ma_van_don,don_vi_van_chuyen,ban_giao_luc,ngay_du_kien,ghi_chu_giao_that_bai,phien_ban FROM van_chuyen WHERE ma_don_hang=?")
            .param(order).query((r,i)->new ThongTin(r.getString(1),r.getString(2),r.getString(3),r.getObject(4,LocalDateTime.class),r.getObject(5,LocalDate.class),r.getString(6),r.getLong(7))).optional();
    }
    public List<Event> history(long order) {
        return jdbc.sql("SELECT trang_thai,ma_van_don,don_vi_van_chuyen,ghi_chu,thoi_diem FROM lich_su_van_chuyen WHERE ma_don_hang=? ORDER BY ma_moc DESC")
            .param(order).query((r,i)->new Event(r.getString(1),r.getString(2),r.getString(3),r.getString(4),r.getObject(5,LocalDateTime.class))).list();
    }
    public boolean update(long order,VanChuyen_Form form,LocalDateTime utc) {
        return jdbc.sql("""
            UPDATE van_chuyen SET ma_van_don=?,don_vi_van_chuyen=?,ban_giao_luc=?,ngay_du_kien=?,ghi_chu_giao_that_bai=?,phien_ban=phien_ban+1
            WHERE ma_don_hang=? AND phien_ban=? AND trang_thai='SHIPPING'
            """).params(form.getMaVanDon(),form.getDonViVanChuyen(),utc,form.getNgayDuKien(),form.getGhiChuGiaoThatBai(),order,form.getPhienBan()).update()==1;
    }
    public void event(long order,long actor,String state) {
        jdbc.sql("""
            INSERT INTO lich_su_van_chuyen(ma_don_hang,ma_admin,trang_thai,ma_van_don,don_vi_van_chuyen,ghi_chu)
            SELECT ma_don_hang,?,?,ma_van_don,don_vi_van_chuyen,ghi_chu_giao_that_bai FROM van_chuyen WHERE ma_don_hang=?
            """).params(actor,state,order).update();
    }
}
