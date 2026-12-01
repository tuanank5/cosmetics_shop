package com.beautyshop.controller;

import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.HoTro_Service;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
class HoTro_Controller {
    private final HoTro_Service support;

    HoTro_Controller(HoTro_Service support) { this.support = support; }

    @GetMapping({"/account/support/{id}","/admin/support/{id}"})
    String room(@PathVariable long id, @AuthenticationPrincipal PhienNguoiDung phien, Model model) {
        model.addAttribute("hoSo",support.hoSo(phien,id));
        model.addAttribute("phong",id);
        model.addAttribute("adminSupport",support.nhanVien(phien));
        if (support.nhanVien(phien)) model.addAttribute("inbox",support.inbox(phien,""));
        return "support/room";
    }

    @GetMapping("/admin/support")
    String inbox(@RequestParam(defaultValue="") String q,@AuthenticationPrincipal PhienNguoiDung phien,Model model) {
        model.addAttribute("adminSupport",true);
        model.addAttribute("q",q);
        model.addAttribute("inbox",support.inbox(phien,q.length()>80 ? q.substring(0,80) : q));
        return "support/room";
    }

    @GetMapping("/support/{id}/messages")
    ResponseEntity<List<HoTro_Service.Tin>> history(@PathVariable long id, @AuthenticationPrincipal PhienNguoiDung phien,
            @RequestParam(defaultValue="0") long after, @RequestParam(defaultValue="9223372036854775807") long before) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(support.doc(phien,id,Math.max(0,after),before));
    }

    @PostMapping("/support/{id}/messages")
    ResponseEntity<Map<String,Long>> send(@PathVariable long id, @AuthenticationPrincipal PhienNguoiDung phien,
            @RequestParam UUID requestId, @RequestParam String text) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of("id",support.gui(phien,id,requestId,text)));
    }

    @PostMapping("/support/{id}/read")
    ResponseEntity<Void> read(@PathVariable long id, @AuthenticationPrincipal PhienNguoiDung phien, @RequestParam long last) {
        support.daDoc(phien,id,last);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/admin/support/{id}/resolve")
    String resolve(@PathVariable long id, @AuthenticationPrincipal PhienNguoiDung phien) {
        support.xuLy(phien,id);
        return "redirect:/admin/support";
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<Void> unavailable() { return ResponseEntity.status(503).build(); }
}
