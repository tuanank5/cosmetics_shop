package com.beautyshop.controller.admin;

import com.beautyshop.controller.NguonDieuHuong;
import com.beautyshop.controller.NguonDieuHuong.NguonDonAdmin;
import com.beautyshop.dto.BoLocDonHangAdmin;
import com.beautyshop.dto.PhanTrang;
import com.beautyshop.order.OrderStatus;
import com.beautyshop.service.DonHang_Service;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/orders")
class AdminDonHang_Controller {
    private final DonHang_Service donHangService;
    private final com.beautyshop.service.VanChuyen_Service vanChuyenService;

    AdminDonHang_Controller(DonHang_Service donHangService,com.beautyshop.service.VanChuyen_Service vanChuyenService) {
        this.donHangService = donHangService;this.vanChuyenService=vanChuyenService;
    }

    @GetMapping
    String danhSach(@RequestParam(name = "status", required = false) List<OrderStatus> loc,
                    @RequestParam Map<String, String> thamSo, Model model) {
        var nguon = NguonDieuHuong.donAdmin(thamSo, loc, false);
        var trang = donHangService.danhSachAdmin(nguon.loc(), nguon.page());
        model.addAttribute("donHang", trang.getContent());
        model.addAttribute("orderOrigin", new NguonDonAdmin(nguon.loc(), trang.getNumber()));
        model.addAttribute("pager", PhanTrang.tu(trang, nguon::danhSach));
        model.addAttribute("boLoc", nguon.loc());
        model.addAttribute("trangThaiDon", OrderStatus.values());
        model.addAttribute("phuongThucThanhToan", BoLocDonHangAdmin.PhuongThuc.values());
        model.addAttribute("trangThaiThanhToan", BoLocDonHangAdmin.ThanhToan.values());
        model.addAttribute("sapXep", BoLocDonHangAdmin.SapXep.values());
        model.addAttribute("kichThuocTrang", BoLocDonHangAdmin.KICH_THUOC);
        model.addAttribute("tongQuan", donHangService.tongQuanAdmin());
        model.addAttribute("base", NguonDieuHuong.DON_ADMIN);
        return "order/list";
    }

    @GetMapping("/{id}")
    String chiTiet(@PathVariable long id, @RequestParam Map<String, String> thamSo,
                   @RequestParam(name = "listStatus", required = false) List<OrderStatus> loc, Model model) {
        var chiTiet = donHangService.chiTietAdmin(id);
        model.addAttribute("shipment",vanChuyenService.xemAdmin(id));
        model.addAttribute("butToanHoan",donHangService.butToanHoanAdmin(id));
        var nguon = NguonDieuHuong.donAdmin(thamSo, loc, true);
        model.addAttribute("chiTiet", chiTiet);
        donHangService.vanChuyenAdmin(id).ifPresent(vanChuyen -> model.addAttribute("vanChuyen", vanChuyen));
        model.addAttribute("nhanThanhToanAdmin", BoLocDonHangAdmin.ThanhToan.nhan(chiTiet.thanhToan()));
        model.addAttribute("base", NguonDieuHuong.DON_ADMIN);
        var ky = NguonDieuHuong.kyDashboard(thamSo);
        model.addAttribute("navDashboard", ky);
        model.addAttribute("listStatus", nguon.loc().trangThai());
        model.addAttribute("orderListFields", nguon.truongAn());
        var reviewSource = NguonDieuHuong.nguonDanhGia(thamSo);
        model.addAttribute("reviewSource", reviewSource);
        if (!reviewSource.isEmpty()) model.addAttribute("backToReviews", NguonDieuHuong.veDanhGia(reviewSource));
        model.addAttribute("backToOrders", nguon.quayLai(id));
        model.addAttribute("orderBack", ky.isEmpty() ? null : NguonDieuHuong.veDashboard(ky));
        return "order/detail";
    }

    @PostMapping("/{id}/shipment")
    String shipping(@PathVariable long id,@jakarta.validation.Valid @ModelAttribute("shippingForm") com.beautyshop.dto.VanChuyen_Form form,
            org.springframework.validation.BindingResult errors,@RequestParam Map<String,String> thamSo,
            @RequestParam(name="listStatus",required=false) List<OrderStatus> loc,RedirectAttributes flash) {
        if(errors.hasErrors())flash.addFlashAttribute("error","Kiểm tra định dạng và độ dài thông tin vận chuyển.");
        else try {
            boolean changed=vanChuyenService.update(id,form);
            flash.addFlashAttribute("message",changed?"Đã cập nhật vận chuyển thủ công.":"Thông tin vận chuyển đã được ghi nhận.");
        }catch(IllegalArgumentException | org.springframework.web.server.ResponseStatusException ex) {
            flash.addFlashAttribute("error",ex instanceof org.springframework.web.server.ResponseStatusException?"Vận chuyển đã thay đổi; hãy tải lại trang.":ex.getMessage());
        }
        NguonDieuHuong.donAdmin(thamSo,loc,true).giuQuaRedirect(flash);
        return "redirect:/admin/orders/"+id;
    }

    @PostMapping("/{id}/status")
    String chuyen(@PathVariable long id, @RequestParam OrderStatus status, @RequestParam Map<String, String> thamSo,
                  @RequestParam(name = "listStatus", required = false) List<OrderStatus> loc, RedirectAttributes flash) {
        var nguon = NguonDieuHuong.donAdmin(thamSo, loc, true);
        try {
            donHangService.chuyenAdmin(id, status);
            flash.addFlashAttribute("message", "Đã cập nhật trạng thái đơn.");
        } catch (IllegalStateException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        }
        NguonDieuHuong.kyDashboard(thamSo).forEach(flash::addAttribute);
        nguon.giuQuaRedirect(flash);
        NguonDieuHuong.nguonDanhGia(thamSo).forEach(flash::addAttribute);
        return "redirect:/admin/orders/" + id;
    }
}
