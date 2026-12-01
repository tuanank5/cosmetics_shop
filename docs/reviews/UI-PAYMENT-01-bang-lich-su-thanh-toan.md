# UI-PAYMENT-01 · Bảng lịch sử thanh toán

Nhánh `feat/ui-payment-history-table` được tạo từ `origin/main` tại `9cc1287`.

`fragments/lich-su-thanh-toan.html` chuyển sang bảng HTML với tiêu đề cột và tiêu đề hàng. `order/detail.html` và `order/customer-detail.html` đặt bảng dùng chung phía trên bố cục hai cột để có đủ chỗ trên desktop. Cột số tiền dùng formatter VNĐ hiện có, căn phải và dùng chữ số cùng độ rộng. Giờ hiển thị theo UTC+7.

Nhãn trạng thái lấy từ DTO hiện hành. Năm trạng thái được yêu cầu có các màu khác nhau ở cả giao diện sáng của Admin và giao diện tối của Customer. `admin.css` và `reference-pages.css` giữ bảng trong vùng cuộn có thể nhận focus và có hướng dẫn khi hẹp.

Chi tiết gateway dùng `<details>` mặc định thu gọn và chỉ render cho Admin. Customer nhìn thấy mã thanh toán công khai. Với bản ghi cũ thiếu mã công khai, Admin vẫn có thể thấy mã lần nội bộ và Customer thấy dấu `—`. Đường dẫn yêu cầu hoàn tiền giữ theo vai trò, kể cả khi lịch sử rỗng. Luồng tính tiền, trạng thái thanh toán và quyền backend dùng hợp đồng hiện hành.

## Kiểm chứng

- `mvn test` trên JDK 21 có 300 test đạt, 203 bỏ qua theo điều kiện môi trường và 0 lỗi.
- `mvn -DskipTests package` đóng gói thành công.
- `DonHangCOD_MariaDb_Test` có 12 test đạt trên profile `dev` với MariaDB 12.2.2. Flyway áp dụng đủ V1–V20 trên schema riêng. MockMvc chạy render Thymeleaf cho cả Admin lẫn Customer và kiểm tra trạng thái rỗng, mã thanh toán, VNĐ, ngày giờ, quyền xem tham chiếu cổng và đường dẫn hoàn tiền. Suite cũng chạy hồi quy checkout COD hiện hành.
- Chrome headless kiểm tra Admin và Customer ở 375, 768 và 1440 px. Hai trang cuộn trong vùng bảng ở 375 và 768 px, vừa đủ cột ở 1440 px và không tràn viewport. Năm huy hiệu có màu khác nhau ở cả hai giao diện. Admin mở chi tiết bằng chạm ở 375 px hoặc click ở 768 và 1440 px. Customer khác nhận HTTP 404. Cả hai trang có trạng thái rỗng và phiên chạy ghi nhận 0 lỗi console.

Dữ liệu trình duyệt là các bản ghi fixture, gồm các lần MoMo mô phỏng và COD. Lượt này xác minh giao diện đọc lịch sử trên ứng dụng dev và MariaDB thật. MoMo Sandbox và thực chi hoàn tiền nằm ngoài lượt kiểm tra giao diện.

## Bằng chứng

- [Log Maven và MariaDB](../qa/UI-PAYMENT-01/maven-results.txt)
- [Kết quả Chrome](../qa/UI-PAYMENT-01/responsive.json) · [Script chạy fixture](../qa/UI-PAYMENT-01/run-browser.ps1) · [Kiểm tra trình duyệt](../qa/UI-PAYMENT-01/kiem-tra-responsive.mjs)
- [Admin 1440 px](../ui/screenshots/UI-PAYMENT-01/admin-1440.webp) · [Admin 768 px](../ui/screenshots/UI-PAYMENT-01/admin-768.webp) · [Admin 375 px](../ui/screenshots/UI-PAYMENT-01/admin-375.webp) · [Chi tiết mở tại 375 px](../ui/screenshots/UI-PAYMENT-01/admin-375-chi-tiet.webp) · [Customer 375 px](../ui/screenshots/UI-PAYMENT-01/buyer-375.webp)
