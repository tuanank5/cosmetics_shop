package com.beautyshop.backup;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BanSaoFixture_ManifestTest {
    private static final String DB = "ah_" + "a".repeat(32);
    private static final String ANH = "f183b270-8a75-470e-9989-3b44b50c19bf.png";
    private static final Set<String> THAM_CHIEU = Set.of(ANH);
    private static final Instant SNAPSHOT = Instant.parse("2026-11-28T12:30:00Z");
    @TempDir Path goc;
    private final BanSaoFixture_Manifest dichVu = new BanSaoFixture_Manifest(new ObjectMapper());

    @BeforeEach
    void taoFixture() throws IOException {
        Files.writeString(goc.resolve("database.sql"), "-- fixture");
        Path dump = Files.createDirectories(goc.resolve("mongo").resolve(DB));
        for (String collection : Set.of("danh_gia", "cuoc_tu_van", "luot_tu_van")) {
            Files.write(dump.resolve(collection + ".bson"), new byte[0]);
            Files.writeString(dump.resolve(collection + ".metadata.json"), "{\"indexes\":[{\"name\":\"_id_\",\"key\":{\"_id\":1}}]}");
        }
        Files.write(Files.createDirectory(goc.resolve("uploads")).resolve(ANH), new byte[]{1, 2});
    }

    @Test
    void lapVaKiemTraThanhPhanByteShaVaIndex() throws IOException {
        var manifest = lap();
        dichVu.kiemTra(goc, manifest, THAM_CHIEU);
        assertThat(manifest.tep()).hasSize(8);
        assertThat(manifest.tep().get("uploads/" + ANH).soByte()).isEqualTo(2);
        assertThat(manifest.tep().get("uploads/" + ANH).sha256()).matches("[a-f0-9]{64}");
        assertThat(manifest.indexes()).containsOnlyKeys("danh_gia", "cuoc_tu_van", "luot_tu_van");
    }

    @Test
    void tuChoiThayDoiCungDoDaiSauKhiLapManifest() throws IOException {
        var manifest = lap();
        Files.write(goc.resolve("uploads").resolve(ANH), new byte[]{2, 1});
        assertThatThrownBy(() -> dichVu.kiemTra(goc, manifest, THAM_CHIEU)).isInstanceOf(IOException.class);
    }

    @Test
    void tuChoiThieuBsonHoacThuaThanhPhan() throws IOException {
        Path bson = goc.resolve("mongo").resolve(DB).resolve("luot_tu_van.bson");
        Files.delete(bson);
        assertThatThrownBy(this::lap).isInstanceOf(IOException.class);
        Files.createFile(bson);
        Files.writeString(goc.resolve("ngoai-pham-vi.txt"), "fixture");
        assertThatThrownBy(this::lap).isInstanceOf(IOException.class);
    }

    @Test
    void tuChoiThieuIndexVaAnhKhongHopLe() throws IOException {
        Files.writeString(goc.resolve("mongo").resolve(DB).resolve("danh_gia.metadata.json"), "{\"indexes\":[]}");
        assertThatThrownBy(this::lap).isInstanceOf(IOException.class);
        assertThatThrownBy(() -> dichVu.lap(goc, "1".repeat(40), "14", SNAPSHOT, DB, Set.of("../private.png")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    private BanSaoFixture_Manifest.Manifest lap() throws IOException {
        return dichVu.lap(goc, "1".repeat(40), "14", SNAPSHOT, DB, THAM_CHIEU);
    }
}
