# BÁO CÁO ĐỒ ÁN

## Website bán mỹ phẩm đa thương hiệu — BeautyShop

[CẦN BỔ SUNG: tên trường, khoa, lớp, giảng viên, tên đề tài chính thức và thông tin thành viên.]

Nhóm theo vai trò A–D · 26/11/2026 · main 38fb1ca + thay đổi working tree AUTH-03.

# MỤC LỤC

- LỜI MỞ ĐẦU
- CHƯƠNG 1. GIỚI THIỆU
- 1.1 Tổng quan
- 1.2 Mục tiêu đề tài
- 1.3 Phạm vi đề tài
- 1.4 Mô tả yêu cầu chức năng
- 1.5 Mô tả yêu cầu phi chức năng
- CHƯƠNG 2. PHÂN TÍCH
- 2.1 Mô hình Use case
- 2.2 Danh sách các tác nhân và mô tả
- 2.3 Danh sách Use case và mô tả
- 2.4 Đặc tả các yêu cầu chức năng
- CHƯƠNG 3. THIẾT KẾ VÀ HIỆN THỰC
- 3.1 Mô hình lớp (Class Diagram)
- 3.1.1 Mô hình
- 3.1.2 Đặc tả lớp
- 3.2 Cơ sở dữ liệu
- 3.2.1 Mô hình EER
- 3.2.2 Mô hình cơ sở dữ liệu quan hệ
- 3.2.3 Các ràng buộc toàn vẹn trong CSDL
- 3.3 Phân luồng màn hình của ứng dụng
- 3.4 Màn hình của ứng dụng
- 3.5 Kiểm thử chức năng ứng dụng
- 3.5.1 Những yêu cầu về tài nguyên cho kiểm thử ứng dụng
- 3.5.2 Danh sách các tình huống để kiểm tra ứng dụng
- CHƯƠNG 4. KẾT LUẬN
- 4.1 Kết quả đạt được
- 4.2 Hạn chế của đồ án
- 4.3 Hướng phát triển
- CHƯƠNG 5. KHỞI NGHIỆP
- 5.1 Ý tưởng và vấn đề khách hàng
- 5.2 Khách hàng mục tiêu và giá trị cung cấp
- 5.3 Mô hình kinh doanh và nguồn thu
- 5.4 Kênh tiếp cận và cách vận hành
- 5.5 Nguồn lực, chi phí và đánh giá khả thi
- 5.6 Rủi ro và lộ trình phát triển
- TÀI LIỆU THAM KHẢO
- Tiếng Việt
- PHỤ LỤC
- A. Cài đặt và thao tác demo
- B. Bảng route và truy vết
- C. Phân công theo tài liệu dự án
- D. Dữ liệu và hình ảnh

# DANH MỤC CÁC HÌNH VẼ

- Hình 2.1. Use case tổng quát theo nhóm nghiệp vụ
- Hình 2.2. Hoạt động UC-001 – Xem và lọc catalog
- Hình 2.3. Tuần tự UC-001 – Xem và lọc catalog
- Hình 2.4. Hoạt động UC-002 – Xem chi tiết và chọn SKU
- Hình 2.5. Tuần tự UC-002 – Xem chi tiết và chọn SKU
- Hình 2.6. Hoạt động UC-003 – Đăng ký bằng OTP
- Hình 2.7. Tuần tự UC-003 – Đăng ký bằng OTP
- Hình 2.8. Hoạt động UC-004 – Đăng nhập bằng mật khẩu
- Hình 2.9. Tuần tự UC-004 – Đăng nhập bằng mật khẩu
- Hình 2.10. Hoạt động UC-005 – Đăng xuất
- Hình 2.11. Tuần tự UC-005 – Đăng xuất
- Hình 2.12. Hoạt động UC-006 – Đăng nhập Google hoặc GitHub
- Hình 2.13. Tuần tự UC-006 – Đăng nhập Google hoặc GitHub
- Hình 2.14. Hoạt động UC-007 – Yêu cầu khôi phục mật khẩu
- Hình 2.15. Tuần tự UC-007 – Yêu cầu khôi phục mật khẩu
- Hình 2.16. Hoạt động UC-008 – Đặt mật khẩu mới từ link
- Hình 2.17. Tuần tự UC-008 – Đặt mật khẩu mới từ link
- Hình 2.18. Hoạt động UC-009 – Đổi hoặc thiết lập mật khẩu trong phiên
- Hình 2.19. Tuần tự UC-009 – Đổi hoặc thiết lập mật khẩu trong phiên
- Hình 2.20. Hoạt động UC-010 – Liên kết danh tính OAuth
- Hình 2.21. Tuần tự UC-010 – Liên kết danh tính OAuth
- Hình 2.22. Hoạt động UC-011 – Gỡ danh tính OAuth
- Hình 2.23. Tuần tự UC-011 – Gỡ danh tính OAuth
- Hình 2.24. Hoạt động UC-012 – Xem và cập nhật hồ sơ
- Hình 2.25. Tuần tự UC-012 – Xem và cập nhật hồ sơ
- Hình 2.26. Hoạt động UC-013 – Lưu địa chỉ giao hàng
- Hình 2.27. Tuần tự UC-013 – Lưu địa chỉ giao hàng
- Hình 2.28. Hoạt động UC-014 – Xóa địa chỉ
- Hình 2.29. Tuần tự UC-014 – Xóa địa chỉ
- Hình 2.30. Hoạt động UC-015 – Quản lý giỏ hàng
- Hình 2.31. Tuần tự UC-015 – Quản lý giỏ hàng
- Hình 2.32. Hoạt động UC-016 – Tính lại báo giá và voucher
- Hình 2.33. Tuần tự UC-016 – Tính lại báo giá và voucher
- Hình 2.34. Hoạt động UC-017 – Đặt đơn COD
- Hình 2.35. Tuần tự UC-017 – Đặt đơn COD
- Hình 2.36. Hoạt động UC-018 – Khởi tạo và thử lại MoMo
- Hình 2.37. Tuần tự UC-018 – Khởi tạo và thử lại MoMo
- Hình 2.38. Hoạt động UC-019 – Xử lý IPN và đối soát MoMo
- Hình 2.39. Tuần tự UC-019 – Xử lý IPN và đối soát MoMo
- Hình 2.40. Hoạt động UC-020 – Xem lịch sử và chi tiết đơn
- Hình 2.41. Tuần tự UC-020 – Xem lịch sử và chi tiết đơn
- Hình 2.42. Hoạt động UC-021 – Hủy đơn của mình
- Hình 2.43. Tuần tự UC-021 – Hủy đơn của mình
- Hình 2.44. Hoạt động UC-022 – Quản lý danh sách yêu thích
- Hình 2.45. Tuần tự UC-022 – Quản lý danh sách yêu thích
- Hình 2.46. Hoạt động UC-023 – Tạo đánh giá dòng hàng
- Hình 2.47. Tuần tự UC-023 – Tạo đánh giá dòng hàng
- Hình 2.48. Hoạt động UC-024 – Sửa đánh giá đã gửi
- Hình 2.49. Tuần tự UC-024 – Sửa đánh giá đã gửi
- Hình 2.50. Hoạt động UC-025 – Gửi yêu cầu đổi trả
- Hình 2.51. Tuần tự UC-025 – Gửi yêu cầu đổi trả
- Hình 2.52. Hoạt động UC-026 – Theo dõi đổi trả
- Hình 2.53. Tuần tự UC-026 – Theo dõi đổi trả
- Hình 2.54. Hoạt động UC-027 – Lưu danh mục, thương hiệu và sản phẩm
- Hình 2.55. Tuần tự UC-027 – Lưu danh mục, thương hiệu và sản phẩm
- Hình 2.56. Hoạt động UC-028 – Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ
- Hình 2.57. Tuần tự UC-028 – Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ
- Hình 2.58. Hoạt động UC-029 – Lưu SKU, giá, tồn và ảnh
- Hình 2.59. Tuần tự UC-029 – Lưu SKU, giá, tồn và ảnh
- Hình 2.60. Hoạt động UC-030 – Ngừng hoạt động SKU
- Hình 2.61. Tuần tự UC-030 – Ngừng hoạt động SKU
- Hình 2.62. Hoạt động UC-031 – Xử lý đơn và xác nhận thu tiền
- Hình 2.63. Tuần tự UC-031 – Xử lý đơn và xác nhận thu tiền
- Hình 2.64. Hoạt động UC-032 – Khóa hoặc mở tài khoản
- Hình 2.65. Tuần tự UC-032 – Khóa hoặc mở tài khoản
- Hình 2.66. Hoạt động UC-033 – Yêu cầu gửi link hỗ trợ mật khẩu
- Hình 2.67. Tuần tự UC-033 – Yêu cầu gửi link hỗ trợ mật khẩu
- Hình 2.68. Hoạt động UC-034 – Tạo, sửa và ngừng voucher
- Hình 2.69. Tuần tự UC-034 – Tạo, sửa và ngừng voucher
- Hình 2.70. Hoạt động UC-035 – Xóa voucher chưa có lịch sử
- Hình 2.71. Tuần tự UC-035 – Xóa voucher chưa có lịch sử
- Hình 2.72. Hoạt động UC-036 – Duyệt hoặc ẩn đánh giá
- Hình 2.73. Tuần tự UC-036 – Duyệt hoặc ẩn đánh giá
- Hình 2.74. Hoạt động UC-037 – Xử lý yêu cầu đổi trả
- Hình 2.75. Tuần tự UC-037 – Xử lý yêu cầu đổi trả
- Hình 2.76. Hoạt động UC-038 – Xem thống kê theo kỳ
- Hình 2.77. Tuần tự UC-038 – Xem thống kê theo kỳ
- Hình 2.78. Hoạt động UC-039 – Tra cứu FAQ và hỏi trợ lý catalog
- Hình 2.79. Tuần tự UC-039 – Tra cứu FAQ và hỏi trợ lý catalog
- Hình 2.80. Hoạt động UC-040 – Nạp lại nguồn tư vấn
- Hình 2.81. Tuần tự UC-040 – Nạp lại nguồn tư vấn
- Hình 2.82. Hoạt động UC-041 – Gửi biểu mẫu tư vấn da
- Hình 2.83. Tuần tự UC-041 – Gửi biểu mẫu tư vấn da
- Hình 3.1. Lớp catalog và biến thể
- Hình 3.2. Lớp xác thực và hồ sơ
- Hình 3.3. Lớp xử lý COD theo tầng
- Hình 3.4. EER catalog và sổ địa chỉ
- Hình 3.5. EER đơn hàng và thanh toán
- Hình 3.6. Điều hướng Guest
- Hình 3.7. Điều hướng Customer
- Hình 3.8. Điều hướng Admin
- Hình 3.9. Trang chủ (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)
- Hình 3.10. Danh sách sản phẩm (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)
- Hình 3.11. Chi tiết SKU (checkpoint DATA-01 ngày 26/11/2026, không đồng nhất phiên REPORT-01)
- Hình 3.12. Đăng nhập (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)
- Hình 3.13. Đăng ký và xác minh (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)
- Hình 3.14. Quên mật khẩu (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)
- Hình 3.15. Giỏ hàng (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)
- Hình 3.16. Dashboard (checkpoint UI-01C ngày 26/11/2026, không đồng nhất phiên REPORT-01)
- Hình 3.17. Tra cứu FAQ và chat (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)
- Hình 3.18. Biểu mẫu tư vấn da (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)

# DANH MỤC CÁC BẢNG BIỂU

- Bảng 1.1. Yêu cầu chức năng
- Bảng 1.2. Yêu cầu phi chức năng
- Bảng 2.1. Danh sách use case
- Bảng 2.2. Luồng chính UC-001
- Bảng 2.3. Luồng chính UC-002
- Bảng 2.4. Luồng chính UC-003
- Bảng 2.5. Luồng chính UC-004
- Bảng 2.6. Luồng chính UC-005
- Bảng 2.7. Luồng chính UC-006
- Bảng 2.8. Luồng chính UC-007
- Bảng 2.9. Luồng chính UC-008
- Bảng 2.10. Luồng chính UC-009
- Bảng 2.11. Luồng chính UC-010
- Bảng 2.12. Luồng chính UC-011
- Bảng 2.13. Luồng chính UC-012
- Bảng 2.14. Luồng chính UC-013
- Bảng 2.15. Luồng chính UC-014
- Bảng 2.16. Luồng chính UC-015
- Bảng 2.17. Luồng chính UC-016
- Bảng 2.18. Luồng chính UC-017
- Bảng 2.19. Luồng chính UC-018
- Bảng 2.20. Luồng chính UC-019
- Bảng 2.21. Luồng chính UC-020
- Bảng 2.22. Luồng chính UC-021
- Bảng 2.23. Luồng chính UC-022
- Bảng 2.24. Luồng chính UC-023
- Bảng 2.25. Luồng chính UC-024
- Bảng 2.26. Luồng chính UC-025
- Bảng 2.27. Luồng chính UC-026
- Bảng 2.28. Luồng chính UC-027
- Bảng 2.29. Luồng chính UC-028
- Bảng 2.30. Luồng chính UC-029
- Bảng 2.31. Luồng chính UC-030
- Bảng 2.32. Luồng chính UC-031
- Bảng 2.33. Luồng chính UC-032
- Bảng 2.34. Luồng chính UC-033
- Bảng 2.35. Luồng chính UC-034
- Bảng 2.36. Luồng chính UC-035
- Bảng 2.37. Luồng chính UC-036
- Bảng 2.38. Luồng chính UC-037
- Bảng 2.39. Luồng chính UC-038
- Bảng 2.40. Luồng chính UC-039
- Bảng 2.41. Luồng chính UC-040
- Bảng 2.42. Luồng chính UC-041
- Bảng 3.1. Thuộc tính NguoiDung
- Bảng 3.2. Thuộc tính DanhTinhOAuth
- Bảng 3.3. Thuộc tính YeuCauDatLaiMatKhau
- Bảng 3.4. Thuộc tính NhatKyQuanTri
- Bảng 3.5. Thuộc tính DiaChiNguoiDung
- Bảng 3.6. Thuộc tính DanhMuc
- Bảng 3.7. Thuộc tính ThuongHieu
- Bảng 3.8. Thuộc tính SanPham
- Bảng 3.9. Thuộc tính BienTheSanPham
- Bảng 3.10. Thuộc tính MucDanhMucSanPhamThuongHieu
- Bảng 3.11. Thuộc tính DanhGia_Document
- Bảng 3.12. Chữ ký phương thức chính
- Bảng 3.13. Lịch sử Flyway trên schema local
- Bảng 3.14. Từ điển bai_viet_faq
- Bảng 3.15. Từ điển bien_the_san_pham
- Bảng 3.16. Từ điển chi_tiet_doi_tra
- Bảng 3.17. Từ điển chi_tiet_don_hang
- Bảng 3.18. Từ điển chi_tiet_gio_hang
- Bảng 3.19. Từ điển danh_gia
- Bảng 3.20. Từ điển danh_muc
- Bảng 3.21. Từ điển danh_tinh_oauth
- Bảng 3.22. Từ điển dia_chi_nguoi_dung
- Bảng 3.23. Từ điển don_hang
- Bảng 3.24. Từ điển ghi_nhan_gop_gio_hang
- Bảng 3.25. Từ điển ghi_nhan_tru_kho_cod
- Bảng 3.26. Từ điển gio_hang
- Bảng 3.27. Từ điển lan_thanh_toan
- Bảng 3.28. Từ điển nguoi_dung
- Bảng 3.29. Từ điển nhat_ky_quan_tri
- Bảng 3.30. Từ điển phieu_giam_gia
- Bảng 3.31. Từ điển san_pham
- Bảng 3.32. Từ điển san_pham_yeu_thich
- Bảng 3.33. Từ điển tam_giu_phieu_giam_gia
- Bảng 3.34. Từ điển tam_giu_ton_kho
- Bảng 3.35. Từ điển thuong_hieu
- Bảng 3.36. Từ điển van_chuyen
- Bảng 3.37. Từ điển yeu_cau_dat_lai_mat_khau
- Bảng 3.38. Từ điển yeu_cau_doi_tra
- Bảng 3.39. Các ràng buộc toàn vẹn
- Bảng 3.40. Chi tiết TC-001
- Bảng 3.41. Chi tiết TC-002
- Bảng 3.42. Chi tiết TC-003
- Bảng 3.43. Chi tiết TC-004
- Bảng 3.44. Chi tiết TC-005
- Bảng 3.45. Chi tiết TC-006
- Bảng 3.46. Chi tiết TC-007
- Bảng 3.47. Chi tiết TC-008
- Bảng 3.48. Chi tiết TC-009
- Bảng 3.49. Chi tiết TC-010
- Bảng 3.50. Chi tiết TC-011
- Bảng 3.51. Chi tiết TC-012
- Bảng 3.52. Chi tiết TC-013
- Bảng 3.53. Chi tiết TC-014
- Bảng 3.54. Chi tiết TC-015
- Bảng 3.55. Chi tiết TC-016
- Bảng 3.56. Chi tiết TC-017
- Bảng 3.57. Chi tiết TC-018
- Bảng 3.58. Chi tiết TC-019
- Bảng 3.59. Chi tiết TC-020
- Bảng 3.60. Chi tiết TC-021
- Bảng 3.61. Chi tiết TC-022
- Bảng 3.62. Chi tiết TC-023
- Bảng 3.63. Chi tiết TC-024
- Bảng 3.64. Chi tiết TC-025
- Bảng 3.65. Chi tiết TC-026
- Bảng 3.66. Chi tiết TC-027
- Bảng 3.67. Chi tiết TC-028
- Bảng 3.68. Chi tiết TC-029
- Bảng 3.69. Chi tiết TC-030
- Bảng 3.70. Chi tiết TC-031
- Bảng 3.71. Chi tiết TC-032
- Bảng 3.72. Chi tiết TC-033
- Bảng 3.73. Chi tiết TC-034
- Bảng 3.74. Chi tiết TC-035
- Bảng 3.75. Chi tiết TC-036
- Bảng 3.76. Chi tiết TC-037
- Bảng 3.77. Chi tiết TC-038
- Bảng 3.78. Chi tiết TC-039
- Bảng 3.79. Chi tiết TC-040
- Bảng 3.80. Chi tiết TC-041
- Bảng 3.81. Chi tiết TC-042
- Bảng 3.82. Chi tiết TC-043
- Bảng 3.83. Chi tiết TC-044
- Bảng 3.84. Chi tiết TC-045
- Bảng 3.85. Chi tiết TC-046
- Bảng 3.86. Chi tiết TC-047
- Bảng 3.87. Chi tiết TC-048
- Bảng 3.88. Chi tiết TC-049
- Bảng 3.89. Chi tiết TC-050
- Bảng 3.90. Chi tiết TC-051
- Bảng 3.91. Chi tiết TC-052
- Bảng 3.92. Chi tiết TC-053
- Bảng 3.93. Chi tiết TC-054
- Bảng 3.94. Chi tiết TC-055
- Bảng 3.95. Chi tiết TC-056
- Bảng 3.96. Chi tiết TC-057

