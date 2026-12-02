package com.beautyshop.service;

import com.beautyshop.domain.catalog.NhomDanhMucSanPhamThuongHieu;
import com.beautyshop.dto.NhapCatalog_Dto.BanNhap;
import com.beautyshop.dto.NhapCatalog_Dto.BienTheNhap;
import com.beautyshop.dto.NhapCatalog_Dto.DongBaoCao;
import com.beautyshop.dto.NhapCatalog_Dto.KetQua;
import com.beautyshop.dto.NhapCatalog_Dto.SanPhamNhap;
import com.beautyshop.model.MucDanhMucSanPhamThuongHieu;
import com.beautyshop.model.BienTheSanPham;
import com.beautyshop.model.SanPham;
import com.beautyshop.repository.BienNhanNhapCatalog_Repository;
import com.beautyshop.repository.BienTheSanPham_Repository;
import com.beautyshop.repository.DanhMuc_Repository;
import com.beautyshop.repository.SanPham_Repository;
import com.beautyshop.repository.ThuongHieu_Repository;
import jakarta.persistence.EntityManager;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.text.NumberFormat;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.server.ResponseStatusException;

@Service
@PreAuthorize("hasRole('ADMIN')")
public class NhapCatalog_Service {
    private static final Duration HIEU_LUC = Duration.ofMinutes(15);
    private static final String PRODUCTS = "PRODUCTS";
    private static final String VARIANTS = "VARIANTS";
    private static final String HOP_LE = "Hợp lệ";
    private final DanhMuc_Repository danhMuc;
    private final ThuongHieu_Repository thuongHieu;
    private final SanPham_Repository sanPham;
    private final BienTheSanPham_Repository bienThe;
    private final DanhMucSanPhamThuongHieu_Service catalog;
    private final BienTheSanPham_Service sku;
    private final BienNhanNhapCatalog_Repository bienNhan;
    private final Validator validator;
    private final EntityManager entityManager;
    private final SuKienQuanTri_Service audit;

    public NhapCatalog_Service(DanhMuc_Repository danhMuc, ThuongHieu_Repository thuongHieu,
            SanPham_Repository sanPham, BienTheSanPham_Repository bienThe, DanhMucSanPhamThuongHieu_Service catalog,
            BienTheSanPham_Service sku, BienNhanNhapCatalog_Repository bienNhan, Validator validator,
            EntityManager entityManager, SuKienQuanTri_Service audit) {
        this.danhMuc = danhMuc;
        this.thuongHieu = thuongHieu;
        this.sanPham = sanPham;
        this.bienThe = bienThe;
        this.catalog = catalog;
        this.sku = sku;
        this.bienNhan = bienNhan;
        this.validator = validator;
        this.entityManager = entityManager;
        this.audit = audit;
    }

    public record LuaChon(long id, String ten) {}
    public record LuaChonCatalog(List<LuaChon> danhMuc, List<LuaChon> thuongHieu) {}
    public record XacNhan(UUID id, boolean cuaMinh) {}

    @Transactional(readOnly = true)
    public LuaChonCatalog luaChon() {
        return new LuaChonCatalog(luaChon(danhMuc.findAllByDangHoatDongTrueOrderByTenDanhMucAsc()),
            luaChon(thuongHieu.findAllByDangHoatDongTrueOrderByTenThuongHieuAsc()));
    }

    private List<LuaChon> luaChon(List<? extends MucDanhMucSanPhamThuongHieu> muc) {
        return muc.stream().map(m -> new LuaChon(m.getMa(), m.getTen())).toList();
    }

    @Transactional(readOnly = true)
    public BanNhap xemTruoc(CatalogXlsx_Reader.DuLieu duLieu) {
        long admin = SuKienQuanTri_Service.phienAdmin().getMaNguoiDung();
        var id = UUID.randomUUID();
        var hetHan = Instant.now().plus(HIEU_LUC);
        var daLuu = bienNhan.theoBam(duLieu.bam());
        if (daLuu.isPresent()) {
            var cu = daLuu.get();
            boolean cuaMinh = cu.admin() == admin;
            return new BanNhap(id, admin, hetHan, duLieu.bam(), duLieu.sanPham(), duLieu.bienThe(),
                cuaMinh ? bienNhan.ketQua(cu).baoCao() : List.of(), true, cuaMinh ? cu.id() : null);
        }
        return new BanNhap(id, admin, hetHan, duLieu.bam(), duLieu.sanPham(), duLieu.bienThe(),
            kiemTra(duLieu), false, null);
    }

