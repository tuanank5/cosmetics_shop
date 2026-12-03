package com.beautyshop.repository;

import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class CapNhatSku_Repository {
    private final JdbcClient jdbc;
    public CapNhatSku_Repository(JdbcClient jdbc){this.jdbc=jdbc;}
    public record Snapshot(long product,long variant,String code,String sku,String name,BigDecimal price,int onHand,int reserved,boolean active) {}
    private static final String SELECT="""
        SELECT s.ma_san_pham,b.ma_bien_the,s.ma_hien_thi,b.sku,b.ten_bien_the,b.gia_ban,b.so_luong_trong_kho,b.so_luong_tam_giu,b.dang_hoat_dong
        FROM bien_the_san_pham b JOIN san_pham s USING(ma_san_pham)
        """;
    private static final org.springframework.jdbc.core.RowMapper<Snapshot> MAP=(r,i)->new Snapshot(r.getLong(1),r.getLong(2),r.getString(3),r.getString(4),r.getString(5),r.getBigDecimal(6),r.getInt(7),r.getInt(8),r.getBoolean(9));
    public List<Snapshot> template(String code) {
        return jdbc.sql(SELECT+" WHERE (:code='' OR BINARY s.ma_hien_thi=:code) ORDER BY b.ma_bien_the LIMIT 301").param("code",code).query(MAP).list();
    }
    public Snapshot find(String code,String sku) {
        return jdbc.sql(SELECT+" WHERE BINARY s.ma_hien_thi=? AND BINARY b.sku=?").params(code,sku).query(MAP).optional()
            .orElseThrow(()->new IllegalArgumentException("Không tìm thấy SKU thuộc đúng mã sản phẩm."));
    }
    public void lock(long variant) {
        jdbc.sql("SELECT ma_bien_the FROM bien_the_san_pham WHERE ma_bien_the=? FOR UPDATE").param(variant).query(Long.class).single();
    }
    public record Receipt(long actor,String hash,int count) {}
    public Optional<Receipt> receipt(UUID id) {
        return jdbc.sql("SELECT ma_admin,bam_payload,so_dong FROM bien_nhan_cap_nhat_sku WHERE ma_bien_nhan=?")
            .param(id.toString()).query((r,i)->new Receipt(r.getLong(1),r.getString(2),r.getInt(3))).optional();
    }
    public void receipt(UUID id,long actor,String hash,int count) {
        jdbc.sql("INSERT INTO bien_nhan_cap_nhat_sku(ma_bien_nhan,ma_admin,bam_payload,so_dong) VALUES(?,?,?,?)")
            .params(id.toString(),actor,hash,count).update();
    }
}
