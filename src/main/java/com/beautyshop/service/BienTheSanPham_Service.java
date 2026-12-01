package com.beautyshop.service;

import org.springframework.security.access.prepost.PreAuthorize;
import com.beautyshop.dto.BienTheSanPham_Form;
import com.beautyshop.model.BienTheSanPham;
import com.beautyshop.model.SanPham;
import com.beautyshop.repository.BienTheSanPham_Repository;
import com.beautyshop.repository.DonHangCatalog_Repository.PhamVi;
import com.beautyshop.repository.SanPham_Repository;
import java.io.UncheckedIOException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.beautyshop.dto.PhanTrang;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.validation.Errors;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class BienTheSanPham_Service {
    private static final Pattern MA_SAN_PHAM = Pattern.compile("SP[0-9]{8}-[0-9]{5,}");
    private final SuKienQuanTri_Service audit;
    private final BienTheSanPham_Repository bienTheRepository;
    private final SanPham_Repository sanPhamRepository;
    private final AnhBienTheSanPham_Service anhService;
    private final NgungHoatDongCatalog_Service ngungHoatDong;

    public BienTheSanPham_Service(BienTheSanPham_Repository bienTheRepository,
            SanPham_Repository sanPhamRepository, AnhBienTheSanPham_Service anhService,
            NgungHoatDongCatalog_Service ngungHoatDong, SuKienQuanTri_Service audit) {
        this.audit = audit;
        this.bienTheRepository = bienTheRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.anhService = anhService;
        this.ngungHoatDong = ngungHoatDong;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public SanPham sanPham(long maSanPham) {
        return sanPhamRepository.findById(maSanPham).orElseThrow(() -> khongTimThay());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public List<BienTheSanPham> danhSach(long maSanPham) {
        return bienTheRepository.findAllBySanPhamMaSanPhamOrderBySkuAsc(maSanPham);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Page<BienTheSanPham> danhSach(long maSanPham, Pageable pageable) {
        return PhanTrang.doc(pageable, trang -> bienTheRepository.findAllBySanPhamMaSanPhamOrderBySkuAsc(maSanPham, trang));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public BienTheSanPham chiTiet(long maSanPham, long maBienThe) {
        return bienTheRepository.findByMaBienTheAndSanPhamMaSanPham(maBienThe, maSanPham)
            .orElseThrow(() -> khongTimThay());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Map<Long, Long> demDonDangXuLy(long maSanPham) {
        return ngungHoatDong.demTheoBienThe(maSanPham);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public long demDonCuaBienThe(long maBienThe) {
        return ngungHoatDong.dem(PhamVi.BIEN_THE, maBienThe);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public void luu(long maSanPham, Long maBienThe, BienTheSanPham_Form form, Errors errors) {
        boolean taoMoi = maBienThe == null;
        // Tạo mới khóa hàng sản phẩm. Sửa vẫn khóa biến thể theo đúng sản phẩm trong URL.
        var sanPham = taoMoi ? sanPhamRepository.khoa(maSanPham).orElseThrow(() -> khongTimThay()) : null;
        if (taoMoi && (sanPham.getMaHienThi() == null || !MA_SAN_PHAM.matcher(sanPham.getMaHienThi()).matches())) {
            errors.reject("sku.parent.code", "Sản phẩm chưa có mã nghiệp vụ hợp lệ. Hãy liên hệ quản trị hệ thống để kiểm tra dữ liệu.");
            return;
        }
        BienTheSanPham bienThe = taoMoi ? null : khoa(maSanPham, maBienThe);
        Boolean activeCu = taoMoi ? null : bienThe.isDangHoatDong();
        int tonCu = taoMoi ? 0 : bienThe.getSoLuongTrongKho();
        var suKien = !taoMoi && tonCu != form.getSoLuongTrongKho()
            ? audit.batDau(SuKienQuanTri_Service.HanhDong.SKU_STOCK, "SKU", maBienThe) : null;
        String ten = form.getTenBienThe().strip();
        String maLo = form.getMaLoMinhHoa();
        maLo = maLo == null || maLo.isBlank() ? null : maLo.strip();
        boolean coAnhMoi = form.getHinhAnh() != null && !form.getHinhAnh().isEmpty();
        boolean doiCatalog = taoMoi || activeCu != form.isDangHoatDong()
            || !ten.equals(bienThe.getTenBienThe())
            || form.getGiaBan().compareTo(bienThe.getGiaBan()) != 0
            || !java.util.Objects.equals(maLo,bienThe.getMaLoMinhHoa())
            || !java.util.Objects.equals(form.getHanSuDungMinhHoa(),bienThe.getHanSuDungMinhHoa())
            || coAnhMoi || (form.isXoaHinhAnh() && bienThe.getUrlHinhAnh() != null);
        var catalog = !doiCatalog ? null :
            audit.batDau(maBienThe == null ? SuKienQuanTri_Service.HanhDong.CATALOG_CREATE
                : SuKienQuanTri_Service.HanhDong.CATALOG_UPDATE, "SKU", maBienThe,
                suKien == null ? java.util.UUID.randomUUID() : suKien.correlation());
        if (!taoMoi && bienThe.isDangHoatDong() && !form.isDangHoatDong()) {
            ngungHoatDong.kiemTra(PhamVi.BIEN_THE, maBienThe);
        }
        if (!taoMoi && form.getSoLuongTrongKho() < bienThe.getSoLuongTamGiu()) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            errors.rejectValue("soLuongTrongKho", "sku.inventory", "Số lượng trong kho phải đủ cho số hàng đang giữ cho đơn hàng.");
            return;
        }

        if (form.isXoaHinhAnh() && coAnhMoi) {
            errors.rejectValue("hinhAnh", "sku.image.action", "Chọn thay ảnh hoặc xóa ảnh hiện có.");
            return;
        }
        String urlMoi = null;
        if (coAnhMoi) {
            try {
                urlMoi = anhService.luu(form.getHinhAnh());
            } catch (IllegalArgumentException exception) {
                errors.rejectValue("hinhAnh", "sku.image", exception.getMessage());
                return;
            } catch (UncheckedIOException exception) {
                errors.rejectValue("hinhAnh", "sku.image.storage", "Hiện không thể lưu ảnh. Vui lòng thử lại.");
                return;
            }
        }

        boolean doiAnh = coAnhMoi || form.isXoaHinhAnh();
        if (doiAnh) {
            anhService.theoDoiThayAnh(taoMoi ? null : bienThe.getUrlHinhAnh(), urlMoi);
        }
        if (taoMoi) {
            bienThe = new BienTheSanPham(sanPham, capSku(sanPham));
        }
        if (doiAnh) {
            bienThe.doiAnh(urlMoi);
        }
        bienThe.capNhat(ten, form.getGiaBan(),
            form.getSoLuongTrongKho(), maLo,
            form.getHanSuDungMinhHoa(), form.isDangHoatDong());
        bienTheRepository.saveAndFlush(bienThe);
        if (catalog != null) audit.thanhCong(catalog, bienThe.getMaBienThe(), activeCu, bienThe.isDangHoatDong());
        if (suKien != null) audit.thanhCong(suKien, maBienThe, tonCu, bienThe.getSoLuongTrongKho());
    }

    private String capSku(SanPham sanPham) {
        String sku;
        do {
            sku = String.format(Locale.ROOT, "%s-BT%03d", sanPham.getMaHienThi(), sanPham.capSoThuTuBienThe());
        } while (bienTheRepository.existsBySku(sku));
        return sku;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public void ngungHoatDong(long maSanPham, long maBienThe) {
        datTrangThai(maSanPham, maBienThe, false);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    @PreAuthorize("hasRole('ADMIN')")
    public void datTrangThai(long maSanPham, long maBienThe, boolean hoatDong) {
        var bienThe = khoa(maSanPham, maBienThe);
        boolean truoc = bienThe.isDangHoatDong();
        if (truoc == hoatDong) return;
        var event = audit.batDau(SuKienQuanTri_Service.HanhDong.CATALOG_ACTIVE, "SKU", maBienThe);
        if (truoc && !hoatDong) ngungHoatDong.kiemTra(PhamVi.BIEN_THE, maBienThe);
        bienThe.datTrangThai(hoatDong);
        audit.thanhCong(event, maBienThe, truoc, hoatDong);
    }

    private BienTheSanPham khoa(long maSanPham, long maBienThe) {
        return bienTheRepository.khoaTrongSanPham(maSanPham, maBienThe)
            .orElseThrow(() -> khongTimThay());
    }

    private ResponseStatusException khongTimThay() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

}
