# CHƯƠNG 3. THIẾT KẾ VÀ HIỆN THỰC

## 3.1 Mô hình lớp (Class Diagram)

### 3.1.1 Mô hình

Ứng dụng là monolith Java 21, Spring Boot 3.5.16 và Maven. Spring MVC nhận request/response; Thymeleaf render HTML từ máy chủ. Spring Security giữ phiên và áp dụng vai trò. Controllers gọi service; repository dùng JPA hoặc JDBC theo module. Hệ thống dùng MariaDB cho giao dịch, MongoDB cho nội dung đánh giá và Redis cho OTP/giới hạn xác thực. DTO chịu kiểm tra trường và điều kiện form. Luồng ghi dùng CSRF và chuyển hướng sau POST khi hợp đồng quy định [1, 3–4].

![Hình 3.1. Lớp catalog và biến thể](../assets/diagrams/class-catalog.png)

![Hình 3.2. Lớp xác thực và hồ sơ](../assets/diagrams/class-auth.png)

![Hình 3.3. Lớp xử lý COD theo tầng](../assets/diagrams/class-mvc.png)

### 3.1.2 Đặc tả lớp

Phạm vi gồm entity và document trong package model, DTO đại diện cho biên kiểm tra cùng các service chính. Bản ghi JDBC ở repository biểu diễn kết quả truy vấn hoặc dữ liệu giao tiếp nội bộ. Các bảng quan hệ giao dịch và snapshot được mô tả tại mục 3.2.2.

#### NguoiDung

Tài khoản, thông tin xác thực, trạng thái và phiên bản phiên. Nguồn `src/main/java/com/beautyshop/model/NguoiDung.java`.

**Bảng 3.1. Thuộc tính NguoiDung**

| Tên | Kiểu Java | Bắt buộc | Ánh xạ | Ý nghĩa |
| --- | --- | --- | --- | --- |
| maNguoiDung | Long | Có | PK · ma_nguoi_dung · bigint(20) | Ma nguoi dung. |
| email | String | Có | email · varchar(190) | Email. |
| matKhauBam | String | Nullable | mat_khau_bam · varchar(255) | Mật khẩu đã băm; có thể rỗng với OAuth. |
| hoTen | String | Có | ho_ten · varchar(160) | Ho ten. |
| soDienThoai | String | Nullable | so_dien_thoai · varchar(30) | So dien thoai. |
| vaiTro | VaiTro | Có | vai_tro · varchar(20) | Vai tro. |
| kichHoat | boolean | Có | kich_hoat · tinyint(1) | Kich hoat. |
| phienBanXacThuc | long | Có | phien_ban_xac_thuc · bigint(20) | Phien ban xac thuc. |
| ngayXacMinhEmail | LocalDateTime | Nullable | ngay_xac_minh_email · datetime(6) | Ngay xac minh email. |

#### DanhTinhOAuth

Tách định danh OAuth theo provider/subject khỏi tài khoản. Nguồn `src/main/java/com/beautyshop/model/DanhTinhOAuth.java`.

**Bảng 3.2. Thuộc tính DanhTinhOAuth**

| Tên | Kiểu Java | Bắt buộc | Ánh xạ | Ý nghĩa |
| --- | --- | --- | --- | --- |
| maDanhTinh | Long | Có | PK · ma_danh_tinh · bigint(20) | Ma danh tinh. |
| nguoiDung | NguoiDung | Có | ma_nguoi_dung · bigint(20) | Tài khoản cha trong ánh xạ quan hệ. |
| nhaCungCap | String | Có | nha_cung_cap · varchar(20) | Nha cung cap. |
| maDinhDanhNhaCungCap | String | Có | ma_dinh_danh_nha_cung_cap · varchar(255) | Ma dinh danh nha cung cap. |
| ngayLienKet | LocalDateTime | Nullable | ngay_lien_ket · datetime(6) | Ngay lien ket. |

#### YeuCauDatLaiMatKhau

Lưu hash, thời điểm hết hạn, dùng token và phiên bản đối chiếu. Nguồn `src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java`.

**Bảng 3.3. Thuộc tính YeuCauDatLaiMatKhau**

| Tên | Kiểu Java | Bắt buộc | Ánh xạ | Ý nghĩa |
| --- | --- | --- | --- | --- |
| maYeuCau | Long | Có | PK · ma_yeu_cau · bigint(20) | Ma yeu cau. |
| nguoiDung | NguoiDung | Có | ma_nguoi_dung · bigint(20) | Tài khoản cha trong ánh xạ quan hệ. |
| tokenBam | byte[] | Có | token_bam · binary(32) | Giá trị token đã băm. |
| ngayTao | LocalDateTime | Có | ngay_tao · datetime(6) | Ngay tao. |
| hetHanLuc | LocalDateTime | Có | het_han_luc · datetime(6) | Het han luc. |
| daSuDungLuc | LocalDateTime | Nullable | da_su_dung_luc · datetime(6) | Da su dung luc. |
| nguonYeuCau | String | Có | nguon_yeu_cau · varchar(20) | Nguon yeu cau. |
| phienBanXacThuc | long | Có | phien_ban_xac_thuc · bigint(20) | Phien ban xac thuc. |
| correlationId | String | Có | correlation_id · char(36) | Correlation id. |

#### NhatKyQuanTri

Ghi dấu hành động và thông tin tương quan theo đối tượng. Nguồn `src/main/java/com/beautyshop/model/NhatKyQuanTri.java`.

**Bảng 3.4. Thuộc tính NhatKyQuanTri**

| Tên | Kiểu Java | Bắt buộc | Ánh xạ | Ý nghĩa |
| --- | --- | --- | --- | --- |
| maNhatKy | Long | Có | PK · ma_nhat_ky · bigint(20) | Ma nhat ky. |
| maNguoiThucHien | Long | Nullable | ma_nguoi_thuc_hien · bigint(20) | Ma nguoi thuc hien. |
| vaiTroNguoiThucHien | String | Có | vai_tro_nguoi_thuc_hien · varchar(20) | Vai tro nguoi thuc hien. |
| hanhDong | String | Có | hanh_dong · varchar(60) | Hanh dong. |
| loaiDoiTuong | String | Có | loai_doi_tuong · varchar(30) | Loai doi tuong. |
| maDoiTuong | long | Có | ma_doi_tuong · bigint(20) | Ma doi tuong. |
| thoiGian | LocalDateTime | Có | thoi_gian · datetime(6) | Thoi gian. |
| ketQua | String | Có | ket_qua · varchar(20) | Ket qua. |
| lyDo | String | Nullable | ly_do · varchar(40) | Ly do. |
| correlationId | String | Có | correlation_id · char(36) | Correlation id. |

#### DiaChiNguoiDung

Một địa chỉ nhận hàng thuộc Customer. Nguồn `src/main/java/com/beautyshop/model/DiaChiNguoiDung.java`.

**Bảng 3.5. Thuộc tính DiaChiNguoiDung**

| Tên | Kiểu Java | Bắt buộc | Ánh xạ | Ý nghĩa |
| --- | --- | --- | --- | --- |
| maDiaChi | Long | Có | PK · ma_dia_chi · bigint(20) | Ma dia chi. |
| nguoiDung | NguoiDung | Có | ma_nguoi_dung · bigint(20) | Tài khoản cha trong ánh xạ quan hệ. |
| tenNguoiNhan | String | Có | ten_nguoi_nhan · varchar(160) | Ten nguoi nhan. |
| soDienThoai | String | Có | so_dien_thoai · varchar(30) | So dien thoai. |
| diaChiChiTiet | String | Có | dia_chi_chi_tiet · varchar(600) | Dia chi chi tiet. |
| laMacDinh | boolean | Có | la_mac_dinh · tinyint(1) | La mac dinh. |

#### DanhMuc

Nhóm catalog gắn với sản phẩm; kế thừa thuộc tính slug/trạng thái. Nguồn `src/main/java/com/beautyshop/model/DanhMuc.java`.

**Bảng 3.6. Thuộc tính DanhMuc**

| Tên | Kiểu Java | Bắt buộc | Ánh xạ | Ý nghĩa |
| --- | --- | --- | --- | --- |
| maDanhMuc | Long | Có | PK · ma_danh_muc · bigint(20) | Ma danh muc. |
| tenDanhMuc | String | Có | ten_danh_muc · varchar(160) | Ten danh muc. |

#### ThuongHieu

Hãng gắn với sản phẩm; kế thừa thuộc tính slug/trạng thái. Nguồn `src/main/java/com/beautyshop/model/ThuongHieu.java`.

**Bảng 3.7. Thuộc tính ThuongHieu**

| Tên | Kiểu Java | Bắt buộc | Ánh xạ | Ý nghĩa |
| --- | --- | --- | --- | --- |
| maThuongHieu | Long | Có | PK · ma_thuong_hieu · bigint(20) | Ma thuong hieu. |
| tenThuongHieu | String | Có | ten_thuong_hieu · varchar(160) | Ten thuong hieu. |

#### SanPham

Dữ liệu hiển thị và quan hệ với hãng, danh mục và biến thể. Nguồn `src/main/java/com/beautyshop/model/SanPham.java`.

**Bảng 3.8. Thuộc tính SanPham**

| Tên | Kiểu Java | Bắt buộc | Ánh xạ | Ý nghĩa |
| --- | --- | --- | --- | --- |
| maSanPham | Long | Có | PK · ma_san_pham · bigint(20) | Ma san pham. |
| tenSanPham | String | Có | ten_san_pham · varchar(255) | Ten san pham. |
| danhMuc | DanhMuc | Có | ma_danh_muc · bigint(20) | Danh muc. |
| thuongHieu | ThuongHieu | Có | ma_thuong_hieu · bigint(20) | Thuong hieu. |
| moTa | String | Nullable | mo_ta · text | Mo ta. |
| thanhPhan | String | Nullable | thanh_phan · text | Thanh phan. |
| huongDanSuDung | String | Nullable | huong_dan_su_dung · text | Huong dan su dung. |
| loaiDaPhuHop | String | Nullable | loai_da_phu_hop · varchar(600) | Loai da phu hop. |
| ngayTao | LocalDateTime | Có | ngay_tao · datetime(6) | Ngay tao. |

#### BienTheSanPham

Đơn vị SKU, giá, tồn, ảnh và thông tin lô minh họa. Nguồn `src/main/java/com/beautyshop/model/BienTheSanPham.java`.

**Bảng 3.9. Thuộc tính BienTheSanPham**

| Tên | Kiểu Java | Bắt buộc | Ánh xạ | Ý nghĩa |
| --- | --- | --- | --- | --- |
| maBienThe | Long | Có | PK · ma_bien_the · bigint(20) | Ma bien the. |
| sanPham | SanPham | Có | ma_san_pham · bigint(20) | Sản phẩm cha của biến thể. |
| sku | String | Có | sku · varchar(100) | Sku. |
| tenBienThe | String | Có | ten_bien_the · varchar(200) | Ten bien the. |
| giaBan | BigDecimal | Có | gia_ban · decimal(15,0) | Gia ban. |
| soLuongTrongKho | int | Có | so_luong_trong_kho · int(11) | Tồn vật lý của SKU. |
| soLuongTamGiu | int | Có | so_luong_tam_giu · int(11) | Phần tồn đang giữ; dùng khi tính khả dụng. |
| urlHinhAnh | String | Nullable | url_hinh_anh · varchar(1000) | Url hinh anh. |
| maLoMinhHoa | String | Nullable | ma_lo_minh_hoa · varchar(100) | Ma lo minh hoa. |
| hanSuDungMinhHoa | LocalDate | Nullable | han_su_dung_minh_hoa · date | Han su dung minh hoa. |
| dangHoatDong | boolean | Có | dang_hoat_dong · tinyint(1) | Bản ghi được dùng theo trạng thái hoạt động. |

#### MucDanhMucSanPhamThuongHieu

Mapped superclass dùng chung trường slug và trạng thái. Nguồn `src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java`.

**Bảng 3.10. Thuộc tính MucDanhMucSanPhamThuongHieu**

| Tên | Kiểu Java | Bắt buộc | Ánh xạ | Ý nghĩa |
| --- | --- | --- | --- | --- |
| duongDan | String | Theo mapping/luồng ghi | Ánh xạ lớp | Duong dan. |
| dangHoatDong | boolean | Giá trị nguyên thủy | Ánh xạ lớp | Bản ghi được dùng theo trạng thái hoạt động. |

#### DanhGia_Document

Document nội dung đánh giá, trạng thái, phiên bản và tham chiếu nghiệp vụ. Nguồn `src/main/java/com/beautyshop/model/DanhGia_Document.java`.

**Bảng 3.11. Thuộc tính DanhGia_Document**

