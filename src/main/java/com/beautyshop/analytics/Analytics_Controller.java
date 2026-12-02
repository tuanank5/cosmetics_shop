package com.beautyshop.analytics;

import com.beautyshop.analytics.Analytics_Adapter.Loai;
import com.beautyshop.analytics.Analytics_Adapter.TinHieu;
import com.beautyshop.analytics.Analytics_Adapter.Tuyen;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.Duration;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.TransactionException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class Analytics_Controller {
    private final Analytics_Service service;

    Analytics_Controller(Analytics_Service service) { this.service = service; }

    @GetMapping("/analytics/privacy")
    String quyenRiengTu(HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        return "shop/analytics-privacy";
    }

    @PostMapping("/analytics/consent")
    String luaChon(@RequestParam String choice, HttpServletRequest request, HttpServletResponse response,
                   RedirectAttributes flash) {
        if (!("on".equals(choice) || "off".equals(choice))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var hienTai = Analytics_Adapter.maDongY(request);
        try {
            if ("off".equals(choice)) {
                service.rutDongY(hienTai);
                cookie(request, response, Analytics_Adapter.TU_CHOI);
            } else if (!service.conDongY(hienTai)) {
                cookie(request, response, service.taoDongY().toString());
            }
            flash.addFlashAttribute("analyticsMessage", "Đã lưu lựa chọn đo lường của bạn.");
        } catch (DataAccessException | TransactionException loi) {
            flash.addFlashAttribute("analyticsError", "Chưa thể lưu lựa chọn đo lường. Vui lòng thử lại.");
            String retry=Analytics_ReturnPath.valid(request.getParameter("returnTo"));
            if(retry!=null)flash.addAttribute("returnTo",retry);
            return "redirect:/analytics/privacy#analytics";
        }
        String target=Analytics_ReturnPath.valid(request.getParameter("returnTo"));
        return "redirect:"+(target==null?"/analytics/privacy#analytics":target);
    }

    @PostMapping("/analytics/events/{widget:ai|support}")
    ResponseEntity<Void> moTienIch(@PathVariable String widget, HttpServletRequest request) throws IOException {
        if ("cross-site".equals(request.getHeader("Sec-Fetch-Site"))) return tra(HttpStatus.FORBIDDEN);
        if (request.getQueryString() != null || request.getContentLengthLong() > 0 || request.getInputStream().read() != -1) {
            return tra(HttpStatus.BAD_REQUEST);
        }
        var ma = Analytics_Adapter.maDongY(request);
        try {
            if (!service.conDongY(ma)) return tra(HttpStatus.UNAUTHORIZED);
            var tin = "ai".equals(widget) ? new TinHieu(Loai.ai_chat_opened, Tuyen.ai)
                : new TinHieu(Loai.support_chat_opened, Tuyen.support);
            return tra(service.xepHang(ma, tin) ? HttpStatus.ACCEPTED : HttpStatus.TOO_MANY_REQUESTS);
        } catch (DataAccessException loi) {
            return tra(HttpStatus.SERVICE_UNAVAILABLE);
        }
    }

    private static ResponseEntity<Void> tra(HttpStatus status) {
        return ResponseEntity.status(status).cacheControl(CacheControl.noStore()).build();
    }

    private static void cookie(HttpServletRequest request, HttpServletResponse response, String ma) {
        String path = request.getContextPath().isEmpty() ? "/" : request.getContextPath();
        var cookie = ResponseCookie.from(Analytics_Adapter.COOKIE, ma).httpOnly(true).secure(request.isSecure())
            .sameSite("Lax").path(path).maxAge(Duration.ofDays(Analytics_Service.SO_NGAY_LUU)).build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }
}
