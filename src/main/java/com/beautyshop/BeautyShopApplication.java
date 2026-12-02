package com.beautyshop;

import com.beautyshop.bootstrap.LocalDatabaseMigration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BeautyShopApplication {
    public static void main(String[] args) {
        if (java.util.Arrays.stream(args).anyMatch(a -> a.startsWith("--knowledge-import"))) {
            int result = com.beautyshop.bootstrap.KnowledgeImportCli.run(args, System.getenv(), System.out);
            if (result != 0) System.exit(result);
            return;
        }
        if (args.length == 1 && "--migrate-only".equals(args[0])) {
            LocalDatabaseMigration.run();
            return;
        }
        SpringApplication.run(BeautyShopApplication.class, args);
    }
}
