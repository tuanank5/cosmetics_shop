package com.beautyshop.fixture;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.mock.web.MockMultipartFile;

public final class CatalogWorkbook_Fixture {
    public static final String MIME = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private CatalogWorkbook_Fixture() {}
    public record CongThuc(String noiDung) {}

    public static Object[] sp(String ref, String ten, long dm, long th) {
        return new Object[] {ref, ten, dm, th, "Mô tả tiếng Việt", "Dầu jojoba", "Dùng ngoài da", "Da khô", true};
    }

    public static Object[] bt(String refSp, String ref, Object gia) {
        return new Object[] {refSp, ref, "Đỏ gạch 30 ml", gia, 6, "Có"};
    }

    public static byte[] tao(List<Object[]> products, List<Object[]> variants) throws IOException {
        try (var workbook = new XSSFWorkbook()) {
            var sp = workbook.createSheet("PRODUCTS");
            var bt = workbook.createSheet("VARIANTS");
            dong(sp, 0, new Object[] {"product_ref", "name", "category_id", "brand_id", "description",
                "ingredients", "usage_guide", "skin_type_tags", "active"});
            dong(bt, 0, new Object[] {"product_ref", "variant_ref", "variant_name", "price_vnd", "stock_qty", "active"});
            for (int i = 0; i < products.size(); i++) dong(sp, i + 1, products.get(i));
            for (int i = 0; i < variants.size(); i++) dong(bt, i + 1, variants.get(i));
            return bytes(workbook);
        }
    }

    private static void dong(XSSFSheet sheet, int n, Object[] values) {
        var row = sheet.createRow(n);
        for (int i = 0; i < values.length; i++) {
            var cell = row.createCell(i);
            switch (values[i]) {
                case Number number -> cell.setCellValue(number.doubleValue());
                case Boolean bool -> cell.setCellValue(bool);
                case CongThuc f -> cell.setCellFormula(f.noiDung());
                case String text -> cell.setCellValue(text);
                case null -> cell.setBlank();
                default -> throw new IllegalArgumentException();
            }
        }
    }

    public static byte[] bytes(XSSFWorkbook workbook) throws IOException {
        var output = new ByteArrayOutputStream();
        workbook.write(output);
        return output.toByteArray();
    }

    public static MockMultipartFile tep(byte[] xlsx) {
        return new MockMultipartFile("file", "catalog.xlsx", MIME, xlsx);
    }
}
