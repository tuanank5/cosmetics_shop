package com.beautyshop.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import com.beautyshop.repository.CuaHang_Repository;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;

class AnhTheSanPhamServiceTest {
    private final CuaHang_Repository repository = mock(CuaHang_Repository.class);
    private final AnhTheSanPham_Service service = new AnhTheSanPham_Service(repository, "./assets-raw/products", new com.fasterxml.jackson.databind.ObjectMapper());

    AnhTheSanPhamServiceTest() throws java.io.IOException {}

    @Test
    void docTheoLoLoaiMaTrungVaKhongCongKhaiUrlNgoaiNguonChoPhep() {
        when(repository.timAnhThe(List.of(7L, 8L))).thenReturn(List.of(
            anh(7L, "/product-images/DEMO-001/main.png"),
            anh(7L, "https://external.invalid/private.png"),
            anh(8L, "/img/products/fixture.webp")));
        var ketQua = service.anhThe(Arrays.asList(7L, 7L, null, 8L));
        assertThat(ketQua).containsOnlyKeys(7L, 8L);
        assertThat(ketQua.get(7L).khungAnh()).allMatch(a -> a.url().equals("/product-images/DEMO-001/main.png"));
        verify(repository).timAnhThe(List.of(7L, 8L));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void boAnhTheoSkuThucCuaBienThe() {
        var bienThe = mock(CuaHang_Repository.AnhThe.class);
        when(bienThe.getMaSanPham()).thenReturn(900L);
        when(bienThe.getSku()).thenReturn("DEMO-026-B");
        String base = "/product-images/DEMO-026-B/";
        when(bienThe.getUrlHinhAnh()).thenReturn(base + "main.png");
        when(repository.timAnhThe(List.of(900L))).thenReturn(List.of(bienThe));
        var card = service.anhThe(List.of(900L)).get(900L);
        assertThat(card.anhChinh()).isEqualTo(base + "main.png");
        assertThat(card.khungAnh()).extracting(k -> k.url())
            .containsExactly(base + "front.png", base + "side.png", base + "detail.png");
        verify(repository).timAnhThe(List.of(900L));
        verifyNoMoreInteractions(repository);
    }

    @Test
    void trangRongKhongTruyVanVaLoiAnhChoPhepTemplateGiuAnhChinh() {
        assertThat(service.anhThe(List.of())).isEmpty();
        verifyNoInteractions(repository);
        when(repository.timAnhThe(List.of(7L))).thenThrow(new DataAccessResourceFailureException("fixture"));
        assertThat(service.anhThe(List.of(7L))).isEmpty();
    }

    private CuaHang_Repository.AnhThe anh(long ma, String url) {
        return new CuaHang_Repository.AnhThe() {
            public Long getMaSanPham() { return ma; }
            public String getSku() { return "FIXTURE-" + ma; }
            public String getTenBienThe() { return "Biến thể kiểm thử"; }
            public String getAnhGoc() { return url; }
        };
    }
}
