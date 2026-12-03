package com.beautyshop.integration;

import com.beautyshop.service.CapNhatSkuExcel_Service;
import com.beautyshop.service.VanChuyen_Service;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import static org.assertj.core.api.Assertions.*;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT,properties={"app.ai.enabled=false","app.ai.index-initial-delay=3600000"})
@AutoConfigureMockMvc(print=org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named="P01_MARIADB_TEST",matches="true")
class BusinessPlus_MariaDb_Test extends DoiTraFixture {
    @Autowired CapNhatSkuExcel_Service update;
    @Autowired VanChuyen_Service shipping;
    private static final String ROOT="/admin/catalog/products/update";

    @org.springframework.boot.test.web.server.LocalServerPort int port;

    @Test
    @EnabledIfEnvironmentVariable(named="MASTER_UI_BROWSER",matches="true")
    void browserAdminAndCustomer() throws Exception {
        var admin=taiKhoan("ADMIN"); var customer=taiKhoan("CUSTOMER"); var sku=taoSku();
        long order=taoDon(customer.id(),"CONFIRMED",1);
        themMuc(order,sku.id());
        jdbc.sql("UPDATE lan_thanh_toan SET trang_thai='UNPAID' WHERE ma_don_hang=?").param(order).update();
        for(String state:List.of("PACKING","SHIPPING")) {
            mvc.perform(post("/admin/orders/"+order+"/status").session(admin.session()).with(csrf()).param("status",state))
                .andExpect(flash().attributeExists("message"));
        }
        String code=jdbc.sql("SELECT ma_hien_thi FROM san_pham WHERE ma_san_pham=?").param(sku.sanPham()).query(String.class).single();
        var qa=java.nio.file.Path.of("docs/qa",System.getenv().getOrDefault("MASTER_QA_TASK","BEAUTYSHOP-MASTER-UPGRADE"));
        java.nio.file.Files.createDirectories(qa.resolve("runtime"));
        var input=java.nio.file.Files.createTempFile(qa.resolve("runtime"),"update-",".xlsx");
        java.nio.file.Files.write(input,edit(as(admin,()->update.template(code)),b->b.getSheet("UPDATE_SKU").getRow(1).getCell(3).setCellValue(123456)));
        var builder=new ProcessBuilder("node","docs/qa/BEAUTYSHOP-MASTER-UPGRADE/analytics-browser.mjs","http://127.0.0.1:"+port);
        var env=builder.environment();
        for(var actor:List.of(admin,customer)){
            env.put(actor==admin?"MASTER_UI_ADMIN":"MASTER_UI_BUYER",jdbc.sql("SELECT email FROM nguoi_dung WHERE ma_nguoi_dung=?").param(actor.id()).query(String.class).single());
        }
        env.put("MASTER_UI_PASSWORD",password); env.put("MASTER_UI_PRODUCT",sku.slug());
        env.put("MASTER_UI_ORDER",Long.toString(order)); env.put("MASTER_UI_FILE",input.toAbsolutePath().toString());
        var proc=builder.redirectErrorStream(true).redirectOutput(qa.resolve("runtime/business-browser.log").toFile()).start();
        try {
            assertThat(proc.waitFor(150,TimeUnit.SECONDS)).isTrue();
            assertThat(proc.exitValue()).isZero();
        } finally {if(proc.isAlive())proc.destroyForcibly();}
        assertThat(price(sku.id())).isEqualTo(123456);
    }