| Tên | Kiểu Java | Bắt buộc | Ánh xạ | Ý nghĩa |
| --- | --- | --- | --- | --- |
| id | String | Theo mapping/luồng ghi | PK · BSON | Id. |
| maChiTietDonHang | Long | Theo mapping/luồng ghi | BSON | Định danh dòng đơn ở SQL và khóa nghiệp vụ duy nhất của review. |
| maDonHang | Long | Theo mapping/luồng ghi | BSON | Ma don hang. |
| maNguoiDung | Long | Theo mapping/luồng ghi | BSON | Ma nguoi dung. |
| maSanPham | Long | Theo mapping/luồng ghi | BSON | Ma san pham. |
| maBienThe | Long | Theo mapping/luồng ghi | BSON | Ma bien the. |
| tenHienThi | String | Theo mapping/luồng ghi | BSON | Ten hien thi. |
| soSao | Integer | Theo mapping/luồng ghi | BSON | Điểm sao theo validator review. |
| noiDung | String | Theo mapping/luồng ghi | BSON | Noi dung. |
| hienThi | Boolean | Theo mapping/luồng ghi | BSON | Trạng thái công khai sau xử lý duyệt. |
| ngayDuyet | Instant | Theo mapping/luồng ghi | BSON | Thời điểm duyệt có thể trống. |
| phienBan | Long | Theo mapping/luồng ghi | BSON | Phiên bản dùng cho sửa/duyệt đồng thời. |
| ngayTao | Instant | Theo mapping/luồng ghi | BSON | Ngay tao. |
| ngayCapNhat | Instant | Theo mapping/luồng ghi | BSON | Ngay cap nhat. |

#### DTO và phương thức nghiệp vụ

Các DTO `Checkout_Form`, `DanhGia_Form`, `DoiTra_Form`, `MatKhauMoi_Form` và `TuVanDaRequest` đi qua các lớp MVC tương ứng; validation trường độc lập với ràng buộc giao dịch. `DonHang_Repository.Don`, `ChiTiet` và `GioHang_Repository.MucGio` là record trả dữ liệu JDBC.

**Bảng 3.12. Chữ ký phương thức chính**

| Chữ ký | Tham số | Trả về | Xử lý và quy tắc |
| --- | --- | --- | --- |
| CuaHang_Service.chiTiet(String slug, Long variant) | slug, variant | ChiTiet | Chọn SKU đang hoạt động; slug không hợp lệ dẫn tới 404. |
| NguoiDung_Service.dangKyDaXacThuc(String email,String hoTen, String matKhauBam) | email, hoTen, matKhauBam | void | Chuẩn hóa email, đánh dấu xác minh; chặn trùng. |
| GioHang_Service.gopSauDangNhap(long maNguoiDung, GioKhach gio) | maNguoiDung, gio | boolean | Gộp theo snapshot idempotent, kiểm khả dụng. |
| DonHang_Service.datCOD(long maNguoiDung, long maDiaChi, String maVoucher) | maNguoiDung, maDiaChi, maVoucher | long | Giao tác đặt COD hoặc rollback khi vi phạm. |
| DonHang_Service.datMomo(long maNguoiDung, long maDiaChi, String maVoucher) | maNguoiDung, maDiaChi, maVoucher | long | Đặt đơn chờ thanh toán và giữ tài nguyên. |
| DonHang_Service.huyCustomer(long maDon) | maDon | void | Kiểm phạm vi và trạng thái trước hủy. |
| ThanhToanMomo_Service.nhanIPN(Ipn ipn, String gateway) | ipn, gateway | void | Cập nhật theo đối chiếu IPN hợp lệ và trạng thái. |
| PhieuGiamGia_Service.xemTruoc(String ma, BigDecimal tamTinh) | ma, tamTinh | GiamGia | Tính giảm hợp lệ cho báo giá. |
| TonKho_Service.deductCOD(long maDonHang, long maBienThe, int soLuong) | maDonHang, maBienThe, soLuong | void | Chốt tồn SKU và bút toán chống lặp. |
| SauMua_Service.luuDanhGia(long maNguoiDung, long maMuc, DanhGia_Form form, boolean sua) | maNguoiDung, maMuc, form, sua | long | Kiểm đơn đã giao và sở hữu trước ghi Mongo. |
| SauMua_Service.yeuCau(long maNguoiDung, long maDon, DoiTra_Form form) | maNguoiDung, maDon, form | long | Kiểm hạn và số lượng đổi trả. |
| MatKhau_Service.datLai(String token, String password) | token, password | boolean | Xác minh, tiêu thụ token và thay credential. |
| ThongKe_Service.tongQuan(Ky ky, int nguongTon) | ky, nguongTon | TongQuan | Tính KPI kỳ hiện tại và kỳ so sánh. |
| TuVan_Service.hoi(String cauHoi) | cauHoi | TraLoi | Tra FAQ hoặc RAG tùy cấu hình. |
| TuVanDaService.tuVan(TuVanDaRequest request) | request | String | Xử lý DTO tư vấn da và đọc catalog/cổng được cấu hình. |

## 3.2 Cơ sở dữ liệu

### 3.2.1 Mô hình EER

Tài khoản có một vai trò lưu bằng thuộc tính. Đơn thuộc một tài khoản và có thể gắn một voucher; nhiều lần thanh toán có thể thuộc cùng đơn. Mỗi dòng đơn ghi một SKU và snapshot tại lúc đặt. Sơ đồ phân nhóm các thực thể theo phần đọc catalog và nghiệp vụ giao dịch; liên kết sang kho MongoDB ở mức logic dùng mã dòng đơn và do ứng dụng kiểm tra.

![Hình 3.4. EER catalog và sổ địa chỉ](../assets/diagrams/eer-catalog.png)

![Hình 3.5. EER đơn hàng và thanh toán](../assets/diagrams/eer-order.png)

### 3.2.2 Mô hình cơ sở dữ liệu quan hệ

Từ điển phản ánh DDL V1–V7 qua metadata của MariaDB local ngày 26/11/2026. JPA dùng `ddl-auto=validate`. Bảng `danh_gia` phía SQL còn trong lịch sử schema; nội dung đánh giá đang ghi và đọc ở MongoDB qua `MongoDanhGia_Store` theo DATA-01. Khóa chéo sang SQL được đối chiếu bằng service; MongoDB không thực thi FK quan hệ. Flyway có bảng lịch sử vận hành riêng [3–4, 9–10].

**Bảng 3.13. Lịch sử Flyway trên schema local**

| Phiên bản | Mô tả nguồn | Thành công |
| --- | --- | --- |
| 1 | khoi tao co so du lieu | 1 |
| 2 | ghi nhan tru kho cod | 1 |
| 3 | ghi nhan gop gio hang | 1 |
| 4 | them phien ban xac thuc | 1 |
| 5 | nap faq beautyshop | 1 |
| 6 | them danh tinh oauth | 1 |
| 7 | xac thuc da phuong thuc | 1 |

#### bai_viet_faq

Nguồn FAQ.

**Bảng 3.14. Từ điển bai_viet_faq**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_faq | bigint(20) | NO | NULL | PK, auto_increment | Mã faq |
| cau_hoi | varchar(600) | NO | NULL | — | Cau hoi |
| cau_tra_loi | text | NO | NULL | — | Cau tra loi |
| url_nguon | varchar(1000) | YES | NULL | — | Url nguon |
| ngay_cap_nhat | datetime(6) | NO | current_timestamp(6) | — | Ngay cap nhat |
| dang_hoat_dong | tinyint(1) | NO | 1 | — | Dang hoat dong |

**Cấu trúc index:** PK `PRIMARY(ma_faq)`.

#### bien_the_san_pham

SKU bán, giá và tồn.

**Bảng 3.15. Từ điển bien_the_san_pham**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_bien_the | bigint(20) | NO | NULL | PK, auto_increment | Mã bien the |
| ma_san_pham | bigint(20) | NO | NULL | INDEX, FK san_pham.ma_san_pham | Mã san pham |
| sku | varchar(100) | NO | NULL | UNIQUE | Sku |
| ten_bien_the | varchar(200) | NO | NULL | — | Ten bien the |
| gia_ban | decimal(15,0) | NO | NULL | — | Gia ban |
| so_luong_trong_kho | int(11) | NO | 0 | — | So luong trong kho |
| so_luong_tam_giu | int(11) | NO | 0 | — | So luong tam giu |
| url_hinh_anh | varchar(1000) | YES | NULL | — | Url hinh anh |
| ma_lo_minh_hoa | varchar(100) | YES | NULL | — | Mã lo minh hoa |
| han_su_dung_minh_hoa | date | YES | NULL | — | Han su dung minh hoa |
| dang_hoat_dong | tinyint(1) | NO | 1 | — | Dang hoat dong |

**Cấu trúc index:** INDEX `idx_bien_the_san_pham_01(ma_san_pham)`; PK `PRIMARY(ma_bien_the)`; UNIQUE `uq_bien_the_san_pham_01(sku)`. **CHECK:** ``gia_ban` >= 0`; ``so_luong_trong_kho` >= 0`; ``so_luong_tam_giu` >= 0 and `so_luong_tam_giu` <= `so_luong_trong_kho``.

#### chi_tiet_doi_tra

Dòng hàng và lượng đề nghị.

**Bảng 3.16. Từ điển chi_tiet_doi_tra**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_chi_tiet_doi_tra | bigint(20) | NO | NULL | PK, auto_increment | Mã chi tiet doi tra |
| ma_yeu_cau_doi_tra | bigint(20) | NO | NULL | UNIQUE, FK yeu_cau_doi_tra.ma_yeu_cau_doi_tra | Mã yeu cau doi tra |
| ma_chi_tiet_don_hang | bigint(20) | NO | NULL | INDEX, UNIQUE, FK chi_tiet_don_hang.ma_chi_tiet_don_hang | Mã chi tiet don hang |
| so_luong | int(11) | NO | NULL | — | So luong |

**Cấu trúc index:** INDEX `idx_chi_tiet_doi_tra_01(ma_chi_tiet_don_hang)`; PK `PRIMARY(ma_chi_tiet_doi_tra)`; UNIQUE `uq_chi_tiet_doi_tra_01(ma_yeu_cau_doi_tra, ma_chi_tiet_don_hang)`. **CHECK:** ``so_luong` > 0`.

#### chi_tiet_don_hang

Các dòng đơn và snapshot SKU.

**Bảng 3.17. Từ điển chi_tiet_don_hang**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_chi_tiet_don_hang | bigint(20) | NO | NULL | PK, auto_increment | Mã chi tiet don hang |
| ma_don_hang | bigint(20) | NO | NULL | INDEX, FK don_hang.ma_don_hang | Mã don hang |
| ma_bien_the | bigint(20) | NO | NULL | INDEX, FK bien_the_san_pham.ma_bien_the | Mã bien the |
| sku_khi_dat | varchar(100) | NO | NULL | — | Sku khi dat |
| ten_san_pham_khi_dat | varchar(255) | NO | NULL | — | Ten san pham khi dat |
| ten_bien_the_khi_dat | varchar(200) | NO | NULL | — | Ten bien the khi dat |
| don_gia | decimal(15,0) | NO | NULL | — | Don gia |
| so_luong | int(11) | NO | NULL | — | So luong |

**Cấu trúc index:** INDEX `idx_chi_tiet_don_hang_01(ma_don_hang)`; INDEX `idx_chi_tiet_don_hang_02(ma_bien_the)`; PK `PRIMARY(ma_chi_tiet_don_hang)`. **CHECK:** ``so_luong` > 0`; ``don_gia` >= 0`.

#### chi_tiet_gio_hang

SKU và lượng trong giỏ.

**Bảng 3.18. Từ điển chi_tiet_gio_hang**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_chi_tiet_gio_hang | bigint(20) | NO | NULL | PK, auto_increment | Mã chi tiet gio hang |
| ma_gio_hang | bigint(20) | NO | NULL | UNIQUE, FK gio_hang.ma_gio_hang | Mã gio hang |
| ma_bien_the | bigint(20) | NO | NULL | INDEX, UNIQUE, FK bien_the_san_pham.ma_bien_the | Mã bien the |
| so_luong | int(11) | NO | NULL | — | So luong |

**Cấu trúc index:** INDEX `idx_chi_tiet_gio_hang_01(ma_bien_the)`; PK `PRIMARY(ma_chi_tiet_gio_hang)`; UNIQUE `uq_chi_tiet_gio_hang_01(ma_gio_hang, ma_bien_the)`. **CHECK:** ``so_luong` > 0`.

#### danh_gia

Dữ liệu SQL lịch sử, nội dung hiện hành ở MongoDB.

**Bảng 3.19. Từ điển danh_gia**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_danh_gia | bigint(20) | NO | NULL | PK, auto_increment | Mã danh gia |
| ma_nguoi_dung | bigint(20) | NO | NULL | INDEX, FK nguoi_dung.ma_nguoi_dung | Mã nguoi dung |
| ma_san_pham | bigint(20) | NO | NULL | INDEX, FK san_pham.ma_san_pham | Mã san pham |
| ma_chi_tiet_don_hang | bigint(20) | NO | NULL | UNIQUE, FK chi_tiet_don_hang.ma_chi_tiet_don_hang | Mã chi tiet don hang |
| so_sao | int(11) | NO | NULL | — | So sao |
| noi_dung | text | YES | NULL | — | Noi dung |
| hien_thi | tinyint(1) | NO | 1 | — | Hien thi |
| ngay_tao | datetime(6) | NO | current_timestamp(6) | — | Ngay tao |

**Cấu trúc index:** INDEX `idx_danh_gia_01(ma_nguoi_dung)`; INDEX `idx_danh_gia_02(ma_san_pham)`; PK `PRIMARY(ma_danh_gia)`; UNIQUE `uq_danh_gia_01(ma_chi_tiet_don_hang)`. **CHECK:** ``so_sao` between 1 and 5`.

#### danh_muc

Phân nhóm catalog.

**Bảng 3.20. Từ điển danh_muc**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_danh_muc | bigint(20) | NO | NULL | PK, auto_increment | Mã danh muc |
| ten_danh_muc | varchar(160) | NO | NULL | — | Ten danh muc |
| duong_dan | varchar(190) | NO | NULL | UNIQUE | Duong dan |
| dang_hoat_dong | tinyint(1) | NO | 1 | — | Dang hoat dong |

