package com.beautyshop.service;

import com.beautyshop.repository.TriThuc_Repository;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
class KhoTriThuc_Service {
    private static final Set<String> LINK_NOI_BO = Set.of("/checkout", "/account/returns", "/account/addresses",
        "/products", "/cart", "/register", "/login");

    private final TriThuc_Repository repository;
    private final Set<String> nguonHttps;
    KhoTriThuc_Service(TriThuc_Repository repository,
            @org.springframework.beans.factory.annotation.Value("${app.ai.trusted-faq-urls:}") Set<String> nguonHttps) {
        this.repository = repository;
        this.nguonHttps = nguonHttps;
    }

    public List<Nguon> faq() {
        return repository.faqCongKhai().stream().filter(faq -> hopLe(faq.url()))
            .filter(faq -> NoiDungTuVan.choPhep(faq.cauHoi(), 600) && NoiDungTuVan.choPhep(faq.cauTraLoi(), 8192))
            .map(faq -> new Nguon("faq:" + faq.ma(), faq.cauHoi(), faq.cauTraLoi(), faq.url(), faq.ngayCapNhat(), null))
            .toList();
    }

    public List<Nguon> tatCa() {
        return Stream.concat(Stream.concat(faq().stream(), sanPham(repository.theCongKhai()).stream()
            .map(SanPham::nguon)), daDuyet().stream()).toList();
    }

    List<Nguon> daDuyet() {
        return duLieuDaDuyet().stream()
            .map(k -> new Nguon("product:" + k.slug() + ":" + k.truong(), k.ten(),
                k.truong() + ": " + k.noiDung(), k.url(), null, k.slug())).toList();
    }

    List<TriThuc_Repository.KienThuc> duLieuDaDuyet() {
        return repository.daDuyet().stream().filter(k -> NoiDungTuVan.choPhep(k.noiDung(),4000)).toList();
    }

    List<SanPham> sanPham(List<TriThuc_Repository.TheSanPham> cards) {
        var danhMuc = repository.sanPhamCongKhai().stream().collect(java.util.stream.Collectors.toMap(
            TriThuc_Repository.SanPham::slug, TriThuc_Repository.SanPham::danhMuc));
        return cards.stream()
            .filter(sp -> sp.slug().matches("[a-z0-9]+(?:-[a-z0-9]+)*"))
            .map(sp -> {
                String nhom = danhMuc.getOrDefault(sp.slug(), "");
                String noiDung = "Sản phẩm " + sp.name() + " thuộc thương hiệu " + sp.brand()
                    + (nhom.isBlank() ? "" : ". Danh mục: " + nhom);
                return new SanPham(sp, nhom, new Nguon("product:" + sp.slug(), sp.name(), noiDung,
                    "/products/" + sp.slug(), null, sp.slug()));
            })
            .filter(sp -> NoiDungTuVan.choPhep(sp.nguon().noiDung(), 8192)
                && NoiDungTuVan.choPhep(sp.the().slug(), 255)
                && NoiDungTuVan.choPhep(sp.the().variant(), 255))
            .toList();
    }

    private boolean hopLe(String url) {
        if (url == null || url.isBlank()) return false;
        if (LINK_NOI_BO.contains(url)) {
            return true;
        }
        try {
            var uri = URI.create(url);
            return nguonHttps.contains(url) && "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                && uri.getUserInfo() == null && uri.getQuery() == null && uri.getFragment() == null
                && NoiDungTuVan.choPhep(uri.getPath().isEmpty() ? "/" : uri.getPath(), 1000);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    record Nguon(String ma, String tieuDe, String noiDung, String url, LocalDateTime capNhat, String slug) {}
    record SanPham(TriThuc_Repository.TheSanPham the, String danhMuc, Nguon nguon) {}
}
