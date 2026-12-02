# Kiểm toán schema MariaDB

**Mốc đối chiếu OOAD.** Checkout `main` tại `626c413`, nguồn ứng dụng `444e429`. Migration chính kết thúc ở V26, location vector tùy chọn kết thúc ở V25. V27 có trên ref `origin/main` tại `e4c7d3d`, với cùng nội dung đã đối chiếu ở `3cb40d5`. Số liệu bên dưới áp dụng cho checkout V26/V25. Hai cột OAuth V6 cùng CHECK/UNIQUE đã được thay bởi snapshot V26. Ba cột metadata vector native đã bị bỏ ở V25, còn bảng JSON V24 giữ chúng. [Kiểm kê lớp và bằng chứng theo tầng](ooad_class_inventory.md) · [Quy luật cấp ID](08_DATABASE_ID_GENERATION.md) · [CSV đang dùng](database_column_inventory.csv)

Phạm vi là bảng ứng dụng trong SQL do dự án quản lý. Mỗi hàng bên dưới có một bản ghi CSV cùng khóa (bảng, cột). CSV lưu đường dẫn đầy đủ tới các literal SQL, khai báo JPA, test, script, migration và ràng buộc. Số dòng SQL trỏ tới đầu literal. Dấu “?” nghĩa là chưa phân giải được luồng đó. ORM chỉ chứng minh ánh xạ, không chứng minh một giá trị được hiển thị hoặc ảnh hưởng quyết định. Không suy ra kết luận xóa từ số lần xuất hiện.


## nguoi_dung

**KEEP ở cấp bảng.** Đăng nhập, vai trò và thu hồi phiên. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:6. Màn hình của quy trình: src/main/resources/templates/auth/account.html.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_nguoi_dung · Khóa tài khoản | KEEP | QuanLySaoLuu_Service.java:91 / ? · ORM NguoiDung.java:11 · DB V1__khoi_tao_co_so_du_lieu.sql:6 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| email · Địa chỉ đăng nhập và nhận thư | KEEP | LuaChonQuanTri_Repository.java:35 / ? · ORM NguoiDung.java:17 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| mat_khau_bam · Hash BCrypt, có thể trống với OAuth | KEEP | ? / ? · ORM NguoiDung.java:20 · NguoiDungDetails_Service.java:21 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ho_ten · Tên dùng cho hồ sơ và hiển thị | KEEP | DanhGia_Repository.java:27 / ? · ORM NguoiDung.java:23 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| so_dien_thoai · Điện thoại liên hệ | KEEP | ? / ? · ORM NguoiDung.java:26 · NguoiDung_Service.java:76 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| vai_tro · Phân biệt Customer và Admin | KEEP | QuanLySaoLuu_Service.java:91 / ? · ORM NguoiDung.java:29 · DB V1__khoi_tao_co_so_du_lieu.sql:11 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| kich_hoat · Cho phép đăng nhập | KEEP | QuanLySaoLuu_Service.java:91 / ? · ORM NguoiDung.java:33 · DB V1__khoi_tao_co_so_du_lieu.sql:12 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ngay_tao · Mốc tạo tài khoản | KEEP | ThongKe_Repository.java:91 / ? · DB V16__ma_khach_hang_va_thanh_toan.sql:4 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| phien_ban_xac_thuc · Vô hiệu phiên cũ sau thay đổi bảo mật | KEEP | HoanTien_Repository.java:76 / ? · ORM NguoiDung.java:36 · DB V4__them_phien_ban_xac_thuc.sql:2 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ngay_xac_minh_email · Mốc xác minh để cho phép thao tác cần email tin cậy | KEEP | ThuQuangCao_Service.java:89 / ? · ORM NguoiDung.java:39 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_hien_thi · Mã nghiệp vụ hiển thị cho khách | KEEP | LuaChonQuanTri_Repository.java:35 / ? · ORM NguoiDung.java:14 · DB V16__ma_khach_hang_va_thanh_toan.sql:6 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |

## dia_chi_nguoi_dung

**KEEP ở cấp bảng.** Sổ địa chỉ và chọn nơi giao hàng. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:18. Màn hình của quy trình: src/main/resources/templates/auth/addresses.html. Khóa ngoại tới nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_dia_chi · Khóa địa chỉ | KEEP | ? / ? · ORM DiaChiNguoiDung.java:10 · DB V1__khoi_tao_co_so_du_lieu.sql:18 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_nguoi_dung · Chủ sở hữu địa chỉ | KEEP | ? / ? · ORM DiaChiNguoiDung.java:14 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ten_nguoi_nhan · Tên nhận hàng | KEEP | ? / ? · ORM DiaChiNguoiDung.java:17 · DonHang_Service.java:132 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| so_dien_thoai · Số liên lạc giao hàng | KEEP | ? / ? · ORM DiaChiNguoiDung.java:20 · DonHang_Service.java:132 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| dia_chi_chi_tiet · Địa chỉ đầy đủ để giao | KEEP | ? / ? · ORM DiaChiNguoiDung.java:23 · DonHang_Service.java:132 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| la_mac_dinh · Địa chỉ chọn ban đầu khi thanh toán | KEEP | ? / ? · ORM DiaChiNguoiDung.java:26 · DB V1__khoi_tao_co_so_du_lieu.sql:23 · DiaChiNguoiDung_Service.java:64 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |

## danh_muc

**KEEP ở cấp bảng.** Phân loại, lọc và tắt bán theo danh mục. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:29. Màn hình của quy trình: src/main/resources/templates/admin/catalog/list.html.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_danh_muc · Khóa nhóm hàng | KEEP | GioHang_Repository.java:22 / ? · ORM DanhMuc.java:10 · DB V1__khoi_tao_co_so_du_lieu.sql:29 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ten_danh_muc · Nhãn danh mục | KEEP | ThongKe_Repository.java:183 / ? · ORM DanhMuc.java:13 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| duong_dan · Slug điều hướng | KEEP | ? / ? · ORM MucDanhMucSanPhamThuongHieu.java:12 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| dang_hoat_dong · Quyền xuất hiện của danh mục và sản phẩm con | KEEP | TriThuc_Repository.java:24 / ? · ORM MucDanhMucSanPhamThuongHieu.java:15 · DB V1__khoi_tao_co_so_du_lieu.sql:32 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_hien_thi · Mã danh mục để tra cứu | KEEP | ? / ? · ORM MucDanhMucSanPhamThuongHieu.java:9 · DB V15__ma_nghiep_vu.sql:13 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |

## thuong_hieu

**KEEP ở cấp bảng.** Phân loại, lọc và tắt bán theo thương hiệu. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:37. Màn hình của quy trình: src/main/resources/templates/admin/catalog/list.html.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_thuong_hieu · Khóa thương hiệu | KEEP | GioHang_Repository.java:22 / ? · ORM ThuongHieu.java:10 · DB V1__khoi_tao_co_so_du_lieu.sql:37 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ten_thuong_hieu · Tên nhãn hàng | KEEP | ThongKe_Repository.java:253 / ? · ORM ThuongHieu.java:13 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| duong_dan · Slug điều hướng | KEEP | ? / ? · ORM MucDanhMucSanPhamThuongHieu.java:12 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| dang_hoat_dong · Quyền xuất hiện của thương hiệu và sản phẩm con | KEEP | TriThuc_Repository.java:24 / ? · ORM MucDanhMucSanPhamThuongHieu.java:15 · DB V1__khoi_tao_co_so_du_lieu.sql:40 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_hien_thi · Mã thương hiệu để tra cứu | KEEP | ? / ? · ORM MucDanhMucSanPhamThuongHieu.java:9 · DB V15__ma_nghiep_vu.sql:18 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |

## san_pham

**KEEP ở cấp bảng.** Trang chi tiết, catalog, thông tin công dụng và ảnh cha. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:45. Màn hình của quy trình: src/main/resources/templates/product/detail.html. Khóa ngoại tới danh_muc, thuong_hieu.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_san_pham · Khóa sản phẩm cha | KEEP | DanhGia_Repository.java:68 / ? · ORM SanPham.java:14 · DB V1__khoi_tao_co_so_du_lieu.sql:45 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_danh_muc · Nhóm hàng | KEEP | GioHang_Repository.java:22 / ? · ORM SanPham.java:35 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_thuong_hieu · Thương hiệu sở hữu | KEEP | GioHang_Repository.java:22 / ? · ORM SanPham.java:39 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ten_san_pham · Tên thương mại | KEEP | DanhGia_Repository.java:68 / ? · ORM SanPham.java:17 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| duong_dan · Slug của trang chi tiết | KEEP | ThongBaoKhuyenMai_Repository.java:59 / ? · ORM MucDanhMucSanPhamThuongHieu.java:12 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| mo_ta · Mô tả công khai | KEEP | YeuThich_Repository.java:35 / ? · ORM SanPham.java:42 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| thanh_phan · Danh sách thành phần công bố | KEEP | ? / ? · ORM SanPham.java:45 · DanhMucSanPhamThuongHieu_Form.java:42 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| huong_dan_su_dung · Hướng dẫn dùng | KEEP | ? / ? · ORM SanPham.java:48 · DanhMucSanPhamThuongHieu_Form.java:42 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| loai_da_phu_hop · Loại da phù hợp | KEEP | TriThuc_Repository.java:45 / ? · ORM SanPham.java:51 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| dang_hoat_dong · Cho phép xuất hiện trong catalog | KEEP | ThongKe_Repository.java:35 / ? · ORM MucDanhMucSanPhamThuongHieu.java:15 · DB V1__khoi_tao_co_so_du_lieu.sql:54 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ngay_tao · Ngày tạo dùng cả khi cấp mã | KEEP | GoiYSanPham_Repository.java:28 / ? · ORM SanPham.java:66 · DB V16__ma_khach_hang_va_thanh_toan.sql:1 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_hien_thi · Mã nghiệp vụ sản phẩm | KEEP | ? / ? · ORM MucDanhMucSanPhamThuongHieu.java:9 · DB V15__ma_nghiep_vu.sql:23 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| url_anh_dai_dien · Ảnh đại diện dùng chung các SKU | KEEP | TriThuc_Repository.java:45 / ? · ORM SanPham.java:54 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| so_thu_tu_bien_the · Số cuối đã cấp để tạo SKU tiếp theo | KEEP | ? / ? · ORM SanPham.java:57 · DB V20__ma_bien_the_tu_dong.sql:6 · BienTheSanPham_Service.java:147 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |

## bien_the_san_pham

