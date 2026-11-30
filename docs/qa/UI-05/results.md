# Kiểm chứng UI2–UI6 trên workspace BeautyShop

Ngày 30/11/2026. Khi tiếp quản, cả năm thay đổi đã có trong working tree, cùng hai ảnh WebKit sau cuộn. Năm báo cáo đã tham chiếu tới trang kết quả này nhưng tệp còn thiếu.

| Prompt | Phạm vi | Báo cáo triển khai |
|---|---|---|
| UI2 · UI-03 | Panel lọc và bảng đơn chỉ trên giao diện khách hàng | [Đơn hàng](../../reviews/UI-03-customer-orders.md) |
| UI3 · UI-04 | Hồ sơ, xác minh email và năm đích điều hướng | [Tài khoản](../../reviews/UI-04-account-dashboard.md) |
| UI4 · ADMIN-01 | Tìm kiếm, chọn nhiều, bỏ chọn và nạp lại đối tượng voucher | [Voucher](../../reviews/ADMIN-01-voucher-targets.md) |
| UI5 · ADMIN-02 | Đích đến, nhóm người nhận, xem trước và xác nhận gửi trong ứng dụng | [Thông báo](../../reviews/ADMIN-02-notification-composer.md) |
| UI6 · UI-05 | Header storefront, cuộn hai chiều và điều hướng trang chủ | [Sticky header](../../reviews/UI-05-sticky-header.md) |

## Môi trường và bằng chứng

- Maven 3.9.11, Eclipse Temurin 21.0.13, build offline với cache trong repository. Chạy `verify-maven.ps1` cho hai goal `test` và `-DskipTests package`. Build tách riêng ở `target/ui05-build`. [Script Maven](verify-maven.ps1)
- Kiểm thử tích hợp dùng MariaDB riêng tại loopback, tài khoản và dữ liệu QA. Spring Boot phục vụ trang thật trên cổng ngẫu nhiên. Kiểm thử gửi thông báo chỉ ghi hộp thư của fixture. [Kịch bản trình duyệt](browser.cjs)
- Lệnh tìm kiếm trên header dùng tên lấy từ catalog fixture để có thể mở đúng trang chi tiết trong lần chạy lại.

## Kết quả Maven và MariaDB

| Lệnh hoặc nhóm test | Kết quả |
|---|---|
| `mvn test` | 471 test được liệt kê, 293 đạt, 178 bỏ qua, 0 lỗi. |
| `mvn -DskipTests package` | Đóng gói Spring Boot JAR thành công bằng JDK 21. |
| `mvn -Dtest=PhieuGiamGia_MariaDb_Test,ThongBaoKhuyenMai_MariaDb_Test test` | 11/11 đạt trên fixture, bao gồm phiên trình duyệt. |
| `mvn -Dtest=DonHangCOD_MariaDb_Test#locDonCustomerCungPredicateChoCountVaTrang,XacThuc_MariaDb_Test#hoSoVaDiaChiChiChoPhepChuTaiKhoan test` | 2/2 đạt. Kiểm tra phân trang theo chủ đơn, mã và mốc ngày Việt Nam, validation hồ sơ và quyền cập nhật. |

Các lượt MariaDB được chạy riêng với `P01_MARIADB_TEST=true`. Log cục bộ trong thư mục này gồm `maven-test-isolated.log`, `maven-package-isolated.log`, `integration.log` và `customer-regression.log`. Kết quả WebKit lưu trong [browser.json](browser.json), Chrome headless trong [chrome.json](chrome.json).

Trên cả hai trình duyệt, header giữ vị trí khi cuộn xuống 500 px, xuống 1.500 px rồi lên 500 px ở bốn chiều rộng. Đã kiểm tra mở/đóng menu, tìm kiếm và mở chi tiết sản phẩm, giỏ hàng, wishlist, tạo và đọc lại voucher, xem trước thông báo ở 390 px. Số ngoại lệ JavaScript chưa xử lý ghi nhận là 0. Chrome còn kiểm tra chuyển chương carousel và giữ header khi phóng to visual viewport lên 150%. Kiểm tra zoom này dùng mô phỏng pinch-zoom qua DevTools. UAT trên thiết bị vật lý và đánh giá WCAG toàn trang chưa thực hiện.
