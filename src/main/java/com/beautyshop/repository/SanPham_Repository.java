
package com.beautyshop.repository;

import com.beautyshop.dto.MucCatalogAdmin;
import com.beautyshop.model.SanPham;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SanPham_Repository
        extends DanhMucSanPhamThuongHieu_Repository<SanPham> {

    boolean existsByUrlAnhDaiDien(String urlAnhDaiDien);

    @EntityGraph(attributePaths = {"thuongHieu", "danhMuc", "anhSanPham"})
    @Query("select s from SanPham s where s.maSanPham = :ma")
    Optional<SanPham> timBieuMau(long ma);

    String LOC = """
        where (:q = '' or lower(s.tenSanPham) like :q escape '!' or lower(s.duongDan) like :q escape '!')
          and (:active is null or s.dangHoatDong = :active)
          and (:category is null or d.maDanhMuc = :category)
          and (:brand is null or t.maThuongHieu = :brand)
        """;

    @Query(value = """
        select new com.beautyshop.dto.MucCatalogAdmin(s.maSanPham, s.maHienThi, s.tenSanPham, s.duongDan, s.dangHoatDong,
               d.tenDanhMuc, t.tenThuongHieu, count(b), coalesce(max(a.urlHinhAnh), s.urlAnhDaiDien, min(b.urlHinhAnh)))
        from SanPham s join s.danhMuc d join s.thuongHieu t left join BienTheSanPham b on b.sanPham = s
        left join AnhSanPham a on a.sanPham = s and a.anhChinh = true
        """ + LOC + """
        group by s.maSanPham, s.maHienThi, s.tenSanPham, s.duongDan, s.dangHoatDong, d.tenDanhMuc, t.tenThuongHieu, s.urlAnhDaiDien
        order by s.tenSanPham, s.maSanPham
        """, countQuery = """
        select count(s) from SanPham s join s.danhMuc d join s.thuongHieu t
        """ + LOC)
    Page<MucCatalogAdmin> docTrangAdmin(String q, Boolean active, Long category, Long brand, Pageable pageable);

    default Page<MucCatalogAdmin> danhSachAdmin(String q, Boolean active, Long category, Long brand, Pageable pageable) {
        return docTrangAdmin(q, active, category, brand, pageable)
            .map(muc -> new MucCatalogAdmin(muc.ma(), muc.maHienThi(), muc.ten(), muc.duongDan(), muc.dangHoatDong(), muc.danhMuc(),
                muc.thuongHieu(), muc.soBienThe(), AnhBienTheHienThi.anhSanPhamHopLe(muc.urlHinhAnh())));
    }

    Optional<SanPham> findByDuongDan(String duongDan);

    @Query("""
        select s.duongDan as slug, s.tenSanPham as ten, s.maHienThi as ma
        from SanPham s where s.duongDan in :duongDan
        """)
    List<MucDaCo> timDuongDanDaCo(Collection<String> duongDan);

    interface MucDaCo {
        String getSlug();
        String getTen();
        String getMa();
    }
}