# LỜI MỞ ĐẦU

Khi cùng một sản phẩm mỹ phẩm có nhiều dung tích hoặc quy cách, thông tin khách chọn phải theo đúng biến thể từ trang chi tiết đến giỏ và đơn hàng. Nếu giá và tồn chỉ được hiển thị ở trình duyệt, báo giá có thể sai khi khách quay lại giỏ hoặc khi hai người cùng đặt SKU cuối. Sau khi đặt, khách cần theo dõi đúng đơn của mình, còn người quản trị cần biết khi nào hàng đã giao và khi nào đã thu tiền.

Nhóm chọn xây dựng BeautyShop để thực hành thiết kế quy trình trên trong mô hình một cửa hàng bán trực tiếp cho khách. Luồng chính đi từ catalog, tài khoản và giỏ hàng đến đặt COD, xử lý đơn, giao hàng và xác nhận thu tiền. Báo cáo trình bày các yêu cầu, thiết kế, cài đặt và bằng chứng kiểm thử của từng phần. Các tích hợp cần hạ tầng bên ngoài được trình bày theo mức kiểm chứng thực tế.

| Thuật ngữ | Ý nghĩa trong báo cáo |
|---|---|
| SKU | Định danh biến thể bán được, có giá và tồn riêng. |
| COD | Thanh toán khi nhận hàng. |
| OTP / BCrypt | Mã dùng một lần / thuật toán băm mật khẩu. |
| IPN / HMAC | Thông báo thanh toán máy chủ đến máy chủ / mã xác thực thông điệp bằng khóa. |
| RAG | Sinh câu trả lời có truy xuất nguồn trước khi gọi mô hình. |
| CSRF / DTO | Giả mạo yêu cầu theo phiên / đối tượng truyền dữ liệu giữa các tầng. |
| PRG / EER | POST–Redirect–GET / mô hình thực thể–liên kết mở rộng. |


# CHƯƠNG 1. GIỚI THIỆU

## 1.1 Tổng quan

BeautyShop là website thương mại điện tử cho một cửa hàng bán mỹ phẩm đa thương hiệu. Khách truy cập có thể xem catalog và tạo giỏ theo phiên. Customer đăng nhập để đặt hàng và thao tác với dữ liệu cá nhân. Admin duy trì catalog, xử lý đơn và theo dõi vận hành. Biến thể là đơn vị quản lý giá và tồn. Cửa hàng lưu giá, tên vật phẩm và địa chỉ tại thời điểm đặt để đơn cũ vẫn đối chiếu được khi catalog hoặc hồ sơ thay đổi [1–3].

## 1.2 Mục tiêu đề tài

Mục tiêu tổng quát là hiện thực luồng bán lẻ trực tuyến từ tìm sản phẩm đến hoàn tất đơn đã thu tiền. Các đầu ra cần đối chiếu gồm catalog tìm/lọc theo thuộc tính, kiểm soát quyền và sở hữu theo phiên, báo giá do máy chủ tính, giao dịch đặt COD có kiểm tra tồn, màn hình vận hành và tài liệu có thể sinh lại. MoMo Sandbox và trợ lý có truy xuất nguồn là mục tiêu có điều kiện [2–3].

## 1.3 Phạm vi đề tài

- Trong phạm vi cốt lõi có storefront, hồ sơ/địa chỉ, giỏ, COD, lịch sử/hủy đơn, catalog và điều phối xử lý thủ công.
- Phạm vi mở rộng có wishlist, đánh giá, đổi trả, thống kê, MoMo dev/mock, FAQ/RAG và biểu mẫu tư vấn da. Mức kiểm chứng tích hợp thật được ghi theo từng nguồn.
- Ngoài phạm vi MVP có nhiều nhà bán, tự động hóa giao vận, đồng bộ ERP, dự báo, nhiều lô/FEFO và thanh toán production. FR-019 giữ trong danh sách yêu cầu tương lai.
- Demo dùng dữ liệu được chuẩn bị riêng. P10 ghi nhận quy mô demo trong lần thử ngày 19/11; con số đó không đại diện catalog live hay dữ liệu thương mại.

## 1.4 Mô tả yêu cầu chức năng

Mã FR-001 đến FR-019 giữ nội dung của FR-01 đến FR-19 trong SRS. FR-020–022 là mã truy vết bổ sung cho các luồng có tài liệu hoặc mã nguồn dự án. Mức ưu tiên của các mã bổ sung để trống khi nguồn không quy định.

**Bảng 1.1. Yêu cầu chức năng**

| Mã | Tên | Tác nhân | Ưu tiên | Yêu cầu / quy tắc | Hiện thực |
| --- | --- | --- | --- | --- | --- |
| FR-001 | Catalog demo | Khách truy cập | P0 | Catalog 30–50 sản phẩm demo, nhiều hãng; SKU hiển thị theo quy tắc hoạt động. | P10 có fixture 31 sản phẩm, 32 SKU; không nêu số lượng live. |
| FR-002 | Quản trị catalog | Admin | P0 | CRUD nhóm, hãng, sản phẩm; kiểm tham chiếu, giữ lịch sử. | Có Admin MVC; xóa sản phẩm chuyển trạng thái. |
| FR-003 | Quản lý biến thể | Admin | P0 | Giá, tồn, ảnh và mã SKU riêng; BR03–04. | Có cập nhật SKU/ảnh; ngừng hoạt động giữ đối chiếu lịch sử. |
| FR-004 | Tìm kiếm và chi tiết | Khách truy cập | P0 | Tìm, lọc, sắp xếp và phân trang catalog; chọn SKU. | Có tìm/lọc và trang chi tiết; hiệu năng P95 chưa đo. |
| FR-005 | Xác thực và phân quyền | Khách truy cập, Customer, Admin | P0 | Đăng ký, đăng nhập, đăng xuất; BCrypt, role backend. D33–D34 bổ sung OAuth/khôi phục. | Có session, OTP, OAuth và reset; hạ tầng thật chưa đủ bằng chứng. |
| FR-006 | Giỏ và hợp nhất | Khách truy cập, Customer | P0 | Giỏ Guest theo session, Customer theo DB; gộp một lần; BR01–02. | Có snapshot và ghi nhận gộp; tiếp tục hoàn thiện UX theo CART-01. |
| FR-007 | Checkout | Customer | P0 | Chọn địa chỉ, tính lại tổng, lưu snapshot; BR05. | Có báo giá/đặt đơn; địa chỉ thuộc Customer. |
| FR-008 | Đặt COD | Customer | P0 | Tạo đơn và trừ kho trong transaction; BR07. | Có luồng COD; P10 từng chạy E2E. |
| FR-009 | Thanh toán MoMo | Customer, MoMo, Admin | P1 có điều kiện | Tạo lần thanh toán, nhận IPN có HMAC, xử lý idempotent; BR08–10. | Có adapter mock/Sandbox; Sandbox thật chưa nghiệm thu. |
| FR-010 | Tạm giữ và đối soát | Customer, MoMo, Admin | P1 theo MoMo | Giữ SKU 15 phút, giữ lượt voucher, đối soát trước giải phóng; BR06, BR10. | Có logic và fixture mock; cổng thật chưa nghiệm thu. |
| FR-011 | Vận hành đơn | Admin | P0 | Cập nhật giao hàng, chặn trạng thái sai; BR13–15. | Có chuyển trạng thái và xác nhận COD. |
| FR-012 | Phí giao và voucher | Customer, Admin | P0 | Một voucher/đơn; FIXED/PERCENT, giới hạn; miễn phí từ 500.000 sau giảm; BR11–12. | Có khai báo, báo giá, sử dụng/giữ và hoàn. |
| FR-013 | Đơn thuộc Customer | Customer | P0 | Chỉ xem chi tiết và lịch sử của mình; BR18. | Có kiểm ownership và trả 404 với đơn khác. |
| FR-014 | Thống kê | Admin | P0 | Tách đơn và doanh thu đã thu. | Có dashboard theo kỳ; không có số liệu vận hành thương mại được xác nhận. |
| FR-015 | Hủy đơn | Customer | P0 | Hủy khi chưa đóng gói và đủ điều kiện; hoàn tài nguyên đúng một lần; BR13–14. | Có hủy và xử lý trạng thái hoàn; chưa chứng minh hoàn tiền cổng thật. |
| FR-016 | Wishlist và đánh giá | Customer, Admin | P1 | Wishlist; đánh giá sau DELIVERED mỗi dòng tối đa một; BR16. | Wishlist ở MariaDB; nội dung đánh giá ở MongoDB, Admin duyệt. |
| FR-017 | Đổi trả | Customer, Admin | P1 | Đề nghị trong 7 ngày theo BR17, xử lý thủ công. | Có yêu cầu theo dòng và theo dõi; không tự nhập kho. |
| FR-018 | FAQ và RAG | Khách truy cập, Admin | P1 | Trả lời có nguồn, giá/tồn hiện tại, từ chối ngoài phạm vi; BR19. | Có FAQ/RAG; Ollama kiểm mô phỏng ở P10. |
| FR-019 | Cá nhân hóa, sentiment và forecast | Chưa chốt | P2 | Định hướng ngoài nghĩa vụ MVP. | Chưa có bằng chứng hiện thực nhóm yêu cầu này; xếp hạng hiện có không được tính như dự báo/cá nhân hóa. |
| FR-020 | Hồ sơ và địa chỉ | Customer | — | Quản lý thông tin sở hữu, địa chỉ mặc định; D26 và P05. | Có form và kiểm sở hữu. |
| FR-021 | Quản trị tài khoản | Admin | — | Tìm/khóa/mở; hỗ trợ reset an toàn theo D26, D34. | Có chức năng và nhật ký hỗ trợ; SMTP thật chưa kiểm hết. |
| FR-022 | Tư vấn da theo biểu mẫu | Khách truy cập | — | Hiện trạng ghi nhận route /tu-van-da và tích hợp tùy cấu hình. | Có MVC và service riêng; chỉ kết luận theo test có kiểm soát. |

## 1.5 Mô tả yêu cầu phi chức năng

**Bảng 1.2. Yêu cầu phi chức năng**

| Mã | Nhóm | Mục tiêu | Cách kiểm | Kết quả |
| --- | --- | --- | --- | --- |
| NFR-001 | Hiệu năng | Mục tiêu P95 catalog dưới 2 giây có điều kiện tải theo SRS. | Chạy tải với dataset, concurrency và percentile xác định. | NOT RUN |
| NFR-002 | Bảo mật | BCrypt, CSRF, quyền backend, ownership, upload được kiểm. | MockMvc, HTTP fixture SEC-01, AUTH-03; kiểm HTTPS khi có host. | Có test fixture; HTTPS công khai chưa nghiệm thu |
| NFR-003 | Dễ dùng | Tiếng Việt, phản hồi form, responsive và ưu tiên mobile. | Ảnh chụp và thao tác bàn phím/no-JS ở UI-01C, UI-01P. | Đã ghi ở checkpoint; chưa audit toàn tuyến |
| NFR-004 | Tương thích | JDK 21, MVC HTML, MariaDB dev/prod; giao diện dùng trình duyệt. | Chạy package, HTTP local; ghi cỡ viewport và Chrome. | Maven/Chrome local quan sát được; chưa kiểm ma trận trình duyệt |
| NFR-005 | Toàn vẹn | Snapshot, tiền DECIMAL/BigDecimal, kiểm tồn và thao tác lặp. | Kiểm transaction/isolation, voucher và DDL V1–V7. | Bằng chứng P10/DATA-01; metadata local [10] |
| NFR-006 | Bảo trì | Monolith MVC tách tầng, cấu hình theo profile, migration tăng phiên bản. | Đối chiếu POM, source, mapping; biên dịch và package. | Build thành công; chưa định lượng chi phí bảo trì |
| NFR-007 | Triển khai | Artifact JAR, cấu hình qua môi trường, backup và phục hồi. | Lặp build, di chuyển DB trống và phục hồi vào đích riêng. | JAR mới; P10/DATA-01 có restore fixture; host công khai BLOCKED |


# CHƯƠNG 2. PHÂN TÍCH

## 2.1 Mô hình Use case

Các tác nhân nằm ngoài ranh giới ứng dụng. Hình tổng quát gom nhóm các ca sử dụng để đọc được ở khổ A4. Danh sách bên dưới xác định từng mục tiêu nghiệp vụ và các biến thể cần tách. Ca đặt COD và khởi tạo MoMo thực hiện hai phương án của bước xác nhận checkout; mỗi phương án có kết quả, điều kiện và giao tác riêng. Giỏ Guest được hợp nhất trong xử lý sau đăng nhập theo điều kiện có snapshot giỏ.

![Hình 2.1. Use case tổng quát theo nhóm nghiệp vụ](assets/diagrams/use-case.png)

## 2.2 Danh sách các tác nhân và mô tả

| Mã | Tên | Mục đích và quyền | Use case |
|---|---|---|---|
| ACT-01 | Khách truy cập | Anonymous. Đọc catalog, thao tác giỏ, xem FAQ, mở tư vấn, đăng ký/đăng nhập. | UC-001–008, UC-015, UC-039, UC-041 |
| ACT-02 | Customer | ROLE_CUSTOMER. Có khả năng đọc storefront và quyền trên `/account/**`, `/checkout/**`, `/orders/**` theo quyền sở hữu. | UC-005, UC-009–026 và các trang công khai |
| ACT-03 | Admin | ROLE_ADMIN. Truy cập `/admin/**`, Form Login và đăng xuất. | UC-004–005, UC-019, UC-027–038, UC-040 |
| ACT-04 | MoMo | Cổng thanh toán theo cấu hình. Nhận yêu cầu, cung cấp IPN và dữ liệu đối soát. | UC-018–019 |
| ACT-05 | Google / GitHub | Nhà cung cấp danh tính, trả callback sau khi có consent. | UC-006, UC-010 |
| ACT-06 | SMTP | Gửi thư OTP hoặc liên kết khôi phục/hỗ trợ. | UC-003, UC-007, UC-010, UC-033 |
| ACT-07 | Ollama | Cổng mô hình được cấu hình qua RagProvider cho hai luồng tư vấn. | UC-039, UC-041 |

Spring Security kiểm quyền tại backend. Các route ghi theo phiên đi qua CSRF; IPN MoMo là ngoại lệ có HMAC. Từng đơn, địa chỉ, tài khoản và yêu cầu đổi trả có điều kiện phạm vi dữ liệu bổ sung. Redis, MariaDB và MongoDB là hạ tầng kỹ thuật mô tả ở Chương 3.

## 2.3 Danh sách Use case và mô tả

**Bảng 2.1. Danh sách use case**

