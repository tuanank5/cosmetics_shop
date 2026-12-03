package com.beautyshop.bootstrap;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties={"app.ai.enabled=false","app.ai.index-initial-delay=3600000"})
@EnabledIfEnvironmentVariable(named="P01_MARIADB_TEST",matches="true")
class KnowledgeImportCliMariaDbTest {
    @Autowired JdbcClient jdbc;

    @Test void previewImportRepeatAndRejectWithoutApproval() throws Exception {
        String slug="cli-"+UUID.randomUUID();
        long brand=jdbc.sql("INSERT INTO thuong_hieu(ten_thuong_hieu,duong_dan) VALUES(?,?) RETURNING ma_thuong_hieu").params(slug,slug).query(Long.class).single();
        long category=jdbc.sql("INSERT INTO danh_muc(ten_danh_muc,duong_dan) VALUES(?,?) RETURNING ma_danh_muc").params(slug,slug).query(Long.class).single();
        long product=jdbc.sql("INSERT INTO san_pham(ten_san_pham,duong_dan,ma_danh_muc,ma_thuong_hieu) VALUES(?,?,?,?) RETURNING ma_san_pham").params(slug,slug,category,brand).query(Long.class).single();
        jdbc.sql("INSERT INTO bien_the_san_pham(ma_san_pham,sku,ten_bien_the,gia_ban) VALUES(?,?,?,1000)").params(product,slug,slug).update();
        long admin=jdbc.sql("INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) VALUES(?,'disabled','Fixture','ADMIN') RETURNING ma_nguoi_dung").param(slug+"@example.invalid").query(Long.class).single();
        var folder=Path.of("docs/qa/BEAUTYSHOP-MASTER-UPGRADE/runtime");
        Files.createDirectories(folder);
        var file=Files.createTempFile(folder,"knowledge-",".csv");
        String content="\uFEFF"+com.beautyshop.service.KienThucSanPham_Service.HEADER+"\r\n"+slug+",https://example.org/product,US,2026-01-01,\"Kem nhẹ, dưỡng ẩm\",,,,,,,,,\r\n";
        Files.writeString(file,content,StandardCharsets.UTF_8);
        Map<String,String> env=Map.of("DB_URL",System.getenv("DB_URL"),"DB_USER",System.getenv("DB_USER"),"DB_PASSWORD",System.getenv("DB_PASSWORD"));
        var bytes=new ByteArrayOutputStream();
        var output=new PrintStream(bytes,true,StandardCharsets.UTF_8);
        var preview=new String[]{"--knowledge-import="+file,"--admin-id="+admin};
        assertThat(KnowledgeImportCli.run(preview,env,output)).isZero();
        assertThat(count(product)).isZero();
        var apply=new String[]{preview[0],preview[1],"--apply"};
        assertThat(KnowledgeImportCli.run(apply,env,output)).isZero();
        assertThat(KnowledgeImportCli.run(apply,env,output)).isZero();
        assertThat(count(product)).isOne();
        assertThat(jdbc.sql("SELECT trang_thai FROM kien_thuc_san_pham WHERE ma_san_pham=?").param(product).query(String.class).single()).isEqualTo("DRAFT");
        assertThat(jdbc.sql("SELECT COUNT(*) FROM chi_muc_tu_van_json WHERE ma_doan LIKE ?").param("product:"+slug+":%").query(Long.class).single()).isZero();
        jdbc.sql("UPDATE nguoi_dung SET kich_hoat=FALSE WHERE ma_nguoi_dung=?").param(admin).update();
        assertThat(KnowledgeImportCli.run(apply,env,output)).isEqualTo(2);
        jdbc.sql("UPDATE nguoi_dung SET kich_hoat=TRUE WHERE ma_nguoi_dung=?").param(admin).update();
        Files.write(file,new byte[]{(byte)0xff});
        assertThat(KnowledgeImportCli.run(apply,env,output)).isEqualTo(2);
        Files.writeString(file,content.replace("https://example.org","http://example.org"));
        assertThat(KnowledgeImportCli.run(apply,env,output)).isEqualTo(2);
        assertThat(count(product)).isOne();
        assertThat(bytes.toString(StandardCharsets.UTF_8)).contains("PREVIEW:","DRAFT_SAVED:","INVALID:","IMPORT_FAILED:");
    }
    private long count(long product) {return jdbc.sql("SELECT COUNT(*) FROM kien_thuc_san_pham WHERE ma_san_pham=?").param(product).query(Long.class).single();}
}
