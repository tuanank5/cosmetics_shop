package com.beautyshop.controller;

import com.beautyshop.analytics.Analytics_Adapter;
import com.beautyshop.dto.Checkout_Form;
import com.beautyshop.dto.Checkout_Form.VoucherMode;
import com.beautyshop.repository.GioHang_Repository.MucGio;
import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.DiaChiNguoiDung_Service;
import com.beautyshop.service.DonHang_Service;
import com.beautyshop.service.GioHang_Service;
import com.beautyshop.service.Momo_Facade;
import com.beautyshop.service.PhieuGiamGia_Service;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import com.beautyshop.service.BaoGiaXacNhan;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/checkout")
class Checkout_Controller {
    private final DonHang_Service donHangService;
    private final GioHang_Service gioHangService;
    private final DiaChiNguoiDung_Service diaChiService;
    private final PhieuGiamGia_Service voucherService;
    private final Momo_Facade momo;

    Checkout_Controller(DonHang_Service donHangService, GioHang_Service gioHangService,
                        DiaChiNguoiDung_Service diaChiService, PhieuGiamGia_Service voucherService, Momo_Facade momo) {
        this.donHangService = donHangService;
        this.gioHangService = gioHangService;
        this.diaChiService = diaChiService;
        this.voucherService = voucherService;
        this.momo = momo;
    }

    @PostMapping("/quote")
    String baoGia(@AuthenticationPrincipal PhienNguoiDung phien,
                  @Valid @ModelAttribute("form") Checkout_Form form, BindingResult errors, Model model, HttpSession session) {
        tinhBaoGia(phien.getMaNguoiDung(), form, errors, model, chuanBiCheckout(phien, model), session);
        return "order/checkout";
    }

    private void tinhBaoGia(long khach, Checkout_Form form, BindingResult errors, Model model, List<MucGio> mucGio, HttpSession session) {
        if (mucGio.isEmpty()) {
            errors.reject("checkout.empty", "Giỏ hàng đang trống. Vui lòng quay lại giỏ hàng.");
        } else if (mucGio.stream().anyMatch(muc -> muc.soLuong() > muc.khaDung())) {
            errors.reject("checkout.stock", "Số lượng trong giỏ vượt số hàng còn bán được. Hãy điều chỉnh giỏ hàng.");
        }
        if (!errors.hasFieldErrors("addressId") && !Boolean.TRUE.equals(model.getAttribute("diaChiHopLe"))) {
            errors.rejectValue("addressId", "checkout.address", "Chọn địa chỉ giao hàng của bạn.");
        }
        if (!errors.hasErrors()) {
            try {
                String hang = form.getVoucherMode() == VoucherMode.MANUAL || form.getVoucherMode() == null ? form.getVoucher() : "";
                String ship = form.getVoucherMode() == VoucherMode.NONE ? "" : null;
                var goiY = form.getVoucherMode() == null ? null : voucherService.goiYCheckout(khach, mucGio);
                if (goiY != null) {
                    model.addAttribute("luaChonVoucher", goiY.luaChon());
                    model.addAttribute("voucherGoiYQuaNhieu", goiY.vuotGioiHan());
                }
                if (form.getVoucherMode() == VoucherMode.AUTO && (goiY == null || goiY.vuotGioiHan())) {
                    errors.reject("checkout.voucherBudget", "Quá nhiều ưu đãi để tự chọn. Vui lòng nhập mã hoặc chọn không sử dụng.");
                    return;
                }
                if (form.getVoucherMode() == VoucherMode.AUTO) {
                    hang = goiY.hang();
                    ship = goiY.ship();
                }
                var gia = form.getVoucherMode() == VoucherMode.AUTO ? goiY.baoGia()
                    : voucherService.xemGio(hang, ship, khach, mucGio);
                model.addAttribute("dieuKienMa", java.util.stream.Stream.of(gia.hang().dieuKien(), gia.ship().dieuKien())
                    .filter(java.util.Objects::nonNull).toList());
                model.addAttribute("phi", gia.phiChuan());
                model.addAttribute("giam", gia.hang().soTien());
                model.addAttribute("giamShip", gia.ship().soTien());
                model.addAttribute("tong", gia.tong());
                var baoGia = BaoGiaXacNhan.tao(khach, form.getAddressId(), hang, ship, mucGio, gia);
                session.setAttribute("baoGiaCheckout", baoGia);
                model.addAttribute("maBaoGia", baoGia.ma());
                model.addAttribute("baoGiaHopLe", true);
                model.addAttribute("voucherDaTinh", baoGia.voucher());
                model.addAttribute("shipDaTinh", baoGia.ship());
            } catch (PhieuGiamGia_Service.MaVanChuyenKhongHopLe exception) {
                errors.reject("checkout.shippingDiscount", "Ưu đãi phí giao hàng vừa thay đổi. Vui lòng xem lại báo giá.");
            } catch (IllegalArgumentException exception) {
                errors.rejectValue("voucher", "checkout.voucher", exception.getMessage());
            } catch (IllegalStateException | ConcurrencyFailureException exception) {
                errors.reject("checkout.quote", "Chưa thể tính tổng tiền. Vui lòng thử lại báo giá.");
                model.addAttribute("baoGiaLoiDichVu", true);
            }
        }
    }

