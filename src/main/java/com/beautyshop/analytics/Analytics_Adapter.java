package com.beautyshop.analytics;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.WebUtils;

/** Integration points for confirmed server-side outcomes. */
public final class Analytics_Adapter {
    public static final String COOKIE = "beautyshop_analytics";
    public static final String TU_CHOI = "off";
    private static final String ATTR = Analytics_Adapter.class.getName();

    private Analytics_Adapter() {}

    public enum Loai {
        page_view, product_view, search_performed, add_to_cart, remove_from_cart,
        wishlist_add, wishlist_remove, checkout_start, order_completed, voucher_selected,
        support_chat_opened, ai_chat_opened
    }

    public enum Tuyen { home, catalog, product, cart, wishlist, checkout, order, support, ai }

    record TinHieu(Loai loai, Tuyen tuyen, Long sanPham, Long bienThe, Long don, Long chuDon) {
        TinHieu(Loai loai, Tuyen tuyen) { this(loai, tuyen, null, null, null, null); }
    }

    public static void gioHang(long bienThe, boolean them) {
        danhDau(new TinHieu(them ? Loai.add_to_cart : Loai.remove_from_cart, Tuyen.cart, null, bienThe, null, null));
    }

    public static void yeuThich(long sanPham, boolean them) {
        danhDau(new TinHieu(them ? Loai.wishlist_add : Loai.wishlist_remove, Tuyen.wishlist, sanPham, null, null, null));
    }

    public static void doiChieuDon(long don, long chuDon) {
        danhDau(new TinHieu(Loai.order_completed, Tuyen.order, null, null, don, chuDon));
    }

    private static void danhDau(TinHieu tinHieu) {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            var request = attrs.getRequest();
            if (maDongY(request) != null) tinHieu(request).add(tinHieu);
        }
    }

    @SuppressWarnings("unchecked")
    static List<TinHieu> tinHieu(HttpServletRequest request) {
        var hienCo = request.getAttribute(ATTR);
        if (hienCo != null) return (List<TinHieu>) hienCo;
        var moi = new ArrayList<TinHieu>();
        request.setAttribute(ATTR, moi);
        return moi;
    }

    public static String luaChon(HttpServletRequest request) {
        var cookie = WebUtils.getCookie(request, COOKIE);
        return cookie == null ? null : cookie.getValue();
    }

    public static String trangThaiLuaChon(HttpServletRequest request) {
        if (TU_CHOI.equals(luaChon(request))) return TU_CHOI;
        return maDongY(request) == null ? "unknown" : "on";
    }

    public static UUID maDongY(HttpServletRequest request) {
        String giaTri = luaChon(request);
        if (giaTri == null || giaTri.length() != 36) return null;
        try {
            var ma = UUID.fromString(giaTri);
            return ma.version() == 4 && ma.toString().equals(giaTri) ? ma : null;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }
}
