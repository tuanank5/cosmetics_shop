package com.beautyshop.service;

import com.beautyshop.service.KhoTriThuc_Service.SanPham;
import java.math.BigDecimal;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

record NhuCauTuVan(String text, Set<LoaiDa> loaiDa, Set<CongDung> congDung, boolean deNoiMun, boolean hieuQuaVoiMun,
                   NganSach nganSach, boolean thieuChungCu) {
    private static final String SO_TIEN = "([0-9]{1,3}(?:[.,][0-9]{3})+|[0-9]+(?:[.,][0-9]+)?)";
    private static final String DON_VI = "(trieu|nghin|ngan|vnd|dong|tr|k|₫|d)?";
    private static final Pattern MUC_GIA = Pattern.compile("(?:^|\\s)(khong qua|toi da|duoi|thap hon|tam|khoang|"
        + "ngan sach|tren|cao hon|it nhat|toi thieu)\\s+"
        + SO_TIEN + "\\s*" + DON_VI + "(?!\\w|[.,]\\d)");
    private static final Pattern GIA_CO_DON_VI = Pattern.compile("(?:^|\\s)" + SO_TIEN + "\\s*"
        + DON_VI.replace("?", "") + "(?!\\w|[.,]\\d)");
    private static final Pattern KHOANG_GIA = Pattern.compile("\\btu\\s+" + SO_TIEN + "\\s*" + DON_VI
        + "\\s+(?:den|toi)\\s+" + SO_TIEN + "\\s*" + DON_VI + "(?!\\w|[.,]\\d)");
    private static final Pattern THIEU_CHUNG_CU = Pattern.compile("\\b(tri tham|"
        + "kiem dau|giam dau|chong lao hoa|duong sang|lam sang|trang da|phuc hoi|se khit|"
        + "khong (?:chua|co mui|mui|huong lieu|con|danh cho|phu hop)|"
        + "thanh phan|quy trinh|routine|chong gau|tri nam|giam nam|di ung|usd|eur)\\b");
    private static final Pattern CHUA_THANH_PHAN = Pattern.compile("(?iu)\\bchứa\\s+\\p{L}|\\bchua (?:retinol|niacinamide|"
        + "ceramide[s]?|acid|vitamin|salicylic|benzoyl|paraben|huong lieu)\\b");

    static NhuCauTuVan doc(String cauHoi) {
        String text = tu(cauHoi);
        String tien = NoiDungTuVan.chuanHoa(cauHoi).replaceAll("(?U)\\s+", " ");
        var nganSach = docGia(tien);
        boolean thieuChungCu = THIEU_CHUNG_CU.matcher(text).find()
            || CHUA_THANH_PHAN.matcher(cauHoi).find() || cauHoi.contains("$")
            || nganSach == null && coCum(text, "ngan sach", "toi da", "duoi muc", "trong tam gia", "gia re");
        boolean hieuQuaVoiMun = coCum(text, "tri mun", "giam mun", "het mun", "chong mun", "khong gay mun", "khong sinh mun");
        return new NhuCauTuVan(text, nhanLoai(text), java.util.Arrays.stream(CongDung.values())
            .filter(nhom -> coCum(text, nhom.tuKhoa)).collect(Collectors.toUnmodifiableSet()),
            coCum(text, "de noi mun", "hay noi mun", "de bi noi mun", "de bi mun", "da mun", "da bi mun", "mun an", "da dau mun"), hieuQuaVoiMun,
            nganSach, thieuChungCu);
    }

    String embedding(String cauHoi) {
        if (loaiDa.isEmpty() && congDung.isEmpty()) return cauHoi;
        return cauHoi + "\nLoại da: " + String.join(", ", loaiDa.stream().sorted().map(da -> da.nhan).toList())
            + ". Danh mục: " + String.join(", ", congDung.stream().sorted().map(nhom -> nhom.nhan).toList());
    }

    boolean coTieuChi() { return !loaiDa.isEmpty() || !congDung.isEmpty() || nganSach != null || deNoiMun || hieuQuaVoiMun; }

    String loaiTieuChi() {
        var loai = new java.util.ArrayList<String>();
        if (!loaiDa.isEmpty() || deNoiMun) loai.add("skin");
        if (!congDung.isEmpty()) loai.add("use");
        if (nganSach != null) loai.add("budget");
        return loai.isEmpty() ? thieuChungCu ? "unsupported" : "faq_or_other" : String.join("+", loai);
    }

    boolean dungSku(SanPham sp) { return coCum(text, tu(sp.the().sku())); }

    boolean dungTen(SanPham sp) {
        String ten = tu(sp.the().name());
        return text.equals(ten) || coCum(text, tu(sp.the().brand()) + " " + ten)
            || ten.contains(" ") && coCum(text, ten);
    }

    boolean dungThuongHieu(SanPham sp) { return coCum(text, tu(sp.the().brand())); }

    static String boTen(String cauHoi, String ten) {
        String pattern = String.join("[^a-z0-9]+", tu(ten).split(" "));
        return NoiDungTuVan.chuanHoa(cauHoi.replaceAll("(?iu)\\bchứa\\s+\\p{L}+", "thành phần"))
            .replaceFirst("\\b" + pattern + "\\b", " ");
    }

    String lyDoLoai(SanPham sp, boolean traCuu) {
        String da = tu(java.util.Objects.toString(sp.the().skin(), ""));
        var nhomDa = nhanLoai(da);
        if ((!loaiDa.isEmpty() && (!nhomDa.containsAll(loaiDa) || coCum(da, "khong", "tru", "tranh")))
                || deNoiMun && loaiDa.isEmpty() && !coCum(tu(java.util.Objects.toString(sp.the().concerns(),"")),
                    "da de noi mun", "da hay noi mun", "da mun")) {
            return "skin_evidence";
        }
        if (!congDung.isEmpty() && (congDung.size() != 1 || congDung.stream().noneMatch(nhom -> nhom.khopDanhMuc(sp.danhMuc())))) {
            return "category_evidence";
        }
        String mucVaTen = tu(sp.danhMuc() + " " + sp.the().name());
        if (coCum(text, "tay trang") && !coCum(mucVaTen, "tay trang", "micellar", "cleansing balm", "cleansing oil")
                || coCum(text, "sua rua mat", "rua mat") && !coCum(mucVaTen, "sua rua mat", "rua mat", "face wash", "facial cleanser")) {
            return "product_type_evidence";
        }
        if (nganSach != null && !nganSach.chapNhan(sp.the().priceVnd())) return "budget";
        if (thieuChungCu || hieuQuaVoiMun && loaiDa.isEmpty()) return "unsupported_claim";
        if (sp.the().availability() <= 0 && (!traCuu || coTieuChi())) return "stock";
        return null;
    }

    String lyDo(SanPham sp) {
        var lyDo = new java.util.ArrayList<String>();
        if (!loaiDa.isEmpty() || deNoiMun) lyDo.add("Loại da trong catalog: " + sp.the().skin());
        if (!congDung.isEmpty()) lyDo.add("Danh mục: " + sp.danhMuc());
        if (nganSach != null) lyDo.add("Giá biến thể nằm trong ngân sách");
        return lyDo.isEmpty() ? "Khớp tên sản phẩm hoặc SKU bạn hỏi." : String.join(". ", lyDo) + ".";
    }

    private static Set<LoaiDa> nhanLoai(String text) {
        return java.util.Arrays.stream(LoaiDa.values()).filter(da -> coCum(text, da.tuKhoa))
            .collect(Collectors.toUnmodifiableSet());
    }

    private static boolean coCum(String text, String... cum) {
        String words = " " + text + " ";
        return java.util.Arrays.stream(cum).anyMatch(value -> !value.isBlank() && words.contains(" " + value + " "));
    }

    static String tu(String text) {
        return NoiDungTuVan.chuanHoa(text).replaceAll("[^a-z0-9]+", " ").strip();
    }

    private static NganSach docGia(String text) {
        var khoang = KHOANG_GIA.matcher(text);
        if (khoang.find()) {
            String donVi = khoang.group(2) == null ? khoang.group(4) : khoang.group(2);
            String donViDen = khoang.group(4) == null ? donVi : khoang.group(4);
            return new NganSach(tien(khoang.group(1), donVi), tien(khoang.group(3), donViDen), false, false);
        }
        var muc = MUC_GIA.matcher(text);
        if (muc.find()) {
            BigDecimal gia = tien(muc.group(2), muc.group(3));
            return switch (muc.group(1)) {
                case "tren", "cao hon" -> new NganSach(gia, null, true, false);
                case "it nhat", "toi thieu" -> new NganSach(gia, null, false, false);
                case "duoi", "thap hon" -> new NganSach(BigDecimal.ZERO, gia, false, true);
                default -> new NganSach(BigDecimal.ZERO, gia, false, false);
            };
        }
        if (coCum(tu(text), "tren", "hon", "it nhat", "toi thieu", "tu", "den")) return null;
        var gia = GIA_CO_DON_VI.matcher(text);
        return gia.find() ? new NganSach(BigDecimal.ZERO, tien(gia.group(1), gia.group(2)), false, false) : null;
    }

    private static BigDecimal tien(String so, String donVi) {
        String unit = donVi == null ? "" : donVi;
        int heSo = switch (unit) {
            case "k", "nghin", "ngan" -> 1000;
            case "tr", "trieu" -> 1_000_000;
            default -> 1;
        };
        String gia = heSo == 1 && so.matches("[0-9]{1,3}(?:[.,][0-9]{3})+")
            ? so.replaceAll("[.,]", "") : so.replace(',', '.');
        if (gia.indexOf('.') != gia.lastIndexOf('.')) gia = gia.replace(".", "");
        return new BigDecimal(gia).multiply(BigDecimal.valueOf(heSo));
    }

    record NganSach(BigDecimal tu, BigDecimal den, boolean tren, boolean duoi) {
        boolean chapNhan(BigDecimal gia) {
            return (tren ? gia.compareTo(tu) > 0 : gia.compareTo(tu) >= 0)
                && (den == null || (duoi ? gia.compareTo(den) < 0 : gia.compareTo(den) <= 0));
        }
    }

    enum LoaiDa {
        DAU("da dầu", "da dau", "da nhon", "mat do dau", "mat hay do dau", "da bong dau", "hay do dau", "nhanh bong nhon", "mat nhieu dau", "da nhieu dau", "oily skin"),
        KHO("da khô", "da kho", "da thieu am", "da kho rap", "da bong troc", "dry skin"),
        NHAY_CAM("da nhạy cảm", "nhay cam", "da de kich ung", "da de bi kich ung", "da man cam", "sensitive skin"),
        HON_HOP("da hỗn hợp", "da hon hop", "combination skin"),
        THUONG("da thường", "da thuong", "normal skin");

        final String nhan;
        final String[] tuKhoa;
        LoaiDa(String nhan, String... tuKhoa) { this.nhan = nhan; this.tuKhoa = tuKhoa; }
    }

    enum CongDung {
        LAM_SACH("làm sạch", "lam sach", "sua rua mat", "rua mat", "tay trang", "cleanser"),
        DUONG_AM("dưỡng ẩm", "duong am", "cap am", "giu am", "kem duong", "moisturizer"),
        CHONG_NANG("chống nắng", "chong nang", "bao ve da khoi nang", "sunscreen"),
        TINH_CHAT("tinh chất", "tinh chat", "serum");

        final String nhan;
        final String[] tuKhoa;
        CongDung(String nhan, String... tuKhoa) { this.nhan = nhan; this.tuKhoa = tuKhoa; }
        boolean khopDanhMuc(String danhMuc) { return coCum(tu(danhMuc), tuKhoa); }
    }
}
