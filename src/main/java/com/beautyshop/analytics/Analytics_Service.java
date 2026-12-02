package com.beautyshop.analytics;

import com.beautyshop.analytics.Analytics_Adapter.TinHieu;
import com.beautyshop.analytics.Analytics_Repository.ChoGhi;
import com.beautyshop.service.ThongKe_Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class Analytics_Service {
    public static final int SO_NGAY_LUU = 30;
    static final int SUC_CHUA = 2048;
    private static final Logger log = LoggerFactory.getLogger(Analytics_Service.class);
    private final Analytics_Repository repository;
    private final Clock clock;
    private final ArrayBlockingQueue<ChoGhi> hangDoi = new ArrayBlockingQueue<>(SUC_CHUA);
    private final LongAdder boQuaKhiDay = new LongAdder();
    private final LongAdder loGhiLoi = new LongAdder();
    private final AtomicLong millisLoGanNhat = new AtomicLong();

    @Autowired
    public Analytics_Service(Analytics_Repository repository) { this(repository, Clock.systemUTC()); }

    Analytics_Service(Analytics_Repository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public UUID taoDongY() {
        var ma = UUID.randomUUID();
        var hienTai = utc();
        repository.taoDongY(bam(ma), hienTai, hienTai.plusDays(SO_NGAY_LUU));
        return ma;
    }

    public boolean conDongY(UUID ma) { return ma != null && repository.conDongY(bam(ma), utc()); }

    public void rutDongY(UUID ma) {
        if (ma != null) repository.rutDongY(bam(ma));
    }

    boolean xepHang(UUID ma, TinHieu tinHieu) {
        var hienTai = clock.instant();
        String luaChon = bam(ma);
        long khoangPhien = Math.floorDiv(hienTai.getEpochSecond(), Duration.ofMinutes(30).toSeconds());
        String phien = UUID.nameUUIDFromBytes((ma + ":" + khoangPhien).getBytes(StandardCharsets.US_ASCII)).toString();
        boolean nhan = hangDoi.offer(new ChoGhi(UUID.randomUUID().toString(), luaChon, phien,
            LocalDateTime.ofInstant(hienTai, ZoneOffset.UTC), tinHieu));
        if (!nhan) boQuaKhiDay.increment();
        return nhan;
    }

    private record Nhom(String ma, String phien) {}

    @Scheduled(fixedDelayString = "${app.analytics.flush-ms:1000}")
    void ghiLo() {
        var lo = new ArrayList<ChoGhi>();
        if (hangDoi.drainTo(lo, 128) == 0) return;
        long batDau = System.nanoTime();
        var nhom = lo.stream().collect(Collectors.groupingBy(suKien -> new Nhom(suKien.luaChon(), suKien.phien())));
        var hienTai = utc();
        nhom.forEach((khoa, suKien) -> {
            try {
                repository.ghiNhom(khoa.ma(), khoa.phien(), suKien, hienTai);
            } catch (DataAccessException | TransactionException loi) {
                loGhiLoi.increment();
            }
        });
        millisLoGanNhat.set(Duration.ofNanos(System.nanoTime() - batDau).toMillis());
    }

    @Scheduled(initialDelayString = "${app.analytics.cleanup-ms:60000}", fixedDelayString = "${app.analytics.cleanup-ms:60000}")
    void donHetHan() {
        var hienTai = utc();
        try {
            repository.donHetHan(hienTai, hienTai.minusDays(SO_NGAY_LUU));
        } catch (DataAccessException loi) {
            log.warn("Chua the don du lieu phan tich het han");
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public BaoCao baoCao(ThongKe_Service.Ky ky) {
        var hetHan = utc().minusDays(SO_NGAY_LUU);
        var tu = utc(ky.tu());
        if (tu.isBefore(hetHan)) tu = hetHan;
        var den = utc(ky.den().plusDays(1));
        return new BaoCao(repository.theoNgay(tu, den), repository.xemNhieu(tu, den), repository.pheu(tu, den),
            hangDoi.size(), boQuaKhiDay.sum(), loGhiLoi.sum(), millisLoGanNhat.get());
    }

    public record BaoCao(List<Analytics_Repository.TheoNgay> ngay, List<Analytics_Repository.SanPham> sanPham,
                         Analytics_Repository.Pheu pheu, int dangCho, long boQuaKhiDay, long loGhiLoi, long millisLoGanNhat) {}

    private LocalDateTime utc() { return LocalDateTime.ofInstant(clock.instant(), ZoneOffset.UTC); }

    private static LocalDateTime utc(LocalDate ngay) {
        return LocalDateTime.ofInstant(ngay.atStartOfDay(ThongKe_Service.MUI_GIO).toInstant(), ZoneOffset.UTC);
    }

    static String bam(UUID ma) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(ma.toString().getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException loi) {
            throw new IllegalStateException(loi);
        }
    }
}
