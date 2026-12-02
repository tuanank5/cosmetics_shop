package com.beautyshop.controller.admin;

import com.beautyshop.dto.NhapCatalog_Dto.BanNhap;
import com.beautyshop.dto.NhapCatalog_Dto.DongBaoCao;
import com.beautyshop.security.PhienNguoiDung;
import com.beautyshop.service.CatalogXlsx_Reader;
import com.beautyshop.service.NhapCatalog_Service;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.QuoteMode;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.WebUtils;

@Controller
@RequestMapping(AdminNhapCatalog_Controller.ROOT)
class AdminNhapCatalog_Controller {
    static final String ROOT = "/admin/catalog/products/import";
    private static final String VE_XEM_TRUOC = "redirect:" + ROOT + "#catalog-import-preview";
    private static final String SESSION_KEY = AdminNhapCatalog_Controller.class.getName() + ".preview";
    private static final MediaType XLSX = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    private static final MediaType CSV = new MediaType("text", "csv", StandardCharsets.UTF_8);
    private final CatalogXlsx_Reader xlsx;
    private final NhapCatalog_Service nhap;

    private record PhienNhap(BanNhap ban, List<DongBaoCao> loiXacNhan) {}

    AdminNhapCatalog_Controller(CatalogXlsx_Reader xlsx, NhapCatalog_Service nhap) {
        this.xlsx = xlsx;
        this.nhap = nhap;
    }

    @GetMapping
    String form(HttpSession session, @AuthenticationPrincipal PhienNguoiDung admin, Model model) {
        model.addAttribute("luaChon", nhap.luaChon());
        var phien = docPhien(session, admin);
        if (phien != null) {
            var ban = phien.ban();
            model.addAttribute("ban", ban);
            model.addAttribute("dongSanPham", ban.sanPham().stream()
                .collect(Collectors.toMap(dong -> dong.dong(), Function.identity())));
            model.addAttribute("baoCao", phien.loiXacNhan().isEmpty() ? ban.baoCao() : phien.loiXacNhan());
            model.addAttribute("daRollback", !phien.loiXacNhan().isEmpty());
        }
        return "admin/catalog/import";
    }

    @GetMapping("/template")
    ResponseEntity<Resource> tepMau() {
        var tep = new ClassPathResource("catalog-import/mau-nhap-san-pham.xlsx");
        return taiXuong("mau-nhap-san-pham.xlsx", XLSX).body(tep);
    }

    @PostMapping("/preview")
    String xemTruoc(@RequestParam("file") MultipartFile tep, HttpSession session, RedirectAttributes flash) {
        session.removeAttribute(SESSION_KEY);
        try {
            BanNhap ban = nhap.xemTruoc(xlsx.doc(tep));
            session.setAttribute(SESSION_KEY, new PhienNhap(ban, List.of()));
            return VE_XEM_TRUOC;
        } catch (IllegalArgumentException exception) {
            flash.addFlashAttribute("loiTapTin", exception.getMessage());
        }
        return "redirect:" + ROOT;
    }

    @PostMapping("/confirm")
    String xacNhan(@RequestParam UUID id, HttpSession session, @AuthenticationPrincipal PhienNguoiDung admin,
                   RedirectAttributes flash) {
        if (nhap.ketQua(id).isPresent()) return "redirect:" + ROOT + "/results/" + id;
        var phien = docPhien(session, admin);
        if (phien == null || !phien.ban().id().equals(id) || !phien.ban().hopLe()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bản xem trước đã hết hạn hoặc không hợp lệ.");
        }
        try {
            var ketQua = nhap.xacNhan(phien.ban());
            boPhien(session, phien, null);
            if (ketQua.cuaMinh()) return "redirect:" + ROOT + "/results/" + ketQua.id();
            flash.addFlashAttribute("loiTapTin", "Tệp này đã được nhập. Không tạo thêm bản ghi.");
        } catch (NhapCatalog_Service.LoiNhap exception) {
            var baoCao = phien.ban().baoCao().stream()
                .map(dong -> exception.taiDong(dong) ? dong.ketQua("Lỗi", exception.getMessage(), dong.sau())
                    : dong.ketQua("Đã hủy", "Lô nhập đã rollback.", dong.sau())).toList();
            boPhien(session, phien, new PhienNhap(phien.ban(), baoCao));
            return VE_XEM_TRUOC;
        } catch (ConcurrencyFailureException exception) {
            flash.addFlashAttribute("loiTapTin", "Catalog đang được cập nhật. Lô nhập đã hủy, có thể xác nhận lại.");
        }
        return "redirect:" + ROOT;
    }

