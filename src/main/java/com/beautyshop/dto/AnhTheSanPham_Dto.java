package com.beautyshop.dto;

import java.util.List;
import java.util.Set;

/** Presentation only: a crop never claims to be another photograph or SKU selection. */
public record AnhTheSanPham_Dto(List<KhungAnh> khungAnh, String chuThich, String anhChinh) {
    public AnhTheSanPham_Dto {
        khungAnh = List.copyOf(khungAnh);
    }

    public AnhTheSanPham_Dto(List<KhungAnh> khungAnh, String chuThich) {
        this(khungAnh, chuThich, null);
    }

    public static AnhTheSanPham_Dto boAnhSku(NguonAnh nguon) {
        String base = "/product-images/" + nguon.sku() + "/";
        return new AnhTheSanPham_Dto(List.of(
            new KhungAnh(base + "front.png", "Chính diện", nguon.moTa(), 0),
            new KhungAnh(base + "side.png", "Góc nghiêng", nguon.moTa(), 0),
            new KhungAnh(base + "detail.png", "Chi tiết", nguon.moTa(), 0)),
            "Ba khung hình sản phẩm", nguon.url());
    }

    public static AnhTheSanPham_Dto tu(List<NguonAnh> nguon) {
        var anh = nguon.stream().filter(a -> a.url() != null && !a.url().isBlank())
            .collect(java.util.stream.Collectors.toMap(NguonAnh::url, a -> a, (a, b) -> a,
                java.util.LinkedHashMap::new)).values().stream().limit(3).toList();
        if (anh.isEmpty()) return null;
        if (anh.size() == 1) {
            String url = anh.getFirst().url();
            return new AnhTheSanPham_Dto(List.of(
                new KhungAnh(url, "Toàn ảnh", anh.getFirst().moTa(), 0),
                new KhungAnh(url, "Cắt giữa", "Cắt giữa cùng ảnh chính", 1),
                new KhungAnh(url, "Cắt phải", "Cắt phải cùng ảnh chính", 2)),
                "3 khung cắt từ cùng một ảnh");
        }
        var khung = new java.util.ArrayList<KhungAnh>();
        for (int i = 0; i < anh.size(); i++) {
            String nhan = "Ảnh " + (i + 1);
            khung.add(new KhungAnh(anh.get(i).url(), nhan, anh.get(i).moTa(), 0));
        }
        if (anh.size() == 2) khung.add(new KhungAnh(anh.getFirst().url(), "Cắt ảnh 1", "Khung cắt từ ảnh 1", 1));
        return new AnhTheSanPham_Dto(khung, anh.size() == 2
            ? "2 ảnh biến thể · 1 khung cắt" : "Ảnh các biến thể sản phẩm");
    }

    public boolean coAnhMinhHoa(Set<String> url) {
        return url != null && ((anhChinh != null && url.contains(anhChinh)) || khungAnh.stream().anyMatch(khung -> url.contains(khung.url())));
    }

    public record NguonAnh(String url, String moTa, String sku) {
        public NguonAnh(String url, String moTa) { this(url, moTa, null); }
    }
    public record KhungAnh(String url, String nhan, String moTa, int kieuCat) {}
}