**KEEP ở cấp bảng.** Chọn SKU, giá hiện tại, tồn thực và giữ chỗ. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:64. Màn hình của quy trình: src/main/resources/templates/product/detail.html. Khóa ngoại tới san_pham.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_bien_the · Khóa dòng tồn | KEEP | DanhGia_Repository.java:27 / ? · ORM BienTheSanPham.java:13 · DB V1__khoi_tao_co_so_du_lieu.sql:64 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_san_pham · Sản phẩm cha | KEEP | DanhGia_Repository.java:27 / ? · ORM BienTheSanPham.java:17 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| sku · Mã SKU cố định | KEEP | LuaChonQuanTri_Repository.java:46 / ? · ORM BienTheSanPham.java:20 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ten_bien_the · Tên lựa chọn cụ thể | KEEP | TriThuc_Repository.java:45 / ? · ORM BienTheSanPham.java:23 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| gia_ban · Giá bán hiện hành | KEEP | TriThuc_Repository.java:45 / ? · ORM BienTheSanPham.java:26 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| so_luong_trong_kho · Số đơn vị trong kho | KEEP | GoiYSanPham_Repository.java:40 / KiemDinhDoiTra_Service.java:132 · ORM BienTheSanPham.java:29 · DB V1__khoi_tao_co_so_du_lieu.sql:69 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| so_luong_tam_giu · Phần đã giữ cho thanh toán online | KEEP | GoiYSanPham_Repository.java:40 / ? · ORM BienTheSanPham.java:32 · DB V1__khoi_tao_co_so_du_lieu.sql:70 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| url_hinh_anh · Ảnh theo biến thể | KEEP | DonHang_Repository.java:66 / ? · ORM BienTheSanPham.java:35 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_lo_minh_hoa · Mã lô tham khảo từ dữ liệu cũ | KEEP | ? / ? · ORM BienTheSanPham.java:38 | Mất thông tin tham khảo SKU lịch sử, xem INVENTORY-UI-01 |
| han_su_dung_minh_hoa · Hạn dùng tham khảo từ dữ liệu cũ | KEEP | ? / ? · ORM BienTheSanPham.java:41 | Mất thông tin tham khảo SKU lịch sử, xem INVENTORY-UI-01 |
| dang_hoat_dong · Cho phép chọn mua SKU | KEEP | GoiYSanPham_Repository.java:40 / ? · ORM BienTheSanPham.java:44 · DB V1__khoi_tao_co_so_du_lieu.sql:75 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |

## gio_hang

**KEEP ở cấp bảng.** Giỏ đã đăng nhập, khóa giỏ khi cập nhật. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:85. Màn hình của quy trình: src/main/resources/templates/cart/index.html. Khóa ngoại tới nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_gio_hang · Khóa giỏ để khóa đồng thời | KEEP | GioHang_Repository.java:56 / ? · DB V1__khoi_tao_co_so_du_lieu.sql:85 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_dung · Tài khoản sở hữu giỏ duy nhất | KEEP | GioHang_Repository.java:56 / GioHang_Repository.java:82 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_cap_nhat · Thời điểm sửa giỏ gần nhất | INEFFECTIVE | ? / GioHang_Repository.java:104 · DB V1__khoi_tao_co_so_du_lieu.sql:87 · GioHang_Repository.java:104 | Mất mốc sửa giỏ cho vận hành; kiểm tra locking và external readers |

## chi_tiet_gio_hang

**KEEP ở cấp bảng.** Số lượng từng SKU trong giỏ. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:93. Màn hình của quy trình: src/main/resources/templates/cart/index.html. Khóa ngoại tới gio_hang, bien_the_san_pham.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_chi_tiet_gio_hang · Khóa dòng giỏ | KEEP | ? / ? · DB V1__khoi_tao_co_so_du_lieu.sql:93 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_gio_hang · Giỏ chứa dòng | KEEP | GioHang_Repository.java:56 / GioHang_Repository.java:100 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_bien_the · SKU đang chọn | KEEP | GioHang_Repository.java:56 / GioHang_Repository.java:100 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_luong · Số đơn vị khách muốn mua | KEEP | GioHang_Repository.java:90 / GioHang_Repository.java:100 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## phieu_giam_gia

**KEEP ở cấp bảng.** Điều kiện áp mã, hạn mức và thời gian hiệu lực. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:105. Màn hình của quy trình: src/main/resources/templates/admin/voucher/form.html.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_phieu_giam_gia · Khóa voucher | KEEP | PhieuGiamGia_Repository.java:23 / ? · DB V1__khoi_tao_co_so_du_lieu.sql:105 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_ap_dung · Mã khách nhập | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:76 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| loai_giam_gia · Giảm theo tiền hoặc phần trăm | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:76 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| gia_tri_giam · Mệnh giá hoặc tỷ lệ | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:76 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| muc_giam_toi_da · Trần giảm theo tiền | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:76 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| don_toi_thieu · Mức mua tối thiểu | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:76 · DB V1__khoi_tao_co_so_du_lieu.sql:110 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| gioi_han_su_dung · Tổng lượt cho phép | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:76 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_luot_da_dung · Số lượt đã chốt | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:160 · DB V1__khoi_tao_co_so_du_lieu.sql:112 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_luot_tam_giu · Số lượt đang giữ | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:172 · DB V1__khoi_tao_co_so_du_lieu.sql:113 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| bat_dau_luc · Bắt đầu hiệu lực | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:76 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ket_thuc_luc · Kết thúc hiệu lực | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:76 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| dang_hoat_dong · Bật hoặc ngừng voucher | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:76 · DB V1__khoi_tao_co_so_du_lieu.sql:116 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| slot · Áp vào hàng hay phí vận chuyển | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:283 · DB V9__phieu_giam_gia_hai_slot.sql:2 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| gioi_han_khach · Trần lượt dùng trên mỗi khách | KEEP | PhieuGiamGia_Repository.java:23 / PhieuGiamGia_Repository.java:283 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## don_hang

**KEEP ở cấp bảng.** Chứng từ đặt hàng, chủ đơn, địa chỉ và tổng tiền tại checkout. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:123. Màn hình của quy trình: src/main/resources/templates/order/detail.html. Khóa ngoại tới nguoi_dung, phieu_giam_gia.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_don_hang · Khóa đơn | KEEP | DanhGia_Repository.java:27 / ? · DB V1__khoi_tao_co_so_du_lieu.sql:123 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_don_hang_hien_thi · Mã khách dùng tra đơn | KEEP | DanhGia_Repository.java:27 / DonHang_Repository.java:40 · DB V15__ma_nghiep_vu.sql:8 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_dung · Chủ đơn để phân quyền | KEEP | DanhGia_Repository.java:27 / DonHang_Repository.java:40 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_phieu_giam_gia · Voucher tham chiếu trên đơn, tương thích đơn trước hai slot | KEEP | DonHang_Repository.java:192 / DonHang_Repository.java:40 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ten_nguoi_nhan · Tên nhận snapshot | KEEP | DonHang_Repository.java:192 / DonHang_Repository.java:40 · DonHang_Repository.java:192 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| sdt_nguoi_nhan · Điện thoại snapshot | KEEP | DonHang_Repository.java:192 / DonHang_Repository.java:40 · DonHang_Repository.java:192 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| dia_chi_khi_dat · Nơi giao snapshot | KEEP | DonHang_Repository.java:192 / DonHang_Repository.java:40 · DonHang_Repository.java:192 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| tam_tinh · Tiền hàng trước giảm | KEEP | DonHang_Repository.java:192 / DonHang_Repository.java:40 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_tien_giam · Tổng tiền giảm trên hàng | KEEP | DonHang_Repository.java:192 / DonHang_Repository.java:40 · DB V1__khoi_tao_co_so_du_lieu.sql:131 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| phi_van_chuyen · Phí giao thực trả | KEEP | DonHang_Repository.java:192 / DonHang_Repository.java:40 · DB V1__khoi_tao_co_so_du_lieu.sql:132 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| tong_thanh_toan · Số tiền chốt cần thu | KEEP | DonHangCatalog_Repository.java:40 / DonHang_Repository.java:40 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| trang_thai · Vòng đời đơn | KEEP | DanhGia_Repository.java:27 / DonHang_Repository.java:40 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| phuong_thuc_thanh_toan · Kênh thanh toán đã chọn | KEEP | DonHangCatalog_Repository.java:40 / DonHang_Repository.java:40 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_tao · Thời điểm đặt | KEEP | DanhGia_Repository.java:27 / DonHang_Repository.java:40 · DB V1__khoi_tao_co_so_du_lieu.sql:136 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_giao_thanh_cong · Mốc giao dùng tính thời hạn hậu mãi | KEEP | DanhGia_Repository.java:43 / DonHang_Repository.java:207 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| phi_chuan · Phí trước giảm vận chuyển | KEEP | DonHang_Repository.java:192 / DonHang_Repository.java:53 · DonHang_Repository.java:195 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| giam_van_chuyen · Tiền voucher giảm trên phí giao | KEEP | DonHang_Repository.java:192 / DonHang_Repository.java:53 · DonHang_Repository.java:195 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## chi_tiet_don_hang

**KEEP ở cấp bảng.** Snapshot từng dòng mua, giá và giảm giá lịch sử. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:147. Màn hình của quy trình: src/main/resources/templates/order/detail.html. Khóa ngoại tới don_hang, bien_the_san_pham.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_chi_tiet_don_hang · Khóa dòng để review hoặc trả | KEEP | DanhGia_Repository.java:27 / ? · DB V1__khoi_tao_co_so_du_lieu.sql:147 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_don_hang · Đơn sở hữu dòng | KEEP | DanhGia_Repository.java:27 / DonHang_Repository.java:59 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_bien_the · SKU đã mua | KEEP | DanhGia_Repository.java:27 / DonHang_Repository.java:59 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| sku_khi_dat · Mã SKU tại lúc mua | KEEP | DonHang_Repository.java:66 / DonHang_Repository.java:59 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ten_san_pham_khi_dat · Tên sản phẩm tại lúc mua | KEEP | DanhGia_Repository.java:27 / DonHang_Repository.java:59 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ten_bien_the_khi_dat · Tên biến thể tại lúc mua | KEEP | DanhGia_Repository.java:27 / DonHang_Repository.java:59 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| don_gia · Giá một đơn vị lúc đặt | KEEP | DonHang_Repository.java:66 / DonHang_Repository.java:59 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_luong · Số đơn vị đã mua | KEEP | DoiTra_Repository.java:28 / DonHang_Repository.java:59 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| giam_hang · Tiền giảm phân bổ cho dòng | KEEP | ? / DonHang_Repository.java:59 · DonHangCOD_MariaDb_Test.java:450 | Mất dữ liệu phục vụ: Phần giảm phân bổ cho từng dòng được lưu độc lập với tổng giảm của đơn |

## tam_giu_phieu_giam_gia

**KEEP ở cấp bảng.** Giữ, chốt hoặc trả lượt voucher theo đơn và slot. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:164. Màn hình của quy trình: src/main/resources/templates/order/checkout.html. Khóa ngoại tới phieu_giam_gia, don_hang.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_giu_phieu_giam_gia · Khóa chứng từ lượt dùng | KEEP | ? / ? · DB V1__khoi_tao_co_so_du_lieu.sql:164 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_phieu_giam_gia · Voucher liên quan | KEEP | PhieuGiamGia_Repository.java:179 / PhieuGiamGia_Repository.java:341 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_don_hang · Đơn giữ hoặc tiêu lượt | KEEP | DonHangCatalog_Repository.java:40 / PhieuGiamGia_Repository.java:341 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| trang_thai · Phân biệt lượt giữ, chốt và trả | KEEP | DonHangCatalog_Repository.java:40 / PhieuGiamGia_Repository.java:179 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_tao · Mốc phát sinh chứng từ | UNCERTAIN | ? / ? · DB V1__khoi_tao_co_so_du_lieu.sql:168 | Cần xác minh đường sử dụng trước khi thay schema |
| slot · Phân biệt hai loại voucher cùng đơn | KEEP | ? / PhieuGiamGia_Repository.java:341 · DB V9__phieu_giam_gia_hai_slot.sql:38 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| so_tien_giam · Mức giảm đã chốt cho lượt | KEEP | ? / PhieuGiamGia_Repository.java:341 · PhieuGiamGia_Repository.java:341 | Mất dữ liệu phục vụ: Giữ bằng chứng số tiền giảm tại lúc áp voucher theo slot |

## tam_giu_ton_kho

