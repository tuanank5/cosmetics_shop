package com.beautyshop.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@org.springframework.boot.sql.init.dependency.DependsOnDatabaseInitialization
@Repository
class ChiMucVector_Repository {
    private final JdbcClient jdbc;
    private final boolean enabled;
    boolean hoatDong() { return enabled; }
    private final String model;

    ChiMucVector_Repository(DataSource db, @Value("${app.ai.vector.native:false}") boolean requested,
                           @Value("${app.ai.openai.embedding-model}") String model) {
        jdbc = JdbcClient.create(db);
        this.model = model;
        if (requested) {
            String[] parts = jdbc.sql("SELECT VERSION()").query(String.class).single().split("[.-]");
            int major = Integer.parseInt(parts[0]), minor = Integer.parseInt(parts[1]);
            enabled = major > 11 || major == 11 && (minor > 7 || minor == 7 && Integer.parseInt(parts[2]) >= 1);
        } else enabled = false;
        if (enabled) Flyway.configure().dataSource(db).locations("classpath:db/vector")
            .table("lich_su_vector").baselineOnMigrate(true).load().migrate();
    }

    static String hash(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    record Dong(Document doc, String hash, String vector) {}
    record ThayDoi(List<Dong> rows, java.util.Set<String> stale) {}

    ThayDoi prepare(List<Document> docs, EmbeddingModel embeddings) {
        var rows = new java.util.ArrayList<Dong>();
        var stale = new java.util.HashSet<>(jdbc.sql("SELECT ma_doan FROM chi_muc_tu_van").query(String.class).list());
        for (var doc : docs) {
            if (Thread.currentThread().isInterrupted()) throw new IllegalStateException("Đã dừng nạp.");
            String id = doc.getId();
            stale.remove(id);
            String hash = hash(doc.getText() + "|" + doc.getMetadata().get("sku") + "|" + doc.getMetadata().get("price"));
            if (jdbc.sql("SELECT COUNT(*) FROM chi_muc_tu_van WHERE ma_doan=? AND bam_noi_dung=? AND mo_hinh=? AND so_chieu=1536")
                .params(id, hash, model).query(Integer.class).single() > 0) continue;
            var vector = vector(embeddings.embed(doc.getText()));
            rows.add(new Dong(doc,hash,vector));
        }
        return new ThayDoi(rows,stale);
    }

    void apply(ThayDoi changes) {
        for (var row : changes.rows()) {
            var doc = row.doc();
            String id = doc.getId();
            int pos = id.lastIndexOf(':');
            String source = id.substring(0, pos);
            jdbc.sql("""
                INSERT INTO chi_muc_tu_van(ma_doan,loai_nguon,ma_nguon,sku,slug,thu_tu,bam_noi_dung,cap_nhat,mo_hinh,so_chieu,cong_khai,vector_nguon)
                VALUES(?,?,?,?,?,?,?,UTC_TIMESTAMP(6),?,1536,TRUE,VEC_FromText(?))
                ON DUPLICATE KEY UPDATE bam_noi_dung=VALUES(bam_noi_dung), cap_nhat=VALUES(cap_nhat),
                  sku=VALUES(sku), mo_hinh=VALUES(mo_hinh), vector_nguon=VALUES(vector_nguon)
                """).params(id, source.substring(0,source.indexOf(':')),source,doc.getMetadata().get("sku"),
                    doc.getMetadata().get("slug"),Integer.parseInt(id.substring(pos+1)),row.hash(),model,row.vector()).update();
        }
        for (String id : changes.stale()) jdbc.sql("DELETE FROM chi_muc_tu_van WHERE ma_doan=?").param(id).update();
    }

    List<String> search(float[] embedding) {
        return jdbc.sql("""
            SELECT ma_doan FROM chi_muc_tu_van WHERE cong_khai AND mo_hinh=? AND so_chieu=1536
              AND VEC_DISTANCE_COSINE(vector_nguon,VEC_FromText(?)) <= 0.45
            ORDER BY VEC_DISTANCE_COSINE(vector_nguon,VEC_FromText(?)) LIMIT 6
            """).params(model,vector(embedding),vector(embedding)).query(String.class).list();
    }

    private static String vector(float[] v) {
        if (v.length != 1536) throw new IllegalArgumentException("Sai số chiều embedding.");
        for (float x : v) if (!Float.isFinite(x)) throw new IllegalArgumentException("Embedding không hợp lệ.");
        return Arrays.toString(v);
    }
}
