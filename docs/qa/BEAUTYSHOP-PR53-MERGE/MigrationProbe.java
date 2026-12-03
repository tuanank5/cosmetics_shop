import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.internal.resolver.ChecksumCalculator;
import org.flywaydb.core.internal.resource.StringResource;
import com.fasterxml.jackson.databind.ObjectMapper;

class MigrationProbe {
    static final String USER=System.getenv("DB_USER"),PASSWORD=System.getenv("DB_PASSWORD");
    static Connection connection(String url)throws Exception{return DriverManager.getConnection(url,USER,PASSWORD);}
    static Flyway flyway(String url,String target){return Flyway.configure().dataSource(url,USER,PASSWORD).ignoreMigrationPatterns(new String[0]).target(target).load();}
    static void check(boolean value){if(!value)throw new AssertionError("Migration acceptance invariant failed");}
    static List<String> history(String url)throws Exception {
        var rows=new ArrayList<String>();
        try(var c=connection(url);var s=c.createStatement();var r=s.executeQuery("SELECT version,description,script,checksum,success FROM flyway_schema_history ORDER BY installed_rank")) {
            while(r.next())rows.add(r.getString(1)+":"+r.getString(2)+":"+r.getString(3)+":"+r.getInt(4)+":"+r.getBoolean(5));
        }
        return rows;
    }
    static void rejected(Statement sql,String query)throws Exception {
        try {sql.executeUpdate(query);throw new AssertionError("Constraint accepted invalid fixture");}
        catch(SQLException expected){check(expected.getSQLState().startsWith("23"));}
    }
    public static void main(String[] args)throws Exception {
        String source=System.getenv("DB_URL");check(source.matches("jdbc:mariadb://127[.]0[.]0[.]1:33491/qa_master_pr53_[a-z0-9_]+"));
        String suffix=UUID.randomUUID().toString().replace("-","").substring(0,12);
        String fresh="qa_pr53_fresh_"+suffix,upgrade="qa_pr53_upgrade_"+suffix;
        try(var c=connection(source);var s=c.createStatement()) {
            s.executeUpdate("CREATE DATABASE "+fresh+" CHARACTER SET utf8mb4");
            s.executeUpdate("CREATE DATABASE "+upgrade+" CHARACTER SET utf8mb4");
        }
        String prefix=source.substring(0,source.lastIndexOf('/')+1),freshUrl=prefix+fresh,upgradeUrl=prefix+upgrade;
        var full=flyway(freshUrl,"latest");int count=full.migrate().migrationsExecuted;full.validate();check(count==31);
        check(full.info().current().getVersion().toString().equals("34"));
        var previous=flyway(upgradeUrl,"33");check(previous.migrate().migrationsExecuted==30);previous.validate();
        var before=history(upgradeUrl);
        try(var c=connection(upgradeUrl);var s=c.createStatement()) {
            s.executeUpdate("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) VALUES('probe@example.invalid','disabled','QA','ADMIN')");
            s.executeUpdate("""
                INSERT INTO don_hang(ma_don_hang_hien_thi,ma_nguoi_dung,ten_nguoi_nhan,sdt_nguoi_nhan,dia_chi_khi_dat,tam_tinh,tong_thanh_toan,trang_thai,phuong_thuc_thanh_toan,ngay_tao)
                VALUES('PR53-SENTINEL',1,'QA','0','QA',123456,123456,'SHIPPING','COD','2026-12-01 18:30:00')
                """);
            s.executeUpdate("INSERT INTO van_chuyen(ma_don_hang,trang_thai) VALUES(1,'SHIPPING')");
        }
        var next=flyway(upgradeUrl,"latest");check(next.migrate().migrationsExecuted==1);next.validate();check(next.migrate().migrationsExecuted==0);
        check(history(upgradeUrl).subList(0,before.size()).equals(before));check(history(upgradeUrl).equals(history(freshUrl)));
        try(var c=connection(upgradeUrl);var s=c.createStatement()) {
            try(var r=s.executeQuery("SELECT tong_thanh_toan,ngay_tao FROM don_hang WHERE ma_don_hang=1")) {check(r.next());check(r.getBigDecimal(1).intValueExact()==123456);check(r.getTimestamp(2).toLocalDateTime().equals(java.time.LocalDateTime.of(2026,12,1,18,30)));}
            try(var r=s.executeQuery("SELECT phien_ban,ma_van_don,ban_giao_luc FROM van_chuyen WHERE ma_don_hang=1")){check(r.next());check(r.getLong(1)==0 && r.getString(2)==null && r.getTimestamp(3)==null);}
            try(var r=s.executeQuery("SELECT COUNT(*) FROM lich_su_van_chuyen")){check(r.next() && r.getInt(1)==0);}
            rejected(s,"INSERT INTO bien_nhan_cap_nhat_sku VALUES(UUID(),1,REPEAT('a',64),0,UTC_TIMESTAMP())");
            rejected(s,"INSERT INTO bien_nhan_cap_nhat_sku VALUES(UUID(),999999,REPEAT('a',64),1,UTC_TIMESTAMP())");
            String id=UUID.randomUUID().toString();String receipt="INSERT INTO bien_nhan_cap_nhat_sku VALUES('"+id+"',1,REPEAT('a',64),1,UTC_TIMESTAMP())";
            s.executeUpdate(receipt);rejected(s,receipt);
            rejected(s,"INSERT INTO lich_su_van_chuyen(ma_don_hang,ma_admin,trang_thai) VALUES(999999,1,'SHIPPING')");
            s.executeUpdate("INSERT INTO lich_su_van_chuyen(ma_don_hang,ma_admin,trang_thai) VALUES(1,1,'SHIPPING')");
            try(var r=s.executeQuery("SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='lich_su_van_chuyen' AND INDEX_NAME='ix_lich_su_van_chuyen'")){check(r.next() && r.getInt(1)==2);}
        }
        int checksum=ChecksumCalculator.calculate(new StringResource(Files.readString(Path.of("src/main/resources/db/migration/V34__cap_nhat_sku_va_van_chuyen.sql"))));check(checksum==-200607138);
        var process=new ProcessBuilder("git","show","5ce4e9d:src/main/resources/db/migration/V34__gio_viet_nam.sql").start();
        int old=ChecksumCalculator.calculate(new StringResource(new String(process.getInputStream().readAllBytes(),StandardCharsets.UTF_8)));check(process.waitFor()==0 && old==1107788507);
        var result=new LinkedHashMap<String,Object>();result.put("fresh_schema",fresh);result.put("upgrade_schema",upgrade);result.put("server","127.0.0.1:33491");result.put("fresh_migrations",count);result.put("upgrade_migrations",1);result.put("replay_migrations",0);result.put("current_v34_checksum",checksum);result.put("historical_time_v34_checksum",old);result.put("old_history_unchanged",true);result.put("sentinel_preserved",true);result.put("constraint_rejections",4);result.put("history_initially_empty",true);result.put("status","PASS");
        new ObjectMapper().writerWithDefaultPrettyPrinter().writeValue(Path.of("docs/qa/BEAUTYSHOP-PR53-MERGE/v34-probe.json").toFile(),result);
        System.out.println("PASS fresh, V33 upgrade, validate, snapshot, FK/CHECK/unique/index and lineage");
    }
}