| Mã | Mục tiêu | Tác nhân | FR | Trạng thái |
| --- | --- | --- | --- | --- |
| UC-001 | Xem và lọc catalog · Danh sách và lựa chọn bộ lọc được hiển thị | Khách truy cập | FR-004 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-002 | Xem chi tiết và chọn SKU · Chi tiết phản ánh SKU đang chọn | Khách truy cập | FR-004 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-003 | Đăng ký bằng OTP · Tạo một tài khoản mới có email đã xác minh | Khách truy cập | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-004 | Đăng nhập bằng mật khẩu · Customer vào storefront hoặc đích hợp lệ, Admin vào vùng quản trị | Khách truy cập | FR-005, FR-006 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-005 | Đăng xuất · Các trang bảo vệ lại yêu cầu đăng nhập | Customer hoặc Admin | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-006 | Đăng nhập Google hoặc GitHub · Đăng nhập bằng định danh đã liên kết hoặc tạo Customer hợp lệ | Khách truy cập | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-007 | Yêu cầu khôi phục mật khẩu · Phản hồi chung và gửi link nếu tài khoản đủ điều kiện | Khách truy cập | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-008 | Đặt mật khẩu mới từ link · Quay về đăng nhập bằng mật khẩu mới | Khách truy cập | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-009 | Đổi hoặc thiết lập mật khẩu trong phiên · Mật khẩu mới có hiệu lực; phiên theo quy tắc thu hồi | Customer | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-010 | Liên kết danh tính OAuth · Provider được liên kết với tài khoản hiện tại | Customer | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-011 | Gỡ danh tính OAuth · Danh tính được gỡ và vẫn còn phương thức vào tài khoản | Customer | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-012 | Xem và cập nhật hồ sơ · Trang hồ sơ phản ánh dữ liệu mới | Customer | FR-020 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-013 | Lưu địa chỉ giao hàng · Có địa chỉ chọn được ở checkout | Customer | FR-020 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-014 | Xóa địa chỉ · Danh sách địa chỉ cập nhật | Customer | FR-020 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-015 | Quản lý giỏ hàng · Giỏ hiển thị số lượng đã chấp nhận | Khách truy cập hoặc Customer | FR-006 | Có code; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| UC-016 | Tính lại báo giá và voucher · Hiện báo giá làm cơ sở xem trước | Customer | FR-007, FR-012 | Có code; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| UC-017 | Đặt đơn COD · Đơn chờ xác nhận, thanh toán UNPAID | Customer | FR-007, FR-008, FR-012 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-018 | Khởi tạo và thử lại MoMo · Có URL thanh toán và tồn giữ theo trạng thái | Customer | FR-007, FR-009, FR-010 | Có code; P10 có mô phỏng; Sandbox thật BLOCKED [6] |
| UC-019 | Xử lý IPN và đối soát MoMo · Đơn và thanh toán cập nhật theo kết quả tin cậy | MoMo | FR-009, FR-010 | Có code; P10 có mô phỏng; Sandbox thật BLOCKED [6] |
| UC-020 | Xem lịch sử và chi tiết đơn · Hiển thị đúng đơn và thao tác được phép | Customer | FR-013 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-021 | Hủy đơn của mình · Đơn chuyển trạng thái hủy nếu hợp lệ | Customer | FR-015 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-022 | Quản lý danh sách yêu thích · Danh sách hiện mục còn lưu | Customer | FR-016 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-023 | Tạo đánh giá dòng hàng · Đánh giá của dòng hàng được ghi | Customer | FR-016 | Có code; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| UC-024 | Sửa đánh giá đã gửi · Phiên bản đánh giá mới chờ duyệt | Customer | FR-016 | Có code; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| UC-025 | Gửi yêu cầu đổi trả · Yêu cầu được tạo để Admin xử lý | Customer | FR-017 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-026 | Theo dõi đổi trả · Customer biết tiến độ xử lý | Customer | FR-017 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-027 | Lưu danh mục, thương hiệu và sản phẩm · Danh sách quản trị phản ánh bản ghi mới | Admin | FR-002 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-028 | Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ · Catalog công khai cập nhật tương ứng | Admin | FR-002 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-029 | Lưu SKU, giá, tồn và ảnh · SKU hợp lệ hiển thị theo trạng thái | Admin | FR-003 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-030 | Ngừng hoạt động SKU · SKU dừng bán và giữ dữ liệu lịch sử | Admin | FR-003 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-031 | Xử lý đơn và xác nhận thu tiền · Đơn tiến theo trạng thái đúng; COD được ghi PAID khi thu | Admin | FR-011 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-032 | Khóa hoặc mở tài khoản · Tài khoản đích cập nhật trạng thái | Admin | FR-021 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-033 | Yêu cầu gửi link hỗ trợ mật khẩu · Link được gửi khi điều kiện và SMTP cho phép | Admin | FR-021 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-034 | Tạo, sửa và ngừng voucher · Voucher hợp lệ được lưu | Admin | FR-012 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-035 | Xóa voucher chưa có lịch sử · Voucher chưa có lịch sử được xóa | Admin | FR-012 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-036 | Duyệt hoặc ẩn đánh giá · Đánh giá đã duyệt có thể hiển thị công khai | Admin | FR-016 | Có code; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| UC-037 | Xử lý yêu cầu đổi trả · Customer theo dõi trạng thái mới | Admin | FR-017 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-038 | Xem thống kê theo kỳ · Hiển thị KPI từ dữ liệu hợp lệ | Admin | FR-014 | Có code; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| UC-039 | Tra cứu FAQ và hỏi trợ lý catalog · Câu trả lời gắn nguồn hoặc thông báo thiếu thông tin | Khách truy cập | FR-018 | Có code; P10 FAQ và RAG với Ollama mô phỏng [6] |
| UC-040 | Nạp lại nguồn tư vấn · Trạng thái nạp lại được phản ánh | Admin | FR-018 | Có code; P10 FAQ và RAG với Ollama mô phỏng [6] |
| UC-041 | Gửi biểu mẫu tư vấn da · Hiển thị kết quả từ bản ghi sản phẩm hoặc phản hồi thiếu dữ liệu | Khách truy cập | FR-022 | Có code; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |

## 2.4 Đặc tả các yêu cầu chức năng

Bảng bước dùng B1 và B2 để liên kết các nhánh ngoại lệ. Khi lỗi, hệ thống trả phản hồi tương ứng và không xác nhận kết quả của thao tác thất bại. Các sơ đồ hoạt động và tuần tự lược mô tả các truy vấn lặp, giao tác con và phân giải Spring MVC. Các mũi tên ghi tên phương thức khi xác định được trong source. Trạng thái bằng chứng của từng UC dùng cùng quy ước trong ma trận truy vết.

### UC-001. Xem và lọc catalog

**Mục tiêu:** Danh sách và lựa chọn bộ lọc được hiển thị. **Kích hoạt:** Mở danh sách sản phẩm. **Tác nhân:** Khách truy cập.

**Điều kiện trước:** Catalog có thể truy cập công khai. **Dữ liệu:** Từ khóa, danh mục, thương hiệu, khoảng giá, sắp xếp, trang.

**Điều kiện sau:** Danh sách và lựa chọn bộ lọc được hiển thị. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.2. Luồng chính UC-001**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách sản phẩm | Chuẩn hóa tham số và hiển thị danh sách |
| B2 | Chọn bộ lọc hoặc trang | Truy vấn lại SKU phù hợp và dựng thẻ |

**Ngoại lệ và luồng thay thế:** B2: không có kết quả thì hiện trạng thái rỗng. **Kiểm tra và quy tắc:** Chỉ sản phẩm, nhóm và SKU đang hoạt động; SKU có thể hết hàng.

**Truy vết:** FR-004 · MH-001, MH-002 · `GET /products`. `CuaHang_Controller` → `CuaHang_Service.timSanPham` → CuaHang_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-001. Test repo: CuaHang_MariaDb_Test.

![Hình 2.2. Hoạt động UC-001 – Xem và lọc catalog](assets/diagrams/uc-001-activity.png)

![Hình 2.3. Tuần tự UC-001 – Xem và lọc catalog](assets/diagrams/uc-001-sequence.png)

### UC-002. Xem chi tiết và chọn SKU

**Mục tiêu:** Chi tiết phản ánh SKU đang chọn. **Kích hoạt:** Mở thẻ sản phẩm. **Tác nhân:** Khách truy cập.

**Điều kiện trước:** Có sản phẩm đang công khai. **Dữ liệu:** Slug, variant tùy chọn.

**Điều kiện sau:** Chi tiết phản ánh SKU đang chọn. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.3. Luồng chính UC-002**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở thẻ sản phẩm | Đọc sản phẩm và biến thể đang hoạt động |
| B2 | Chọn biến thể | Hiển thị SKU, giá, ảnh, tồn và trạng thái mua |

**Ngoại lệ và luồng thay thế:** B1: slug không hợp lệ trả 404; B2: không còn tồn hiển thị hết hàng. **Kiểm tra và quy tắc:** Ưu tiên SKU khả dụng rồi đến SKU hoạt động khi chọn mặc định.

**Truy vết:** FR-004 · MH-001, MH-003 · `GET /products/{slug}`. `CuaHang_Controller` → `CuaHang_Service.chiTiet` → CuaHang_Repository, BienTheSanPham_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-002. Test repo: CuaHang_MariaDb_Test.

![Hình 2.4. Hoạt động UC-002 – Xem chi tiết và chọn SKU](assets/diagrams/uc-002-activity.png)

![Hình 2.5. Tuần tự UC-002 – Xem chi tiết và chọn SKU](assets/diagrams/uc-002-sequence.png)

### UC-003. Đăng ký bằng OTP

**Mục tiêu:** Tạo một tài khoản mới có email đã xác minh. **Kích hoạt:** Gửi thông tin đăng ký. **Tác nhân:** Khách truy cập; phối hợp SMTP.

**Điều kiện trước:** Phiên chưa đăng nhập; Redis và SMTP sẵn sàng khi thử thật. **Dữ liệu:** Họ tên, email, mật khẩu, OTP.

**Điều kiện sau:** Tạo một tài khoản mới có email đã xác minh. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.4. Luồng chính UC-003**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Gửi thông tin đăng ký | Kiểm tra dữ liệu, gắn challenge với phiên và gửi OTP |
| B2 | Nhập mã nhận được | Xác minh mã, lưu tài khoản CUSTOMER và chuyển trang đăng nhập |

**Ngoại lệ và luồng thay thế:** B1: trùng email hoặc Redis/SMTP lỗi; B2: mã sai/hết hạn thì cho thử hoặc gửi lại theo giới hạn. **Kiểm tra và quy tắc:** Tên tối đa 160; mật khẩu từ 12 ký tự và tối đa 72 byte UTF-8; TTL 300 giây, 5 thử, 60 giây gửi lại.

**Truy vết:** FR-005 · MH-005 · `GET/POST /register; POST /register/{verify-otp,resend-otp,cancel}`. `TaiKhoan_Controller` → `NguoiDung_Service.dangKyDaXacThuc` → Redis, SMTP, NguoiDung_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-003. Test repo: XacThuc_MariaDb_Test.

![Hình 2.6. Hoạt động UC-003 – Đăng ký bằng OTP](assets/diagrams/uc-003-activity.png)

![Hình 2.7. Tuần tự UC-003 – Đăng ký bằng OTP](assets/diagrams/uc-003-sequence.png)

### UC-004. Đăng nhập bằng mật khẩu

**Mục tiêu:** Customer vào storefront hoặc đích hợp lệ, Admin vào vùng quản trị. **Kích hoạt:** Mở form đăng nhập. **Tác nhân:** Khách truy cập.

**Điều kiện trước:** Có tài khoản đang hoạt động. **Dữ liệu:** Email và mật khẩu.

**Điều kiện sau:** Customer vào storefront hoặc đích hợp lệ, Admin vào vùng quản trị. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.5. Luồng chính UC-004**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở form đăng nhập | Cấp biểu mẫu có CSRF |
| B2 | Gửi thông tin xác thực | Đối chiếu BCrypt, thiết lập phiên, gộp giỏ Guest nếu là Customer và có snapshot |

**Ngoại lệ và luồng thay thế:** B2: sai mật khẩu hoặc tài khoản bị khóa thì không cấp phiên; lỗi gộp giỏ có phản hồi riêng. **Kiểm tra và quy tắc:** Gộp dùng khóa định danh snapshot và kiểm tồn/giá hiện hành.

**Truy vết:** FR-005, FR-006 · MH-004, MH-036 · `GET/POST /login`. `Bootstrap_Controller` → `Spring Security Form Login → LoginSuccess_Handler` → NguoiDung_Repository, GioHang_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-004. Test repo: XacThuc_MariaDb_Test, LoginRedirectTest.

![Hình 2.8. Hoạt động UC-004 – Đăng nhập bằng mật khẩu](assets/diagrams/uc-004-activity.png)

![Hình 2.9. Tuần tự UC-004 – Đăng nhập bằng mật khẩu](assets/diagrams/uc-004-sequence.png)

### UC-005. Đăng xuất

**Mục tiêu:** Các trang bảo vệ lại yêu cầu đăng nhập. **Kích hoạt:** Chọn đăng xuất. **Tác nhân:** Customer hoặc Admin.

**Điều kiện trước:** Đã có phiên xác thực. **Dữ liệu:** Yêu cầu POST kèm CSRF.

**Điều kiện sau:** Các trang bảo vệ lại yêu cầu đăng nhập. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.6. Luồng chính UC-005**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn đăng xuất | Áp dụng cấu hình CSRF |
| B2 | Gửi yêu cầu với phiên hiện hành | Hủy phiên và chuyển về trang chủ |

**Ngoại lệ và luồng thay thế:** B2: thiếu CSRF bị từ chối. **Kiểm tra và quy tắc:** Logout qua POST theo cơ chế Spring Security.

**Truy vết:** FR-005 · tác vụ nền · `POST /logout`. `Spring Security` → `LogoutFilter` → HTTP session. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-005. Test repo: XacThuc_MariaDb_Test.

![Hình 2.10. Hoạt động UC-005 – Đăng xuất](assets/diagrams/uc-005-activity.png)

![Hình 2.11. Tuần tự UC-005 – Đăng xuất](assets/diagrams/uc-005-sequence.png)

### UC-006. Đăng nhập Google hoặc GitHub

**Mục tiêu:** Đăng nhập bằng định danh đã liên kết hoặc tạo Customer hợp lệ. **Kích hoạt:** Chọn nhà cung cấp. **Tác nhân:** Khách truy cập; phối hợp Google hoặc GitHub.

**Điều kiện trước:** Có cấu hình client của provider và email đã xác minh. **Dữ liệu:** Provider, consent, định danh provider.

**Điều kiện sau:** Đăng nhập bằng định danh đã liên kết hoặc tạo Customer hợp lệ. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.7. Luồng chính UC-006**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn nhà cung cấp | Khởi tạo OAuth và lưu state theo phiên |
| B2 | Đồng ý tại provider | Xử lý callback, đối chiếu provider/subject, chỉ cấp phiên CUSTOMER hoạt động |

**Ngoại lệ và luồng thay thế:** B2: email trùng chưa liên kết yêu cầu xác thực tài khoản cũ; thiếu email đã xác minh thì từ chối. **Kiểm tra và quy tắc:** Google OIDC có nonce; GitHub lấy email chính đã xác minh.

**Truy vết:** FR-005 · MH-004 · `GET /oauth2/authorization/{provider}; GET /login/oauth2/code/{registrationId}`. `Spring Security` → `OAuth2NguoiDung_Service → OAuth2ThaoTac` → Provider OAuth, danh_tinh_oauth · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-006. Test repo: OAuth2Callback_MariaDb_Test, OAuth2NguoiDungTest.

![Hình 2.12. Hoạt động UC-006 – Đăng nhập Google hoặc GitHub](assets/diagrams/uc-006-activity.png)

![Hình 2.13. Tuần tự UC-006 – Đăng nhập Google hoặc GitHub](assets/diagrams/uc-006-sequence.png)

### UC-007. Yêu cầu khôi phục mật khẩu

**Mục tiêu:** Phản hồi chung và gửi link nếu tài khoản đủ điều kiện. **Kích hoạt:** Mở form quên mật khẩu. **Tác nhân:** Khách truy cập; phối hợp SMTP.

**Điều kiện trước:** Có cấu hình hạ tầng xác thực để gửi thư thật. **Dữ liệu:** Email, địa chỉ nguồn của request.

**Điều kiện sau:** Phản hồi chung và gửi link nếu tài khoản đủ điều kiện. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.8. Luồng chính UC-007**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở form quên mật khẩu | Hiển thị form và bảo vệ CSRF |
| B2 | Gửi email | Áp dụng giới hạn tần suất và tạo yêu cầu nếu đủ điều kiện |

**Ngoại lệ và luồng thay thế:** B2: email không tồn tại hoặc không đủ điều kiện vẫn dùng phản hồi chung. **Kiểm tra và quy tắc:** Token lưu dạng băm; giá trị bí mật chỉ nằm trong link gửi.

**Truy vết:** FR-005 · MH-006 · `GET/POST /forgot-password`. `DatLaiMatKhau_Controller` → `MatKhau_Service.quenMatKhau` → Redis, MariaDB, SMTP. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-007. Test repo: XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.14. Hoạt động UC-007 – Yêu cầu khôi phục mật khẩu](assets/diagrams/uc-007-activity.png)

![Hình 2.15. Tuần tự UC-007 – Yêu cầu khôi phục mật khẩu](assets/diagrams/uc-007-sequence.png)

### UC-008. Đặt mật khẩu mới từ link

**Mục tiêu:** Quay về đăng nhập bằng mật khẩu mới. **Kích hoạt:** Mở link. **Tác nhân:** Khách truy cập.

**Điều kiện trước:** Có link đã gửi và còn hiệu lực. **Dữ liệu:** Token, mật khẩu mới và xác nhận.

**Điều kiện sau:** Quay về đăng nhập bằng mật khẩu mới. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.9. Luồng chính UC-008**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở link | Kiểm định dạng và hiệu lực của token |
| B2 | Gửi mật khẩu mới | Kiểm tra lại token, băm mật khẩu, tiêu thụ token và tăng phiên bản xác thực |

**Ngoại lệ và luồng thay thế:** B1 hoặc B2: token sai, hết hạn hoặc đã dùng bị từ chối. **Kiểm tra và quy tắc:** Giới hạn BCrypt, so khớp xác nhận, token sử dụng một lần.

**Truy vết:** FR-005 · MH-007 · `GET/POST /reset-password`. `DatLaiMatKhau_Controller` → `MatKhau_Service.datLai` → YeuCauDatLaiMatKhau_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-008. Test repo: XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.16. Hoạt động UC-008 – Đặt mật khẩu mới từ link](assets/diagrams/uc-008-activity.png)

![Hình 2.17. Tuần tự UC-008 – Đặt mật khẩu mới từ link](assets/diagrams/uc-008-sequence.png)

### UC-009. Đổi hoặc thiết lập mật khẩu trong phiên

**Mục tiêu:** Mật khẩu mới có hiệu lực; phiên theo quy tắc thu hồi. **Kích hoạt:** Mở Bảo mật. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer và bằng chứng xác thực theo phương thức hiện có. **Dữ liệu:** Mật khẩu mới, xác nhận, bằng chứng hiện hành.

**Điều kiện sau:** Mật khẩu mới có hiệu lực; phiên theo quy tắc thu hồi. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.10. Luồng chính UC-009**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở Bảo mật | Hiển thị phương thức đã thiết lập |
| B2 | Gửi yêu cầu đổi mật khẩu | Kiểm tra bằng chứng, ghi BCrypt và cập nhật phiên bản xác thực |

