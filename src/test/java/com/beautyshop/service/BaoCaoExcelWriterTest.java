package com.beautyshop.service;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static com.beautyshop.service.BaoCaoExcel_Writer.*;

class BaoCaoExcelWriterTest {
    private final BaoCaoExcel_Writer writer=new BaoCaoExcel_Writer();
    @Test void largeTotalsKeepEveryDongInsteadOfRoundingThroughDouble() throws Exception {
        var totals=List.of("999999999999999", "10000000000000001", "-10000000000000001");
        var rows=totals.stream().map(value->Map.<String,Object>of("total",new BigDecimal(value))).toList();
        byte[] bytes=writer.write("Totals",Map.of(),List.of(new Bang("Totals",List.of(money("total","VND")),rows)));
        try(var book=new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            var sheet=book.getSheet("Totals");
            assertThat(sheet.getRow(1).getCell(0).getCellType()).isEqualTo(CellType.NUMERIC);
            assertThat(BigDecimal.valueOf(sheet.getRow(1).getCell(0).getNumericCellValue()))
                .isEqualByComparingTo(totals.get(0));
            for(int row=2;row<=3;row++) {
                var cell=sheet.getRow(row).getCell(0);
                var actual=cell.getCellType()==CellType.NUMERIC
                    ?BigDecimal.valueOf(cell.getNumericCellValue()):new BigDecimal(cell.getStringCellValue());
                assertThat(actual).isEqualByComparingTo(totals.get(row-1));
                assertThat(cell.getCellType()).isEqualTo(CellType.STRING);
                assertThat(cell.getStringCellValue()).isEqualTo(totals.get(row-1));
                assertThat(cell.getCellStyle().getDataFormatString()).isEqualTo("@");
            }
        }
    }
    @Test void typedCellsPreventFormulaInjectionAndKeepCodesAndVietnamTime() throws Exception {
        var rows=new ArrayList<Map<String,Object>>();
        for(String text:List.of("0000123","=HYPERLINK(\"https://evil.invalid\")"," +1","@SUM(A1:A2)","-2","\t=1"))
            rows.add(Map.of("sku",text,"tien",new BigDecimal("123456789"),"luc",LocalDateTime.of(2026,12,1,18,30)));
        byte[] bytes=writer.write("Kiểm tra",Map.of("Bộ lọc","=1+1"),List.of(new Bang("Dữ liệu",List.of(text("sku","SKU"),money("tien","Tiền VND"),utc("luc","Thời điểm")),rows)));
        try(var book=new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            var sheet=book.getSheet("Dữ liệu");
            assertThat(sheet.getRow(1).getCell(0).getStringCellValue()).isEqualTo("0000123");
            for(int i=1;i<=rows.size();i++)assertThat(sheet.getRow(i).getCell(0).getCellType()).isEqualTo(CellType.STRING);
            assertThat(sheet.getRow(2).getCell(0).getStringCellValue()).startsWith("'=");
            assertThat(sheet.getRow(1).getCell(1).getNumericCellValue()).isEqualTo(123456789);
            assertThat(sheet.getRow(1).getCell(1).getCellStyle().getDataFormatString()).contains("₫");
            assertThat(sheet.getRow(1).getCell(2).getLocalDateTimeCellValue()).isEqualTo(LocalDateTime.of(2026,12,2,1,30));
            assertThat(book.getSheet("Thông tin").getRow(1).getCell(0).getStringCellValue()).contains("Asia/Ho_Chi_Minh");
        }
    }
    @Test void rowLimitIsExplicitInsteadOfReturningPartialWorkbook() {
        var table=new Bang("Dữ liệu",List.of(text("sku","SKU")),Collections.nCopies(MAX_ROWS+1,Map.of("sku","00001")));
        assertThatThrownBy(()->writer.write("Quá lớn",Map.of(),List.of(table)))
            .isInstanceOf(org.springframework.web.server.ResponseStatusException.class)
            .hasMessageContaining("422");
    }
}
