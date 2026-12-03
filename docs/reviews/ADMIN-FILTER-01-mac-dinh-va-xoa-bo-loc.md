# ADMIN-FILTER-01 — Bộ lọc chat và nút xóa bộ lọc

- Hộp thư chat hỗ trợ chung dùng “Tất cả” làm mặc định trên trang và API. Menu có bốn lựa chọn gồm Tất cả, Mới, Đã trả lời và Đã xử lý.
- Nhật ký quản trị và Duyệt đánh giá hiển thị “Xóa bộ lọc” khi có tiêu chí đang áp dụng. Liên kết về trang gốc, xóa tiêu chí và trở về trang đầu. Nhật ký còn khôi phục thứ tự mới nhất.

## Kiểm chứng

- 11 test chọn lọc đạt. WebKit xác nhận mặc định Tất cả, lọc Mới và xóa bộ lọc trên cả hai danh sách. Kiểm thử chat và nhật ký dùng MariaDB riêng. Trang đánh giá dùng fixture mô phỏng kết quả trong MockMvc và WebKit kiểm tra nút khi MongoDB không khả dụng. [Kết quả](../qa/ADMIN-FILTER-01/integration.txt)
- `mvn -DskipTests package` thành công với Java 21. Image Docker build thành công và container web ở `localhost:8081` đạt trạng thái healthy.
- `mvn test` ghi nhận 635 test, 264 bỏ qua và 1 thất bại do test footer vẫn chờ nhãn địa chỉ cũ trong file đã được chỉnh trước task.
- Log kiểm tra lưu tại `docs/qa/ADMIN-FILTER-01/`.
