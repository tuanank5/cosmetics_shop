package com.beautyshop.service;

import com.beautyshop.repository.BienTheSanPham_Repository;
import com.beautyshop.repository.SanPham_Repository;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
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
import org.springframework.web.multipart.MultipartFile;

@Service
public class AnhBienTheSanPham_Service {
    public static final String URL_PREFIX = "/uploads/sku/";
    private static final Pattern TEN_ANH = Pattern.compile("[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}\\.(jpg|png)");
    public static final long GIOI_HAN_BYTE = AnhCatalogUpload.GIOI_HAN_BYTE;
    private static final Logger logger = LoggerFactory.getLogger(AnhBienTheSanPham_Service.class);
    private final Path thuMuc;
    private final BienTheSanPham_Repository bienTheRepository;
    private final SanPham_Repository sanPhamRepository;
    private final TransactionTemplate giaoDichDoc;

    public AnhBienTheSanPham_Service(@Value("${app.uploads.sku-dir:uploads/sku}") Path thuMuc,
            BienTheSanPham_Repository bienTheRepository, SanPham_Repository sanPhamRepository,
            PlatformTransactionManager transactionManager) {
        this.thuMuc = thuMuc.toAbsolutePath().normalize();
        this.bienTheRepository = bienTheRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.giaoDichDoc = new TransactionTemplate(transactionManager);
        giaoDichDoc.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        giaoDichDoc.setReadOnly(true);
    }

    String luu(MultipartFile tapTin) {
        var anh = AnhCatalogUpload.doc(tapTin);
        String ten = UUID.randomUUID() + "." + anh.dinhDang();
        Path dich = thuMuc.resolve(ten);
        boolean daTao = false;
        try {
            Files.createDirectories(thuMuc);
            try (var output = Files.newOutputStream(dich, StandardOpenOption.CREATE_NEW);
                 var anhOutput = new MemoryCacheImageOutputStream(output)) {
                daTao = true;
                if (!ImageIO.write(anh.hinh(), anh.dinhDang(), anhOutput)) {
                    throw new IOException("Thiếu bộ ghi ảnh.");
                }
            }
        } catch (IOException exception) {
            if (daTao) {
                xoa(URL_PREFIX + ten);
            }
            throw new UncheckedIOException("Không thể lưu ảnh catalog.", exception);
        }
        return URL_PREFIX + ten;
    }

    public Optional<Path> anhCongKhai(String ten) {
        return tim(ten).filter(path -> dangThamChieu(URL_PREFIX + ten));
    }

    private boolean dangThamChieu(String url) {
        return sanPhamRepository.existsByUrlAnhDaiDien(url) || bienTheRepository.existsByUrlHinhAnh(url);
    }

    void theoDoiThayAnh(String urlCu, String urlMoi) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status == STATUS_ROLLED_BACK) {
                    xoa(urlMoi);
                } else if (status == STATUS_COMMITTED && urlCu != null && urlCu.startsWith(URL_PREFIX)) {
                    // Đọc bằng giao dịch mới để thấy các tham chiếu đã commit ở cả hai bảng.
                    if (Boolean.FALSE.equals(giaoDichDoc.execute(tx -> dangThamChieu(urlCu)))) {
                        xoa(urlCu);
                    }
                }
            }
        });
    }

    private Optional<Path> tim(String ten) {
        if (!TEN_ANH.matcher(ten).matches()) {
            return Optional.empty();
        }
        Path path = thuMuc.resolve(ten);
        return Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) ? Optional.of(path) : Optional.empty();
    }

    private void xoa(String url) {
        if (url == null || !url.startsWith(URL_PREFIX)) {
            return;
        }
        tim(url.substring(URL_PREFIX.length())).ifPresent(path -> {
            try {
                Files.deleteIfExists(path);
            } catch (IOException exception) {
                logger.warn("Không thể xóa ảnh catalog {}", path.getFileName());
            }
        });
    }
}
