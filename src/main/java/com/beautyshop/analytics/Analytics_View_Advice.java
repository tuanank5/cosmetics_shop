package com.beautyshop.analytics;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataAccessException;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
class Analytics_View_Advice {
    private final ObjectProvider<Analytics_Service> analytics;

    Analytics_View_Advice(ObjectProvider<Analytics_Service> analytics) { this.analytics=analytics; }

    @ModelAttribute("analyticsChoice")
    String choice(HttpServletRequest request) {
        if(Analytics_Adapter.TU_CHOI.equals(Analytics_Adapter.luaChon(request)))return Analytics_Adapter.TU_CHOI;
        var id=Analytics_Adapter.maDongY(request);
        if(id==null)return "unknown";
        try {
            var service=analytics.getIfAvailable();
            return service!=null && service.conDongY(id)?"on":"unknown";
        } catch(DataAccessException | TransactionException ex) { return "unknown"; }
    }

    @ModelAttribute("analyticsReturnTo")
    String returnTo(HttpServletRequest request) {
        String path=request.getRequestURI().substring(request.getContextPath().length());
        return Analytics_ReturnPath.valid(path.startsWith("/analytics/") || path.equals("/shop/privacy")
            ? request.getParameter("returnTo") : path);
    }
}
