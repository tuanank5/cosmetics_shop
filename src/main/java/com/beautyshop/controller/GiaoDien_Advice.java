package com.beautyshop.controller;

import com.beautyshop.analytics.Analytics_Adapter;
import com.beautyshop.cart.GioKhach;
import com.beautyshop.config.GioVietNam;
import com.beautyshop.config.LienHeCuaHang;
import com.beautyshop.repository.GioHang_Repository.MucGio;
import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.GioHang_Service;
import com.beautyshop.service.SauMua_Service;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Read-only layout data. */
@ControllerAdvice
public class GiaoDien_Advice {
    private final ObjectProvider<GioHang_Service> gioHangService;
    private final ObjectProvider<SauMua_Service> sauMuaService;
    private final GioVietNam gioVietNam = new GioVietNam();
    private final LienHeCuaHang lienHe;

    public GiaoDien_Advice(ObjectProvider<GioHang_Service> gioHangService,
                         ObjectProvider<SauMua_Service> sauMuaService,
                         @Value("${BEAUTYSHOP_CONTACT_PHONE:0345749384}") String dienThoai,
                         @Value("${BEAUTYSHOP_CONTACT_EMAIL:}") String email,
                         @Value("${BEAUTYSHOP_ZALO_URL:https://zalo.me/0345749384}") String zalo,
                         @Value("${BEAUTYSHOP_FACEBOOK_URL:}") String facebook,
                         @Value("${BEAUTYSHOP_INSTAGRAM_URL:}") String instagram,
                         @Value("${BEAUTYSHOP_MESSENGER_URL:}") String messenger,
                         @Value("${BEAUTYSHOP_CONTACT_ADDRESS:}") String diaChi,
                         @Value("${BEAUTYSHOP_GOOGLE_MAPS_URL:}") String googleMaps) {
        this.gioHangService = gioHangService;
        this.sauMuaService = sauMuaService;
        this.lienHe = new LienHeCuaHang(dienThoai, email, zalo, facebook, instagram, messenger, diaChi, googleMaps);
    }

    @ModelAttribute
    public void khungTrang(HttpServletRequest request, @AuthenticationPrincipal PhienNguoiDung phien, Model model) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        model.addAttribute("uiPath", path);
        model.addAttribute("gioVietNam", gioVietNam);
        model.addAttribute("analyticsChoice", Analytics_Adapter.trangThaiLuaChon(request));
        model.addAttribute("lienHeCuaHang", lienHe);
        if (!"GET".equals(request.getMethod()) && !"POST".equals(request.getMethod())) return;
        if (path.equals("/error") || path.equals("/admin") || path.startsWith("/payment/") || path.startsWith("/admin/")) return;
        if (phien == null) {
            model.addAttribute("uiCartCount", GioKhach.doc(request.getSession(false)).soLuong().values()
                .stream().mapToLong(Integer::longValue).sum());
        } else if (laCustomer(phien)) {
            hienSoLuongYeuThich(path, phien, model);
            // These pages count the same lines they render, including an invalid checkout form.
            if (path.equals("/cart") || path.equals("/checkout") || path.equals("/checkout/quote")) return;
            var service = gioHangService.getIfAvailable();
            if (service != null) {
                try {
                    hienSoLuongGio(model, service.docGioCustomer(phien.getMaNguoiDung()));
                } catch (DataAccessException exception) {
                    // The optional badge must not prevent the page from rendering.
                }
            }
        }
    }

    private void hienSoLuongYeuThich(String path, PhienNguoiDung phien, Model model) {
        // The wishlist page already counts its rows for pagination.
        if (path.equals("/account/wishlist") || path.startsWith("/account/wishlist/")
            || path.equals("/checkout/quote") || path.startsWith("/api/")) return;
        var service = sauMuaService.getIfAvailable();
        if (service != null) {
            try {
                model.addAttribute("uiWishlistCount", service.demSanPhamYeuThich(phien.getMaNguoiDung()));
            } catch (DataAccessException exception) {
                // Leave the optional badge hidden if its data is unavailable.
            }
        }
    }

    static boolean laCustomer(PhienNguoiDung phien) {
        return phien != null && phien.getAuthorities().stream().anyMatch(quyen -> quyen.getAuthority().equals("ROLE_CUSTOMER"));
    }

    static void hienSoLuongGio(Model model, List<MucGio> muc) {
        model.addAttribute("uiCartCount", muc.stream().mapToLong(MucGio::soLuong).sum());
    }
}
