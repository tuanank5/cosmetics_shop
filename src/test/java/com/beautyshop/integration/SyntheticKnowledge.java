package com.beautyshop.integration;

import org.springframework.jdbc.core.simple.JdbcClient;
import static org.assertj.core.api.Assertions.assertThat;

/** Synthetic reviewed facts for provider fixtures, never imported CSV or demo data. */
public final class SyntheticKnowledge {
    private SyntheticKnowledge() {}
    public static void approved(JdbcClient jdbc,long product,String field,String value) {
        assertThat(jdbc.sql("SELECT DATABASE()").query(String.class).single()).matches("qa_master_accept_[a-z0-9_]+|openai04_qa");
        jdbc.sql("""
            INSERT INTO kien_thuc_san_pham(ma_san_pham,truong,noi_dung,url_nguon,thi_truong,ngay_doi_chieu,trang_thai,bam,ngay_duyet,nguoi_duyet)
            VALUES(?,?,?,'https://example.invalid/synthetic-fixture','QA','2026-01-01','APPROVED',SHA2(?,256),UTC_TIMESTAMP(),'Synthetic QA fixture')
            """).params(product,field,value,value).update();
    }
}