**Ngoại lệ và luồng thay thế:** B2: sai bằng chứng hoặc mật khẩu không hợp lệ thì báo lỗi. **Kiểm tra và quy tắc:** Không cho thay credential chỉ dựa vào email do người dùng khai.

**Truy vết:** FR-005 · MH-008 · `GET /account/security; POST /account/security/password`. `BaoMatTaiKhoan_Controller` → `MatKhau_Service.doi` → NguoiDung_Repository, nhat_ky_quan_tri · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-009. Test repo: XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.18. Hoạt động UC-009 – Đổi hoặc thiết lập mật khẩu trong phiên](assets/diagrams/uc-009-activity.png)

![Hình 2.19. Tuần tự UC-009 – Đổi hoặc thiết lập mật khẩu trong phiên](assets/diagrams/uc-009-sequence.png)

### UC-010. Liên kết danh tính OAuth

**Mục tiêu:** Provider được liên kết với tài khoản hiện tại. **Kích hoạt:** Xác thực lại và chọn provider. **Tác nhân:** Customer; phối hợp Google, GitHub hoặc SMTP.

**Điều kiện trước:** Phiên Customer và phương thức hiện có để xác thực lại. **Dữ liệu:** Provider, bằng chứng xác thực lại, xác nhận liên kết.

**Điều kiện sau:** Provider được liên kết với tài khoản hiện tại. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.11. Luồng chính UC-010**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Xác thực lại và chọn provider | Tạo yêu cầu liên kết gắn với phiên |
| B2 | Hoàn tất provider và xác nhận POST | Kiểm tra proof và tính duy nhất trước khi ghi liên kết |

**Ngoại lệ và luồng thay thế:** B2: callback sai phiên, danh tính đã thuộc người khác hoặc thiếu proof thì từ chối. **Kiểm tra và quy tắc:** Một subject mỗi provider chỉ thuộc một tài khoản; mỗi Customer có tối đa một danh tính/provider.

**Truy vết:** FR-005 · MH-008 · `POST /account/security/oauth/{provider}; POST /account/security/{oauth/confirm,email/send,email/verify,reauth/password}`. `BaoMatTaiKhoan_Controller` → `OAuth2ThaoTac` → danh_tinh_oauth · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-010. Test repo: OAuth2Callback_MariaDb_Test, XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.20. Hoạt động UC-010 – Liên kết danh tính OAuth](assets/diagrams/uc-010-activity.png)

![Hình 2.21. Tuần tự UC-010 – Liên kết danh tính OAuth](assets/diagrams/uc-010-sequence.png)

### UC-011. Gỡ danh tính OAuth

**Mục tiêu:** Danh tính được gỡ và vẫn còn phương thức vào tài khoản. **Kích hoạt:** Mở mục phương thức đăng nhập. **Tác nhân:** Customer.

**Điều kiện trước:** Đã liên kết provider và có xác thực lại hợp lệ. **Dữ liệu:** Provider cần gỡ.

**Điều kiện sau:** Danh tính được gỡ và vẫn còn phương thức vào tài khoản. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.12. Luồng chính UC-011**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở mục phương thức đăng nhập | Hiển thị danh tính đã liên kết |
| B2 | Xác nhận gỡ liên kết | Kiểm tra điều kiện và xóa liên kết hợp lệ |

**Ngoại lệ và luồng thay thế:** B2: từ chối khi đây là phương thức đăng nhập cuối hoặc thiếu proof. **Kiểm tra và quy tắc:** Gỡ qua POST có CSRF.

**Truy vết:** FR-005 · MH-008 · `POST /account/security/oauth/{provider}/unlink`. `BaoMatTaiKhoan_Controller` → `OAuth2ThaoTac` → danh_tinh_oauth · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-011. Test repo: XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.22. Hoạt động UC-011 – Gỡ danh tính OAuth](assets/diagrams/uc-011-activity.png)

![Hình 2.23. Tuần tự UC-011 – Gỡ danh tính OAuth](assets/diagrams/uc-011-sequence.png)

### UC-012. Xem và cập nhật hồ sơ

**Mục tiêu:** Trang hồ sơ phản ánh dữ liệu mới. **Kích hoạt:** Mở hồ sơ. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer hoạt động. **Dữ liệu:** Họ tên, số điện thoại tùy chọn.

**Điều kiện sau:** Trang hồ sơ phản ánh dữ liệu mới. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.13. Luồng chính UC-012**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở hồ sơ | Đọc hồ sơ của phiên |
| B2 | Gửi thông tin thay đổi | Kiểm tra DTO, khóa tài khoản và lưu hồ sơ của chính chủ |

**Ngoại lệ và luồng thay thế:** B2: form sai hiển thị lỗi; vai trò/trạng thái không hợp lệ bị từ chối. **Kiểm tra và quy tắc:** Mã tài khoản lấy từ phiên.

**Truy vết:** FR-020 · MH-009 · `GET/POST /account`. `TaiKhoan_Controller` → `NguoiDung_Service.capNhatHoSo` → NguoiDung_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-012. Test repo: XacThuc_MariaDb_Test.

![Hình 2.24. Hoạt động UC-012 – Xem và cập nhật hồ sơ](assets/diagrams/uc-012-activity.png)

![Hình 2.25. Tuần tự UC-012 – Xem và cập nhật hồ sơ](assets/diagrams/uc-012-sequence.png)

### UC-013. Lưu địa chỉ giao hàng

**Mục tiêu:** Có địa chỉ chọn được ở checkout. **Kích hoạt:** Chọn thêm hoặc sửa địa chỉ. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer. **Dữ liệu:** Tên nhận, số điện thoại, địa chỉ, cờ mặc định.

**Điều kiện sau:** Có địa chỉ chọn được ở checkout. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.14. Luồng chính UC-013**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn thêm hoặc sửa địa chỉ | Dựng form và kiểm quyền sở hữu với bản ghi hiện có |
| B2 | Lưu địa chỉ | Kiểm hợp lệ và đồng bộ địa chỉ mặc định trong giao dịch |

**Ngoại lệ và luồng thay thế:** B2: dữ liệu sai giữ form; địa chỉ không thuộc phiên không được sửa. **Kiểm tra và quy tắc:** Duy trì một địa chỉ mặc định khi danh sách còn địa chỉ.

**Truy vết:** FR-020 · MH-010, MH-011 · `GET /account/addresses; GET/POST /account/addresses/{new,{id}/edit}`. `DiaChiNguoiDung_Controller` → `DiaChiNguoiDung_Service.luu` → DiaChiNguoiDung_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-013. Test repo: XacThuc_MariaDb_Test.

![Hình 2.26. Hoạt động UC-013 – Lưu địa chỉ giao hàng](assets/diagrams/uc-013-activity.png)

![Hình 2.27. Tuần tự UC-013 – Lưu địa chỉ giao hàng](assets/diagrams/uc-013-sequence.png)

### UC-014. Xóa địa chỉ

**Mục tiêu:** Danh sách địa chỉ cập nhật. **Kích hoạt:** Mở sổ địa chỉ. **Tác nhân:** Customer.

**Điều kiện trước:** Địa chỉ thuộc Customer. **Dữ liệu:** ID địa chỉ.

**Điều kiện sau:** Danh sách địa chỉ cập nhật. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.15. Luồng chính UC-014**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở sổ địa chỉ | Hiển thị danh sách của Customer |
| B2 | Gửi thao tác xóa | Kiểm ownership, xóa và chọn lại mặc định nếu cần |

**Ngoại lệ và luồng thay thế:** B2: ID không thuộc phiên trả lỗi không tìm thấy. **Kiểm tra và quy tắc:** Địa chỉ snapshot trên đơn giữ theo dữ liệu lúc đặt.

**Truy vết:** FR-020 · MH-010 · `POST /account/addresses/{id}/delete`. `DiaChiNguoiDung_Controller` → `DiaChiNguoiDung_Service.xoa` → DiaChiNguoiDung_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-014. Test repo: XacThuc_MariaDb_Test.

![Hình 2.28. Hoạt động UC-014 – Xóa địa chỉ](assets/diagrams/uc-014-activity.png)

![Hình 2.29. Tuần tự UC-014 – Xóa địa chỉ](assets/diagrams/uc-014-sequence.png)

### UC-015. Quản lý giỏ hàng

**Mục tiêu:** Giỏ hiển thị số lượng đã chấp nhận. **Kích hoạt:** Thêm SKU từ trang sản phẩm. **Tác nhân:** Khách truy cập hoặc Customer.

**Điều kiện trước:** Có SKU hoạt động để thêm. **Dữ liệu:** SKU, số lượng, CSRF.

**Điều kiện sau:** Giỏ hiển thị số lượng đã chấp nhận. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.16. Luồng chính UC-015**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Thêm SKU từ trang sản phẩm | Đọc SKU, giá và khả dụng, cập nhật giỏ |
| B2 | Đổi số lượng hoặc xóa bằng số lượng 0 | Áp dụng giới hạn tồn và trả danh sách/tóm tắt |

**Ngoại lệ và luồng thay thế:** B1/B2: thiếu tồn hoặc tham số sai báo lỗi; giỏ rỗng có hướng về catalog. **Kiểm tra và quy tắc:** SKU định danh mục giỏ; hỗ trợ form khi không có JavaScript.

**Truy vết:** FR-006 · MH-003, MH-012, MH-036 · `GET /cart; POST /cart/items; POST /cart/items/{variant}/quantity`. `GioHang_Controller` → `GioHang_Service.datSoLuongCustomer hoặc datSoLuongKhach` → HTTP session hoặc GioHang_Repository · MariaDB. Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp. Ca thiết kế TC-015. Test repo: GioHangPagesTest, GioHangRepositoryTest.

![Hình 2.30. Hoạt động UC-015 – Quản lý giỏ hàng](assets/diagrams/uc-015-activity.png)

![Hình 2.31. Tuần tự UC-015 – Quản lý giỏ hàng](assets/diagrams/uc-015-sequence.png)

### UC-016. Tính lại báo giá và voucher

**Mục tiêu:** Hiện báo giá làm cơ sở xem trước. **Kích hoạt:** Mở checkout. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer có mục giỏ để báo giá. **Dữ liệu:** Địa chỉ chọn, mã voucher tùy chọn.

**Điều kiện sau:** Hiện báo giá làm cơ sở xem trước. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.17. Luồng chính UC-016**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở checkout | Đọc giỏ và địa chỉ của Customer |
| B2 | Gửi mã hoặc yêu cầu tính lại | Tính subtotal, giảm, vận chuyển và tổng tiền server-side |

**Ngoại lệ và luồng thay thế:** B2: voucher không hợp lệ hiển thị lý do; giá và tồn vẫn kiểm lại khi đặt. **Kiểm tra và quy tắc:** Phí 25.000 đồng, miễn khi sau giảm đạt 500.000 đồng.

**Truy vết:** FR-007, FR-012 · MH-013 · `GET /checkout; POST /checkout/quote`. `Checkout_Controller` → `PhieuGiamGia_Service.xemTruoc` → Checkout repository và voucher · MariaDB. Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp. Ca thiết kế TC-016. Test repo: CheckoutPagesTest, ShippingFeePolicyTest.

![Hình 2.32. Hoạt động UC-016 – Tính lại báo giá và voucher](assets/diagrams/uc-016-activity.png)

![Hình 2.33. Tuần tự UC-016 – Tính lại báo giá và voucher](assets/diagrams/uc-016-sequence.png)

### UC-017. Đặt đơn COD

**Mục tiêu:** Đơn chờ xác nhận, thanh toán UNPAID. **Kích hoạt:** Kiểm tra giỏ và địa chỉ trên checkout. **Tác nhân:** Customer.

**Điều kiện trước:** Giỏ có hàng đủ tồn, địa chỉ thuộc Customer. **Dữ liệu:** ID địa chỉ, voucher tùy chọn, lựa chọn COD.

**Điều kiện sau:** Đơn chờ xác nhận, thanh toán UNPAID. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.18. Luồng chính UC-017**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Kiểm tra giỏ và địa chỉ trên checkout | Hiện các mục và số tiền tính server-side |
| B2 | Xác nhận đặt COD | Khóa SKU, tính lại tổng, lưu snapshot, trừ tồn, ghi thanh toán và cập nhật giỏ trong giao dịch |

**Ngoại lệ và luồng thay thế:** B2: thiếu tồn, địa chỉ sai hoặc voucher hết lượt thì rollback. **Kiểm tra và quy tắc:** Khóa theo thứ tự SKU, trừ tồn theo khóa đơn–SKU, không lấy giá từ client.

**Truy vết:** FR-007, FR-008, FR-012 · MH-013 · `POST /checkout`. `Checkout_Controller` → `DonHang_Service.datCOD` → DonHang_Repository, TonKho_Service, PhieuGiamGia_Service · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-017. Test repo: DonHangCOD_MariaDb_Test.

![Hình 2.34. Hoạt động UC-017 – Đặt đơn COD](assets/diagrams/uc-017-activity.png)

![Hình 2.35. Tuần tự UC-017 – Đặt đơn COD](assets/diagrams/uc-017-sequence.png)

### UC-018. Khởi tạo và thử lại MoMo

**Mục tiêu:** Có URL thanh toán và tồn giữ theo trạng thái. **Kích hoạt:** Chọn MoMo và xác nhận. **Tác nhân:** Customer; phối hợp MoMo hoặc adapter mock.

**Điều kiện trước:** MoMo được bật, giỏ và địa chỉ hợp lệ hoặc đơn mình được thử lại. **Dữ liệu:** Địa chỉ, giỏ, voucher hoặc ID đơn.

**Điều kiện sau:** Có URL thanh toán và tồn giữ theo trạng thái. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.19. Luồng chính UC-018**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn MoMo và xác nhận | Tạo đơn chờ thanh toán và giữ tồn/lượt voucher |
| B2 | Mở điểm thanh toán hoặc bấm thử lại khi đủ điều kiện | Tạo hoặc tái sử dụng lần thanh toán theo trạng thái |

**Ngoại lệ và luồng thay thế:** B1: hết tồn hoặc tính năng tắt; B2: cổng chưa rõ thì giữ để đối soát. **Kiểm tra và quy tắc:** Tạm giữ 15 phút theo thiết kế; chưa rõ kết quả không giải phóng chỉ do timeout trình duyệt.

**Truy vết:** FR-007, FR-009, FR-010 · MH-013, MH-016 · `POST /checkout; POST /orders/{id}/momo/retry; GET /payment/momo/mock/{id}`. `Checkout_Controller, Momo_Controller` → `DonHang_Service.datMomo → Momo_Facade.batDau` → TonKho_Service, ThanhToanMomo_Service · MariaDB; cổng thanh toán. P10 có mô phỏng; Sandbox thật BLOCKED [6]. Ca thiết kế TC-018. Test repo: Momo_MariaDb_Test.

![Hình 2.36. Hoạt động UC-018 – Khởi tạo và thử lại MoMo](assets/diagrams/uc-018-activity.png)

![Hình 2.37. Tuần tự UC-018 – Khởi tạo và thử lại MoMo](assets/diagrams/uc-018-sequence.png)

### UC-019. Xử lý IPN và đối soát MoMo

**Mục tiêu:** Đơn và thanh toán cập nhật theo kết quả tin cậy. **Kích hoạt:** Gửi thông báo hoặc yêu cầu truy vấn trạng thái. **Tác nhân:** MoMo; phối hợp Admin hoặc tác vụ định kỳ.

**Điều kiện trước:** Có attempt tương ứng với đơn và kênh đã cấu hình. **Dữ liệu:** Payload có chữ ký hoặc ID đơn đối soát.

**Điều kiện sau:** Đơn và thanh toán cập nhật theo kết quả tin cậy. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.20. Luồng chính UC-019**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Gửi thông báo hoặc yêu cầu truy vấn trạng thái | Xác thực chữ ký/lược đồ hoặc truy vấn cổng |
| B2 | Cung cấp kết quả tham chiếu và số tiền | Đối chiếu thực thể, trạng thái, chốt hoặc giải phóng đúng một lần |

**Ngoại lệ và luồng thay thế:** B1: chữ ký sai bị từ chối; B2: lặp, sai số tiền và thành công muộn xử lý riêng. **Kiểm tra và quy tắc:** Browser return hiển thị thông báo; chỉ kết quả đã xác thực quyết định giao dịch.

**Truy vết:** FR-009, FR-010 · MH-015, MH-016, MH-017, MH-036 · `POST /payment/momo/ipn; POST /admin/orders/{id}/momo/reconcile; GET /payment/momo/return`. `Momo_Controller` → `Momo_Facade.nhanIPN → ThanhToanMomo_Service.nhanIPN` → MariaDB và adapter MoMo. P10 có mô phỏng; Sandbox thật BLOCKED [6]. Ca thiết kế TC-019. Test repo: Momo_MariaDb_Test, MomoHttpContractTest.

![Hình 2.38. Hoạt động UC-019 – Xử lý IPN và đối soát MoMo](assets/diagrams/uc-019-activity.png)

![Hình 2.39. Tuần tự UC-019 – Xử lý IPN và đối soát MoMo](assets/diagrams/uc-019-sequence.png)

### UC-020. Xem lịch sử và chi tiết đơn

**Mục tiêu:** Hiển thị đúng đơn và thao tác được phép. **Kích hoạt:** Mở lịch sử. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer. **Dữ liệu:** ID đơn nếu xem chi tiết.

**Điều kiện sau:** Hiển thị đúng đơn và thao tác được phép. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.21. Luồng chính UC-020**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở lịch sử | Đọc các đơn thuộc Customer |
| B2 | Chọn đơn | Kiểm ownership và đọc dòng hàng, trạng thái, thanh toán |

