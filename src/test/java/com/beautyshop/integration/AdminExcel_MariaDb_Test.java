package com.beautyshop.integration;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.*;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={"app.ai.enabled=false","app.ai.index-initial-delay=3600000"})
@AutoConfigureMockMvc(print=org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named="P01_MARIADB_TEST",matches="true")
class AdminExcel_MariaDb_Test extends DoiTraFixture {
    @org.springframework.beans.factory.annotation.Autowired com.beautyshop.repository.DanhGia_Store reviews;
    @Test void everyModuleDownloadsRealWorkbookWithFiltersAuditAndReconciledTotals() throws Exception {
        var admin=taiKhoan("ADMIN");var buyer=taiKhoan("CUSTOMER");var sku=taoSku();
        String prefix="000EX-"+UUID.randomUUID().toString().substring(0,8);
        jdbc.sql("UPDATE bien_the_san_pham SET sku=?,so_luong_trong_kho=9,so_luong_tam_giu=2 WHERE ma_bien_the=?").params("000"+prefix,sku.id()).update();
        long paid=0;
        for(int i=0;i<23;i++) {
            long order=taoDon(buyer.id(),"CONFIRMED",1);if(i==0)paid=order;
            jdbc.sql("UPDATE don_hang SET ma_don_hang_hien_thi=?,ngay_tao='2026-12-01 18:00:00',so_tien_giam=5000,phi_chuan=25000,giam_van_chuyen=0,phi_van_chuyen=25000,tong_thanh_toan=120000 WHERE ma_don_hang=?").params(prefix+"-"+i,order).update();
            long item=themMuc(order,sku.id());
            jdbc.sql("UPDATE chi_tiet_don_hang SET sku_khi_dat=?,ten_san_pham_khi_dat='=1+1',so_luong=1,giam_hang=5000 WHERE ma_chi_tiet_don_hang=?").params("000"+prefix,item).update();
            jdbc.sql("UPDATE lan_thanh_toan SET so_tien=120000,trang_thai=?,ngay_thanh_toan=? WHERE ma_don_hang=?")
                .params(i==0?"PAID":"UNPAID",i==0?java.sql.Timestamp.valueOf("2026-12-01 18:05:00"):null,order).update();
        }
        jdbc.sql("UPDATE bien_the_san_pham SET gia_ban=199000 WHERE ma_bien_the=?").param(sku.id()).update();
        long reviewedItem=jdbc.sql("SELECT ma_chi_tiet_don_hang FROM chi_tiet_don_hang WHERE ma_don_hang=?").param(paid).query(Long.class).single();
        reviews.tao(new com.beautyshop.repository.DanhGia_Store.DanhGiaMoi(reviewedItem,paid,buyer.id(),sku.sanPham(),sku.id(),"Fixture",4,"Fixture",null));
        jdbc.sql("INSERT INTO kien_thuc_san_pham(ma_san_pham,truong,noi_dung,url_nguon,thi_truong,ngay_doi_chieu,bam) VALUES(?,'description_vi','Fixture','https://example.org/product','US','2026-01-01',REPEAT('a',64))")
            .param(sku.sanPham()).update();
        try(var book=download(get(url("orders")).param("q",prefix).param("status","CONFIRMED").param("page","9").session(admin.session()))) {
            var summary=book.getSheet("Tổng hợp đơn");var detail=book.getSheet("Chi tiết SKU");
            assertThat(summary.getLastRowNum()).isEqualTo(23);assertThat(detail.getLastRowNum()).isEqualTo(23);
            assertThat(sum(summary,"Tổng thanh toán")).isEqualByComparingTo("2760000");
            assertThat(sum(detail,"Đơn giá chốt")).isEqualByComparingTo("2300000");
            assertThat(summary.getRow(1).getCell(column(summary,"Mã đơn")).getCellType()).isEqualTo(CellType.STRING);
            assertThat(detail.getRow(1).getCell(column(detail,"SKU khi đặt")).getStringCellValue()).isEqualTo("000"+prefix);
            assertThat(detail.getRow(1).getCell(column(detail,"Sản phẩm khi đặt")).getStringCellValue()).isEqualTo("'=1+1");
            assertThat(summary.getRow(1).getCell(column(summary,"Ngày đặt")).getLocalDateTimeCellValue()).isEqualTo(java.time.LocalDateTime.of(2026,12,2,1,0));
            try(var output=java.nio.file.Files.newOutputStream(java.nio.file.Path.of("docs/qa",System.getenv().getOrDefault("MASTER_QA_TASK","BEAUTYSHOP-MASTER-UPGRADE"),"export-orders-verified.xlsx"))){book.write(output);}
        }
        try(var book=download(get(url("orders")).param("q",prefix).param("from","2026-12-02").param("to","2026-12-02").session(admin.session()))) {
            assertThat(book.getSheet("Tổng hợp đơn").getLastRowNum()).isEqualTo(23);
        }
        try(var book=download(get(url("orders")).param("q",prefix).param("from","2026-12-01").param("to","2026-12-01").session(admin.session()))) {
            assertThat(book.getSheet("Tổng hợp đơn").getLastRowNum()).isZero();
        }
        try(var book=download(get(url("orders")).param("q","DOES-NOT-EXIST").param("all","true").session(admin.session()))) {
            long count=jdbc.sql("SELECT COUNT(*) FROM don_hang").query(Long.class).single();
            assertThat(book.getSheet("Tổng hợp đơn").getLastRowNum()).isEqualTo((int)count);
        }
        for(String module:com.beautyshop.service.XuatExcel_Service.MODULES) {
            var request=get(url(module)).session(admin.session());
            if(Set.of("orders","payments").contains(module))request.param("q",prefix);
            if(Set.of("products","inventory").contains(module))request.param("product",Long.toString(sku.sanPham()));
            if(module.equals("reviews"))request.param("stars","4").param("product",Long.toString(sku.sanPham()));
            try(var book=download(request)) {
                assertThat(book.getNumberOfSheets()).isGreaterThanOrEqualTo(2);
                assertThat(book.getSheet("Thông tin")).isNotNull();
                for(var sheet:book)for(var row:sheet)for(var cell:row)assertThat(cell.getCellType()).isNotEqualTo(CellType.FORMULA);
                if(module.equals("products")) {
                    var data=book.getSheetAt(1);assertThat(data.getLastRowNum()).isOne();
                    assertThat(data.getRow(1).getCell(column(data,"Tồn khả dụng")).getNumericCellValue()).isEqualTo(7);
                }
                if(module.equals("reviews"))assertThat(book.getSheetAt(1).getLastRowNum()).isOne();
            }
        }
        try(var book=download(get(url("reviews")).param("stars","5").param("product",Long.toString(sku.sanPham())).session(admin.session()))) {
            assertThat(book.getSheetAt(1).getLastRowNum()).isZero();
        }
        // Pending refund is a liability; it must not be counted as money already refunded.
        long attempt=jdbc.sql("SELECT ma_lan_thanh_toan FROM lan_thanh_toan WHERE ma_don_hang=?").param(paid).query(Long.class).single();
        jdbc.sql("""
            INSERT INTO so_hoan_tien(ma_yeu_cau_hoan,ma_lan_thanh_toan,cong_thanh_toan,so_tien_thuc_thu,so_tien_yeu_cau,trang_thai,nguon_thuc_thu,correlation_id,khoa_idempotency,ma_nguoi_tao,ma_nguoi_cap_nhat,ngay_tao,ngay_cap_nhat)
            VALUES(?,?,'COD',120000,120000,'PENDING','COD_RECORDED',?,?,?,?,'2026-12-02 01:00:00','2026-12-02 01:00:00')
            """).params(UUID.randomUUID().toString(),attempt,UUID.randomUUID().toString(),UUID.randomUUID().toString(),admin.id(),admin.id()).update();
        long mock=taoDon(buyer.id(),"CONFIRMED",1);
        jdbc.sql("UPDATE don_hang SET phuong_thuc_thanh_toan='MOMO' WHERE ma_don_hang=?").param(mock).update();
        jdbc.sql("UPDATE lan_thanh_toan SET cong_thanh_toan='MOMO_MOCK',ngay_thanh_toan='2026-12-01 18:00:00' WHERE ma_don_hang=?").param(mock).update();
        try(var book=download(get(url("refunds")).param("orderId",Long.toString(paid)).session(admin.session()))) {
            assertThat(book.getSheetAt(1).getLastRowNum()).isOne();
        }
        try(var book=download(get(url("revenue")).param("from","2026-12-01").param("to","2026-12-03").session(admin.session()))) {
            var cash=book.getSheet("Dòng tiền đã xác minh");
            assertThat(sum(cash,"Tiền đã thu")).isEqualByComparingTo("120000");
            assertThat(sum(cash,"Hoàn thực tế")).isZero();assertThat(sum(cash,"Đang chờ hoàn")).isEqualByComparingTo("120000");
            assertThat(sum(book.getSheet("Doanh thu vận hành"),"Doanh thu đủ điều kiện")).isEqualByComparingTo("120000");
        }
        assertThat(jdbc.sql("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE hanh_dong='REPORT_EXPORT' AND ket_qua='SUCCESS' AND ma_nguoi_thuc_hien=?")
            .param(admin.id()).query(Long.class).single()).isEqualTo(20);
        String huge="CAP-"+UUID.randomUUID().toString().substring(0,8);
        jdbc.sql("""
            INSERT INTO don_hang(ma_don_hang_hien_thi,ma_nguoi_dung,ten_nguoi_nhan,sdt_nguoi_nhan,dia_chi_khi_dat,tam_tinh,tong_thanh_toan,trang_thai,phuong_thuc_thanh_toan)
            SELECT CONCAT(?, '-',seq),?,'Fixture','0','Fixture',0,0,'CANCELLED','COD' FROM seq_1_to_10001
            """).params(huge,buyer.id()).update();
        mvc.perform(get(url("orders")).param("q",huge).session(admin.session())).andExpect(status().isUnprocessableEntity());
        assertThat(jdbc.sql("SELECT COUNT(*) FROM nhat_ky_quan_tri WHERE hanh_dong='REPORT_EXPORT' AND ket_qua='FAILED' AND ma_nguoi_thuc_hien=?")
            .param(admin.id()).query(Long.class).single()).isOne();
    }

