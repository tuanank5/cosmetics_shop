package com.beautyshop.service;

import com.beautyshop.dto.AnhSanPham_Dto;
import com.beautyshop.dto.DanhMucSanPhamThuongHieu_Form;
import com.beautyshop.model.AnhSanPham;
import com.beautyshop.model.SanPham;
import com.beautyshop.repository.AnhSanPham_Repository;
import com.beautyshop.repository.BienTheSanPham_Repository;
import com.beautyshop.repository.SanPham_Repository;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageOutputStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ThuVienAnhSanPham_Service {
    public static final String URL_PREFIX = "/uploads/product/";
    private static final Pattern TEN_ANH = Pattern.compile("[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}\\.(?:jpg|png)");
    private static final Logger LOG = LoggerFactory.getLogger(ThuVienAnhSanPham_Service.class);
    private final Path thuMuc;
    private final Path thuMucTam;
    private final AnhSanPham_Repository repository;
    private final SanPham_Repository sanPhamRepository;
    private final BienTheSanPham_Repository bienTheRepository;
    private final TransactionTemplate giaoDichDoc;

    public ThuVienAnhSanPham_Service(@Value("${app.uploads.product-dir:uploads/product}") Path thuMuc,
            AnhSanPham_Repository repository, SanPham_Repository sanPhamRepository,
            BienTheSanPham_Repository bienTheRepository, PlatformTransactionManager transactionManager) {
        this.thuMuc = thuMuc.toAbsolutePath().normalize();
        this.thuMucTam = this.thuMuc.resolve(".staged");
        this.repository = repository;
        this.sanPhamRepository = sanPhamRepository;
        this.bienTheRepository = bienTheRepository;
        this.giaoDichDoc = new TransactionTemplate(transactionManager);
        giaoDichDoc.setReadOnly(true);
        giaoDichDoc.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    private List<AnhSanPham_Dto> danhSach(Long maSanPham) {
        return maSanPham == null ? List.of() : repository.findAllBySanPhamMaSanPhamOrderByThuTu(maSanPham).stream()
            .map(AnhSanPham_Dto::tu).toList();
    }

    public static String phienBan(String anhCu, List<AnhSanPham_Dto> anh) {
        try {
            String thuVien = Objects.toString(anhCu, "") + "\n" + anh.stream()
                .map(a -> a.url() + ":" + a.anhChinh()).collect(Collectors.joining("\n"));
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(thuVien.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    static boolean coTep(MultipartFile tep) {
        return tep != null && (!tep.isEmpty() || StringUtils.hasText(tep.getOriginalFilename()));
    }

    // The caller holds the product's write lock until the metadata transaction completes.
    KeHoach lapKeHoach(SanPham sanPham, DanhMucSanPhamThuongHieu_Form form) {
        var cu = danhSach(sanPham.getMa());
        if (!phienBan(sanPham.getUrlAnhDaiDien(), cu).equals(form.getGalleryRevision())) {
            throw new IllegalArgumentException("Ảnh sản phẩm vừa thay đổi. Kiểm tra ảnh hiện tại và chọn lại tệp trước khi lưu.");
        }
        var oAnh = form.getGallerySlots();
        Integer chinh = form.getGalleryPrimary();
        if (oAnh == null || oAnh.size() != 3 || (chinh != null && (chinh < 0 || chinh > 2))) {
            throw new IllegalArgumentException("Chỉ chọn tối đa 3 ảnh và một ảnh đại diện.");
        }
        List<AnhChoLuu> keHoach = new ArrayList<>();
        var viTriDaChon = new HashSet<Integer>();
        for (int i = 0; i < oAnh.size(); i++) {
            var o = oAnh.get(i);
            if (o == null) throw new IllegalArgumentException("Ô ảnh không hợp lệ.");
            boolean coTep = coTep(o.getFile());
            String urlCu = i < cu.size() ? cu.get(i).url() : null;
            if (coTep && o.isRemove()) throw new IllegalArgumentException("Mỗi ô chỉ được thay ảnh hoặc xóa ảnh.");
            if (o.isRemove() || (!coTep && urlCu == null)) continue;
            int viTri = o.getPosition() == null ? i + 1 : o.getPosition();
            if (viTri < 1 || viTri > 3 || !viTriDaChon.add(viTri)) {
                throw new IllegalArgumentException("Mỗi ảnh phải có thứ tự khác nhau, từ 1 đến 3.");
            }
            boolean anhChinh = chinh == null ? i < cu.size() && cu.get(i).anhChinh() : i == chinh;
            keHoach.add(new AnhChoLuu(viTri, urlCu, coTep ? o.getFile() : null, anhChinh));
        }
        keHoach.sort(Comparator.comparingInt(AnhChoLuu::viTri));
        if (!keHoach.isEmpty() && keHoach.stream().noneMatch(AnhChoLuu::anhChinh)) {
            var dau = keHoach.getFirst();
            keHoach.set(0, new AnhChoLuu(dau.viTri(), dau.urlCu(), dau.tep(), true));
        }
        return new KeHoach(cu, keHoach);
    }

    List<AnhSanPham_Dto> chuanBi(KeHoach keHoach) {
        var moi = new ArrayList<AnhSanPham_Dto>();
        var tepTam = new ArrayList<String>();
        try {
            for (var anh : keHoach.anh()) {
                String url = anh.urlCu();
                if (anh.tep() != null) {
                    String ten = ghiTam(AnhCatalogUpload.doc(anh.tep()));
                    tepTam.add(ten);
                    url = URL_PREFIX + ten;
                }
                moi.add(new AnhSanPham_Dto(url, anh.anhChinh()));
            }
            var urlMoi = moi.stream().map(AnhSanPham_Dto::url).collect(Collectors.toSet());
            var tepCu = keHoach.hienTai().stream().map(AnhSanPham_Dto::url).filter(url -> !urlMoi.contains(url)).toList();
            if (!tepTam.isEmpty() || !tepCu.isEmpty()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        tepTam.forEach(ThuVienAnhSanPham_Service.this::congBo);
                        tepCu.forEach(ThuVienAnhSanPham_Service.this::donAnhCu);
                    }

                    @Override
                    public void afterCompletion(int status) {
                        if (status == STATUS_ROLLED_BACK) tepTam.forEach(ten -> xoa(thuMucTam.resolve(ten)));
                    }
                });
            }
            return moi;
        } catch (RuntimeException exception) {
            tepTam.forEach(ten -> xoa(thuMucTam.resolve(ten)));
            throw exception;
        }
    }

    void luu(SanPham sanPham, List<AnhSanPham_Dto> cu, List<AnhSanPham_Dto> moi) {
        if (cu.equals(moi)) return;
        if (!cu.isEmpty()) repository.xoaThuVien(sanPham.getMa());
        for (int i = 0; i < moi.size(); i++) {
            var anh = moi.get(i);
            repository.save(new AnhSanPham(sanPham, anh.url(), i + 1, anh.anhChinh()));
        }
    }

    public Optional<Path> anhCongKhai(String ten) {
        if (!TEN_ANH.matcher(ten).matches() || !dangThamChieu(URL_PREFIX + ten)) {
            return Optional.empty();
        }
        Path dich = thuMuc.resolve(ten);
        if (!laTep(dich)) congBo(ten);
        return laTep(dich) ? Optional.of(dich) : Optional.empty();
    }

    private String ghiTam(AnhCatalogUpload.Anh anh) {
        String ten = UUID.randomUUID() + "." + anh.dinhDang();
        Path tep = thuMucTam.resolve(ten);
        boolean daTao = false;
        try {
            Files.createDirectories(thuMucTam);
            if (!Files.isDirectory(thuMucTam, LinkOption.NOFOLLOW_LINKS)) throw new IOException("Kho tạm không hợp lệ.");
            try (var output = Files.newOutputStream(tep, StandardOpenOption.CREATE_NEW);
                 var anhOutput = new MemoryCacheImageOutputStream(output)) {
                daTao = true;
                if (!ImageIO.write(anh.hinh(), anh.dinhDang(), anhOutput)) throw new IOException("Thiếu bộ ghi ảnh.");
            }
            return ten;
        } catch (IOException exception) {
            if (daTao) xoa(tep);
            throw new UncheckedIOException("Không thể lưu ảnh sản phẩm.", exception);
        }
    }

    private void congBo(String ten) {
        Path tep = thuMucTam.resolve(ten);
        if (!Files.isDirectory(thuMucTam, LinkOption.NOFOLLOW_LINKS) || !laTep(tep)) return;
        try {
            Files.move(tep, thuMuc.resolve(ten), StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException exception) {
            // Metadata is committed. Leave the private file in place for the next read to retry.
            if (laTep(tep)) LOG.warn("Chưa thể công bố ảnh sản phẩm {}", ten);
        }
    }

    private void donAnhCu(String url) {
        if (!url.startsWith(URL_PREFIX)) return;
        String ten = url.substring(URL_PREFIX.length());
        if (!TEN_ANH.matcher(ten).matches()) return;
        try {
            if (Boolean.FALSE.equals(giaoDichDoc.execute(tx -> dangThamChieu(url)))) {
                xoa(thuMucTam.resolve(ten));
                xoa(thuMuc.resolve(ten));
            }
        } catch (RuntimeException exception) {
            LOG.warn("Chưa thể kiểm tra tham chiếu ảnh sản phẩm {}", ten);
        }
    }

    private boolean dangThamChieu(String url) {
        return repository.existsByUrlHinhAnh(url) || sanPhamRepository.existsByUrlAnhDaiDien(url)
            || bienTheRepository.existsByUrlHinhAnh(url);
    }

    private boolean laTep(Path tep) {
        return Files.isRegularFile(tep, LinkOption.NOFOLLOW_LINKS);
    }

    private void xoa(Path tep) {
        try {
            if (!tep.startsWith(thuMucTam) || Files.isDirectory(thuMucTam, LinkOption.NOFOLLOW_LINKS)) {
                Files.deleteIfExists(tep);
            }
        } catch (IOException exception) {
            LOG.warn("Chưa thể dọn ảnh sản phẩm {}", tep.getFileName());
        }
    }

    record KeHoach(List<AnhSanPham_Dto> hienTai, List<AnhChoLuu> anh) {
        boolean thayDoi() {
            return anh.stream().anyMatch(a -> a.tep() != null) || !hienTai.equals(anh.stream()
                .map(a -> new AnhSanPham_Dto(a.urlCu(), a.anhChinh())).toList());
        }
    }

    private record AnhChoLuu(int viTri, String urlCu, MultipartFile tep, boolean anhChinh) {}
}