**Ngoại lệ và luồng thay thế:** B2: ID của người khác hoặc không tồn tại trả 404. **Kiểm tra và quy tắc:** Order, Payment và Return có trạng thái riêng.

**Truy vết:** FR-013 · MH-014, MH-015, MH-036 · `GET /orders; GET /orders/{id}`. `DonHang_Controller` → `DonHang_Service.chiTietCustomer` → DonHang_Repository, QuyenDonHang_Service · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-020. Test repo: DonHangCOD_MariaDb_Test.

![Hình 2.40. Hoạt động UC-020 – Xem lịch sử và chi tiết đơn](assets/diagrams/uc-020-activity.png)

![Hình 2.41. Tuần tự UC-020 – Xem lịch sử và chi tiết đơn](assets/diagrams/uc-020-sequence.png)

### UC-021. Hủy đơn của mình

**Mục tiêu:** Đơn chuyển trạng thái hủy nếu hợp lệ. **Kích hoạt:** Mở đơn và xem khả năng hủy. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer có đơn thuộc sở hữu. **Dữ liệu:** ID đơn.

**Điều kiện sau:** Đơn chuyển trạng thái hủy nếu hợp lệ. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.22. Luồng chính UC-021**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở đơn và xem khả năng hủy | Tính khả năng hủy theo trạng thái |
| B2 | Gửi xác nhận hủy | Kiểm tra lại ownership, trạng thái và hoàn tài nguyên theo giao dịch |

**Ngoại lệ và luồng thay thế:** B2: đơn người khác trả 404; đã đóng gói hoặc trạng thái không cho phép thì bị chặn. **Kiểm tra và quy tắc:** Hoàn kho/voucher đúng một lần; đã thu tiền xem nhánh hoàn.

**Truy vết:** FR-015 · MH-015 · `POST /orders/{id}/cancel`. `DonHang_Controller` → `DonHang_Service.huyCustomer` → DonHang_Repository, TonKho_Service · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-021. Test repo: DonHangCOD_MariaDb_Test.

![Hình 2.42. Hoạt động UC-021 – Hủy đơn của mình](assets/diagrams/uc-021-activity.png)

![Hình 2.43. Tuần tự UC-021 – Hủy đơn của mình](assets/diagrams/uc-021-sequence.png)

### UC-022. Quản lý danh sách yêu thích

**Mục tiêu:** Danh sách hiện mục còn lưu. **Kích hoạt:** Chọn yêu thích trên sản phẩm. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer. **Dữ liệu:** ID sản phẩm, hành động thêm hoặc bỏ.

**Điều kiện sau:** Danh sách hiện mục còn lưu. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.23. Luồng chính UC-022**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn yêu thích trên sản phẩm | Tạo liên kết user–sản phẩm hợp lệ |
| B2 | Mở wishlist hoặc chọn bỏ | Đọc danh sách hoặc xóa liên kết của phiên |

**Ngoại lệ và luồng thay thế:** B1: sản phẩm không hợp lệ không được lưu; danh sách rỗng hiển thị chỉ dẫn. **Kiểm tra và quy tắc:** Khóa duy nhất theo người dùng và sản phẩm.

**Truy vết:** FR-016 · MH-003, MH-018 · `GET /account/wishlist; POST /account/wishlist/{id}; POST /account/wishlist/{id}/delete`. `SauMua_Controller` → `SauMua_Service.themYeuThich hoặc xoaYeuThich` → YeuThich_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-022. Test repo: SauMua_MariaDb_Test.

![Hình 2.44. Hoạt động UC-022 – Quản lý danh sách yêu thích](assets/diagrams/uc-022-activity.png)

![Hình 2.45. Tuần tự UC-022 – Quản lý danh sách yêu thích](assets/diagrams/uc-022-sequence.png)

### UC-023. Tạo đánh giá dòng hàng

**Mục tiêu:** Đánh giá của dòng hàng được ghi. **Kích hoạt:** Mở biểu mẫu từ đơn. **Tác nhân:** Customer.

**Điều kiện trước:** Chủ dòng hàng và đơn đã DELIVERED. **Dữ liệu:** ID dòng hàng, sao, bình luận.

**Điều kiện sau:** Đánh giá của dòng hàng được ghi. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.24. Luồng chính UC-023**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở biểu mẫu từ đơn | Kiểm đơn, người mua và khả năng đánh giá |
| B2 | Gửi sao và bình luận | Kiểm DTO và ghi một tài liệu chờ duyệt |

**Ngoại lệ và luồng thay thế:** B2: trùng dòng đơn, trạng thái sai hoặc Mongo bận thì thông báo lỗi. **Kiểm tra và quy tắc:** Mỗi dòng tối đa một đánh giá; 1–5 sao, nội dung tối đa 1.000 ký tự.

**Truy vết:** FR-016 · MH-003, MH-015, MH-019, MH-036 · `GET/POST /orders/items/{id}/review`. `SauMua_Controller` → `SauMua_Service.luuDanhGia` → MariaDB kiểm đơn; MongoDanhGia_Store ghi nội dung. Bằng chứng G1–G6/DATA-01 trên fixture [7, 9]. Ca thiết kế TC-023. Test repo: SauMua_MongoDanhGia_Test, MongoDanhGia_Store_Test.

![Hình 2.46. Hoạt động UC-023 – Tạo đánh giá dòng hàng](assets/diagrams/uc-023-activity.png)

![Hình 2.47. Tuần tự UC-023 – Tạo đánh giá dòng hàng](assets/diagrams/uc-023-sequence.png)

### UC-024. Sửa đánh giá đã gửi

**Mục tiêu:** Phiên bản đánh giá mới chờ duyệt. **Kích hoạt:** Mở đánh giá hiện có. **Tác nhân:** Customer.

**Điều kiện trước:** Đánh giá tồn tại và thuộc chủ dòng hàng đủ điều kiện. **Dữ liệu:** ID dòng, sao, nội dung, phiên bản theo form.

**Điều kiện sau:** Phiên bản đánh giá mới chờ duyệt. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.25. Luồng chính UC-024**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở đánh giá hiện có | Đọc nội dung và phiên bản |
| B2 | Gửi chỉnh sửa | Đối chiếu phiên bản, cập nhật nội dung và đưa về chờ duyệt |

**Ngoại lệ và luồng thay thế:** B2: phiên bản cũ hoặc kho lỗi thì không ghi đè. **Kiểm tra và quy tắc:** Giữ duy nhất theo dòng đơn; lần sửa phải duyệt lại.

**Truy vết:** FR-016 · MH-019 · `GET /orders/items/{id}/review; POST /orders/items/{id}/review/edit`. `SauMua_Controller` → `SauMua_Service.luuDanhGia` → MariaDB kiểm đơn; MongoDanhGia_Store. Bằng chứng G1–G6/DATA-01 trên fixture [7, 9]. Ca thiết kế TC-024. Test repo: SauMua_MongoDanhGia_Test.

![Hình 2.48. Hoạt động UC-024 – Sửa đánh giá đã gửi](assets/diagrams/uc-024-activity.png)

![Hình 2.49. Tuần tự UC-024 – Sửa đánh giá đã gửi](assets/diagrams/uc-024-sequence.png)

### UC-025. Gửi yêu cầu đổi trả

**Mục tiêu:** Yêu cầu được tạo để Admin xử lý. **Kích hoạt:** Mở form đổi trả. **Tác nhân:** Customer.

**Điều kiện trước:** Đơn thuộc Customer, đã giao và còn hạn. **Dữ liệu:** ID đơn, dòng hàng, lượng đề nghị, lý do.

**Điều kiện sau:** Yêu cầu được tạo để Admin xử lý. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.26. Luồng chính UC-025**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở form đổi trả | Kiểm điều kiện và hiển thị lượng có thể yêu cầu |
| B2 | Gửi các mục cần đổi trả | Xác minh số lượng, lý do và ghi yêu cầu |

**Ngoại lệ và luồng thay thế:** B1/B2: quá hạn hoặc số lượng không hợp lệ thì từ chối. **Kiểm tra và quy tắc:** Trong 7 ngày theo chính sách; lượng yêu cầu không vượt lượng còn đủ điều kiện.

**Truy vết:** FR-017 · MH-015, MH-020 · `GET/POST /orders/{id}/returns/new`. `SauMua_Controller` → `SauMua_Service.yeuCau` → DoiTra_Repository · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-025. Test repo: SauMua_MariaDb_Test.

![Hình 2.50. Hoạt động UC-025 – Gửi yêu cầu đổi trả](assets/diagrams/uc-025-activity.png)

![Hình 2.51. Tuần tự UC-025 – Gửi yêu cầu đổi trả](assets/diagrams/uc-025-sequence.png)

### UC-026. Theo dõi đổi trả

**Mục tiêu:** Customer biết tiến độ xử lý. **Kích hoạt:** Mở danh sách đổi trả. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer. **Dữ liệu:** ID yêu cầu tùy chọn.

**Điều kiện sau:** Customer biết tiến độ xử lý. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.27. Luồng chính UC-026**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách đổi trả | Hiển thị yêu cầu của phiên |
| B2 | Chọn yêu cầu | Kiểm quyền sở hữu và đọc trạng thái/mục trả |

**Ngoại lệ và luồng thay thế:** B2: ID ngoài phạm vi sở hữu trả 404. **Kiểm tra và quy tắc:** Tách trạng thái đổi trả khỏi thanh toán và giao hàng.

**Truy vết:** FR-017 · MH-021, MH-022 · `GET /account/returns; GET /account/returns/{id}`. `SauMua_Controller` → `SauMua_Service.chiTiet` → DoiTra_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-026. Test repo: SauMua_MariaDb_Test.

![Hình 2.52. Hoạt động UC-026 – Theo dõi đổi trả](assets/diagrams/uc-026-activity.png)

![Hình 2.53. Tuần tự UC-026 – Theo dõi đổi trả](assets/diagrams/uc-026-sequence.png)

### UC-027. Lưu danh mục, thương hiệu và sản phẩm

**Mục tiêu:** Danh sách quản trị phản ánh bản ghi mới. **Kích hoạt:** Chọn nhóm và thao tác tạo hoặc sửa. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; tham chiếu hợp lệ khi sửa sản phẩm. **Dữ liệu:** Section, tên, slug, trạng thái và dữ liệu đặc thù.

**Điều kiện sau:** Danh sách quản trị phản ánh bản ghi mới. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.28. Luồng chính UC-027**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn nhóm và thao tác tạo hoặc sửa | Dựng form theo loại đối tượng |
| B2 | Gửi dữ liệu | Kiểm định dạng, trùng slug, FK và lưu |

**Ngoại lệ và luồng thay thế:** B2: slug trùng hoặc tham chiếu lỗi thì giữ form. **Kiểm tra và quy tắc:** Slug do server xác minh, các quan hệ catalog được kiểm ở DB.

**Truy vết:** FR-002 · MH-023, MH-024 · `GET /admin/catalog/{section}; GET/POST /admin/catalog/{section}/{new,{id}/edit}`. `AdminDanhMucSanPhamThuongHieu_Controller` → `DanhMucSanPhamThuongHieu_Service.save` → DanhMuc_Repository, ThuongHieu_Repository, SanPham_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-027. Test repo: DanhMucSanPhamThuongHieu_MariaDb_Test, AdminCatalogSecurityTest.

![Hình 2.54. Hoạt động UC-027 – Lưu danh mục, thương hiệu và sản phẩm](assets/diagrams/uc-027-activity.png)

![Hình 2.55. Tuần tự UC-027 – Lưu danh mục, thương hiệu và sản phẩm](assets/diagrams/uc-027-sequence.png)

### UC-028. Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ

**Mục tiêu:** Catalog công khai cập nhật tương ứng. **Kích hoạt:** Mở danh sách quản trị. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin và bản ghi tồn tại. **Dữ liệu:** Nhóm, ID.

**Điều kiện sau:** Catalog công khai cập nhật tương ứng. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.29. Luồng chính UC-028**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách quản trị | Hiển thị đối tượng và thao tác |
| B2 | Xác nhận thao tác xóa | Ngừng hiển thị sản phẩm hoặc xóa nhóm khi tham chiếu cho phép |

**Ngoại lệ và luồng thay thế:** B2: nhóm có sản phẩm tham chiếu bị từ chối xóa. **Kiểm tra và quy tắc:** Sản phẩm chuyển trạng thái để giữ lịch sử.

**Truy vết:** FR-002 · MH-023 · `POST /admin/catalog/{section}/{id}/delete`. `AdminDanhMucSanPhamThuongHieu_Controller` → `DanhMucSanPhamThuongHieu_Service.remove` → Repository catalog · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-028. Test repo: DanhMucSanPhamThuongHieu_MariaDb_Test.

![Hình 2.56. Hoạt động UC-028 – Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ](assets/diagrams/uc-028-activity.png)

![Hình 2.57. Tuần tự UC-028 – Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ](assets/diagrams/uc-028-sequence.png)

### UC-029. Lưu SKU, giá, tồn và ảnh

**Mục tiêu:** SKU hợp lệ hiển thị theo trạng thái. **Kích hoạt:** Mở danh sách và biểu mẫu SKU. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin và sản phẩm tồn tại. **Dữ liệu:** SKU, giá, tồn, ảnh tùy chọn, trạng thái và dữ liệu biến thể.

**Điều kiện sau:** SKU hợp lệ hiển thị theo trạng thái. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.30. Luồng chính UC-029**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách và biểu mẫu SKU | Kiểm quan hệ SKU–sản phẩm |
| B2 | Gửi dữ liệu và ảnh | Kiểm số lượng giữ, trùng SKU, định dạng & dung lượng; lưu ảnh bằng UUID |

**Ngoại lệ và luồng thay thế:** B2: ảnh sai định dạng, tồn thấp hơn lượng giữ hoặc trùng SKU trả lỗi. **Kiểm tra và quy tắc:** 0 ≤ tồn giữ ≤ tồn thực; MIME và phần mở rộng phải phù hợp.

**Truy vết:** FR-003 · MH-025, MH-026, MH-036 · `GET /admin/catalog/products/{productId}/variants; GET/POST đường dẫn new hoặc {variantId}/edit`. `AdminBienTheSanPham_Controller` → `BienTheSanPham_Service.luu` → BienTheSanPham_Repository · MariaDB; thư mục ảnh. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-029. Test repo: BienTheSanPham_MariaDb_Test.

![Hình 2.58. Hoạt động UC-029 – Lưu SKU, giá, tồn và ảnh](assets/diagrams/uc-029-activity.png)

![Hình 2.59. Tuần tự UC-029 – Lưu SKU, giá, tồn và ảnh](assets/diagrams/uc-029-sequence.png)

### UC-030. Ngừng hoạt động SKU

**Mục tiêu:** SKU dừng bán và giữ dữ liệu lịch sử. **Kích hoạt:** Mở danh sách SKU của sản phẩm. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin, SKU thuộc sản phẩm. **Dữ liệu:** ID sản phẩm và SKU.

**Điều kiện sau:** SKU dừng bán và giữ dữ liệu lịch sử. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.31. Luồng chính UC-030**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách SKU của sản phẩm | Dựng thao tác theo bản ghi |
| B2 | Chọn ngừng hoạt động | Kiểm SKU đúng chủ thể và cập nhật trạng thái |

**Ngoại lệ và luồng thay thế:** B2: SKU không thuộc sản phẩm hoặc điều kiện tồn giữ không cho phép thì từ chối. **Kiểm tra và quy tắc:** Ngừng hoạt động thay cho xóa lịch sử SKU.

**Truy vết:** FR-003 · MH-025 · `POST /admin/catalog/products/{productId}/variants/{variantId}/delete`. `AdminBienTheSanPham_Controller` → `BienTheSanPham_Service.ngungHoatDong` → BienTheSanPham_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-030. Test repo: BienTheSanPham_MariaDb_Test.

![Hình 2.60. Hoạt động UC-030 – Ngừng hoạt động SKU](assets/diagrams/uc-030-activity.png)

![Hình 2.61. Tuần tự UC-030 – Ngừng hoạt động SKU](assets/diagrams/uc-030-sequence.png)

### UC-031. Xử lý đơn và xác nhận thu tiền

**Mục tiêu:** Đơn tiến theo trạng thái đúng; COD được ghi PAID khi thu. **Kích hoạt:** Mở danh sách và chọn đơn. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; có đơn đang xử lý. **Dữ liệu:** ID đơn và trạng thái đích.

**Điều kiện sau:** Đơn tiến theo trạng thái đúng; COD được ghi PAID khi thu. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.32. Luồng chính UC-031**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách và chọn đơn | Đọc chi tiết và các chuyển trạng thái hợp lệ |
| B2 | Xác nhận trạng thái hoặc giao hàng và thu tiền COD | Kiểm chuyển trạng thái; cập nhật đơn và bản ghi liên quan theo giao dịch |

**Ngoại lệ và luồng thay thế:** B2: nhảy bước hoặc thao tác đơn đang chờ thanh toán không hợp lệ thì từ chối. **Kiểm tra và quy tắc:** Tách trạng thái đơn và thanh toán; giao COD và xác nhận thu tiền cùng transaction.

**Truy vết:** FR-011 · MH-014, MH-015 · `GET /admin/orders; GET /admin/orders/{id}; POST /admin/orders/{id}/status`. `AdminDonHang_Controller` → `DonHang_Service.chuyenAdmin` → DonHang_Repository và kho/thanh toán · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-031. Test repo: DonHangCOD_MariaDb_Test, Momo_MariaDb_Test.

![Hình 2.62. Hoạt động UC-031 – Xử lý đơn và xác nhận thu tiền](assets/diagrams/uc-031-activity.png)

![Hình 2.63. Tuần tự UC-031 – Xử lý đơn và xác nhận thu tiền](assets/diagrams/uc-031-sequence.png)