**KEEP ở cấp bảng.** Giữ hàng cho thanh toán online và đối soát hết hạn. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:176. Màn hình của quy trình: src/main/resources/templates/order/checkout.html. Khóa ngoại tới don_hang, bien_the_san_pham.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_giu_ton_kho · Khóa giữ hàng | KEEP | ? / ? · DB V1__khoi_tao_co_so_du_lieu.sql:176 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_don_hang · Đơn thanh toán online | KEEP | DonHangCatalog_Repository.java:40 / TonKho_Repository.java:31 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_bien_the · SKU bị giữ | KEEP | DonHangCatalog_Repository.java:40 / TonKho_Repository.java:31 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_luong · Lượng dành riêng cho đơn | KEEP | TonKho_Repository.java:22 / TonKho_Repository.java:31 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| trang_thai · Vòng đời giữ hàng | KEEP | DonHangCatalog_Repository.java:40 / TonKho_Repository.java:31 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| het_han_luc · Mốc cần xem xét đối soát | KEEP | ThanhToanMomo_Repository.java:14 / TonKho_Repository.java:31 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_tao · Mốc bắt đầu bản ghi giữ | UNCERTAIN | ? / ? · DB V1__khoi_tao_co_so_du_lieu.sql:182 | Cần xác minh đường sử dụng trước khi thay schema |

## lan_thanh_toan

**KEEP ở cấp bảng.** Đối chiếu lần trả tiền, cổng, số tiền và kết quả. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:192. Màn hình của quy trình: src/main/resources/templates/order/detail.html. Khóa ngoại tới don_hang.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_lan_thanh_toan · Khóa lần thanh toán | KEEP | DoiTra_Repository.java:86 / ? · DB V1__khoi_tao_co_so_du_lieu.sql:192 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_don_hang · Đơn cần thu | KEEP | DoiTra_Repository.java:86 / DonHang_Repository.java:239 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_yeu_cau · Định danh yêu cầu duy nhất | KEEP | DonHang_Repository.java:250 / DonHang_Repository.java:239 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_giao_dich_cong · Mã giao dịch phía cổng | KEEP | HoanTien_Repository.java:22 / ThanhToanMomo_Repository.java:95 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| cong_thanh_toan · Phân biệt COD và gateway | KEEP | DonHangCatalog_Repository.java:40 / DonHang_Repository.java:239 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_tien · Số tiền cần đối chiếu | KEEP | DonHangCatalog_Repository.java:40 / DonHang_Repository.java:239 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| trang_thai · Kết quả lần thu | KEEP | DoiTra_Repository.java:86 / DonHang_Repository.java:239 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_tao · Mốc tạo attempt | KEEP | ThanhToanMomo_Repository.java:52 / DonHang_Repository.java:239 · DB V16__ma_khach_hang_va_thanh_toan.sql:11 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_thanh_toan · Mốc đã thu để thống kê | KEEP | HoanTien_Repository.java:22 / DonHang_Repository.java:255 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_hien_thi · Mã tra cứu lần thanh toán | KEEP | HoanTien_Repository.java:22 / ? · DB V16__ma_khach_hang_va_thanh_toan.sql:13 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## van_chuyen

**KEEP ở cấp bảng.** Theo dõi gửi hàng và xác nhận giao. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:209. Màn hình của quy trình: src/main/resources/templates/order/detail.html. Khóa ngoại tới don_hang.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_van_chuyen · Khóa vận đơn nội bộ | KEEP | ? / ? · DB V1__khoi_tao_co_so_du_lieu.sql:209 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_don_hang · Đơn được giao | KEEP | DonHang_Repository.java:224 / DonHang_Repository.java:217 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| trang_thai · Tiến độ vận chuyển | KEEP | DonHang_Repository.java:224 / DonHang_Repository.java:217 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_gui_hang · Mốc bắt đầu giao | KEEP | DonHang_Repository.java:224 / DonHang_Repository.java:217 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_giao_thanh_cong · Mốc hoàn tất giao | KEEP | DonHang_Repository.java:224 / DonHang_Repository.java:232 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## danh_gia

**INFRASTRUCTURE ở cấp bảng.** Lịch sử đánh giá SQL trước P23, bắt buộc lưu và sao lưu theo D32. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:219. Dữ liệu hậu trường. Khóa ngoại tới nguoi_dung, san_pham, chi_tiet_don_hang.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_danh_gia · Khóa review lịch sử | INFRASTRUCTURE | ? / ? · DB V1__khoi_tao_co_so_du_lieu.sql:219 | Mất dữ liệu lịch sử hoặc thay đổi bản sao D32 |
| ma_nguoi_dung · Người viết lịch sử | INFRASTRUCTURE | ? / ? | Mất dữ liệu lịch sử hoặc thay đổi bản sao D32 |
| ma_san_pham · Sản phẩm được đánh giá | INFRASTRUCTURE | ? / ? | Mất dữ liệu lịch sử hoặc thay đổi bản sao D32 |
| ma_chi_tiet_don_hang · Dòng mua chứng minh điều kiện | INFRASTRUCTURE | ? / ? | Mất dữ liệu lịch sử hoặc thay đổi bản sao D32 |
| so_sao · Điểm cũ | INFRASTRUCTURE | ? / ? | Mất dữ liệu lịch sử hoặc thay đổi bản sao D32 |
| noi_dung · Nội dung đã lưu trước P23 | INFRASTRUCTURE | ? / ? | Mất dữ liệu lịch sử hoặc thay đổi bản sao D32 |
| hien_thi · Trạng thái công khai lịch sử | INFRASTRUCTURE | ? / ? · DB V1__khoi_tao_co_so_du_lieu.sql:225 | Mất dữ liệu lịch sử hoặc thay đổi bản sao D32 |
| ngay_tao · Ngày tạo cũ | INFRASTRUCTURE | ? / ? · DB V1__khoi_tao_co_so_du_lieu.sql:226 | Mất dữ liệu lịch sử hoặc thay đổi bản sao D32 |

## san_pham_yeu_thich

**KEEP ở cấp bảng.** Danh sách sản phẩm theo tài khoản. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:237. Màn hình của quy trình: src/main/resources/templates/auth/wishlist.html. Khóa ngoại tới nguoi_dung, san_pham.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_yeu_thich · Khóa mục lưu | KEEP | YeuThich_Repository.java:35 / ? · DB V1__khoi_tao_co_so_du_lieu.sql:237 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_dung · Người lưu | KEEP | YeuThich_Repository.java:28 / YeuThich_Repository.java:61 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_san_pham · Sản phẩm đã lưu | KEEP | TriThuc_Repository.java:71 / YeuThich_Repository.java:61 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## yeu_cau_doi_tra

**KEEP ở cấp bảng.** Chủ hồ sơ, loại yêu cầu và trạng thái hậu mãi. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:247. Màn hình của quy trình: src/main/resources/templates/return/detail.html. Khóa ngoại tới don_hang, nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_yeu_cau_doi_tra · Khóa hồ sơ hậu mãi | KEEP | DoiTra_Repository.java:28 / ? · DB V1__khoi_tao_co_so_du_lieu.sql:247 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_don_hang · Đơn nguồn | KEEP | DoiTra_Repository.java:66 / DoiTra_Repository.java:41 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_dung · Chủ hồ sơ | KEEP | DoiTra_Repository.java:121 / DoiTra_Repository.java:41 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| trang_thai · Trạng thái xử lý | KEEP | DoiTra_Repository.java:28 / DoiTra_Repository.java:41 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ly_do · Lý do khách cung cấp | KEEP | DoiTra_Repository.java:86 / DoiTra_Repository.java:41 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_yeu_cau · Mốc mở yêu cầu | KEEP | HoanTien_Repository.java:37 / DoiTra_Repository.java:41 · DB V1__khoi_tao_co_so_du_lieu.sql:252 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| phien_ban_kiem · Phiên bản kiểm định và nhận diện hồ sơ cũ | KEEP | DoiTra_Repository.java:86 / DoiTra_Repository.java:41 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_hien_thi · Mã tra cứu hồ sơ | KEEP | DoiTra_Repository.java:66 / ? · DB V15__ma_nghiep_vu.sql:28 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| loai_yeu_cau · Đổi thực tế hay trả toàn bộ | KEEP | DoiTra_Repository.java:86 / DoiTra_Repository.java:41 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## chi_tiet_doi_tra

**KEEP ở cấp bảng.** Số lượng được yêu cầu theo dòng mua. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:260. Màn hình của quy trình: src/main/resources/templates/return/detail.html. Khóa ngoại tới yeu_cau_doi_tra, chi_tiet_don_hang.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_chi_tiet_doi_tra · Khóa dòng yêu cầu | KEEP | DoiTra_Repository.java:101 / ? · DB V1__khoi_tao_co_so_du_lieu.sql:260 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_yeu_cau_doi_tra · Hồ sơ chứa dòng | KEEP | DoiTra_Repository.java:28 / DoiTra_Repository.java:48 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_chi_tiet_don_hang · Dòng mua gốc | KEEP | DoiTra_Repository.java:28 / DoiTra_Repository.java:48 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_luong · Lượng cần xử lý | KEEP | DoiTra_Repository.java:28 / DoiTra_Repository.java:48 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## bai_viet_faq

**KEEP ở cấp bảng.** Nguồn hỏi đáp công khai cho cửa hàng và tư vấn. Khai báo tại src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql:272. Màn hình của quy trình: src/main/resources/templates/shop/faq.html.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_faq · Khóa mục FAQ | KEEP | TriThuc_Repository.java:15 / ? · DB V1__khoi_tao_co_so_du_lieu.sql:272 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| cau_hoi · Câu hỏi chuẩn | KEEP | TriThuc_Repository.java:15 / ? | Truy vấn hoặc điều kiện đọc phải thay đổi |
| cau_tra_loi · Nội dung trả lời đã duyệt | KEEP | TriThuc_Repository.java:15 / ? | Truy vấn hoặc điều kiện đọc phải thay đổi |
| url_nguon · Liên kết đến nguồn trả lời | KEEP | TriThuc_Repository.java:15 / ? | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_cap_nhat · Mốc cập nhật nguồn | KEEP | TriThuc_Repository.java:15 / ? · DB V1__khoi_tao_co_so_du_lieu.sql:276 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| dang_hoat_dong · Cho phép dùng nguồn | KEEP | TriThuc_Repository.java:15 / ? · DB V1__khoi_tao_co_so_du_lieu.sql:277 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## ghi_nhan_tru_kho_cod

**KEEP ở cấp bảng.** Chống trừ SKU lặp cho cùng đơn COD. Khai báo tại src/main/resources/db/migration/V2__ghi_nhan_tru_kho_cod.sql:2. Màn hình của quy trình: src/main/resources/templates/order/checkout.html. Khóa ngoại tới don_hang, bien_the_san_pham.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_don_hang · Đơn được trừ kho | KEEP | TonKho_Repository.java:45 / TonKho_Repository.java:52 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_bien_the · SKU bị trừ | KEEP | TonKho_Repository.java:45 / TonKho_Repository.java:52 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_luong · Lượng đã trừ để kiểm tra retry | KEEP | TonKho_Repository.java:45 / TonKho_Repository.java:52 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## ghi_nhan_gop_gio_hang

**KEEP ở cấp bảng.** Chống cộng lại snapshot giỏ Guest sau đăng nhập. Khai báo tại src/main/resources/db/migration/V3__ghi_nhan_gop_gio_hang.sql:2. Màn hình của quy trình: src/main/resources/templates/cart/index.html. Khóa ngoại tới nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_gop · Mã snapshot Guest để chống gộp lặp | KEEP | ? / GioHang_Repository.java:72 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_nguoi_dung · Khách nhận snapshot | KEEP | ? / GioHang_Repository.java:72 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ngay_tao · Mốc ghi nhận lần gộp | UNCERTAIN | ? / ? · DB V3__ghi_nhan_gop_gio_hang.sql:4 | Cần xác minh đường sử dụng trước khi thay schema |

