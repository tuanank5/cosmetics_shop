package com.beautyshop.backup;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

/** Kiểm tra bản sao fixture đã dừng ghi. Manifest cần được giữ ở nguồn tin cậy để kiểm tra lại. */
public final class BanSaoFixture_Manifest {
    private static final Set<String> COLLECTIONS = Set.of("danh_gia", "cuoc_tu_van", "luot_tu_van");
    private static final String TEN_ANH = "[0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12}\\.(png|jpg|jpeg)";

    private final ObjectMapper json;

    public BanSaoFixture_Manifest(ObjectMapper json) {
        this.json = json;
    }

    public Manifest lap(Path goc, String revision, String flyway, Instant snapshotUtc,
                        String khoMongo, Set<String> anhThamChieu) throws IOException {
        if (!revision.matches("[0-9a-f]{40}") || !flyway.matches("[0-9]+(?:\\.[0-9]+)*")
            || !khoMongo.matches("ah_[0-9a-f]{32}") || snapshotUtc.isAfter(Instant.now())
            || anhThamChieu.stream().anyMatch(anh -> !anh.matches(TEN_ANH))) {
            throw new IllegalArgumentException("Metadata bản sao fixture không hợp lệ");
        }

        doiChieuThuMuc(goc, Set.of("database.sql", "mongo", "uploads"));
        doiChieuThuMuc(goc.resolve("mongo"), Set.of(khoMongo));
        var tepMongo = new TreeSet<String>();
        for (String collection : COLLECTIONS) {
            tepMongo.add(collection + ".bson");
            tepMongo.add(collection + ".metadata.json");
        }
        doiChieuThuMuc(goc.resolve("mongo").resolve(khoMongo), tepMongo);
        doiChieuThuMuc(goc.resolve("uploads"), anhThamChieu);

        var tep = new TreeMap<String, Tep>();
        var indexes = new TreeMap<String, JsonNode>();
        tep.put("database.sql", bamTep(goc.resolve("database.sql"), false));
        for (String collection : COLLECTIONS) {
            String duongDan = "mongo/" + khoMongo + "/" + collection;
            String metadata = duongDan + ".metadata.json";
            tep.put(duongDan + ".bson", bamTep(goc.resolve(duongDan + ".bson"), true));
            tep.put(metadata, bamTep(goc.resolve(metadata), false));
            try (var input = Files.newInputStream(goc.resolve(metadata), LinkOption.NOFOLLOW_LINKS)) {
                JsonNode danhSach = json.readTree(input).path("indexes");
                if (!danhSach.isArray() || danhSach.isEmpty()) {
                    throw new IOException("Thiếu metadata index MongoDB trong fixture");
                }
                indexes.put(collection, danhSach);
            }
        }
        for (String anh : anhThamChieu) {
            String duongDan = "uploads/" + anh;
            tep.put(duongDan, bamTep(goc.resolve(duongDan), false));
        }
        return new Manifest(1, "SYNTHETIC_FIXTURE", revision, flyway, snapshotUtc.toString(),
            khoMongo, Map.copyOf(tep), Map.copyOf(indexes));
    }

    public void kiemTra(Path goc, Manifest banGoc, Set<String> anhThamChieu) throws IOException {
        Manifest hienTai = lap(goc, banGoc.revision(), banGoc.flyway(), Instant.parse(banGoc.snapshotUtc()),
            banGoc.khoMongo(), anhThamChieu);
        if (!banGoc.equals(hienTai)) {
            throw new IOException("Bản sao fixture không khớp manifest");
        }
    }

    private static void doiChieuThuMuc(Path thuMuc, Set<String> tenMongDoi) throws IOException {
        if (!Files.isDirectory(thuMuc, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Thiếu thư mục fixture hoặc thư mục là liên kết");
        }
        try (var tep = Files.list(thuMuc)) {
            var ten = tep.map(path -> path.getFileName().toString()).collect(Collectors.toSet());
            if (!ten.equals(tenMongDoi)) {
                throw new IOException("Thành phần bản sao fixture thiếu hoặc dư");
            }
        }
    }

    private static Tep bamTep(Path path, boolean choPhepRong) throws IOException {
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Thành phần bản sao fixture không phải tệp thường");
        }
        MessageDigest bam;
        try {
            bam = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
        try (var input = new DigestInputStream(Files.newInputStream(path, LinkOption.NOFOLLOW_LINKS), bam)) {
            long soByte = input.transferTo(OutputStream.nullOutputStream());
            if (!choPhepRong && soByte == 0) {
                throw new IOException("Thành phần bản sao fixture rỗng");
            }
            return new Tep(soByte, HexFormat.of().formatHex(bam.digest()));
        }
    }

    public record Tep(long soByte, String sha256) {}

    public record Manifest(int schema, String scope, String revision, String flyway, String snapshotUtc,
                           String khoMongo, Map<String, Tep> tep, Map<String, JsonNode> indexes) {}
}
