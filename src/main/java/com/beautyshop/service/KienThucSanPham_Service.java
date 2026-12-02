package com.beautyshop.service;

import com.beautyshop.config.GioVietNam;

import java.io.IOException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import org.apache.commons.csv.CSVFormat;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@PreAuthorize("hasRole('ADMIN')")
public class KienThucSanPham_Service {
    static final List<String> FIELDS=List.of("description_vi","skin_types_vi","skin_concerns_vi","usage_area_vi",
        "product_type_vi","texture_vi","key_ingredients_vi","verified_benefits_vi","how_to_use_vi","precautions_vi");
    public static final String HEADER="sku,source_url,source_market,source_checked_at,"+String.join(",",FIELDS);
    private static final Set<String> MIME=Set.of("text/csv","text/plain","application/vnd.ms-excel","application/csv");
    private static final Map<String,String> BRAND_DOMAINS=Map.of("CeraVe","cerave.com",
        "La Roche-Posay","laroche-posay.us","Bioderma","bioderma.us","The Ordinary","theordinary.com",
        "Eucerin","eucerinus.com","Avène","aveneusa.com","Vanicream","vanicream.com",
        "Paula’s Choice","paulaschoice.com");
    private final JdbcClient jdbc;
    public KienThucSanPham_Service(JdbcClient jdbc) {this.jdbc=jdbc;}

    public record Field(long product,String sku,String brand,String field,String oldValue,String value,String url,
                        String market,LocalDate date) {
        String hash(){return ChiMucVector_Repository.hash(String.join("\n",value,url,market,date.toString()));}
    }
    public record Preview(List<Field> fields,List<String> errors,List<String> validSkus) {}
    private record Product(long id,String brand) {}

