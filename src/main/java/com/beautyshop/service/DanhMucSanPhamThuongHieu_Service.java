package com.beautyshop.service;

import org.springframework.security.access.prepost.PreAuthorize;
import com.beautyshop.domain.catalog.NhomDanhMucSanPhamThuongHieu;
import com.beautyshop.dto.DanhMucSanPhamThuongHieu_Form;
import com.beautyshop.dto.MucCatalogAdmin;
import com.beautyshop.model.ThuongHieu;
import com.beautyshop.model.MucDanhMucSanPhamThuongHieu;
import com.beautyshop.model.DanhMuc;
import com.beautyshop.model.SanPham;
import com.beautyshop.repository.ThuongHieu_Repository;
import com.beautyshop.repository.DanhMucSanPhamThuongHieu_Repository;
import com.beautyshop.repository.DanhMuc_Repository;
import com.beautyshop.repository.DonHangCatalog_Repository.PhamVi;
import com.beautyshop.repository.SanPham_Repository;

import java.io.UncheckedIOException;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.beautyshop.dto.BoLocDanhSachAdmin;
import com.beautyshop.dto.PhanTrang;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.validation.Errors;
import org.springframework.web.server.ResponseStatusException;

@Service
@PreAuthorize("hasRole('ADMIN')")
public class DanhMucSanPhamThuongHieu_Service {
    private final SuKienQuanTri_Service audit;
    private final DanhMuc_Repository danhMucRepository;
    private final ThuongHieu_Repository thuongHieuRepository;
    private final SanPham_Repository sanPhamRepository;
    private final NgungHoatDongCatalog_Service ngungHoatDong;
    private final AnhBienTheSanPham_Service anhService;

    DanhMucSanPhamThuongHieu_Service(DanhMuc_Repository danhMucRepository, ThuongHieu_Repository thuongHieuRepository,
                                    SanPham_Repository sanPhamRepository, NgungHoatDongCatalog_Service ngungHoatDong,
                                    SuKienQuanTri_Service audit, AnhBienTheSanPham_Service anhService) {
        this.audit = audit;
        this.danhMucRepository = danhMucRepository;
        this.thuongHieuRepository = thuongHieuRepository;
        this.sanPhamRepository = sanPhamRepository;
        this.ngungHoatDong = ngungHoatDong;
        this.anhService = anhService;
    }

    @Transactional(readOnly = true)
    public List<MucCatalogAdmin> list(NhomDanhMucSanPhamThuongHieu nhom) {
        return switch (nhom) {
            case DANH_MUC -> danhMucRepository.docDanhSachAdmin();
            case THUONG_HIEU -> thuongHieuRepository.docDanhSachAdmin();
            case SAN_PHAM -> sanPhamRepository.danhSachAdmin("", null, null, null, Pageable.unpaged()).getContent();
        };
    }

    @Transactional(readOnly = true)
    public Page<MucCatalogAdmin> docTrang(NhomDanhMucSanPhamThuongHieu nhom, BoLocDanhSachAdmin loc, Pageable pageable) {
        String mau = loc.mauTim();
        return PhanTrang.doc(pageable, trang -> switch (nhom) {
            case DANH_MUC -> danhMucRepository.docTrangAdmin(mau, loc.active(), trang);
            case THUONG_HIEU -> thuongHieuRepository.docTrangAdmin(mau, loc.active(), trang);
            case SAN_PHAM -> sanPhamRepository.danhSachAdmin(mau, loc.active(), loc.category(), loc.brand(), trang);
        });
    }

    @Transactional(readOnly = true)
    public DanhMucSanPhamThuongHieu_Form edit(NhomDanhMucSanPhamThuongHieu nhom, long ma) {
        return DanhMucSanPhamThuongHieu_Form.from(find(repository(nhom), ma));
    }

    @Transactional(readOnly = true)
    public Map<Long, Long> demDonDangXuLy(NhomDanhMucSanPhamThuongHieu nhom) {
        return ngungHoatDong.dem(PhamVi.tu(nhom));
    }

