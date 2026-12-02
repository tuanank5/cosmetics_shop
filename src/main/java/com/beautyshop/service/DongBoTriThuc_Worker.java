package com.beautyshop.service;

import com.beautyshop.ai.AiMetrics;
import com.beautyshop.ai.RagProvider;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
class DongBoTriThuc_Worker {
    private final JdbcClient jdbc;
    private final TransactionTemplate tx;
    private final TuVan_Service chat;
    private final ChiMucVector_Repository vectors;
    private final ObjectProvider<RagProvider> provider;
    private final AiMetrics metrics;
    private final String model;

    DongBoTriThuc_Worker(JdbcClient jdbc, TransactionTemplate tx, TuVan_Service chat,
            ChiMucVector_Repository vectors, ObjectProvider<RagProvider> provider, AiMetrics metrics,
            @Value("${app.ai.openai.embedding-model}") String model) {
        this.jdbc=jdbc; this.tx=tx; this.chat=chat; this.vectors=vectors;
        this.provider=provider; this.metrics=metrics; this.model=model;
    }

    private record Job(String slug, long version, int tries, String token) {}

    private Job claim() {
        return tx.execute(status -> {
            var next=jdbc.sql("""
                SELECT slug,phien_ban,lan_thu FROM dong_bo_tri_thuc
                WHERE trang_thai='PENDING' OR
                    (trang_thai IN ('RUNNING','RETRY','DISABLED') AND hen_luc<=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)))
                ORDER BY hen_luc,slug LIMIT 1 FOR UPDATE SKIP LOCKED
                """).query((r,i)->new Job(r.getString(1),r.getLong(2),r.getInt(3),UUID.randomUUID().toString()))
                .optional();
            next.ifPresent(j -> jdbc.sql("""
                UPDATE dong_bo_tri_thuc SET trang_thai='RUNNING',khoa=?,hen_luc=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))+INTERVAL 2 MINUTE
                WHERE slug=?
                """).params(j.token(),j.slug()).update());
            return next.orElse(null);
        });
    }

    @Scheduled(fixedDelayString="${app.ai.index-delay:5000}", initialDelayString="${app.ai.index-initial-delay:15000}")
    void run() {
        var job=claim();
        if(job==null) return;
        try {
            var ai=provider.getIfAvailable();
            if(ai==null || !chat.daCauHinh() || !vectors.hoatDong()) {
                finish(job,"DISABLED","Provider embedding chưa sẵn sàng.",60,job.tries());
                return;
            }
            var docs=chat.documents(job.slug());
            var changes=metrics.duringIndex(()->vectors.prepareProduct(job.slug(),docs,ai.embedding()));
            tx.executeWithoutResult(status -> {
                var owned=jdbc.sql("""
                    SELECT slug FROM dong_bo_tri_thuc WHERE slug=? AND phien_ban=? AND khoa=? FOR UPDATE
                    """).params(job.slug(),job.version(),job.token()).query(String.class).optional();
                if(owned.isEmpty()) return;
                vectors.apply(changes);
                jdbc.sql("""
                    UPDATE dong_bo_tri_thuc SET trang_thai=?,so_doan=?,mo_hinh=?,cap_nhat=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),
                    khoa=NULL,loi=NULL,lan_thu=0 WHERE slug=?
                    """).params(docs.isEmpty()?"INACTIVE":"READY",docs.size(),model,job.slug()).update();
            });
        } catch(RuntimeException failure) {
            int n=job.tries()+1;
            finish(job,n>=5?"FAILED":"RETRY","Đồng bộ thất bại ("+failure.getClass().getSimpleName()+").",
                5L << Math.min(n,8),n);
        }
    }

    private void finish(Job job,String state,String reason,long delay,int tries) {
        jdbc.sql("""
            UPDATE dong_bo_tri_thuc SET trang_thai=?,loi=?,khoa=NULL,lan_thu=?,
            hen_luc=TIMESTAMPADD(SECOND,?,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))) WHERE slug=? AND phien_ban=? AND khoa=?
            """).params(state,reason,tries,delay,job.slug(),job.version(),job.token()).update();
    }
}