    @Test void updatePreviewCommitReplayStaleAndBatchRollbackKeepHistory() throws Exception {
        var admin=taiKhoan("ADMIN");var buyer=taiKhoan("CUSTOMER");var sku=taoSku();
        long second=jdbc.sql("INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho) VALUES(?,?,'Second',100000,8) RETURNING ma_bien_the")
            .params(sku.sanPham(),"UP-"+UUID.randomUUID()).query(Long.class).single();
        String code=jdbc.sql("SELECT ma_hien_thi FROM san_pham WHERE ma_san_pham=?").param(sku.sanPham()).query(String.class).single();
        long original=taoDon(buyer.id(),"DELIVERED",10);long originalItem=themMuc(original,sku.id());
        byte[] template=mvc.perform(get(ROOT+"/template").param("productCode",code).session(admin.session())).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        byte[] changed=edit(template,(book)->{book.getSheet("UPDATE_SKU").getRow(1).getCell(3).setCellValue(135000);book.getSheet("UPDATE_SKU").getRow(1).getCell(4).setCellValue(15);});
        var preview=preview(admin,changed);
        assertThat(preview.errors()).isEmpty();assertThat(preview.rows()).hasSize(2);
        assertThat(price(sku.id())).isEqualTo(100000);
        mvc.perform(post(ROOT+"/confirm").session(admin.session()).with(csrf()).param("id",preview.id().toString())).andExpect(flash().attributeExists("message"));
        assertThat(price(sku.id())).isEqualTo(135000);assertThat(ton(sku.id())).isEqualTo(15);
        assertThat(jdbc.sql("SELECT don_gia FROM chi_tiet_don_hang WHERE ma_chi_tiet_don_hang=?").param(originalItem).query(Integer.class).single()).isEqualTo(100000);
        jdbc.sql("UPDATE bien_the_san_pham SET so_luong_trong_kho=14 WHERE ma_bien_the=?").param(sku.id()).update();
        mvc.perform(post(ROOT+"/confirm").session(admin.session()).with(csrf()).param("id",preview.id().toString())).andExpect(flash().attributeExists("message"));
        assertThat(ton(sku.id())).isEqualTo(14);
        assertThat(jdbc.sql("SELECT COUNT(*) FROM bien_nhan_cap_nhat_sku WHERE ma_bien_nhan=?").param(preview.id().toString()).query(Long.class).single()).isOne();
        assertThat(preview(admin,changed).errors()).isNotEmpty(); // stale downloaded version

        byte[] fresh=as(admin,()->update.template(code));
        var pending=preview(admin,edit(fresh,b->b.getSheet("UPDATE_SKU").getRow(1).getCell(3).setCellValue(140000)));
        jdbc.sql("UPDATE bien_the_san_pham SET so_luong_trong_kho=13 WHERE ma_bien_the=?").param(sku.id()).update();
        mvc.perform(post(ROOT+"/confirm").session(admin.session()).with(csrf()).param("id",pending.id().toString())).andExpect(flash().attributeExists("error"));
        assertThat(price(sku.id())).isEqualTo(135000);assertThat(ton(sku.id())).isEqualTo(13);

        var rollback=preview(admin,edit(as(admin,()->update.template(code)),b->{
            b.getSheet("UPDATE_SKU").getRow(1).getCell(3).setCellValue(150000);b.getSheet("UPDATE_SKU").getRow(2).getCell(5).setCellValue(false);
        }));
        assertThat(rollback.errors()).isEmpty();
        long obligation=taoDon(buyer.id(),"CONFIRMED",1);themMuc(obligation,second);
        mvc.perform(post(ROOT+"/confirm").session(admin.session()).with(csrf()).param("id",rollback.id().toString())).andExpect(flash().attributeExists("error"));
        assertThat(price(sku.id())).isEqualTo(135000);
        assertThat(jdbc.sql("SELECT dang_hoat_dong FROM bien_the_san_pham WHERE ma_bien_the=?").param(second).query(Boolean.class).single()).isTrue();
        assertThat(jdbc.sql("SELECT COUNT(*) FROM bien_nhan_cap_nhat_sku WHERE ma_bien_nhan=?").param(rollback.id().toString()).query(Long.class).single()).isZero();
        byte[] formula=edit(as(admin,()->update.template(code)),b->b.getSheet("UPDATE_SKU").getRow(1).getCell(3).setCellFormula("1+1"));
        mvc.perform(multipart(ROOT+"/preview").file(upload(formula)).session(admin.session()).with(csrf())).andExpect(flash().attributeExists("error"));
        var concurrent=preview(admin,edit(as(admin,()->update.template(code)),b->b.getSheet("UPDATE_SKU").getRow(1).getCell(4).setCellValue(16)));
        try(var executor=Executors.newFixedThreadPool(2)) {
            var gate=new CountDownLatch(1);
            var a=executor.submit(()->{gate.await();return as(admin,()->update.apply(concurrent));});
            var b=executor.submit(()->{gate.await();return as(admin,()->update.apply(concurrent));});gate.countDown();
            assertThat(a.get(15,TimeUnit.SECONDS)).isEqualTo(2);assertThat(b.get(15,TimeUnit.SECONDS)).isEqualTo(2);
        }
        assertThat(ton(sku.id())).isEqualTo(16);
        assertThat(jdbc.sql("SELECT COUNT(*) FROM bien_the_san_pham WHERE ma_san_pham=?").param(sku.sanPham()).query(Long.class).single()).isEqualTo(2);
        mvc.perform(get(ROOT)).andExpect(status().is3xxRedirection());
        mvc.perform(get(ROOT).session(buyer.session())).andExpect(status().isForbidden());
        mvc.perform(post(ROOT+"/confirm").session(admin.session()).param("id",concurrent.id().toString())).andExpect(status().isForbidden());
    }