**Cấu trúc index:** PK `PRIMARY(ma_danh_muc)`; UNIQUE `uq_danh_muc_01(duong_dan)`.

#### danh_tinh_oauth

Danh tính provider liên kết.

**Bảng 3.21. Từ điển danh_tinh_oauth**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_danh_tinh | bigint(20) | NO | NULL | PK, auto_increment | Mã danh tinh |
| ma_nguoi_dung | bigint(20) | NO | NULL | UNIQUE, FK nguoi_dung.ma_nguoi_dung | Mã nguoi dung |
| nha_cung_cap | varchar(20) | NO | NULL | UNIQUE | Nha cung cap |
| ma_dinh_danh_nha_cung_cap | varchar(255) | NO | NULL | UNIQUE | Mã dinh danh nha cung cap |
| ngay_lien_ket | datetime(6) | YES | NULL | — | Ngay lien ket |

**Cấu trúc index:** PK `PRIMARY(ma_danh_tinh)`; UNIQUE `uq_danh_tinh_oauth_subject(nha_cung_cap, ma_dinh_danh_nha_cung_cap)`; UNIQUE `uq_danh_tinh_oauth_user(ma_nguoi_dung, nha_cung_cap)`. **CHECK:** ``nha_cung_cap` in ('google','github')`.

#### dia_chi_nguoi_dung

Địa chỉ nhận của Customer.

**Bảng 3.22. Từ điển dia_chi_nguoi_dung**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_dia_chi | bigint(20) | NO | NULL | PK, auto_increment | Mã dia chi |
| ma_nguoi_dung | bigint(20) | NO | NULL | INDEX, FK nguoi_dung.ma_nguoi_dung | Mã nguoi dung |
| ten_nguoi_nhan | varchar(160) | NO | NULL | — | Ten nguoi nhan |
| so_dien_thoai | varchar(30) | NO | NULL | — | So dien thoai |
| dia_chi_chi_tiet | varchar(600) | NO | NULL | — | Dia chi chi tiet |
| la_mac_dinh | tinyint(1) | NO | 0 | — | La mac dinh |

**Cấu trúc index:** INDEX `idx_dia_chi_nguoi_dung_01(ma_nguoi_dung)`; PK `PRIMARY(ma_dia_chi)`.

#### don_hang

Đơn, snapshot địa chỉ và tổng tiền.

**Bảng 3.23. Từ điển don_hang**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_don_hang | bigint(20) | NO | NULL | PK, auto_increment | Mã don hang |
| ma_don_hang_hien_thi | varchar(80) | NO | NULL | UNIQUE | Mã don hang hien thi |
| ma_nguoi_dung | bigint(20) | NO | NULL | INDEX, FK nguoi_dung.ma_nguoi_dung | Mã nguoi dung |
| ma_phieu_giam_gia | bigint(20) | YES | NULL | INDEX, FK phieu_giam_gia.ma_phieu_giam_gia | Mã phieu giam gia |
| ten_nguoi_nhan | varchar(160) | NO | NULL | — | Ten nguoi nhan |
| sdt_nguoi_nhan | varchar(30) | NO | NULL | — | Sdt nguoi nhan |
| dia_chi_khi_dat | varchar(600) | NO | NULL | — | Dia chi khi dat |
| tam_tinh | decimal(15,0) | NO | NULL | — | Tam tinh |
| so_tien_giam | decimal(15,0) | NO | 0 | — | So tien giam |
| phi_van_chuyen | decimal(15,0) | NO | 0 | — | Phi van chuyen |
| tong_thanh_toan | decimal(15,0) | NO | NULL | — | Tong thanh toan |
| trang_thai | varchar(30) | NO | NULL | — | Trang thai |
| phuong_thuc_thanh_toan | varchar(20) | NO | NULL | — | Phuong thuc thanh toan |
| ngay_tao | datetime(6) | NO | current_timestamp(6) | INDEX | Ngay tao |
| ngay_giao_thanh_cong | datetime(6) | YES | NULL | — | Ngay giao thanh cong |

**Cấu trúc index:** INDEX `idx_don_hang_01(ma_nguoi_dung, ngay_tao)`; INDEX `idx_don_hang_02(ma_phieu_giam_gia)`; PK `PRIMARY(ma_don_hang)`; UNIQUE `uq_don_hang_01(ma_don_hang_hien_thi)`. **CHECK:** ``tam_tinh` >= 0 and `so_tien_giam` >= 0 and `phi_van_chuyen` >= 0 and `tong_thanh_toan` >= 0`.

#### ghi_nhan_gop_gio_hang

Mã gộp giỏ chống lặp.

**Bảng 3.24. Từ điển ghi_nhan_gop_gio_hang**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_gop | char(36) | NO | NULL | PK | Mã gop |
| ma_nguoi_dung | bigint(20) | NO | NULL | INDEX, FK nguoi_dung.ma_nguoi_dung | Mã nguoi dung |
| ngay_tao | datetime(6) | NO | current_timestamp(6) | — | Ngay tao |

**Cấu trúc index:** INDEX `idx_ghi_nhan_gop_gio_hang_01(ma_nguoi_dung)`; PK `PRIMARY(ma_gop)`.

#### ghi_nhan_tru_kho_cod

Bút toán trừ tồn COD chống lặp.

**Bảng 3.25. Từ điển ghi_nhan_tru_kho_cod**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_don_hang | bigint(20) | NO | NULL | PK, FK don_hang.ma_don_hang | Mã don hang |
| ma_bien_the | bigint(20) | NO | NULL | INDEX, PK, FK bien_the_san_pham.ma_bien_the | Mã bien the |
| so_luong | int(11) | NO | NULL | — | So luong |

**Cấu trúc index:** INDEX `idx_ghi_nhan_tru_kho_cod_01(ma_bien_the)`; PK `PRIMARY(ma_don_hang, ma_bien_the)`. **CHECK:** ``so_luong` > 0`.

#### gio_hang

Giỏ lưu DB.

**Bảng 3.26. Từ điển gio_hang**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_gio_hang | bigint(20) | NO | NULL | PK, auto_increment | Mã gio hang |
| ma_nguoi_dung | bigint(20) | NO | NULL | UNIQUE, FK nguoi_dung.ma_nguoi_dung | Mã nguoi dung |
| ngay_cap_nhat | datetime(6) | NO | current_timestamp(6) | — | Ngay cap nhat |

**Cấu trúc index:** PK `PRIMARY(ma_gio_hang)`; UNIQUE `uq_gio_hang_01(ma_nguoi_dung)`.

#### lan_thanh_toan

Lần thanh toán và tham chiếu cổng.

**Bảng 3.27. Từ điển lan_thanh_toan**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_lan_thanh_toan | bigint(20) | NO | NULL | PK, auto_increment | Mã lan thanh toan |
| ma_don_hang | bigint(20) | NO | NULL | INDEX, FK don_hang.ma_don_hang | Mã don hang |
| ma_yeu_cau | varchar(150) | NO | NULL | UNIQUE | Mã yeu cau |
| ma_giao_dich_cong | varchar(160) | YES | NULL | UNIQUE | Mã giao dich cong |
| cong_thanh_toan | varchar(20) | NO | NULL | UNIQUE | Cong thanh toan |
| so_tien | decimal(15,0) | NO | NULL | — | So tien |
| trang_thai | varchar(30) | NO | NULL | — | Trang thai |
| ngay_tao | datetime(6) | NO | current_timestamp(6) | — | Ngay tao |
| ngay_thanh_toan | datetime(6) | YES | NULL | — | Ngay thanh toan |

**Cấu trúc index:** INDEX `idx_lan_thanh_toan_01(ma_don_hang)`; PK `PRIMARY(ma_lan_thanh_toan)`; UNIQUE `uq_lan_thanh_toan_01(ma_yeu_cau)`; UNIQUE `uq_lan_thanh_toan_02(cong_thanh_toan, ma_giao_dich_cong)`. **CHECK:** ``so_tien` >= 0`.

#### nguoi_dung

Tài khoản và trạng thái xác thực.

**Bảng 3.28. Từ điển nguoi_dung**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_nguoi_dung | bigint(20) | NO | NULL | PK, auto_increment | Mã nguoi dung |
| email | varchar(190) | NO | NULL | UNIQUE | Email |
| mat_khau_bam | varchar(255) | YES | NULL | — | Mat khau bam |
| ho_ten | varchar(160) | NO | NULL | — | Ho ten |
| so_dien_thoai | varchar(30) | YES | NULL | — | So dien thoai |
| vai_tro | varchar(20) | NO | 'CUSTOMER' | — | Vai tro |
| kich_hoat | tinyint(1) | NO | 1 | — | Kich hoat |
| ngay_tao | datetime(6) | NO | current_timestamp(6) | — | Ngay tao |
| phien_ban_xac_thuc | bigint(20) | NO | 0 | — | Phien ban xac thuc |
| nha_cung_cap_oauth | varchar(20) | YES | NULL | UNIQUE | Nha cung cap oauth |
| ma_danh_tinh_oauth | varchar(255) | YES | NULL | UNIQUE | Mã danh tinh oauth |
| ngay_xac_minh_email | datetime(6) | YES | NULL | — | Ngay xac minh email |

**Cấu trúc index:** PK `PRIMARY(ma_nguoi_dung)`; UNIQUE `uq_nguoi_dung_01(email)`; UNIQUE `uq_nguoi_dung_danh_tinh_oauth(nha_cung_cap_oauth, ma_danh_tinh_oauth)`. **CHECK:** ``nha_cung_cap_oauth` is null and `ma_danh_tinh_oauth` is null or `nha_cung_cap_oauth` is not null and `ma_danh_tinh_oauth` is not null and `nha_cung_cap_oauth` in ('google','github') and `ma_danh_tinh_oauth` <> ''`.

#### nhat_ky_quan_tri

Nhật ký hành động xác thực/quản trị.

**Bảng 3.29. Từ điển nhat_ky_quan_tri**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_nhat_ky | bigint(20) | NO | NULL | PK, auto_increment | Mã nhat ky |
| ma_nguoi_thuc_hien | bigint(20) | YES | NULL | — | Mã nguoi thuc hien |
| vai_tro_nguoi_thuc_hien | varchar(20) | NO | NULL | — | Vai tro nguoi thuc hien |
| hanh_dong | varchar(60) | NO | NULL | UNIQUE | Hanh dong |
| loai_doi_tuong | varchar(30) | NO | NULL | INDEX | Loai doi tuong |
| ma_doi_tuong | bigint(20) | NO | NULL | INDEX | Mã doi tuong |
| thoi_gian | datetime(6) | NO | NULL | INDEX | Thoi gian |
| ket_qua | varchar(20) | NO | NULL | — | Ket qua |
| ly_do | varchar(40) | YES | NULL | — | Ly do |
| correlation_id | char(36) | NO | NULL | UNIQUE | Correlation id |

**Cấu trúc index:** INDEX `ix_nhat_ky_target(loai_doi_tuong, ma_doi_tuong, thoi_gian)`; PK `PRIMARY(ma_nhat_ky)`; UNIQUE `uq_nhat_ky_event(correlation_id, hanh_dong)`.

#### phieu_giam_gia

Chính sách voucher và bộ đếm.

**Bảng 3.30. Từ điển phieu_giam_gia**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_phieu_giam_gia | bigint(20) | NO | NULL | PK, auto_increment | Mã phieu giam gia |
| ma_ap_dung | varchar(80) | NO | NULL | UNIQUE | Mã ap dung |
| loai_giam_gia | varchar(20) | NO | NULL | — | Loai giam gia |
| gia_tri_giam | decimal(15,0) | NO | NULL | — | Gia tri giam |
| muc_giam_toi_da | decimal(15,0) | YES | NULL | — | Muc giam toi da |
| don_toi_thieu | decimal(15,0) | NO | 0 | — | Don toi thieu |
| gioi_han_su_dung | int(11) | NO | NULL | — | Gioi han su dung |
| so_luot_da_dung | int(11) | NO | 0 | — | So luot da dung |
| so_luot_tam_giu | int(11) | NO | 0 | — | So luot tam giu |
| bat_dau_luc | datetime(6) | NO | NULL | — | Bat dau luc |
| ket_thuc_luc | datetime(6) | NO | NULL | — | Ket thuc luc |
| dang_hoat_dong | tinyint(1) | NO | 1 | — | Dang hoat dong |

**Cấu trúc index:** PK `PRIMARY(ma_phieu_giam_gia)`; UNIQUE `uq_phieu_giam_gia_01(ma_ap_dung)`. **CHECK:** ``gioi_han_su_dung` >= 0 and `so_luot_da_dung` >= 0 and `so_luot_tam_giu` >= 0 and `so_luot_da_dung` + `so_luot_tam_giu` <= `gioi_han_su_dung``; ``gia_tri_giam` >= 0 and `don_toi_thieu` >= 0 and (`muc_giam_toi_da` is null or `muc_giam_toi_da` >= 0)`.

#### san_pham

Sản phẩm cha.