## danh_tinh_oauth

**KEEP ở cấp bảng.** Liên kết nhiều danh tính nhà cung cấp với tài khoản. Khai báo tại src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql:6. Màn hình của quy trình: src/main/resources/templates/auth/security.html. Khóa ngoại tới nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_danh_tinh · Khóa danh tính liên kết | KEEP | ? / ? · ORM DanhTinhOAuth.java:10 · DB V7__xac_thuc_da_phuong_thuc.sql:6 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_nguoi_dung · Tài khoản nội bộ | KEEP | ? / ? · ORM DanhTinhOAuth.java:14 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| nha_cung_cap · Google hoặc GitHub | KEEP | ? / ? · ORM DanhTinhOAuth.java:17 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_dinh_danh_nha_cung_cap · Subject ổn định từ provider | KEEP | ? / ? · ORM DanhTinhOAuth.java:20 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ngay_lien_ket · Thời điểm liên kết nếu biết | KEEP | ? / ? · ORM DanhTinhOAuth.java:23 · XacThucMigration_MariaDb_Test.java:121 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |

## yeu_cau_dat_lai_mat_khau

**KEEP ở cấp bảng.** Hết hạn, dùng một lần và truy hồi yêu cầu reset. Khai báo tại src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql:22. Màn hình của quy trình: src/main/resources/templates/auth/reset-password.html. Khóa ngoại tới nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_yeu_cau · Khóa yêu cầu reset | KEEP | ? / ? · ORM YeuCauDatLaiMatKhau.java:10 · DB V7__xac_thuc_da_phuong_thuc.sql:22 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_nguoi_dung · Chủ tài khoản | KEEP | ? / ? · ORM YeuCauDatLaiMatKhau.java:13 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| token_bam · Digest token thay cho token gốc | KEEP | ? / ? · ORM YeuCauDatLaiMatKhau.java:15 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ngay_tao · Mốc phát hành | KEEP | ? / ? · ORM YeuCauDatLaiMatKhau.java:17 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| het_han_luc · Hạn dùng token | KEEP | ? / ? · ORM YeuCauDatLaiMatKhau.java:19 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| da_su_dung_luc · Mốc tiêu thụ để khóa lần hai | KEEP | ? / ? · ORM YeuCauDatLaiMatKhau.java:21 · YeuCauDatLaiMatKhau.java:46 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| nguon_yeu_cau · Nguồn phát yêu cầu | UNCERTAIN | ? / ? · ORM YeuCauDatLaiMatKhau.java:23 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| phien_ban_xac_thuc · Phiên bản xác thực lúc phát hành | KEEP | ? / ? · ORM YeuCauDatLaiMatKhau.java:25 · YeuCauDatLaiMatKhau.java:46 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| correlation_id · Khóa đối chiếu các sự kiện | KEEP | ? / ? · ORM YeuCauDatLaiMatKhau.java:27 · MatKhau_Service.java:186 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |

## nhat_ky_quan_tri

**KEEP ở cấp bảng.** Truy vết thao tác quản trị, tác nhân và kết quả. Khai báo tại src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql:37. Màn hình của quy trình: src/main/resources/templates/admin/audit/detail.html.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_nhat_ky · Khóa sự kiện | KEEP | TraCuuNhatKy_Repository.java:25 / ? · ORM NhatKyQuanTri.java:11 · DB V7__xac_thuc_da_phuong_thuc.sql:37 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_nguoi_thuc_hien · Định danh tác nhân | KEEP | TraCuuNhatKy_Repository.java:25 / SuKienQuanTri_Service.java:82 · ORM NhatKyQuanTri.java:13 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| vai_tro_nguoi_thuc_hien · Vai trò lúc thực hiện | KEEP | TraCuuNhatKy_Repository.java:25 / SuKienQuanTri_Service.java:82 · ORM NhatKyQuanTri.java:15 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| hanh_dong · Loại thao tác | KEEP | TraCuuNhatKy_Repository.java:25 / SuKienQuanTri_Service.java:82 · ORM NhatKyQuanTri.java:17 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| loai_doi_tuong · Loại thực thể chịu tác động | KEEP | TraCuuNhatKy_Repository.java:25 / SuKienQuanTri_Service.java:82 · ORM NhatKyQuanTri.java:19 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ma_doi_tuong · Khóa thực thể | KEEP | TraCuuNhatKy_Repository.java:25 / SuKienQuanTri_Service.java:82 · ORM NhatKyQuanTri.java:21 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| thoi_gian · Mốc sự kiện | KEEP | TraCuuNhatKy_Repository.java:25 / SuKienQuanTri_Service.java:82 · ORM NhatKyQuanTri.java:23 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ket_qua · Kết quả nghiệp vụ | KEEP | TraCuuNhatKy_Repository.java:25 / SuKienQuanTri_Service.java:82 · ORM NhatKyQuanTri.java:25 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| ly_do · Lý do ghi nhận | KEEP | TraCuuNhatKy_Repository.java:25 / SuKienQuanTri_Service.java:82 · ORM NhatKyQuanTri.java:27 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| correlation_id · Liên kết nhiều sự kiện cùng yêu cầu | KEEP | TraCuuNhatKy_Repository.java:25 / SuKienQuanTri_Service.java:82 · ORM NhatKyQuanTri.java:29 | Phải sửa ánh xạ và kiểm tra Hibernate validate, truy vấn và binding |
| truoc · Giá trị trước | KEEP | TraCuuNhatKy_Repository.java:25 / SuKienQuanTri_Service.java:82 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| sau · Giá trị sau | KEEP | TraCuuNhatKy_Repository.java:25 / SuKienQuanTri_Service.java:82 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## bao_luu_nhat_ky

**KEEP ở cấp bảng.** Ngăn dọn bản ghi audit đang cần bảo lưu. Khai báo tại src/main/resources/db/migration/V8__nhat_ky_nghiep_vu.sql:7. Màn hình của quy trình: src/main/resources/templates/admin/audit/detail.html. Khóa ngoại tới nhat_ky_quan_tri.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_nhat_ky · Sự kiện được giữ lại | KEEP | DonNhatKy_Service.java:17 / ? | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ly_do · Lý do bảo lưu | KEEP | ? / ? | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |

## pham_vi_phieu_san_pham

**KEEP ở cấp bảng.** Ràng buộc voucher theo tập sản phẩm. Khai báo tại src/main/resources/db/migration/V9__phieu_giam_gia_hai_slot.sql:6. Màn hình của quy trình: src/main/resources/templates/admin/voucher/form.html. Khóa ngoại tới phieu_giam_gia, san_pham.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_phieu_giam_gia · Voucher bị giới hạn | KEEP | PhieuGiamGia_Repository.java:272 / PhieuGiamGia_Repository.java:290 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_san_pham · Sản phẩm đủ điều kiện | KEEP | PhieuGiamGia_Repository.java:272 / PhieuGiamGia_Repository.java:290 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## pham_vi_phieu_danh_muc

**KEEP ở cấp bảng.** Ràng buộc voucher theo tập danh mục. Khai báo tại src/main/resources/db/migration/V9__phieu_giam_gia_hai_slot.sql:14. Màn hình của quy trình: src/main/resources/templates/admin/voucher/form.html. Khóa ngoại tới phieu_giam_gia, danh_muc.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_phieu_giam_gia · Voucher bị giới hạn | KEEP | PhieuGiamGia_Repository.java:272 / PhieuGiamGia_Repository.java:290 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_danh_muc · Danh mục đủ điều kiện | KEEP | PhieuGiamGia_Repository.java:272 / PhieuGiamGia_Repository.java:290 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## pham_vi_phieu_thuong_hieu

**KEEP ở cấp bảng.** Ràng buộc voucher theo tập thương hiệu. Khai báo tại src/main/resources/db/migration/V9__phieu_giam_gia_hai_slot.sql:22. Màn hình của quy trình: src/main/resources/templates/admin/voucher/form.html. Khóa ngoại tới phieu_giam_gia, thuong_hieu.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_phieu_giam_gia · Voucher bị giới hạn | KEEP | PhieuGiamGia_Repository.java:272 / PhieuGiamGia_Repository.java:290 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_thuong_hieu · Thương hiệu đủ điều kiện | KEEP | PhieuGiamGia_Repository.java:272 / PhieuGiamGia_Repository.java:290 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## pham_vi_phieu_nguoi_dung

**KEEP ở cấp bảng.** Ràng buộc voucher theo khách hàng. Khai báo tại src/main/resources/db/migration/V9__phieu_giam_gia_hai_slot.sql:30. Màn hình của quy trình: src/main/resources/templates/admin/voucher/form.html. Khóa ngoại tới phieu_giam_gia, nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_phieu_giam_gia · Voucher bị giới hạn | KEEP | ThongBaoKhuyenMai_Repository.java:83 / PhieuGiamGia_Repository.java:290 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_dung · Khách đủ điều kiện | KEEP | ThongBaoKhuyenMai_Repository.java:83 / PhieuGiamGia_Repository.java:290 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## thu_trang_thai_tai_khoan

**KEEP ở cấp bảng.** Thư khóa/mở tài khoản, cấp lease, thử lại và kết quả gửi. Khai báo tại src/main/resources/db/migration/V10__thu_trang_thai_tai_khoan.sql:2. Màn hình của quy trình: src/main/resources/templates/admin/user/detail.html. Khóa ngoại tới nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_thu · Khóa thư giao dịch | KEEP | GuiThuTaiKhoan_Job.java:52 / ? · DB V10__thu_trang_thai_tai_khoan.sql:2 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_thao_tac · Khóa chống lặp của thao tác | KEEP | GuiThuTaiKhoan_Job.java:77 / ThuTrangThaiTaiKhoan.java:57 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_admin · Admin yêu cầu | KEEP | ThuTrangThaiTaiKhoan.java:29 / ThuTrangThaiTaiKhoan.java:57 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_dung · Khách bị tác động | KEEP | GuiThuTaiKhoan_Job.java:62 / ThuTrangThaiTaiKhoan.java:57 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| mo_khoa · Phân biệt khóa và mở | KEEP | GuiThuTaiKhoan_Job.java:77 / ThuTrangThaiTaiKhoan.java:57 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| phien_ban_truoc · Phiên bản đối chiếu trước thay đổi | KEEP | ThuTrangThaiTaiKhoan.java:40 / ThuTrangThaiTaiKhoan.java:57 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ly_do · Lý do gửi | KEEP | ThuTrangThaiTaiKhoan.java:29 / ThuTrangThaiTaiKhoan.java:57 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| nguoi_nhan · Địa chỉ đích khi đã xác minh | KEEP | GuiThuTaiKhoan_Job.java:77 / ThuTrangThaiTaiKhoan.java:57 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| thoi_diem · Mốc sự kiện tài khoản | KEEP | GuiThuTaiKhoan_Job.java:77 / ThuTrangThaiTaiKhoan.java:57 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| trang_thai · Trạng thái chuyển phát | KEEP | GuiThuTaiKhoan_Job.java:36 / GuiThuTaiKhoan_Job.java:36 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_lan_gui · Lần gửi đã thử | KEEP | GuiThuTaiKhoan_Job.java:62 / GuiThuTaiKhoan_Job.java:71 · DB V10__thu_trang_thai_tai_khoan.sql:12 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| gui_tu · Mốc được gửi hoặc thử lại | KEEP | GuiThuTaiKhoan_Job.java:62 / GuiThuTaiKhoan_Job.java:52 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_lease · Danh tính worker đang giữ việc | KEEP | GuiThuTaiKhoan_Job.java:52 / GuiThuTaiKhoan_Job.java:36 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| het_lease · Hạn thuê việc | KEEP | GuiThuTaiKhoan_Job.java:36 / GuiThuTaiKhoan_Job.java:36 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## thao_tac_doi_tra

