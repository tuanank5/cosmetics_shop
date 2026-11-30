package com.beautyshop.dto;

import static org.assertj.core.api.Assertions.assertThat;
import com.beautyshop.dto.AnhTheSanPham_Dto.NguonAnh;
import java.util.List;
import org.junit.jupiter.api.Test;

class AnhTheSanPhamTest {
    private NguonAnh anh(String ten) { return new NguonAnh("/img/products/" + ten + ".webp", ten); }

    @Test
    void motAnhDuocGhiRoLaBaKhungCatCungNguon() {
        var ketQua = AnhTheSanPham_Dto.tu(List.of(anh("mot")));
        assertThat(ketQua.chuThich()).isEqualTo("3 khung cắt từ cùng một ảnh");
        assertThat(ketQua.khungAnh()).extracting(AnhTheSanPham_Dto.KhungAnh::url)
            .containsExactly(anh("mot").url(), anh("mot").url(), anh("mot").url());
        assertThat(ketQua.khungAnh()).extracting(AnhTheSanPham_Dto.KhungAnh::kieuCat).containsExactly(0, 1, 2);
    }

    @Test
    void haiAnhGiuCaHaiVaChiThemMotKhungCat() {
        var ketQua = AnhTheSanPham_Dto.tu(List.of(anh("mot"), anh("hai")));
        assertThat(ketQua.chuThich()).isEqualTo("2 ảnh biến thể · 1 khung cắt");
        assertThat(ketQua.khungAnh()).extracting(AnhTheSanPham_Dto.KhungAnh::url)
            .containsExactly(anh("mot").url(), anh("hai").url(), anh("mot").url());
        assertThat(ketQua.khungAnh()).extracting(AnhTheSanPham_Dto.KhungAnh::kieuCat).containsExactly(0, 0, 1);
    }

    @Test
    void baAnhDauTienPhanBietUrlVaKhongTuNhanLaBaGocChup() {
        var ketQua = AnhTheSanPham_Dto.tu(List.of(anh("mot"), anh("mot"), anh("hai"), anh("ba"), anh("bon")));
        assertThat(ketQua.chuThich()).isEqualTo("Ảnh các biến thể sản phẩm");
        assertThat(ketQua.khungAnh()).extracting(AnhTheSanPham_Dto.KhungAnh::url)
            .containsExactly(anh("mot").url(), anh("hai").url(), anh("ba").url());
        assertThat(ketQua.khungAnh()).extracting(AnhTheSanPham_Dto.KhungAnh::kieuCat).containsOnly(0);
        assertThat(ketQua.coAnhMinhHoa(java.util.Set.of(anh("hai").url()))).isTrue();
        assertThat(ketQua.coAnhMinhHoa(null)).isFalse();
    }

    @Test
    void thieuAnhKhongSinhUrlGiaHayPanelRong() {
        assertThat(AnhTheSanPham_Dto.tu(List.of(new NguonAnh(null, ""), new NguonAnh(" ", "")))).isNull();
    }
}
