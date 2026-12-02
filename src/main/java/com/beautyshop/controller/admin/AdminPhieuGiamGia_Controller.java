package com.beautyshop.controller.admin;

import com.beautyshop.dto.PhanTrang;
import com.beautyshop.dto.BoLocDanhSachAdmin;
import com.beautyshop.controller.NguonDieuHuong;
import com.beautyshop.controller.NguonDieuHuong.NguonDanhSachAdmin;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;
import com.beautyshop.dto.PhieuGiamGia_Form;
import com.beautyshop.service.PhieuGiamGia_Service;
import jakarta.validation.Valid;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/vouchers")
class AdminPhieuGiamGia_Controller {
    private final PhieuGiamGia_Service phieuGiamGiaService;

    AdminPhieuGiamGia_Controller(PhieuGiamGia_Service phieuGiamGiaService) {
        this.phieuGiamGiaService = phieuGiamGiaService;
    }

    @PostMapping("/scope-preview")
    @org.springframework.web.bind.annotation.ResponseBody
    com.beautyshop.repository.PhieuGiamGia_Repository.XemPhamVi xemPhamVi(
            @RequestParam(defaultValue = "") String sanPham, @RequestParam(defaultValue = "") String danhMuc,
            @RequestParam(defaultValue = "") String thuongHieu) {
        return phieuGiamGiaService.xemPhamVi(sanPham, danhMuc, thuongHieu);
    }

    @GetMapping
    String danhSach(@RequestParam(defaultValue = "") String q, @RequestParam(required = false) Boolean active,
                     @RequestParam(defaultValue = "0") int page, Model model) {
        var loc = new BoLocDanhSachAdmin(q, active, null, null);
        var trang = phieuGiamGiaService.danhSachAdmin(loc, PhanTrang.yeuCau(page, 15));
        model.addAttribute("danhSach", trang.getContent());
        model.addAttribute("hienTaiUtc", LocalDateTime.now(ZoneOffset.UTC));
        model.addAttribute("boLoc", loc);
        model.addAttribute("listSource", new NguonDanhSachAdmin(loc.thamSo(), trang.getNumber()));
        model.addAttribute("pager", PhanTrang.tu(trang, so -> NguonDieuHuong.trangDanhSach("/admin/vouchers", loc.thamSo(), so)));
        return "admin/voucher/list";
    }

    @GetMapping({"/new", "/{id}/edit"})
    String hienForm(@PathVariable(required = false) Long id, @RequestParam Map<String, String> thamSo, Model model) {
        if (id == null) {
            var form = new PhieuGiamGia_Form();
            form.setMaYeuCau(UUID.randomUUID());
            model.addAttribute("form", form);
        } else {
            var phieu = phieuGiamGiaService.docFormAdmin(id);
            model.addAttribute("form", phieu.form());
            model.addAttribute("maApDung", phieu.maApDung());
        }
        return formView(id, thamSo, model);
    }

    @PostMapping({"/new", "/{id}/edit"})
    String luu(@PathVariable(required = false) Long id, @Valid @ModelAttribute("form") PhieuGiamGia_Form form,
               BindingResult errors, @RequestParam Map<String, String> thamSo, Model model, RedirectAttributes flash) {
        var ky = NguonDieuHuong.kyDashboard(thamSo);
        if (id == null && form.getMaYeuCau() == null) {
            errors.reject("voucher.request", "Yêu cầu tạo mã giảm giá không hợp lệ. Vui lòng bấm Lưu để thử lại.");
            form.setMaYeuCau(UUID.randomUUID());
        }
        if (!errors.hasErrors()) {
            try {
                phieuGiamGiaService.luuAdmin(id, form, errors);
            } catch (DuplicateKeyException | ConcurrencyFailureException exception) {
                errors.reject("voucher.retry", "Mã giảm giá đang được cập nhật. Vui lòng thử lại.");
            }
        }
        if (errors.hasErrors()) {
            if (id != null) {
                model.addAttribute("maApDung", phieuGiamGiaService.docFormAdmin(id).maApDung());
            }
            return formView(id, thamSo, model);
        }
        flash.addFlashAttribute("message", "Đã lưu mã giảm giá.");
        return "redirect:" + (ky.isEmpty() ? NguonDieuHuong.nguonDanhSachAdmin(thamSo).quayLai("/admin/vouchers", id) : NguonDieuHuong.veDashboard(ky));
    }

    @PostMapping("/{id}/delete")
    String xoa(@PathVariable long id, @RequestParam Map<String, String> thamSo, RedirectAttributes flash) {
        try {
            phieuGiamGiaService.xoaAdmin(id);
            flash.addFlashAttribute("message", "Đã xóa mã giảm giá.");
        } catch (IllegalStateException exception) {
            flash.addFlashAttribute("error", exception.getMessage());
        } catch (ConcurrencyFailureException exception) {
            flash.addFlashAttribute("error", "Mã giảm giá đang được cập nhật. Vui lòng thử lại.");
        }
        return "redirect:" + NguonDieuHuong.nguonDanhSachAdmin(thamSo).quayLai("/admin/vouchers", id);
    }

    private String formView(Long id, Map<String, String> thamSo, Model model) {
        var ky = NguonDieuHuong.kyDashboard(thamSo);
        var nguon = NguonDieuHuong.nguonDanhSachAdmin(thamSo);
        model.addAttribute("listSourceFields", nguon.truongAn());
        model.addAttribute("backToVouchers", nguon.quayLai("/admin/vouchers", id));
        model.addAttribute("id", id);
        model.addAttribute("navDashboard", ky);
        model.addAttribute("voucherBack", ky.isEmpty() ? null : NguonDieuHuong.veDashboard(ky));
        return "admin/voucher/form";
    }
}
