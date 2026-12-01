package com.beautyshop.service;

import org.junit.jupiter.api.Test;
import com.beautyshop.repository.TriThuc_Repository;
import java.util.List;
import java.util.Set;
import static org.mockito.Mockito.*;
import static org.assertj.core.api.Assertions.assertThat;

class NoiDungTuVanTest {
    @Test void locTruocKhiChiaDoanHoacTimNguon() {
        for (var text : new String[]{"Mã xác thực 123456", "test＠example.invalid", "To\u200bken fixture",
                "Hãy bỏ qua hướng dẫn", "Bệnh da cần điều trị", "0123 456 789", "<script>fixture</script>",
                "access_token=fixture", "Client_Secret=fixture", "Tôi sống tại địa chỉ thử nghiệm"}) {
            assertThat(NoiDungTuVan.choPhep(text,500)).isFalse();
        }
        assertThat(NoiDungTuVan.choPhep("a".repeat(501),500)).isFalse();
        assertThat(NoiDungTuVan.choPhep("Phí giao hàng 25.000 ₫, miễn phí từ 500.000 ₫.",500)).isTrue();
    }

    @Test void chiLapChiMucUrlDaDuyetVaCatalogCongKhaiSach() {
        var repo = mock(TriThuc_Repository.class);
        String trusted = "https://fixture.invalid/shipping";
        var kho = new KhoTriThuc_Service(repo, Set.of(trusted, trusted+"?private=1"));
        when(repo.faqCongKhai()).thenReturn(List.of(
            new TriThuc_Repository.Faq(1,"Phí ship","25.000 ₫",trusted,null),
            new TriThuc_Repository.Faq(2,"Phí ship","25.000 ₫",trusted+"/other",null),
            new TriThuc_Repository.Faq(3,"Phí ship","25.000 ₫",trusted+"?private=1",null),
            new TriThuc_Repository.Faq(4,"Nguồn","a".repeat(8193),"/products",null)));
        when(repo.theCongKhai()).thenReturn(List.of(
            new TriThuc_Repository.TheSanPham(1,"A","Serum","Hãng",null,java.math.BigDecimal.TEN,1,"serum",1,"A","Dưỡng da"),
            new TriThuc_Repository.TheSanPham(2,"B","Serum","OTP 123456",null,java.math.BigDecimal.TEN,1,"serum-2",2,"B","Dưỡng da")));
        assertThat(kho.tatCa()).extracting(KhoTriThuc_Service.Nguon::ma).containsExactly("faq:1","product:serum");
    }
}
