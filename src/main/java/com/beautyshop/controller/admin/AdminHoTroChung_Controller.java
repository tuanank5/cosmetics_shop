package com.beautyshop.controller.admin;

import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.HoTroChung_Service;
import com.beautyshop.service.HoTroChung_Service.ChuyenTrangThai;
import com.beautyshop.service.HoTroChung_Service.Inbox;
import com.beautyshop.service.HoTroChung_Service.LichSu;
import com.beautyshop.service.HoTroChung_Service.Loc;
import com.beautyshop.service.HoTroChung_Service.TinAdmin;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class AdminHoTroChung_Controller {
    private final HoTroChung_Service hoTroChung;

    AdminHoTroChung_Controller(HoTroChung_Service hoTroChung) {
        this.hoTroChung = hoTroChung;
    }

    @GetMapping({"/admin/live-support", "/admin/live-support/{maCuoc}"})
    String trangAdmin(@AuthenticationPrincipal PhienNguoiDung phien, @PathVariable(required = false) UUID maCuoc,
                      @RequestParam(defaultValue = "DANG_MO") Loc loc, @RequestParam(defaultValue = "0") int trang,
                      Model model) {
        model.addAttribute("inbox", hoTroChung.inbox(phien, loc, trang));
        if (maCuoc != null) model.addAttribute("phong", hoTroChung.phong(phien, maCuoc));
        model.addAttribute("adminSupport", true);
        model.addAttribute("loc", loc);
        model.addAttribute("trang", trang);
        model.addAttribute("cacBoLoc", Loc.values());
        return "support/live";
    }

    @GetMapping("/live-support/api/admin/inbox")
    ResponseEntity<Inbox> inbox(@AuthenticationPrincipal PhienNguoiDung phien,
            @RequestParam(defaultValue = "DANG_MO") Loc loc, @RequestParam(defaultValue = "0") int trang) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(hoTroChung.inbox(phien, loc, trang));
    }

    @GetMapping("/live-support/api/admin/{maCuoc}/messages")
    ResponseEntity<LichSu<TinAdmin>> tinAdmin(@AuthenticationPrincipal PhienNguoiDung phien, @PathVariable UUID maCuoc,
            @RequestParam(defaultValue = "0") long after, @RequestParam(defaultValue = Long.MAX_VALUE + "") long before) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(hoTroChung.lichSuAdmin(phien, maCuoc, after, before));
    }

    @GetMapping("/live-support/api/admin/{maCuoc}/audit")
    ResponseEntity<List<ChuyenTrangThai>> nhatKy(@AuthenticationPrincipal PhienNguoiDung phien, @PathVariable UUID maCuoc) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(hoTroChung.nhatKy(phien, maCuoc));
    }

    @PostMapping("/live-support/api/admin/{maCuoc}/resolve")
    ResponseEntity<Void> dong(@AuthenticationPrincipal PhienNguoiDung phien, @PathVariable UUID maCuoc) {
        hoTroChung.doiTrangThai(phien, maCuoc, true);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<Void> khongSanSang() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }
}
