package com.beautyshop.config;

import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public record LienHeCuaHang(String dienThoai, String email, String zalo, String facebook, String instagram, String messenger, String diaChi, String googleMaps) {
    private static final Pattern SO_DIEN_THOAI = Pattern.compile("\\+?[0-9][0-9 .()-]{6,23}");
    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._+-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+");

    public LienHeCuaHang(String dienThoai, String email, String zalo, String facebook, String instagram) {
        this(dienThoai, email, zalo, facebook, instagram, "", "", "");
    }

    public LienHeCuaHang(String dienThoai, String email, String zalo, String facebook, String instagram,
                         String messenger, String diaChi) {
        this(dienThoai, email, zalo, facebook, instagram, messenger, diaChi, "");
    }

    public LienHeCuaHang {
        dienThoai = dienThoai.strip();
        dienThoai = SO_DIEN_THOAI.matcher(dienThoai).matches()
            && dienThoai.replaceAll("[^0-9]", "").matches("[0-9]{8,15}") ? dienThoai : null;
        email = email.strip();
        email = EMAIL.matcher(email).matches() ? email : null;
        zalo = trangMangXaHoi(zalo, "zalo.me");
        facebook = trangMangXaHoi(facebook, "facebook.com", "www.facebook.com", "m.facebook.com");
        instagram = trangMangXaHoi(instagram, "instagram.com", "www.instagram.com");
        messenger = trangMangXaHoi(messenger, "m.me");
        googleMaps = lienKetBanDo(googleMaps);
        diaChi = diaChi.isBlank() ? null : diaChi.strip();
    }

    public String goiDien() { return dienThoai == null ? null : "tel:" + dienThoai.replaceAll("[^+0-9]", ""); }
    public String guiEmail() { return email == null ? null : "mailto:" + email; }

    private static String lienKetBanDo(String url) {
        String link = trangMangXaHoi(url, "maps.app.goo.gl", "google.com", "www.google.com", "maps.google.com",
                "google.com.vn", "www.google.com.vn");
        if (link == null) return null;
        URI uri = URI.create(link);
        if ("maps.app.goo.gl".equalsIgnoreCase(uri.getHost())) {
            return uri.getPath().matches("/[A-Za-z0-9_-]+/?") ? link : null;
        }
        String path = uri.getPath();
        if (path.matches("/maps/(place|dir)/.+")) return link;
        if (path.matches("/maps/(search|dir)/?") && uri.getRawQuery() != null
                && uri.getRawQuery().matches("(?:.*&)?(?:query|destination)=[^&]+(?:&.*)?")) return link;
        return null;
    }

    private static String trangMangXaHoi(String url, String... domains) {
        try {
            URI diaChi = URI.create(url.strip());
            if (!"https".equalsIgnoreCase(diaChi.getScheme()) || diaChi.getHost() == null || diaChi.getUserInfo() != null
                    || (diaChi.getPort() != -1 && diaChi.getPort() != 443)) return null;
            String host = diaChi.getHost().toLowerCase(Locale.ROOT);
            String path = diaChi.getPath();
            if (!List.of(domains).contains(host) || path == null || path.replace("/", "").isBlank()) return null;
            if (host.endsWith("facebook.com") && (path.startsWith("/l.php") || path.startsWith("/flx/"))) return null;
            return diaChi.toASCIIString();
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }
}