### UC-032. Khóa hoặc mở tài khoản

**Mục tiêu:** Tài khoản đích cập nhật trạng thái. **Kích hoạt:** Tìm tài khoản trong danh sách. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin và bản ghi đích tồn tại. **Dữ liệu:** ID tài khoản, cờ kích hoạt.

**Điều kiện sau:** Tài khoản đích cập nhật trạng thái. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.33. Luồng chính UC-032**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Tìm tài khoản trong danh sách | Hiển thị trạng thái tài khoản |
| B2 | Gửi thao tác khóa hoặc mở | Kiểm quyền, phiên bản phiên và mức thay đổi được phép |

**Ngoại lệ và luồng thay thế:** B2: Admin tự khóa hoặc phiên Admin lỗi thời thì bị chặn. **Kiểm tra và quy tắc:** Khóa tăng phiên bản xác thực, mở không làm phiên cũ sống lại.

**Truy vết:** FR-021 · MH-027 · `GET /admin/users; POST /admin/users/{id}/status`. `AdminNguoiDung_Controller` → `NguoiDung_Service.datTrangThai` → NguoiDung_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-032. Test repo: XacThuc_MariaDb_Test, AdminServiceMethodSecurityTest.

![Hình 2.64. Hoạt động UC-032 – Khóa hoặc mở tài khoản](assets/diagrams/uc-032-activity.png)

![Hình 2.65. Tuần tự UC-032 – Khóa hoặc mở tài khoản](assets/diagrams/uc-032-sequence.png)

### UC-033. Yêu cầu gửi link hỗ trợ mật khẩu

**Mục tiêu:** Link được gửi khi điều kiện và SMTP cho phép. **Kích hoạt:** Mở chi tiết tài khoản. **Tác nhân:** Admin; phối hợp SMTP.

**Điều kiện trước:** Phiên Admin, Customer đích đủ điều kiện. **Dữ liệu:** ID tài khoản, lý do hỗ trợ.

**Điều kiện sau:** Link được gửi khi điều kiện và SMTP cho phép. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.34. Luồng chính UC-033**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở chi tiết tài khoản | Hiển thị thông tin/phương thức hỗ trợ khả dụng |
| B2 | Gửi yêu cầu với lý do | Kiểm trạng thái, giới hạn gửi và ghi nhật ký phù hợp |

**Ngoại lệ và luồng thay thế:** B2: tài khoản không đủ điều kiện hoặc SMTP lỗi có phản hồi. **Kiểm tra và quy tắc:** Admin chỉ yêu cầu hỗ trợ, không biết token hoặc đặt hộ mật khẩu.

**Truy vết:** FR-021 · MH-027, MH-028 · `GET /admin/users/{id}; POST /admin/users/{id}/password-reset`. `AdminBaoMatTaiKhoan_Controller` → `MatKhau_Service.adminYeuCau` → MariaDB, SMTP. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-033. Test repo: XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.66. Hoạt động UC-033 – Yêu cầu gửi link hỗ trợ mật khẩu](assets/diagrams/uc-033-activity.png)

![Hình 2.67. Tuần tự UC-033 – Yêu cầu gửi link hỗ trợ mật khẩu](assets/diagrams/uc-033-sequence.png)

### UC-034. Tạo, sửa và ngừng voucher

**Mục tiêu:** Voucher hợp lệ được lưu. **Kích hoạt:** Mở biểu mẫu. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin. **Dữ liệu:** Mã, loại, mức, ngưỡng, trần, thời hạn, lượt, trạng thái.

**Điều kiện sau:** Voucher hợp lệ được lưu. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.35. Luồng chính UC-034**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở biểu mẫu | Hiển thị dữ liệu và trạng thái hiện thời |
| B2 | Gửi thông tin voucher | Kiểm loại, tỷ lệ, số lượt đã dùng/giữ, thời hạn và mã |

**Ngoại lệ và luồng thay thế:** B2: lỗi trùng, giá trị, khoảng thời gian hoặc giới hạn thì giữ form. **Kiểm tra và quy tắc:** FIXED/PERCENT; thời gian nhập UTC; ngừng qua cờ hoạt động.

**Truy vết:** FR-012 · MH-029, MH-030 · `GET /admin/vouchers; GET/POST /admin/vouchers/{new,{id}/edit}`. `AdminPhieuGiamGia_Controller` → `PhieuGiamGia_Service.luuAdmin` → PhieuGiamGia_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-034. Test repo: PhieuGiamGia_MariaDb_Test.

![Hình 2.68. Hoạt động UC-034 – Tạo, sửa và ngừng voucher](assets/diagrams/uc-034-activity.png)

![Hình 2.69. Tuần tự UC-034 – Tạo, sửa và ngừng voucher](assets/diagrams/uc-034-sequence.png)

### UC-035. Xóa voucher chưa có lịch sử

**Mục tiêu:** Voucher chưa có lịch sử được xóa. **Kích hoạt:** Xem mục voucher. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; voucher tồn tại. **Dữ liệu:** ID voucher.

**Điều kiện sau:** Voucher chưa có lịch sử được xóa. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.36. Luồng chính UC-035**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Xem mục voucher | Hiển thị voucher và thao tác |
| B2 | Xác nhận xóa | Khóa và kiểm mức sử dụng/tham chiếu |

**Ngoại lệ và luồng thay thế:** B2: có lịch sử hoặc tham chiếu thì từ chối. **Kiểm tra và quy tắc:** Ngừng hoạt động là thao tác áp dụng với voucher cần giữ lịch sử.

**Truy vết:** FR-012 · MH-029 · `POST /admin/vouchers/{id}/delete`. `AdminPhieuGiamGia_Controller` → `PhieuGiamGia_Service.xoaAdmin` → PhieuGiamGia_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-035. Test repo: PhieuGiamGia_MariaDb_Test.

![Hình 2.70. Hoạt động UC-035 – Xóa voucher chưa có lịch sử](assets/diagrams/uc-035-activity.png)

![Hình 2.71. Tuần tự UC-035 – Xóa voucher chưa có lịch sử](assets/diagrams/uc-035-sequence.png)

### UC-036. Duyệt hoặc ẩn đánh giá

**Mục tiêu:** Đánh giá đã duyệt có thể hiển thị công khai. **Kích hoạt:** Lọc danh sách đánh giá. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; kho review khả dụng. **Dữ liệu:** ID document, cờ hiển thị và phiên bản.

**Điều kiện sau:** Đánh giá đã duyệt có thể hiển thị công khai. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.37. Luồng chính UC-036**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Lọc danh sách đánh giá | Đọc document theo trạng thái, sản phẩm và trang |
| B2 | Chọn duyệt hoặc ẩn | Kiểm phiên bản và ghi trạng thái |

**Ngoại lệ và luồng thay thế:** B2: phiên bản cũ hoặc Mongo không sẵn sàng thì hiện lỗi. **Kiểm tra và quy tắc:** Duyệt phiên bản cụ thể; sửa nội dung cần duyệt lại.

**Truy vết:** FR-016 · MH-031 · `GET /admin/reviews; POST /admin/reviews/{id}/visibility`. `AdminSauMua_Controller` → `SauMua_Service.datHienThi` → MongoDanhGia_Store. Bằng chứng G1–G6/DATA-01 trên fixture [7, 9]. Ca thiết kế TC-036. Test repo: SauMua_MongoDanhGia_Test, AdminDanhGiaPagesTest.

![Hình 2.72. Hoạt động UC-036 – Duyệt hoặc ẩn đánh giá](assets/diagrams/uc-036-activity.png)

![Hình 2.73. Tuần tự UC-036 – Duyệt hoặc ẩn đánh giá](assets/diagrams/uc-036-sequence.png)

### UC-037. Xử lý yêu cầu đổi trả

**Mục tiêu:** Customer theo dõi trạng thái mới. **Kích hoạt:** Mở yêu cầu cụ thể. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; yêu cầu tồn tại. **Dữ liệu:** ID yêu cầu, trạng thái đích.

**Điều kiện sau:** Customer theo dõi trạng thái mới. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.38. Luồng chính UC-037**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở yêu cầu cụ thể | Hiển thị mục và bước tiếp theo |
| B2 | Xác nhận quyết định hoặc tiến độ | Kiểm chuyển trạng thái và lưu kết quả |

**Ngoại lệ và luồng thay thế:** B2: chuyển trạng thái sai bị từ chối. **Kiểm tra và quy tắc:** Quy trình thủ công, không tự nhập lại kho hoặc đổi thanh toán.

**Truy vết:** FR-017 · MH-021, MH-022 · `GET /admin/returns; GET /admin/returns/{id}; POST /admin/returns/{id}/status`. `AdminSauMua_Controller` → `SauMua_Service.chuyenDoiTra` → DoiTra_Repository · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-037. Test repo: SauMua_MariaDb_Test.

![Hình 2.74. Hoạt động UC-037 – Xử lý yêu cầu đổi trả](assets/diagrams/uc-037-activity.png)

![Hình 2.75. Tuần tự UC-037 – Xử lý yêu cầu đổi trả](assets/diagrams/uc-037-sequence.png)

### UC-038. Xem thống kê theo kỳ

**Mục tiêu:** Hiển thị KPI từ dữ liệu hợp lệ. **Kích hoạt:** Mở dashboard. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin. **Dữ liệu:** Khoảng ngày và ngưỡng tồn.

**Điều kiện sau:** Hiển thị KPI từ dữ liệu hợp lệ. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.39. Luồng chính UC-038**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở dashboard | Đọc kỳ mặc định và KPI |
| B2 | Đổi kỳ hoặc ngưỡng | Xác thực bộ lọc, tính KPI, so sánh kỳ, báo tình trạng dữ liệu |

**Ngoại lệ và luồng thay thế:** B2: bộ lọc sai kèm phản hồi; Mongo lỗi thì phần review unavailable. **Kiểm tra và quy tắc:** Kỳ theo múi giờ Việt Nam; doanh thu dùng điều kiện thanh toán đã thu.

**Truy vết:** FR-014 · MH-032 · `GET /admin/dashboard`. `AdminTongQuan_Controller` → `ThongKe_Service.tongQuan` → ThongKe_Repository · MariaDB; MongoDanhGia_Store. Bằng chứng G1–G6/DATA-01 trên fixture [7, 9]. Ca thiết kế TC-038. Test repo: ThongKe_MariaDb_Test, ThongKeServiceTest.

![Hình 2.76. Hoạt động UC-038 – Xem thống kê theo kỳ](assets/diagrams/uc-038-activity.png)

![Hình 2.77. Tuần tự UC-038 – Xem thống kê theo kỳ](assets/diagrams/uc-038-sequence.png)

### UC-039. Tra cứu FAQ và hỏi trợ lý catalog

**Mục tiêu:** Câu trả lời gắn nguồn hoặc thông báo thiếu thông tin. **Kích hoạt:** Mở trang tư vấn. **Tác nhân:** Khách truy cập; phối hợp Ollama khi bật RAG.

**Điều kiện trước:** Catalog/FAQ có nguồn; tùy chọn RAG đã bật nếu dùng. **Dữ liệu:** Câu hỏi văn bản.

**Điều kiện sau:** Câu trả lời gắn nguồn hoặc thông báo thiếu thông tin. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.40. Luồng chính UC-039**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở trang tư vấn | Hiển thị chế độ và form |
| B2 | Gửi câu hỏi | Tra FAQ/căn cứ catalog; RAG truy xuất khi bật và đọc lại giá/tồn từ nguồn |

**Ngoại lệ và luồng thay thế:** B2: dữ liệu không đủ hoặc AI không khả dụng thì dùng fallback phù hợp. **Kiểm tra và quy tắc:** Không tự ghi dữ liệu giao dịch hay chẩn đoán da.

**Truy vết:** FR-018 · MH-033 · `GET/POST /chat`. `TuVan_Controller` → `TuVan_Service.hoi` → FAQ và catalog · MariaDB; vector store và Ollama tùy cấu hình. P10 FAQ và RAG với Ollama mô phỏng [6]. Ca thiết kế TC-039. Test repo: TuVanFaq_MariaDb_Test, TuVanRag_MariaDb_Test.

![Hình 2.78. Hoạt động UC-039 – Tra cứu FAQ và hỏi trợ lý catalog](assets/diagrams/uc-039-activity.png)

![Hình 2.79. Tuần tự UC-039 – Tra cứu FAQ và hỏi trợ lý catalog](assets/diagrams/uc-039-sequence.png)

### UC-040. Nạp lại nguồn tư vấn

**Mục tiêu:** Trạng thái nạp lại được phản ánh. **Kích hoạt:** Mở quản trị tư vấn. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; RAG bật nếu nạp vector. **Dữ liệu:** Yêu cầu nạp lại.

**Điều kiện sau:** Trạng thái nạp lại được phản ánh. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.41. Luồng chính UC-040**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở quản trị tư vấn | Hiển thị chế độ và trạng thái dữ liệu |
| B2 | Chọn nạp lại | Đọc catalog/FAQ và cập nhật chỉ mục khi chế độ cho phép |

**Ngoại lệ và luồng thay thế:** B2: tắt RAG hoặc provider lỗi thì không khẳng định chỉ mục mới thành công. **Kiểm tra và quy tắc:** Nguồn từ catalog/FAQ có thể kiểm chứng.

**Truy vết:** FR-018 · MH-035 · `GET /admin/ai; POST /admin/ai/reindex`. `AdminTuVan_Controller` → `TuVan_Service.napLai` → MariaDB và vector store tùy cấu hình. P10 FAQ và RAG với Ollama mô phỏng [6]. Ca thiết kế TC-040. Test repo: TuVanRag_MariaDb_Test.

![Hình 2.80. Hoạt động UC-040 – Nạp lại nguồn tư vấn](assets/diagrams/uc-040-activity.png)

![Hình 2.81. Tuần tự UC-040 – Nạp lại nguồn tư vấn](assets/diagrams/uc-040-sequence.png)

### UC-041. Gửi biểu mẫu tư vấn da

**Mục tiêu:** Hiển thị kết quả từ bản ghi sản phẩm hoặc phản hồi thiếu dữ liệu. **Kích hoạt:** Mở biểu mẫu tư vấn da. **Tác nhân:** Khách truy cập; phối hợp Ollama khi bật mô hình.

**Điều kiện trước:** Biểu mẫu có dữ liệu hợp lệ; cần provider để xếp hạng khi có ứng viên. **Dữ liệu:** Loại da, vấn đề, độ nhạy cảm, nhu cầu.

**Điều kiện sau:** Hiển thị kết quả từ bản ghi sản phẩm hoặc phản hồi thiếu dữ liệu. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.42. Luồng chính UC-041**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở biểu mẫu tư vấn da | Hiển thị trường nhập và mô tả |
| B2 | Gửi thông tin | Kiểm DTO, lấy tối đa 8 ứng viên từ catalog, gọi mô hình chọn tối đa 3 mã và kiểm mã thuộc danh sách |

**Ngoại lệ và luồng thay thế:** B2: không có ứng viên thì phản hồi theo catalog; lỗi provider hoặc dạng kết quả sai thì hiện lỗi. **Kiểm tra và quy tắc:** Khác luồng chatbot FAQ/RAG; mô tả vấn đề không quá 1.000 ký tự.

**Truy vết:** FR-022 · MH-034 · `GET/POST /tu-van-da`. `TuVanDa_Controller` → `TuVanDaService.tuVan` → BienTheSanPham_Repository · MariaDB; RagProvider.chat qua Ollama. Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp. Ca thiết kế TC-041. Test repo: TuVanDaControllerTest, TuVanDaServiceTest.

![Hình 2.82. Hoạt động UC-041 – Gửi biểu mẫu tư vấn da](assets/diagrams/uc-041-activity.png)

![Hình 2.83. Tuần tự UC-041 – Gửi biểu mẫu tư vấn da](assets/diagrams/uc-041-sequence.png)


# CHƯƠNG 3. THIẾT KẾ VÀ HIỆN THỰC

## 3.1 Mô hình lớp (Class Diagram)

### 3.1.1 Mô hình

Ứng dụng là monolith Java 21, Spring Boot 3.5.16 và Maven. Spring MVC nhận request/response; Thymeleaf render HTML từ máy chủ. Spring Security giữ phiên và áp dụng vai trò. Controllers gọi service; repository dùng JPA hoặc JDBC theo module. Hệ thống dùng MariaDB cho giao dịch, MongoDB cho nội dung đánh giá và Redis cho OTP/giới hạn xác thực. DTO chịu kiểm tra trường và điều kiện form. Luồng ghi dùng CSRF và chuyển hướng sau POST khi hợp đồng quy định [1, 3–4].

![Hình 3.1. Lớp catalog và biến thể](assets/diagrams/class-catalog.png)

![Hình 3.2. Lớp xác thực và hồ sơ](assets/diagrams/class-auth.png)

![Hình 3.3. Lớp xử lý COD theo tầng](assets/diagrams/class-mvc.png)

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

![Hình 3.4. EER catalog và sổ địa chỉ](assets/diagrams/eer-catalog.png)

![Hình 3.5. EER đơn hàng và thanh toán](assets/diagrams/eer-order.png)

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

![Hình 3.6. Điều hướng Guest](assets/diagrams/nav-guest.png)

![Hình 3.7. Điều hướng Customer](assets/diagrams/nav-customer.png)

![Hình 3.8. Điều hướng Admin](assets/diagrams/nav-admin.png)

## 3.4 Màn hình của ứng dụng

Ảnh ghi nguồn theo lần chụp. Ảnh REPORT-01 dùng Chrome headless tại localhost với trang công khai. Khi chưa có ảnh hiện hành, nội dung dựa trên controller và template; ảnh checkpoint được ghi đúng mốc. Các template fragment lặp lại như header, footer, phân trang và KPI được mô tả trong màn sử dụng.

