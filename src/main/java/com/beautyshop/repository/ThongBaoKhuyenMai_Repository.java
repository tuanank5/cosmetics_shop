package com.beautyshop.repository;

import com.beautyshop.dto.ThongBaoKhuyenMai_Form;
import com.beautyshop.dto.ThongBaoKhuyenMai_Form.Kieu;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class ThongBaoKhuyenMai_Repository {
    private static final String HOP_THU = """
        FROM thong_bao_nguoi_dung t JOIN chien_dich_thong_bao c USING (ma_chien_dich)
        WHERE t.ma_nguoi_dung = ? AND c.ngay_gui IS NOT NULL
        """;
    private final JdbcClient jdbc;
    private final JdbcTemplate batch;

    ThongBaoKhuyenMai_Repository(JdbcClient jdbc, JdbcTemplate batch) {
        this.jdbc = jdbc;
        this.batch = batch;
    }

    public boolean khoaAdmin(long actor, long phienBan) {
        return jdbc.sql("""
            SELECT ma_nguoi_dung FROM nguoi_dung WHERE ma_nguoi_dung=? AND vai_tro='ADMIN'
                AND kich_hoat AND phien_ban_xac_thuc=? FOR UPDATE
            """).params(actor, phienBan).query(Long.class).optional().isPresent();
    }

    public void tao(String ma, long actor, ThongBaoKhuyenMai_Form form, String duongDan, List<Long> mucTieu) {
        jdbc.sql("""
            INSERT INTO chien_dich_thong_bao
                (ma_chien_dich, ma_admin, tieu_de, noi_dung, duong_dan, kieu_nguoi_nhan, ngay_tao,kenh,loai,ma_phieu,loc_xac_minh,loc_dong_y,hieu_luc_tu,hieu_luc_den)
            VALUES (?,?,?,?,?,?,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),?,?,?,?,?,?,?)
            """).params(ma, actor, form.tieuDe().strip(), form.noiDung().strip(), duongDan, form.kieuNguoiNhan().name(),
                form.kenh()==null ? "WEB" : form.kenh().name(),form.loai()==null ? "Khuyến mãi" : form.loai(),
                form.maPhieu(),form.locXacMinh(),form.locDongY(),form.hieuLucTu(),form.hieuLucDen()).update();
        if (!mucTieu.isEmpty()) {
            ghiBatch("INSERT INTO muc_tieu_thong_bao (ma_chien_dich, ma_nguoi_dung) VALUES (?,?)", ma, mucTieu);
        }
    }

    public List<java.util.Map<String,Object>> chienDichGanDay(long admin) {
        return jdbc.sql("""
            SELECT ma_chien_dich,tieu_de,kenh,ngay_tao,ngay_gui FROM chien_dich_thong_bao
            WHERE ma_admin=? ORDER BY ngay_tao DESC,ma_chien_dich DESC LIMIT 20
            """).param(admin).query().listOfRows();
    }
    public record Khach(long maNguoiDung, String maHienThi) {}

    public boolean sanPhamCongKhai(String slug) {
        return jdbc.sql("""
            SELECT EXISTS (SELECT 1 FROM san_pham s JOIN thuong_hieu t USING(ma_thuong_hieu)
            JOIN danh_muc d USING(ma_danh_muc) WHERE s.duong_dan=:slug AND
            """ + LuaChonQuanTri_Repository.PUBLIC_PRODUCT + ")").param("slug",slug).query(Boolean.class).single();
    }

    public List<Khach> customerTonTai(List<Long> ids, List<String> codes) {
        return jdbc.sql("""
            SELECT ma_nguoi_dung, ma_hien_thi FROM nguoi_dung WHERE vai_tro='CUSTOMER' AND kich_hoat
            AND (ma_nguoi_dung IN (:ids) OR ma_hien_thi IN (:codes))
            """).param("ids", ids.isEmpty() ? List.of(0L) : ids)
            .param("codes", codes.isEmpty() ? List.of("") : codes).query(Khach.class).list();
    }

    public Optional<ChienDich> chienDich(String ma, long actor, boolean khoa) {
        return jdbc.sql("""
            SELECT ma_chien_dich, tieu_de, noi_dung, duong_dan, kieu_nguoi_nhan, ngay_gui, so_nguoi_nhan, kenh, loai, ma_phieu, loc_xac_minh, loc_dong_y, hieu_luc_tu, hieu_luc_den
            FROM chien_dich_thong_bao WHERE ma_chien_dich=? AND ma_admin=?
            """ + (khoa ? " FOR UPDATE" : "")).params(ma, actor).query(ChienDich.class).optional();
    }

    public List<Long> nguoiNhan(ChienDich chienDich, boolean khoa) {
        var lenh = jdbc.sql("""
            SELECT n.ma_nguoi_dung FROM nguoi_dung n WHERE n.vai_tro='CUSTOMER' AND n.kich_hoat
            """ + (chienDich.maPhieu() == null ? "" : """
            AND (NOT EXISTS(SELECT 1 FROM pham_vi_phieu_nguoi_dung p WHERE p.ma_phieu_giam_gia=:voucher)
                OR EXISTS(SELECT 1 FROM pham_vi_phieu_nguoi_dung p WHERE p.ma_phieu_giam_gia=:voucher AND p.ma_nguoi_dung=n.ma_nguoi_dung))
            """) + (chienDich.locXacMinh() ? " AND n.ngay_xac_minh_email IS NOT NULL " : "")
            + (chienDich.locDongY() ? " AND EXISTS(SELECT 1 FROM tuy_chon_thu u WHERE u.ma_nguoi_dung=n.ma_nguoi_dung AND u.dong_y AND u.email_bam=SHA2(LOWER(n.email),256)) " : "")
            + (chienDich.kieuNguoiNhan() == Kieu.SELECTED ? """
            AND EXISTS (SELECT 1 FROM muc_tieu_thong_bao m WHERE m.ma_chien_dich=:ma AND m.ma_nguoi_dung=n.ma_nguoi_dung)
            """ : "") + " ORDER BY n.ma_nguoi_dung" + (khoa ? " FOR UPDATE" : ""));
        if (chienDich.maPhieu()!=null) lenh.param("voucher",chienDich.maPhieu());
        if (chienDich.kieuNguoiNhan() == Kieu.SELECTED) lenh.param("ma", chienDich.maChienDich());
        return lenh.query(Long.class).list();
    }

    public void gui(String ma, List<Long> maNguoiNhan, String correlation, int tong) {
        ghiBatch("INSERT INTO thong_bao_nguoi_dung (ma_chien_dich, ma_nguoi_dung) VALUES (?,?)", ma, maNguoiNhan);
        jdbc.sql("UPDATE chien_dich_thong_bao SET ngay_gui=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), so_nguoi_nhan=?, correlation_gui=? WHERE ma_chien_dich=?")
            .params(tong, correlation, ma).update();
    }

    private void ghiBatch(String sql, String ma, List<Long> nguoiDung) {
        batch.batchUpdate(sql, nguoiDung, 250, (ps, id) -> {
            ps.setString(1, ma);
            ps.setLong(2, id);
        });
    }

    public long chuaDoc(long chu) {
        return jdbc.sql("SELECT COUNT(*) FROM thong_bao_nguoi_dung WHERE ma_nguoi_dung=? AND ngay_doc IS NULL")
            .param(chu).query(Long.class).single();
    }

    public Page<ThongBao> hopThu(long chu, Pageable pageable) {
        long tong = jdbc.sql("SELECT COUNT(*) " + HOP_THU).param(chu).query(Long.class).single();
        var rows = jdbc.sql("SELECT c.ma_chien_dich, c.tieu_de, c.noi_dung, c.duong_dan, c.ngay_gui, t.ngay_doc "
            + HOP_THU + " ORDER BY c.ngay_gui DESC, c.ma_chien_dich DESC LIMIT ? OFFSET ?")
            .params(chu, pageable.getPageSize(), pageable.getOffset()).query(ThongBao.class).list();
        return new PageImpl<>(rows, pageable, tong);
    }

    public Optional<ThongBao> timThongBao(long chu, String ma) {
        return jdbc.sql("SELECT c.ma_chien_dich, c.tieu_de, c.noi_dung, c.duong_dan, c.ngay_gui, t.ngay_doc "
            + HOP_THU + " AND c.ma_chien_dich=?").params(chu, ma).query(ThongBao.class).optional();
    }

    public void daDoc(long chu, String ma) {
        jdbc.sql("""
            UPDATE thong_bao_nguoi_dung SET ngay_doc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))
            WHERE ma_nguoi_dung=? AND ma_chien_dich=? AND ngay_doc IS NULL
            """).params(chu, ma).update();
    }

    public record ChienDich(String maChienDich, String tieuDe, String noiDung, String duongDan,
                           Kieu kieuNguoiNhan, LocalDateTime ngayGui, Long soNguoiNhan, String kenh, String loai, Long maPhieu, boolean locXacMinh, boolean locDongY, LocalDateTime hieuLucTu, LocalDateTime hieuLucDen) {}
    public record ThongBao(String maChienDich, String tieuDe, String noiDung, String duongDan,
                          LocalDateTime ngayGui, LocalDateTime ngayDoc) {}
}
