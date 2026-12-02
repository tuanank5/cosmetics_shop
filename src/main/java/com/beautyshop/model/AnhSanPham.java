package com.beautyshop.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "anh_san_pham")
public class AnhSanPham {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ma_anh_san_pham")
    private Long maAnhSanPham;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ma_san_pham", nullable = false)
    private SanPham sanPham;

    @Column(name = "url_hinh_anh", nullable = false, length = 255)
    private String urlHinhAnh;

    @Column(name = "thu_tu", nullable = false)
    private int thuTu;

    @Column(name = "anh_chinh", nullable = false)
    private boolean anhChinh;

    protected AnhSanPham() {}

    public AnhSanPham(SanPham sanPham, String urlHinhAnh, int thuTu, boolean anhChinh) {
        this.sanPham = sanPham;
        this.urlHinhAnh = urlHinhAnh;
        this.thuTu = thuTu;
        this.anhChinh = anhChinh;
    }

    public String getUrlHinhAnh() { return urlHinhAnh; }
    public boolean isAnhChinh() { return anhChinh; }
}
