package com.beautyshop.controller;

import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.ThongBaoKhuyenMai_Service;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
class ThongBaoKhuyenMai_Advice {
    private final ObjectProvider<ThongBaoKhuyenMai_Service> thongBao;
    ThongBaoKhuyenMai_Advice(ObjectProvider<ThongBaoKhuyenMai_Service> thongBao) { this.thongBao = thongBao; }

    @ModelAttribute
    void huyHieu(HttpServletRequest request, @AuthenticationPrincipal PhienNguoiDung phien, Model model) {
        if (!"GET".equals(request.getMethod()) || !GiaoDien_Advice.laCustomer(phien)
            || request.getServletPath().startsWith("/admin/") || request.getServletPath().equals("/error")) return;
        var service = thongBao.getIfAvailable();
        if (service != null) {
            try {
                model.addAttribute("uiNotifyCount", service.chuaDoc(phien));
            } catch (DataAccessException e) {
                // Lỗi bộ đếm không chặn trang đang mở.
            }
        }
    }
}