    private List<DongBaoCao> kiemTra(CatalogXlsx_Reader.DuLieu duLieu) {
        var luaChon = luaChon();
        Set<Long> danhMucHopLe = luaChon.danhMuc().stream().map(LuaChon::id).collect(Collectors.toSet());
        Set<Long> thuongHieuHopLe = luaChon.thuongHieu().stream().map(LuaChon::id).collect(Collectors.toSet());
        var refsSp = dem(duLieu.sanPham(), SanPhamNhap::ref);
        var refsBt = dem(duLieu.bienThe(), BienTheNhap::ref);
        var slugs = dem(duLieu.sanPham(), SanPhamNhap::slug);
        Map<String, SanPham_Repository.MucDaCo> duongDanDaCo = slugs.isEmpty() ? Map.of()
            : sanPham.timDuongDanDaCo(slugs.keySet()).stream().collect(Collectors.toMap(
                SanPham_Repository.MucDaCo::getSlug, Function.identity()));
        Map<Integer, DongBaoCao> sanPhamTheoDong = new HashMap<>();
        Set<String> spHopLe = new HashSet<>();
        List<DongBaoCao> baoCao = new ArrayList<>(duLieu.loi());
        for (var sp : duLieu.sanPham()) {
            var loi = loiForm(sp.form());
            if (refsSp.get(sp.ref()) > 1) loi.add("product_ref bị trùng.");
            if (slugs.get(sp.slug()) > 1) loi.add("Slug bị trùng trong tệp.");
            var daCo = duongDanDaCo.get(sp.slug());
            if (daCo != null) loi.add("Slug đã tồn tại trong catalog.");
            if (!danhMucHopLe.contains(sp.danhMuc())) loi.add("Danh mục không tồn tại hoặc đã ngừng hoạt động.");
            if (!thuongHieuHopLe.contains(sp.thuongHieu())) loi.add("Thương hiệu không tồn tại hoặc đã ngừng hoạt động.");
            if (loi.isEmpty()) spHopLe.add(sp.ref());
            String sau = sp.ten() + " · " + sp.slug() + " · Danh mục " + sp.danhMuc()
                + " · Thương hiệu " + sp.thuongHieu() + " · " + hoatDong(sp.hoatDong());
            String truoc = daCo == null ? "Chưa có" : "Đã tồn tại · " + daCo.getTen() + " · " + daCo.getMa();
            sanPhamTheoDong.put(sp.dong(), dong(PRODUCTS, sp.dong(), sp.ref(), truoc, sau, loi));
        }
        var spCoSku = new HashSet<String>();
        var vietNam = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"));
        for (var bt : duLieu.bienThe()) {
            var loi = loiForm(bt.form());
            if (refsBt.get(bt.ref()) > 1) loi.add("variant_ref bị trùng.");
            if (!spHopLe.contains(bt.refSanPham())) loi.add("product_ref không trỏ tới dòng sản phẩm hợp lệ.");
            if (loi.isEmpty()) spCoSku.add(bt.refSanPham());
            String sau = bt.ten() + " · " + vietNam.format(bt.gia()) + " ₫ · Tồn " + bt.ton()
                + " · " + hoatDong(bt.hoatDong());
            baoCao.add(dong(VARIANTS, bt.dong(), bt.ref(), "Chưa có", sau, loi));
        }
        for (var sp : duLieu.sanPham()) {
            var trangThai = sanPhamTheoDong.get(sp.dong());
            if (HOP_LE.equals(trangThai.trangThai()) && !spCoSku.contains(sp.ref())) {
                trangThai = trangThai.ketQua("Lỗi", "Sản phẩm cần ít nhất một biến thể hợp lệ.", trangThai.sau());
            }
            baoCao.add(trangThai);
        }
        if (duLieu.sanPham().isEmpty() && baoCao.stream().noneMatch(d -> PRODUCTS.equals(d.sheet()))) {
            baoCao.add(dong(PRODUCTS, 2, "", "—", "—", List.of("Sheet PRODUCTS chưa có dữ liệu.")));
        }
        return baoCao.stream().sorted(Comparator.comparing(DongBaoCao::sheet).thenComparingInt(DongBaoCao::dong)).toList();
    }

    private <T> Map<String, Long> dem(List<T> rows, Function<T, String> key) {
        return rows.stream().collect(Collectors.groupingBy(key, Collectors.counting()));
    }

    private List<String> loiForm(Object form) {
        return validator.validate(form).stream().sorted(Comparator.comparing(v -> v.getPropertyPath().toString()))
            .map(ConstraintViolation::getMessage).collect(Collectors.toCollection(ArrayList::new));
    }

    private DongBaoCao dong(String sheet, int dong, String ref, String truoc, String sau, List<String> loi) {
        return new DongBaoCao(sheet, dong, ref, truoc, sau, loi.isEmpty() ? HOP_LE : "Lỗi", String.join(" ", loi));
    }

    private String hoatDong(boolean hoatDong) {
        return hoatDong ? "Hoạt động" : "Ngừng hoạt động";
    }

