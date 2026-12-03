package com.beautyshop.bootstrap;

import com.beautyshop.service.KienThucSanPham_Service;
import com.beautyshop.service.SuKienQuanTri_Service;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;

/** Local operator command. Starts no HTTP server, scheduler, model or embedding client. */
public final class KnowledgeImportCli {
    private KnowledgeImportCli() {}

    // Explicitly registered only by this command; deliberately not a scanned @Configuration.
    @EnableMethodSecurity
    @EnableTransactionManagement
    @Import({KienThucSanPham_Service.class, SuKienQuanTri_Service.class})
    static class CliConfig {}

    public static int run(String[] args, Map<String,String> env, PrintStream out) {
        var previous=SecurityContextHolder.getContext();
        try {
            if (args.length<2 || args.length>3 || Arrays.stream(args).distinct().count()!=args.length
                    || Arrays.stream(args).anyMatch(a->!a.startsWith("--knowledge-import=")
                        && !a.startsWith("--admin-id=") && !a.equals("--apply")))
                throw new IllegalArgumentException();
            String input=option(args,"--knowledge-import=");
            long actor=Long.parseLong(option(args,"--admin-id="));
            boolean apply=Arrays.asList(args).contains("--apply");
            Path root=Path.of("").toRealPath(), file=root.resolve(input).toRealPath();
            if (!file.startsWith(root) || !Files.isRegularFile(file) || Files.size(file)>262144)
                throw new IllegalArgumentException();
            String url=env.get("DB_URL"), password=env.get("DB_PASSWORD");
            if (url==null || !url.matches("jdbc:mariadb://(?:localhost|127[.]0[.]0[.]1)(?::[0-9]{1,5})?/[A-Za-z0-9_]+") || password==null)
                throw new IllegalArgumentException();
            var dataSource=new DriverManagerDataSource(url,env.getOrDefault("DB_USER","beautyshop"),password);
            var flyway=Flyway.configure().dataSource(dataSource).locations("classpath:db/migration")
                .ignoreMigrationPatterns(new String[0]).load();
            flyway.validate();
            if(flyway.info().pending().length!=0)throw new IllegalArgumentException();
            try(var context=new AnnotationConfigApplicationContext()) {
                context.register(CliConfig.class);
                context.registerBean(DataSource.class,()->dataSource);
                context.registerBean(JdbcClient.class,()->JdbcClient.create(dataSource));
                context.registerBean(PlatformTransactionManager.class,()->new DataSourceTransactionManager(dataSource));
                context.refresh();
                var jdbc=context.getBean(JdbcClient.class);
                var tx=new TransactionTemplate(context.getBean(PlatformTransactionManager.class));
                return tx.execute(status->{
                    var admin=jdbc.sql("SELECT ma_nguoi_dung FROM nguoi_dung WHERE ma_nguoi_dung=? AND vai_tro='ADMIN' AND kich_hoat=TRUE FOR UPDATE")
                        .param(actor).query(Long.class).optional();
                    if(admin.isEmpty())throw new IllegalArgumentException();
                    var security=SecurityContextHolder.createEmptyContext();
                    security.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                        User.withUsername(Long.toString(actor)).password("").roles("ADMIN").build(),null,
                        java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"))));
                    SecurityContextHolder.setContext(security);
                    try {
                        var service=context.getBean(KienThucSanPham_Service.class);
                        byte[] contents;
                        try(var stream=Files.newInputStream(file)) { contents=stream.readNBytes(262145); }
                        var preview=service.preview(file.getFileName().toString(),"text/csv",contents);
                        if(!preview.errors().isEmpty()) {
                            out.println("INVALID: "+preview.errors().size()+" dòng lỗi; không ghi dữ liệu.");
                            preview.errors().forEach(out::println);
                            return 2;
                        }
                        if(apply)service.save(preview);
                        out.printf("%s: %d SKU, %d trường. Chỉ DRAFT; không duyệt hoặc gọi embedding.%n",
                            apply?"DRAFT_SAVED":"PREVIEW",preview.validSkus().size(),preview.fields().size());
                        return 0;
                    } catch(java.io.IOException ex) { throw new IllegalArgumentException(ex); }
                });
            }
        } catch(Exception ex) {
            // Never print a JDBC URL, credentials, raw file contents or provider configuration.
            out.println("IMPORT_FAILED: kiểm tra tham số, CSV UTF-8 trong project, Admin hoạt động và database đã migrate.");
            return 2;
        } finally { SecurityContextHolder.setContext(previous); }
    }

    private static String option(String[] args,String prefix) {
        var values=Arrays.stream(args).filter(a->a.startsWith(prefix)).toList();
        if(values.size()!=1 || values.getFirst().length()==prefix.length())throw new IllegalArgumentException();
        return values.getFirst().substring(prefix.length());
    }
}
