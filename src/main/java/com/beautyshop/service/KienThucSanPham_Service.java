package com.beautyshop.service;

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
    private final SuKienQuanTri_Service audit;
    private final Object queuedInReviewTransaction=new Object();
    public KienThucSanPham_Service(JdbcClient jdbc,SuKienQuanTri_Service audit) {this.jdbc=jdbc;this.audit=audit;}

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
        return preview(file.getOriginalFilename(),file.getContentType(),file.getBytes());
    }

    /** Shared by the Admin upload and the local import command; neither path approves evidence. */
    @Transactional(readOnly=true)
    public Preview preview(String filename,String contentType,byte[] bytes) throws IOException {
        if(bytes.length==0 || bytes.length>262144 || !MIME.contains(Objects.toString(contentType,"").split(";")[0])
                || !Objects.toString(filename,"").toLowerCase(Locale.ROOT).endsWith(".csv"))
            throw new IllegalArgumentException("Chọn tệp CSV UTF-8 tối đa 256 KiB.");
        String input=StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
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
                    if(date.isAfter(LocalDate.now()))throw new IllegalArgumentException("Ngày đối chiếu trong tương lai.");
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

    public record Selection(long id,String snapshot,boolean verified) {}
    public record KnowledgePage(List<Map<String,Object>> rows,long total,int page,int pages) {}
    private static final Set<String> STATES=Set.of("DRAFT","APPROVED","REJECTED","SUPERSEDED");
    private static final Set<String> JOB_STATES=Set.of("PENDING","RUNNING","READY","FAILED","RETRY","DISABLED","INACTIVE");
    private static final String EVIDENCE_SELECT="""
        SELECT k.*,s.ten_san_pham,t.ten_thuong_hieu,
        (SELECT GROUP_CONCAT(CONCAT(a.ma,':',a.bam) ORDER BY a.ma SEPARATOR ',')
         FROM kien_thuc_san_pham a WHERE a.ma_san_pham=k.ma_san_pham AND a.truong=k.truong
         AND a.trang_thai='APPROVED') approved_version,
        (SELECT GROUP_CONCAT(b.sku ORDER BY b.sku SEPARATOR ', ') FROM bien_the_san_pham b
         WHERE b.ma_san_pham=k.ma_san_pham) skus
        FROM kien_thuc_san_pham k JOIN san_pham s USING(ma_san_pham)
        JOIN thuong_hieu t USING(ma_thuong_hieu)
        """;

    /** No writes: the confirmation page always displays current, server-read evidence. */
    @Transactional(readOnly=true)
    public List<Map<String,Object>> prepareReview(List<Selection> selections,boolean approve) {
        var ids=selectionIds(selections);
        var rows=jdbc.sql(EVIDENCE_SELECT+" WHERE k.ma IN (:ids) ORDER BY k.ma_san_pham,k.truong,k.ma")
            .param("ids",ids).query().listOfRows();
        validateSelection(selections,rows,approve);
        return decorate(rows);
    }

    @Transactional(isolation=org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public int reviewBatch(List<Selection> selections,boolean approve) {
        var ids=selectionIds(selections);
        // Match the catalog lock order. Serialize replacement of evidence per product,
        // then compare the full snapshot, including the previously approved evidence.
        var products=jdbc.sql("SELECT DISTINCT ma_san_pham FROM kien_thuc_san_pham WHERE ma IN (:ids) ORDER BY ma_san_pham")
            .param("ids",ids).query(Long.class).list();
        var slugs=new LinkedHashSet<String>();
        for(long product:products) slugs.add(jdbc.sql("SELECT duong_dan FROM san_pham WHERE ma_san_pham=? FOR UPDATE")
            .param(product).query(String.class).single());
        var rows=jdbc.sql(EVIDENCE_SELECT+" WHERE k.ma IN (:ids) ORDER BY k.ma FOR UPDATE")
            .param("ids",ids).query().listOfRows();
        var events=new HashMap<Long,SuKienQuanTri_Service.SuKien>();
        for(long id:ids) events.put(id,audit.batDau(approve?SuKienQuanTri_Service.HanhDong.KNOWLEDGE_APPROVE
            :SuKienQuanTri_Service.HanhDong.KNOWLEDGE_REJECT,"PRODUCT_KNOWLEDGE",id));
        validateSelection(selections,rows,approve);
        String admin=SuKienQuanTri_Service.phienAdmin().getUsername();
        for(var row:rows) {
            long id=((Number)row.get("ma")).longValue();
            if(approve) jdbc.sql("""
                UPDATE kien_thuc_san_pham SET trang_thai='SUPERSEDED'
                WHERE ma_san_pham=? AND truong=? AND trang_thai='APPROVED'
                """).params(row.get("ma_san_pham"),row.get("truong")).update();
            int changed=jdbc.sql("""
                UPDATE kien_thuc_san_pham SET trang_thai=?,nguoi_duyet=?,ngay_duyet=UTC_TIMESTAMP(6)
                WHERE ma=? AND trang_thai='DRAFT' AND bam=?
                """).params(approve?"APPROVED":"REJECTED",admin,id,row.get("bam")).update();
            if(changed!=1) throw new IllegalArgumentException("Dữ liệu đã thay đổi. Tải lại trang và đối chiếu lại.");
            // Audit allowlist: IDs, actor, time, and state codes only (DRAFT=0, APPROVED=1, REJECTED=-1).
            audit.thanhCong(events.get(id),id,0,approve?1:-1);
        }
        if(approve) for(String slug:slugs) queueReviewedProduct(slug);
        return rows.size();
    }

    @SuppressWarnings("unchecked")
    private void queueReviewedProduct(String slug) {
        Set<String> queued=(Set<String>)org.springframework.transaction.support.TransactionSynchronizationManager.getResource(queuedInReviewTransaction);
        if(queued==null) {
            queued=new HashSet<>();
            org.springframework.transaction.support.TransactionSynchronizationManager.bindResource(queuedInReviewTransaction,queued);
            org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
                new org.springframework.transaction.support.TransactionSynchronization() {
                    @Override public void afterCompletion(int status) {
                        org.springframework.transaction.support.TransactionSynchronizationManager.unbindResourceIfPossible(queuedInReviewTransaction);
                    }
                });
        }
        if(queued.add(slug))queue(slug);
    }

    static List<Long> selectionIds(List<Selection> selections) {
        if(selections==null || selections.isEmpty() || selections.size()>50)
            throw new IllegalArgumentException("Chọn từ 1 đến 50 trường trên trang hiện tại.");
        var ids=new LinkedHashSet<Long>();
        for(var selected:selections) if(selected==null || selected.id()<=0 || selected.snapshot()==null
                || !selected.snapshot().matches("[a-f0-9]{64}") || !ids.add(selected.id()))
            throw new IllegalArgumentException("Lựa chọn trùng hoặc không hợp lệ.");
        return List.copyOf(ids);
    }

    static void validateSelection(List<Selection> selections,List<Map<String,Object>> rows,boolean approve) {
        selectionIds(selections);
        if(rows.size()!=selections.size())throw new IllegalArgumentException("Không tìm thấy đủ trường đã chọn. Tải lại trang.");
        var byId=new HashMap<Long,Selection>();
        selections.forEach(s->byId.put(s.id(),s));
        var fields=new HashSet<String>();
        for(var row:rows) {
            var selected=byId.get(((Number)row.get("ma")).longValue());
            if(selected==null || !"DRAFT".equals(row.get("trang_thai")) || !snapshot(row).equals(selected.snapshot()))
                throw new IllegalArgumentException("Dữ liệu hoặc bằng chứng cũ đã thay đổi. Tải lại trang và đối chiếu lại.");
            if(approve) {
                if(!selected.verified())throw new IllegalArgumentException("Phải đánh dấu đã thực sự đối chiếu nguồn cho từng trường được duyệt.");
                String reason=blockedReason(row);
                if(!reason.isEmpty())throw new IllegalArgumentException(reason);
                if(!fields.add(row.get("ma_san_pham")+":"+row.get("truong")))
                    throw new IllegalArgumentException("Các bản nháp cùng trường của một sản phẩm mâu thuẫn. Chỉ chọn một bằng chứng để duyệt.");
            }
        }
    }

    static String snapshot(Map<String,Object> row) {
        var value=new StringBuilder();
        for(String key:List.of("ma","ma_san_pham","truong","noi_dung","url_nguon","thi_truong",
                "ngay_doi_chieu","bam","trang_thai","approved_version","ten_thuong_hieu")) {
            String part=Objects.toString(row.get(key),"");
            value.append(part.length()).append(':').append(part);
        }
        return ChiMucVector_Repository.hash(value.toString());
    }

    static String blockedReason(Map<String,Object> row) {
        try {
            String content=Objects.toString(row.get("noi_dung"),"").strip();
            String normalized=NoiDungTuVan.chuanHoa(java.text.Normalizer.normalize(content,java.text.Normalizer.Form.NFKC))
                .replaceAll("\\p{Cf}","").replaceAll("(?U)\\s+"," ");
            if(normalized.matches("(?s).*(chua (doi chieu|kiem (chung|nguon|tra)|xac minh)|mau thuan|chua co bang chung|unverified|not verified|not checked|conflicting).*"))
                return "Nội dung chưa đối chiếu hoặc có mâu thuẫn; cần bổ sung bằng chứng trước khi duyệt.";
            if(!FIELDS.contains(row.get("truong")) || !NoiDungTuVan.choPhep(content,4000)
                    || "=+-@".indexOf(content.charAt(0))>=0)
                return "Nội dung không đủ điều kiện duyệt.";
            String url=Objects.toString(row.get("url_nguon"),""),market=Objects.toString(row.get("thi_truong"),"");
            var uri=URI.create(url);
            if(!"https".equals(uri.getScheme()) || uri.getUserInfo()!=null || uri.getPort()!=-1 || url.length()>1200
                    || !Objects.toString(uri.getHost(),"").matches("(?i)(?:[a-z0-9-]+\\.)+[a-z]{2,24}")
                    || !market.matches("[A-Z]{2}"))return "Thiếu URL nguồn HTTPS hoặc thị trường hợp lệ.";
            String domain=BRAND_DOMAINS.get(Objects.toString(row.get("ten_thuong_hieu"),""));
            if("US".equals(market) && domain!=null && !uri.getHost().equalsIgnoreCase(domain)
                    && !uri.getHost().toLowerCase(Locale.ROOT).endsWith("."+domain))return "URL nguồn không khớp hãng.";
            var date=LocalDate.parse(Objects.toString(row.get("ngay_doi_chieu"),""));
            if(date.isAfter(LocalDate.now()))return "Ngày đối chiếu chưa hợp lệ.";
        } catch(RuntimeException ex) { return "Thiếu bằng chứng hợp lệ; cần đối chiếu lại nguồn."; }
        return "";
    }

    private static List<Map<String,Object>> decorate(List<Map<String,Object>> rows) {
        return rows.stream().map(row->{
            Map<String,Object> copy=new LinkedHashMap<>(row);
            copy.put("snapshot",snapshot(row));
            copy.put("blocked_reason",blockedReason(row));
            return copy;
        }).toList();
    }

    @Transactional
    public void queue(String slug) {
        if(jdbc.sql("""
            UPDATE dong_bo_tri_thuc SET phien_ban=phien_ban+1,trang_thai='PENDING',khoa=NULL,lan_thu=0,
            hen_luc=UTC_TIMESTAMP(6),loi=NULL WHERE slug=?
            """).param(slug).update()!=1)throw new IllegalArgumentException("Không tìm thấy sản phẩm.");
    }
    public List<Map<String,Object>> status() {
        return status("");
    }
    @Transactional(readOnly=true)
    public List<Map<String,Object>> status(String state) {
        if(!state.isEmpty() && !JOB_STATES.contains(state))throw new IllegalArgumentException("Trạng thái job không hợp lệ.");
        return jdbc.sql("""
            SELECT j.*,s.ten_san_pham,(SELECT GROUP_CONCAT(b.sku ORDER BY b.sku SEPARATOR ', ')
            FROM bien_the_san_pham b WHERE b.ma_san_pham=s.ma_san_pham) skus
            FROM dong_bo_tri_thuc j LEFT JOIN san_pham s ON s.duong_dan=j.slug
            WHERE (:state='' OR j.trang_thai=:state) ORDER BY j.slug
            """).param("state",state).query().listOfRows();
    }
    @Transactional(readOnly=true)
    public KnowledgePage knowledge(String sku,String name,String state,String field,int page) {
        if((!state.isEmpty() && !STATES.contains(state)) || (!field.isEmpty() && !FIELDS.contains(field))
                || sku.length()>100 || name.length()>200 || page<0 || page>1000000)
            throw new IllegalArgumentException("Bộ lọc không hợp lệ.");
        // LOCATE treats user input literally, including '%' and '_'; no SQL wildcard surprise.
        String where="""
            WHERE (:state='' OR k.trang_thai=:state) AND (:field='' OR k.truong=:field)
            AND (:name='' OR LOCATE(:name,s.ten_san_pham)>0)
            AND (:sku='' OR EXISTS(SELECT 1 FROM bien_the_san_pham b WHERE b.ma_san_pham=k.ma_san_pham AND LOCATE(:sku,b.sku)>0))
            """;
        long total=jdbc.sql("SELECT COUNT(*) FROM kien_thuc_san_pham k JOIN san_pham s USING(ma_san_pham) "+where)
            .param("state",state).param("field",field).param("name",name).param("sku",sku).query(Long.class).single();
        int pages=(int)Math.max(1,(total+49)/50),current=Math.min(page,pages-1);
        var rows=jdbc.sql(EVIDENCE_SELECT+where+" ORDER BY k.ma_san_pham,k.truong,k.ma DESC LIMIT 50 OFFSET :offset")
            .param("state",state).param("field",field).param("name",name).param("sku",sku).param("offset",current*50)
            .query().listOfRows();
        return new KnowledgePage(decorate(rows),total,current,pages);
    }
}
