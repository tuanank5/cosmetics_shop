package com.beautyshop.service;

import com.beautyshop.security.PhienNguoiDung;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HoTro_Service {
    private static final DateTimeFormatter VIET_NAM = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
        .withZone(java.time.ZoneId.of("Asia/Ho_Chi_Minh"));
    private final JdbcClient jdbc;
    private final SimpMessagingTemplate broker;
    private final SuKienQuanTri_Service audit;

    HoTro_Service(JdbcClient jdbc, SimpMessagingTemplate broker, SuKienQuanTri_Service audit) {
        this.jdbc = jdbc;
        this.broker = broker;
        this.audit = audit;
    }

    public boolean nhanVien(PhienNguoiDung phien) {
        return phien != null && phien.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private void kiemPhien(PhienNguoiDung phien, boolean khoa) {
        if (phien == null || jdbc.sql("""
                SELECT ma_nguoi_dung FROM nguoi_dung WHERE ma_nguoi_dung=? AND kich_hoat
                  AND phien_ban_xac_thuc=? AND vai_tro=?
                """ + (khoa ? " FOR UPDATE" : ""))
            .params(phien.getMaNguoiDung(), phien.getPhienBanXacThuc(), nhanVien(phien) ? "ADMIN" : "CUSTOMER")
            .query(Long.class).optional().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
    }

    public String hoSo(PhienNguoiDung phien, long id) {
        kiemPhien(phien, false);
        return hoSoDaKiemPhien(phien, id);
    }

    private String hoSoDaKiemPhien(PhienNguoiDung phien, long id) {
        return jdbc.sql("""
            SELECT COALESCE(ma_hien_thi,CAST(ma_yeu_cau_doi_tra AS CHAR)) FROM yeu_cau_doi_tra
            WHERE ma_yeu_cau_doi_tra=? AND (ma_nguoi_dung=? OR ?) AND loai_yeu_cau='DOI_HANG'
            """).params(id, phien.getMaNguoiDung(), nhanVien(phien)).query(String.class).optional()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    public List<Phong> inbox(PhienNguoiDung phien, String q) {
        return inbox(phien, q, "all", null);
    }

    public List<Phong> inbox(PhienNguoiDung phien, String q, String loc, Long dangMo) {
        kiemPhien(phien, false);
        if (!nhanVien(phien)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return jdbc.sql("""
            SELECT * FROM (
                SELECT y.ma_yeu_cau_doi_tra AS id,
                    COALESCE(y.ma_hien_thi,CAST(y.ma_yeu_cau_doi_tra AS CHAR)) AS ma, u.ho_ten,
                    COALESCE(h.da_xu_ly,FALSE) AS da_xu_ly, h.ma_yeu_cau IS NOT NULL AS da_tao,
                    h.cap_nhat, t.noi_dung, t.tu_nhan_vien,
                    (SELECT COUNT(*) FROM tin_ho_tro x WHERE x.ma_yeu_cau=h.ma_yeu_cau
                     AND NOT x.tu_nhan_vien AND x.ma_tin>COALESCE(d.ma_tin_cuoi,0)) AS chua_doc
                FROM yeu_cau_doi_tra y JOIN nguoi_dung u ON u.ma_nguoi_dung=y.ma_nguoi_dung
                LEFT JOIN cuoc_ho_tro h ON h.ma_yeu_cau=y.ma_yeu_cau_doi_tra
                LEFT JOIN doc_tin_ho_tro d ON d.ma_yeu_cau=h.ma_yeu_cau AND d.ma_nguoi_doc=:admin
                LEFT JOIN tin_ho_tro t ON t.ma_tin=(
                    SELECT MAX(x.ma_tin) FROM tin_ho_tro x WHERE x.ma_yeu_cau=h.ma_yeu_cau)
                WHERE y.loai_yeu_cau='DOI_HANG'
            ) p
            WHERE id=:dangMo OR (
                (LOCATE(LOWER(:q),LOWER(ma))>0 OR LOCATE(LOWER(:q),LOWER(ho_ten))>0 OR :q='')
                AND CASE :loc
                    WHEN 'unread' THEN chua_doc>0
                    WHEN 'waiting' THEN NOT da_xu_ly AND tu_nhan_vien=FALSE
                    WHEN 'resolved' THEN da_xu_ly
                    ELSE TRUE END
            )
            ORDER BY COALESCE(id=:dangMo,FALSE) DESC, da_tao DESC, da_xu_ly,
                     (tu_nhan_vien=FALSE) DESC, cap_nhat DESC, id DESC LIMIT 100
            """).param("admin",phien.getMaNguoiDung()).param("q",q).param("loc",loc).param("dangMo",dangMo)
            .query((rs,n) -> {
                var capNhat = rs.getObject(6,LocalDateTime.class);
                return new Phong(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getBoolean(4),
                    rs.getLong(9),rs.getBoolean(8),rs.getBoolean(5),rs.getString(7),
                    capNhat == null ? null : VIET_NAM.format(capNhat.toInstant(ZoneOffset.UTC)));
            }).list();
    }

    public List<Tin> doc(PhienNguoiDung phien, long id, long after, long before) {
        hoSo(phien,id);
        var rows = jdbc.sql("""
            SELECT ma_tin,tu_nhan_vien,noi_dung,ngay_gui FROM tin_ho_tro
            WHERE ma_yeu_cau=? AND ma_tin>? AND ma_tin<?
            ORDER BY ma_tin
            """ + (after == 0 ? " DESC" : "") + " LIMIT 40")
            .params(id,after,before).query((rs,n) -> new Tin(rs.getLong(1),rs.getBoolean(2),rs.getString(3),
                VIET_NAM.format(rs.getObject(4,LocalDateTime.class).toInstant(ZoneOffset.UTC)))).list();
        return after == 0 ? rows.reversed() : rows;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public long gui(PhienNguoiDung phien, long id, UUID request, String text) {
        if (text == null || text.isBlank() || text.length()>1000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        kiemPhien(phien, true);
        hoSoDaKiemPhien(phien, id);
        jdbc.sql("INSERT INTO cuoc_ho_tro(ma_yeu_cau) VALUES(?) ON DUPLICATE KEY UPDATE ma_yeu_cau=VALUES(ma_yeu_cau)")
            .param(id).update();
        var daGui = jdbc.sql("SELECT ma_tin FROM tin_ho_tro WHERE ma_yeu_cau=? AND ma_nguoi_gui=? AND ma_gui=?")
            .params(id,phien.getMaNguoiDung(),request.toString()).query(Long.class).optional();
        if (daGui.isPresent()) return daGui.get();
        if (jdbc.sql("SELECT COUNT(*) FROM tin_ho_tro WHERE ma_nguoi_gui=? AND ngay_gui>=UTC_TIMESTAMP(6)-INTERVAL 1 MINUTE")
            .param(phien.getMaNguoiDung()).query(Long.class).single() >= 15) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
        boolean admin = nhanVien(phien);
        var event = admin ? audit.batDau(SuKienQuanTri_Service.HanhDong.SUPPORT_REPLY, "SUPPORT", id) : null;
        long maTin = jdbc.sql("""
            INSERT INTO tin_ho_tro(ma_yeu_cau,ma_nguoi_gui,tu_nhan_vien,ma_gui,noi_dung)
            VALUES(?,?,?,?,?) RETURNING ma_tin
            """).params(id,phien.getMaNguoiDung(),admin,request.toString(),text.strip()).query(Long.class).single();
        jdbc.sql("UPDATE cuoc_ho_tro SET da_xu_ly=FALSE,cap_nhat=UTC_TIMESTAMP(6) WHERE ma_yeu_cau=?").param(id).update();
        if (event != null) audit.thanhCong(event,id,null,maTin);
        thongBaoSauCommit(id);
        return maTin;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void daDoc(PhienNguoiDung phien, long id, long tin) {
        kiemPhien(phien,true);
        hoSoDaKiemPhien(phien,id);
        if (jdbc.sql("SELECT ma_tin FROM tin_ho_tro WHERE ma_tin=? AND ma_yeu_cau=?")
            .params(tin,id).query(Long.class).optional().isEmpty()) return;
        jdbc.sql("""
            INSERT INTO doc_tin_ho_tro(ma_yeu_cau,ma_nguoi_doc,ma_tin_cuoi) VALUES(?,?,?)
            ON DUPLICATE KEY UPDATE ma_tin_cuoi=GREATEST(ma_tin_cuoi,VALUES(ma_tin_cuoi))
            """).params(id,phien.getMaNguoiDung(),tin).update();
    }

    @Transactional
    public void xuLy(PhienNguoiDung phien, long id) {
        kiemPhien(phien,true);
        if (!nhanVien(phien)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        hoSoDaKiemPhien(phien,id);
        var event = audit.batDau(SuKienQuanTri_Service.HanhDong.SUPPORT_RESOLVE,"SUPPORT",id);
        if (jdbc.sql("UPDATE cuoc_ho_tro SET da_xu_ly=TRUE,cap_nhat=UTC_TIMESTAMP(6) WHERE ma_yeu_cau=? AND NOT da_xu_ly").param(id).update()>0)
            audit.thanhCong(event,id,false,true);
    }

    private void thongBaoSauCommit(long id) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                try {
                    broker.convertAndSend("/topic/support/"+id,"refresh");
                } catch (org.springframework.messaging.MessagingException unavailable) {
                    // HTTP catches up from the durable cursor when the broker is unavailable.
                }
            }
        });
    }

    public record Phong(long id,String ma,String ten,boolean daXuLy,long chuaDoc,boolean daTraLoi,
                        boolean daTao,String tinCuoi,String capNhat) {
        public String getTrangThai() {
            if (!daTao) return "Chưa mở hội thoại";
            if (tinCuoi == null) return "Chưa có tin nhắn";
            return daXuLy ? "Đã xử lý" : chuaDoc > 0 ? "Mới" : daTraLoi ? "Đã trả lời" : "Chờ phản hồi";
        }
    }
    public record Tin(long id,boolean nhanVien,String text,String ngay) {}
}
