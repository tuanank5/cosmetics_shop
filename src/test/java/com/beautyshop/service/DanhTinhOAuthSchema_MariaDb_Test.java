package com.beautyshop.service;

import com.beautyshop.model.NguoiDung;
import com.beautyshop.repository.DanhTinhOAuth_Repository;
import com.beautyshop.repository.NguoiDung_Repository;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(DanhTinhOAuth_Service.class)
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = "jdbc:mariadb://127[.]0[.]0[.]1:[0-9]+/oauth26_fresh")
class DanhTinhOAuthSchema_MariaDb_Test {
    @Autowired DanhTinhOAuth_Service oauth;
    @Autowired NguoiDung_Repository users;
    @Autowired DanhTinhOAuth_Repository identities;
    @Autowired JdbcClient jdbc;
    @MockitoBean NhatKyQuanTri_Service audit;

    @Test
    void dangNhapVaChuyenPhuongThucTrenSchemaMoi() {
        var google = new DanhTinhOAuth_Service.BangChung("google", "fixture-google", "oauth-fixture@example.invalid", "Fixture");
        var github = new DanhTinhOAuth_Service.BangChung("github", "1001", google.email(), "Fixture");
        var user = oauth.dangNhap(google);
        long id = user.getMaNguoiDung();
        long version = user.getPhienBanXacThuc();
        assertThat(oauth.dangNhap(google).getMaNguoiDung()).isEqualTo(id);
        assertThatThrownBy(() -> oauth.dangNhap(github)).isInstanceOf(AccessDeniedException.class);

        oauth.lienKet(id, version, github);
        assertThat(oauth.dangNhap(github).getMaNguoiDung()).isEqualTo(id);
        assertThat(user.getPhienBanXacThuc()).isEqualTo(version + 1);
        assertThatThrownBy(() -> oauth.khoaCustomer(id, version)).isInstanceOf(AccessDeniedException.class);

        oauth.goLienKet(id, version + 1, "google", "github", Set.of("google", "github"));
        assertThat(identities.findByNhaCungCapAndMaDinhDanhNhaCungCap("google", google.subject())).isEmpty();
        assertThat(oauth.dangNhap(github).getMaNguoiDung()).isEqualTo(id);
        assertThat(user.getPhienBanXacThuc()).isEqualTo(version + 2);
        assertThatThrownBy(() -> oauth.dangNhap(google)).isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void archiveKhongCapQuyenOauthChoAdmin() {
        assertThat(jdbc.sql("SELECT COUNT(*) FROM luu_tru_oauth_v6").query(Integer.class).single()).isZero();
        jdbc.sql("""
            INSERT INTO nguoi_dung(email, mat_khau_bam, ho_ten, vai_tro)
            VALUES ('oauth-admin@example.invalid','fixture','Fixture','ADMIN')
            """).update();
        var admin = users.findByEmail("oauth-admin@example.invalid").orElseThrow();
        assertThat(admin.getVaiTro()).isEqualTo(NguoiDung.VaiTro.ADMIN);
        jdbc.sql("""
            INSERT INTO luu_tru_oauth_v6(ma_nguoi_dung,vai_tro,nha_cung_cap,ma_dinh_danh_nha_cung_cap)
            VALUES (?, 'ADMIN', 'google', 'fixture-admin')
            """).param(admin.getMaNguoiDung()).update();
        var google = new DanhTinhOAuth_Service.BangChung("google", "fixture-admin", admin.getEmail(), "Fixture");
        assertThatThrownBy(() -> oauth.dangNhap(google)).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> oauth.lienKet(admin.getMaNguoiDung(), admin.getPhienBanXacThuc(), google))
            .isInstanceOf(AccessDeniedException.class);
        assertThat(identities.findByNguoiDung_MaNguoiDung(admin.getMaNguoiDung())).isEmpty();
    }
}
