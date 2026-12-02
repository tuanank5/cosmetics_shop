package com.beautyshop.bootstrap;

import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class FlywayPreflight_Config {
    @Bean
    FlywayMigrationStrategy beautyShopFlywayMigration() {
        return flyway -> {
            var config = flyway.getConfiguration();
            MariaDbCollationPreflight.check(config.getDataSource(), config.getTable());
            flyway.migrate();
        };
    }
}
