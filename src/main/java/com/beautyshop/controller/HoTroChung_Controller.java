package com.beautyshop.controller;

import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.HoTroChung_Service;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
class HoTroChung_Controller {
    private final HoTroChung_Service hoTroChung;

    HoTroChung_Controller(HoTroChung_Service hoTroChung) {
        this.hoTroChung = hoTroChung;
    }

    @GetMapping("/account/live-support")
    String trangKhach(@AuthenticationPrincipal PhienNguoiDung phien, Model model) {
        model.addAttribute("phong", hoTroChung.cuocCuaKhach(phien).orElse(null));
        model.addAttribute("adminSupport", false);
        return "support/live";
    }

    @PostMapping("/account/live-support")
    String moCuoc(@AuthenticationPrincipal PhienNguoiDung phien) {
        hoTroChung.moCuoc(phien);
        return "redirect:/account/live-support";
    }

    @GetMapping("/live-support/api/customer/{maCuoc}/messages")
    ResponseEntity<HoTroChung_Service.LichSu<HoTroChung_Service.Tin>> tinKhach(
            @AuthenticationPrincipal PhienNguoiDung phien, @PathVariable UUID maCuoc,
            @RequestParam(defaultValue = "0") long after, @RequestParam(defaultValue = Long.MAX_VALUE + "") long before) {
        return riengTu(hoTroChung.lichSuKhach(phien, maCuoc, after, before));
    }

    @PostMapping("/live-support/api/rooms/{maCuoc}/messages")
    ResponseEntity<Map<String, String>> gui(@AuthenticationPrincipal PhienNguoiDung phien,
            @PathVariable UUID maCuoc, @Valid @ModelAttribute GuiTin tin, BindingResult errors) {
        if (errors.hasErrors()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return riengTu(Map.of("id", hoTroChung.gui(phien, maCuoc, tin.requestId(), tin.text())));
    }

    @PostMapping("/live-support/api/rooms/{maCuoc}/read")
    ResponseEntity<Void> doc(@AuthenticationPrincipal PhienNguoiDung phien, @PathVariable UUID maCuoc,
                            @RequestParam long last) {
        hoTroChung.daDoc(phien, maCuoc, last);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/live-support/api/rooms/{maCuoc}/reopen")
    ResponseEntity<Void> moLai(@AuthenticationPrincipal PhienNguoiDung phien, @PathVariable UUID maCuoc) {
        hoTroChung.doiTrangThai(phien, maCuoc, false);
        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<Void> khongSanSang() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
    }

    private static <T> ResponseEntity<T> riengTu(T noiDung) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(noiDung);
    }

    public record GuiTin(@NotNull UUID requestId, @NotBlank @Size(max = 1000) String text) {}
}