    @GetMapping("/reports/{id}")
    ResponseEntity<byte[]> baoCaoXemTruoc(@PathVariable UUID id, HttpSession session,
                                        @AuthenticationPrincipal PhienNguoiDung admin) {
        var phien = docPhien(session, admin);
        if (phien == null || !phien.ban().id().equals(id)) throw khongTimThay();
        return csv(phien.loiXacNhan().isEmpty() ? phien.ban().baoCao() : phien.loiXacNhan());
    }

    @GetMapping("/results/{id}")
    String ketQua(@PathVariable UUID id, Model model) {
        var ketQua = nhap.ketQua(id).orElseThrow(AdminNhapCatalog_Controller::khongTimThay);
        model.addAttribute("ketQua", ketQua);
        model.addAttribute("baoCao", ketQua.baoCao());
        return "admin/catalog/import-result";
    }

    @GetMapping("/results/{id}/report")
    ResponseEntity<byte[]> baoCaoKetQua(@PathVariable UUID id) {
        return csv(nhap.ketQua(id).orElseThrow(AdminNhapCatalog_Controller::khongTimThay).baoCao());
    }

    private PhienNhap docPhien(HttpSession session, PhienNguoiDung admin) {
        Object giaTri = session.getAttribute(SESSION_KEY);
        if (!(giaTri instanceof PhienNhap phien) || admin == null || phien.ban().admin() != admin.getMaNguoiDung()) return null;
        if (!phien.ban().hetHan().isAfter(java.time.Instant.now())) {
            boPhien(session, phien, null);
            return null;
        }
        return phien;
    }

    private void boPhien(HttpSession session, PhienNhap cu, PhienNhap moi) {
        synchronized (WebUtils.getSessionMutex(session)) {
            if (session.getAttribute(SESSION_KEY) == cu) session.setAttribute(SESSION_KEY, moi);
        }
    }

    private ResponseEntity<byte[]> csv(List<DongBaoCao> dong) {
        var output = new StringWriter();
        var format = CSVFormat.RFC4180.builder().setQuoteMode(QuoteMode.ALL)
            .setHeader("Sheet", "Dòng", "Mã trong tệp", "Trước", "Sau", "Trạng thái", "Thông báo hoặc mã hệ thống").get();
        try (var writer = new CSVPrinter(output, format)) {
            for (var item : dong) {
                writer.printRecord(item.sheet(), item.dong(), anToan(item.ref()), anToan(item.truoc()),
                    anToan(item.sau()), item.trangThai(), anToan(item.thongBao()));
            }
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
        return taiXuong("bao-cao-nhap-catalog.csv", CSV).body(("\uFEFF" + output).getBytes(StandardCharsets.UTF_8));
    }

    static String anToan(String giaTri) {
        if (giaTri == null || giaTri.isEmpty()) return "";
        int viTri = 0;
        while (viTri < giaTri.length() && (Character.isWhitespace(giaTri.charAt(viTri))
                || Character.isSpaceChar(giaTri.charAt(viTri)) || Character.isISOControl(giaTri.charAt(viTri))
                || giaTri.charAt(viTri) == '\uFEFF')) viTri++;
        boolean nguyHiem = viTri < giaTri.length() && "=+-@＝＋－＠".indexOf(giaTri.charAt(viTri)) >= 0;
        return nguyHiem || "\t\r\n".indexOf(giaTri.charAt(0)) >= 0 ? "'" + giaTri : giaTri;
    }

    private ResponseEntity.BodyBuilder taiXuong(String ten, MediaType loai) {
        return ResponseEntity.ok().contentType(loai).cacheControl(CacheControl.noStore())
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(ten).build().toString());
    }

    private static ResponseStatusException khongTimThay() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}
