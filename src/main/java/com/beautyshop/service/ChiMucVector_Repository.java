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
    private final boolean nativeVector;
    private final String table;
    boolean hoatDong() { return enabled; }
    private final String model;

    ChiMucVector_Repository(DataSource db, @Value("${app.ai.vector.native:false}") boolean requested,
                           @Value("${app.ai.openai.embedding-model}") String model,
                           @Value("${app.ai.provider:openai}") String provider) {
        jdbc = JdbcClient.create(db);
        this.model = model;
        enabled = provider.equals("openai");
        if (enabled && requested) {
            String[] parts = jdbc.sql("SELECT VERSION()").query(String.class).single().split("[.-]");
            int major = Integer.parseInt(parts[0]), minor = Integer.parseInt(parts[1]);
            nativeVector = major > 11 || major == 11 && (minor > 7 || minor == 7 && Integer.parseInt(parts[2]) >= 1);
        } else nativeVector = false;
        table = nativeVector ? "chi_muc_tu_van" : "chi_muc_tu_van_json";
        if (nativeVector) Flyway.configure().dataSource(db).locations("classpath:db/vector")
            .table("lich_su_vector").baselineOnMigrate(true).load().migrate();
    }

    int soDoan() {
        return jdbc.sql("SELECT COUNT(*) FROM " + table + " WHERE mo_hinh=? AND so_chieu=1536 AND cong_khai")
            .param(model).query(Integer.class).single();
    }

    void khoaDoiSoat() {
        jdbc.sql("SELECT slug FROM dong_bo_tri_thuc ORDER BY slug FOR UPDATE").query(String.class).list();
    }

    @org.springframework.transaction.annotation.Transactional
    public void ghiFaq(ThayDoi changes,List<Document> snapshot,java.util.function.Supplier<List<Document>> latest) {
        khoaDoiSoat();
        if(!snapshot.equals(latest.get()))throw new IllegalStateException("FAQ đã đổi trong lúc chuẩn bị. Vui lòng thử lại.");
        apply(changes);
    }

    static String hash(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    record Dong(Document doc, String hash, String vector) {}
    record ThayDoi(List<Dong> rows, java.util.Set<String> stale) {}

    ThayDoi prepare(List<Document> docs, EmbeddingModel embeddings) {
        return prepare(docs, embeddings, null, false);
    }

    ThayDoi prepareProduct(String slug, List<Document> docs, EmbeddingModel embeddings) {
        if (slug == null || !slug.matches("[a-z0-9]+(?:-[a-z0-9]+)*")
                || docs.stream().anyMatch(d -> !slug.equals(d.getMetadata().get("slug"))
                || !d.getId().startsWith("product:" + slug + ":"))) {
            throw new IllegalArgumentException("Sai phạm vi sản phẩm.");
        }
        return prepare(docs, embeddings, slug, false);
    }

    ThayDoi prepareFaq(List<Document> docs, EmbeddingModel embeddings) {
        if (docs.stream().anyMatch(doc -> !doc.getId().startsWith("faq:") || doc.getMetadata().containsKey("slug")))
            throw new IllegalArgumentException("Sai phạm vi FAQ.");
        return prepare(docs, embeddings, null, true);
    }

    private ThayDoi prepare(List<Document> docs, EmbeddingModel embeddings, String slug, boolean faq) {
        var rows = new java.util.ArrayList<Dong>();
        var changed = new java.util.ArrayList<Document>();
        record Version(String id, String hash, String model, int dimensions) {}
        var query = jdbc.sql("SELECT ma_doan,bam_noi_dung,mo_hinh,so_chieu FROM " + table
            + (faq ? " WHERE slug IS NULL AND ma_doan LIKE 'faq:%'" : slug == null ? "" : " WHERE slug=?"));
        if (slug != null) query = query.param(slug);
        var previous = query
            .query((rs, row) -> new Version(rs.getString(1), rs.getString(2), rs.getString(3), rs.getInt(4)))
            .list().stream().collect(java.util.stream.Collectors.toMap(Version::id, version -> version));
        for (var doc : docs) {
            if (Thread.currentThread().isInterrupted()) throw new IllegalStateException("Đã dừng nạp.");
            var old = previous.remove(doc.getId());
            if (old != null && old.dimensions() == 1536 && model.equals(old.model())
                    && old.hash().equals(hash(doc.getText()))) continue;
            changed.add(doc);
        }
        for (int start = 0; start < changed.size(); start += 32) {
            if (Thread.currentThread().isInterrupted()) throw new IllegalStateException("Đã dừng nạp.");
            var batch = changed.subList(start, Math.min(start + 32, changed.size()));
            var vectors = embeddings.embed(batch.stream().map(Document::getText).toList());
            if (vectors.size() != batch.size()) throw new IllegalStateException("Thiếu embedding.");
            for (int i = 0; i < batch.size(); i++) {
                var doc = batch.get(i);
                rows.add(new Dong(doc, hash(doc.getText()), vector(vectors.get(i))));
            }
        }
        return new ThayDoi(rows,previous.keySet());
    }

    void apply(ThayDoi changes) {
        String cotNguon = nativeVector ? "" : ", loai_nguon, ma_nguon, thu_tu";
        String giaTriNguon = nativeVector ? "" : ", :loaiNguon, :maNguon, :thuTu";
        String giaTriVector = nativeVector ? "VEC_FromText(:vector)" : ":vector";
        String upsert = """
            INSERT INTO %s(ma_doan,sku,slug,bam_noi_dung,cap_nhat,mo_hinh,so_chieu,cong_khai,vector_nguon%s)
            VALUES(:maDoan,:sku,:slug,:hash,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),:model,1536,TRUE,%s%s)
            ON DUPLICATE KEY UPDATE bam_noi_dung=VALUES(bam_noi_dung), cap_nhat=VALUES(cap_nhat),
              so_chieu=VALUES(so_chieu), sku=VALUES(sku), mo_hinh=VALUES(mo_hinh), vector_nguon=VALUES(vector_nguon)
            """.formatted(table, cotNguon, giaTriVector, giaTriNguon);
        for (var row : changes.rows()) {
            var doc = row.doc();
            String id = doc.getId();
            var lenh = jdbc.sql(upsert).param("maDoan", id)
                .param("sku", doc.getMetadata().get("sku")).param("slug", doc.getMetadata().get("slug"))
                .param("hash", row.hash()).param("model", model).param("vector", row.vector());
            if (!nativeVector) {
                int viTri = id.lastIndexOf(':');
                String nguon = id.substring(0, viTri);
                lenh.param("loaiNguon", nguon.substring(0, nguon.indexOf(':')))
                    .param("maNguon", nguon).param("thuTu", Integer.parseInt(id.substring(viTri + 1)));
            }
            lenh.update();
        }
        for (String id : changes.stale()) jdbc.sql("DELETE FROM " + table + " WHERE ma_doan=?").param(id).update();
    }

    record KetQua(String id, String hash, double diem) {}

    String cheDo() { return nativeVector ? "native" : "json"; }

    List<KetQua> search(float[] embedding) {
        String thamSo = vector(embedding);
        if (!nativeVector) {
            return jdbc.sql("SELECT ma_doan,bam_noi_dung,vector_nguon FROM chi_muc_tu_van_json WHERE cong_khai AND mo_hinh=? AND so_chieu=1536 ORDER BY ma_doan")
                .param(model).query((rs, row) -> new KetQua(rs.getString(1), rs.getString(2), cosine(embedding, rs.getString(3))))
                .list().stream().filter(match -> Double.isFinite(match.diem()))
                .sorted(java.util.Comparator.comparingDouble(KetQua::diem).reversed()).limit(16).toList();
        }
        return jdbc.sql("""
            SELECT ma_doan,bam_noi_dung,VEC_DISTANCE_COSINE(vector_nguon,VEC_FromText(?)) AS khoang_cach
            FROM chi_muc_tu_van WHERE cong_khai AND mo_hinh=? AND so_chieu=1536
            ORDER BY khoang_cach,ma_doan LIMIT 16
            """).params(thamSo, model).query((rs, row) -> {
                double distance = rs.getDouble(3);
                double diem = rs.wasNull() ? Double.NaN : 1 - distance;
                return new KetQua(rs.getString(1), rs.getString(2), diem);
            }).list().stream().filter(match -> Double.isFinite(match.diem())).toList();
    }

    private static double cosine(float[] query, String json) {
        String[] values = json.substring(1, json.length() - 1).split(",");
        if (values.length != query.length) return 0;
        double dot = 0, a = 0, b = 0;
        for (int i = 0; i < values.length; i++) {
            double v = Double.parseDouble(values[i]);
            dot += query[i] * v;
            a += (double) query[i] * query[i];
            b += v * v;
        }
        return dot / Math.sqrt(a * b);
    }

    private static String vector(float[] v) {
        if (v.length != 1536) throw new IllegalArgumentException("Sai số chiều embedding.");
        for (float x : v) if (!Float.isFinite(x)) throw new IllegalArgumentException("Embedding không hợp lệ.");
        return Arrays.toString(v);
    }
}
