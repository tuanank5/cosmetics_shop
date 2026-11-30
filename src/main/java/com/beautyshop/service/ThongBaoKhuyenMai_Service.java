package com.beautyshop.service;

import com.beautyshop.dto.PhanTrang;
import com.beautyshop.dto.ThongBaoKhuyenMai_Form;
import com.beautyshop.dto.ThongBaoKhuyenMai_Form.Kieu;
import com.beautyshop.repository.ThongBaoKhuyenMai_Repository;
import com.beautyshop.repository.ThongBaoKhuyenMai_Repository.ChienDich;
import com.beautyshop.repository.ThongBaoKhuyenMai_Repository.ThongBao;
import com.beautyshop.security.PhienNguoiDung;
import java.nio.ByteBuffer;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ThongBaoKhuyenMai_Service {
    private final ThongBaoKhuyenMai_Repository repository;
    private final SuKienQuanTri_Service audit;
    private final boolean choPhepGui;

    ThongBaoKhuyenMai_Service(ThongBaoKhuyenMai_Repository repository, SuKienQuanTri_Service audit,
                              @Value("${app.notify.sending-enabled:false}") boolean choPhepGui) {
        this.repository = repository;
        this.audit = audit;
        this.choPhepGui = choPhepGui;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public UUID taoBanNhap(ThongBaoKhuyenMai_Form form) {
        long actor = khoaAdmin();
        String dich = duongDan(form.duongDan());
        String nhap = form.danhSachMa() == null ? "" : form.danhSachMa().strip();
        List<Long> mucTieu = danhSachMa(form.kieuNguoiNhan(), nhap);
        UUID ma = UUID.randomUUID();
        repository.tao(ma.toString(), actor, form, dich, mucTieu);
        return ma;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public XemTruoc xemTruoc(UUID ma) {
        var cd = chienDich(ma, SuKienQuanTri_Service.phienAdmin().getMaNguoiDung(), false);
        if (cd.ngayGui() != null) return new XemTruoc(cd, cd.soNguoiNhan(), "", choPhepGui);
        var nhan = repository.nguoiNhan(cd, false);
        return new XemTruoc(cd, nhan.size(), dauVanTay(nhan), choPhepGui);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public long gui(UUID ma, String phienBan) {
        long actor = khoaAdmin();
        var cd = chienDich(ma, actor, true);
        if (cd.ngayGui() != null) return cd.soNguoiNhan();
        if (!choPhepGui) throw xungDot("Gửi thông báo đang tắt.");
        var nhan = repository.nguoiNhan(cd, true);
        if (!dauVanTay(nhan).equals(phienBan)) throw xungDot("Tập người nhận đã thay đổi. Xem lại trước khi gửi.");
        if (nhan.isEmpty()) throw xungDot("Chưa có Customer đủ điều kiện nhận.");
        var suKien = audit.batDau(SuKienQuanTri_Service.HanhDong.NOTIFY_SEND, "ADMIN", actor);
        repository.gui(ma.toString(), nhan, suKien.correlation().toString());
        audit.thanhCong(suKien, actor, 0, nhan.size());
        return nhan.size();
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    public long chuaDoc(PhienNguoiDung phien) {
        return repository.chuaDoc(phien.getMaNguoiDung());
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Page<ThongBao> hopThu(PhienNguoiDung phien, Pageable trang) {
        return PhanTrang.doc(trang, page -> repository.hopThu(phien.getMaNguoiDung(), page));
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    public ThongBao doc(PhienNguoiDung phien, UUID ma) {
        return docCuaChu(phien, ma);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public void danhDauDoc(PhienNguoiDung phien, UUID ma) {
        docCuaChu(phien, ma);
        repository.daDoc(phien.getMaNguoiDung(), ma.toString());
    }

    private ThongBao docCuaChu(PhienNguoiDung phien, UUID ma) {
        return repository.timThongBao(phien.getMaNguoiDung(), ma.toString())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private ChienDich chienDich(UUID ma, long actor, boolean khoa) {
        return repository.chienDich(ma.toString(), actor, khoa)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private long khoaAdmin() {
        var phien = SuKienQuanTri_Service.phienAdmin();
        long actor = phien.getMaNguoiDung();
        if (!repository.khoaAdmin(actor, phien.getPhienBanXacThuc())) throw new AccessDeniedException("Phiên Admin không còn hiệu lực.");
        return actor;
    }

    public static String duongDan(String giaTri) {
        String path = giaTri == null ? "" : giaTri.strip();
        if (!path.isEmpty() && !path.matches("/products(?:/[a-z0-9]+(?:-[a-z0-9]+)*)?")) {
            throw new IllegalArgumentException("Chỉ dùng đường dẫn danh sách hoặc chi tiết sản phẩm.");
        }
        return path;
    }

    private List<Long> danhSachMa(Kieu kieu, String nhap) {
        if (kieu == Kieu.ALL_ACTIVE && nhap.isEmpty()) return List.of();
        if (kieu != Kieu.SELECTED) {
            throw new IllegalArgumentException("Danh sách mã Customer không phù hợp với nhóm đã chọn.");
        }
        var mas = Arrays.stream(nhap.split("[\\s,]+", -1)).distinct().toList();
        var codes = new ArrayList<String>();
        var ids = new ArrayList<Long>();
        for (String ma : mas) {
            if (ma.matches("KH[0-9]{8}-[0-9]{5,19}")) {
                codes.add(ma);
            } else if (ma.matches("[1-9][0-9]{0,18}")) {
                try {
                    ids.add(Long.valueOf(ma));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Mã Customer ngoài giới hạn.");
                }
            } else {
                throw new IllegalArgumentException("Danh sách mã Customer không hợp lệ.");
            }
        }
        var khach = repository.customerTonTai(ids, codes);
        var hopLe = new HashSet<String>();
        for (var muc : khach) {
            hopLe.add(Long.toString(muc.maNguoiDung()));
            hopLe.add(muc.maHienThi());
        }
        if (!hopLe.containsAll(mas)) throw new IllegalArgumentException("Danh sách có mã không phải tài khoản Customer.");
        return khach.stream().map(ThongBaoKhuyenMai_Repository.Khach::maNguoiDung).sorted().toList();
    }

    private static String dauVanTay(List<Long> nhan) {
        try {
            var hash = MessageDigest.getInstance("SHA-256");
            var id = ByteBuffer.allocate(Long.BYTES);
            for (long ma : nhan) hash.update(id.putLong(0, ma).array());
            return HexFormat.of().formatHex(hash.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 không khả dụng.", e);
        }
    }

    private static ResponseStatusException xungDot(String lyDo) {
        return new ResponseStatusException(HttpStatus.CONFLICT, lyDo);
    }

    public record XemTruoc(ChienDich chienDich, long soNguoiNhan, String phienBan, boolean choPhepGui) {}
}
