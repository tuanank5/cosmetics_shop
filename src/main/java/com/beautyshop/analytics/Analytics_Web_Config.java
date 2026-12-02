package com.beautyshop.analytics;

import com.beautyshop.analytics.Analytics_Adapter.Loai;
import com.beautyshop.analytics.Analytics_Adapter.TinHieu;
import com.beautyshop.analytics.Analytics_Adapter.Tuyen;
import com.beautyshop.dto.Checkout_Form;
import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.CuaHang_Service;
import com.beautyshop.service.DonHang_Service;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration(proxyBeanMethods = false)
class Analytics_Web_Config implements WebMvcConfigurer {
    private final ObjectProvider<Analytics_Service> analytics;

    Analytics_Web_Config(ObjectProvider<Analytics_Service> analytics) { this.analytics = analytics; }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new ThuThap(analytics));
    }

    private record ThuThap(ObjectProvider<Analytics_Service> analytics) implements HandlerInterceptor {
        private static final Map<String, Tuyen> TUYEN = Map.of(
            "home/index", Tuyen.home, "product/list", Tuyen.catalog, "product/detail", Tuyen.product,
            "cart/index", Tuyen.cart, "auth/wishlist", Tuyen.wishlist, "order/checkout", Tuyen.checkout,
            "order/customer-detail", Tuyen.order, "chat/index", Tuyen.ai, "support/room", Tuyen.support);

        @Override
        public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView model) {
            if (model == null || model.getViewName() == null) return;
            String view = model.getViewName();
            chuanBiCsrf(request, response, view, model.getModel());
            if (Analytics_Adapter.maDongY(request) == null) return;
            var tuyen = TUYEN.get(view);
            if (tuyen == null) return;

            var tin = Analytics_Adapter.tinHieu(request);
            var duLieu = model.getModel();
            if ("GET".equals(request.getMethod())) {
                tin.add(new TinHieu(Loai.page_view, tuyen));
                chuyenTrang(tuyen, duLieu, tin);
            } else if (tuyen == Tuyen.checkout && "POST".equals(request.getMethod())
                && "/checkout/quote".equals(request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE))
                && Boolean.TRUE.equals(duLieu.get("baoGiaHopLe")) && duLieu.get("form") instanceof Checkout_Form form
                && (coNoiDung(form.getVoucher()) || coNoiDung(form.getShip()))) {
                tin.add(new TinHieu(Loai.voucher_selected, Tuyen.checkout));
            }
        }

        private static void chuanBiCsrf(HttpServletRequest request, HttpServletResponse response,
                                       String view, Map<String, Object> duLieu) {
            if (response.isCommitted() || view.startsWith("admin/") || view.startsWith("redirect:") || view.startsWith("forward:")) return;
            Object path = duLieu.get("uiPath");
            if (Analytics_Adapter.TU_CHOI.equals(duLieu.get("analyticsChoice"))
                && !"/shop/privacy".equals(path) && !"/analytics/privacy".equals(path)) return;
            // A storefront response may already have flushed by the time Thymeleaf reaches footer forms.
            if (request.getAttribute(CsrfToken.class.getName()) instanceof CsrfToken token) token.getToken();
        }

        private static void chuyenTrang(Tuyen tuyen, Map<String, Object> duLieu, java.util.List<TinHieu> tin) {
            switch (tuyen) {
                case catalog -> {
                    if (duLieu.get("q") instanceof String q && coNoiDung(q)) tin.add(new TinHieu(Loai.search_performed, tuyen));
                }
                case product -> {
                    if (duLieu.get("chiTiet") instanceof CuaHang_Service.ChiTiet chiTiet) {
                        Long bienThe = chiTiet.dangChon() == null ? null : chiTiet.dangChon().getMaBienThe();
                        tin.add(new TinHieu(Loai.product_view, tuyen, chiTiet.sanPham().getMa(), bienThe, null, null));
                    }
                }
                case checkout -> {
                    if (duLieu.get("muc") instanceof java.util.List<?> muc && !muc.isEmpty()) {
                        tin.add(new TinHieu(Loai.checkout_start, tuyen));
                    }
                }
                case order -> {
                    var auth = SecurityContextHolder.getContext().getAuthentication();
                    if (duLieu.get("chiTiet") instanceof DonHang_Service.ChiTietDon chiTiet
                        && "MOMO".equals(chiTiet.don().phuongThuc()) && auth != null
                        && auth.getPrincipal() instanceof PhienNguoiDung phien) {
                        tin.add(new TinHieu(Loai.order_completed, tuyen, null, null, chiTiet.don().maDonHang(), phien.getMaNguoiDung()));
                    }
                }
                case ai -> tin.add(new TinHieu(Loai.ai_chat_opened, tuyen));
                case support -> tin.add(new TinHieu(Loai.support_chat_opened, tuyen));
                default -> { }
            }
        }

        private static boolean coNoiDung(String chuoi) { return chuoi != null && !chuoi.isBlank(); }

        @Override
        public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception loi) {
            if (loi != null || response.getStatus() < 200 || response.getStatus() >= 400) return;
            var ma = Analytics_Adapter.maDongY(request);
            if (ma == null) return;
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if (!(auth instanceof AnonymousAuthenticationToken) && (auth == null || !auth.isAuthenticated()
                || auth.getAuthorities().stream().noneMatch(role -> "ROLE_CUSTOMER".equals(role.getAuthority())))) return;
            var service = analytics.getIfAvailable();
            if (service != null) Analytics_Adapter.tinHieu(request).forEach(tin -> service.xepHang(ma, tin));
        }
    }
}
