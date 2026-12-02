package com.beautyshop.service;

import org.springframework.security.access.prepost.PreAuthorize;
import com.beautyshop.dto.PhieuGiamGia_Form;
import com.beautyshop.dto.PhieuGiamGia_Form.LoaiGiamGia;
import com.beautyshop.repository.PhieuGiamGia_Repository;
import com.beautyshop.repository.PhieuGiamGia_Repository.CauHinh;
import com.beautyshop.repository.PhieuGiamGia_Repository.ThongTin;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import com.beautyshop.repository.GioHang_Repository.MucGio;
import com.beautyshop.repository.PhieuGiamGia_Repository.Chieu;
import com.beautyshop.shipping.ShippingFee_Policy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.beautyshop.dto.BoLocDanhSachAdmin;
import com.beautyshop.dto.PhanTrang;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(propagation = Propagation.MANDATORY)
public class PhieuGiamGia_Service {
    private final SuKienQuanTri_Service audit;
    private final PhieuGiamGia_Repository repository;

    PhieuGiamGia_Service(PhieuGiamGia_Repository repository, SuKienQuanTri_Service audit) {
        this.audit = audit;
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<ThongTin> danhSachAdmin() {
        return repository.danhSach();
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<ThongTin> danhSachAdmin(BoLocDanhSachAdmin loc, Pageable pageable) {
        return PhanTrang.doc(pageable, trang -> repository.docTrang(loc.mauTim(), loc.active(), trang));
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public FormAdmin docFormAdmin(long ma) {
        var cauHinh = timTheoMa(ma, false).cauHinh();
        var form = new PhieuGiamGia_Form();
        form.setLoaiGiamGia(LoaiGiamGia.valueOf(cauHinh.loaiGiamGia()));
        form.setGiaTriGiam(cauHinh.giaTriGiam());
        form.setMucGiamToiDa(cauHinh.mucGiamToiDa());
        form.setDonToiThieu(cauHinh.donToiThieu());
        form.setGioiHanSuDung(cauHinh.gioiHanSuDung());
        form.setBatDauLuc(cauHinh.batDauLuc().truncatedTo(ChronoUnit.MILLIS));
        form.setKetThucLuc(cauHinh.ketThucLuc().truncatedTo(ChronoUnit.MILLIS));
        form.setDangHoatDong(cauHinh.dangHoatDong());
        form.setChoPhepGoiY(repository.choPhepGoiY(ma));
        var pv = repository.phamVi(ma);
        form.setSlot(PhieuGiamGia_Form.Slot.valueOf(pv.slot()));
        form.setGioiHanKhach(pv.gioiHanKhach());
        form.setSanPham(hienIds(pv.dich().get(Chieu.SAN_PHAM)));
        form.setDanhMuc(hienIds(pv.dich().get(Chieu.DANH_MUC)));
        form.setThuongHieu(hienIds(pv.dich().get(Chieu.THUONG_HIEU)));
        form.setNguoiDung(hienIds(pv.dich().get(Chieu.NGUOI_DUNG)));
        form.setNhomKhach(form.getNguoiDung().isBlank() ? PhieuGiamGia_Form.NhomKhach.ALL : PhieuGiamGia_Form.NhomKhach.SELECTED);
        return new FormAdmin(cauHinh.maApDung(), form);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public PhieuGiamGia_Repository.XemPhamVi xemPhamVi(String sanPham, String danhMuc, String thuongHieu) {
        try {
            var pv = new PhieuGiamGia_Repository.PhamVi(null, null, Map.of(
                Chieu.SAN_PHAM, docIds(sanPham), Chieu.DANH_MUC, docIds(danhMuc), Chieu.THUONG_HIEU, docIds(thuongHieu)));
            if (repository.dichHopLe(pv)) return repository.xemPhamVi(pv, true);
        } catch (NumberFormatException ignored) {
            // Trả cùng lỗi đầu vào cho ID sai định dạng và ID ngoài catalog.
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phạm vi sản phẩm không hợp lệ.");
    }

    public record FormAdmin(String maApDung, PhieuGiamGia_Form form) {}

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public void luuAdmin(Long ma, PhieuGiamGia_Form form, BindingResult errors) {
        if (form.getLoaiGiamGia() == LoaiGiamGia.PERCENT && form.getGiaTriGiam().compareTo(BigDecimal.valueOf(100)) > 0) {
            errors.rejectValue("giaTriGiam", "voucher.percent", "Phần trăm giảm phải từ 1 đến 100.");
        }
        var hienTai = ma == null ? null : timTheoMa(ma, true);
        var cauHinhCu = hienTai == null ? null : hienTai.cauHinh();
        LocalDateTime batDauLuc = giuDoChinhXac(form.getBatDauLuc(), cauHinhCu == null ? null : cauHinhCu.batDauLuc());
        LocalDateTime ketThucLuc = giuDoChinhXac(form.getKetThucLuc(), cauHinhCu == null ? null : cauHinhCu.ketThucLuc());
        kiemTraNam(batDauLuc, "batDauLuc", errors);
        kiemTraNam(ketThucLuc, "ketThucLuc", errors);
        if (!ketThucLuc.isAfter(batDauLuc)) {
            errors.rejectValue("ketThucLuc", "voucher.end", "Thời điểm kết thúc phải sau thời điểm bắt đầu.");
        }
        if (errors.hasErrors()) {
            return;
        }
        var dich = new java.util.EnumMap<Chieu,java.util.Set<Long>>(Chieu.class);
        try {
            dich.put(Chieu.SAN_PHAM,docIds(form.getSanPham()));
            dich.put(Chieu.DANH_MUC,docIds(form.getDanhMuc()));
            dich.put(Chieu.THUONG_HIEU,docIds(form.getThuongHieu()));
            dich.put(Chieu.NGUOI_DUNG,docIds(form.getNguoiDung()));
        } catch (NumberFormatException e) {
            errors.reject("voucher.scope","Nhập danh sách ID nguyên dương, cách nhau bằng dấu phẩy.");
            return;
        }
        var khach = dich.get(Chieu.NGUOI_DUNG);
        if (form.getNhomKhach() != null && (form.getNhomKhach() == PhieuGiamGia_Form.NhomKhach.ALL) != khach.isEmpty()) {
            errors.rejectValue("nguoiDung", "voucher.target", "Kiểm tra đối tượng khách hàng đã chọn.");
            return;
        }
        var khachMoi = new java.util.HashSet<>(khach);
        if (ma != null && !khachMoi.isEmpty()) khachMoi.removeAll(repository.phamVi(ma).dich().getOrDefault(Chieu.NGUOI_DUNG,Set.of()));
        if (!repository.khachMoiHoatDong(khachMoi)) {
            errors.rejectValue("nguoiDung","voucher.customer","Khách hàng mới chọn phải đang hoạt động.");
            return;
        }
        var pv = new PhieuGiamGia_Repository.PhamVi(form.getSlot().name(), form.getGioiHanKhach(), dich);
        if (!repository.dichHopLe(pv) || (ma != null && !repository.quotaHopLe(ma,pv.gioiHanKhach()))) {
            errors.reject("voucher.scope","Đối tượng không hợp lệ hoặc quota khách thấp hơn số lượt đã giữ và dùng.");
            return;
        }
        if (!form.isXacNhanPhamVi()) {
            String canhBao = repository.xemPhamVi(pv, false).canhBao();
            if (canhBao != null) {
                errors.reject("voucher.confirm", canhBao + " Vui lòng đánh dấu xác nhận trước khi lưu.");
                return;
            }
        }
        var cauHinh = new CauHinh(cauHinhCu == null ? null : cauHinhCu.maApDung(),
            form.getLoaiGiamGia().name(), form.getGiaTriGiam(),
            form.getMucGiamToiDa(), form.getDonToiThieu(), form.getGioiHanSuDung(),
            batDauLuc, ketThucLuc, form.isDangHoatDong());
        if (ma == null) {
            var maYeuCau = form.getMaYeuCau();
            if (!repository.nhanYeuCauTao(maYeuCau)) {
                return;
            }
            var event = audit.batDau(SuKienQuanTri_Service.HanhDong.VOUCHER_CREATE, "VOUCHER", null);
            long id = repository.tao(cauHinh);
            repository.luuPhamVi(id,pv);
            repository.datChoPhepGoiY(id, form.isChoPhepGoiY());
            repository.hoanTatYeuCauTao(maYeuCau, id);
            audit.thanhCong(event, id, null, cauHinh.dangHoatDong());
            return;
        }
        if (cauHinh.gioiHanSuDung() < (long) hienTai.soLuotDaDung() + hienTai.soLuotTamGiu()) {
            errors.rejectValue("gioiHanSuDung", "voucher.limit", "Giới hạn phải đủ cho lượt đã dùng và đang giữ.");
            return;
        }
        var event = audit.batDau(SuKienQuanTri_Service.HanhDong.VOUCHER_UPDATE, "VOUCHER", ma);
        boolean doiPhamVi = repository.luuPhamVi(ma,pv);
        boolean doiGoiY = repository.datChoPhepGoiY(ma, form.isChoPhepGoiY());
        if (repository.sua(ma, cauHinh) || doiPhamVi || doiGoiY) {
            audit.thanhCong(event, ma, cauHinhCu.dangHoatDong(), cauHinh.dangHoatDong());
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public void xoaAdmin(long ma) {
        var truoc = timTheoMa(ma, true).cauHinh();
        var event = audit.batDau(SuKienQuanTri_Service.HanhDong.VOUCHER_DELETE, "VOUCHER", ma);
        if (!repository.xoaChuaSuDung(ma)) {
            throw new IllegalStateException("Mã giảm giá đã gắn với chiến dịch, đơn hàng hoặc có lượt sử dụng. Hãy tắt mã này.");
        }
        audit.thanhCong(event, ma, truoc.dangHoatDong(), null);
    }

    private String hienIds(java.util.Set<Long> ids) {
        return ids.stream().sorted().map(String::valueOf).collect(java.util.stream.Collectors.joining(", "));
    }

    private java.util.Set<Long> docIds(String text) {
        if (text != null && text.length() > 4000) throw new NumberFormatException();
        if (text == null || text.isBlank()) return java.util.Set.of();
        var ids = new java.util.TreeSet<Long>();
        for (String value : text.split(",", -1)) {
            long id = Long.parseLong(value.strip());
            if (id <= 0) throw new NumberFormatException();
            ids.add(id);
        }
        return ids;
    }

    private ThongTin timTheoMa(long ma, boolean khoa) {
        return repository.timTheoMa(ma, khoa).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void kiemTraNam(LocalDateTime thoiDiem, String field, BindingResult errors) {
        if (thoiDiem.getYear() < 1000 || thoiDiem.getYear() > 9999) {
            errors.rejectValue(field, "voucher.dateRange", "Chọn năm từ 1000 đến 9999.");
        }
    }

    private LocalDateTime giuDoChinhXac(LocalDateTime daNhap, LocalDateTime hienTai) {
        // datetime-local hiển thị tới mili giây. Giữ phần micro giây nếu Admin không sửa giờ.
        if (hienTai != null && hienTai.truncatedTo(ChronoUnit.MILLIS).equals(daNhap)) {
            return hienTai;
        }
        return daNhap.truncatedTo(ChronoUnit.MICROS);
    }

    private String chuanHoa(String ma) {
        return ma.strip().toUpperCase(Locale.ROOT);
    }

    public record GiamGia(Long maVoucher, BigDecimal soTien, String dieuKien) {
        public GiamGia(Long maVoucher, BigDecimal soTien) { this(maVoucher,soTien,null); }
    }
    public record BaoGia(GiamGia hang, GiamGia ship, BigDecimal phiChuan, BigDecimal tong, Map<Long,BigDecimal> phanBo) {}
    private static final GiamGia KHONG_GIAM = new GiamGia(null, BigDecimal.ZERO);
    private static final int GIOI_HAN_GOI_Y = 128;

    public record LuaChon(String ma, String slot, String loai, BigDecimal giaTri, BigDecimal soTien,
                         String dieuKien, LocalDateTime hetHan) {}
    public record GoiY(String hang, String ship, BaoGia baoGia, List<LuaChon> luaChon, boolean vuotGioiHan) {}
    private record UngVien(ThongTin thongTin, PhieuGiamGia_Repository.Phieu phieu, List<MucGio> dong) {
        String ma() { return thongTin.cauHinh().maApDung(); }
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public GoiY goiYCheckout(long khach, List<MucGio> muc) {
        if (muc.isEmpty()) return new GoiY("", "", null, List.of(), false);
        var phieu = repository.coTheGoiY(khach, GIOI_HAN_GOI_Y + 1);
        if (phieu.size() > GIOI_HAN_GOI_Y) return new GoiY("", "", null, List.of(), true);
        var hang = new ArrayList<UngVien>();
        var ship = new ArrayList<UngVien>();
        for (var thongTin : phieu) {
            long ma = thongTin.maPhieuGiamGia();
            var pv = repository.phamVi(ma);
            if (!pv.choPhep(Chieu.NGUOI_DUNG, khach)
                    || (pv.gioiHanKhach() != null && repository.luotKhach(ma, khach) >= pv.gioiHanKhach())) continue;
            var dong = muc.stream().filter(pv::choPhepSanPham).toList();
            var cfg = thongTin.cauHinh();
            if (dong.isEmpty() || tienHopLe(dong, Map.of()).compareTo(cfg.donToiThieu()) < 0) continue;
            var ungVien = new UngVien(thongTin, new PhieuGiamGia_Repository.Phieu(ma, cfg.loaiGiamGia(),
                cfg.giaTriGiam(), cfg.mucGiamToiDa(), cfg.donToiThieu()), dong);
            ("HANG".equals(pv.slot()) ? hang : ship).add(ungVien);
        }
        return timGiaTotNhat(muc, hang, ship);
    }

    private GoiY timGiaTotNhat(List<MucGio> muc, List<UngVien> hang, List<UngVien> ship) {
        var luaChon = new LinkedHashMap<String, LuaChon>();
        var tongHang = tienHopLe(muc, Map.of());
        var phiGoc = ShippingFee_Policy.calculate(tongHang);
        var totNhat = new BaoGia(KHONG_GIAM, KHONG_GIAM, phiGoc, tongHang.add(phiGoc), Map.of());
        String maHang = "";
        String maShip = "";
        var cachGiamHang = new ArrayList<UngVien>();
        cachGiamHang.add(null);
        cachGiamHang.addAll(hang);
        for (var h : cachGiamHang) {
            var phanBo = new HashMap<Long, BigDecimal>();
            var giamHang = h == null ? KHONG_GIAM : tinhTrenDong(h.phieu(), h.dong(), phanBo, null);
            var tienSauGiam = tongHang.subtract(giamHang.soTien());
            var phi = ShippingFee_Policy.calculate(tienSauGiam);
            var totNhatTheoHang = KHONG_GIAM;
            String maShipTheoHang = "";
            if (h != null) themLuaChon(luaChon, h, giamHang);
            if (phi.signum() > 0) {
                for (var s : ship) {
                    if (tienHopLe(s.dong(), phanBo).compareTo(s.phieu().toiThieu()) < 0) continue;
                    var giamShip = tinhTrenDong(s.phieu(), s.dong(), phanBo, phi);
                    themLuaChon(luaChon, s, giamShip);
                    if (giamShip.soTien().compareTo(totNhatTheoHang.soTien()) > 0) {
                        totNhatTheoHang = giamShip;
                        maShipTheoHang = s.ma();
                    }
                }
            }
            var tong = tienSauGiam.add(phi).subtract(totNhatTheoHang.soTien());
            if (tong.compareTo(totNhat.tong()) < 0) {
                totNhat = new BaoGia(giamHang, totNhatTheoHang, phi, tong, Map.copyOf(phanBo));
                maHang = h == null ? "" : h.ma();
                maShip = maShipTheoHang;
            }
        }
        return new GoiY(maHang, maShip, totNhat, List.copyOf(luaChon.values()), false);
    }

    private void themLuaChon(Map<String, LuaChon> luaChon, UngVien ungVien, GiamGia giam) {
        var thongTin = ungVien.thongTin();
        var cfg = thongTin.cauHinh();
        luaChon.putIfAbsent(ungVien.ma(), new LuaChon(ungVien.ma(), thongTin.slot(),
            cfg.loaiGiamGia(), cfg.giaTriGiam(), giam.soTien(), giam.dieuKien(), cfg.ketThucLuc()));
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public BaoGia xemGio(String hang, String ship, Long khach, List<MucGio> muc) {
        return tinhGio(hang, ship, khach, muc, null);
    }

    public BaoGia chotGio(String hang, String ship, long khach, List<MucGio> muc) {
        var daKhoa = coMa(hang) || coMa(ship)
            ? repository.khoaMa(hang == null ? "" : chuanHoa(hang), ship == null ? "" : chuanHoa(ship)) : Set.<Long>of();
        return tinhGio(hang, ship, khach, muc, daKhoa);
    }

    private boolean coMa(String ma) { return ma != null && !ma.isBlank(); }

    private BaoGia tinhGio(String hang, String ship, Long khach, List<MucGio> muc, Set<Long> daKhoa) {
        var phanBo = new HashMap<Long,BigDecimal>();
        var giamHang = tinhSlot(hang, "HANG", khach, muc, phanBo, null, daKhoa);
        var sauGiam = muc.stream().map(MucGio::thanhTien).reduce(BigDecimal.ZERO, BigDecimal::add).subtract(giamHang.soTien());
        var phi = ShippingFee_Policy.calculate(sauGiam);
        var giamShip = KHONG_GIAM;
        if (phi.signum() > 0 && coMa(ship)) {
            if (coMa(hang) && chuanHoa(hang).equals(chuanHoa(ship))) {
                throw new MaVanChuyenKhongHopLe("Mỗi mã chỉ được dùng ở một ô.");
            }
            try {
                giamShip = tinhSlot(ship,"VAN_CHUYEN",khach,muc,phanBo,phi,daKhoa);
            } catch (IllegalArgumentException e) {
                throw new MaVanChuyenKhongHopLe(e.getMessage());
            }
        }
        return new BaoGia(giamHang, giamShip, phi, sauGiam.add(phi).subtract(giamShip.soTien()), Map.copyOf(phanBo));
    }

    public static final class MaVanChuyenKhongHopLe extends IllegalArgumentException {
        MaVanChuyenKhongHopLe(String thongBao) { super(thongBao); }
    }

    private GiamGia tinhSlot(String code, String slot, Long khach, List<MucGio> muc, Map<Long,BigDecimal> phanBo,
                             BigDecimal phi, Set<Long> daKhoa) {
        if (!coMa(code)) return KHONG_GIAM;
        var phieu = timHopLe(code);
        if (daKhoa != null && !daKhoa.contains(phieu.ma()))
            throw new IllegalStateException("Mã giảm giá vừa thay đổi. Vui lòng báo giá lại.");
        var pv = repository.phamVi(phieu.ma());
        if (!slot.equals(pv.slot()) || !pv.choPhep(Chieu.NGUOI_DUNG, khach))
            throw new IllegalArgumentException("Mã không áp dụng cho khách hàng hoặc loại ưu đãi này.");
        if (khach != null && pv.gioiHanKhach() != null && repository.luotKhach(phieu.ma(),khach) >= pv.gioiHanKhach())
            throw new IllegalArgumentException("Đã hết lượt mã giảm giá dành cho bạn.");
        var dong = muc.stream().filter(pv::choPhepSanPham).toList();
        var duDieuKien = tienHopLe(dong, phanBo);
        if (dong.isEmpty() || duDieuKien.compareTo(phieu.toiThieu()) < 0)
            throw new IllegalArgumentException("Tiền hàng chưa đạt mức tối thiểu để dùng mã giảm giá này.");
        return tinhTrenDong(phieu, dong, phanBo, phi);
    }

    private static BigDecimal tienHopLe(List<MucGio> dong, Map<Long, BigDecimal> phanBo) {
        return dong.stream().map(m -> m.thanhTien().subtract(phanBo.getOrDefault(m.maBienThe(), BigDecimal.ZERO)))
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private GiamGia tinhTrenDong(PhieuGiamGia_Repository.Phieu phieu, List<MucGio> dong,
                                 Map<Long, BigDecimal> phanBo, BigDecimal phi) {
        var duDieuKien = tienHopLe(dong, phanBo);
        var giam = soTien(phieu, phi == null ? duDieuKien : phi);
        if (phi == null) phanBo.putAll(phanBo(dong, duDieuKien, giam));
        String nhan = phi == null ? "Mã hàng" : "Mã vận chuyển";
        String dieuKien = nhan + " áp dụng trên " + dong.size() + " dòng hàng đủ điều kiện. "
            + "Tiền hàng hợp lệ " + duDieuKien.toPlainString() + " ₫, mức tối thiểu " + phieu.toiThieu().toPlainString() + " ₫.";
        return new GiamGia(phieu.ma(), giam, dieuKien);
    }

    static Map<Long,BigDecimal> phanBo(List<MucGio> dong, BigDecimal tong, BigDecimal giam) {
        var ketQua = new HashMap<Long,BigDecimal>();
        if (giam.signum() == 0) return ketQua;
        var phanDu = new HashMap<Long,BigDecimal>();
        BigDecimal conLai = giam;
        for (var m : dong) {
            var chia = m.thanhTien().multiply(giam).divideAndRemainder(tong);
            ketQua.put(m.maBienThe(),chia[0]);
            phanDu.put(m.maBienThe(),chia[1]);
            conLai = conLai.subtract(chia[0]);
        }
        phanDu.keySet().stream().sorted(Comparator.<Long,BigDecimal>comparing(phanDu::get).reversed()
            .thenComparingLong(Long::longValue)).limit(conLai.longValueExact())
            .forEach(id -> ketQua.merge(id,BigDecimal.ONE,BigDecimal::add));
        return ketQua;
    }

    private PhieuGiamGia_Repository.Phieu timHopLe(String ma) {
        String code = chuanHoa(ma);
        return repository.timPhieuHopLe(code).orElseThrow(() -> new IllegalArgumentException(
            repository.lyDoKhongTheXemTruoc(code).orElse("Mã giảm giá không hợp lệ.")));
    }

    private BigDecimal soTien(PhieuGiamGia_Repository.Phieu phieu, BigDecimal coSo) {
        var giam = switch (phieu.loai()) {
            case "FIXED" -> phieu.giaTri();
            case "PERCENT" -> coSo.multiply(phieu.giaTri()).movePointLeft(2).setScale(0,RoundingMode.DOWN);
            default -> throw new IllegalArgumentException("Loại giảm giá không hợp lệ.");
        };
        return giam.min(phieu.toiDa() == null ? coSo : phieu.toiDa()).min(coSo);
    }

    public void ghiLuot(long maDon, BaoGia gia, boolean online) {
        ghiSlot(maDon, gia.hang(), "HANG", online);
        ghiSlot(maDon, gia.ship(), "VAN_CHUYEN", online);
    }

    private void ghiSlot(long don, GiamGia giam, String slot, boolean online) {
        if (giam.maVoucher() != null && !repository.ghiSlot(don, giam.maVoucher(), slot, giam.soTien(), online)) {
            throw new IllegalArgumentException("Đã hết lượt mã giảm giá dành cho bạn.");
        }
    }

    public void traLuotCOD(long maDon) { repository.traLuotCOD(maDon); }

    public void ketThucTamGiu(long maDon, Long maVoucher, boolean suDung) {
        var ids = repository.cacPhieu(maDon);
        if (maVoucher != null && !ids.contains(maVoucher)) throw new IllegalStateException("Thiếu chứng từ giữ mã hàng.");
        for (long id : ids) {
            repository.timTheoMa(id,true);
            if (!repository.ketThucTamGiu(maDon,id,suDung)) throw new IllegalStateException("Không thể cập nhật lượt đã giữ.");
        }
    }
}