    @Test void twoIndependentAdminsCannotOverwriteEachOthersSkuPreview() throws Exception {
        var first=taiKhoan("ADMIN");var second=taiKhoan("ADMIN");var sku=taoSku();
        String code=jdbc.sql("SELECT ma_hien_thi FROM san_pham WHERE ma_san_pham=?").param(sku.sanPham()).query(String.class).single();
        var a=preview(first,edit(as(first,()->update.template(code)),b->b.getSheet("UPDATE_SKU").getRow(1).getCell(3).setCellValue(130000)));
        var b=preview(second,edit(as(second,()->update.template(code)),w->w.getSheet("UPDATE_SKU").getRow(1).getCell(3).setCellValue(140000)));
        assertThat(a.errors()).isEmpty();assertThat(b.errors()).isEmpty();
        var start=new CountDownLatch(1);
        try(var pool=Executors.newFixedThreadPool(2)) {
            var one=pool.submit(()->{start.await();return applyOrConflict(first,a);});
            var two=pool.submit(()->{start.await();return applyOrConflict(second,b);});start.countDown();
            boolean firstWon=one.get(15,TimeUnit.SECONDS),secondWon=two.get(15,TimeUnit.SECONDS);
            assertThat(firstWon ^ secondWon).isTrue();
            assertThat(price(sku.id())).isEqualTo(firstWon?130000:140000);
            assertThat(jdbc.sql("SELECT ma_admin FROM bien_nhan_cap_nhat_sku WHERE ma_bien_nhan IN (?,?)")
                .params(a.id().toString(),b.id().toString()).query(Long.class).list()).containsExactly(firstWon?first.id():second.id());
        }
    }
    private boolean applyOrConflict(TaiKhoan actor,CapNhatSkuExcel_Service.Preview snapshot)throws Exception {
        try {assertThat(as(actor,()->update.apply(snapshot))).isOne();return true;}
        catch(org.springframework.web.server.ResponseStatusException conflict) {
            assertThat(conflict.getStatusCode().value()).isEqualTo(409);return false;
        }
    }