**KEEP ở cấp bảng.** Idempotency của thao tác kiểm định, đối chiếu dữ liệu đầu vào. Khai báo tại src/main/resources/db/migration/V11__kiem_dinh_hang_tra.sql:5. Màn hình của quy trình: src/main/resources/templates/return/detail.html. Khóa ngoại tới yeu_cau_doi_tra, nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_thao_tac · Khóa retry thao tác quản trị | KEEP | DoiTra_Repository.java:121 / KiemDinhDoiTra_Service.java:370 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_yeu_cau · Hồ sơ mục tiêu | KEEP | DoiTra_Repository.java:153 / KiemDinhDoiTra_Service.java:370 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_admin · Admin thực hiện | KEEP | KiemDinhDoiTra_Service.java:54 / KiemDinhDoiTra_Service.java:370 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| hanh_dong · Tên lệnh | KEEP | DoiTra_Repository.java:153 / KiemDinhDoiTra_Service.java:370 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| dau_vao · Digest đầu vào để nhận ra retry khác nội dung | KEEP | KiemDinhDoiTra_Service.java:354 / KiemDinhDoiTra_Service.java:370 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| luc_ghi · Thời điểm ghi lệnh | KEEP | DoiTra_Repository.java:121 / KiemDinhDoiTra_Service.java:370 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## kien_doi_tra

**KEEP ở cấp bảng.** Tiếp nhận kiện, chênh lệch và xác nhận kiểm định. Khai báo tại src/main/resources/db/migration/V11__kiem_dinh_hang_tra.sql:16. Màn hình của quy trình: src/main/resources/templates/return/detail.html. Khóa ngoại tới thao_tac_doi_tra.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_kien · Khóa kiện hàng | KEEP | DoiTra_Repository.java:101 / ? · DB V11__kiem_dinh_hang_tra.sql:16 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| tham_chieu · Tham chiếu kiện | KEEP | KiemDinhDoiTra_Service.java:54 / KiemDinhDoiTra_Service.java:170 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nhan · Lệnh ghi nhận nhận hàng | KEEP | DoiTra_Repository.java:121 / KiemDinhDoiTra_Service.java:170 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| luong_lech · Số lượng lệch | KEEP | KiemDinhDoiTra_Service.java:152 / KiemDinhDoiTra_Service.java:170 · DB V11__kiem_dinh_hang_tra.sql:19 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ly_do_lech · Phân loại chênh lệch | KEEP | KiemDinhDoiTra_Service.java:152 / KiemDinhDoiTra_Service.java:170 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_doi_chieu · Lệnh đối chiếu | KEEP | KiemDinhDoiTra_Service.java:263 / KiemDinhDoiTra_Service.java:204 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| chung_tu_lech · Chứng từ xử lý chênh lệch | KEEP | KiemDinhDoiTra_Service.java:152 / KiemDinhDoiTra_Service.java:204 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| luong_khop_bo_sung · Lượng đã khớp bổ sung | KEEP | KiemDinhDoiTra_Service.java:152 / KiemDinhDoiTra_Service.java:204 · DB V11__kiem_dinh_hang_tra.sql:23 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_xac_nhan · Lệnh xác nhận | KEEP | DoiTra_Repository.java:101 / KiemDinhDoiTra_Service.java:292 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## dong_nhan_doi_tra

**KEEP ở cấp bảng.** Số thực nhận từng dòng trả và lần kiểm được chọn. Khai báo tại src/main/resources/db/migration/V11__kiem_dinh_hang_tra.sql:35. Màn hình của quy trình: src/main/resources/templates/return/detail.html. Khóa ngoại tới kien_doi_tra, chi_tiet_doi_tra, ket_qua_kiem_doi_tra.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_dong_nhan · Khóa dòng nhận | KEEP | DoiTra_Repository.java:121 / ? · DB V11__kiem_dinh_hang_tra.sql:35 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_kien · Kiện đã nhận | KEEP | DoiTra_Repository.java:101 / KiemDinhDoiTra_Service.java:226 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_dong_tra · Dòng khách yêu cầu trả | KEEP | DoiTra_Repository.java:101 / KiemDinhDoiTra_Service.java:226 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| thuc_nhan · Số lượng thực nhận | KEEP | DoiTra_Repository.java:101 / KiemDinhDoiTra_Service.java:226 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_kiem · Lần kiểm đang có hiệu lực | KEEP | DoiTra_Repository.java:101 / KiemDinhDoiTra_Service.java:251 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## ket_qua_kiem_doi_tra

**KEEP ở cấp bảng.** Phân loại từng lần kiểm và checklist hàng đủ bán. Khai báo tại src/main/resources/db/migration/V11__kiem_dinh_hang_tra.sql:47. Màn hình của quy trình: src/main/resources/templates/return/detail.html. Khóa ngoại tới thao_tac_doi_tra, dong_nhan_doi_tra.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_kiem · Khóa lần kiểm | KEEP | DoiTra_Repository.java:101 / KiemDinhDoiTra_Service.java:247 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_dong_nhan · Dòng được kiểm | KEEP | HoanTien_Repository.java:37 / KiemDinhDoiTra_Service.java:247 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| du_ban · Lượng đủ điều kiện bán | KEEP | DoiTra_Repository.java:101 / KiemDinhDoiTra_Service.java:247 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| da_mo · Lượng đã mở | KEEP | DoiTra_Repository.java:121 / KiemDinhDoiTra_Service.java:247 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| hong · Lượng hư hỏng | KEEP | DoiTra_Repository.java:121 / KiemDinhDoiTra_Service.java:247 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| khac · Lượng thuộc nhóm khác | KEEP | DoiTra_Repository.java:121 / KiemDinhDoiTra_Service.java:247 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ly_do_khac · Giải thích nhóm khác | KEEP | KiemDinhDoiTra_Service.java:54 / KiemDinhDoiTra_Service.java:247 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| dat_checklist · Có đạt checklist cho hàng bán lại | KEEP | ? / KiemDinhDoiTra_Service.java:247 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |

## nhap_kho_doi_tra

**KEEP ở cấp bảng.** Dấu vết nhập kho đúng một lần của quy trình kiểm định. Khai báo tại src/main/resources/db/migration/V11__kiem_dinh_hang_tra.sql:65. Màn hình của quy trình: src/main/resources/templates/return/detail.html. Khóa ngoại tới dong_nhan_doi_tra, bien_the_san_pham, thao_tac_doi_tra.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_dong_nhan · Dòng nhận đã hạch toán duy nhất | KEEP | ? / KiemDinhDoiTra_Service.java:285 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_bien_the · SKU quay lại kho | KEEP | ? / KiemDinhDoiTra_Service.java:285 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| so_luong · Lượng nhập thực | KEEP | ? / KiemDinhDoiTra_Service.java:285 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_xac_nhan · Lệnh xác nhận nguồn | KEEP | ? / KiemDinhDoiTra_Service.java:285 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |

## ket_thuc_doi_tra

**KEEP ở cấp bảng.** Đóng hồ sơ kiểm định và lưu chứng từ kết thúc. Khai báo tại src/main/resources/db/migration/V11__kiem_dinh_hang_tra.sql:75. Màn hình của quy trình: src/main/resources/templates/return/detail.html. Khóa ngoại tới yeu_cau_doi_tra, thao_tac_doi_tra.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_yeu_cau · Hồ sơ đã đóng | KEEP | ? / KiemDinhDoiTra_Service.java:330 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_dong · Lệnh đóng | KEEP | ? / KiemDinhDoiTra_Service.java:330 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| chung_tu_nghia_vu · Chứng từ hoàn thành nghĩa vụ | KEEP | ? / KiemDinhDoiTra_Service.java:330 · KiemDinhDoiTra_Service.java:330 | Mất dữ liệu phục vụ: Lưu chứng từ kết thúc nghĩa vụ và xử lý phần thiếu của hồ sơ kiểm định |
| chung_tu_thieu · Chứng từ xử lý thiếu hụt | KEEP | ? / KiemDinhDoiTra_Service.java:330 · KiemDinhDoiTra_Service.java:330 | Mất dữ liệu phục vụ: Lưu chứng từ kết thúc nghĩa vụ và xử lý phần thiếu của hồ sơ kiểm định |

## so_hoan_tien

**KEEP ở cấp bảng.** Chứng từ hoàn, số tiền, xác minh và ghi nhận thực chi. Khai báo tại src/main/resources/db/migration/V12__so_hoan_tien.sql:5. Màn hình của quy trình: src/main/resources/templates/order/refunds.html. Khóa ngoại tới lan_thanh_toan, nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_yeu_cau_hoan · Khóa khoản hoàn | KEEP | DonHang_Repository.java:30 / HoanTien_Repository.java:128 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_lan_thanh_toan · Lần thu gốc | KEEP | HoanTien_Repository.java:83 / HoanTien_Repository.java:128 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| cong_thanh_toan · Kênh thực thu | KEEP | DonHang_Repository.java:30 / HoanTien_Repository.java:128 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_tien_thuc_thu · Tiền thu đã xác minh | KEEP | HoanTien_Repository.java:83 / HoanTien_Repository.java:128 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_tien_yeu_cau · Tiền đề nghị hoàn | KEEP | DonHang_Repository.java:30 / HoanTien_Repository.java:128 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| trang_thai · Tiến độ hoàn | KEEP | DonHangCatalog_Repository.java:40 / HoanTien_Repository.java:120 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| nguon_thuc_thu · Nguồn xác minh thực thu | KEEP | HoanTien_Repository.java:83 / HoanTien_Repository.java:128 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| correlation_id · Liên kết sự kiện | KEEP | HoanTien_Repository.java:98 / HoanTien_Repository.java:128 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| khoa_idempotency · Khóa chống hoàn lặp | KEEP | HoanTien_Repository.java:92 / HoanTien_Repository.java:128 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_tao · Người lập | KEEP | HoanTien_Repository.java:92 / HoanTien_Repository.java:128 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_cap_nhat · Người cập nhật | KEEP | ? / HoanTien_Repository.java:120 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ngay_tao · Ngày lập | KEEP | DonHang_Repository.java:30 / HoanTien_Repository.java:128 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_cap_nhat · Mốc sửa gần nhất | UNCERTAIN | ? / HoanTien_Repository.java:120 | Cần xác minh đường sử dụng trước khi thay schema |
| ma_chung_tu · Mã chứng từ chi duy nhất | KEEP | DonHang_Repository.java:30 / HoanTien_Repository.java:120 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_thuc_chi · Ngày thực chi để tổng hợp dòng tiền | KEEP | DonHang_Repository.java:30 / HoanTien_Repository.java:120 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_hien_thi · Mã khoản hoàn để tra cứu | KEEP | HoanTien_Repository.java:83 / ? · DB V15__ma_nghiep_vu.sql:33 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## chien_dich_thong_bao

