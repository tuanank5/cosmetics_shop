package com.beautyshop.repository;

import com.beautyshop.order.BaoPhuHoanTien.MucDaMua;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class HoanTien_Repository {
    private final JdbcClient jdbc;

    HoanTien_Repository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Lan> cacLan(long maDon) {
        return jdbc.sql("""
            SELECT ma_lan_thanh_toan, cong_thanh_toan, so_tien, trang_thai,
                   ngay_thanh_toan IS NOT NULL AS co_ngay_thu,
                   COALESCE(ma_giao_dich_cong REGEXP '^[1-9][0-9]{0,18}$', FALSE) AS co_ma_giao_dich,
                   ma_yeu_cau = CONCAT('COD-', ma_don_hang) AS la_lan_cod, ma_hien_thi
            FROM lan_thanh_toan WHERE ma_don_hang = ? ORDER BY ma_lan_thanh_toan
            """).param(maDon).query(Lan.class).list();
    }

    public boolean coHoSoTra(long maDon) {
        return jdbc.sql("SELECT EXISTS(SELECT 1 FROM yeu_cau_doi_tra WHERE ma_don_hang = ?)")
            .param(maDon).query(Boolean.class).single();
    }

    public List<DongKiemDaChot> doiChieuDoiTra(long maDon) {
        return jdbc.sql("""
            SELECT y.ma_yeu_cau_doi_tra, k.ma_kien, n.ma_dong_nhan, c.ma_chi_tiet_don_hang,
                   c.sku_khi_dat, c.so_luong AS da_mua, n.thuc_nhan, q.du_ban, q.da_mo,
                   q.hong, q.khac AS cach_ly_khac, y.ma_hien_thi AS ma_ho_so
            FROM yeu_cau_doi_tra y
            JOIN don_hang dh ON dh.ma_don_hang = y.ma_don_hang AND dh.ma_nguoi_dung = y.ma_nguoi_dung
            JOIN chi_tiet_doi_tra d USING (ma_yeu_cau_doi_tra)
            JOIN chi_tiet_don_hang c ON c.ma_chi_tiet_don_hang = d.ma_chi_tiet_don_hang
                AND c.ma_don_hang = y.ma_don_hang
            JOIN dong_nhan_doi_tra n ON n.ma_dong_tra = d.ma_chi_tiet_doi_tra
            JOIN kien_doi_tra k ON k.ma_kien = n.ma_kien
            JOIN ket_qua_kiem_doi_tra q ON q.ma_kiem = n.ma_kiem AND q.ma_dong_nhan = n.ma_dong_nhan
            WHERE y.ma_don_hang = ? AND k.ma_xac_nhan IS NOT NULL
                AND (y.loai_yeu_cau IS NULL OR y.loai_yeu_cau = 'TRA_TOAN_BO')
                AND y.trang_thai IN ('RECEIVED', 'COMPLETED') AND y.phien_ban_kiem IS NOT NULL
                AND y.ngay_yeu_cau BETWEEN dh.ngay_giao_thanh_cong AND TIMESTAMPADD(DAY, 7, dh.ngay_giao_thanh_cong)
            ORDER BY c.ma_chi_tiet_don_hang, y.ma_yeu_cau_doi_tra, k.ma_kien, n.ma_dong_nhan
            """).param(maDon).query(DongKiemDaChot.class).list();
    }

    public List<MucDaMua> mucDaMua(long maDon) {
        return jdbc.sql("""
            SELECT ma_chi_tiet_don_hang, sku_khi_dat, so_luong
            FROM chi_tiet_don_hang WHERE ma_don_hang = ? ORDER BY ma_chi_tiet_don_hang
            """).param(maDon).query(MucDaMua.class).list();
    }

    public void khoaDanhMucCuaDon(long maDon) {
        jdbc.sql("""
            SELECT b.ma_bien_the FROM chi_tiet_don_hang c
            JOIN bien_the_san_pham b USING (ma_bien_the)
            JOIN san_pham s ON s.ma_san_pham = b.ma_san_pham
            JOIN danh_muc d ON d.ma_danh_muc = s.ma_danh_muc
            JOIN thuong_hieu t ON t.ma_thuong_hieu = s.ma_thuong_hieu
            WHERE c.ma_don_hang = ? ORDER BY b.ma_bien_the LOCK IN SHARE MODE
            """).param(maDon).query(Long.class).list();
    }

    public boolean adminConHieuLuc(long actor, long phienBan) {
        return jdbc.sql("""
            SELECT ma_nguoi_dung FROM nguoi_dung WHERE ma_nguoi_dung = ? AND kich_hoat
                AND vai_tro = 'ADMIN' AND phien_ban_xac_thuc = ? FOR UPDATE
            """).params(actor, phienBan).query(Long.class).optional().isPresent();
    }

    public List<YeuCau> theoDon(long maDon) {
        return jdbc.sql("""
            SELECT h.ma_yeu_cau_hoan, h.ma_lan_thanh_toan, h.cong_thanh_toan, h.so_tien_thuc_thu,
                   h.so_tien_yeu_cau, h.trang_thai, h.nguon_thuc_thu, h.ngay_tao, h.ma_hien_thi
            FROM so_hoan_tien h JOIN lan_thanh_toan l USING (ma_lan_thanh_toan)
            WHERE l.ma_don_hang = ? ORDER BY h.ngay_tao, h.ma_yeu_cau_hoan
            """).param(maDon).query(YeuCau.class).list();
    }

    public Optional<LenhDaLuu> theoKhoa(UUID khoa) {
        return jdbc.sql("""
            SELECT ma_yeu_cau_hoan, ma_lan_thanh_toan, ma_nguoi_tao FROM so_hoan_tien WHERE khoa_idempotency = ?
            """).param(khoa.toString()).query(LenhDaLuu.class).optional();
    }

    public Optional<HoanCod> timHoanCod(long maDon, UUID maHoan) {
        return jdbc.sql("""
            SELECT h.ma_lan_thanh_toan, d.ma_nguoi_dung AS ma_nguoi_nhan, h.so_tien_yeu_cau,
                   h.trang_thai, h.correlation_id
            FROM so_hoan_tien h JOIN lan_thanh_toan l USING (ma_lan_thanh_toan)
            JOIN don_hang d USING (ma_don_hang)
            WHERE d.ma_don_hang = ? AND h.ma_yeu_cau_hoan = ? AND h.cong_thanh_toan = 'COD'
            FOR UPDATE
            """).params(maDon, maHoan.toString()).query(HoanCod.class).optional();
    }

    public List<ChungTuCod> docChungTuCod(UUID maHoan) {
        // Nguồn chứng từ ngoài ứng dụng cung cấp DATETIME theo UTC.
        return jdbc.sql("""
            SET STATEMENT max_statement_time=2 FOR
            SELECT ma_chung_tu, ma_lan_thanh_toan, ma_nguoi_nhan, so_tien, tien_te,
                   trang_thai, nguon, TIMESTAMPADD(HOUR, 7, ngay_thuc_chi) AS ngay_thuc_chi,
                   COALESCE(ngay_thuc_chi <= UTC_TIMESTAMP(6), FALSE) AS moc_thuc_chi_hop_le
            FROM refund_evidence.chung_tu_thuc_chi_cod WHERE ma_yeu_cau_hoan = ? LIMIT 2
            """).param(maHoan.toString()).query(ChungTuCod.class).list();
    }

    public boolean xacNhanCod(UUID maHoan, ChungTuCod chungTu, long actor) {
        return jdbc.sql("""
            UPDATE so_hoan_tien SET trang_thai = 'SUCCEEDED', ma_chung_tu = ?, ngay_thuc_chi = ?,
                   ma_nguoi_cap_nhat = ?, ngay_cap_nhat = TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))
            WHERE ma_yeu_cau_hoan = ? AND cong_thanh_toan = 'COD' AND trang_thai = 'PENDING'
            """).params(chungTu.maChungTu(), chungTu.ngayThucChi(), actor, maHoan.toString()).update() == 1;
    }

    public void tao(UUID ma, Lan lan, BigDecimal tien, NguonThucThu nguon, UUID correlation, UUID khoa, long actor) {
        jdbc.sql("""
            INSERT INTO so_hoan_tien (ma_yeu_cau_hoan, ma_lan_thanh_toan, cong_thanh_toan, so_tien_thuc_thu,
                so_tien_yeu_cau, trang_thai, nguon_thuc_thu, correlation_id, khoa_idempotency,
                ma_nguoi_tao, ma_nguoi_cap_nhat, ngay_tao, ngay_cap_nhat)
            VALUES (?, ?, ?, ?, ?, 'PENDING', ?, ?, ?, ?, ?, TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)), TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)))
            """).params(ma.toString(), lan.maLanThanhToan(), lan.congThanhToan(), lan.soTien(), tien,
                nguon.name(), correlation.toString(), khoa.toString(), actor, actor).update();
    }

    public enum NguonThucThu { COD_RECORDED, PROVIDER_VERIFIED, MOCK }
    public enum TrangThai { PENDING, SUCCEEDED, FAILED }

    public record Lan(long maLanThanhToan, String congThanhToan, BigDecimal soTien, String trangThai,
                      boolean coNgayThu, boolean coMaGiaoDich, boolean laLanCod, String maHienThi) {}

    public record DongKiemDaChot(long maYeuCauDoiTra, long maKien, long maDongNhan, long maChiTietDonHang,
                                String skuKhiDat, int daMua, int thucNhan, int duBan, int daMo, int hong, int cachLyKhac, String maHoSo) {}

    public record LenhDaLuu(String maYeuCauHoan, long maLanThanhToan, long maNguoiTao) {}

    public record HoanCod(long maLanThanhToan, long maNguoiNhan, BigDecimal soTienYeuCau,
                         TrangThai trangThai, String correlationId) {}

    public record ChungTuCod(String maChungTu, long maLanThanhToan, long maNguoiNhan, BigDecimal soTien,
                             String tienTe, String trangThai, String nguon, LocalDateTime ngayThucChi,
                             boolean mocThucChiHopLe) {}

    public record YeuCau(String maYeuCauHoan, long maLanThanhToan, String congThanhToan,
                         BigDecimal soTienThucThu, BigDecimal soTienYeuCau, TrangThai trangThai,
                         NguonThucThu nguonThucThu, LocalDateTime ngayTao, String maHienThi) {
        public BigDecimal daHoan() { return trangThai == TrangThai.SUCCEEDED ? soTienYeuCau : BigDecimal.ZERO; }
        public BigDecimal dangGiu() { return trangThai == TrangThai.PENDING ? soTienYeuCau : BigDecimal.ZERO; }
    }
}