    @GetMapping
    String checkout(@AuthenticationPrincipal PhienNguoiDung phien, Model model, HttpSession session) {
        var form = new Checkout_Form();
        form.setVoucherMode(VoucherMode.AUTO);
        model.addAttribute("form", form);
        var muc = chuanBiCheckout(phien, model);
        if (form.getAddressId() != null && !muc.isEmpty()) {
            var errors = new BeanPropertyBindingResult(form, "form");
            tinhBaoGia(phien.getMaNguoiDung(), form, errors, model, muc, session);
            model.addAllAttributes(errors.getModel());
        }
        return "order/checkout";
    }

    @PostMapping
    String datDon(@AuthenticationPrincipal PhienNguoiDung phien,
                  @RequestParam(defaultValue = "COD") String payment,
                  @Valid @ModelAttribute("form") Checkout_Form form, BindingResult errors,
                  Model model, RedirectAttributes flash, HttpSession session, @RequestParam(defaultValue = "") String maBaoGia) {
        if (!errors.hasErrors()) {
            try {
                BaoGiaXacNhan baoGia;
                synchronized (org.springframework.web.util.WebUtils.getSessionMutex(session)) {
                    baoGia = (BaoGiaXacNhan) session.getAttribute("baoGiaCheckout");
                    if (baoGia == null || !baoGia.ma().toString().equals(maBaoGia)) {
                        throw new IllegalStateException("Vui lòng xem và xác nhận báo giá mới.");
                    }
                    session.removeAttribute("baoGiaCheckout");
                }
                long maDon = donHangService.datTheoBaoGia(phien.getMaNguoiDung(), form.getAddressId(),
                    form.getVoucher(), baoGia.ship().isEmpty() ? null : baoGia.ship(), payment, baoGia);
                if ("MOMO".equals(payment)) return batDauMomo(maDon, flash);
                Analytics_Adapter.doiChieuDon(maDon, phien.getMaNguoiDung());
                flash.addFlashAttribute("message", "Đã đặt đơn COD.");
                return "redirect:/orders/" + maDon;
            } catch (IllegalArgumentException | IllegalStateException exception) {
                var muc = chuanBiCheckout(phien, model);
                tinhBaoGia(phien.getMaNguoiDung(), form, errors, model, muc, session);
                errors.reject("checkout.invalid", exception.getMessage());
                model.addAttribute("xacNhanLai", true);
                model.addAttribute("payment", payment);
                return "order/checkout";
            } catch (ConcurrencyFailureException exception) {
                errors.reject("checkout.retry", "Giỏ hàng hoặc tồn kho vừa thay đổi. Vui lòng thử lại.");
                model.addAttribute("baoGiaLoiDichVu", true);
            }
        }
        chuanBiCheckout(phien, model);
        model.addAttribute("payment", payment);
        return "order/checkout";
    }

    private String batDauMomo(long maDon, RedirectAttributes flash) {
        try {
            var url = momo.batDau(maDon);
            if (url.isPresent()) {
                return "redirect:" + url.get();
            }
        } catch (IllegalStateException | ConcurrencyFailureException exception) {
            // Đơn đã commit. Chờ đối soát khi chưa lấy được trang thanh toán.
        }
        flash.addFlashAttribute("error", "Đơn đang chờ thanh toán. Bạn có thể mở lại trang thanh toán hoặc chờ xác nhận kết quả.");
        return "redirect:/orders/" + maDon;
    }

    private List<MucGio> chuanBiCheckout(PhienNguoiDung phien, Model model) {
        var diaChi = diaChiService.danhSach(phien.getMaNguoiDung());
        var muc = gioHangService.docGioCustomer(phien.getMaNguoiDung());
        var form = (Checkout_Form) model.getAttribute("form");
        if (!model.containsAttribute(BindingResult.MODEL_KEY_PREFIX + "form") && form.getAddressId() == null) {
            diaChi.stream().filter(dc -> dc.laMacDinh() || diaChi.size() == 1).findFirst()
                .ifPresent(dc -> form.setAddressId(dc.maDiaChi()));
        }
        model.addAttribute("diaChi", diaChi);
        model.addAttribute("muc", muc);
        GiaoDien_Advice.hienSoLuongGio(model, muc);
        model.addAttribute("momoEnabled", momo.enabled());
        model.addAttribute("momoMock", momo.mock());
        BigDecimal tamTinh = muc.stream().map(MucGio::thanhTien)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("tamTinh", tamTinh);
        model.addAttribute("baoGiaHopLe", false);
        model.addAttribute("diaChiHopLe", diaChi.stream().anyMatch(dc -> dc.maDiaChi().equals(form.getAddressId())));
        return muc;
    }

}