**KEEP ở cấp bảng.** Nội dung chiến dịch, điều kiện nhận, kênh và thời điểm gửi. Khai báo tại src/main/resources/db/migration/V14__thong_bao_khuyen_mai.sql:2. Màn hình của quy trình: src/main/resources/templates/notification/compose.html. Khóa ngoại tới nguoi_dung, phieu_giam_gia.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_chien_dich · Khóa chiến dịch | KEEP | ThongBaoKhuyenMai_Repository.java:51 / ThongBaoKhuyenMai_Repository.java:38 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_admin · Admin soạn | KEEP | ThongBaoKhuyenMai_Repository.java:51 / ThongBaoKhuyenMai_Repository.java:38 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| tieu_de · Tiêu đề hiển thị | KEEP | ThongBaoKhuyenMai_Repository.java:51 / ThongBaoKhuyenMai_Repository.java:38 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| noi_dung · Nội dung thông báo | KEEP | ThongBaoKhuyenMai_Repository.java:74 / ThongBaoKhuyenMai_Repository.java:38 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| duong_dan · Liên kết điều hướng | KEEP | ThongBaoKhuyenMai_Repository.java:74 / ThongBaoKhuyenMai_Repository.java:38 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| kieu_nguoi_nhan · Gửi toàn tập hay tập chỉ định | KEEP | ThongBaoKhuyenMai_Repository.java:74 / ThongBaoKhuyenMai_Repository.java:38 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_tao · Ngày soạn | KEEP | ThongBaoKhuyenMai_Repository.java:51 / ThongBaoKhuyenMai_Repository.java:38 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_gui · Ngày xác nhận gửi | KEEP | ThongBaoKhuyenMai_Repository.java:18 / ThongBaoKhuyenMai_Repository.java:97 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_nguoi_nhan · Số đích đã chốt | KEEP | ThongBaoKhuyenMai_Repository.java:74 / ThongBaoKhuyenMai_Repository.java:97 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| correlation_gui · Liên kết sự kiện gửi | KEEP | ? / ThongBaoKhuyenMai_Repository.java:97 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| kenh · Kênh phân phối | KEEP | ThongBaoKhuyenMai_Repository.java:51 / ThongBaoKhuyenMai_Repository.java:38 · DB V17__kenh_khuyen_mai_va_sao_luu.sql:2 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| loai · Loại thông báo | KEEP | ThongBaoKhuyenMai_Repository.java:74 / ThongBaoKhuyenMai_Repository.java:38 · DB V17__kenh_khuyen_mai_va_sao_luu.sql:3 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_phieu · Voucher liên quan | KEEP | PhieuGiamGia_Repository.java:119 / ThongBaoKhuyenMai_Repository.java:38 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| hieu_luc_tu · Bắt đầu hiệu lực | KEEP | ThongBaoKhuyenMai_Repository.java:74 / ThongBaoKhuyenMai_Repository.java:38 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| hieu_luc_den · Kết thúc hiệu lực | KEEP | ThongBaoKhuyenMai_Repository.java:74 / ThongBaoKhuyenMai_Repository.java:38 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| loc_xac_minh · Chỉ chọn email xác minh | KEEP | ThongBaoKhuyenMai_Repository.java:74 / ThongBaoKhuyenMai_Repository.java:38 · DB V17__kenh_khuyen_mai_va_sao_luu.sql:7 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| loc_dong_y · Chỉ chọn người đồng thuận | KEEP | ThongBaoKhuyenMai_Repository.java:74 / ThongBaoKhuyenMai_Repository.java:38 · DB V17__kenh_khuyen_mai_va_sao_luu.sql:8 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## muc_tieu_thong_bao

**KEEP ở cấp bảng.** Tập người nhận do quản trị chọn. Khai báo tại src/main/resources/db/migration/V14__thong_bao_khuyen_mai.sql:19. Màn hình của quy trình: src/main/resources/templates/notification/preview.html. Khóa ngoại tới chien_dich_thong_bao, nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_chien_dich · Chiến dịch có chọn đích | KEEP | ThongBaoKhuyenMai_Repository.java:88 / ThongBaoKhuyenMai_Repository.java:45 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_dung · Người được chỉ định | KEEP | ThongBaoKhuyenMai_Repository.java:88 / ThongBaoKhuyenMai_Repository.java:45 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## thong_bao_nguoi_dung

**KEEP ở cấp bảng.** Hộp thư và mốc đã đọc của từng khách. Khai báo tại src/main/resources/db/migration/V14__thong_bao_khuyen_mai.sql:27. Màn hình của quy trình: src/main/resources/templates/notification/inbox.html. Khóa ngoại tới chien_dich_thong_bao, nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_chien_dich · Thông báo từ chiến dịch | KEEP | ThongBaoKhuyenMai_Repository.java:128 / ThongBaoKhuyenMai_Repository.java:96 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_dung · Chủ hộp thư | KEEP | ThongBaoKhuyenMai_Repository.java:18 / ThongBaoKhuyenMai_Repository.java:96 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_doc · Mốc đánh dấu đã đọc | KEEP | ThongBaoKhuyenMai_Repository.java:109 / ThongBaoKhuyenMai_Repository.java:128 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## tuy_chon_thu

**KEEP ở cấp bảng.** Ý muốn hiện tại về email khuyến mãi. Khai báo tại src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql:11. Màn hình của quy trình: src/main/resources/templates/notification/preferences.html. Khóa ngoại tới nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_nguoi_dung · Khách đang có lựa chọn | KEEP | ThongBaoKhuyenMai_Repository.java:86 / ThuQuangCao_Service.java:25 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| dong_y · Trạng thái opt-in hiện tại | KEEP | ThongBaoKhuyenMai_Repository.java:86 / ThuQuangCao_Service.java:25 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| email_bam · Địa chỉ nhận đã băm | KEEP | ThongBaoKhuyenMai_Repository.java:86 / ThuQuangCao_Service.java:25 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_doi · Mốc đổi lựa chọn | KEEP | ThuQuangCao_Service.java:16 / ThuQuangCao_Service.java:25 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| nguon · Kênh ghi nhận lựa chọn | INFRASTRUCTURE | ? / ThuQuangCao_Service.java:25 · ThuQuangCao_Service.java:25 | Mất dữ liệu phục vụ: Nguồn và phiên bản chính sách của lựa chọn hiện tại, ghi theo thứ tự cột và duy trì cùng lịch sử |
| chinh_sach · Phiên bản chính sách | INFRASTRUCTURE | ? / ThuQuangCao_Service.java:25 · ThuQuangCao_Service.java:25 | Mất dữ liệu phục vụ: Nguồn và phiên bản chính sách của lựa chọn hiện tại, ghi theo thứ tự cột và duy trì cùng lịch sử |

## lich_su_dong_y

**INFRASTRUCTURE ở cấp bảng.** Chứng minh các lần thay đổi đồng thuận nhận thư. Khai báo tại src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql:16. Màn hình của quy trình: src/main/resources/templates/notification/preferences.html. Khóa ngoại tới nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma · Khóa sự kiện consent | KEEP | ? / ? · DB V17__kenh_khuyen_mai_va_sao_luu.sql:16 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_nguoi_dung · Khách thực hiện | KEEP | ? / ThuQuangCao_Service.java:30 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| dong_y · Quyết định tại thời điểm đó | INFRASTRUCTURE | ? / ThuQuangCao_Service.java:30 · ThuQuangCao_Service.java:30 | Mất dữ liệu phục vụ: Lưu bằng chứng từng lần đồng thuận gồm địa chỉ băm, nguồn và chính sách tại thời điểm quyết định |
| email_bam · Địa chỉ băm tại thời điểm đó | INFRASTRUCTURE | ? / ThuQuangCao_Service.java:30 · ThuQuangCao_Service.java:30 | Mất dữ liệu phục vụ: Lưu bằng chứng từng lần đồng thuận gồm địa chỉ băm, nguồn và chính sách tại thời điểm quyết định |
| ngay_doi · Thời gian sự kiện | INFRASTRUCTURE | ? / ThuQuangCao_Service.java:30 · ThuQuangCao_Service.java:30 | Mất dữ liệu phục vụ: Lưu bằng chứng từng lần đồng thuận gồm địa chỉ băm, nguồn và chính sách tại thời điểm quyết định |
| nguon · Nguồn thu nhận consent | INFRASTRUCTURE | ? / ThuQuangCao_Service.java:30 · ThuQuangCao_Service.java:30 | Mất dữ liệu phục vụ: Lưu bằng chứng từng lần đồng thuận gồm địa chỉ băm, nguồn và chính sách tại thời điểm quyết định |
| chinh_sach · Phiên bản chính sách đã chấp thuận | INFRASTRUCTURE | ? / ThuQuangCao_Service.java:30 · ThuQuangCao_Service.java:30 | Mất dữ liệu phục vụ: Lưu bằng chứng từng lần đồng thuận gồm địa chỉ băm, nguồn và chính sách tại thời điểm quyết định |

## chan_thu_quang_cao

**KEEP ở cấp bảng.** Chặn gửi quảng cáo theo email băm. Khai báo tại src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql:20. Màn hình của quy trình: src/main/resources/templates/notification/unsubscribe.html.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| email_bam · Digest địa chỉ phải ngừng gửi | KEEP | ThuQuangCao_Service.java:55 / ? | Truy vấn hoặc điều kiện đọc phải thay đổi |

## thu_quang_cao

**KEEP ở cấp bảng.** Hàng đợi gửi khuyến mãi, trạng thái và khóa hủy đăng ký. Khai báo tại src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql:22. Màn hình của quy trình: src/main/resources/templates/notification/compose.html. Khóa ngoại tới chien_dich_thong_bao, nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma · Khóa thư chờ gửi | KEEP | GuiThuQuangCao_Worker.java:75 / ? · DB V17__kenh_khuyen_mai_va_sao_luu.sql:22 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_chien_dich · Chiến dịch phát sinh | KEEP | ThuQuangCao_Service.java:104 / ThuQuangCao_Service.java:75 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_dung · Người nhận dự kiến | KEEP | ThuQuangCao_Service.java:33 / ThuQuangCao_Service.java:75 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| email_bam · Email băm để đối chiếu consent | KEEP | GuiThuQuangCao_Worker.java:75 / ThuQuangCao_Service.java:75 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| trang_thai · Tiến độ xử lý thư | KEEP | GuiThuQuangCao_Worker.java:70 / GuiThuQuangCao_Worker.java:70 · DB V17__kenh_khuyen_mai_va_sao_luu.sql:24 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| lan_thu · Số lần thử | KEEP | GuiThuQuangCao_Worker.java:92 / GuiThuQuangCao_Worker.java:84 · DB V17__kenh_khuyen_mai_va_sao_luu.sql:24 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| thu_lai · Mốc được thử tiếp theo | KEEP | GuiThuQuangCao_Worker.java:75 / GuiThuQuangCao_Worker.java:172 · DB V17__kenh_khuyen_mai_va_sao_luu.sql:25 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| bat_dau · Mốc bắt đầu xử lý | KEEP | GuiThuQuangCao_Worker.java:70 / GuiThuQuangCao_Worker.java:84 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| huy_bam · Digest khóa hủy đăng ký | KEEP | ThuQuangCao_Service.java:41 / GuiThuQuangCao_Worker.java:84 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## dieu_phoi_thu

**INFRASTRUCTURE ở cấp bảng.** Khóa điều phối worker email quảng cáo. Khai báo tại src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql:28. Dữ liệu hậu trường.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma · Khóa hàng singleton để tuần tự hóa worker | INFRASTRUCTURE | GuiThuQuangCao_Worker.java:69 / ? | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |

## tac_vu_sao_luu

