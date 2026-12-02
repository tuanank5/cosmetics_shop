package com.beautyshop.service;

import com.beautyshop.fixture.CatalogWorkbook_Fixture;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CatalogXlsx_ReaderTest {
    private final CatalogXlsx_Reader reader = new CatalogXlsx_Reader();

    @Test
    void docMauTiengVietVaGiaNhapTheoDinhDangDiaPhuong() throws Exception {
        byte[] mau = new ClassPathResource("catalog-import/mau-nhap-san-pham.xlsx").getContentAsByteArray();
        var vi = reader.doc(CatalogWorkbook_Fixture.tep(mau));
        assertThat(vi.loi()).isEmpty();
        assertThat(vi.sanPham()).singleElement().satisfies(sp -> {
            assertThat(sp.ten()).isEqualTo("Son màu thử");
            assertThat(sp.slug()).isEqualTo("son-mau-thu");
        });
        assertThat(vi.bienThe()).hasSize(2);
        byte[] gia = CatalogWorkbook_Fixture.tao(
            List.<Object[]>of(CatalogWorkbook_Fixture.sp("sp1", "Dưỡng ẩm dịu nhẹ – Đỏ", 1, 2)),
            List.of(CatalogWorkbook_Fixture.bt("sp1", "bt1", "1.250.000,00 ₫"),
                CatalogWorkbook_Fixture.bt("sp1", "bt2", "1,250,000.00"),
                CatalogWorkbook_Fixture.bt("sp1", "bt3", "1 250 000 ₫"),
                CatalogWorkbook_Fixture.bt("sp1", "bt4", 1250000.0),
                CatalogWorkbook_Fixture.bt("sp1", "bt5", "12,50")));
        var daDoc = reader.doc(CatalogWorkbook_Fixture.tep(gia));
        assertThat(daDoc.sanPham().getFirst().slug()).isEqualTo("duong-am-diu-nhe-do");
        assertThat(daDoc.bienThe()).hasSize(4).allSatisfy(dong -> assertThat(dong.gia()).isEqualTo(new BigDecimal("1250000")));
        assertThat(daDoc.loi()).singleElement().satisfies(dong -> {
            assertThat(dong.dong()).isEqualTo(6);
            assertThat(dong.thongBao()).contains("Giá (VNĐ)");
        });
    }

    @Test
    void tuChoiSheetSaiCongThucVaQuaNhieuDong() throws Exception {
        try (var sach = new XSSFWorkbook()) {
            sach.createSheet("WRONG");
            var bytes = CatalogWorkbook_Fixture.bytes(sach);
            assertThatIllegalArgumentException().isThrownBy(() -> reader.doc(CatalogWorkbook_Fixture.tep(bytes)))
                .withMessageContaining("PRODUCTS");
        }
        byte[] formula = CatalogWorkbook_Fixture.tao(
            List.<Object[]>of(CatalogWorkbook_Fixture.sp("p", "Kem kiểm thử", 1, 2)),
            List.<Object[]>of(CatalogWorkbook_Fixture.bt("p", "v", new CatalogWorkbook_Fixture.CongThuc("1+1"))));
        var sai = reader.doc(CatalogWorkbook_Fixture.tep(formula));
        assertThat(sai.bienThe()).isEmpty();
        assertThat(sai.loi()).singleElement().satisfies(dong -> assertThat(dong.thongBao()).contains("công thức"));
        var quaNhieu = java.util.stream.IntStream.rangeClosed(1, 101)
            .mapToObj(i -> CatalogWorkbook_Fixture.sp("p" + i, "Kem " + i, 1, 2)).toList();
        var bytes = CatalogWorkbook_Fixture.tao(quaNhieu, List.of());
        assertThatIllegalArgumentException().isThrownBy(() -> reader.doc(CatalogWorkbook_Fixture.tep(bytes)))
            .withMessageContaining("100 dòng");
    }

    @Test
    void chanDungLuongMacroLienKetNgoaiVaDtd() throws Exception {
        assertThatIllegalArgumentException()
            .isThrownBy(() -> reader.doc(CatalogWorkbook_Fixture.tep(new byte[2 * 1024 * 1024 + 1])))
            .withMessageContaining("2 MiB");
        assertThatIllegalArgumentException().isThrownBy(() -> reader.doc(new MockMultipartFile(
            "file", "fixture.xlsm", CatalogWorkbook_Fixture.MIME, new byte[] {1})));
        assertKhongAnToan("xl/vbaProject.bin", "fixture", "macro");
        assertKhongAnToan("xl/sharedStrings.xml", "<sst>" + "A".repeat(300_000) + "</sst>", "giải nén");
        assertKhongAnToan("xl/workbook.xml", "<!DOCTYPE workbook [<!ENTITY example 'data'>]><workbook/>", "DTD");
        assertKhongAnToan("xl/_rels/workbook.xml.rels",
            "<Relationships><Relationship TargetMode='External' Target='https://example.invalid/'/></Relationships>",
            "liên kết ngoài");
    }

    private void assertKhongAnToan(String path, String text, String message) throws Exception {
        var output = new ByteArrayOutputStream();
        try (var zip = new ZipOutputStream(output)) {
            zip.putNextEntry(new ZipEntry(path));
            zip.write(text.getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        assertThatIllegalArgumentException().isThrownBy(() -> reader.doc(CatalogWorkbook_Fixture.tep(output.toByteArray())))
            .withMessageContaining(message);
    }
}
