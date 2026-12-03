# MERGE-UI-01 — Hợp nhất các thay đổi giao diện vào main

Hợp nhất bảy commit giao diện sau `633dbeb` với `main` tại `58aa161`. Nhánh `main` đã chứa phần hiển thị giờ Việt Nam từ PR #49.

Xử lý xung đột tại trang Hỗ trợ đổi hàng bằng cách áp dụng khoảng cách mới lên bố cục của `main`. Giữ tìm theo tên hoặc mã hồ sơ, lọc trạng thái, nội dung xem trước, liên kết quay lại trên điện thoại và gửi tin bất đồng bộ. Tách các quy tắc CSS của danh sách đổi hàng và chat chung để mỗi mục chỉ có một viền. Kiểm tra WebKit theo bộ lọc và bố cục thực tế sau hợp nhất.

## Kiểm chứng

- `mvn test` đạt 381 test, 265 bỏ qua theo cấu hình mặc định và không có lỗi. `mvn -DskipTests package` thành công với Java 21.
- Sáu test chọn lọc đạt trên MariaDB dành riêng cho kiểm thử. WebKit kiểm tra bố cục hai hộp thư ở 390 px và 1440 px, bộ lọc chat, điều hướng quản trị và nút xóa bộ lọc. [Kết quả](../qa/MERGE-UI-01/integration.txt)
- Log cục bộ tại `docs/qa/MERGE-UI-01/`.