**INFRASTRUCTURE ở cấp bảng.** Vòng đời bản sao, manifest và kết quả tác vụ. Khai báo tại src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql:31. Màn hình của quy trình: src/main/resources/templates/admin/backups.html. Khóa ngoại tới nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma · ID tác vụ | INFRASTRUCTURE | QuanLySaoLuu_Service.java:85 / QuanLySaoLuu_Service.java:57 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| ma_admin · Admin khởi tạo | INFRASTRUCTURE | QuanLySaoLuu_Service.java:91 / QuanLySaoLuu_Service.java:57 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| ngay_tao · Mốc tạo | INFRASTRUCTURE | QuanLySaoLuu_Service.java:41 / QuanLySaoLuu_Service.java:57 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| cap_nhat · Mốc cập nhật | INFRASTRUCTURE | QuanLySaoLuu_Service.java:103 / QuanLySaoLuu_Service.java:57 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| trang_thai · Tiến độ backup | INFRASTRUCTURE | QuanLySaoLuu_Service.java:54 / QuanLySaoLuu_Service.java:57 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| dung_luong · Số byte bản sao | INFRASTRUCTURE | QuanLySaoLuu_Service.java:41 / QuanLySaoLuu_Service.java:96 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| flyway · Phiên bản schema | INFRASTRUCTURE | QuanLySaoLuu_Service.java:41 / QuanLySaoLuu_Service.java:96 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| nguon · Nguồn bản sao | INFRASTRUCTURE | QuanLySaoLuu_Service.java:41 / QuanLySaoLuu_Service.java:96 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| sha256 · Digest để đối chiếu | INFRASTRUCTURE | QuanLySaoLuu_Service.java:107 / QuanLySaoLuu_Service.java:96 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| ghi_chu · Ghi chú vận hành | INFRASTRUCTURE | QuanLySaoLuu_Service.java:41 / QuanLySaoLuu_Service.java:96 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |

## nhat_ky_sao_luu

**INFRASTRUCTURE ở cấp bảng.** Audit các thao tác sao lưu. Khai báo tại src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql:36. Màn hình của quy trình: src/main/resources/templates/admin/backups.html. Khóa ngoại tới tac_vu_sao_luu.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma · Khóa sự kiện backup | INFRASTRUCTURE | QuanLySaoLuu_Service.java:44 / ? · DB V17__kenh_khuyen_mai_va_sao_luu.sql:36 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| tac_vu · Tham chiếu tác vụ | INFRASTRUCTURE | QuanLySaoLuu_Service.java:44 / QuanLySaoLuu_Service.java:63 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| ma_admin · Admin chịu trách nhiệm | INFRASTRUCTURE | QuanLySaoLuu_Service.java:44 / QuanLySaoLuu_Service.java:63 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| thao_tac · Hành động vận hành | INFRASTRUCTURE | QuanLySaoLuu_Service.java:44 / QuanLySaoLuu_Service.java:63 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |
| ngay · Thời gian hành động | INFRASTRUCTURE | QuanLySaoLuu_Service.java:44 / QuanLySaoLuu_Service.java:63 | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |

## dieu_phoi_sao_luu

**INFRASTRUCTURE ở cấp bảng.** Khóa điều phối tác vụ sao lưu. Khai báo tại src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql:39. Dữ liệu hậu trường.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma · Khóa hàng singleton điều phối worker backup | INFRASTRUCTURE | QuanLySaoLuu_Service.java:53 / ? | Thay đổi điều phối, kiểm chứng hoặc audit vận hành |

## lan_gui_quang_cao

**KEEP ở cấp bảng.** Đếm lần gửi trong cửa sổ giới hạn tốc độ. Khai báo tại src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql:42. Dữ liệu hậu trường. Khóa ngoại tới thu_quang_cao.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma · Khóa lần thử gửi | KEEP | ? / ? · DB V17__kenh_khuyen_mai_va_sao_luu.sql:42 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_thu · Thư liên quan | KEEP | ? / GuiThuQuangCao_Worker.java:83 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| bat_dau · Mốc tính cửa sổ giới hạn gửi | KEEP | GuiThuQuangCao_Worker.java:71 / GuiThuQuangCao_Worker.java:83 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## thu_tu_phieu_giam_gia_ngay

**KEEP ở cấp bảng.** Bộ đếm tuần tự cho mã voucher theo ngày. Khai báo tại src/main/resources/db/migration/V18__ma_phieu_giam_gia_tu_dong.sql:2. Màn hình của quy trình: src/main/resources/templates/admin/voucher/form.html.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ngay · Ngày Việt Nam dùng cấp mã | KEEP | PhieuGiamGia_Repository.java:93 / PhieuGiamGia_Repository.java:89 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| thu_tu · Số cuối đã cấp trong ngày | KEEP | PhieuGiamGia_Repository.java:93 / PhieuGiamGia_Repository.java:89 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## yeu_cau_tao_phieu_giam_gia

**KEEP ở cấp bảng.** Chống tạo voucher lặp khi submit lại, kể cả sau khi xóa. Khai báo tại src/main/resources/db/migration/V18__ma_phieu_giam_gia_tu_dong.sql:8. Màn hình của quy trình: src/main/resources/templates/admin/voucher/form.html.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_yeu_cau · UUID của lần submit | KEEP | PhieuGiamGia_Repository.java:70 / PhieuGiamGia_Repository.java:60 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_phieu_giam_gia · ID voucher được tạo thành công | KEEP | ? / PhieuGiamGia_Repository.java:70 · PhieuGiamGia_MariaDb_Test.java:393 | Mất dữ liệu phục vụ: Đối chiếu UUID yêu cầu với voucher đã cấp; PK của bảng mới là phần ngăn tạo lặp |

## bang_chung_doi_tra

**KEEP ở cấp bảng.** Chứng cứ đính kèm cho hồ sơ hậu mãi. Khai báo tại src/main/resources/db/migration/V21__loai_yeu_cau_doi_tra.sql:6. Màn hình của quy trình: src/main/resources/templates/return/detail.html. Khóa ngoại tới yeu_cau_doi_tra.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_tep · ID tệp lưu riêng | KEEP | BangChungDoiTra_Service.java:94 / BangChungDoiTra_Service.java:71 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_yeu_cau · Hồ sơ sở hữu tệp | KEEP | BangChungDoiTra_Service.java:94 / BangChungDoiTra_Service.java:71 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| mime · MIME đã nhận diện | KEEP | BangChungDoiTra_Service.java:94 / BangChungDoiTra_Service.java:71 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_byte · Kích thước chứng cứ | INFRASTRUCTURE | ? / BangChungDoiTra_Service.java:71 · BangChungDoiTra_Service.java:72 | Mất dữ liệu phục vụ: Ghi nhận kích thước và dấu vân tay của bằng chứng tại thời điểm tiếp nhận |
| sha256 · Digest của file gốc | INFRASTRUCTURE | ? / BangChungDoiTra_Service.java:71 · BangChungDoiTra_Service.java:72 | Mất dữ liệu phục vụ: Ghi nhận kích thước và dấu vân tay của bằng chứng tại thời điểm tiếp nhận |
| ngay_gui · Mốc tiếp nhận | KEEP | BangChungDoiTra_Service.java:94 / ? · DB V21__loai_yeu_cau_doi_tra.sql:11 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## nhat_ky_xu_ly_doi_tra

**KEEP ở cấp bảng.** Lịch sử xử lý và đối chiếu thao tác hậu mãi. Khai báo tại src/main/resources/db/migration/V21__loai_yeu_cau_doi_tra.sql:16. Màn hình của quy trình: src/main/resources/templates/return/detail.html. Khóa ngoại tới thao_tac_doi_tra, bien_the_san_pham.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_thao_tac · Lệnh xử lý liên quan | KEEP | KiemDinhDoiTra_Service.java:135 / KiemDinhDoiTra_Service.java:94 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ghi_chu · Ghi chú nghiệp vụ | KEEP | DoiTra_Repository.java:153 / KiemDinhDoiTra_Service.java:94 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_bien_the · SKU được điều chỉnh | KEEP | ? / KiemDinhDoiTra_Service.java:135 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ton_truoc · Tồn trước điều chỉnh | INFRASTRUCTURE | ? / KiemDinhDoiTra_Service.java:135 · KiemDinhDoiTra_Service.java:135 | Mất dữ liệu phục vụ: Ghi chênh lệch tồn trước và sau lệnh điều chỉnh thủ công của quản trị |
| ton_sau · Tồn sau điều chỉnh | INFRASTRUCTURE | ? / KiemDinhDoiTra_Service.java:135 · KiemDinhDoiTra_Service.java:135 | Mất dữ liệu phục vụ: Ghi chênh lệch tồn trước và sau lệnh điều chỉnh thủ công của quản trị |

## chi_muc_tu_van

**KEEP ở cấp bảng.** Chỉ mục tìm đoạn nguồn tương đồng khi bật MariaDB vector. Khai báo tại src/main/resources/db/vector/V22__chi_muc_tu_van.sql:2. Màn hình của quy trình: src/main/resources/templates/chat/index.html.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_vector · Khóa vật lý của dòng vector | KEEP | ? / ? · DB V22__chi_muc_tu_van.sql:2 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_doan · Định danh đoạn dùng đối chiếu và trả kết quả | KEEP | ChiMucVector_Repository.java:123 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| sku · SKU gắn với đoạn | UNCERTAIN | ? / ChiMucVector_Repository.java:88 · ChiMucVector_Repository.java:88 | Cần xác minh đường sử dụng trước khi thay schema |
| slug · Slug sản phẩm gắn với đoạn | UNCERTAIN | ? / ChiMucVector_Repository.java:88 · ChiMucVector_Repository.java:88 | Cần xác minh đường sử dụng trước khi thay schema |
| bam_noi_dung · Digest để bỏ qua nội dung chưa đổi | KEEP | ChiMucVector_Repository.java:123 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| cap_nhat · Mốc tái lập chỉ mục | UNCERTAIN | ? / ChiMucVector_Repository.java:88 · ChiMucVector_Repository.java:88 | Cần xác minh đường sử dụng trước khi thay schema |
| mo_hinh · Mô hình tạo embedding | KEEP | ChiMucVector_Repository.java:123 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_chieu · Số chiều để kiểm tra tương thích | KEEP | ChiMucVector_Repository.java:123 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| cong_khai · Cho phép truy hồi nguồn công khai | KEEP | ChiMucVector_Repository.java:123 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| vector_nguon · Embedding cho tìm kiếm cosine | KEEP | ChiMucVector_Repository.java:123 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## cuoc_ho_tro

**KEEP ở cấp bảng.** Hộp hỗ trợ gắn với một yêu cầu hậu mãi. Khai báo tại src/main/resources/db/migration/V23__tro_chuyen_ho_tro.sql:2. Màn hình của quy trình: src/main/resources/templates/support/room.html. Khóa ngoại tới yeu_cau_doi_tra.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_yeu_cau · Hồ sơ đổi hàng mở phòng | KEEP | HoTro_Service.java:65 / HoTro_Service.java:95 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| da_xu_ly · Cờ đã xử lý | KEEP | HoTro_Service.java:65 / HoTro_Service.java:108 · DB V23__tro_chuyen_ho_tro.sql:3 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| cap_nhat · Mốc sắp hộp thư hỗ trợ | KEEP | HoTro_Service.java:65 / HoTro_Service.java:108 · DB V23__tro_chuyen_ho_tro.sql:4 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## tin_ho_tro

