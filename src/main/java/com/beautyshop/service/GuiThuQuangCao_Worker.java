package com.beautyshop.service;

import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import java.net.URI;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.util.HtmlUtils;

@Component
public class GuiThuQuangCao_Worker {
    private static final String FROM = "beautyshop.support@gmail.com";
    private final JdbcClient jdbc;
    private final TransactionTemplate tx;
    private final Environment env;
    private final ThuQuangCao_Service thu;
    private final SecureRandom random = new SecureRandom();

    public GuiThuQuangCao_Worker(JdbcClient jdbc,TransactionTemplate tx,Environment env,ThuQuangCao_Service thu) {
        this.jdbc=jdbc; this.tx=tx; this.env=env; this.thu=thu;
    }
    private String setting(String name) { return env.getProperty("app.promo."+name,"").strip(); }
    private int limit(String name,int max) { return Math.clamp(env.getProperty("app.promo."+name,Integer.class,max),0,max); }
    private boolean local() { return env.matchesProfiles("test","qa") && setting("host").equals("127.0.0.1"); }
    public boolean sanSang() {
        if (!env.getProperty("app.promo.enabled",Boolean.class,false) || (!local() && (setting("sender-name").isEmpty() || setting("sender-address").isEmpty() || setting("sender-contact").isEmpty()))) return false;
        try {
            URI base = URI.create(setting("public-url"));
            return base.getHost()!=null && base.getUserInfo()==null && base.getFragment()==null && base.getQuery()==null
                && base.getPath().isEmpty() && (local() || ("https".equals(base.getScheme()) &&
                setting("host").equals("smtp.gmail.com") && !setting("password").isBlank()));
        } catch (IllegalArgumentException ex) { return false; }
    }