    @Transactional(readOnly=true)
    public Preview preview(MultipartFile file) throws IOException {
        if(file.isEmpty() || file.getSize()>262144 || !MIME.contains(Objects.toString(file.getContentType(),"").split(";")[0])
                || !Objects.toString(file.getOriginalFilename(),"").toLowerCase(Locale.ROOT).endsWith(".csv"))
            throw new IllegalArgumentException("Chọn tệp CSV UTF-8 tối đa 256 KiB.");
        String input=StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(file.getBytes())).toString();
        var fields=new LinkedHashMap<String,Field>();
        var errors=new ArrayList<String>();
        var validSkus=new ArrayList<String>();
        var seen=new HashSet<String>();
        try(var csv=CSVFormat.RFC4180.builder().setHeader().setSkipHeaderRecord(true).get()
                .parse(new java.io.StringReader(input.replaceFirst("^\uFEFF","")))){
            var headers=csv.getHeaderNames();
            var wanted=new ArrayList<>(List.of(HEADER.split(",")));
            if(headers.contains("brand")) wanted.add("brand");
            if(headers.size()!=wanted.size() || !headers.containsAll(wanted))
                throw new IllegalArgumentException("Cấu trúc cột CSV không đúng mẫu.");
            for(var row:csv){
                if(row.getRecordNumber()>200) throw new IllegalArgumentException("CSV vượt quá 200 dòng.");
                try{
                    String sku=row.get("sku").strip();
                    if(!row.isConsistent() || !sku.matches("[A-Za-z0-9][A-Za-z0-9_-]{0,99}") || !seen.add(sku))
                        throw new IllegalArgumentException("SKU trùng hoặc dòng sai cấu trúc.");
                    var product=product(sku);
                    if(headers.contains("brand") && !product.brand().equals(row.get("brand").strip()))
                        throw new IllegalArgumentException("Thương hiệu không khớp SKU.");
                    String url=row.get("source_url").strip(),market=row.get("source_market").strip();
                    var uri=URI.create(url);
                    if(!"https".equals(uri.getScheme()) || uri.getUserInfo()!=null || uri.getPort()!=-1
                        || !Objects.toString(uri.getHost(),"").matches("(?i)(?:[a-z0-9-]+\\.)+[a-z]{2,24}")
                        || url.length()>1200 || !market.matches("[A-Z]{2}"))
                        throw new IllegalArgumentException("Thiếu nguồn HTTPS hoặc mã thị trường hợp lệ.");
                    String domain=BRAND_DOMAINS.get(product.brand());
                    if("US".equals(market) && domain!=null && !uri.getHost().equalsIgnoreCase(domain)
                        && !uri.getHost().toLowerCase(Locale.ROOT).endsWith("."+domain))
                        throw new IllegalArgumentException("Nguồn không khớp tên miền chính hãng tại Mỹ.");
                    var date=LocalDate.parse(row.get("source_checked_at"));
                    if(date.isAfter(LocalDate.now(GioVietNam.MUI_GIO)))throw new IllegalArgumentException("Ngày đối chiếu trong tương lai.");
                    int count=0;
                    for(String key:FIELDS){
                        String value=row.get(key).strip();
                        if(value.isEmpty())continue;
                        if("=+-@".indexOf(value.charAt(0))>=0 || !NoiDungTuVan.choPhep(value,4000)
                                || value.chars().anyMatch(c->c<32 && c!='\n' && c!='\r'))
                            throw new IllegalArgumentException("Nội dung không hợp lệ ở "+key+".");
                        String old=jdbc.sql("""
                            SELECT noi_dung FROM kien_thuc_san_pham WHERE ma_san_pham=? AND truong=? AND trang_thai='APPROVED'
                            """).params(product.id(),key).query(String.class).optional().orElse("");
                        var field=new Field(product.id(),sku,product.brand(),key,old,value,url,market,date);
                        var previous=fields.putIfAbsent(product.id()+":"+key,field);
                        if(previous!=null && !previous.hash().equals(field.hash()))
                            throw new IllegalArgumentException("Các SKU cùng sản phẩm có dữ liệu mâu thuẫn ở "+key+".");
                        count++;
                    }
                    if(count==0)throw new IllegalArgumentException("Dòng trống kiến thức.");
                    validSkus.add(sku);
                }catch(RuntimeException ex){
                    String message=ex instanceof IllegalArgumentException && ex.getClass()==IllegalArgumentException.class
                        && ex.getCause()==null ? ex.getMessage() : "Dữ liệu hoặc ngày đối chiếu không hợp lệ.";
                    String sku=row.isSet("sku")?row.get("sku").strip():"";
                    errors.add("Dòng "+(row.getRecordNumber()+1)+(sku.matches("[A-Za-z0-9_-]{1,100}")?" ("+sku+")":"")+": "+message);
                }
            }
        }
        if(seen.isEmpty())errors.add("CSV chưa có dữ liệu.");
        return new Preview(List.copyOf(fields.values()),List.copyOf(errors),List.copyOf(validSkus));
    }

    private Product product(String sku) {
        return jdbc.sql("""
            SELECT s.ma_san_pham,t.ten_thuong_hieu FROM bien_the_san_pham b JOIN san_pham s USING(ma_san_pham)
            JOIN thuong_hieu t USING(ma_thuong_hieu) WHERE BINARY b.sku=?
            """).param(sku).query((r,i)->new Product(r.getLong(1),r.getString(2))).optional()
            .orElseThrow(()->new IllegalArgumentException("SKU không tồn tại."));
    }

    @Transactional
    public void save(Preview preview) {
        if(!preview.errors().isEmpty())throw new IllegalArgumentException("Cần sửa CSV trước khi lưu.");
        for(var f:preview.fields()){
            if(!product(f.sku()).equals(new Product(f.product(),f.brand())))
                throw new IllegalArgumentException("SKU đã thay đổi sau khi xem trước.");
            jdbc.sql("""
                INSERT INTO kien_thuc_san_pham(ma_san_pham,truong,noi_dung,url_nguon,thi_truong,ngay_doi_chieu,bam)
                VALUES(?,?,?,?,?,?,?) ON DUPLICATE KEY UPDATE ma=ma
                """).params(f.product(),f.field(),f.value(),f.url(),f.market(),f.date(),f.hash()).update();
        }
    }

    @Transactional
    public void review(long id,boolean approve,String admin) {
        var item=jdbc.sql("SELECT ma_san_pham,truong FROM kien_thuc_san_pham WHERE ma=?")
            .param(id).query((r,i)->Map.entry(r.getLong(1),r.getString(2))).optional().orElseThrow();
        String slug=jdbc.sql("SELECT duong_dan FROM san_pham WHERE ma_san_pham=? FOR UPDATE")
            .param(item.getKey()).query(String.class).single();
        String state=jdbc.sql("SELECT trang_thai FROM kien_thuc_san_pham WHERE ma=? FOR UPDATE").param(id).query(String.class).single();
        if(!"DRAFT".equals(state))return;
        if(approve)jdbc.sql("""
            UPDATE kien_thuc_san_pham SET trang_thai='SUPERSEDED' WHERE ma_san_pham=? AND truong=? AND trang_thai='APPROVED'
            """).params(item.getKey(),item.getValue()).update();
        jdbc.sql("UPDATE kien_thuc_san_pham SET trang_thai=?,nguoi_duyet=?,ngay_duyet=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE ma=?")
            .params(approve?"APPROVED":"REJECTED",admin,id).update();
        if(approve)queue(slug);
    }

    @Transactional
    public void queue(String slug) {
        if(jdbc.sql("""
            UPDATE dong_bo_tri_thuc SET phien_ban=phien_ban+1,trang_thai='PENDING',khoa=NULL,lan_thu=0,
            hen_luc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),loi=NULL WHERE slug=?
            """).param(slug).update()!=1)throw new IllegalArgumentException("Không tìm thấy sản phẩm.");
    }
    public List<Map<String,Object>> status() {
        return jdbc.sql("""
            SELECT j.*,s.ten_san_pham,(SELECT GROUP_CONCAT(b.sku ORDER BY b.sku SEPARATOR ', ')
            FROM bien_the_san_pham b WHERE b.ma_san_pham=s.ma_san_pham) skus
            FROM dong_bo_tri_thuc j LEFT JOIN san_pham s ON s.duong_dan=j.slug ORDER BY j.slug
            """).query().listOfRows();
    }
    public List<Map<String,Object>> knowledge() {
        return jdbc.sql("""
            SELECT k.*,s.ten_san_pham FROM kien_thuc_san_pham k JOIN san_pham s USING(ma_san_pham)
            ORDER BY (k.trang_thai='DRAFT') DESC,k.ma DESC
            """).query().listOfRows();
    }
}