**KEEP ở cấp bảng.** Tin nhắn giữa chủ hồ sơ và nhân viên, chống gửi trùng. Khai báo tại src/main/resources/db/migration/V23__tro_chuyen_ho_tro.sql:10. Màn hình của quy trình: src/main/resources/templates/support/room.html. Khóa ngoại tới cuoc_ho_tro, nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_tin · Khóa tin và con trỏ phân trang | KEEP | HoTro_Service.java:65 / ? · DB V23__tro_chuyen_ho_tro.sql:10 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_yeu_cau · Phòng nhận tin | KEEP | HoTro_Service.java:65 / HoTro_Service.java:105 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_gui · Tài khoản người gửi | KEEP | HoTro_Service.java:97 / HoTro_Service.java:105 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| tu_nhan_vien · Phân biệt tin nhân viên | KEEP | HoTro_Service.java:65 / HoTro_Service.java:105 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_gui · UUID gửi để chống tạo trùng | KEEP | HoTro_Service.java:97 / HoTro_Service.java:105 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| noi_dung · Nội dung trao đổi | KEEP | HoTro_Service.java:81 / HoTro_Service.java:105 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ngay_gui · Thời điểm gửi và căn cứ giới hạn tốc độ | KEEP | HoTro_Service.java:81 / ? · DB V23__tro_chuyen_ho_tro.sql:16 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## doc_tin_ho_tro

**KEEP ở cấp bảng.** Con trỏ đọc tin của từng người trong cuộc hỗ trợ. Khai báo tại src/main/resources/db/migration/V23__tro_chuyen_ho_tro.sql:25. Màn hình của quy trình: src/main/resources/templates/support/room.html. Khóa ngoại tới cuoc_ho_tro, nguoi_dung.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_yeu_cau · Phòng đang đọc | KEEP | HoTro_Service.java:65 / HoTro_Service.java:121 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_nguoi_doc · Người đọc | KEEP | HoTro_Service.java:65 / HoTro_Service.java:121 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| ma_tin_cuoi · Mốc tin cuối đã đọc | KEEP | HoTro_Service.java:65 / HoTro_Service.java:121 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## chi_muc_tu_van_json

**KEEP ở cấp bảng.** Chỉ mục tư vấn lưu embedding JSON khi dùng chế độ JSON. Khai báo tại src/main/resources/db/migration/V24__chi_muc_tu_van_json.sql:2. Màn hình của quy trình: src/main/resources/templates/chat/index.html.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_vector · Khóa vật lý của dòng vector | KEEP | ? / ? · DB V24__chi_muc_tu_van_json.sql:2 | Phải thiết kế lại khóa, chỉ mục hoặc ràng buộc liên quan |
| ma_doan · Định danh đoạn dùng đối chiếu và trả kết quả | KEEP | ChiMucVector_Repository.java:117 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| loai_nguon · Loại nguồn tách từ ID | UNCERTAIN | ? / ChiMucVector_Repository.java:88 | Cần xác minh đường sử dụng trước khi thay schema |
| ma_nguon · Phần mã nguồn của ID đoạn | UNCERTAIN | ? / ChiMucVector_Repository.java:88 | Cần xác minh đường sử dụng trước khi thay schema |
| sku · SKU gắn với đoạn | UNCERTAIN | ? / ChiMucVector_Repository.java:88 | Cần xác minh đường sử dụng trước khi thay schema |
| slug · Slug sản phẩm gắn với đoạn | UNCERTAIN | ? / ChiMucVector_Repository.java:88 | Cần xác minh đường sử dụng trước khi thay schema |
| thu_tu · Vị trí đoạn trong nguồn | UNCERTAIN | ? / ChiMucVector_Repository.java:88 | Cần xác minh đường sử dụng trước khi thay schema |
| bam_noi_dung · Digest để bỏ qua nội dung chưa đổi | KEEP | ChiMucVector_Repository.java:117 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| cap_nhat · Mốc tái lập chỉ mục | UNCERTAIN | ? / ChiMucVector_Repository.java:88 | Cần xác minh đường sử dụng trước khi thay schema |
| mo_hinh · Mô hình tạo embedding | KEEP | ChiMucVector_Repository.java:117 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| so_chieu · Số chiều để kiểm tra tương thích | KEEP | ChiMucVector_Repository.java:117 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| cong_khai · Cho phép truy hồi nguồn công khai | KEEP | ChiMucVector_Repository.java:117 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |
| vector_nguon · Embedding JSON dùng cho tìm kiếm cosine | KEEP | ChiMucVector_Repository.java:117 / ChiMucVector_Repository.java:88 | Truy vấn hoặc điều kiện đọc phải thay đổi |

## luu_tru_oauth_v6

**INFRASTRUCTURE ở cấp bảng.** Ảnh chụp danh tính OAuth V6 trước khi bỏ cột legacy. Khai báo tại src/main/resources/db/migration/V26__luu_tru_va_bo_oauth_legacy.sql:3. Dữ liệu hậu trường.

| Cột và mục đích | Phân loại | Đọc / ghi tĩnh | Tác động khi bỏ |
|---|---|---|---|
| ma_nguoi_dung · ID tài khoản chép từ nguoi_dung | INFRASTRUCTURE | ? / ? | Mất snapshot OAuth V6 được lưu bằng migration |
| vai_tro · Vai trò ở thời điểm lưu trữ | INFRASTRUCTURE | ? / ? | Mất snapshot OAuth V6 được lưu bằng migration |
| nha_cung_cap · Provider trong schema V6 | INFRASTRUCTURE | ? / ? | Mất snapshot OAuth V6 được lưu bằng migration |
| ma_dinh_danh_nha_cung_cap · Subject của provider trong schema V6 | INFRASTRUCTURE | ? / ? | Mất snapshot OAuth V6 được lưu bằng migration |

## Đối tượng do framework quản lý và dữ liệu MongoDB

### Hạ tầng MariaDB

Location chính có 24 migration tới V26. Location tùy chọn db/vector có V22 và V25, với journal riêng. Tại mốc này có 59 bảng và 376 cột mặc định, hoặc 60 bảng và 386 cột khi thêm native vector. Bảng metadata Flyway và sequence được ghi riêng.

- **INFRASTRUCTURE**. `flyway_schema_history` ghi thứ tự áp dụng, version, description, type, script, checksum, người và mốc cài đặt, thời gian chạy và success. Backup đọc version cuối thành công theo installed_rank tại `scripts/backup/archive.py:45`. `lich_su_vector` là journal độc lập mà Flyway được cấu hình tại `ChiMucVector_Repository.java:38`. Bỏ bất kỳ journal nào có thể làm sai quyết định baseline, validate hoặc migrate sau restore. Hình dạng vật lý của bảng framework trên deployment chưa được đối chiếu bằng SHOW CREATE TABLE.
- **INFRASTRUCTURE**. 8 sequence và 8 trigger BEFORE INSERT của V15–V16 cấp mã nghiệp vụ. Hàm định dạng ở `V15__ma_nghiep_vu.sql:2`, trigger đơn ở dòng 8. V20:2–6 dùng lại hàm và sequence sản phẩm để backfill trước khi cấp mã SKU. Khoảng trống số sau rollback được chấp nhận theo CORE-01. Không đồng nhất mã hiển thị với PK/FK.
- **KEEP**. `application-dev.properties` và `application-prod.properties` bật Flyway và Hibernate validate. `@Column(insertable=false,updatable=false)` có thể biểu thị phía DB cấp giá trị. Ví dụ `model/MucDanhMucSanPhamThuongHieu.java:9`. Các trường của superclass áp dụng cho danh_muc, thuong_hieu và san_pham.
- **SQL động**. `PhieuGiamGia_Repository.java:268–291` sinh tên bảng/cột từ enum bốn chiều. `GioHang_Repository.java:14–24,41–58` ghép SELECT, nguồn JOIN và điều kiện hiển thị. `QuanLySaoLuu_Service.java:41` dùng SELECT * cho màn hình backup. CSV tách đọc/ghi có thể quy về bảng khỏi các tham chiếu cùng literal còn mơ hồ. Trường rỗng trong cột bằng chứng là chưa phát hiện bằng phương pháp đó. Với INSERT/UPDATE tài liệu liệt kê các cột đích; DELETE nguyên hàng có tác động tới toàn bộ cột. Đường dẫn đến literal trong test hoặc migration không được tính thành consumer runtime.

### MongoDB

Mongo dùng document động. Danh mục sau mô tả các trường ứng dụng tạo hoặc dùng trong repository, không suy diễn field từ database người dùng. Các số liệu cột ở trên áp dụng cho MariaDB.

| Collection và trường | Đọc và tác dụng | Ghi, ràng buộc và ảnh hưởng nếu bỏ |
|---|---|---|
| danh_gia · id (_id), maChiTietDonHang, maDonHang, dauVetDon, maNguoiDung, maSanPham, maBienThe | Nhận diện review, đối chiếu chủ đơn và snapshot mua theo SKU, lọc danh sách theo sản phẩm/người viết. dauVetDon có thể vắng ở document cũ. | `model/DanhGia_Document.java:25–37`, `repository/MongoDanhGia_Store.java:120–131`. Unique index trên dòng đơn. Bỏ key hoặc snapshot phá đối chiếu/review đúng một lần. KEEP. |
| danh_gia · tenHienThi, soSao, noiDung, hienThi, ngayDuyet | Tên công khai, điểm và nội dung cho trang sản phẩm. Cờ và mốc duyệt phân biệt chờ duyệt với đã ẩn. | `MongoDanhGia_Store.java:126–145,182–200`. Chỉnh nội dung đưa về chờ duyệt. KEEP. |
| danh_gia · phienBan, ngayTao, ngayCapNhat | Chặn duyệt phiên bản cũ, xếp thứ tự và theo dõi lần cập nhật. | `DanhGia_Document.java:17–20,50–53`, `MongoDanhGia_Store.java:187–195`. Index có kiểm tra khi khởi động tại dòng 86–89. INFRASTRUCTURE cho phiên bản/index, KEEP cho thời gian. |
| cuoc_tu_van · maNguoiDung, maCuoc, schema, state, version, createdAt, last, workAt, pending, maxEnd | Ownership, schema tài liệu, xuất bản lượt, CAS ghi đồng thời, lịch dọn và phân trang cuộc trò chuyện. | `repository/LichSuTuVan_Store.java:102–116,136–150,174–189,240–242`. Bỏ state/version/pending có thể phát lại lượt dở dang hoặc phục hồi nội dung đang xóa. KEEP/INFRASTRUCTURE theo vai trò. |
| luot_tu_van · maNguoiDung, maCuoc, seq, key, q và a (mỗi bên có text, at, end) | Tìm đúng slot theo chủ và cuộc, retry theo key, lọc hạn của từng câu hỏi/trả lời khi đọc lịch sử. | `LichSuTuVan_Store.java:112,122,139–148,164–176,196–202`. Cấp trước 32 slot, không insert lại slot đã bị xóa trong publish. KEEP. |
| bien_nhan_xoa · maNguoiDung, maCuoc, deletedAt, schema | Bằng chứng xóa, dùng cả khi reconcile backup. Không chứa nội dung hội thoại. | `LichSuTuVan_Store.java:75–89,218–222` và `scripts/ai-history/reconcile-restore.js:23–27,52`. Index compound/TTL và định danh ledger phụ thuộc chính sách backup. INFRASTRUCTURE. |

Đường dẫn Java rút gọn ở đây tính từ `src/main/java/com/beautyshop/`; với tên file đơn lẻ, dùng class cùng tên trong chỉ mục Java. Chưa có quan sát database đang chạy để đếm các trường ngoài model, bản ghi trước migration hoặc các truy vấn từ hệ thống khác.
