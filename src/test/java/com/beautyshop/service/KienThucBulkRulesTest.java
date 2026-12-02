package com.beautyshop.service;

import com.beautyshop.service.KienThucSanPham_Service.Selection;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.assertj.core.api.Assertions.*;

class KienThucBulkRulesTest {
    static Map<String,Object> row(long id,String field) {
        var row=new HashMap<String,Object>();
        row.put("ma",id);row.put("ma_san_pham",1L);row.put("truong",field);
        row.put("noi_dung","Kem dưỡng cho da khô");row.put("url_nguon","https://example.org/product");
        row.put("thi_truong","US");row.put("ngay_doi_chieu",LocalDate.of(2026,1,1));
        row.put("trang_thai","DRAFT");row.put("bam","a".repeat(64));row.put("ten_thuong_hieu","Fixture");
        return row;
    }
    static Selection select(Map<String,Object> row,boolean verified) {
        return new Selection(((Number)row.get("ma")).longValue(),KienThucSanPham_Service.snapshot(row),verified);
    }
    @Test void acceptsVerifiedFieldsAndAllowsRejectionWithoutAttestation() {
        var row=row(1,"description_vi");
        assertThatCode(()->KienThucSanPham_Service.validateSelection(List.of(select(row,true)),List.of(row),true)).doesNotThrowAnyException();
        row.put("url_nguon","");
        assertThatCode(()->KienThucSanPham_Service.validateSelection(List.of(select(row,false)),List.of(row),false)).doesNotThrowAnyException();
    }
    @Test void requiresExplicitVerificationForEveryApprovedField() {
        var row=row(1,"description_vi");
        assertThatIllegalArgumentException().isThrownBy(()->KienThucSanPham_Service.validateSelection(List.of(select(row,false)),List.of(row),true));
    }
    @ParameterizedTest @ValueSource(strings={"Chưa đối chiếu nguồn","CHƯA KIỂM CHỨNG","Dữ liệu mâu thuẫn",
        "chua doi chieu","Chưa có bằng chứng","not verified","unverified","chưa\u200b đối   chiếu"})
    void blocksUnverifiedOrContradictoryContent(String text) {
        var row=row(1,"description_vi");row.put("noi_dung",text);
        assertThat(KienThucSanPham_Service.blockedReason(row)).isNotEmpty();
        assertThatIllegalArgumentException().isThrownBy(()->KienThucSanPham_Service.validateSelection(List.of(select(row,true)),List.of(row),true));
    }
    @ParameterizedTest @ValueSource(strings={"", "javascript:alert(1)","http://example.org", "https://user@example.org", "https://example.org:8443"})
    void blocksMissingOrUnsafeSources(String url) {
        var row=row(1,"description_vi");row.put("url_nguon",url);
        assertThat(KienThucSanPham_Service.blockedReason(row)).isNotEmpty();
    }
    @Test void blocksWrongOfficialSourceUnknownFieldsAndFutureDates() {
        var row=row(1,"description_vi");row.put("ten_thuong_hieu","CeraVe");
        assertThat(KienThucSanPham_Service.blockedReason(row)).isNotEmpty();
        row.put("url_nguon","https://www.cerave.com/product");
        assertThat(KienThucSanPham_Service.blockedReason(row)).isEmpty();
        row.put("ngay_doi_chieu",LocalDate.now().plusDays(1));
        assertThat(KienThucSanPham_Service.blockedReason(row)).isNotEmpty();
        row.put("ngay_doi_chieu",LocalDate.of(2026,1,1));row.put("truong","price");
        assertThat(KienThucSanPham_Service.blockedReason(row)).isNotEmpty();
    }
    @Test void blocksTwoCompetingDraftsOfSameProductField() {
        var first=row(1,"description_vi");var second=row(2,"description_vi");
        assertThatIllegalArgumentException().isThrownBy(()->KienThucSanPham_Service.validateSelection(
            List.of(select(first,true),select(second,true)),List.of(first,second),true));
        assertThatCode(()->KienThucSanPham_Service.validateSelection(
            List.of(select(first,false),select(second,false)),List.of(first,second),false)).doesNotThrowAnyException();
    }
    @Test void rejectsDuplicateIdsEmptyAndOversizedBatches() {
        var one=select(row(1,"description_vi"),true);
        assertThatIllegalArgumentException().isThrownBy(()->KienThucSanPham_Service.selectionIds(List.of(one,one)));
        assertThatIllegalArgumentException().isThrownBy(()->KienThucSanPham_Service.selectionIds(List.of()));
        assertThatIllegalArgumentException().isThrownBy(()->KienThucSanPham_Service.selectionIds(Collections.nCopies(51,one)));
    }
    @Test void detectsChangedContentEvenIfStoredHashWasNotUpdated() {
        var row=row(1,"description_vi");var selection=select(row,true);row.put("noi_dung","Nội dung đã thay đổi");
        assertThatIllegalArgumentException().isThrownBy(()->KienThucSanPham_Service.validateSelection(List.of(selection),List.of(row),true));
    }
    @Test void detectsNewlyApprovedPreviousEvidenceAndReplayedSelection() {
        var row=row(1,"description_vi");var selection=select(row,true);row.put("approved_version","5:abc");
        assertThatIllegalArgumentException().isThrownBy(()->KienThucSanPham_Service.validateSelection(List.of(selection),List.of(row),true));
        row.remove("approved_version");row.put("trang_thai","APPROVED");
        assertThatIllegalArgumentException().isThrownBy(()->KienThucSanPham_Service.validateSelection(List.of(selection),List.of(row),true));
    }
    @Test void rejectsMissingSelectedRow() {
        assertThatIllegalArgumentException().isThrownBy(()->KienThucSanPham_Service.validateSelection(
            List.of(select(row(1,"description_vi"),true)),List.of(),true));
    }
}