**Bảng 3.31. Từ điển san_pham**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_san_pham | bigint(20) | NO | NULL | PK, auto_increment | Mã san pham |
| ma_danh_muc | bigint(20) | NO | NULL | INDEX, FK danh_muc.ma_danh_muc | Mã danh muc |
| ma_thuong_hieu | bigint(20) | NO | NULL | INDEX, FK thuong_hieu.ma_thuong_hieu | Mã thuong hieu |
| ten_san_pham | varchar(255) | NO | NULL | — | Ten san pham |
| duong_dan | varchar(190) | NO | NULL | UNIQUE | Duong dan |
| mo_ta | text | YES | NULL | — | Mo ta |
| thanh_phan | text | YES | NULL | — | Thanh phan |
| huong_dan_su_dung | text | YES | NULL | — | Huong dan su dung |
| loai_da_phu_hop | varchar(600) | YES | NULL | — | Loai da phu hop |
| dang_hoat_dong | tinyint(1) | NO | 1 | — | Dang hoat dong |
| ngay_tao | datetime(6) | NO | current_timestamp(6) | — | Ngay tao |

**Cấu trúc index:** INDEX `idx_san_pham_01(ma_danh_muc)`; INDEX `idx_san_pham_02(ma_thuong_hieu)`; PK `PRIMARY(ma_san_pham)`; UNIQUE `uq_san_pham_01(duong_dan)`.

#### san_pham_yeu_thich

Ghép người dùng và sản phẩm.

**Bảng 3.32. Từ điển san_pham_yeu_thich**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_yeu_thich | bigint(20) | NO | NULL | PK, auto_increment | Mã yeu thich |
| ma_nguoi_dung | bigint(20) | NO | NULL | UNIQUE, FK nguoi_dung.ma_nguoi_dung | Mã nguoi dung |
| ma_san_pham | bigint(20) | NO | NULL | INDEX, UNIQUE, FK san_pham.ma_san_pham | Mã san pham |

**Cấu trúc index:** INDEX `idx_san_pham_yeu_thich_01(ma_san_pham)`; PK `PRIMARY(ma_yeu_thich)`; UNIQUE `uq_san_pham_yeu_thich_01(ma_nguoi_dung, ma_san_pham)`.

#### tam_giu_phieu_giam_gia

Lượt voucher đang giữ theo đơn.

**Bảng 3.33. Từ điển tam_giu_phieu_giam_gia**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_giu_phieu_giam_gia | bigint(20) | NO | NULL | PK, auto_increment | Mã giu phieu giam gia |
| ma_phieu_giam_gia | bigint(20) | NO | NULL | INDEX, FK phieu_giam_gia.ma_phieu_giam_gia | Mã phieu giam gia |
| ma_don_hang | bigint(20) | NO | NULL | UNIQUE, FK don_hang.ma_don_hang | Mã don hang |
| trang_thai | varchar(20) | NO | NULL | — | Trang thai |
| ngay_tao | datetime(6) | NO | current_timestamp(6) | — | Ngay tao |

**Cấu trúc index:** INDEX `idx_tam_giu_phieu_giam_gia_01(ma_phieu_giam_gia)`; PK `PRIMARY(ma_giu_phieu_giam_gia)`; UNIQUE `uq_tam_giu_phieu_giam_gia_01(ma_don_hang)`.

#### tam_giu_ton_kho

Lượng SKU giữ theo đơn.

**Bảng 3.34. Từ điển tam_giu_ton_kho**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_giu_ton_kho | bigint(20) | NO | NULL | PK, auto_increment | Mã giu ton kho |
| ma_don_hang | bigint(20) | NO | NULL | UNIQUE, FK don_hang.ma_don_hang | Mã don hang |
| ma_bien_the | bigint(20) | NO | NULL | INDEX, UNIQUE, FK bien_the_san_pham.ma_bien_the | Mã bien the |
| so_luong | int(11) | NO | NULL | — | So luong |
| trang_thai | varchar(20) | NO | NULL | INDEX | Trang thai |
| het_han_luc | datetime(6) | NO | NULL | INDEX | Het han luc |
| ngay_tao | datetime(6) | NO | current_timestamp(6) | — | Ngay tao |

**Cấu trúc index:** INDEX `idx_tam_giu_ton_kho_01(ma_bien_the, trang_thai)`; INDEX `idx_tam_giu_ton_kho_02(trang_thai, het_han_luc)`; PK `PRIMARY(ma_giu_ton_kho)`; UNIQUE `uq_tam_giu_ton_kho_01(ma_don_hang, ma_bien_the)`. **CHECK:** ``so_luong` > 0`.

#### thuong_hieu

Hãng mỹ phẩm.

**Bảng 3.35. Từ điển thuong_hieu**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_thuong_hieu | bigint(20) | NO | NULL | PK, auto_increment | Mã thuong hieu |
| ten_thuong_hieu | varchar(160) | NO | NULL | — | Ten thuong hieu |
| duong_dan | varchar(190) | NO | NULL | UNIQUE | Duong dan |
| dang_hoat_dong | tinyint(1) | NO | 1 | — | Dang hoat dong |

**Cấu trúc index:** PK `PRIMARY(ma_thuong_hieu)`; UNIQUE `uq_thuong_hieu_01(duong_dan)`.

#### van_chuyen

Theo dõi giao hàng.

**Bảng 3.36. Từ điển van_chuyen**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_van_chuyen | bigint(20) | NO | NULL | PK, auto_increment | Mã van chuyen |
| ma_don_hang | bigint(20) | NO | NULL | UNIQUE, FK don_hang.ma_don_hang | Mã don hang |
| trang_thai | varchar(30) | NO | NULL | — | Trang thai |
| ngay_gui_hang | datetime(6) | YES | NULL | — | Ngay gui hang |
| ngay_giao_thanh_cong | datetime(6) | YES | NULL | — | Ngay giao thanh cong |

**Cấu trúc index:** PK `PRIMARY(ma_van_chuyen)`; UNIQUE `uq_van_chuyen_01(ma_don_hang)`.

#### yeu_cau_dat_lai_mat_khau

Token khôi phục đã băm.

**Bảng 3.37. Từ điển yeu_cau_dat_lai_mat_khau**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_yeu_cau | bigint(20) | NO | NULL | PK, auto_increment | Mã yeu cau |
| ma_nguoi_dung | bigint(20) | NO | NULL | INDEX, FK nguoi_dung.ma_nguoi_dung | Mã nguoi dung |
| token_bam | binary(32) | NO | NULL | UNIQUE | Token bam |
| ngay_tao | datetime(6) | NO | NULL | INDEX | Ngay tao |
| het_han_luc | datetime(6) | NO | NULL | INDEX | Het han luc |
| da_su_dung_luc | datetime(6) | YES | NULL | — | Da su dung luc |
| nguon_yeu_cau | varchar(20) | NO | NULL | — | Nguon yeu cau |
| phien_ban_xac_thuc | bigint(20) | NO | NULL | — | Phien ban xac thuc |
| correlation_id | char(36) | NO | NULL | — | Correlation id |

**Cấu trúc index:** INDEX `ix_dat_lai_het_han(het_han_luc)`; INDEX `ix_dat_lai_user(ma_nguoi_dung, ngay_tao)`; PK `PRIMARY(ma_yeu_cau)`; UNIQUE `token_bam(token_bam)`.

#### yeu_cau_doi_tra

Yêu cầu đổi trả.

**Bảng 3.38. Từ điển yeu_cau_doi_tra**

| Cột | Kiểu | Nullable | Mặc định | Khóa / index | Ý nghĩa |
| --- | --- | --- | --- | --- | --- |
| ma_yeu_cau_doi_tra | bigint(20) | NO | NULL | PK, auto_increment | Mã yeu cau doi tra |
| ma_don_hang | bigint(20) | NO | NULL | INDEX, FK don_hang.ma_don_hang | Mã don hang |
| ma_nguoi_dung | bigint(20) | NO | NULL | INDEX, FK nguoi_dung.ma_nguoi_dung | Mã nguoi dung |
| trang_thai | varchar(30) | NO | NULL | — | Trang thai |
| ly_do | text | NO | NULL | — | Ly do |
| ngay_yeu_cau | datetime(6) | NO | current_timestamp(6) | — | Ngay yeu cau |

**Cấu trúc index:** INDEX `idx_yeu_cau_doi_tra_01(ma_don_hang)`; INDEX `idx_yeu_cau_doi_tra_02(ma_nguoi_dung)`; PK `PRIMARY(ma_yeu_cau_doi_tra)`.

#### Collection đánh giá

`danh_gia` ở MongoDB có `_id`, các mã đơn/dòng đơn/người dùng/sản phẩm/SKU, tên hiển thị, sao, nội dung, cờ hiển thị, thời điểm tạo/cập nhật/duyệt và phiên bản. Chỉ mục unique theo `maChiTietDonHang` được kiểm điều kiện trước ghi; chỉ mục đọc theo người dùng và các truy vấn danh sách theo mapping/store. Đặc tả kiểu Java ở mục 3.1.2. Redis giữ challenge/ngưỡng xác thực có thời hạn trong hạ tầng; không biểu diễn bằng bảng MariaDB.

### 3.2.3 Các ràng buộc toàn vẹn trong CSDL

**Bảng 3.39. Các ràng buộc toàn vẹn**

| Mã | Đối tượng | Quy tắc | Nơi thực thi | Bằng chứng | Trạng thái |
| --- | --- | --- | --- | --- | --- |
| RT-01 | Tài khoản | Email duy nhất và chuẩn hóa trước tra cứu | DB + service | V1; NguoiDung_Service.chuanHoaEmail | Có |
| RT-02 | OAuth và reset | Duy nhất provider/subject và user/provider; reset token băm dùng một lần | DB + service | V7; MatKhau_Service.datLai; OAuth2ThaoTac | Có; provider thật còn chờ |
| RT-03 | SKU | Mã SKU duy nhất, tồn khả dụng không âm; tồn giữ không vượt tồn thực | DB + service | V1; TonKho_Service; BienTheSanPham_Service | Có |
| RT-04 | Sản phẩm, nhóm, SKU, đơn | FK tồn tại; không bỏ lịch sử sản phẩm/SKU đã ngừng | DB + service | V1; DanhMucSanPhamThuongHieu_Service.remove | Có |
| RT-05 | Giỏ và trừ kho | Mục giỏ duy nhất theo SKU, chống gộp và trừ COD lặp | DB + transaction | V1–V3; GioHang_Service.gopSauDangNhap; TonKho_Service | Có |
| RT-06 | Tiền và voucher | Tính BigDecimal, snapshot; giới hạn lượt, tổng phí sau giảm | DB + service | V1; DonHang_Service; PhieuGiamGia_Service; ShippingFee_Policy | Có |
| RT-07 | Đơn và thanh toán | Chuyển trạng thái theo điều kiện; đối soát trước giải phóng nếu chưa rõ | Service + transaction | DonHang_Service.chuyenAdmin; ThanhToanMomo_Service | COD có bằng chứng P10; MoMo mock |
| RT-08 | Đơn, địa chỉ, yêu cầu đổi trả | Kiểm quyền sở hữu theo phiên và ID | Security, repository và service | Security_Config; QuyenDonHang_Service; DiaChiNguoiDung_Service; SauMua_Service | Có |
| RT-09 | Review | Đơn DELIVERED, đúng chủ dòng, một document/dòng; kiểm phiên bản | SQL + service + index Mongo | SauMua_Service; MongoDanhGia_Store; DanhGia_Document | Có |
| RT-10 | Đổi trả | Hạn 7 ngày, không vượt số lượng có thể yêu cầu | DTO, repository và service | DoiTra_Form; SauMua_Service.yeuCau | Có; xử lý kho/tiền thủ công |
| RT-11 | Địa chỉ mặc định | Duy trì một mặc định khi vẫn còn địa chỉ | Service/khóa đối tượng | DiaChiNguoiDung_Service.luu, xoa; D26 | Có; không gán constraint unique cho cờ boolean |

## 3.3 Phân luồng màn hình của ứng dụng

Điểm vào công khai là trang chủ, catalog và đăng nhập. Customer dùng phiên để đi giữa hồ sơ, địa chỉ, checkout, đơn và sau mua. Admin dùng điểm vào quản trị sau Form Login. Menu quản trị còn liên kết trực tiếp đến voucher, đánh giá, đổi trả và cấu hình tư vấn. Route quản trị và storefront chia theo quyền, kể cả những màn dùng chung template. Mỗi nhánh trong các hình biểu diễn một lựa chọn điều hướng thay vì trình tự bắt buộc.

![Hình 3.6. Điều hướng Guest](../assets/diagrams/nav-guest.png)

![Hình 3.7. Điều hướng Customer](../assets/diagrams/nav-customer.png)

![Hình 3.8. Điều hướng Admin](../assets/diagrams/nav-admin.png)

## 3.4 Màn hình của ứng dụng

Ảnh ghi nguồn theo lần chụp. Ảnh REPORT-01 dùng Chrome headless tại localhost với trang công khai. Khi chưa có ảnh hiện hành, nội dung dựa trên controller và template; ảnh checkpoint được ghi đúng mốc. Các template fragment lặp lại như header, footer, phân trang và KPI được mô tả trong màn sử dụng.

### MH-001. Trang chủ

**Truy cập:** `/` · Công khai. **Mục đích và tương tác:** Hero, nhóm sản phẩm, thẻ/đề xuất và điều hướng đến catalog hoặc chi tiết; khu vực có thể thiếu dữ liệu.

**Nguồn:** `src/main/resources/templates/home/index.html`. **Use case:** UC-001, UC-002.

