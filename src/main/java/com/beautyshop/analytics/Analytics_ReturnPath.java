package com.beautyshop.analytics;

/** Only concrete storefront paths; no scheme, encoding, query, fragment or redirect endpoint. */
final class Analytics_ReturnPath {
    private Analytics_ReturnPath() {}

    static String valid(String path) {
        if(path==null || path.length()>300)return null;
        return path.matches("/(?:products(?:/[a-z0-9]+(?:-[a-z0-9]+)*)?|cart|checkout|chat|orders(?:/[1-9][0-9]*)?|account(?:/(?:wishlist|addresses|security|notifications|returns))?|shop/(?:about|contact|buying|payment|warranty|shipping|returns|privacy|terms|faq))?")
            ? path : null;
    }
}
