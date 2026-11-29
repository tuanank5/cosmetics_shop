package com.beautyshop.service;

import com.beautyshop.repository.LichSuTuVan_Store;
import java.time.Instant;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;

@Component
public class DonLichSuTuVan_Job {
    private final JdbcClient sql;
    private final LichSuTuVan_Store store;
    private final boolean enabled;
    private final ScheduledExecutorService timer=Executors.newSingleThreadScheduledExecutor(
        Thread.ofPlatform().daemon().name("history-cleanup").factory());
    private long cursor;
    private long backlog;
    private long oldest;
    private long errors;
    private long scanErrors;
    private volatile ThongKe stats=new ThongKe(0,0,0,null);

    public record ThongKe(long backlog,long oldestSeconds,long errors,Instant completedScan) {}
    public DonLichSuTuVan_Job(JdbcClient sql,LichSuTuVan_Store store,@Value("${app.history.cleanup-enabled:false}") boolean enabled) {
        this.sql=sql; this.store=store; this.enabled=store.activationAllowed(enabled);
    }
    public ThongKe stats() { return stats; }

    @PostConstruct void start() {
        if(enabled) timer.scheduleWithFixedDelay(this::run,60,10,TimeUnit.SECONDS);
    }
    @PreDestroy void stop() { timer.shutdownNow(); }

    public void run() {
        if(!enabled) return;
        var log=LoggerFactory.getLogger(getClass());
        try {
            // Only owner IDs cross the SQL/Mongo boundary, including disabled accounts.
            var owners=sql.sql("select ma_nguoi_dung from nguoi_dung where ma_nguoi_dung > ? order by ma_nguoi_dung limit 128")
                .param(cursor).query(Long.class).list();
            for(long owner:owners) {
                try {
                    var row=store.clean(owner);
                    backlog+=row.backlog();
                    oldest=Math.max(oldest,row.oldestSeconds());
                } catch(RuntimeException unavailable) {
                    errors++;
                    scanErrors++;
                    if(scanErrors==1) log.warn("AI-HISTORY chưa dọn được một phần dữ liệu. Sẽ thử lại.");
                }
                cursor=owner;
            }
            if(owners.size()<128) {
                stats=new ThongKe(backlog,oldest,errors,scanErrors==0 ? Instant.now() : stats.completedScan());
                if(oldest>=86400) log.warn("AI-HISTORY vượt SLA dọn 24 giờ. backlog={}, oldestSeconds={}",backlog,oldest);
                cursor=0; backlog=0; oldest=0; scanErrors=0;
            }
        } catch(RuntimeException unavailable) {
            errors++;
            stats=new ThongKe(stats.backlog(),stats.oldestSeconds(),errors,stats.completedScan());
            log.warn("AI-HISTORY chưa hoàn tất lượt dọn. Sẽ thử lại.");
        }
    }
}