    @Transactional(readOnly = true)
    public long demDonDangXuLy(NhomDanhMucSanPhamThuongHieu nhom, long ma) {
        return ngungHoatDong.dem(PhamVi.tu(nhom), ma);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void save(NhomDanhMucSanPhamThuongHieu nhom, Long ma, DanhMucSanPhamThuongHieu_Form form, Errors errors) {
        switch (nhom) {
            case DANH_MUC -> luuDanhMucHoacThuongHieu(nhom, danhMucRepository, ma, new DanhMuc(), form, errors);
            case THUONG_HIEU -> luuDanhMucHoacThuongHieu(nhom, thuongHieuRepository, ma, new ThuongHieu(), form, errors);
            case SAN_PHAM -> luuSanPham(ma, form, errors);
        }
    }

    private <T extends MucDanhMucSanPhamThuongHieu> void luuDanhMucHoacThuongHieu(
            NhomDanhMucSanPhamThuongHieu nhom, DanhMucSanPhamThuongHieu_Repository<T> repository, Long ma,
            T mucMoi, DanhMucSanPhamThuongHieu_Form form, Errors errors) {
        if (form.getName().strip().length() > 160) {
            errors.rejectValue("name", "catalog.name.length", "Tên tối đa 160 ký tự.");
            return;
        }
        T muc = ma == null ? mucMoi : khoa(repository, ma);
        if (ma != null && cungThongTin(muc, form)) return;
        var suKien = audit.batDau(ma == null ? SuKienQuanTri_Service.HanhDong.CATALOG_CREATE :
            SuKienQuanTri_Service.HanhDong.CATALOG_UPDATE, nhom.name(), ma);
        Boolean truoc = ma == null ? null : muc.isDangHoatDong();
        kiemTraTrangThai(nhom, muc, form.isActive());
        muc.update(form);
        repository.saveAndFlush(muc);
        audit.thanhCong(suKien, muc.getMa(), truoc, form.isActive());
    }

    private void luuSanPham(Long ma, DanhMucSanPhamThuongHieu_Form form, Errors errors) {
        SanPham sanPham = ma == null ? new SanPham() : khoa(sanPhamRepository, ma);
        ThuongHieu thuongHieu = select(thuongHieuRepository, form.getBrandId(), "brandId", errors);
        DanhMuc danhMuc = select(danhMucRepository, form.getCategoryId(), "categoryId", errors);
        if (errors.hasErrors()) {
            return;
        }
        var tapTin = form.getHinhAnh();
        boolean coAnhMoi = tapTin != null && (!tapTin.isEmpty() || StringUtils.hasText(tapTin.getOriginalFilename()));
        if (coAnhMoi && form.isXoaHinhAnh()) {
            errors.rejectValue("hinhAnh", "catalog.image.action", "Chọn thay ảnh hoặc xóa ảnh hiện có.");
            return;
        }
        String anhCu = sanPham.getUrlAnhDaiDien();
        boolean doiAnh = coAnhMoi || (form.isXoaHinhAnh() && anhCu != null);
        if (ma != null && cungThongTin(sanPham, form)
                && !doiAnh
                && danhMuc.getMa().equals(sanPham.getDanhMuc().getMa())
                && thuongHieu.getMa().equals(sanPham.getThuongHieu().getMa())
                && Objects.equals(sanPham.getMoTa(), form.getDescription())
                && Objects.equals(sanPham.getThanhPhan(), form.getIngredients())
                && Objects.equals(sanPham.getHuongDanSuDung(), form.getUsageGuide())
                && Objects.equals(sanPham.getLoaiDaPhuHop(), form.getSkinTypeTags())) return;
        var suKien = audit.batDau(ma == null ? SuKienQuanTri_Service.HanhDong.CATALOG_CREATE :
            SuKienQuanTri_Service.HanhDong.CATALOG_UPDATE, NhomDanhMucSanPhamThuongHieu.SAN_PHAM.name(), ma);
        Boolean truoc = ma == null ? null : sanPham.isDangHoatDong();
        kiemTraTrangThai(NhomDanhMucSanPhamThuongHieu.SAN_PHAM, sanPham, form.isActive());
        if (ma != null && sanPham.isDangHoatDong()
                && ((!danhMuc.isDangHoatDong() && !danhMuc.getMa().equals(sanPham.getDanhMuc().getMaDanhMuc()))
                || (!thuongHieu.isDangHoatDong() && !thuongHieu.getMa().equals(sanPham.getThuongHieu().getMaThuongHieu())))) {
            ngungHoatDong.kiemTra(PhamVi.SAN_PHAM, ma);
        }
        if (doiAnh) {
            try {
                String anhMoi = coAnhMoi ? anhService.luu(tapTin) : null;
                anhService.theoDoiThayAnh(anhCu, anhMoi);
                sanPham.doiAnhDaiDien(anhMoi);
            } catch (IllegalArgumentException exception) {
                errors.rejectValue("hinhAnh", "catalog.image", exception.getMessage());
                return;
            } catch (UncheckedIOException exception) {
                errors.rejectValue("hinhAnh", "catalog.image.storage", "Hiện không thể lưu ảnh. Vui lòng thử lại.");
                return;
            }
        }
        sanPham.update(form, danhMuc, thuongHieu);
        sanPhamRepository.saveAndFlush(sanPham);
        audit.thanhCong(suKien, sanPham.getMa(), truoc, form.isActive());
    }

    private <T extends MucDanhMucSanPhamThuongHieu> T select(
            DanhMucSanPhamThuongHieu_Repository<T> repository, Long ma, String field, Errors errors) {
        T muc = ma == null ? null : repository.docCoKhoa(ma).orElse(null);
        if (muc == null) {
            errors.rejectValue(field, "catalog.selection", "Vui lòng chọn một mục hợp lệ.");
        }
        return muc;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void datTrangThai(NhomDanhMucSanPhamThuongHieu nhom, long ma, boolean hoatDong) {
        var muc = khoa(repository(nhom), ma);
        boolean truoc = muc.isDangHoatDong();
        var suKien = audit.batDau(SuKienQuanTri_Service.HanhDong.CATALOG_ACTIVE, nhom.name(), ma);
        kiemTraTrangThai(nhom, muc, hoatDong);
        muc.datTrangThai(hoatDong);
        if (truoc != hoatDong) audit.thanhCong(suKien, ma, truoc, hoatDong);
    }

    private boolean cungThongTin(MucDanhMucSanPhamThuongHieu muc, DanhMucSanPhamThuongHieu_Form form) {
        return muc.isDangHoatDong() == form.isActive() && muc.getTen().equals(form.getName().strip())
            && muc.getDuongDan().equals(form.getSlug());
    }

    private void kiemTraTrangThai(NhomDanhMucSanPhamThuongHieu nhom, MucDanhMucSanPhamThuongHieu muc, boolean hoatDong) {
        if (muc.isDangHoatDong() && !hoatDong) ngungHoatDong.kiemTra(PhamVi.tu(nhom), muc.getMa());
    }

    private <T extends MucDanhMucSanPhamThuongHieu> T khoa(DanhMucSanPhamThuongHieu_Repository<T> repository, long ma) {
        return repository.khoa(ma).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private DanhMucSanPhamThuongHieu_Repository<? extends MucDanhMucSanPhamThuongHieu> repository(NhomDanhMucSanPhamThuongHieu nhom) {
        return switch (nhom) {
            case DANH_MUC -> danhMucRepository;
            case THUONG_HIEU -> thuongHieuRepository;
            case SAN_PHAM -> sanPhamRepository;
        };
    }

    private <T extends MucDanhMucSanPhamThuongHieu> T find(DanhMucSanPhamThuongHieu_Repository<T> repository, long ma) {
        return repository.findById(ma)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
