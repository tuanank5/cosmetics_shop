package com.beautyshop.service;

import static com.beautyshop.repository.HoanTien_Repository.NguonThucThu.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import com.beautyshop.order.BaoPhuHoanTien;
import com.beautyshop.order.NganSachHoanTien;
import com.beautyshop.order.OrderStatus;
import com.beautyshop.repository.DonHang_Repository;
import com.beautyshop.repository.DonHang_Repository.Don;
import com.beautyshop.repository.HoanTien_Repository;
import com.beautyshop.repository.HoanTien_Repository.DongKiemDaChot;
import com.beautyshop.repository.HoanTien_Repository.Lan;
import com.beautyshop.repository.HoanTien_Repository.NguonThucThu;
import com.beautyshop.repository.HoanTien_Repository.TrangThai;
import com.beautyshop.repository.HoanTien_Repository.YeuCau;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HoanTien_Service {
    private final HoanTien_Repository hoanTien;
    private final DonHang_Repository donHang;
    private final QuyenDonHang_Service quyen;
    private final NhatKyQuanTri_Service audit;
    private final boolean xacMinhCod;

    HoanTien_Service(HoanTien_Repository hoanTien, DonHang_Repository donHang,
                     QuyenDonHang_Service quyen, NhatKyQuanTri_Service audit,
                     @Value("${app.refund.cod-verification-enabled:false}") boolean xacMinhCod) {
        this.hoanTien = hoanTien;
        this.donHang = donHang;
        this.quyen = quyen;
        this.audit = audit;
        this.xacMinhCod = xacMinhCod;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Trang xemAdmin(long maDon) {
        var don = timDon(maDon, false);
        var daLuu = hoanTien.theoDon(maDon);
        boolean coHoSoTra = hoanTien.coHoSoTra(maDon);
        var cacLan = hoanTien.cacLan(maDon);
        var doiChieu = coHoSoTra ? hoanTien.doiChieuDoiTra(maDon) : List.<DongKiemDaChot>of();
        var baoPhu = coHoSoTra ? baoPhuDoiTra(don, cacLan, doiChieu) : null;
        var coTheTao = cacLan.stream()
            .filter(lan -> nguon(don, lan, coHoSoTra, baoPhu) != null)
            .filter(lan -> daLuu.stream().noneMatch(h -> h.maLanThanhToan() == lan.maLanThanhToan()))
            .toList();
        return new Trang(don.maHienThi(), daLuu.stream().map(HienThi::tu).toList(),
            coTheTao, coHoSoTra, doiChieu, baoPhu, xacMinhCod);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional(readOnly = true)
    public Trang xemCustomer(long maDon) {
        quyen.kiemTraSoHuu(maDon);
        return new Trang(timDon(maDon, false).maHienThi(), hoanTien.theoDon(maDon).stream().map(HienThi::tu).toList(),
            List.of(), false, List.of(), null, false);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public String tao(long maDon, long maLan, UUID khoa) {
        long actor = khoaAdmin();

        // Cùng khóa đơn với hủy, ghi nhận thanh toán và tạo/kiểm định RETURN.
        var don = timDon(maDon, true);
        var cacLan = hoanTien.cacLan(maDon);
        var lan = cacLan.stream().filter(l -> l.maLanThanhToan() == maLan).findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var cu = hoanTien.theoKhoa(khoa);
        if (cu.isPresent()) {
            if (cu.get().maLanThanhToan() == maLan && cu.get().maNguoiTao() == actor) {
                return cu.get().maYeuCauHoan();
            }
            throw xungDot("Mã thao tác đã dùng cho yêu cầu khác.");
        }
        if (hoanTien.theoDon(maDon).stream().anyMatch(h -> h.maLanThanhToan() == maLan)) {
            throw xungDot("Lần thanh toán đã có yêu cầu hoàn. Hãy kiểm tra yêu cầu hiện có.");
        }
        boolean coHoSoTra = hoanTien.coHoSoTra(maDon);
        var baoPhu = coHoSoTra ? baoPhuDoiTra(don, cacLan, hoanTien.doiChieuDoiTra(maDon)) : null;
        var nguon = nguon(don, lan, coHoSoTra, baoPhu);
        if (nguon == null) {
            throw xungDot("Lần thanh toán chưa đủ điều kiện ghi nhận yêu cầu hoàn.");
        }
        if (laLanThuDonDaGiao(don, lan)) {
            hoanTien.khoaDanhMucCuaDon(maDon);
        }
        var tien = NganSachHoanTien.giuToanPhan(lan.soTien(), BigDecimal.ZERO, BigDecimal.ZERO);
        UUID ma = UUID.randomUUID();
        UUID correlation = UUID.randomUUID();
        try {
            hoanTien.tao(ma, lan, tien, nguon, correlation, khoa, actor);
        } catch (DuplicateKeyException e) {
            // Một đơn khác có thể đã commit cùng key trong khi giữ khóa đơn riêng.
            throw xungDot("Yêu cầu hoàn đã được ghi nhận hoặc mã thao tác đã được dùng.");
        }
        audit.ghi(actor, "ADMIN", "REFUND_REQUEST", "ORDER", maDon, "SUCCESS", null, correlation.toString());
        return ma.toString();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public boolean xacMinhCod(long maDon, UUID maHoan) {
        long actor = khoaAdmin();
        if (!xacMinhCod) throw xungDot("Xác minh thực chi COD đang tắt.");
        var don = timDon(maDon, true);
        var hoan = hoanTien.timHoanCod(maDon, maHoan)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (hoan.trangThai() == TrangThai.SUCCEEDED) return true;
        if (hoan.trangThai() != TrangThai.PENDING) throw xungDot("Yêu cầu không còn chờ đối soát.");

        var cacLan = hoanTien.cacLan(maDon);
        var lan = cacLan.stream().filter(l -> l.maLanThanhToan() == hoan.maLanThanhToan()).findFirst().orElseThrow();
        boolean coHoSoTra = hoanTien.coHoSoTra(maDon);
        var baoPhu = coHoSoTra ? baoPhuDoiTra(don, cacLan, hoanTien.doiChieuDoiTra(maDon)) : null;
        if (nguon(don, lan, coHoSoTra, baoPhu) != COD_RECORDED) {
            return chuaXacMinh(actor, maDon, "REFUND_NOT_ELIGIBLE");
        }

        List<HoanTien_Repository.ChungTuCod> chungTu;
        try {
            chungTu = hoanTien.docChungTuCod(maHoan);
        } catch (DataAccessException e) {
            return chuaXacMinh(actor, maDon, "EVIDENCE_UNAVAILABLE");
        }
        if (chungTu.size() != 1) return chuaXacMinh(actor, maDon, "EVIDENCE_NOT_UNIQUE");
        var kq = chungTu.getFirst();
        if (!"INDEPENDENT".equals(kq.nguon()) || !"PAID_FINAL".equals(kq.trangThai())) {
            return chuaXacMinh(actor, maDon, "EVIDENCE_NOT_FINAL");
        }
        if (!"VND".equals(kq.tienTe()) || kq.maLanThanhToan() != hoan.maLanThanhToan()
            || kq.maNguoiNhan() != hoan.maNguoiNhan() || kq.soTien() == null
            || kq.soTien().compareTo(hoan.soTienYeuCau()) != 0 || kq.maChungTu() == null
            || !kq.maChungTu().matches("[A-Z0-9][A-Z0-9._:/-]{0,79}") || !kq.mocThucChiHopLe()) {
            return chuaXacMinh(actor, maDon, "EVIDENCE_MISMATCH");
        }
        try {
            if (!hoanTien.xacNhanCod(maHoan, kq, actor)) throw xungDot("Yêu cầu đã thay đổi.");
        } catch (DuplicateKeyException e) {
            return chuaXacMinh(actor, maDon, "EVIDENCE_REUSED");
        }
        audit.ghi(actor, "ADMIN", "REFUND_COD_VERIFY", "ORDER", maDon, "SUCCESS", null, hoan.correlationId());
        return true;
    }

    private boolean chuaXacMinh(long actor, long maDon, String lyDo) {
        audit.ghi(actor, "ADMIN", "REFUND_COD_CHECK", "ORDER", maDon, "FAILED", lyDo, UUID.randomUUID().toString());
        return false;
    }

    private long khoaAdmin() {
        var phien = SuKienQuanTri_Service.phienAdmin();
        long actor = phien.getMaNguoiDung();
        if (!hoanTien.adminConHieuLuc(actor, phien.getPhienBanXacThuc())) {
            throw new AccessDeniedException("Phiên Admin không còn hiệu lực.");
        }
        return actor;
    }

    private Don timDon(long maDon, boolean khoa) {
        return donHang.timDon(maDon, khoa).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private BaoPhuHoanTien.KetQua baoPhuDoiTra(Don don, List<Lan> cacLan, List<DongKiemDaChot> doiChieu) {
        var daThu = cacLan.stream().filter(lan -> laLanThuDonDaGiao(don, lan)).toList();
        Lan lan = daThu.size() == 1 ? daThu.getFirst() : null;
        boolean coSoTien = lan != null && don.giam().compareTo(don.tamTinh()) <= 0
            && don.tamTinh().subtract(don.giam()).add(don.phiVanChuyen()).compareTo(don.tong()) == 0;
        return BaoPhuHoanTien.tinh(hoanTien.mucDaMua(don.maDonHang()), doiChieu.stream().map(d ->
                new BaoPhuHoanTien.DongNhan(d.maDongNhan(), d.maChiTietDonHang(), d.thucNhan(),
                    d.duBan(), d.daMo(), d.hong(), d.cachLyKhac())).toList(),
            coSoTien ? lan.soTien() : null, don.phiVanChuyen(), lan != null && "MOMO_MOCK".equals(lan.congThanhToan()));
    }

    private static boolean laLanThuDonDaGiao(Don don, Lan lan) {
        if (don.trangThai() != OrderStatus.DELIVERED || !"PAID".equals(lan.trangThai()) || !coThucThu(don, lan)) {
            return false;
        }
        return ("COD".equals(don.phuongThuc()) && "COD".equals(lan.congThanhToan()) && lan.laLanCod())
            || ("MOMO".equals(don.phuongThuc()) && ("MOMO".equals(lan.congThanhToan()) || "MOMO_MOCK".equals(lan.congThanhToan()))
                && lan.coMaGiaoDich());
    }

    private static boolean coThucThu(Don don, Lan lan) {
        return lan.coNgayThu() && lan.soTien().signum() > 0 && lan.soTien().compareTo(don.tong()) == 0;
    }

    private static NguonThucThu nguon(Don don, Lan lan, boolean coHoSoTra, BaoPhuHoanTien.KetQua baoPhu) {
        if (!coThucThu(don, lan)) {
            return null;
        }
        boolean duBaoPhu = baoPhu != null && baoPhu.soTienHoan() != null;
        boolean daGiao = laLanThuDonDaGiao(don, lan);
        if (daGiao && "COD".equals(lan.congThanhToan()) && (!coHoSoTra || duBaoPhu)) return COD_RECORDED;
        if ("MOMO".equals(don.phuongThuc()) && lan.coMaGiaoDich()
            && (daGiao && duBaoPhu || "REFUND_PENDING".equals(lan.trangThai()))) {
            return switch (lan.congThanhToan()) {
                case "MOMO" -> PROVIDER_VERIFIED;
                case "MOMO_MOCK" -> MOCK;
                default -> null;
            };
        }
        return null;
    }

    private static ResponseStatusException xungDot(String lyDo) {
        return new ResponseStatusException(HttpStatus.CONFLICT, lyDo);
    }

    public record Trang(String maDon, List<HienThi> yeuCau, List<Lan> coTheTao, boolean coHoSoTra,
                        List<DongKiemDaChot> doiChieuDoiTra, BaoPhuHoanTien.KetQua baoPhu, boolean xacMinhCod) {}

    public record HienThi(String maYeuCau, String maHienThi, String phuongThuc, String trangThai, boolean mock,
                          BigDecimal yeuCau, BigDecimal dangGiu, BigDecimal daHoan, boolean codDangCho) {
        static HienThi tu(YeuCau h) {
            String phuongThuc = "COD".equals(h.congThanhToan()) ? "COD" : "MoMo";
            String trangThai = switch (h.trangThai()) {
                case PENDING -> "Đang chờ xử lý và đối soát";
                case SUCCEEDED -> "Đã hoàn tiền";
                case FAILED -> "Hoàn tiền thất bại";
            };
            return new HienThi(h.maYeuCauHoan(), h.maHienThi(), phuongThuc, trangThai, h.nguonThucThu() == MOCK,
                h.soTienYeuCau(), h.dangGiu(), h.daHoan(), "COD".equals(phuongThuc) && h.trangThai() == TrangThai.PENDING);
        }
    }
}
