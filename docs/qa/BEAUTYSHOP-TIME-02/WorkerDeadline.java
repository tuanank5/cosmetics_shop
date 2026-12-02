package com.beautyshop.service;

import com.beautyshop.ai.RagProvider;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.support.TransactionTemplate;

public class WorkerDeadline {
    public static void main(String[] args) {
        var db = new DriverManagerDataSource("jdbc:mariadb://127.0.0.1:53362/time02_worker_retry",
            "time02_worker_retry",System.getenv("DB_PASSWORD"));
        Flyway.configure().dataSource(db).load().migrate();
        var jdbc = JdbcClient.create(db);
        var tx = new TransactionTemplate(new DataSourceTransactionManager(db));
        var providers = new DefaultListableBeanFactory().getBeanProvider(RagProvider.class);
        var worker = new DongBoTriThuc_Worker(jdbc,tx,null,null,providers,null,"qa");
        jdbc.sql("INSERT INTO dong_bo_tri_thuc(slug,hen_luc) VALUES ('time02', UTC_TIMESTAMP(6) + INTERVAL 1 HOUR)").update();
        worker.run();
        if (!"DISABLED".equals(state(jdbc))) throw new AssertionError("New PENDING job not claimed");
        jdbc.sql("UPDATE dong_bo_tri_thuc SET trang_thai='RETRY', hen_luc=UTC_TIMESTAMP(6)+INTERVAL 1 HOUR WHERE slug='time02'").update();
        worker.run();
        if (!"RETRY".equals(state(jdbc))) throw new AssertionError("Claimed a future retry");
        jdbc.sql("UPDATE dong_bo_tri_thuc SET hen_luc=UTC_TIMESTAMP(6)-INTERVAL 1 SECOND WHERE slug='time02'").update();
        worker.run();
        if (!"DISABLED".equals(state(jdbc))) throw new AssertionError("Due job not claimed");
        var seconds = jdbc.sql("SELECT TIMESTAMPDIFF(SECOND,UTC_TIMESTAMP(6),hen_luc) FROM dong_bo_tri_thuc WHERE slug='time02'")
            .query(Long.class).single();
        if (seconds < 55 || seconds > 60) throw new AssertionError("Incorrect retry deadline");
        System.out.println("PASS PENDING immediate; future retry deferred; due retry claimed; provider unavailable, retry in " + seconds + "s");
    }
    static String state(JdbcClient jdbc) {
        return jdbc.sql("SELECT trang_thai FROM dong_bo_tri_thuc WHERE slug='time02'").query(String.class).single();
    }
}
