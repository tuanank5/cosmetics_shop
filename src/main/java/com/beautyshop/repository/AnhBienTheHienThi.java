package com.beautyshop.repository;

import java.util.regex.Pattern;

final class AnhBienTheHienThi {
    private static final Pattern ANH_SKU = Pattern.compile(
        "/uploads/sku/[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}\\.(?:jpg|png)"
            + "|/product-images/DEMO-[0-9]{3}(?:-[A-Z])?/(?:main|front|side|detail)\\.png"
            + "|/img/products/[a-z0-9](?:[a-z0-9-]{0,98}[a-z0-9])?\\.(?:webp|jpg|png)");
    private static final Pattern ANH_SAN_PHAM = Pattern.compile("/uploads/product/[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}\\.(?:jpg|png)");

    private AnhBienTheHienThi() {}

    static String hopLe(String url) {
        return url != null && ANH_SKU.matcher(url).matches() ? url : null;
    }

    static String anhSanPhamHopLe(String url) {
        return url != null && ANH_SAN_PHAM.matcher(url).matches() ? url : hopLe(url);
    }
}
