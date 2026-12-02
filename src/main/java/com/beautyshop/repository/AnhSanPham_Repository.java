package com.beautyshop.repository;

import com.beautyshop.model.AnhSanPham;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface AnhSanPham_Repository extends JpaRepository<AnhSanPham, Long> {
    List<AnhSanPham> findAllBySanPhamMaSanPhamOrderByThuTu(long maSanPham);

    boolean existsByUrlHinhAnh(String urlHinhAnh);

    @Modifying
    @Query("delete from AnhSanPham a where a.sanPham.maSanPham = :maSanPham")
    void xoaThuVien(long maSanPham);
}
