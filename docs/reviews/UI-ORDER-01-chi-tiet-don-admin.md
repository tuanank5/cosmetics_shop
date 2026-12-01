# UI-ORDER-01 · Chi tiết đơn hàng Admin

Nhánh `feat/ui-admin-order-detail` được tạo từ `origin/main` tại `bacae81`.

`order/detail.html` dùng hai bảng có tiêu đề hàng và cột cho Tổng quan và Thông tin giao hàng. `admin.css` giới hạn style mới trong trang chi tiết đơn Admin. Hai bảng đặt cạnh nhau trên desktop và xếp một cột ở màn hình hẹp. Mã đơn ở đầu trang dùng nút và thông báo sao chép từ `order-detail.js` hiện có. Trạng thái đơn, thanh toán và vận chuyển dùng `admin-badge`.

`AdminDonHang_Controller`, `DonHang_Service` và `DonHang_Repository` bổ sung dữ liệu đọc riêng cho Admin từ `van_chuyen`. Bảng giao hàng hiển thị trạng thái, ngày gửi và ngày hoàn tất khi có bản ghi tương ứng. Bảng Tổng quan lấy ngày giao từ `don_hang`. Ngày hiển thị theo giờ Việt Nam và ẩn khi thiếu dữ liệu. Schema hiện hành chỉ lưu trạng thái và các mốc thời gian vận chuyển.

Bảng sản phẩm, lịch sử thanh toán, liên kết hoàn tiền, tổng thanh toán và các form xử lý đơn tiếp tục dùng template và điều kiện hiện có. COD, MoMo, refund và chuyển trạng thái dùng quy trình hiện hành.

## Kiểm chứng

- `mvn test` trên JDK 21 có 300 test đạt, 203 bỏ qua theo điều kiện môi trường và 0 lỗi.
- `mvn -DskipTests package` đóng gói thành công.
- MariaDB 12.2.2, profile `dev`, áp dụng đủ Flyway V1–V20. Ba lớp `AdminOrderList_MariaDb_Test`, `DonHangCOD_MariaDb_Test` và `Momo_MariaDb_Test` đạt 24/24 test. Các assertion mới kiểm tra HTML Thymeleaf trong luồng chuyển COD từ đóng gói sang đã giao và trong luồng đối soát MoMo mock.
- Chrome headless kiểm tra 6 đơn mẫu ở 375, 768 và 1440 px. Các ca gồm đang đóng gói, đã giao có bản ghi vận chuyển, đã hủy, MoMo mock chờ thanh toán, đơn cũ đã giao nhưng thiếu ngày giao và COD chờ xác nhận. Bảng xếp một cột ở 375/768 px và hai cột ở 1440 px. Không có tràn trang hay lỗi console. Nút sao chép ghi đúng mã đơn vào clipboard. Các đường dẫn hoàn tiền và điều kiện hiển thị nút chuyển trạng thái, hủy và đối soát được đối chiếu với từng đơn.

Các đơn trình duyệt dùng dữ liệu tổng hợp trên schema MariaDB riêng. MoMo chạy chế độ mô phỏng. Không gửi yêu cầu tới cổng thanh toán thật trong lượt kiểm tra này.

## Bằng chứng

- [Log Maven và MariaDB](../qa/UI-ORDER-01/maven-results.txt)
- [Kết quả Chrome](../qa/UI-ORDER-01/responsive.json) · [Script fixture](../qa/UI-ORDER-01/run-browser.ps1) · [Kiểm tra trình duyệt](../qa/UI-ORDER-01/kiem-tra-responsive.mjs)
- Ảnh đơn đã giao ở [375 px](../ui/screenshots/UI-ORDER-01/da-giao-375.webp), [768 px](../ui/screenshots/UI-ORDER-01/da-giao-768.webp) và [1440 px](../ui/screenshots/UI-ORDER-01/da-giao-1440.webp).
- Ảnh [đơn đang đóng gói](../ui/screenshots/UI-ORDER-01/dang-dong-goi-1440.webp) và [đơn MoMo mock](../ui/screenshots/UI-ORDER-01/momo-mock-1440.webp).
