package com.beautyshop.service;

import com.beautyshop.security.PhienNguoiDung;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HoTroChung_Service {
    public static final String KENH_PHONG = "/topic/live-support/room/";
    public static final String KENH_INBOX = "/topic/live-support/inbox";
    private static final int SO_TIN = 40;
    private static final int SO_PHONG = 30;

    private final JdbcClient jdbc;
    private final SimpMessagingTemplate broker;

    HoTroChung_Service(JdbcClient jdbc, SimpMessagingTemplate broker) {
        this.jdbc = jdbc;
        this.broker = broker;
    }

    public void kiemKetNoi(PhienNguoiDung phien) {
        kiemPhien(phien, false);
    }

    public void kiemInbox(PhienNguoiDung phien) {
        kiemPhien(phien, false);
        yeuCauAdmin(phien);
    }

    public Optional<Phong> cuocCuaKhach(PhienNguoiDung phien) {
        kiemPhien(phien, false);
        yeuCauKhach(phien);
        return jdbc.sql("SELECT ma_cuoc, trang_thai FROM cuoc_ho_tro_chung WHERE ma_khach_hang=?")
            .param(phien.getMaNguoiDung())
            .query((rs, row) -> new Phong(rs.getString(1), TrangThai.valueOf(rs.getString(2))))
            .optional();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void moCuoc(PhienNguoiDung phien) {
        kiemPhien(phien, true);
        yeuCauKhach(phien);
        String maCuoc = UUID.randomUUID().toString();
        int tao = jdbc.sql("""
            INSERT INTO cuoc_ho_tro_chung(ma_cuoc, ma_khach_hang)
            SELECT ?,? WHERE NOT EXISTS (SELECT 1 FROM cuoc_ho_tro_chung WHERE ma_khach_hang=?)
            """).params(maCuoc, phien.getMaNguoiDung(), phien.getMaNguoiDung()).update();
        if (tao == 1) thongBaoSauCommit(maCuoc);
    }

    public Phong phong(PhienNguoiDung phien, UUID maCuoc) {
        kiemPhien(phien, false);
        return timPhong(phien, maCuoc, false);
    }

    public Inbox inbox(PhienNguoiDung phien, Loc loc, int trang) {
        kiemInbox(phien);
        if (trang < 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        long admin = phien.getMaNguoiDung();
        String dieuKien = switch (loc) {
            case TAT_CA -> "1=1";
            case DANG_MO -> "c.trang_thai <> 'DA_XU_LY'";
            case MOI -> "c.trang_thai = 'MOI'";
            case DA_TRA_LOI -> "c.trang_thai = 'DA_TRA_LOI'";
            case DA_XU_LY -> "c.trang_thai = 'DA_XU_LY'";
        };
        var phong = jdbc.sql("""
            SELECT c.ma_cuoc, c.trang_thai,
                (SELECT COUNT(*) FROM tin_ho_tro_chung t
                 WHERE t.ma_cuoc=c.ma_cuoc AND NOT t.tu_admin AND t.ma_tin>COALESCE(d.ma_tin_cuoi,0))
            FROM cuoc_ho_tro_chung c LEFT JOIN doc_tin_ho_tro_chung d
                ON d.ma_cuoc=c.ma_cuoc AND d.ma_nguoi_doc=?
            WHERE %s
            ORDER BY c.cap_nhat DESC, c.ma_cuoc DESC LIMIT ? OFFSET ?
            """.formatted(dieuKien)).params(admin, SO_PHONG + 1, (long) trang * SO_PHONG)
            .query((rs, row) -> new DongInbox(rs.getString(1), TrangThai.valueOf(rs.getString(2)), rs.getLong(3)))
            .list();
        long chuaDoc = jdbc.sql("""
            SELECT COUNT(*) FROM tin_ho_tro_chung t LEFT JOIN doc_tin_ho_tro_chung d
                ON d.ma_cuoc=t.ma_cuoc AND d.ma_nguoi_doc=?
            WHERE NOT t.tu_admin AND t.ma_tin>COALESCE(d.ma_tin_cuoi,0)
            """).param(admin).query(Long.class).single();
        return new Inbox(List.copyOf(phong.subList(0, Math.min(phong.size(), SO_PHONG))), chuaDoc, phong.size() > SO_PHONG);
    }

    public LichSu<Tin> lichSuKhach(PhienNguoiDung phien, UUID maCuoc, long after, long before) {
        Phong phong = phong(phien, maCuoc);
        yeuCauKhach(phien);
        return trangTin(phong, after, before, "ma_tin, tu_admin, noi_dung, ngay_gui",
            (rs, row) -> new Tin(rs.getString(1), rs.getBoolean(2), rs.getString(3), gioUtc(rs.getObject(4, LocalDateTime.class))));
    }

    public LichSu<TinAdmin> lichSuAdmin(PhienNguoiDung phien, UUID maCuoc, long after, long before) {
        Phong phong = phong(phien, maCuoc);
        yeuCauAdmin(phien);
        return trangTin(phong, after, before, "ma_tin, tu_admin, noi_dung, ngay_gui, ma_nguoi_gui",
            (rs, row) -> new TinAdmin(rs.getString(1), rs.getBoolean(2), rs.getString(3),
                gioUtc(rs.getObject(4, LocalDateTime.class)), rs.getString(5)));
    }

    public List<ChuyenTrangThai> nhatKy(PhienNguoiDung phien, UUID maCuoc) {
        kiemInbox(phien);
        timPhong(phien, maCuoc, false);
        return jdbc.sql("""
            SELECT ma_nguoi_thuc_hien, trang_thai_cu, trang_thai_moi, thoi_diem
            FROM trang_thai_ho_tro_chung WHERE ma_cuoc=? ORDER BY ma_su_kien DESC LIMIT 40
            """).param(maCuoc.toString()).query((rs, row) -> new ChuyenTrangThai(rs.getString(1),
                TrangThai.valueOf(rs.getString(2)), TrangThai.valueOf(rs.getString(3)), gioUtc(rs.getObject(4, LocalDateTime.class))))
            .list();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public String gui(PhienNguoiDung phien, UUID maCuoc, UUID requestId, String text) {
        if (requestId == null || !noiDungHopLe(text)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        kiemPhien(phien, true);
        Phong phong = timPhong(phien, maCuoc, true);
        String noiDung = text.strip();
        var cu = jdbc.sql("""
            SELECT ma_tin, noi_dung FROM tin_ho_tro_chung WHERE ma_cuoc=? AND ma_nguoi_gui=? AND ma_gui=?
            """).params(phong.maCuoc(), phien.getMaNguoiDung(), requestId.toString())
            .query((rs, row) -> new TinDaGui(rs.getString(1), rs.getString(2))).optional();
        if (cu.isPresent()) {
            if (!cu.get().noiDung().equals(noiDung)) throw new ResponseStatusException(HttpStatus.CONFLICT);
            return cu.get().id();
        }
        if (phong.trangThai() == TrangThai.DA_XU_LY) throw new ResponseStatusException(HttpStatus.CONFLICT);
        long daGui = jdbc.sql("""
            SELECT COUNT(*) FROM tin_ho_tro_chung WHERE ma_nguoi_gui=? AND ngay_gui>=UTC_TIMESTAMP(6)-INTERVAL 1 MINUTE
            """).param(phien.getMaNguoiDung()).query(Long.class).single();
        if (daGui >= 15) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);

        boolean admin = laAdmin(phien);
        String id = jdbc.sql("""
            INSERT INTO tin_ho_tro_chung(ma_cuoc, ma_nguoi_gui, tu_admin, ma_gui, noi_dung)
            VALUES(?,?,?,?,?) RETURNING ma_tin
            """).params(phong.maCuoc(), phien.getMaNguoiDung(), admin, requestId.toString(), noiDung)
            .query(String.class).single();
        capNhatTrangThai(phien, phong, admin ? TrangThai.DA_TRA_LOI : TrangThai.MOI);
        thongBaoSauCommit(phong.maCuoc());
        return id;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void daDoc(PhienNguoiDung phien, UUID maCuoc, long last) {
        kiemPhien(phien, true);
        Phong phong = timPhong(phien, maCuoc, false);
        boolean tinThuocPhong = jdbc.sql("SELECT ma_tin FROM tin_ho_tro_chung WHERE ma_cuoc=? AND ma_tin=?")
            .params(phong.maCuoc(), last).query(Long.class).optional().isPresent();
        if (!tinThuocPhong) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        long moc = jdbc.sql("SELECT ma_tin_cuoi FROM doc_tin_ho_tro_chung WHERE ma_cuoc=? AND ma_nguoi_doc=?")
            .params(phong.maCuoc(), phien.getMaNguoiDung()).query(Long.class).optional().orElse(0L);
        if (moc >= last) return;
        jdbc.sql("""
            INSERT INTO doc_tin_ho_tro_chung(ma_cuoc, ma_nguoi_doc, ma_tin_cuoi) VALUES(?,?,?)
            ON DUPLICATE KEY UPDATE ma_tin_cuoi=GREATEST(ma_tin_cuoi, VALUES(ma_tin_cuoi))
            """).params(phong.maCuoc(), phien.getMaNguoiDung(), last).update();
        if (laAdmin(phien)) thongBaoSauCommit(null);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void doiTrangThai(PhienNguoiDung phien, UUID maCuoc, boolean dong) {
        kiemPhien(phien, true);
        if (dong) yeuCauAdmin(phien);
        Phong phong = timPhong(phien, maCuoc, true);
        if (dong == (phong.trangThai() == TrangThai.DA_XU_LY)) return;
        capNhatTrangThai(phien, phong, dong ? TrangThai.DA_XU_LY : TrangThai.MOI);
        thongBaoSauCommit(phong.maCuoc());
    }

    static boolean noiDungHopLe(String text) {
        return text != null && !text.isBlank() && text.length() <= 1000
            && text.codePoints().noneMatch(c -> Character.isISOControl(c) && c != '\n' && c != '\r' && c != '\t');
    }

    private <T> LichSu<T> trangTin(Phong phong, long after, long before, String cot,
                                  org.springframework.jdbc.core.RowMapper<T> anhXa) {
        if (after < 0 || before <= after) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        var tin = jdbc.sql("""
            SELECT %s FROM tin_ho_tro_chung WHERE ma_cuoc=? AND ma_tin>? AND ma_tin<?
            ORDER BY ma_tin %s LIMIT ?
            """.formatted(cot, after == 0 ? "DESC" : "ASC"))
            .params(phong.maCuoc(), after, before, SO_TIN + 1).query(anhXa).list();
        var trang = tin.subList(0, Math.min(tin.size(), SO_TIN));
        return new LichSu<>(List.copyOf(after == 0 ? trang.reversed() : trang), tin.size() > SO_TIN, phong.trangThai());
    }

    private Phong timPhong(PhienNguoiDung phien, UUID maCuoc, boolean khoa) {
        return jdbc.sql("""
            SELECT ma_cuoc, trang_thai FROM cuoc_ho_tro_chung WHERE ma_cuoc=? AND (ma_khach_hang=? OR ?)
            """ + (khoa ? " FOR UPDATE" : ""))
            .params(maCuoc.toString(), phien.getMaNguoiDung(), laAdmin(phien))
            .query((rs, row) -> new Phong(rs.getString(1), TrangThai.valueOf(rs.getString(2))))
            .optional().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void kiemPhien(PhienNguoiDung phien, boolean khoa) {
        if (phien == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (!laAdmin(phien) && !coVaiTro(phien, "ROLE_CUSTOMER")) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        boolean hieuLuc = jdbc.sql("""
            SELECT ma_nguoi_dung FROM nguoi_dung WHERE ma_nguoi_dung=? AND kich_hoat
                AND phien_ban_xac_thuc=? AND vai_tro=?
            """ + (khoa ? " FOR UPDATE" : ""))
            .params(phien.getMaNguoiDung(), phien.getPhienBanXacThuc(), laAdmin(phien) ? "ADMIN" : "CUSTOMER")
            .query(Long.class).optional().isPresent();
        if (!hieuLuc) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private static void yeuCauAdmin(PhienNguoiDung phien) {
        if (!laAdmin(phien)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private static void yeuCauKhach(PhienNguoiDung phien) {
        if (!coVaiTro(phien, "ROLE_CUSTOMER")) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }

    private static boolean laAdmin(PhienNguoiDung phien) {
        return coVaiTro(phien, "ROLE_ADMIN");
    }

    private static boolean coVaiTro(PhienNguoiDung phien, String vaiTro) {
        return phien.getAuthorities().stream().anyMatch(a -> vaiTro.equals(a.getAuthority()));
    }

    private void capNhatTrangThai(PhienNguoiDung phien, Phong phong, TrangThai moi) {
        jdbc.sql("UPDATE cuoc_ho_tro_chung SET trang_thai=?, cap_nhat=UTC_TIMESTAMP(6) WHERE ma_cuoc=?")
            .params(moi.name(), phong.maCuoc()).update();
        if (moi != phong.trangThai()) {
            jdbc.sql("""
                INSERT INTO trang_thai_ho_tro_chung(ma_cuoc, ma_nguoi_thuc_hien, trang_thai_cu, trang_thai_moi)
                VALUES(?,?,?,?)
                """).params(phong.maCuoc(), phien.getMaNguoiDung(), phong.trangThai().name(), moi.name()).update();
        }
    }

    private void thongBaoSauCommit(String maCuoc) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                if (maCuoc != null) thongBao(KENH_PHONG + maCuoc);
                thongBao(KENH_INBOX);
            }
        });
    }

    private void thongBao(String kenh) {
        try {
            broker.convertAndSend(kenh, "refresh");
        } catch (MessagingException unavailable) {
            // Lịch sử HTTP dùng timestamp và ID đã lưu để tiếp tục đồng bộ.
        }
    }

    private static String gioUtc(LocalDateTime ngay) {
        return ngay.toInstant(ZoneOffset.UTC).toString();
    }

    public enum TrangThai {
        MOI("Mới"), DA_TRA_LOI("Đã trả lời"), DA_XU_LY("Đã xử lý");

        private final String nhan;
        TrangThai(String nhan) { this.nhan = nhan; }
        public String nhan() { return nhan; }
    }
    public enum Loc {
        TAT_CA("Tất cả"), DANG_MO("Đang mở"), MOI("Mới"), DA_TRA_LOI("Đã trả lời"), DA_XU_LY("Đã xử lý");

        private final String nhan;
        Loc(String nhan) { this.nhan = nhan; }
        public String nhan() { return nhan; }
    }
    public record Phong(String maCuoc, TrangThai trangThai) {}
    public record Tin(String id, boolean tuAdmin, String text, String ngay) {}
    public record TinAdmin(String id, boolean tuAdmin, String text, String ngay, String maNguoiGui) {}
    public record LichSu<T>(List<T> tin, boolean conTin, TrangThai trangThai) {}
    public record DongInbox(String maCuoc, TrangThai trangThai, long chuaDoc) {}
    public record Inbox(List<DongInbox> phong, long chuaDoc, boolean conTrang) {}
    public record ChuyenTrangThai(String maNguoiThucHien, TrangThai cu, TrangThai moi, String ngay) {}
    private record TinDaGui(String id, String noiDung) {}
}
