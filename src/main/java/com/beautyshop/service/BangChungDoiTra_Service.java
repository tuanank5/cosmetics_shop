package com.beautyshop.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BangChungDoiTra_Service {
    public record Tep(UUID ma, String mime) {}
    public record TaiVe(FileSystemResource tep, String mime) {}
    private final JdbcClient jdbc;
    private final Path thuMuc;
    private final long gioiHanVideo;

    BangChungDoiTra_Service(JdbcClient jdbc, @Value("${app.returns.evidence-directory:./runtime-private/return-evidence}") Path thuMuc,
            @Value("${app.returns.video-max-bytes:41943040}") long gioiHanVideo) {
        this.jdbc = jdbc;
        this.thuMuc = thuMuc.toAbsolutePath().normalize();
        this.gioiHanVideo = gioiHanVideo;
    }

    @Transactional
    public void them(long hoSo, long khach, List<MultipartFile> tep) {
        String trangThai = jdbc.sql("SELECT trang_thai FROM yeu_cau_doi_tra WHERE ma_yeu_cau_doi_tra=? AND ma_nguoi_dung=? FOR UPDATE")
            .params(hoSo,khach).query(String.class).optional().orElseThrow(BangChungDoiTra_Service::khongThay);
        if (!List.of("PENDING","NEED_INFO").contains(trangThai)) throw new IllegalArgumentException("Hồ sơ hiện không nhận thêm bằng chứng.");
        var cu = danhSach(hoSo);
        long video = cu.stream().filter(t -> t.mime.startsWith("video/")).count();
        long anh = cu.size() - video;
        for (var file : tep) {
            if (file.isEmpty()) continue;
            try (var input = file.getInputStream()) {
                var sha = java.security.MessageDigest.getInstance("SHA-256");
                byte[] dau = input.readNBytes(64);
                String mime = dinhDang(file.getOriginalFilename(), dau);
                boolean laVideo = mime.startsWith("video/");
                if ((laVideo ? ++video > 1 : ++anh > 3) || file.getSize() > (laVideo ? gioiHanVideo : 2L*1024*1024))
                    throw new IllegalArgumentException("Mỗi hồ sơ nhận tối đa 3 ảnh (2 MB/ảnh) và 1 video trong giới hạn cấu hình.");
                Files.createDirectories(thuMuc);
                UUID ma = UUID.randomUUID();
                Path dich = thuMuc.resolve(ma.toString());
                try (var out = Files.newOutputStream(dich, java.nio.file.StandardOpenOption.CREATE_NEW)) {
                    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                        @Override public void afterCompletion(int status) {
                            if (status == STATUS_ROLLED_BACK) try { Files.deleteIfExists(dich); }
                            catch (IOException e) { throw new IllegalStateException("Không thể dọn tệp chưa lưu.",e); }
                        }
                    });
                    out.write(dau);
                    sha.update(dau);
                    try (var stream = new DigestInputStream(input,sha)) {
                        if (stream.transferTo(out) + dau.length != file.getSize()) throw new IOException("Sai dung lượng");
                    }
                }
                jdbc.sql("INSERT INTO bang_chung_doi_tra(ma_tep,ma_yeu_cau,mime,so_byte,sha256) VALUES (?,?,?,?,?)")
                    .params(ma.toString(),hoSo,mime,file.getSize(),HexFormat.of().formatHex(sha.digest())).update();
            } catch (IOException | java.security.NoSuchAlgorithmException e) {
                throw new IllegalStateException("Không lưu được bằng chứng.",e);
            }
        }
    }

    static String dinhDang(String ten, byte[] dau) {
        if (ten == null || ten.contains("/") || ten.contains("\\") || ten.contains(".."))
            throw new IllegalArgumentException("Tên tệp không hợp lệ.");
        String ext = ten.substring(ten.lastIndexOf('.')+1).toLowerCase(Locale.ROOT);
        String hex = HexFormat.of().formatHex(dau);
        String ascii = new String(dau, java.nio.charset.StandardCharsets.ISO_8859_1);
        if (List.of("jpg","jpeg").contains(ext) && hex.startsWith("ffd8ff")) return "image/jpeg";
        if (ext.equals("png") && hex.startsWith("89504e470d0a1a0a") && ascii.startsWith("IHDR",12)) return "image/png";
        if (ext.equals("webp") && ascii.startsWith("RIFF") && ascii.startsWith("WEBP",8)) return "image/webp";
        if (ext.equals("mp4") && ascii.startsWith("ftyp",4)) return "video/mp4";
        if (ext.equals("webm") && hex.startsWith("1a45dfa3") && ascii.contains("webm")) return "video/webm";
        throw new IllegalArgumentException("Nội dung tệp và phần mở rộng phải khớp JPG, PNG, WebP, MP4 hoặc WebM.");
    }

    public List<Tep> danhSach(long hoSo) {
        return jdbc.sql("SELECT ma_tep,mime FROM bang_chung_doi_tra WHERE ma_yeu_cau=? ORDER BY ngay_gui,ma_tep")
            .param(hoSo).query((rs,n)->new Tep(UUID.fromString(rs.getString(1)),rs.getString(2))).list();
    }

    public TaiVe doc(long hoSo, UUID ma, Long khach) {
        var query = jdbc.sql("""
            SELECT b.mime FROM bang_chung_doi_tra b JOIN yeu_cau_doi_tra y ON y.ma_yeu_cau_doi_tra=b.ma_yeu_cau
            WHERE b.ma_yeu_cau=:hoSo AND b.ma_tep=:ma
            """ + (khach == null ? "" : " AND y.ma_nguoi_dung=:khach")).param("hoSo",hoSo).param("ma",ma.toString());
        if (khach != null) query.param("khach",khach);
        String mime = query.query(String.class).optional().orElseThrow(BangChungDoiTra_Service::khongThay);
        Path path = thuMuc.resolve(ma.toString());
        if (!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS)) throw khongThay();
        return new TaiVe(new FileSystemResource(path),mime);
    }

    private static ResponseStatusException khongThay() { return new ResponseStatusException(HttpStatus.NOT_FOUND); }
}