    @Test void exportsRequireAdminAndRejectInvalidFiltersAndModules() throws Exception {
        var first=taiKhoan("CUSTOMER");var second=taiKhoan("CUSTOMER");var admin=taiKhoan("ADMIN");
        for(String module:com.beautyshop.service.XuatExcel_Service.MODULES) {
            mvc.perform(get(url(module))).andExpect(status().is3xxRedirection());
            for(var customer:List.of(first,second))mvc.perform(get(url(module)).param("orderId","1").session(customer.session())).andExpect(status().isForbidden());
        }
        mvc.perform(get(url("unknown")).session(admin.session())).andExpect(status().isNotFound());
        mvc.perform(get(url("products")).param("active","bogus").session(admin.session())).andExpect(status().isBadRequest());
        mvc.perform(get(url("orders")).param("status","DROP TABLE").session(admin.session())).andExpect(status().isBadRequest());
        mvc.perform(get(url("revenue")).param("from","2026-12-03").param("to","2026-12-01").session(admin.session())).andExpect(status().isBadRequest());
        mvc.perform(get(url("users")).param("all","bad").session(admin.session())).andExpect(status().isBadRequest());
        mvc.perform(get("/admin/orders").session(admin.session()).param("status","CONFIRMED"))
            .andExpect(content().string(containsString("/admin/exports/orders.xlsx?status=CONFIRMED")));
        mvc.perform(get("/orders").session(first.session())).andExpect(content().string(org.hamcrest.Matchers.not(containsString("/admin/exports/"))));
    }

    private static String url(String module){return "/admin/exports/"+module+".xlsx";}
    private XSSFWorkbook download(MockHttpServletRequestBuilder request)throws Exception {
        byte[] bytes=mvc.perform(request).andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"))
            .andExpect(content().contentTypeCompatibleWith("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .andExpect(header().string("Content-Disposition",containsString("attachment"))).andReturn().getResponse().getContentAsByteArray();
        return new XSSFWorkbook(new ByteArrayInputStream(bytes));
    }
    private static int column(Sheet sheet,String name) {
        for(var cell:sheet.getRow(0))if(name.equals(cell.getStringCellValue()))return cell.getColumnIndex();throw new AssertionError(name);
    }
    private static BigDecimal sum(Sheet sheet,String name) {
        int column=column(sheet,name);var result=BigDecimal.ZERO;
        for(int row=1;row<=sheet.getLastRowNum();row++) {var cell=sheet.getRow(row).getCell(column);if(cell!=null && cell.getCellType()==CellType.NUMERIC)result=result.add(BigDecimal.valueOf(cell.getNumericCellValue()));}
        return result;
    }
}
