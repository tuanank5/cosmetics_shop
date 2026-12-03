# SUPPORT-UI-01 — Bộ lọc và bố cục hỗ trợ quản trị

- Hộp thư chat hỗ trợ chung có bộ lọc “Tất cả”, gồm Mới, Đã trả lời và Đã xử lý. “Đang mở” vẫn là mặc định, gồm Mới và Đã trả lời. “Mới” là trạng thái của cuộc vừa tạo, vừa mở lại hoặc có tin khách gửi sau lần phản hồi của Admin.
- Bộ lọc áp dụng khi tải trang, chuyển cuộc chat và cập nhật hộp thư qua API. Phân trang sử dụng thứ tự hiện có.
- Hai trang hỗ trợ dùng khoảng cách nhất quán giữa tiêu đề, bộ lọc, danh sách, khung nội dung và khu vực soạn tin. Trên màn hình hẹp, hộp thư và nội dung xếp dọc.

## Kiểm chứng

- Sáu test chọn lọc đạt trên MariaDB riêng. Test HTTP kiểm tra các trạng thái được trả về từ trang và API. WebKit kiểm tra khoảng cách ở 1440 px và 390 px trên cả hai hộp thư, gửi bộ lọc “Tất cả” và giữ bộ lọc khi mở cuộc chat. [Kết quả](../qa/SUPPORT-UI-01/integration.txt) · [Kịch bản WebKit](../qa/ACCOUNT/browser.cjs)
- `mvn -DskipTests package` thành công với Java 21. Image Docker build thành công và container web trên `localhost:8081` đạt trạng thái healthy.
- `mvn test` ghi nhận 635 test, 264 bỏ qua và 1 thất bại. Test `GiaoDienPagesTest.footerKhachGanNhanDiaChiDemoVaChiTaoIframeKhiTuongTac` vẫn chờ nhãn địa chỉ cũ trong footer đã có chỉnh sửa trước task.
- Log cục bộ lưu tại `docs/qa/SUPPORT-UI-01/`.