![Hình 3.9. Trang chủ (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](../assets/screenshots/mh-001.png)

### MH-002. Danh sách sản phẩm

**Truy cập:** `/products` · Công khai. **Mục đích và tương tác:** Từ khóa, lọc nhóm/hãng/giá, sắp xếp, thẻ và phân trang; bộ lọc không khớp có trạng thái rỗng.

**Nguồn:** `src/main/resources/templates/product/list.html`. **Use case:** UC-001.

![Hình 3.10. Danh sách sản phẩm (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](../assets/screenshots/mh-002.png)

### MH-003. Chi tiết SKU

**Truy cập:** `/products/{slug}` · Công khai. **Mục đích và tương tác:** Ảnh, chọn biến thể, giá/tồn, nút giỏ, yêu thích, đánh giá; hết hàng hạn chế thêm; review lỗi có trạng thái riêng.

**Nguồn:** `src/main/resources/templates/product/detail.html`. **Use case:** UC-002, UC-015, UC-022, UC-023.

![Hình 3.11. Chi tiết SKU (checkpoint DATA-01 ngày 26/11/2026, không đồng nhất phiên REPORT-01)](../assets/screenshots/mh-003.png)

### MH-004. Đăng nhập

**Truy cập:** `/login` · Công khai. **Mục đích và tương tác:** Email, mật khẩu, nút gửi và liên kết reset; lỗi xác thực trả lại form; OAuth hiển thị theo cấu hình.

**Nguồn:** `src/main/resources/templates/auth/login.html`. **Use case:** UC-004, UC-006.

![Hình 3.12. Đăng nhập (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](../assets/screenshots/mh-004.png)

### MH-005. Đăng ký và xác minh

**Truy cập:** `/register` · Công khai. **Mục đích và tương tác:** Họ tên/email/mật khẩu và bước OTP khi có challenge; gửi lại/hủy, báo mã sai hoặc vấn đề Redis/SMTP.

**Nguồn:** `src/main/resources/templates/auth/register.html`. **Use case:** UC-003.

![Hình 3.13. Đăng ký và xác minh (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](../assets/screenshots/mh-005.png)

### MH-006. Quên mật khẩu

**Truy cập:** `/forgot-password` · Công khai. **Mục đích và tương tác:** Email có kiểu phù hợp và nút gửi; phản hồi chung khi yêu cầu tiếp nhận.

**Nguồn:** `src/main/resources/templates/auth/forgot-password.html`. **Use case:** UC-007.

![Hình 3.14. Quên mật khẩu (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](../assets/screenshots/mh-006.png)

### MH-007. Đặt lại mật khẩu

**Truy cập:** `/reset-password` · Công khai có token hợp lệ. **Mục đích và tương tác:** Mật khẩu và xác nhận; token hết hạn/sai chuyển trạng thái lỗi, thành công về login.

**Nguồn:** `src/main/resources/templates/auth/reset-password.html`. **Use case:** UC-008.

[CẦN BỔ SUNG: ảnh thật MH-007 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-008. Bảo mật tài khoản

**Truy cập:** `/account/security` · Customer. **Mục đích và tương tác:** Danh sách phương thức, xác thực lại, thay mật khẩu hoặc liên kết/gỡ; thao tác lỗi giữ thông báo.

**Nguồn:** `src/main/resources/templates/auth/security.html`. **Use case:** UC-009, UC-010, UC-011.

[CẦN BỔ SUNG: ảnh thật MH-008 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-009. Hồ sơ

**Truy cập:** `/account` · Customer. **Mục đích và tương tác:** Form tên và SĐT, điều hướng sổ địa chỉ/bảo mật; validation hiển thị tại form.

**Nguồn:** `src/main/resources/templates/auth/account.html`. **Use case:** UC-012.

[CẦN BỔ SUNG: ảnh thật MH-009 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-010. Sổ địa chỉ

**Truy cập:** `/account/addresses` · Customer. **Mục đích và tương tác:** Danh sách, cờ mặc định, thêm/sửa/xóa; quay checkout theo nguồn hợp lệ.

**Nguồn:** `src/main/resources/templates/auth/addresses.html`. **Use case:** UC-013, UC-014.

[CẦN BỔ SUNG: ảnh thật MH-010 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-011. Form địa chỉ

**Truy cập:** `/account/addresses/new hoặc /{id}/edit` · Customer. **Mục đích và tương tác:** Tên người nhận, điện thoại, địa chỉ, tùy chọn mặc định, lưu/hủy; báo lỗi nhập hoặc quyền.

**Nguồn:** `src/main/resources/templates/auth/address-form.html`. **Use case:** UC-013.

[CẦN BỔ SUNG: ảnh thật MH-011 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-012. Giỏ hàng

**Truy cập:** `/cart` · Công khai đọc; Guest/Customer ghi. **Mục đích và tương tác:** Dòng SKU, số lượng, giá, tổng và nút checkout; báo lỗi tồn, giỏ rỗng hướng về catalog.

**Nguồn:** `src/main/resources/templates/cart/index.html`. **Use case:** UC-015.

![Hình 3.15. Giỏ hàng (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](../assets/screenshots/mh-012.png)

### MH-013. Checkout

**Truy cập:** `/checkout` · Customer. **Mục đích và tương tác:** Địa chỉ, voucher, báo giá, lựa chọn trả tiền và nút đặt; thiếu địa chỉ dẫn tới thêm, báo giá lỗi hoặc giỏ rỗng có thông báo.

**Nguồn:** `src/main/resources/templates/order/checkout.html`. **Use case:** UC-016, UC-017, UC-018.

[CẦN BỔ SUNG: ảnh thật MH-013 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-014. Lịch sử và bảng đơn

**Truy cập:** `/orders hoặc /admin/orders` · Customer hoặc Admin theo route. **Mục đích và tương tác:** Danh sách, trạng thái và liên kết chi tiết; bố cục quản trị bổ sung tổng hợp, danh sách rỗng có thông báo.

**Nguồn:** `src/main/resources/templates/order/list.html`. **Use case:** UC-020, UC-031.

[CẦN BỔ SUNG: ảnh thật MH-014 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-015. Chi tiết đơn

**Truy cập:** `/orders/{id} hoặc /admin/orders/{id}` · Customer sở hữu hoặc Admin theo route. **Mục đích và tương tác:** Snapshot, dòng hàng, thanh toán và nút theo trạng thái/quyền; ID ngoài phạm vi trả 404.

**Nguồn:** `src/main/resources/templates/order/detail.html`. **Use case:** UC-019, UC-020, UC-021, UC-023, UC-025, UC-031.

[CẦN BỔ SUNG: ảnh thật MH-015 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-016. Thanh toán mô phỏng

**Truy cập:** `/payment/momo/mock/{id}` · Customer sở hữu, mock bật. **Mục đích và tương tác:** Biểu mẫu kết quả mô phỏng theo attempt; không dùng để thu tiền thật.

**Nguồn:** `src/main/resources/templates/order/momo-mock.html`. **Use case:** UC-018, UC-019.

[CẦN BỔ SUNG: ảnh thật MH-016 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-017. Trở về từ MoMo

**Truy cập:** `/payment/momo/return` · Công khai. **Mục đích và tương tác:** Thông báo quay về công khai và liên kết điều hướng; dữ liệu redirect chỉ để hiển thị.

**Nguồn:** `src/main/resources/templates/order/momo-return.html`. **Use case:** UC-019.

[CẦN BỔ SUNG: ảnh thật MH-017 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-018. Wishlist

**Truy cập:** `/account/wishlist` · Customer. **Mục đích và tương tác:** Thẻ sản phẩm đã lưu, bỏ mục, trạng thái rỗng và liên kết catalog.

**Nguồn:** `src/main/resources/templates/auth/wishlist.html`. **Use case:** UC-022.

[CẦN BỔ SUNG: ảnh thật MH-018 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-019. Form đánh giá

**Truy cập:** `/orders/items/{id}/review` · Customer đủ điều kiện. **Mục đích và tương tác:** Sao, bình luận và trạng thái bản hiện tại; trùng, xung đột phiên bản hoặc kho lỗi có phản hồi.

**Nguồn:** `src/main/resources/templates/order/review.html`. **Use case:** UC-023, UC-024.

[CẦN BỔ SUNG: ảnh thật MH-019 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-020. Form đổi trả

**Truy cập:** `/orders/{id}/returns/new` · Customer sở hữu. **Mục đích và tương tác:** Chọn dòng hàng, số lượng và lý do; giới hạn lượng, hạn và quyền; lỗi giữ form.

**Nguồn:** `src/main/resources/templates/return/form.html`. **Use case:** UC-025.

[CẦN BỔ SUNG: ảnh thật MH-020 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-021. Danh sách đổi trả

**Truy cập:** `/account/returns hoặc /admin/returns` · Customer hoặc Admin theo route. **Mục đích và tương tác:** Danh sách yêu cầu, trạng thái, link chi tiết; phạm vi theo vai trò.

**Nguồn:** `src/main/resources/templates/return/list.html`. **Use case:** UC-026, UC-037.

[CẦN BỔ SUNG: ảnh thật MH-021 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-022. Chi tiết đổi trả

**Truy cập:** `/account/returns/{id} hoặc /admin/returns/{id}` · Customer sở hữu hoặc Admin. **Mục đích và tương tác:** Lý do, mục trả, số lượng, trạng thái; phía Admin có thao tác chuyển khi hợp lệ.

**Nguồn:** `src/main/resources/templates/return/detail.html`. **Use case:** UC-026, UC-037.

[CẦN BỔ SUNG: ảnh thật MH-022 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-023. Bảng catalog

**Truy cập:** `/admin/catalog/{section}` · Admin. **Mục đích và tương tác:** Tab nhóm, bản ghi, trạng thái và tạo/sửa/xóa; lỗi tham chiếu dùng flash.

**Nguồn:** `src/main/resources/templates/admin/catalog/list.html`. **Use case:** UC-027, UC-028.

[CẦN BỔ SUNG: ảnh thật MH-023 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-024. Form catalog

**Truy cập:** `/admin/catalog/{section}/new hoặc /{id}/edit` · Admin. **Mục đích và tương tác:** Tên, slug và dữ liệu tùy loại; lỗi trùng slug hoặc FK giữ dữ liệu trên form.

**Nguồn:** `src/main/resources/templates/admin/catalog/form.html`. **Use case:** UC-027.

[CẦN BỔ SUNG: ảnh thật MH-024 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-025. Bảng SKU

**Truy cập:** `/admin/catalog/products/{productId}/variants` · Admin. **Mục đích và tương tác:** SKU, giá, tồn thực/giữ và trạng thái; mở form hoặc ngừng hoạt động.

**Nguồn:** `src/main/resources/templates/admin/variant/list.html`. **Use case:** UC-029, UC-030.

[CẦN BỔ SUNG: ảnh thật MH-025 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-026. Form SKU

**Truy cập:** `/admin/catalog/products/{productId}/variants/new hoặc /{variantId}/edit` · Admin. **Mục đích và tương tác:** SKU, giá, tồn, ảnh và trạng thái; sai ảnh, trùng, tồn dưới lượng giữ trả lỗi.

**Nguồn:** `src/main/resources/templates/admin/variant/form.html`. **Use case:** UC-029.

[CẦN BỔ SUNG: ảnh thật MH-026 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-027. Tài khoản quản trị

**Truy cập:** `/admin/users` · Admin. **Mục đích và tương tác:** Tìm, lọc/trang, vai trò, kích hoạt và khóa/mở; thao tác có phản hồi.

**Nguồn:** `src/main/resources/templates/admin/user/list.html`. **Use case:** UC-032, UC-033.

[CẦN BỔ SUNG: ảnh thật MH-027 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-028. Chi tiết tài khoản quản trị

**Truy cập:** `/admin/users/{id}` · Admin. **Mục đích và tương tác:** Thông tin tài khoản, phương thức và lý do hỗ trợ reset; chỉ Admin có quyền.

**Nguồn:** `src/main/resources/templates/admin/user/detail.html`. **Use case:** UC-033.

[CẦN BỔ SUNG: ảnh thật MH-028 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-029. Danh sách voucher

**Truy cập:** `/admin/vouchers` · Admin. **Mục đích và tương tác:** Mã, loại, mức, hạn, trạng thái và thủ tục xóa; voucher đã có lịch sử được giữ.

**Nguồn:** `src/main/resources/templates/admin/voucher/list.html`. **Use case:** UC-034, UC-035.

[CẦN BỔ SUNG: ảnh thật MH-029 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-030. Form voucher

**Truy cập:** `/admin/vouchers/new hoặc /{id}/edit` · Admin. **Mục đích và tương tác:** Mã, loại, giá trị, ngưỡng, trần, lượt, cửa sổ UTC; lỗi không lưu.

**Nguồn:** `src/main/resources/templates/admin/voucher/form.html`. **Use case:** UC-034.

[CẦN BỔ SUNG: ảnh thật MH-030 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-031. Duyệt đánh giá

**Truy cập:** `/admin/reviews` · Admin. **Mục đích và tương tác:** Bộ lọc, trang, sản phẩm, sao, trạng thái, thao tác duyệt/ẩn; phân biệt rỗng và không tải được.

**Nguồn:** `src/main/resources/templates/admin/user/reviews.html`. **Use case:** UC-036.

[CẦN BỔ SUNG: ảnh thật MH-031 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-032. Dashboard

**Truy cập:** `/admin/dashboard` · Admin. **Mục đích và tương tác:** Bộ lọc kỳ/ngưỡng, KPI, biểu đồ, bảng và đơn gần đây; phần review báo không khả dụng khi Mongo lỗi.

**Nguồn:** `src/main/resources/templates/admin/dashboard.html`. **Use case:** UC-038.

![Hình 3.16. Dashboard (checkpoint UI-01C ngày 26/11/2026, không đồng nhất phiên REPORT-01)](../assets/screenshots/mh-032.png)

### MH-033. Tra cứu FAQ và chat

**Truy cập:** `/chat` · Công khai. **Mục đích và tương tác:** Form câu hỏi, nguồn và kết quả; hiển thị chế độ hoặc phản hồi khi không đủ dữ liệu.

**Nguồn:** `src/main/resources/templates/TuVanDa.html`. **Use case:** UC-039.

![Hình 3.17. Tra cứu FAQ và chat (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](../assets/screenshots/mh-033.png)

### MH-034. Biểu mẫu tư vấn da

**Truy cập:** `/tu-van-da` · Công khai. **Mục đích và tương tác:** Trường hồ sơ da, mục tiêu, nút tư vấn; dữ liệu thiếu/lỗi tích hợp có phản hồi.

**Nguồn:** `src/main/resources/templates/chat/TuVanDa.html`. **Use case:** UC-041.

![Hình 3.18. Biểu mẫu tư vấn da (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](../assets/screenshots/mh-034.png)

### MH-035. Quản trị nguồn tư vấn

**Truy cập:** `/admin/ai` · Admin. **Mục đích và tương tác:** Trạng thái tích hợp/chỉ mục và thao tác nạp lại có bảo vệ quyền; hiển thị kết quả.

**Nguồn:** `src/main/resources/templates/admin/chat/index.html`. **Use case:** UC-040.

[CẦN BỔ SUNG: ảnh thật MH-035 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

### MH-036. Trang lỗi

**Truy cập:** `Qua HTTP error dispatch` · Theo request. **Mục đích và tương tác:** Thông điệp an toàn, hướng dẫn quay lại hoặc tiếp tục; không đưa stack trace vào giao diện.

**Nguồn:** `src/main/resources/templates/error/{400,403,404,409,413,429,500}; error.html`. **Use case:** UC-004, UC-015, UC-019, UC-020, UC-023, UC-029.

[CẦN BỔ SUNG: ảnh thật MH-036 ở phiên nghiệm thu với điều kiện truy cập tương ứng.]

## 3.5 Kiểm thử chức năng ứng dụng

### 3.5.1 Những yêu cầu về tài nguyên cho kiểm thử ứng dụng

#### 3.5.1.1 Phần cứng

Phiên kiểm tài liệu thấy 12 bộ xử lý logic từ biến môi trường Windows. Truy vấn WMI CPU/RAM bị từ chối quyền. [CẦN BỔ SUNG: tên CPU, RAM và dung lượng của máy dùng nghiệm thu nếu mẫu bắt buộc.] Thông tin môi trường chạy được ghi để tái lập. Dự án chưa đo cấu hình phần cứng tối thiểu.

#### 3.5.1.2 Phần mềm

Lượt REPORT-01 chạy Windows build 26300, Temurin 21.0.13+9 và Maven 3.9.11, Boot 3.5.16. Test mặc định dùng JUnit/Spring Test và cấu hình test trong repo. Suite tùy môi trường được bỏ qua ở lượt này. Đọc metadata MariaDB local và chụp Chrome headless là hai phép thử riêng, không ghi dữ liệu nghiệp vụ.

Lệnh Maven offline dùng cache workspace `target/auth-03-maven`. Lượt đầu Maven nhận Java 17 và dừng trước khi thực thi test do class file 65. Sau khi đặt JAVA_HOME đúng JDK 21, `mvn -o -B -ntp -Dmaven.repo.local=target/auth-03-maven test` chạy 305 ca gồm 243 đạt, 0 lỗi/thất bại và 62 bỏ qua. Lệnh package tương ứng với `-DskipTests` thành công [10].

### 3.5.2 Danh sách các tình huống để kiểm tra ứng dụng

**Danh mục tình huống báo cáo:** 57 ca, gồm 42 NOT RUN, 4 BLOCKED, 10 PASS lịch sử (2 ca mock) và 1 PASS mới. Các mã REPORT-01 độc lập với mã gốc P10. Thuộc phạm vi PASS mới chỉ có smoke GET; các luồng POST và quyền sở hữu chưa chạy lại bằng kịch bản thủ công trong đợt soạn. Bộ Maven và kết quả fixture nguồn ghi riêng.

#### TC-001

**Bảng 3.40. Chi tiết TC-001**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-004 / UC-001 |
| Mục tiêu | Xem và lọc catalog; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Catalog có thể truy cập công khai |
| Dữ liệu vào | Từ khóa, danh mục, thương hiệu, khoảng giá, sắp xếp, trang |
| Các bước | B1: Mở danh sách sản phẩm. B2: Chọn bộ lọc hoặc trang. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Danh sách và lựa chọn bộ lọc được hiển thị. Nhánh lỗi: B2: không có kết quả thì hiện trạng thái rỗng. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | CuaHang_MariaDb_Test (lớp liên quan) |

#### TC-002

**Bảng 3.41. Chi tiết TC-002**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-004 / UC-002 |
| Mục tiêu | Xem chi tiết và chọn SKU; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Có sản phẩm đang công khai |
| Dữ liệu vào | Slug, variant tùy chọn |
| Các bước | B1: Mở thẻ sản phẩm. B2: Chọn biến thể. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Chi tiết phản ánh SKU đang chọn. Nhánh lỗi: B1: slug không hợp lệ trả 404; B2: không còn tồn hiển thị hết hàng. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | CuaHang_MariaDb_Test (lớp liên quan) |

#### TC-003

**Bảng 3.42. Chi tiết TC-003**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-005 / UC-003 |
| Mục tiêu | Đăng ký bằng OTP; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên chưa đăng nhập; Redis và SMTP sẵn sàng khi thử thật |
| Dữ liệu vào | Họ tên, email, mật khẩu, OTP |
| Các bước | B1: Gửi thông tin đăng ký. B2: Nhập mã nhận được. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Tạo một tài khoản mới có email đã xác minh. Nhánh lỗi: B1: trùng email hoặc Redis/SMTP lỗi; B2: mã sai/hết hạn thì cho thử hoặc gửi lại theo giới hạn. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThuc_MariaDb_Test (lớp liên quan) |

#### TC-004

**Bảng 3.43. Chi tiết TC-004**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-005, FR-006 / UC-004 |
| Mục tiêu | Đăng nhập bằng mật khẩu; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Có tài khoản đang hoạt động |
| Dữ liệu vào | Email và mật khẩu |
| Các bước | B1: Mở form đăng nhập. B2: Gửi thông tin xác thực. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Customer vào storefront hoặc đích hợp lệ, Admin vào vùng quản trị. Nhánh lỗi: B2: sai mật khẩu hoặc tài khoản bị khóa thì không cấp phiên; lỗi gộp giỏ có phản hồi riêng. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThuc_MariaDb_Test,LoginRedirectTest (lớp liên quan) |

#### TC-005

**Bảng 3.44. Chi tiết TC-005**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-005 / UC-005 |
| Mục tiêu | Đăng xuất; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Đã có phiên xác thực |
| Dữ liệu vào | Yêu cầu POST kèm CSRF |
| Các bước | B1: Chọn đăng xuất. B2: Gửi yêu cầu với phiên hiện hành. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Các trang bảo vệ lại yêu cầu đăng nhập. Nhánh lỗi: B2: thiếu CSRF bị từ chối. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThuc_MariaDb_Test (lớp liên quan) |

#### TC-006

**Bảng 3.45. Chi tiết TC-006**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-005 / UC-006 |
| Mục tiêu | Đăng nhập Google hoặc GitHub; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Có cấu hình client của provider và email đã xác minh |
| Dữ liệu vào | Provider, consent, định danh provider |
| Các bước | B1: Chọn nhà cung cấp. B2: Đồng ý tại provider. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Đăng nhập bằng định danh đã liên kết hoặc tạo Customer hợp lệ. Nhánh lỗi: B2: email trùng chưa liên kết yêu cầu xác thực tài khoản cũ; thiếu email đã xác minh thì từ chối. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | OAuth2Callback_MariaDb_Test,OAuth2NguoiDungTest (lớp liên quan) |

#### TC-007

**Bảng 3.46. Chi tiết TC-007**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-005 / UC-007 |
| Mục tiêu | Yêu cầu khôi phục mật khẩu; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Có cấu hình hạ tầng xác thực để gửi thư thật |
| Dữ liệu vào | Email, địa chỉ nguồn của request |
| Các bước | B1: Mở form quên mật khẩu. B2: Gửi email. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Phản hồi chung và gửi link nếu tài khoản đủ điều kiện. Nhánh lỗi: B2: email không tồn tại hoặc không đủ điều kiện vẫn dùng phản hồi chung. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThucDaPhuongThuc_MariaDb_Test (lớp liên quan) |

#### TC-008

**Bảng 3.47. Chi tiết TC-008**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-005 / UC-008 |
| Mục tiêu | Đặt mật khẩu mới từ link; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Có link đã gửi và còn hiệu lực |
| Dữ liệu vào | Token, mật khẩu mới và xác nhận |
| Các bước | B1: Mở link. B2: Gửi mật khẩu mới. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Quay về đăng nhập bằng mật khẩu mới. Nhánh lỗi: B1 hoặc B2: token sai, hết hạn hoặc đã dùng bị từ chối. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThucDaPhuongThuc_MariaDb_Test (lớp liên quan) |

#### TC-009

**Bảng 3.48. Chi tiết TC-009**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-005 / UC-009 |
| Mục tiêu | Đổi hoặc thiết lập mật khẩu trong phiên; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Customer và bằng chứng xác thực theo phương thức hiện có |
| Dữ liệu vào | Mật khẩu mới, xác nhận, bằng chứng hiện hành |
| Các bước | B1: Mở Bảo mật. B2: Gửi yêu cầu đổi mật khẩu. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Mật khẩu mới có hiệu lực; phiên theo quy tắc thu hồi. Nhánh lỗi: B2: sai bằng chứng hoặc mật khẩu không hợp lệ thì báo lỗi. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThucDaPhuongThuc_MariaDb_Test (lớp liên quan) |

#### TC-010

**Bảng 3.49. Chi tiết TC-010**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-005 / UC-010 |
| Mục tiêu | Liên kết danh tính OAuth; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Customer và phương thức hiện có để xác thực lại |
| Dữ liệu vào | Provider, bằng chứng xác thực lại, xác nhận liên kết |
| Các bước | B1: Xác thực lại và chọn provider. B2: Hoàn tất provider và xác nhận POST. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Provider được liên kết với tài khoản hiện tại. Nhánh lỗi: B2: callback sai phiên, danh tính đã thuộc người khác hoặc thiếu proof thì từ chối. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | OAuth2Callback_MariaDb_Test,XacThucDaPhuongThuc_MariaDb_Test (lớp liên quan) |

#### TC-011

**Bảng 3.50. Chi tiết TC-011**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-005 / UC-011 |
| Mục tiêu | Gỡ danh tính OAuth; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Đã liên kết provider và có xác thực lại hợp lệ |
| Dữ liệu vào | Provider cần gỡ |
| Các bước | B1: Mở mục phương thức đăng nhập. B2: Xác nhận gỡ liên kết. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Danh tính được gỡ và vẫn còn phương thức vào tài khoản. Nhánh lỗi: B2: từ chối khi đây là phương thức đăng nhập cuối hoặc thiếu proof. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThucDaPhuongThuc_MariaDb_Test (lớp liên quan) |

#### TC-012

**Bảng 3.51. Chi tiết TC-012**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-020 / UC-012 |
| Mục tiêu | Xem và cập nhật hồ sơ; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Customer hoạt động |
| Dữ liệu vào | Họ tên, số điện thoại tùy chọn |
| Các bước | B1: Mở hồ sơ. B2: Gửi thông tin thay đổi. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Trang hồ sơ phản ánh dữ liệu mới. Nhánh lỗi: B2: form sai hiển thị lỗi; vai trò/trạng thái không hợp lệ bị từ chối. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThuc_MariaDb_Test (lớp liên quan) |

#### TC-013

**Bảng 3.52. Chi tiết TC-013**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-020 / UC-013 |
| Mục tiêu | Lưu địa chỉ giao hàng; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Customer |
| Dữ liệu vào | Tên nhận, số điện thoại, địa chỉ, cờ mặc định |
| Các bước | B1: Chọn thêm hoặc sửa địa chỉ. B2: Lưu địa chỉ. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Có địa chỉ chọn được ở checkout. Nhánh lỗi: B2: dữ liệu sai giữ form; địa chỉ không thuộc phiên không được sửa. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThuc_MariaDb_Test (lớp liên quan) |

#### TC-014

**Bảng 3.53. Chi tiết TC-014**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-020 / UC-014 |
| Mục tiêu | Xóa địa chỉ; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Địa chỉ thuộc Customer |
| Dữ liệu vào | ID địa chỉ |
| Các bước | B1: Mở sổ địa chỉ. B2: Gửi thao tác xóa. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Danh sách địa chỉ cập nhật. Nhánh lỗi: B2: ID không thuộc phiên trả lỗi không tìm thấy. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThuc_MariaDb_Test (lớp liên quan) |

#### TC-015

**Bảng 3.54. Chi tiết TC-015**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-006 / UC-015 |
| Mục tiêu | Quản lý giỏ hàng; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Có SKU hoạt động để thêm |
| Dữ liệu vào | SKU, số lượng, CSRF |
| Các bước | B1: Thêm SKU từ trang sản phẩm. B2: Đổi số lượng hoặc xóa bằng số lượng 0. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Giỏ hiển thị số lượng đã chấp nhận. Nhánh lỗi: B1/B2: thiếu tồn hoặc tham số sai báo lỗi; giỏ rỗng có hướng về catalog. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | GioHangPagesTest,GioHangRepositoryTest (lớp liên quan) |

#### TC-016

**Bảng 3.55. Chi tiết TC-016**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-007, FR-012 / UC-016 |
| Mục tiêu | Tính lại báo giá và voucher; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Customer có mục giỏ để báo giá |
| Dữ liệu vào | Địa chỉ chọn, mã voucher tùy chọn |
| Các bước | B1: Mở checkout. B2: Gửi mã hoặc yêu cầu tính lại. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Hiện báo giá làm cơ sở xem trước. Nhánh lỗi: B2: voucher không hợp lệ hiển thị lý do; giá và tồn vẫn kiểm lại khi đặt. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | CheckoutPagesTest,ShippingFeePolicyTest (lớp liên quan) |

#### TC-017

**Bảng 3.56. Chi tiết TC-017**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-007, FR-008, FR-012 / UC-017 |
| Mục tiêu | Đặt đơn COD; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Giỏ có hàng đủ tồn, địa chỉ thuộc Customer |
| Dữ liệu vào | ID địa chỉ, voucher tùy chọn, lựa chọn COD |
| Các bước | B1: Kiểm tra giỏ và địa chỉ trên checkout. B2: Xác nhận đặt COD. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Đơn chờ xác nhận, thanh toán UNPAID. Nhánh lỗi: B2: thiếu tồn, địa chỉ sai hoặc voucher hết lượt thì rollback. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | DonHangCOD_MariaDb_Test (lớp liên quan) |

#### TC-018

**Bảng 3.57. Chi tiết TC-018**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-007, FR-009, FR-010 / UC-018 |
| Mục tiêu | Khởi tạo và thử lại MoMo; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | MoMo được bật, giỏ và địa chỉ hợp lệ hoặc đơn mình được thử lại |
| Dữ liệu vào | Địa chỉ, giỏ, voucher hoặc ID đơn |
| Các bước | B1: Chọn MoMo và xác nhận. B2: Mở điểm thanh toán hoặc bấm thử lại khi đủ điều kiện. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Có URL thanh toán và tồn giữ theo trạng thái. Nhánh lỗi: B1: hết tồn hoặc tính năng tắt; B2: cổng chưa rõ thì giữ để đối soát. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | Momo_MariaDb_Test (lớp liên quan) |

#### TC-019

**Bảng 3.58. Chi tiết TC-019**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-009, FR-010 / UC-019 |
| Mục tiêu | Xử lý IPN và đối soát MoMo; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Có attempt tương ứng với đơn và kênh đã cấu hình |
| Dữ liệu vào | Payload có chữ ký hoặc ID đơn đối soát |
| Các bước | B1: Gửi thông báo hoặc yêu cầu truy vấn trạng thái. B2: Cung cấp kết quả tham chiếu và số tiền. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Đơn và thanh toán cập nhật theo kết quả tin cậy. Nhánh lỗi: B1: chữ ký sai bị từ chối; B2: lặp, sai số tiền và thành công muộn xử lý riêng. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | Momo_MariaDb_Test,MomoHttpContractTest (lớp liên quan) |

#### TC-020

**Bảng 3.59. Chi tiết TC-020**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-013 / UC-020 |
| Mục tiêu | Xem lịch sử và chi tiết đơn; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Customer |
| Dữ liệu vào | ID đơn nếu xem chi tiết |
| Các bước | B1: Mở lịch sử. B2: Chọn đơn. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Hiển thị đúng đơn và thao tác được phép. Nhánh lỗi: B2: ID của người khác hoặc không tồn tại trả 404. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | DonHangCOD_MariaDb_Test (lớp liên quan) |

#### TC-021

**Bảng 3.60. Chi tiết TC-021**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-015 / UC-021 |
| Mục tiêu | Hủy đơn của mình; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Customer có đơn thuộc sở hữu |
| Dữ liệu vào | ID đơn |
| Các bước | B1: Mở đơn và xem khả năng hủy. B2: Gửi xác nhận hủy. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Đơn chuyển trạng thái hủy nếu hợp lệ. Nhánh lỗi: B2: đơn người khác trả 404; đã đóng gói hoặc trạng thái không cho phép thì bị chặn. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | DonHangCOD_MariaDb_Test (lớp liên quan) |

#### TC-022

**Bảng 3.61. Chi tiết TC-022**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-016 / UC-022 |
| Mục tiêu | Quản lý danh sách yêu thích; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Customer |
| Dữ liệu vào | ID sản phẩm, hành động thêm hoặc bỏ |
| Các bước | B1: Chọn yêu thích trên sản phẩm. B2: Mở wishlist hoặc chọn bỏ. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Danh sách hiện mục còn lưu. Nhánh lỗi: B1: sản phẩm không hợp lệ không được lưu; danh sách rỗng hiển thị chỉ dẫn. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | SauMua_MariaDb_Test (lớp liên quan) |

#### TC-023

**Bảng 3.62. Chi tiết TC-023**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-016 / UC-023 |
| Mục tiêu | Tạo đánh giá dòng hàng; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Chủ dòng hàng và đơn đã DELIVERED |
| Dữ liệu vào | ID dòng hàng, sao, bình luận |
| Các bước | B1: Mở biểu mẫu từ đơn. B2: Gửi sao và bình luận. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Đánh giá của dòng hàng được ghi. Nhánh lỗi: B2: trùng dòng đơn, trạng thái sai hoặc Mongo bận thì thông báo lỗi. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | SauMua_MongoDanhGia_Test,MongoDanhGia_Store_Test (lớp liên quan) |

#### TC-024

**Bảng 3.63. Chi tiết TC-024**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-016 / UC-024 |
| Mục tiêu | Sửa đánh giá đã gửi; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Đánh giá tồn tại và thuộc chủ dòng hàng đủ điều kiện |
| Dữ liệu vào | ID dòng, sao, nội dung, phiên bản theo form |
| Các bước | B1: Mở đánh giá hiện có. B2: Gửi chỉnh sửa. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Phiên bản đánh giá mới chờ duyệt. Nhánh lỗi: B2: phiên bản cũ hoặc kho lỗi thì không ghi đè. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | SauMua_MongoDanhGia_Test (lớp liên quan) |

#### TC-025

**Bảng 3.64. Chi tiết TC-025**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-017 / UC-025 |
| Mục tiêu | Gửi yêu cầu đổi trả; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Đơn thuộc Customer, đã giao và còn hạn |
| Dữ liệu vào | ID đơn, dòng hàng, lượng đề nghị, lý do |
| Các bước | B1: Mở form đổi trả. B2: Gửi các mục cần đổi trả. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Yêu cầu được tạo để Admin xử lý. Nhánh lỗi: B1/B2: quá hạn hoặc số lượng không hợp lệ thì từ chối. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | SauMua_MariaDb_Test (lớp liên quan) |

#### TC-026

**Bảng 3.65. Chi tiết TC-026**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-017 / UC-026 |
| Mục tiêu | Theo dõi đổi trả; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Customer |
| Dữ liệu vào | ID yêu cầu tùy chọn |
| Các bước | B1: Mở danh sách đổi trả. B2: Chọn yêu cầu. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Customer biết tiến độ xử lý. Nhánh lỗi: B2: ID ngoài phạm vi sở hữu trả 404. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | SauMua_MariaDb_Test (lớp liên quan) |

#### TC-027

**Bảng 3.66. Chi tiết TC-027**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-002 / UC-027 |
| Mục tiêu | Lưu danh mục, thương hiệu và sản phẩm; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin; tham chiếu hợp lệ khi sửa sản phẩm |
| Dữ liệu vào | Section, tên, slug, trạng thái và dữ liệu đặc thù |
| Các bước | B1: Chọn nhóm và thao tác tạo hoặc sửa. B2: Gửi dữ liệu. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Danh sách quản trị phản ánh bản ghi mới. Nhánh lỗi: B2: slug trùng hoặc tham chiếu lỗi thì giữ form. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | DanhMucSanPhamThuongHieu_MariaDb_Test,AdminCatalogSecurityTest (lớp liên quan) |

#### TC-028

**Bảng 3.67. Chi tiết TC-028**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-002 / UC-028 |
| Mục tiêu | Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin và bản ghi tồn tại |
| Dữ liệu vào | Nhóm, ID |
| Các bước | B1: Mở danh sách quản trị. B2: Xác nhận thao tác xóa. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Catalog công khai cập nhật tương ứng. Nhánh lỗi: B2: nhóm có sản phẩm tham chiếu bị từ chối xóa. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | DanhMucSanPhamThuongHieu_MariaDb_Test (lớp liên quan) |

#### TC-029

**Bảng 3.68. Chi tiết TC-029**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-003 / UC-029 |
| Mục tiêu | Lưu SKU, giá, tồn và ảnh; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin và sản phẩm tồn tại |
| Dữ liệu vào | SKU, giá, tồn, ảnh tùy chọn, trạng thái và dữ liệu biến thể |
| Các bước | B1: Mở danh sách và biểu mẫu SKU. B2: Gửi dữ liệu và ảnh. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | SKU hợp lệ hiển thị theo trạng thái. Nhánh lỗi: B2: ảnh sai định dạng, tồn thấp hơn lượng giữ hoặc trùng SKU trả lỗi. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | BienTheSanPham_MariaDb_Test (lớp liên quan) |

#### TC-030

**Bảng 3.69. Chi tiết TC-030**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-003 / UC-030 |
| Mục tiêu | Ngừng hoạt động SKU; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin, SKU thuộc sản phẩm |
| Dữ liệu vào | ID sản phẩm và SKU |
| Các bước | B1: Mở danh sách SKU của sản phẩm. B2: Chọn ngừng hoạt động. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | SKU dừng bán và giữ dữ liệu lịch sử. Nhánh lỗi: B2: SKU không thuộc sản phẩm hoặc điều kiện tồn giữ không cho phép thì từ chối. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | BienTheSanPham_MariaDb_Test (lớp liên quan) |

#### TC-031

**Bảng 3.70. Chi tiết TC-031**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-011 / UC-031 |
| Mục tiêu | Xử lý đơn và xác nhận thu tiền; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin; có đơn đang xử lý |
| Dữ liệu vào | ID đơn và trạng thái đích |
| Các bước | B1: Mở danh sách và chọn đơn. B2: Xác nhận trạng thái hoặc giao hàng và thu tiền COD. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Đơn tiến theo trạng thái đúng; COD được ghi PAID khi thu. Nhánh lỗi: B2: nhảy bước hoặc thao tác đơn đang chờ thanh toán không hợp lệ thì từ chối. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | DonHangCOD_MariaDb_Test,Momo_MariaDb_Test (lớp liên quan) |

#### TC-032

**Bảng 3.71. Chi tiết TC-032**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-021 / UC-032 |
| Mục tiêu | Khóa hoặc mở tài khoản; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin và bản ghi đích tồn tại |
| Dữ liệu vào | ID tài khoản, cờ kích hoạt |
| Các bước | B1: Tìm tài khoản trong danh sách. B2: Gửi thao tác khóa hoặc mở. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Tài khoản đích cập nhật trạng thái. Nhánh lỗi: B2: Admin tự khóa hoặc phiên Admin lỗi thời thì bị chặn. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThuc_MariaDb_Test,AdminServiceMethodSecurityTest (lớp liên quan) |

#### TC-033

**Bảng 3.72. Chi tiết TC-033**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-021 / UC-033 |
| Mục tiêu | Yêu cầu gửi link hỗ trợ mật khẩu; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin, Customer đích đủ điều kiện |
| Dữ liệu vào | ID tài khoản, lý do hỗ trợ |
| Các bước | B1: Mở chi tiết tài khoản. B2: Gửi yêu cầu với lý do. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Link được gửi khi điều kiện và SMTP cho phép. Nhánh lỗi: B2: tài khoản không đủ điều kiện hoặc SMTP lỗi có phản hồi. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | XacThucDaPhuongThuc_MariaDb_Test (lớp liên quan) |

#### TC-034

**Bảng 3.73. Chi tiết TC-034**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-012 / UC-034 |
| Mục tiêu | Tạo, sửa và ngừng voucher; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin |
| Dữ liệu vào | Mã, loại, mức, ngưỡng, trần, thời hạn, lượt, trạng thái |
| Các bước | B1: Mở biểu mẫu. B2: Gửi thông tin voucher. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Voucher hợp lệ được lưu. Nhánh lỗi: B2: lỗi trùng, giá trị, khoảng thời gian hoặc giới hạn thì giữ form. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | PhieuGiamGia_MariaDb_Test (lớp liên quan) |

#### TC-035

**Bảng 3.74. Chi tiết TC-035**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-012 / UC-035 |
| Mục tiêu | Xóa voucher chưa có lịch sử; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin; voucher tồn tại |
| Dữ liệu vào | ID voucher |
| Các bước | B1: Xem mục voucher. B2: Xác nhận xóa. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Voucher chưa có lịch sử được xóa. Nhánh lỗi: B2: có lịch sử hoặc tham chiếu thì từ chối. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | PhieuGiamGia_MariaDb_Test (lớp liên quan) |

#### TC-036

**Bảng 3.75. Chi tiết TC-036**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-016 / UC-036 |
| Mục tiêu | Duyệt hoặc ẩn đánh giá; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin; kho review khả dụng |
| Dữ liệu vào | ID document, cờ hiển thị và phiên bản |
| Các bước | B1: Lọc danh sách đánh giá. B2: Chọn duyệt hoặc ẩn. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Đánh giá đã duyệt có thể hiển thị công khai. Nhánh lỗi: B2: phiên bản cũ hoặc Mongo không sẵn sàng thì hiện lỗi. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | SauMua_MongoDanhGia_Test,AdminDanhGiaPagesTest (lớp liên quan) |

#### TC-037

**Bảng 3.76. Chi tiết TC-037**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-017 / UC-037 |
| Mục tiêu | Xử lý yêu cầu đổi trả; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin; yêu cầu tồn tại |
| Dữ liệu vào | ID yêu cầu, trạng thái đích |
| Các bước | B1: Mở yêu cầu cụ thể. B2: Xác nhận quyết định hoặc tiến độ. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Customer theo dõi trạng thái mới. Nhánh lỗi: B2: chuyển trạng thái sai bị từ chối. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | SauMua_MariaDb_Test (lớp liên quan) |

#### TC-038

**Bảng 3.77. Chi tiết TC-038**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-014 / UC-038 |
| Mục tiêu | Xem thống kê theo kỳ; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin |
| Dữ liệu vào | Khoảng ngày và ngưỡng tồn |
| Các bước | B1: Mở dashboard. B2: Đổi kỳ hoặc ngưỡng. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Hiển thị KPI từ dữ liệu hợp lệ. Nhánh lỗi: B2: bộ lọc sai kèm phản hồi; Mongo lỗi thì phần review unavailable. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | ThongKe_MariaDb_Test,ThongKeServiceTest (lớp liên quan) |

#### TC-039

**Bảng 3.78. Chi tiết TC-039**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-018 / UC-039 |
| Mục tiêu | Tra cứu FAQ và hỏi trợ lý catalog; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Catalog/FAQ có nguồn; tùy chọn RAG đã bật nếu dùng |
| Dữ liệu vào | Câu hỏi văn bản |
| Các bước | B1: Mở trang tư vấn. B2: Gửi câu hỏi. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Câu trả lời gắn nguồn hoặc thông báo thiếu thông tin. Nhánh lỗi: B2: dữ liệu không đủ hoặc AI không khả dụng thì dùng fallback phù hợp. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | TuVanFaq_MariaDb_Test,TuVanRag_MariaDb_Test (lớp liên quan) |

#### TC-040

**Bảng 3.79. Chi tiết TC-040**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-018 / UC-040 |
| Mục tiêu | Nạp lại nguồn tư vấn; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Phiên Admin; RAG bật nếu nạp vector |
| Dữ liệu vào | Yêu cầu nạp lại |
| Các bước | B1: Mở quản trị tư vấn. B2: Chọn nạp lại. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Trạng thái nạp lại được phản ánh. Nhánh lỗi: B2: tắt RAG hoặc provider lỗi thì không khẳng định chỉ mục mới thành công. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | TuVanRag_MariaDb_Test (lớp liên quan) |

#### TC-041

**Bảng 3.80. Chi tiết TC-041**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-022 / UC-041 |
| Mục tiêu | Gửi biểu mẫu tư vấn da; kiểm luồng hợp lệ và biên lỗi ghi tại UC. |
| Tiền điều kiện | Biểu mẫu có dữ liệu hợp lệ; cần provider để xếp hạng khi có ứng viên |
| Dữ liệu vào | Loại da, vấn đề, độ nhạy cảm, nhu cầu |
| Các bước | B1: Mở biểu mẫu tư vấn da. B2: Gửi thông tin. Lặp với điều kiện ngoại lệ. |
| Kỳ vọng | Hiển thị kết quả từ bản ghi sản phẩm hoặc phản hồi thiếu dữ liệu. Nhánh lỗi: B2: không có ứng viên thì phản hồi theo catalog; lỗi provider hoặc dạng kết quả sai thì hiện lỗi. |
| Thực tế | Chưa thu kết quả của ca thủ công này. |
| Trạng thái | NOT RUN |
| Bằng chứng | TuVanDaControllerTest,TuVanDaServiceTest (lớp liên quan) |

#### TC-042

**Bảng 3.81. Chi tiết TC-042**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-006 / UC-004 |
| Mục tiêu | Gộp giỏ một lần |
| Tiền điều kiện | P10, Customer có giỏ; Guest có snapshot |
| Dữ liệu vào | Cùng SKU trong hai giỏ |
| Các bước | Thêm, đăng nhập, kiểm giỏ và nạp lại |
| Kỳ vọng | Gộp một lần |
| Thực tế | Gộp đúng một lần |
| Trạng thái | PASS lịch sử |
| Bằng chứng | P10 TC01 |

#### TC-043

**Bảng 3.82. Chi tiết TC-043**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-008 / UC-017 |
| Mục tiêu | Tranh SKU cuối |
| Tiền điều kiện | Hai Customer trong fixture |
| Dữ liệu vào | Tồn khả dụng 1 |
| Các bước | Đặt COD đồng thời |
| Kỳ vọng | Một đơn thành công |
| Thực tế | Một đơn, tồn 0; bên thua giữ giỏ |
| Trạng thái | PASS lịch sử |
| Bằng chứng | P10 TC03 |

#### TC-044

**Bảng 3.83. Chi tiết TC-044**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-012 / UC-016 |
| Mục tiêu | Biên miễn phí giao |
| Tiền điều kiện | Đơn fixture P10 |
| Dữ liệu vào | 510.000 đồng, 10% trần 20.000 |
| Các bước | Áp mã và so phí sau giảm |
| Kỳ vọng | Tổng 515.000 đồng |
| Thực tế | 515.000 đồng; test biên 499.999/500.000 |
| Trạng thái | PASS lịch sử |
| Bằng chứng | P10 TC12 |

#### TC-045

**Bảng 3.84. Chi tiết TC-045**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-013 / UC-020 |
| Mục tiêu | Giới hạn sở hữu |
| Tiền điều kiện | Hai Customer |
| Dữ liệu vào | ID đơn người khác |
| Các bước | Mở chi tiết và gửi hủy |
| Kỳ vọng | 404 |
| Thực tế | Cả hai trả 404 |
| Trạng thái | PASS lịch sử |
| Bằng chứng | P10 TC13 |

#### TC-046

**Bảng 3.85. Chi tiết TC-046**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-009 / UC-019 |
| Mục tiêu | IPN lặp trên mock |
| Tiền điều kiện | Attempt mock hợp lệ |
| Dữ liệu vào | Hai payload thành công giống nhau |
| Các bước | Gửi IPN hai lần |
| Kỳ vọng | Không chốt lặp |
| Thực tế | 204 qua cả hai; tồn và voucher đúng một lần |
| Trạng thái | PASS lịch sử mock |
| Bằng chứng | P10 TC07 |

#### TC-047

**Bảng 3.86. Chi tiết TC-047**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-010 / UC-019 |
| Mục tiêu | Cổng chưa rõ sau TTL |
| Tiền điều kiện | Đơn giữ tồn mock |
| Dữ liệu vào | Trạng thái chưa rõ rồi hết hạn |
| Các bước | Đối soát ở hai thời điểm |
| Kỳ vọng | Chưa rõ thì giữ; hết hạn thì giải phóng |
| Thực tế | Giữ rồi giải phóng khi mock xác nhận hết hạn |
| Trạng thái | PASS lịch sử mock |
| Bằng chứng | P10 TC09 |

#### TC-048

**Bảng 3.87. Chi tiết TC-048**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-017 / UC-025 |
| Mục tiêu | Đổi trả quá hạn |
| Tiền điều kiện | Fixture đã giao |
| Dữ liệu vào | Ngày thứ tám |
| Các bước | Gửi yêu cầu |
| Kỳ vọng | Từ chối |
| Thực tế | Hiện giới hạn 7 ngày |
| Trạng thái | PASS lịch sử |
| Bằng chứng | P10 TC16 |

#### TC-049

**Bảng 3.88. Chi tiết TC-049**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-003 / UC-029 |
| Mục tiêu | Sai MIME/phần mở rộng |
| Tiền điều kiện | Phiên Admin và SKU fixture |
| Dữ liệu vào | HTML tên .png; PNG tên .html |
| Các bước | Upload qua form |
| Kỳ vọng | Từ chối hai tổ hợp |
| Thực tế | Từ chối; ảnh hợp lệ có nosniff |
| Trạng thái | PASS lịch sử |
| Bằng chứng | P10 TC19 |

#### TC-050

**Bảng 3.89. Chi tiết TC-050**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-005 / UC-003 |
| Mục tiêu | OTP thực với SMTP/Redis |
| Tiền điều kiện | Redis/SMTP thật |
| Dữ liệu vào | Email fixture |
| Các bước | Gửi, nhận, nhập OTP |
| Kỳ vọng | Tạo CUSTOMER đã xác minh |
| Thực tế | Không có kết quả thật; Redis local lỗi ở AUTH-03 |
| Trạng thái | BLOCKED |
| Bằng chứng | AUTH-03 [8] |

#### TC-051

**Bảng 3.90. Chi tiết TC-051**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-005 / UC-006 |
| Mục tiêu | OAuth thật |
| Tiền điều kiện | Client OAuth và tài khoản test |
| Dữ liệu vào | Consent Google/GitHub |
| Các bước | Theo redirect và callback thật |
| Kỳ vọng | Customer có phiên, subject đúng |
| Thực tế | AUTH-03 chỉ có callback/HTTP mock và redirect đầu |
| Trạng thái | BLOCKED |
| Bằng chứng | AUTH-03 [8] |

#### TC-052

**Bảng 3.91. Chi tiết TC-052**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-009 / UC-018–UC-019 |
| Mục tiêu | Sandbox MoMo thật |
| Tiền điều kiện | Merchant và IPN HTTPS |
| Dữ liệu vào | Đơn fixture và trả kết quả thực |
| Các bước | Thanh toán, nhận IPN và đối soát |
| Kỳ vọng | Chốt sau xác minh |
| Thực tế | Thiếu merchant/IPN công khai |
| Trạng thái | BLOCKED |
| Bằng chứng | P10 [6] |

#### TC-053

**Bảng 3.92. Chi tiết TC-053**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-018 / UC-039 |
| Mục tiêu | RAG Ollama thật |
| Tiền điều kiện | Ollama/model đã nạp |
| Dữ liệu vào | Hỏi trong/ngoài dữ liệu |
| Các bước | Gửi câu hỏi và kiểm nguồn |
| Kỳ vọng | Trả lời có nguồn và từ chối ngoài phạm vi |
| Thực tế | P10 môi trường thiếu Ollama/model |
| Trạng thái | BLOCKED |
| Bằng chứng | P10 [6] |

#### TC-054

**Bảng 3.93. Chi tiết TC-054**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-004, FR-005, FR-006, FR-018, FR-022 / UC-001,UC-004,UC-015,UC-039,UC-041 |
| Mục tiêu | Smoke HTTP công khai |
| Tiền điều kiện | App loopback đang chạy |
| Dữ liệu vào | 8 đường dẫn GET |
| Các bước | GET từng trang, chụp viewport Chrome |
| Kỳ vọng | 200, ảnh tải được |
| Thực tế | 8/8 HTTP 200 và 8 ảnh tạo thành công |
| Trạng thái | PASS mới |
| Bằng chứng | REPORT-01 screenshots.json |

#### TC-055

**Bảng 3.94. Chi tiết TC-055**

| Trường | Nội dung |
| --- | --- |
| FR / UC | NFR-001 / UC-001 |
| Mục tiêu | Hiệu năng P95 |
| Tiền điều kiện | Fixture và kịch bản tải xác định |
| Dữ liệu vào | Catalog và bộ truy vấn lọc |
| Các bước | Đo phân phối độ trễ |
| Kỳ vọng | So với ngưỡng SRS |
| Thực tế | Chưa đo tải |
| Trạng thái | NOT RUN |
| Bằng chứng | Kế hoạch |

#### TC-056

**Bảng 3.95. Chi tiết TC-056**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-001 / UC-001–UC-002 |
| Mục tiêu | Catalog demo có thể tái tạo |
| Tiền điều kiện | Schema P10 riêng |
| Dữ liệu vào | Seed catalog demo |
| Các bước | Nạp hai lần và kiểm số lượng |
| Kỳ vọng | Không nhân bản dữ liệu |
| Thực tế | 31 sản phẩm, 32 SKU, 8 hãng, 6 nhóm, 1 voucher |
| Trạng thái | PASS lịch sử |
| Bằng chứng | P10 mục catalog |

#### TC-057

**Bảng 3.96. Chi tiết TC-057**

| Trường | Nội dung |
| --- | --- |
| FR / UC | FR-016 / UC-023,UC-024,UC-036 |
| Mục tiêu | Kho đánh giá và sự cố |
| Tiền điều kiện | Fixture SQL và Mongo riêng |
| Dữ liệu vào | Cùng dòng đơn, index chưa hợp lệ hoặc kho tắt |
| Các bước | Kiểm trùng và fallback |
| Kỳ vọng | Một đánh giá; báo unavailable khi cần |
| Thực tế | DATA-01 ghi nhận ràng buộc và phục hồi kho |
| Trạng thái | PASS lịch sử |
| Bằng chứng | DATA-01 [9] |