### MH-001. Trang chủ

**Truy cập:** `/` · Công khai. **Mục đích và tương tác:** Hero, nhóm sản phẩm, thẻ/đề xuất và điều hướng đến catalog hoặc chi tiết; khu vực có thể thiếu dữ liệu.

**Nguồn:** `src/main/resources/templates/home/index.html`. **Use case:** UC-001, UC-002.

![Hình 3.9. Trang chủ (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](assets/screenshots/mh-001.png)

### MH-002. Danh sách sản phẩm

**Truy cập:** `/products` · Công khai. **Mục đích và tương tác:** Từ khóa, lọc nhóm/hãng/giá, sắp xếp, thẻ và phân trang; bộ lọc không khớp có trạng thái rỗng.

**Nguồn:** `src/main/resources/templates/product/list.html`. **Use case:** UC-001.

![Hình 3.10. Danh sách sản phẩm (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](assets/screenshots/mh-002.png)

### MH-003. Chi tiết SKU

**Truy cập:** `/products/{slug}` · Công khai. **Mục đích và tương tác:** Ảnh, chọn biến thể, giá/tồn, nút giỏ, yêu thích, đánh giá; hết hàng hạn chế thêm; review lỗi có trạng thái riêng.

**Nguồn:** `src/main/resources/templates/product/detail.html`. **Use case:** UC-002, UC-015, UC-022, UC-023.

![Hình 3.11. Chi tiết SKU (checkpoint DATA-01 ngày 26/11/2026, không đồng nhất phiên REPORT-01)](assets/screenshots/mh-003.png)

### MH-004. Đăng nhập

**Truy cập:** `/login` · Công khai. **Mục đích và tương tác:** Email, mật khẩu, nút gửi và liên kết reset; lỗi xác thực trả lại form; OAuth hiển thị theo cấu hình.

**Nguồn:** `src/main/resources/templates/auth/login.html`. **Use case:** UC-004, UC-006.

![Hình 3.12. Đăng nhập (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](assets/screenshots/mh-004.png)

### MH-005. Đăng ký và xác minh

**Truy cập:** `/register` · Công khai. **Mục đích và tương tác:** Họ tên/email/mật khẩu và bước OTP khi có challenge; gửi lại/hủy, báo mã sai hoặc vấn đề Redis/SMTP.

**Nguồn:** `src/main/resources/templates/auth/register.html`. **Use case:** UC-003.

![Hình 3.13. Đăng ký và xác minh (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](assets/screenshots/mh-005.png)

### MH-006. Quên mật khẩu

**Truy cập:** `/forgot-password` · Công khai. **Mục đích và tương tác:** Email có kiểu phù hợp và nút gửi; phản hồi chung khi yêu cầu tiếp nhận.

**Nguồn:** `src/main/resources/templates/auth/forgot-password.html`. **Use case:** UC-007.

![Hình 3.14. Quên mật khẩu (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](assets/screenshots/mh-006.png)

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

![Hình 3.15. Giỏ hàng (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](assets/screenshots/mh-012.png)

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

![Hình 3.16. Dashboard (checkpoint UI-01C ngày 26/11/2026, không đồng nhất phiên REPORT-01)](assets/screenshots/mh-032.png)

### MH-033. Tra cứu FAQ và chat

**Truy cập:** `/chat` · Công khai. **Mục đích và tương tác:** Form câu hỏi, nguồn và kết quả; hiển thị chế độ hoặc phản hồi khi không đủ dữ liệu.

**Nguồn:** `src/main/resources/templates/TuVanDa.html`. **Use case:** UC-039.

![Hình 3.17. Tra cứu FAQ và chat (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](assets/screenshots/mh-033.png)

### MH-034. Biểu mẫu tư vấn da

**Truy cập:** `/tu-van-da` · Công khai. **Mục đích và tương tác:** Trường hồ sơ da, mục tiêu, nút tư vấn; dữ liệu thiếu/lỗi tích hợp có phản hồi.

**Nguồn:** `src/main/resources/templates/chat/TuVanDa.html`. **Use case:** UC-041.

![Hình 3.18. Biểu mẫu tư vấn da (REPORT-01, 26/11/2026, Chrome headless 1366 × 1024, HTTP 200)](assets/screenshots/mh-034.png)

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


# CHƯƠNG 4. KẾT LUẬN

## 4.1 Kết quả đạt được

BeautyShop đã hiện thực luồng catalog, giỏ, mua COD, giao và xác nhận thu tiền; các giao tác kho và voucher được kiểm theo trạng thái. P10 đã ghi nhận một lượt Chrome E2E và các tình huống đồng thời trên MariaDB cô lập [6]. Ở checkpoint G1–G6, báo cáo ghi nhận kết quả về phân quyền, MongoDB, điều hướng, khả năng thao tác với bàn phím và phân trang trên fixture [7]. Luồng OTP, khôi phục và định danh OAuth đã có code; bằng chứng AUTH-03 phân biệt rõ callback, gửi mail mô phỏng và nhà cung cấp thật [8].

Lượt soạn báo cáo chạy lại bộ Maven với Java 21 và đóng gói JAR. Các thông tin đo được, nguồn và điều kiện chạy nằm ở mục 3.5. Số ca trong suite tự động và số tình huống truy vết trong báo cáo là hai đơn vị đếm khác nhau.

## 4.2 Hạn chế của đồ án

- P10 chặn kiểm MoMo Sandbox thật do thiếu merchant và IPN HTTPS công khai. Mock kiểm contract và chuyển trạng thái; nghiệm thu Sandbox cần đối soát thực tế.
- AUTH-03 ghi nhận Redis local từ chối kết nối ở lần quan sát, chưa xác nhận OTP qua Gmail hay consent/callback Google và GitHub bằng tài khoản thật. Người dùng chưa thể hoàn tất OTP trên môi trường thiếu Redis/SMTP tương ứng.
- RAG có fallback FAQ. Lượt P10 chứng minh đường mô phỏng Ollama, chưa chứng minh đáp ứng của model thật. Biểu mẫu tư vấn da cũng dùng RagProvider và xếp hạng danh sách sản phẩm từ catalog; mức kiểm chứng ở đây dừng ở bài thử có kiểm soát. Admin có thao tác nạp lại nguồn, còn yêu cầu CRUD FAQ chưa xác định route tương ứng.
- Nội dung đánh giá dựa vào MongoDB; khi kho mất kết nối hoặc thiếu index bắt buộc, màn giao diện có thể báo tạm thời không tải được. Các giao dịch SQL còn hoạt động trong fixture DATA-01 [9].
- Chưa có dữ liệu tải đại diện để kết luận độ trễ P95. Mốc G1–G6 chỉ xác nhận ở fixture; sổ triển khai vẫn ghi các gói CART-01 đến QA-01 theo phạm vi kế tiếp. Những gói cải tiến này và các chức năng nền cùng tên có phạm vi khác nhau.
- Chưa có bằng chứng thể hiện hệ thống được công bố trên host production. Chưa đủ ảnh phiên hiện hành cho mọi màn hình; các ảnh checkpoint cũ được gắn nhãn theo nguồn.

## 4.3 Hướng phát triển

Ưu tiên kiểm lại COD và phân quyền trên dữ liệu demo cô lập, sau đó chạy các gói cải tiến đang chờ theo thứ tự phụ thuộc. Khi có hạ tầng, nghiệm thu Redis/SMTP và OAuth thật với tài khoản thử nghiệm. Chạy MoMo Sandbox qua HTTPS sau khi có merchant, ghi kết quả cho IPN trùng và giao dịch không xác định, rồi kiểm backup/restore đồng thời SQL và Mongo. Đo hiệu năng catalog với bộ tải và kích cỡ dữ liệu được nêu rõ trước khi so sánh với NFR-001. FR-019 chỉ xem xét khi có mục tiêu dữ liệu và tiêu chí đánh giá độc lập.


# CHƯƠNG 5. KHỞI NGHIỆP

## 5.1 Ý tưởng và vấn đề khách hàng

Ý tưởng vận hành một website bán mỹ phẩm trực tiếp, trong đó khách xem các biến thể, biết khả năng đặt và kiểm tra được tình trạng đơn. Vấn đề mà nhóm muốn xử lý là sự thiếu nhất quán giữa nội dung sản phẩm, tồn thực tế và thông tin sau bán. Đây là giả thuyết xuất phát từ thiết kế bài toán, chưa có dữ liệu khảo sát hay phỏng vấn để suy rộng.

## 5.2 Khách hàng mục tiêu và giá trị cung cấp

Khách hàng mục tiêu giả định là người mua cần so sánh hãng, dung tích, thành phần và mức giá trước khi đặt. Giá trị dự kiến là chọn đúng SKU, biết tổng tiền trước khi xác nhận, theo dõi đơn và gửi đổi trả theo điều kiện rõ ràng. Cửa hàng được hỗ trợ về catalog, tồn theo SKU, xử lý đơn và tổng hợp thu tiền. Khả năng tư vấn được giới hạn ở thông tin có nguồn và phạm vi trình bày trên website.

## 5.3 Mô hình kinh doanh và nguồn thu

Mô hình phù hợp với code hiện tại là nhà bán lẻ một cửa hàng, tự chịu trách nhiệm nguồn hàng và bán cho khách cuối. Nguồn thu giả định đến từ hàng hóa đã giao và đã thu tiền. Một sản phẩm phần mềm cho nhiều cửa hàng cần cơ chế cài đặt, hỗ trợ và/hoặc tách dữ liệu theo khách hàng. Mô hình sàn còn cần đăng ký người bán, kiểm duyệt theo seller và quyết toán. Hai lựa chọn này là mô hình khác, nằm ngoài phạm vi triển khai hiện hành.

## 5.4 Kênh tiếp cận và cách vận hành

Kênh giả định gồm trang danh mục, tìm kiếm tự nhiên và liên kết đến trang sản phẩm từ kênh của cửa hàng. Admin cập nhật nguồn gốc, hình ảnh có quyền, giá, tồn và thông tin sản phẩm; người phụ trách xác nhận đơn, chuẩn bị hàng, thống nhất mốc giao/thu và rà soát đổi trả. Nếu mở thử nghiệm, cần đo tỷ lệ từ xem SKU đến đặt đơn, tỷ lệ giao thành công và nguyên nhân hủy trên dữ liệu thu thập có mục đích rõ.

## 5.5 Nguồn lực, chi phí và đánh giá khả thi

Để lập kế hoạch một tháng, đặt đơn vị là đồng/tháng. Chi phí vận hành dự kiến bằng hosting + DB/backup + tên miền phân bổ theo tháng + nhân sự vận hành + hỗ trợ cố định. Biên đóng góp một đơn bằng số tiền đã thu trừ giá vốn, phí giao cửa hàng chịu, phí thanh toán và chi phí hoàn dự kiến. Điểm hòa vốn minh họa bằng chi phí cố định tháng chia biên đóng góp trung bình dương mỗi đơn. Các biến này chưa có đầu vào kiểm chứng nên chưa đưa tổng tiền hoặc dự báo doanh thu.

Khả thi kỹ thuật bước đầu dựa trên luồng COD đã được thử trong fixture. Khả thi thương mại cần dữ liệu về giá vốn, thời gian vận hành, giao hàng, pháp lý và quyền đối với catalog và hình ảnh.

## 5.6 Rủi ro và lộ trình phát triển

Thử nghiệm phạm vi hẹp với danh mục có hồ sơ quyền sử dụng và chính sách hậu mãi cụ thể. Dùng kết quả giao/thu và phản hồi để quyết định mở rộng nguồn hàng. Chuẩn bị phương án xử lý thiếu tồn, hoàn COD/thanh toán, sao lưu và phục hồi, gián đoạn mail hoặc Mongo, cũng như các câu hỏi vượt phạm vi tư vấn. Mở thanh toán điện tử và AI sau khi xác minh hạ tầng và các tiêu chí ở mục 4.3.


# TÀI LIỆU THAM KHẢO

## Tiếng Việt

[1] Nhóm BeautyShop, 2026. *README BeautyShop và hướng dẫn chạy*. README.md, docs/deployment/01-local-db-and-flyway.md, docs/deployment/06-p10-demo.md, docs/deployment/07-mongodb-danh-gia.md.

[2] Nhóm BeautyShop, 2026. *SRS v1.1, baseline v4; Business Rules v1.0; Quyết định dự án*. docs/requirements/01-srs.md, docs/requirements/02-business-rules.md, docs/DECISIONS.md.

[3] Nhóm BeautyShop, 2026. *Kiến trúc, ERD v5, giao dịch đơn–thanh toán–kho*. docs/design/01-architecture.md, docs/design/02-erd.md, docs/design/03-order-payment-inventory.md.

[4] Nhóm BeautyShop, 2026. *Mã nguồn và cấu hình BeautyShop*. Nhánh main, HEAD 38fb1ca và working tree ngày 26/11/2026. pom.xml; src/main/java; src/main/resources; src/test/java.

[5] Nhóm BeautyShop, 2026. *Roadmap, phân công theo vai trò và hồ sơ dữ liệu demo*. docs/03-roadmap-and-team.md, docs/data/README.md, docs/data/product-research.csv.

[6] Nhóm BeautyShop, 19/11/2026. *Báo cáo kiểm thử P10*. docs/testing/02-p10-results.md. Baseline 448225d và thay đổi P08–P10.

[7] Nhóm BeautyShop, 26/11/2026. *Sổ triển khai BeautyShop và kết quả G1–G6*. docs/reviews/BEAUTYSHOP_IMPLEMENTATION_PROGRESS.md và báo cáo SEC-01, DATA-01, ARCH-01, NAV-01, UI-01C, UI-01P.

[8] Nhóm BeautyShop, 2026. *Nghiệm thu AUTH-02 và kiểm tra AUTH-03*. docs/reviews/AUTH-02-nghiem-thu-xac-thuc.md, docs/reviews/AUTH-03-kiem-tra-xac-thuc.md, docs/qa/AUTH-03/results.json.

[9] Nhóm BeautyShop, 26/11/2026. *DATA-01 · Kho đánh giá MongoDB*. docs/reviews/DATA-01-ket-qua.md.

[10] Nhóm BeautyShop, 26/11/2026. *Bằng chứng biên soạn REPORT-01*. docs/qa/REPORT-01 và docs/ui/screenshots/REPORT-01.


# PHỤ LỤC

## A. Cài đặt và thao tác demo

1. Chuẩn bị JDK 21, Maven 3.9+, MariaDB và cơ sở dữ liệu dev riêng đã được cấp quyền. Đặt biến môi trường trong tiến trình khởi chạy. Dùng V1–V7 theo Flyway và giữ JPA validate [1].
2. Chạy `powershell -File scripts/p00.ps1 -Task run`, sau đó mở `http://localhost:8080/` và `/products`. Hướng dẫn runbook P10 nêu cách chuẩn bị catalog fixture và cấp quyền Admin. Với data thử, dùng schema cô lập theo cờ của từng suite.
3. Chọn sản phẩm/SKU, thêm giỏ Guest, đăng nhập Customer thử nghiệm, chọn hoặc tạo địa chỉ, báo giá và đặt COD. Trong phiên Admin riêng, mở đơn, xác nhận, đóng gói, giao và xác nhận đã thu. Customer quay lại lịch sử để đối chiếu.
4. Khi cần review, chạy MongoDB và kiểm bộ index theo runbook. Khi cần đăng ký, đặt Redis và SMTP trong môi trường thử. Kích hoạt MoMo mock hoặc AI chỉ theo runbook và ghi rõ mode. Giữ mọi bí mật ngoài tài liệu, repo và log.

| Biến (nhóm) | Ví dụ và cách dùng |
| --- | --- |
| SPRING_PROFILES_ACTIVE, DB_URL, DB_USER, DB_PASSWORD | dev; jdbc:mariadb://localhost:3306/beautyshop_demo; user và mật khẩu theo môi trường |
| MONGODB_URI | mongodb://127.0.0.1:27017/beautyshop_demo trong demo tách biệt |
| AUTH_PUBLIC_URL, REDIS_HOST, REDIS_PORT, REDIS_USERNAME, REDIS_PASSWORD, REDIS_SSL_ENABLED | http://localhost:8080; 127.0.0.1:6379; thông tin đăng nhập và TLS theo môi trường |
| MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD, MAIL_FROM, MAIL_SMTP_AUTH, MAIL_SMTP_STARTTLS | Mailpit ở 127.0.0.1:1025 với auth/TLS false cho môi trường mô phỏng có kiểm soát |
| GOOGLE_CLIENT_ID, GOOGLE_CLIENT_SECRET, GITHUB_CLIENT_ID, GITHUB_CLIENT_SECRET | Chỉ cấp theo provider trong biến môi trường |
| MOMO_ENABLED, MOMO_MODE, MOMO_PARTNER_CODE, MOMO_ACCESS_KEY, MOMO_SECRET_KEY, MOMO_REDIRECT_URL, MOMO_IPN_URL | Tắt mặc định hoặc dùng mode mock trong fixture; Sandbox thật cần thông số riêng |
| AI_ENABLED, AI_PROVIDER, OLLAMA_BASE_URL, OLLAMA_CHAT_MODEL, OLLAMA_EMBED_MODEL | FAQ ở mặc định; bật Ollama theo hướng dẫn P09 |
| P01_MARIADB_TEST, P23_MONGO_TEST | Bật cho suite tích hợp khi có fixture cô lập đã cấu hình |

## B. Bảng route và truy vết

Bảng chi tiết dưới đây giữ các đường dẫn theo nhóm nghiệp vụ và cơ chế thực thi. Với nhóm tạo/sửa, ký pháp `{new,{id}/edit}` biểu diễn hai đường dẫn tương ứng. Sổ màn hình tại mục 3.4 bổ sung các trang chia sẻ template.

| UC | HTTP / route | Xử lý | Màn hình |
| --- | --- | --- | --- |
| UC-001 | GET /products | CuaHang_Controller | MH-001, MH-002 |
| UC-002 | GET /products/{slug} | CuaHang_Controller | MH-001, MH-003 |
| UC-003 | GET/POST /register; POST /register/{verify-otp,resend-otp,cancel} | TaiKhoan_Controller | MH-005 |
| UC-004 | GET/POST /login | Bootstrap_Controller | MH-004, MH-036 |
| UC-005 | POST /logout | Spring Security | — |
| UC-006 | GET /oauth2/authorization/{provider}; GET /login/oauth2/code/{registrationId} | Spring Security | MH-004 |
| UC-007 | GET/POST /forgot-password | DatLaiMatKhau_Controller | MH-006 |
| UC-008 | GET/POST /reset-password | DatLaiMatKhau_Controller | MH-007 |
| UC-009 | GET /account/security; POST /account/security/password | BaoMatTaiKhoan_Controller | MH-008 |
| UC-010 | POST /account/security/oauth/{provider}; POST /account/security/{oauth/confirm,email/send,email/verify,reauth/password} | BaoMatTaiKhoan_Controller | MH-008 |
| UC-011 | POST /account/security/oauth/{provider}/unlink | BaoMatTaiKhoan_Controller | MH-008 |
| UC-012 | GET/POST /account | TaiKhoan_Controller | MH-009 |
| UC-013 | GET /account/addresses; GET/POST /account/addresses/{new,{id}/edit} | DiaChiNguoiDung_Controller | MH-010, MH-011 |
| UC-014 | POST /account/addresses/{id}/delete | DiaChiNguoiDung_Controller | MH-010 |
| UC-015 | GET /cart; POST /cart/items; POST /cart/items/{variant}/quantity | GioHang_Controller | MH-003, MH-012, MH-036 |
| UC-016 | GET /checkout; POST /checkout/quote | Checkout_Controller | MH-013 |
| UC-017 | POST /checkout | Checkout_Controller | MH-013 |
| UC-018 | POST /checkout; POST /orders/{id}/momo/retry; GET /payment/momo/mock/{id} | Checkout_Controller, Momo_Controller | MH-013, MH-016 |
| UC-019 | POST /payment/momo/ipn; POST /admin/orders/{id}/momo/reconcile; GET /payment/momo/return | Momo_Controller | MH-015, MH-016, MH-017, MH-036 |
| UC-020 | GET /orders; GET /orders/{id} | DonHang_Controller | MH-014, MH-015, MH-036 |
| UC-021 | POST /orders/{id}/cancel | DonHang_Controller | MH-015 |
| UC-022 | GET /account/wishlist; POST /account/wishlist/{id}; POST /account/wishlist/{id}/delete | SauMua_Controller | MH-003, MH-018 |
| UC-023 | GET/POST /orders/items/{id}/review | SauMua_Controller | MH-003, MH-015, MH-019, MH-036 |
| UC-024 | GET /orders/items/{id}/review; POST /orders/items/{id}/review/edit | SauMua_Controller | MH-019 |
| UC-025 | GET/POST /orders/{id}/returns/new | SauMua_Controller | MH-015, MH-020 |
| UC-026 | GET /account/returns; GET /account/returns/{id} | SauMua_Controller | MH-021, MH-022 |
| UC-027 | GET /admin/catalog/{section}; GET/POST /admin/catalog/{section}/{new,{id}/edit} | AdminDanhMucSanPhamThuongHieu_Controller | MH-023, MH-024 |
| UC-028 | POST /admin/catalog/{section}/{id}/delete | AdminDanhMucSanPhamThuongHieu_Controller | MH-023 |
| UC-029 | GET /admin/catalog/products/{productId}/variants; GET/POST đường dẫn new hoặc {variantId}/edit | AdminBienTheSanPham_Controller | MH-025, MH-026, MH-036 |
| UC-030 | POST /admin/catalog/products/{productId}/variants/{variantId}/delete | AdminBienTheSanPham_Controller | MH-025 |
| UC-031 | GET /admin/orders; GET /admin/orders/{id}; POST /admin/orders/{id}/status | AdminDonHang_Controller | MH-014, MH-015 |
| UC-032 | GET /admin/users; POST /admin/users/{id}/status | AdminNguoiDung_Controller | MH-027 |
| UC-033 | GET /admin/users/{id}; POST /admin/users/{id}/password-reset | AdminBaoMatTaiKhoan_Controller | MH-027, MH-028 |
| UC-034 | GET /admin/vouchers; GET/POST /admin/vouchers/{new,{id}/edit} | AdminPhieuGiamGia_Controller | MH-029, MH-030 |
| UC-035 | POST /admin/vouchers/{id}/delete | AdminPhieuGiamGia_Controller | MH-029 |
| UC-036 | GET /admin/reviews; POST /admin/reviews/{id}/visibility | AdminSauMua_Controller | MH-031 |
| UC-037 | GET /admin/returns; GET /admin/returns/{id}; POST /admin/returns/{id}/status | AdminSauMua_Controller | MH-021, MH-022 |
| UC-038 | GET /admin/dashboard | AdminTongQuan_Controller | MH-032 |
| UC-039 | GET/POST /chat | TuVan_Controller | MH-033 |
| UC-040 | GET /admin/ai; POST /admin/ai/reindex | AdminTuVan_Controller | MH-035 |
| UC-041 | GET/POST /tu-van-da | TuVanDa_Controller | MH-034 |

| FR | UC | Màn hình / API | Service / dữ liệu | TC / mức |
| --- | --- | --- | --- | --- |
| FR-004 | UC-001 | MH-001, MH-002 · GET /products | CuaHang_Service.timSanPham · CuaHang_Repository · MariaDB | TC-001: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-004 | UC-002 | MH-001, MH-003 · GET /products/{slug} | CuaHang_Service.chiTiet · CuaHang_Repository, BienTheSanPham_Repository · MariaDB | TC-002: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-005 | UC-003 | MH-005 · GET/POST /register; POST /register/{verify-otp,resend-otp,cancel} | NguoiDung_Service.dangKyDaXacThuc · Redis, SMTP, NguoiDung_Repository · MariaDB | TC-003: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005, FR-006 | UC-004 | MH-004, MH-036 · GET/POST /login | Spring Security Form Login → LoginSuccess_Handler · NguoiDung_Repository, GioHang_Repository · MariaDB | TC-004: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-005 |  · POST /logout | LogoutFilter · HTTP session | TC-005: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-006 | MH-004 · GET /oauth2/authorization/{provider}; GET /login/oauth2/code/{registrationId} | OAuth2NguoiDung_Service → OAuth2ThaoTac · Provider OAuth, danh_tinh_oauth · MariaDB | TC-006: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-007 | MH-006 · GET/POST /forgot-password | MatKhau_Service.quenMatKhau · Redis, MariaDB, SMTP | TC-007: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-008 | MH-007 · GET/POST /reset-password | MatKhau_Service.datLai · YeuCauDatLaiMatKhau_Repository · MariaDB | TC-008: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-009 | MH-008 · GET /account/security; POST /account/security/password | MatKhau_Service.doi · NguoiDung_Repository, nhat_ky_quan_tri · MariaDB | TC-009: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-010 | MH-008 · POST /account/security/oauth/{provider}; POST /account/security/{oauth/confirm,email/send,email/verify,reauth/password} | OAuth2ThaoTac · danh_tinh_oauth · MariaDB | TC-010: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-011 | MH-008 · POST /account/security/oauth/{provider}/unlink | OAuth2ThaoTac · danh_tinh_oauth · MariaDB | TC-011: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-020 | UC-012 | MH-009 · GET/POST /account | NguoiDung_Service.capNhatHoSo · NguoiDung_Repository · MariaDB | TC-012: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-020 | UC-013 | MH-010, MH-011 · GET /account/addresses; GET/POST /account/addresses/{new,{id}/edit} | DiaChiNguoiDung_Service.luu · DiaChiNguoiDung_Repository · MariaDB | TC-013: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-020 | UC-014 | MH-010 · POST /account/addresses/{id}/delete | DiaChiNguoiDung_Service.xoa · DiaChiNguoiDung_Repository · MariaDB | TC-014: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-006 | UC-015 | MH-003, MH-012, MH-036 · GET /cart; POST /cart/items; POST /cart/items/{variant}/quantity | GioHang_Service.datSoLuongCustomer hoặc datSoLuongKhach · HTTP session hoặc GioHang_Repository · MariaDB | TC-015: NOT RUN cho ca thủ công; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| FR-007, FR-012 | UC-016 | MH-013 · GET /checkout; POST /checkout/quote | PhieuGiamGia_Service.xemTruoc · Checkout repository và voucher · MariaDB | TC-016: NOT RUN cho ca thủ công; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| FR-007, FR-008, FR-012 | UC-017 | MH-013 · POST /checkout | DonHang_Service.datCOD · DonHang_Repository, TonKho_Service, PhieuGiamGia_Service · MariaDB | TC-017: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-007, FR-009, FR-010 | UC-018 | MH-013, MH-016 · POST /checkout; POST /orders/{id}/momo/retry; GET /payment/momo/mock/{id} | DonHang_Service.datMomo → Momo_Facade.batDau · TonKho_Service, ThanhToanMomo_Service · MariaDB; cổng thanh toán | TC-018: NOT RUN cho ca thủ công; P10 có mô phỏng; Sandbox thật BLOCKED [6] |
| FR-009, FR-010 | UC-019 | MH-015, MH-016, MH-017, MH-036 · POST /payment/momo/ipn; POST /admin/orders/{id}/momo/reconcile; GET /payment/momo/return | Momo_Facade.nhanIPN → ThanhToanMomo_Service.nhanIPN · MariaDB và adapter MoMo | TC-019: NOT RUN cho ca thủ công; P10 có mô phỏng; Sandbox thật BLOCKED [6] |
| FR-013 | UC-020 | MH-014, MH-015, MH-036 · GET /orders; GET /orders/{id} | DonHang_Service.chiTietCustomer · DonHang_Repository, QuyenDonHang_Service · MariaDB | TC-020: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-015 | UC-021 | MH-015 · POST /orders/{id}/cancel | DonHang_Service.huyCustomer · DonHang_Repository, TonKho_Service · MariaDB | TC-021: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-016 | UC-022 | MH-003, MH-018 · GET /account/wishlist; POST /account/wishlist/{id}; POST /account/wishlist/{id}/delete | SauMua_Service.themYeuThich hoặc xoaYeuThich · YeuThich_Repository · MariaDB | TC-022: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-016 | UC-023 | MH-003, MH-015, MH-019, MH-036 · GET/POST /orders/items/{id}/review | SauMua_Service.luuDanhGia · MariaDB kiểm đơn; MongoDanhGia_Store ghi nội dung | TC-023: NOT RUN cho ca thủ công; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| FR-016 | UC-024 | MH-019 · GET /orders/items/{id}/review; POST /orders/items/{id}/review/edit | SauMua_Service.luuDanhGia · MariaDB kiểm đơn; MongoDanhGia_Store | TC-024: NOT RUN cho ca thủ công; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| FR-017 | UC-025 | MH-015, MH-020 · GET/POST /orders/{id}/returns/new | SauMua_Service.yeuCau · DoiTra_Repository · MariaDB | TC-025: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-017 | UC-026 | MH-021, MH-022 · GET /account/returns; GET /account/returns/{id} | SauMua_Service.chiTiet · DoiTra_Repository · MariaDB | TC-026: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-002 | UC-027 | MH-023, MH-024 · GET /admin/catalog/{section}; GET/POST /admin/catalog/{section}/{new,{id}/edit} | DanhMucSanPhamThuongHieu_Service.save · DanhMuc_Repository, ThuongHieu_Repository, SanPham_Repository · MariaDB | TC-027: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-002 | UC-028 | MH-023 · POST /admin/catalog/{section}/{id}/delete | DanhMucSanPhamThuongHieu_Service.remove · Repository catalog · MariaDB | TC-028: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-003 | UC-029 | MH-025, MH-026, MH-036 · GET /admin/catalog/products/{productId}/variants; GET/POST đường dẫn new hoặc {variantId}/edit | BienTheSanPham_Service.luu · BienTheSanPham_Repository · MariaDB; thư mục ảnh | TC-029: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-003 | UC-030 | MH-025 · POST /admin/catalog/products/{productId}/variants/{variantId}/delete | BienTheSanPham_Service.ngungHoatDong · BienTheSanPham_Repository · MariaDB | TC-030: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-011 | UC-031 | MH-014, MH-015 · GET /admin/orders; GET /admin/orders/{id}; POST /admin/orders/{id}/status | DonHang_Service.chuyenAdmin · DonHang_Repository và kho/thanh toán · MariaDB | TC-031: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-021 | UC-032 | MH-027 · GET /admin/users; POST /admin/users/{id}/status | NguoiDung_Service.datTrangThai · NguoiDung_Repository · MariaDB | TC-032: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-021 | UC-033 | MH-027, MH-028 · GET /admin/users/{id}; POST /admin/users/{id}/password-reset | MatKhau_Service.adminYeuCau · MariaDB, SMTP | TC-033: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-012 | UC-034 | MH-029, MH-030 · GET /admin/vouchers; GET/POST /admin/vouchers/{new,{id}/edit} | PhieuGiamGia_Service.luuAdmin · PhieuGiamGia_Repository · MariaDB | TC-034: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-012 | UC-035 | MH-029 · POST /admin/vouchers/{id}/delete | PhieuGiamGia_Service.xoaAdmin · PhieuGiamGia_Repository · MariaDB | TC-035: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-016 | UC-036 | MH-031 · GET /admin/reviews; POST /admin/reviews/{id}/visibility | SauMua_Service.datHienThi · MongoDanhGia_Store | TC-036: NOT RUN cho ca thủ công; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| FR-017 | UC-037 | MH-021, MH-022 · GET /admin/returns; GET /admin/returns/{id}; POST /admin/returns/{id}/status | SauMua_Service.chuyenDoiTra · DoiTra_Repository · MariaDB | TC-037: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-014 | UC-038 | MH-032 · GET /admin/dashboard | ThongKe_Service.tongQuan · ThongKe_Repository · MariaDB; MongoDanhGia_Store | TC-038: NOT RUN cho ca thủ công; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| FR-018 | UC-039 | MH-033 · GET/POST /chat | TuVan_Service.hoi · FAQ và catalog · MariaDB; vector store và Ollama tùy cấu hình | TC-039: NOT RUN cho ca thủ công; P10 FAQ và RAG với Ollama mô phỏng [6] |
| FR-018 | UC-040 | MH-035 · GET /admin/ai; POST /admin/ai/reindex | TuVan_Service.napLai · MariaDB và vector store tùy cấu hình | TC-040: NOT RUN cho ca thủ công; P10 FAQ và RAG với Ollama mô phỏng [6] |
| FR-022 | UC-041 | MH-034 · GET/POST /tu-van-da | TuVanDaService.tuVan · BienTheSanPham_Repository · MariaDB; RagProvider.chat qua Ollama | TC-041: NOT RUN cho ca thủ công; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| FR-001 | UC-001, UC-002 | MH-001–003 | Catalog demo | TC-056, P10 |
| FR-019 | — | — | Ý tưởng ngoài MVP | NOT RUN – chưa hiện thực |

| NFR | UC và màn hình | Lớp / kho | Kiểm chứng |
| --- | --- | --- | --- |
| NFR-001 | UC-001 · MH-002 | CuaHang_Repository | TC-055 NOT RUN |
| NFR-002 | UC-003–011, 019–021, 027–038 | Security_Config, QuyenDonHang_Service, MongoDanhGia_Store | P10 TC08/13/19, SEC-01, AUTH-03; TC-050–052 BLOCKED |
| NFR-003 | UC-001–004, 015, 038 | Templates/CSS/JS | P10 TC20, UI-01C/P; TC-054 smoke |
| NFR-004 | UC-001, 004, 015, 039, 041 | Spring MVC, Thymeleaf, MariaDB | TC-054 PASS, Maven build |
| NFR-005 | UC-015–025, 029–031, 034–037 | DonHang_Service, TonKho_Service, MongoDanhGia_Store | TC-042–049 và TC-057 lịch sử |
| NFR-006 | Nhóm MVC/Service/Repository xuyên UC | pom.xml, V1–V7 và source | Maven test/package REPORT-01 PASS |
| NFR-007 | UC-017, 023, 038 | MariaDB, MongoDB, Flyway | JAR mới, restore lịch sử DATA-01; host BLOCKED |

## C. Phân công theo tài liệu dự án

| Vai trò | Phân công theo roadmap [5] |
|---|---|
| A | Catalog, SKU, tồn kho. |
| B | Xác thực, địa chỉ, voucher và dashboard. |
| C | Giỏ, COD, đơn, vận chuyển và MoMo theo điều kiện. |
| D | Giao diện, đánh giá, đổi trả, demo AI và tài liệu. |

[CẦN BỔ SUNG: ánh xạ A–D sang họ tên, MSSV và lớp đã xác nhận, tên giảng viên/khoa/trường và tên đề tài chính thức dùng trên bìa.]

## D. Dữ liệu và hình ảnh

Hồ sơ `docs/data/product-research.csv` ghi nguồn tham khảo catalog. Kịch bản và hướng dẫn seed trong `docs/deployment/06-p10-demo.md` mô tả tái tạo dữ liệu demo. Có URL hoặc manifest nguồn chưa đủ để kết luận có giấy phép phân phối ảnh. Cần xác nhận quyền cho mục đích công bố và sử dụng thương mại. Ảnh báo cáo lấy từ ứng dụng chạy hoặc checkpoint dự án, có ghi provenance tại mục 3.4.
