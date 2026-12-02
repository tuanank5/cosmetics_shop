package com.beautyshop.dto;

import com.beautyshop.model.MucDanhMucSanPhamThuongHieu;
import com.beautyshop.model.SanPham;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public class DanhMucSanPhamThuongHieu_Form {
    private String ten;

    private String duongDan;

    private boolean dangHoatDong = true;

    private Long maDanhMuc;

    private Long maThuongHieu;

    private String moTa;

    private String thanhPhan;

    private String huongDanSuDung;

    private String loaiDaPhuHop;
    private MultipartFile hinhAnh;
    private boolean xoaHinhAnh;
    private String anhHienTai;
    private List<AnhSanPham_Dto> anhSanPham = List.of();
    private String galleryRevision;
    private Integer galleryPrimary;
    private List<OAnh> gallerySlots = new ArrayList<>(List.of(new OAnh(), new OAnh(), new OAnh()));

    public static DanhMucSanPhamThuongHieu_Form from(MucDanhMucSanPhamThuongHieu muc) {
        DanhMucSanPhamThuongHieu_Form form = new DanhMucSanPhamThuongHieu_Form();
        form.ten = muc.getTen();
        form.duongDan = muc.getDuongDan();
        form.dangHoatDong = muc.isDangHoatDong();
        if (muc instanceof SanPham sanPham) {
            form.maDanhMuc = sanPham.getDanhMuc().getMaDanhMuc();
            form.maThuongHieu = sanPham.getThuongHieu().getMaThuongHieu();
            form.moTa = sanPham.getMoTa();
            form.thanhPhan = sanPham.getThanhPhan();
            form.huongDanSuDung = sanPham.getHuongDanSuDung();
            form.loaiDaPhuHop = sanPham.getLoaiDaPhuHop();
            form.anhHienTai = sanPham.getUrlAnhDaiDien();
            form.anhSanPham = sanPham.getAnhSanPham().stream().map(AnhSanPham_Dto::tu).toList();
        }
        return form;
    }

    @NotBlank(message = "Vui lòng nhập tên.")
    @Size(max = 255, message = "Tên tối đa 255 ký tự.")
    public String getName() { return ten; }
    public void setName(String ten) { this.ten = ten; }

    @NotBlank(message = "Vui lòng nhập tên dùng trong đường dẫn.")
    @Size(max = 190, message = "Tên dùng trong đường dẫn tối đa 190 ký tự.")
    @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*", message = "Dùng chữ thường không dấu, số và dấu gạch ngang.")
    public String getSlug() { return duongDan; }
    public void setSlug(String duongDan) { this.duongDan = duongDan; }

    public boolean isActive() { return dangHoatDong; }
    public void setActive(boolean dangHoatDong) { this.dangHoatDong = dangHoatDong; }

    public Long getCategoryId() { return maDanhMuc; }
    public void setCategoryId(Long maDanhMuc) { this.maDanhMuc = maDanhMuc; }

    public Long getBrandId() { return maThuongHieu; }
    public void setBrandId(Long maThuongHieu) { this.maThuongHieu = maThuongHieu; }

    @Size(max = 16000, message = "Tối đa 16000 ký tự.")
    public String getDescription() { return moTa; }
    public void setDescription(String moTa) { this.moTa = moTa; }

    @Size(max = 16000, message = "Tối đa 16000 ký tự.")
    public String getIngredients() { return thanhPhan; }
    public void setIngredients(String thanhPhan) { this.thanhPhan = thanhPhan; }

    @Size(max = 16000, message = "Tối đa 16000 ký tự.")
    public String getUsageGuide() { return huongDanSuDung; }
    public void setUsageGuide(String huongDanSuDung) { this.huongDanSuDung = huongDanSuDung; }

    @Size(max = 600, message = "Tối đa 600 ký tự.")
    public String getSkinTypeTags() { return loaiDaPhuHop; }
    public void setSkinTypeTags(String loaiDaPhuHop) { this.loaiDaPhuHop = loaiDaPhuHop; }

    public MultipartFile getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(MultipartFile hinhAnh) { this.hinhAnh = hinhAnh; }
    public boolean isXoaHinhAnh() { return xoaHinhAnh; }
    public void setXoaHinhAnh(boolean xoaHinhAnh) { this.xoaHinhAnh = xoaHinhAnh; }
    public String getAnhHienTai() { return anhHienTai; }
    public List<AnhSanPham_Dto> getAnhSanPham() { return anhSanPham; }

    @Size(max = 64)
    public String getGalleryRevision() { return galleryRevision; }
    public void setGalleryRevision(String galleryRevision) { this.galleryRevision = galleryRevision; }
    public Integer getGalleryPrimary() { return galleryPrimary; }
    public void setGalleryPrimary(Integer galleryPrimary) { this.galleryPrimary = galleryPrimary; }

    @Size(max = 3, message = "Chỉ chọn tối đa 3 ảnh sản phẩm.")
    public List<OAnh> getGallerySlots() { return gallerySlots; }
    public void setGallerySlots(List<OAnh> gallerySlots) { this.gallerySlots = gallerySlots; }

    public static class OAnh {
        private MultipartFile file;
        private Integer position;
        private boolean remove;

        public MultipartFile getFile() { return file; }
        public void setFile(MultipartFile file) { this.file = file; }
        public Integer getPosition() { return position; }
        public void setPosition(Integer position) { this.position = position; }
        public boolean isRemove() { return remove; }
        public void setRemove(boolean remove) { this.remove = remove; }
    }
}
