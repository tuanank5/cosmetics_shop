package com.beautyshop.backup;

import com.beautyshop.security.PhienNguoiDung;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class QuanLySaoLuu_Service {
    private final Environment env;
    private final JdbcClient jdbc;
    private final TransactionTemplate tx;
    private final ObjectMapper json;
    public QuanLySaoLuu_Service(Environment env,JdbcClient jdbc,TransactionTemplate tx,ObjectMapper json) {
        this.env=env; this.jdbc=jdbc; this.tx=tx; this.json=json;
    }
    private String config() { return env.getProperty("BEAUTYSHOP_BACKUP_CONFIG",""); }
    public boolean duocPhep(PhienNguoiDung user) {
        return user!=null && Arrays.stream(env.getProperty("BACKUP_OPERATOR_IDS","").split(","))
            .map(String::strip).anyMatch(Long.toString(user.getMaNguoiDung())::equals)
            && user.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN"));
    }
    public boolean sanSang() {
        if (config().isBlank()) return false;
        try {
            Path external=Path.of(config()).toRealPath();
            Path python=Path.of(env.getProperty("BACKUP_PYTHON",""));
            return !external.startsWith(Path.of("").toRealPath()) && Files.isRegularFile(external)
                && python.isAbsolute() && Files.isRegularFile(python);
        } catch (java.io.IOException | java.nio.file.InvalidPathException invalid) { return false; }
    }
    public List<Map<String,Object>> danhSach() {
        return jdbc.sql("SELECT * FROM tac_vu_sao_luu ORDER BY ngay_tao DESC LIMIT 50").query().listOfRows();
    }
    public List<Map<String,Object>> nhatKy() {
        return jdbc.sql("SELECT tac_vu,ma_admin,ngay,thao_tac FROM nhat_ky_sao_luu ORDER BY ma DESC LIMIT 50").query().listOfRows();
    }
    private void kiemTra(PhienNguoiDung user) {
        if (!duocPhep(user)) throw new AccessDeniedException("Chưa được phân công vận hành backup.");
        if (!sanSang()) throw new IllegalStateException("Kho sao lưu chưa được cấu hình.");
    }
    public void tao(PhienNguoiDung user) {
        kiemTra(user);
        tx.executeWithoutResult(s->{
            jdbc.sql("SELECT ma FROM dieu_phoi_sao_luu WHERE ma=1 FOR UPDATE").query(Integer.class).single();
            if (jdbc.sql("SELECT COUNT(*) FROM tac_vu_sao_luu WHERE trang_thai IN ('RUNNING','PENDING') OR ngay_tao>TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 5 MINUTE").query(Long.class).single()>0)
                throw new IllegalStateException("Đã có yêu cầu gần đây hoặc tác vụ đang chạy.");
            String id=UUID.randomUUID().toString();
            jdbc.sql("INSERT INTO tac_vu_sao_luu(ma,ma_admin,ngay_tao,cap_nhat,trang_thai) VALUES(?,?,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),'PENDING')")
                .params(id,user.getMaNguoiDung()).update();
            ghi(id,user.getMaNguoiDung(),"CREATE");
        });
    }
    private void ghi(String id,long actor,String action) {
        jdbc.sql("INSERT INTO nhat_ky_sao_luu(tac_vu,ma_admin,thao_tac,ngay) VALUES(?,?,?,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)))").params(id,actor,action).update();
    }
    private final java.util.concurrent.ExecutorService executor =
        java.util.concurrent.Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().name("beautyshop-backup").factory());
    private final java.util.concurrent.atomic.AtomicBoolean dangChay = new java.util.concurrent.atomic.AtomicBoolean();

    @jakarta.annotation.PreDestroy
    void dongWorker() { executor.shutdownNow(); }

    @Scheduled(initialDelay=30000,fixedDelay=15000)
    public void kichHoatWorker() {
        if (!sanSang() || !dangChay.compareAndSet(false,true)) return;
        executor.execute(()->{
            try { xuLy(); }
            finally { dangChay.set(false); }
        });
    }
    public void xuLy() {
        if (!sanSang()) return;
        var id=tx.execute(s->{
            jdbc.sql("SELECT ma FROM dieu_phoi_sao_luu WHERE ma=1 FOR UPDATE").query(Integer.class).single();
            ghiNhanGianDoan();
            var pending=jdbc.sql("SELECT ma FROM tac_vu_sao_luu WHERE trang_thai='PENDING' ORDER BY ngay_tao LIMIT 1 FOR UPDATE").query(String.class).optional();
            pending.ifPresent(ma->jdbc.sql("UPDATE tac_vu_sao_luu SET trang_thai='RUNNING',cap_nhat=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE ma=?").param(ma).update());
            return pending.orElse(null);
        });
        if (id==null) return;
        try {
            long admin=jdbc.sql("SELECT t.ma_admin FROM tac_vu_sao_luu t JOIN nguoi_dung n ON n.ma_nguoi_dung=t.ma_admin WHERE t.ma=? AND n.kich_hoat AND n.vai_tro='ADMIN'")
                .param(id).query(Long.class).single();
            if (Arrays.stream(env.getProperty("BACKUP_OPERATOR_IDS","").split(",")).map(String::strip).noneMatch(Long.toString(admin)::equals))
                throw new AccessDeniedException("Quyền backup đã thay đổi.");
            var result=chay("create",id);
            jdbc.sql("UPDATE tac_vu_sao_luu SET trang_thai='PARTIAL',dung_luong=?,flyway=?,nguon=?,sha256=?,ghi_chu='Chờ đối soát liên kho và diễn tập restore',cap_nhat=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE ma=? AND trang_thai='RUNNING'")
                .params(result.required("bytes").asLong(),result.required("flyway").asText(),result.required("sources").asText(),result.required("sha256").asText(),id).update();
        } catch (Exception ex) {
            jdbc.sql("UPDATE tac_vu_sao_luu SET trang_thai='FAILED',ghi_chu='Kiểm tra kho lưu, quyền đọc và công cụ dump',cap_nhat=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE ma=?").param(id).update();
        }
    }
    public int ghiNhanGianDoan() {
        return jdbc.sql("UPDATE tac_vu_sao_luu SET trang_thai='FAILED',ghi_chu='Tác vụ gián đoạn',cap_nhat=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE trang_thai='RUNNING' AND cap_nhat<TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 31 MINUTE").update();
    }
    public void kiemTraTep(PhienNguoiDung user,UUID id) {
        kiemTra(user);
        String expected=jdbc.sql("SELECT sha256 FROM tac_vu_sao_luu WHERE ma=? AND trang_thai IN ('PARTIAL','READY','VERIFIED')").param(id.toString())
            .query(String.class).optional().orElseThrow(()->new IllegalStateException("Tác vụ chưa có archive."));
        tx.executeWithoutResult(s->{
            jdbc.sql("SELECT ma FROM tac_vu_sao_luu WHERE ma=? FOR UPDATE").param(id.toString()).query(String.class).single();
            int active=jdbc.sql("""
                SELECT COUNT(*) FROM nhat_ky_sao_luu n WHERE n.tac_vu=? AND n.thao_tac='VERIFY_START'
                  AND n.ngay>TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 31 MINUTE AND NOT EXISTS(SELECT 1 FROM nhat_ky_sao_luu f
                    WHERE f.tac_vu=n.tac_vu AND f.ma>n.ma AND f.thao_tac IN ('HASH_OK','HASH_FAILED'))
                """).param(id.toString()).query(Integer.class).single();
            if (active>0) throw new IllegalStateException("Tác vụ đang được kiểm tra.");
            ghi(id.toString(),user.getMaNguoiDung(),"VERIFY_START");
        });
        boolean ok=false;
        String state="PARTIAL";
        try {
            var result=chay("verify",id.toString());
            state=result.required("status").asText();
            ok=Set.of("READY","VERIFIED","PARTIAL").contains(state) && expected.equals(result.required("sha256").asText());
        }
        catch (Exception ignored) { /* Report failure without exposing filesystem details. */ }
        ghi(id.toString(),user.getMaNguoiDung(),ok?"HASH_OK":"HASH_FAILED");
        if (!ok) {
            jdbc.sql("UPDATE tac_vu_sao_luu SET trang_thai='FAILED',ghi_chu='Tệp thiếu hoặc sai SHA-256' WHERE ma=?").param(id.toString()).update();
            throw new IllegalStateException("Không xác minh được tính toàn vẹn.");
        }
        jdbc.sql("UPDATE tac_vu_sao_luu SET trang_thai=?,ghi_chu=?,cap_nhat=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)) WHERE ma=?")
            .params(state,state.equals("PARTIAL")?"Chờ biên bản đối soát":"Đã xác minh biên bản vận hành",id.toString()).update();
    }
    private com.fasterxml.jackson.databind.JsonNode chay(String action,String id) throws Exception {
        ProcessBuilder b=new ProcessBuilder(env.getRequiredProperty("BACKUP_PYTHON"),"-I",
            Path.of("scripts/backup/archive.py").toAbsolutePath().toString(),action,id);
        b.environment().put("BEAUTYSHOP_BACKUP_CONFIG",config());
        if (action.equals("create")) {
            var sql=java.net.URI.create(env.getRequiredProperty("spring.datasource.url").substring(5));
            b.environment().put("BACKUP_EXPECT_SCHEMA",sql.getPath().substring(1));
            b.environment().put("BACKUP_EXPECT_SQL_HOST",sql.getHost());
            b.environment().put("BACKUP_EXPECT_SQL_PORT",Integer.toString(sql.getPort()<0?3306:sql.getPort()));
            var mongo=new com.mongodb.ConnectionString(env.getRequiredProperty("spring.data.mongodb.uri"));
            b.environment().put("BACKUP_EXPECT_MONGO",Objects.requireNonNull(mongo.getDatabase()));
            b.environment().put("BACKUP_EXPECT_MONGO_HOSTS",String.join(",",mongo.getHosts()));
            b.environment().put("BACKUP_EXPECT_PRODUCTS",env.getProperty("beautyshop.product-images.directory","assets-raw/products"));
            b.environment().put("BACKUP_EXPECT_SKU",env.getProperty("app.uploads.sku-dir","uploads/sku"));
            if (env.getProperty("app.history.enabled",Boolean.class,false)) {
                String ledger=env.getProperty("app.history.ledger-db","");
                if (ledger.isBlank()) throw new IllegalStateException("Thiếu namespace ledger AI.");
                b.environment().put("BACKUP_EXPECT_LEDGER",ledger);
            }
        }
        b.redirectError(ProcessBuilder.Redirect.DISCARD);
        Process process=b.start();
        try {
            if (!process.waitFor(30,TimeUnit.MINUTES) || process.exitValue()!=0) throw new java.io.IOException();
            return json.readTree(process.getInputStream().readNBytes(4096));
        } finally {
            if (process.isAlive()) { process.descendants().forEach(ProcessHandle::destroyForcibly); process.destroyForcibly(); }
        }
    }
}