    @Test void shippingIsManualOwnedVersionedAndKeepsMoneyAndHistory() throws Exception {
        var admin=taiKhoan("ADMIN");var buyer=taiKhoan("CUSTOMER");var other=taiKhoan("CUSTOMER");
        long order=taoDon(buyer.id(),"CONFIRMED",1);
        jdbc.sql("UPDATE lan_thanh_toan SET trang_thai='UNPAID' WHERE ma_don_hang=?").param(order).update();
        mvc.perform(post("/admin/orders/"+order+"/shipment").session(admin.session()).with(csrf()).param("phienBan","0").param("maVanDon","BEFORE-SHIPPING"))
            .andExpect(flash().attributeExists("error"));
        assertThat(jdbc.sql("SELECT COUNT(*) FROM lich_su_van_chuyen WHERE ma_don_hang=?").param(order).query(Long.class).single()).isZero();
        for(String state:List.of("PACKING","SHIPPING"))mvc.perform(post("/admin/orders/"+order+"/status").session(admin.session()).with(csrf()).param("status",state)).andExpect(flash().attributeExists("message"));
        String path="/admin/orders/"+order+"/shipment";
        for(int i=0;i<2;i++)mvc.perform(post(path).session(admin.session()).with(csrf()).param("phienBan","0").param("maVanDon","000-MASTER-01")
            .param("donViVanChuyen","Vận chuyển QA").param("banGiaoLuc","2026-12-01T23:30").param("ngayDuKien","2026-12-04").param("ghiChuGiaoThatBai","Hẹn giao lại"))
            .andExpect(flash().attributeExists("message"));
        assertThat(jdbc.sql("SELECT ban_giao_luc FROM van_chuyen WHERE ma_don_hang=?").param(order).query(java.time.LocalDateTime.class).single()).isEqualTo(java.time.LocalDateTime.of(2026,12,1,16,30));
        assertThat(jdbc.sql("SELECT COUNT(*) FROM lich_su_van_chuyen WHERE ma_don_hang=?").param(order).query(Long.class).single()).isEqualTo(2);
        mvc.perform(post(path).session(admin.session()).with(csrf()).param("phienBan","0").param("maVanDon","OTHER").param("donViVanChuyen","QA"))
            .andExpect(flash().attributeExists("error"));
        mvc.perform(post(path).session(admin.session()).with(csrf()).param("phienBan","1").param("banGiaoLuc","2099-01-01T00:00"))
            .andExpect(flash().attributeExists("error"));
        mvc.perform(post(path).session(buyer.session()).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(post(path).session(admin.session())).andExpect(status().isForbidden());
        mvc.perform(get("/orders/"+order).session(buyer.session())).andExpect(status().isOk()).andExpect(content().string(containsString("000-MASTER-01")))
            .andExpect(content().string(containsString("01/12/2026 23:30")));
        mvc.perform(get("/orders/"+order).session(other.session())).andExpect(status().isNotFound());
        mvc.perform(get("/admin/orders/"+order).session(admin.session())).andExpect(status().isOk()).andExpect(content().string(containsString("Cập nhật vận chuyển thủ công")));
        mvc.perform(post("/admin/orders/"+order+"/status").session(admin.session()).with(csrf()).param("status","DELIVERED"))
            .andExpect(flash().attributeExists("message"));
        assertThat(jdbc.sql("SELECT COUNT(*) FROM lich_su_van_chuyen WHERE ma_don_hang=?").param(order).query(Long.class).single()).isEqualTo(3);
        assertThat(jdbc.sql("SELECT tong_thanh_toan FROM don_hang WHERE ma_don_hang=?").param(order).query(Integer.class).single()).isEqualTo(100000);
        mvc.perform(post(path).session(admin.session()).with(csrf()).param("phienBan","1")).andExpect(flash().attributeExists("error"));
    }

    private CapNhatSkuExcel_Service.Preview preview(TaiKhoan admin,byte[] bytes)throws Exception {
        mvc.perform(multipart(ROOT+"/preview").file(upload(bytes)).session(admin.session()).with(csrf())).andExpect(status().is3xxRedirection());
        return (CapNhatSkuExcel_Service.Preview)mvc.perform(get(ROOT).session(admin.session())).andExpect(status().isOk()).andReturn().getModelAndView().getModel().get("preview");
    }
    private static MockMultipartFile upload(byte[] data){return new MockMultipartFile("file","update.xlsx","application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",data);}
    private static byte[] edit(byte[] data,java.util.function.Consumer<XSSFWorkbook> change)throws Exception {
        try(var book=new XSSFWorkbook(new ByteArrayInputStream(data));var out=new ByteArrayOutputStream()){change.accept(book);book.write(out);return out.toByteArray();}
    }
    private int price(long id){return jdbc.sql("SELECT gia_ban FROM bien_the_san_pham WHERE ma_bien_the=?").param(id).query(Integer.class).single();}
    private static <T>T as(TaiKhoan actor,Callable<T> action)throws Exception {
        var previous=SecurityContextHolder.getContext();SecurityContextHolder.setContext((SecurityContext)actor.session().getAttribute("SPRING_SECURITY_CONTEXT"));
        try{return action.call();}finally{SecurityContextHolder.setContext(previous);}
    }
}