    @Transactional(readOnly = true)
    public Optional<KetQua> ketQua(UUID id) {
        return bienNhan.cuaAdmin(id, SuKienQuanTri_Service.phienAdmin().getMaNguoiDung());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public XacNhan xacNhan(BanNhap ban) {
        long admin = SuKienQuanTri_Service.phienAdmin().getMaNguoiDung();
        if (ban.admin() != admin || !ban.hopLe() || !ban.hetHan().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bản xem trước đã hết hạn hoặc không hợp lệ.");
        }
        long ma;
        try {
            ma = bienNhan.datCho(ban.id(), ban.bam(), admin);
        } catch (DuplicateKeyException exception) {
            var cu = bienNhan.theoBam(ban.bam()).orElseThrow(() -> exception);
            return new XacNhan(cu.id(), cu.admin() == admin);
        }
        var suKien = audit.batDau(SuKienQuanTri_Service.HanhDong.CATALOG_CREATE, "IMPORT_CATALOG", null, ban.id());
        khoaDanhMucThuongHieu(ban.sanPham());
        var nhom = ban.bienThe().stream().collect(Collectors.groupingBy(BienTheNhap::refSanPham));
        Map<Integer, String> maSanPham = new HashMap<>();
        Map<Integer, String> maSku = new HashMap<>();
        for (var sp : ban.sanPham()) {
            var sanPhamMoi = taoSanPham(sp);
            var cacSku = nhom.get(sp.ref());
            for (var bt : cacSku) taoSku(sanPhamMoi.getMa(), bt);
            var daTao = bienThe.findAllBySanPhamMaSanPhamOrderBySkuAsc(sanPhamMoi.getMa()).stream()
                .sorted(Comparator.comparing(BienTheSanPham::getMaBienThe)).toList();
            if (daTao.size() != cacSku.size()) throw new IllegalStateException("Không thể đối chiếu SKU của lô nhập.");
            maSanPham.put(sp.dong(), sanPhamMoi.getMaHienThi());
            for (int i = 0; i < cacSku.size(); i++) maSku.put(cacSku.get(i).dong(), daTao.get(i).getSku());
        }
        var daTao = ban.baoCao().stream().map(d -> {
            String code = PRODUCTS.equals(d.sheet()) ? maSanPham.get(d.dong()) : maSku.get(d.dong());
            return d.ketQua("Đã tạo", code, d.sau());
        }).toList();
        bienNhan.hoanTat(ma, new KetQua(ban.id(), admin, maSanPham.size(), maSku.size(), daTao));
        audit.thanhCong(suKien, ma, null, maSanPham.size());
        // Flyway V27 catalog triggers queue index jobs inside these same writes.
        return new XacNhan(ban.id(), true);
    }

    private void khoaDanhMucThuongHieu(List<SanPhamNhap> sp) {
        var thuongHieuHoatDong = sp.stream().map(SanPhamNhap::thuongHieu).distinct().sorted()
            .filter(id -> thuongHieu.docCoKhoa(id).filter(MucDanhMucSanPhamThuongHieu::isDangHoatDong).isPresent())
            .collect(Collectors.toSet());
        var danhMucHoatDong = sp.stream().map(SanPhamNhap::danhMuc).distinct().sorted()
            .filter(id -> danhMuc.docCoKhoa(id).filter(MucDanhMucSanPhamThuongHieu::isDangHoatDong).isPresent())
            .collect(Collectors.toSet());
        for (var dong : sp) {
            if (!thuongHieuHoatDong.contains(dong.thuongHieu()) || !danhMucHoatDong.contains(dong.danhMuc())) {
                throw new LoiNhap(PRODUCTS, dong.dong(), "Danh mục hoặc thương hiệu đã thay đổi sau khi xem trước.");
            }
        }
    }

    private SanPham taoSanPham(SanPhamNhap sp) {
        if (sanPham.findByDuongDan(sp.slug()).isPresent()) {
            throw new LoiNhap(PRODUCTS, sp.dong(), "Slug đã có trong catalog. Lô nhập đã hủy.");
        }
        var form = sp.form();
        var errors = new BeanPropertyBindingResult(form, "form");
        try {
            catalog.save(NhomDanhMucSanPhamThuongHieu.SAN_PHAM, null, form, errors);
        } catch (DataIntegrityViolationException exception) {
            throw new LoiNhap(PRODUCTS, sp.dong(), "Sản phẩm xung đột với dữ liệu hiện tại. Lô nhập đã hủy.");
        }
        if (errors.hasErrors()) throw new LoiNhap(PRODUCTS, sp.dong(), "Dữ liệu sản phẩm không còn hợp lệ.");
        var sanPhamMoi = sanPham.findByDuongDan(sp.slug()).orElseThrow();
        entityManager.refresh(sanPhamMoi); // The product code is assigned by the existing database trigger.
        return sanPhamMoi;
    }

    private void taoSku(long maSanPham, BienTheNhap bt) {
        var form = bt.form();
        var errors = new BeanPropertyBindingResult(form, "form");
        try {
            sku.luu(maSanPham, null, form, errors);
        } catch (DataIntegrityViolationException exception) {
            throw new LoiNhap(VARIANTS, bt.dong(), "Biến thể xung đột với dữ liệu hiện tại. Lô nhập đã hủy.");
        }
        if (errors.hasErrors()) throw new LoiNhap(VARIANTS, bt.dong(), "Không thể tạo biến thể theo quy tắc catalog.");
    }

    public static class LoiNhap extends RuntimeException {
        private final String sheet;
        private final int dong;

        public LoiNhap(String sheet, int dong, String thongBao) {
            super(thongBao);
            this.sheet = sheet;
            this.dong = dong;
        }

        public boolean taiDong(DongBaoCao baoCao) {
            return sheet.equals(baoCao.sheet()) && dong == baoCao.dong();
        }
    }
}
