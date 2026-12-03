# ADMIN-NAV-01 — Icon menu quản trị

Thêm icon cho Phân tích truy cập, Nhật ký quản trị, Chat hỗ trợ chung, Hỗ trợ đổi hàng và Thông báo khuyến mãi. Thanh bên trên máy tính và menu thu gọn trên điện thoại dùng chung mẫu điều hướng. Icon dùng cùng kích thước 20 px và màu chữ của liên kết, kể cả khi mục đang được chọn.

## Kiểm chứng

- WebKit xác nhận đủ icon 20 px ở cả 15 mục và kiểm tra trạng thái mục hiện tại trên máy tính 1440 px và điện thoại 390 px. Phiên Admin dùng MariaDB riêng. [Kết quả](../qa/ADMIN-NAV-01/integration.txt) · [Kịch bản](../qa/ACCOUNT/browser.cjs)
- Image Docker build thành công. Container web trên `localhost:8081` đạt trạng thái healthy sau khi cập nhật.
- `mvn -DskipTests package` thành công với Java 21. `mvn test` ghi nhận 634 test, 263 bỏ qua và 1 thất bại do test `GiaoDienPagesTest.footerKhachGanNhanDiaChiDemoVaChiTaoIframeKhiTuongTac` chờ nhãn địa chỉ cũ trong footer đã có chỉnh sửa trước task.
- Log cục bộ lưu tại `docs/qa/ADMIN-NAV-01/`.