    private final java.util.concurrent.ExecutorService executor =
        java.util.concurrent.Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().name("beautyshop-promo-mail").factory());
    private final java.util.concurrent.atomic.AtomicBoolean dangChay = new java.util.concurrent.atomic.AtomicBoolean();

    @jakarta.annotation.PreDestroy
    void dongWorker() { executor.shutdownNow(); }

    @Scheduled(initialDelayString="${app.promo.initial-delay-ms:15000}",fixedDelay=15000)
    public void kichHoatWorker() {
        if (!sanSang() || !dangChay.compareAndSet(false,true)) return;
        executor.execute(()->{
            try { xuLy(); }
            finally { dangChay.set(false); }
        });
    }
    public void xuLy() {
        if (!sanSang()) return;
        for (int i=0;i<limit("batch-size",10);i++) {
            var lan=tx.execute(s->giuLuot());
            if (lan==null) return;
            tx.executeWithoutResult(s->gui(lan));
        }
    }
    private record LanGui(long id,String token) {}

    private LanGui giuLuot() {
        jdbc.sql("SELECT ma FROM dieu_phoi_thu WHERE ma=1 FOR UPDATE").query(Integer.class).single();
        jdbc.sql("UPDATE thu_quang_cao SET trang_thai='UNKNOWN' WHERE trang_thai='PROCESSING' AND bat_dau<TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 5 MINUTE").update();
        long day=jdbc.sql("SELECT COUNT(*) FROM lan_gui_quang_cao WHERE bat_dau>TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 1 DAY").query(Long.class).single();
        long minute=jdbc.sql("SELECT COUNT(*) FROM lan_gui_quang_cao WHERE bat_dau>TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 1 MINUTE").query(Long.class).single();
        if (day>=limit("daily-limit",50) || minute>=limit("rate-limit",5)) return null;
        var id=jdbc.sql("""
            SELECT t.ma FROM thu_quang_cao t WHERE t.trang_thai IN ('QUEUED','RETRY_PENDING') AND t.thu_lai<=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))
            AND NOT EXISTS (SELECT 1 FROM thu_quang_cao a WHERE a.email_bam=t.email_bam AND a.ma<>t.ma AND a.bat_dau>TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))-INTERVAL 1 DAY)
            ORDER BY t.ma LIMIT 1 FOR UPDATE
            """).query(Long.class).optional();
        if (id.isEmpty()) return null;
        long ma=id.get();
        byte[] bytes=new byte[32]; random.nextBytes(bytes);
        String token=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        jdbc.sql("INSERT INTO lan_gui_quang_cao(ma_thu,bat_dau) VALUES(?,TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)))").param(ma).update();
        jdbc.sql("UPDATE thu_quang_cao SET trang_thai='PROCESSING',bat_dau=TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6)),lan_thu=lan_thu+1,huy_bam=SHA2(?,256) WHERE ma=?")
            .params(token,ma).update();
        return new LanGui(ma,token);
    }

    private void gui(LanGui lan) {
        long id=lan.id();
        var row=jdbc.sql("""
            SELECT n.email,c.tieu_de,c.noi_dung,c.duong_dan,c.ma_phieu,c.hieu_luc_tu,c.hieu_luc_den,t.lan_thu FROM thu_quang_cao t
            JOIN chien_dich_thong_bao c USING(ma_chien_dich) JOIN nguoi_dung n USING(ma_nguoi_dung)
            JOIN tuy_chon_thu u USING(ma_nguoi_dung) WHERE t.ma=? AND t.trang_thai='PROCESSING'
            AND t.email_bam=u.email_bam AND
            """ + ThuQuangCao_Service.DIEU_KIEN + """
             AND (c.ma_phieu IS NOT NULL OR c.hieu_luc_den > TIMESTAMPADD(HOUR, 7, TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))))
             AND (c.duong_dan IN ('','/products') OR EXISTS (SELECT 1 FROM san_pham s
               JOIN thuong_hieu h USING(ma_thuong_hieu) JOIN danh_muc d USING(ma_danh_muc)
               WHERE CONCAT('/products/',s.duong_dan)=c.duong_dan AND h.dang_hoat_dong AND d.dang_hoat_dong
               AND s.dang_hoat_dong AND EXISTS(SELECT 1 FROM bien_the_san_pham v WHERE v.ma_san_pham=s.ma_san_pham AND v.dang_hoat_dong)))
             AND (c.ma_phieu IS NULL OR NOT EXISTS(SELECT 1 FROM pham_vi_phieu_nguoi_dung p WHERE p.ma_phieu_giam_gia=c.ma_phieu)
               OR EXISTS(SELECT 1 FROM pham_vi_phieu_nguoi_dung p WHERE p.ma_phieu_giam_gia=c.ma_phieu AND p.ma_nguoi_dung=n.ma_nguoi_dung))
             FOR UPDATE
            """).param(id).query().listOfRows().stream().findFirst();
        if (row.isEmpty()) { ketQua(id,"CANCELLED"); return; }
        var r=row.get();
        if (!ThuQuangCao_Service.emailHopLe((String)r.get("email"))) { ketQua(id,"CANCELLED"); return; }
        Map<String,Object> voucher;
        try { voucher=thu.voucher((Long)r.get("ma_phieu")); }
        catch (IllegalArgumentException invalid) { ketQua(id,"CANCELLED"); return; }
        boolean sending=false;
        try {
            var mail=new JavaMailSenderImpl();
            mail.setHost(setting("host")); mail.setPort(env.getProperty("app.promo.port",Integer.class,587));
            var props=mail.getJavaMailProperties();
            for (String timeout:new String[]{"timeout","connectiontimeout","writetimeout"}) props.put("mail.smtp."+timeout,"5000");
            boolean auth=!local() || env.getProperty("app.promo.qa-auth",Boolean.class,false);
            if (auth) props.put("mail.smtp.auth","true");
            if (!local()) {
                props.put("mail.smtp.auth","true"); props.put("mail.smtp.starttls.enable","true");
                props.put("mail.smtp.starttls.required","true"); props.put("mail.smtp.ssl.checkserveridentity","true");
            }
            var noiDung=noiDung(r.get("tieu_de").toString(),r.get("noi_dung").toString(),(String)r.get("duong_dan"),
                voucher,r.get("hieu_luc_tu"),r.get("hieu_luc_den"),setting("public-url")+"/promo/unsubscribe#"+lan.token());
            var message=mail.createMimeMessage();
            var helper=new MimeMessageHelper(message,true,"UTF-8");
            helper.setFrom(FROM); helper.setTo((String)r.get("email")); helper.setSubject(noiDung.subject());
            helper.setText(noiDung.text(),noiDung.html());
            message.saveChanges();
            try (Transport smtp=mail.getSession().getTransport("smtp")) {
                smtp.connect(mail.getHost(),mail.getPort(),auth?FROM:null,auth?setting("password"):null);
                sending=true;
                smtp.sendMessage(message,new InternetAddress[]{new InternetAddress((String)r.get("email"))});
                ketQua(id,"ACCEPTED_BY_SMTP");
            }
        } catch (Exception failure) {
            String state;
            if (failure instanceof jakarta.mail.AuthenticationFailedException) state="FAILED";
            else if (!sending) state="RETRY_PENDING";
            else {
                String known=GuiThuTaiKhoan_Job.phanLoai(new RuntimeException(failure));
                state=known.equals("PENDING") ? "RETRY_PENDING" : known;
                if (failure instanceof org.eclipse.angus.mail.smtp.SMTPAddressFailedException rejected && rejected.getReturnCode()==550) {
                    jdbc.sql("INSERT IGNORE INTO chan_thu_quang_cao SELECT email_bam FROM thu_quang_cao WHERE ma=?").param(id).update();
                }
            }
            if (state.equals("RETRY_PENDING") && ((Number)r.get("lan_thu")).intValue()>=4) state="FAILED";
            ketQua(id,state);
        }
    }
    public record NoiDung(String subject,String text,String html) {}

    public NoiDung xemTruoc(com.beautyshop.repository.ThongBaoKhuyenMai_Repository.ChienDich cd,Map<String,Object> voucher) {
        return noiDung(cd.tieuDe(),cd.noiDung(),cd.duongDan(),voucher,cd.hieuLucTu(),cd.hieuLucDen(),
            setting("public-url")+"/account/notification-preferences");
    }
    private NoiDung noiDung(String tieuDe,String body,String dich,Map<String,Object> voucher,Object tu,Object den,String cancel) {
        String title=tieuDe.replaceAll("[\r\n]"," ");
        String code=voucher.isEmpty()?tu+" – "+den+" (giờ Việt Nam)":"Mã "+voucher.get("ma_ap_dung")+" · "
            +voucher.get("bat_dau_luc")+" – "+voucher.get("ket_thuc_luc");
        String link=setting("public-url")+ThongBaoKhuyenMai_Service.duongDan(dich.isBlank()?"/products":dich);
        String footer=local()?setting("sender-info"):String.join(" · ",setting("sender-name"),setting("sender-address"),setting("sender-contact"));
        String html="<div style='max-width:600px;background:#19191d;color:#faf7ef;padding:32px;font:16px/1.6 Georgia'>"
            +"<b style='color:#dfc699'>B E A U T Y S H O P</b><h1>"+esc(title)+"</h1><p>"+esc(body).replace("\n","<br>")+"</p><p>"+esc(code)
            +"</p><a style='color:#dfc699' href='"+esc(link)+"'>Xem ưu đãi</a><hr><p>"+esc(footer)
            +"</p><a style='color:#dfc699' href='"+esc(cancel)+"'>Hủy nhận quảng cáo</a></div>";
        return new NoiDung("[QC] "+title,String.join("\n",title,body,code,link,footer,"Hủy nhận: "+cancel),html);
    }
    private static String esc(String s) { return HtmlUtils.htmlEscape(s); }
    private void ketQua(long id,String state) {
        jdbc.sql("UPDATE thu_quang_cao SET trang_thai=?,thu_lai=TIMESTAMPADD(MINUTE,POW(2,lan_thu),TIMESTAMPADD(HOUR, 7, UTC_TIMESTAMP(6))) WHERE ma=? AND trang_thai='PROCESSING'")
            .params(state,id).update();
    }
}
