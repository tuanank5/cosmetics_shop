package com.beautyshop.integration;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties={"app.ai.enabled=false","app.ai.index-initial-delay=3600000"})
@AutoConfigureMockMvc(print=org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
@EnabledIfEnvironmentVariable(named="P01_MARIADB_TEST",matches="true")
class ExportAcceptance_MariaDb_Test extends DoiTraFixture {
    @Autowired com.beautyshop.repository.DanhGia_Store reviews;
    @Autowired org.springframework.data.mongodb.core.MongoTemplate mongo;
    @Test void freeTextEmailFilterMustNotLeakIntoWorkbookMetadata()throws Exception {
        var admin=taiKhoan("ADMIN");var buyer=taiKhoan("CUSTOMER");
        String email=jdbc.sql("SELECT email FROM nguoi_dung WHERE ma_nguoi_dung=?").param(buyer.id()).query(String.class).single();
        try(var book=download("users",admin,"q",email)) {
            assertThat(book.getSheetAt(1).getLastRowNum()).isOne();
            assertThat(strings(book)).noneMatch(value->value.contains(email));
        }
    }
    @ParameterizedTest
    @ValueSource(strings={"orders","products","payments","revenue","users","vouchers","returns","refunds","inventory","reviews","knowledge","rag","analytics"})
    void filteredAndAllExportsRespectScopeAcrossTwoCustomers(String module)throws Exception {
        var admin=taiKhoan("ADMIN");var buyer=taiKhoan("CUSTOMER");var other=taiKhoan("CUSTOMER");
        var sku=taoSku();var otherSku=taoSku();
        long order=taoDon(buyer.id(),"DELIVERED",1),otherOrder=taoDon(other.id(),"DELIVERED",1);
        long item=themMuc(order,sku.id());themMuc(otherOrder,otherSku.id());
        String code=jdbc.sql("SELECT ma_don_hang_hien_thi FROM don_hang WHERE ma_don_hang=?").param(order).query(String.class).single();
        String otherCode=jdbc.sql("SELECT ma_don_hang_hien_thi FROM don_hang WHERE ma_don_hang=?").param(otherOrder).query(String.class).single();
        String[] filter=switch(module) {
            case "orders","payments","returns","refunds" -> new String[]{"orderId",Long.toString(order)};
            case "products","inventory","reviews" -> new String[]{"product",Long.toString(sku.sanPham())};
            case "users" -> new String[]{"q",jdbc.sql("SELECT ma_hien_thi FROM nguoi_dung WHERE ma_nguoi_dung=?").param(buyer.id()).query(String.class).single()};
            case "knowledge" -> new String[]{"sku",sku.slug()};
            case "rag" -> new String[]{"jobState","FAILED"};
            case "vouchers" -> new String[]{"q","EX-"+order};
            default -> new String[]{"from","2026-11-01","to","2026-11-01"};
        };
        for(long current:List.of(order,otherOrder)) {
            if(module.equals("returns")) {
                long currentItem=jdbc.sql("SELECT ma_chi_tiet_don_hang FROM chi_tiet_don_hang WHERE ma_don_hang=?").param(current).query(Long.class).single();
                yeuCauV20(current==order?buyer.id():other.id(),current,doiTra(currentItem,1));
            }
            if(module.equals("refunds"))refund(current,admin.id(),"PENDING",null);
            if(module.equals("vouchers"))jdbc.sql("INSERT INTO phieu_giam_gia(ma_ap_dung,loai_giam_gia,gia_tri_giam,gioi_han_su_dung,bat_dau_luc,ket_thuc_luc) VALUES(?,'FIXED',1000,10,'2026-01-01','2027-01-01')").param("EX-"+current).update();
        }
        if(module.equals("reviews"))reviews.tao(new com.beautyshop.repository.DanhGia_Store.DanhGiaMoi(item,order,buyer.id(),sku.sanPham(),sku.id(),"QA",4,"QA",null));
        if(module.equals("knowledge"))jdbc.sql("INSERT INTO kien_thuc_san_pham(ma_san_pham,truong,noi_dung,url_nguon,thi_truong,ngay_doi_chieu,bam) VALUES(?,'description_vi','QA','https://example.org','US','2026-01-01',REPEAT('a',64))").param(sku.sanPham()).update();
        if(module.equals("rag"))jdbc.sql("UPDATE dong_bo_tri_thuc SET trang_thai='FAILED' WHERE slug=?").param(sku.slug()).update();
        try(var book=download(module,admin,filter)) {
            if(!Set.of("revenue","analytics","rag").contains(module))assertThat(book.getSheetAt(1).getLastRowNum()).as(module).isOne();
            if(Set.of("orders","payments","returns","refunds").contains(module)) {
                assertThat(strings(book)).contains(code).doesNotContain(otherCode);
            }
            String[] money=switch(module) {
                case "orders" -> new String[]{"Tổng thanh toán","SELECT tong_thanh_toan FROM don_hang WHERE ma_don_hang=?"};
                case "payments" -> new String[]{"Số tiền","SELECT SUM(so_tien) FROM lan_thanh_toan WHERE ma_don_hang=?"};
                case "products","inventory" -> new String[]{"Giá bán","SELECT gia_ban FROM bien_the_san_pham WHERE ma_bien_the=?"};
                case "vouchers" -> new String[]{"Giá trị (VND hoặc %)","SELECT gia_tri_giam FROM phieu_giam_gia WHERE ma_ap_dung=?"};
                case "refunds" -> new String[]{"Số yêu cầu hoàn","SELECT h.so_tien_yeu_cau FROM so_hoan_tien h JOIN lan_thanh_toan t USING(ma_lan_thanh_toan) WHERE t.ma_don_hang=?"};
                default -> null;
            };
            if(money!=null) {
                Object key=Set.of("products","inventory").contains(module)?sku.id():module.equals("vouchers")?"EX-"+order:order;
                assertThat(sum(book.getSheetAt(1),money[0])).isEqualByComparingTo(jdbc.sql(money[1]).param(key).query(BigDecimal.class).single());
            }
            if(module.equals("rag"))for(var row:book.getSheetAt(1))if(row.getRowNum()>0)assertThat(row.getCell(column(book.getSheetAt(1),"Trạng thái")).getStringCellValue()).isEqualTo("FAILED");
            if(Set.of("revenue","analytics").contains(module))assertThat(book.getSheetAt(1).getLastRowNum()).isZero();
        }
        var all=new ArrayList<>(List.of(filter));all.add("all");all.add("true");all.add("page");all.add("99");
        try(var book=download(module,admin,all.toArray(String[]::new))) {
            assertThat(book.getSheet("Thông tin")).isNotNull();
            if(Set.of("orders","payments").contains(module))assertThat(strings(book)).contains(code,otherCode);
            String table=switch(module) {
                case "orders" -> "don_hang";case "payments" -> "lan_thanh_toan";case "users" -> "nguoi_dung";
                case "vouchers" -> "phieu_giam_gia";case "returns" -> "chi_tiet_doi_tra";case "refunds" -> "so_hoan_tien";
                case "knowledge" -> "kien_thuc_san_pham";case "rag" -> "dong_bo_tri_thuc";
                case "products","inventory" -> "san_pham LEFT JOIN bien_the_san_pham USING(ma_san_pham)";default -> null;
            };
            if(table!=null)assertThat(book.getSheetAt(1).getLastRowNum()).isEqualTo(jdbc.sql("SELECT COUNT(*) FROM "+table).query(Integer.class).single());
            if(module.equals("reviews"))assertThat((long)book.getSheetAt(1).getLastRowNum()).isEqualTo(mongo.count(new org.springframework.data.mongodb.core.query.Query(),com.beautyshop.model.DanhGia_Document.class));
            for(var sheet:book)for(var row:sheet)for(var cell:row)assertThat(cell.getCellType()).isNotEqualTo(CellType.FORMULA);
        }
        for(var customer:List.of(buyer,other))mvc.perform(get("/admin/exports/"+module+".xlsx").session(customer.session())).andExpect(status().isForbidden());
        mvc.perform(get("/admin/exports/"+module+".xlsx")).andExpect(status().is3xxRedirection());
    }
    @Test void knowledgeDefaultKeepsDraftScopeAndAllIncludesApproved()throws Exception {
        var admin=taiKhoan("ADMIN");var sku=taoSku();
        SyntheticKnowledge.approved(jdbc,sku.sanPham(),"skin_types_vi","da khô");
        jdbc.sql("INSERT INTO kien_thuc_san_pham(ma_san_pham,truong,noi_dung,url_nguon,thi_truong,ngay_doi_chieu,bam) VALUES(?,'description_vi','QA draft','https://example.invalid','QA','2026-01-01',REPEAT('a',64))").param(sku.sanPham()).update();
        try(var book=download("knowledge",admin,"sku",sku.slug())) {
            assertThat(book.getSheetAt(1).getLastRowNum()).isOne();
            assertThat(book.getSheetAt(1).getRow(1).getCell(column(book.getSheetAt(1),"Trạng thái")).getStringCellValue()).isEqualTo("DRAFT");
        }
        try(var book=download("knowledge",admin,"all","true")) {assertThat(strings(book)).contains("APPROVED","DRAFT");}
    }
    @Test void analyticsWorkbookMatchesDateGroupsAndRetentionWithoutConsentIdentifiers()throws Exception {
        var admin=taiKhoan("ADMIN");String consent=UUID.randomUUID().toString().replace("-","").repeat(2);
        jdbc.sql("INSERT INTO lua_chon_phan_tich VALUES(?,UTC_TIMESTAMP()-INTERVAL 40 DAY,UTC_TIMESTAMP()+INTERVAL 1 DAY)").param(consent).update();
        var yesterday=java.time.LocalDate.now(java.time.ZoneId.of("Asia/Ho_Chi_Minh")).minusDays(1);
        var utc=yesterday.atTime(12,0).atZone(java.time.ZoneId.of("Asia/Ho_Chi_Minh")).withZoneSameInstant(java.time.ZoneOffset.UTC).toLocalDateTime();
        for(var time:List.of(utc,utc.plusDays(1),utc.minusDays(35))) {
            jdbc.sql("INSERT INTO su_kien_phan_tich(ma_su_kien,ma_lua_chon,ma_phien,thoi_diem,loai,tuyen) VALUES(?,?,?,?,'page_view','catalog')")
                .params(UUID.randomUUID().toString(),consent,UUID.randomUUID().toString(),time).update();
        }
        try(var book=download("analytics",admin,"from",yesterday.toString(),"to",yesterday.toString())) {
            var sheet=book.getSheetAt(1);assertThat(sheet.getLastRowNum()).isOne();
            assertThat(sum(sheet,"Lượt xem")).isEqualByComparingTo("1");assertThat(strings(book)).doesNotContain(consent);
        }
        try(var book=download("analytics",admin,"all","true")) {
            assertThat(book.getSheetAt(1).getLastRowNum()).isEqualTo(2);
            assertThat(sum(book.getSheetAt(1),"Lượt xem")).isEqualByComparingTo("2");
        }
        jdbc.sql("DELETE FROM lua_chon_phan_tich WHERE ma_lua_chon=?").param(consent).update();
    }
    @Test void cashflowKeepsActualReceiptAndRefundDatesSeparateFromOperationalRevenue()throws Exception {
        var admin=taiKhoan("ADMIN");var buyer=taiKhoan("CUSTOMER");
        long normal=taoDon(buyer.id(),"DELIVERED",1),cancelled=taoDon(buyer.id(),"CANCELLED",1),pending=taoDon(buyer.id(),"DELIVERED",1),succeeded=taoDon(buyer.id(),"DELIVERED",1),mock=taoDon(buyer.id(),"DELIVERED",1);
        for(long order:List.of(normal,cancelled,pending,succeeded,mock))jdbc.sql("UPDATE lan_thanh_toan SET ngay_thanh_toan='2026-10-01 18:00:00' WHERE ma_don_hang=?").param(order).update();
        jdbc.sql("UPDATE don_hang SET phuong_thuc_thanh_toan='MOMO' WHERE ma_don_hang=?").param(mock).update();
        jdbc.sql("UPDATE lan_thanh_toan SET cong_thanh_toan='MOMO_MOCK' WHERE ma_don_hang=?").param(mock).update();
        refund(pending,admin.id(),"PENDING",null);refund(succeeded,admin.id(),"SUCCEEDED","2026-10-03 18:00:00");
        jdbc.sql("UPDATE lan_thanh_toan SET trang_thai='REFUND_PENDING' WHERE ma_don_hang=?").param(pending).update();
        jdbc.sql("UPDATE lan_thanh_toan SET trang_thai='REFUNDED' WHERE ma_don_hang=?").param(succeeded).update();
        try(var book=download("revenue",admin,"from","2026-10-02","to","2026-10-04")) {
            var cash=book.getSheet("Dòng tiền đã xác minh");
            assertThat(sum(cash,"Tiền đã thu")).isEqualByComparingTo("400000");
            assertThat(sum(cash,"Hoàn thực tế")).isEqualByComparingTo("100000");
            assertThat(sum(cash,"Đang chờ hoàn")).isEqualByComparingTo("100000");
            assertThat(sum(book.getSheet("Doanh thu vận hành"),"Doanh thu đủ điều kiện")).isEqualByComparingTo("100000");
            assertThat(cash.getRow(1).getCell(0).getLocalDateTimeCellValue().toLocalDate()).isEqualTo(java.time.LocalDate.of(2026,10,2));
            assertThat(cash.getRow(cash.getLastRowNum()).getCell(0).getLocalDateTimeCellValue().toLocalDate()).isEqualTo(java.time.LocalDate.of(2026,10,4));
        }
    }
    private void refund(long order,long admin,String status,String paidAt) {
        jdbc.sql("""
            INSERT INTO so_hoan_tien(ma_yeu_cau_hoan,ma_lan_thanh_toan,cong_thanh_toan,so_tien_thuc_thu,so_tien_yeu_cau,trang_thai,nguon_thuc_thu,correlation_id,khoa_idempotency,ma_nguoi_tao,ma_nguoi_cap_nhat,ngay_tao,ngay_cap_nhat,ma_chung_tu,ngay_thuc_chi)
            SELECT ?,ma_lan_thanh_toan,'COD',100000,100000,?,'COD_RECORDED',?,?,?,?,'2026-10-02 01:00:00','2026-10-02 01:00:00',?,? FROM lan_thanh_toan WHERE ma_don_hang=?
            """).params(UUID.randomUUID().toString(),status,UUID.randomUUID().toString(),UUID.randomUUID().toString(),admin,admin,paidAt==null?null:"QA-"+UUID.randomUUID(),paidAt,order).update();
    }
    private XSSFWorkbook download(String module,TaiKhoan admin,String... params)throws Exception {
        var request=get("/admin/exports/"+module+".xlsx").session(admin.session()).param("page","99");
        for(int i=0;i<params.length;i+=2)request.param(params[i],params[i+1]);
        return new XSSFWorkbook(new ByteArrayInputStream(mvc.perform(request).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray()));
    }
    private List<String> strings(XSSFWorkbook book) {
        var values=new ArrayList<String>();for(var sheet:book)for(var row:sheet)for(var cell:row)if(cell.getCellType()==CellType.STRING)values.add(cell.getStringCellValue());return values;
    }
    private static int column(Sheet sheet,String label) {for(var c:sheet.getRow(0))if(c.getStringCellValue().equals(label))return c.getColumnIndex();throw new AssertionError(label);}
    private static BigDecimal sum(Sheet sheet,String label) {var result=BigDecimal.ZERO;int c=column(sheet,label);for(var row:sheet)if(row.getRowNum()>0)result=result.add(BigDecimal.valueOf(row.getCell(c).getNumericCellValue()));return result;}
}
