package com.beautyshop.controller;

import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.BangChungDoiTra_Service;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class BangChungDoiTra_Controller {
    private final BangChungDoiTra_Service bangChung;
    BangChungDoiTra_Controller(BangChungDoiTra_Service bangChung) { this.bangChung = bangChung; }

    @PostMapping("/account/returns/{id}/evidence")
    @PreAuthorize("hasRole('CUSTOMER')")
    String gui(@PathVariable long id, @AuthenticationPrincipal PhienNguoiDung khach,
               @RequestParam List<MultipartFile> tep, RedirectAttributes flash) {
        try {
            bangChung.them(id,khach.getMaNguoiDung(),tep);
            flash.addFlashAttribute("message","Đã nhận bằng chứng.");
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error",e.getMessage()); }
        return "redirect:/account/returns/" + id;
    }

    @GetMapping("/account/returns/{id}/evidence/{ma}")
    @PreAuthorize("hasRole('CUSTOMER')")
    ResponseEntity<Resource> cuaKhach(@PathVariable long id,@PathVariable UUID ma,@AuthenticationPrincipal PhienNguoiDung khach) {
        return tra(bangChung.doc(id,ma,khach.getMaNguoiDung()));
    }

    @GetMapping("/admin/returns/{id}/evidence/{ma}")
    @PreAuthorize("hasRole('ADMIN')")
    ResponseEntity<Resource> cuaAdmin(@PathVariable long id,@PathVariable UUID ma) {
        return tra(bangChung.doc(id,ma,null));
    }

    private ResponseEntity<Resource> tra(BangChungDoiTra_Service.TaiVe tep) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).header("Content-Security-Policy","sandbox")
            .contentType(MediaType.parseMediaType(tep.mime())).body(tep.tep());
    }
}
