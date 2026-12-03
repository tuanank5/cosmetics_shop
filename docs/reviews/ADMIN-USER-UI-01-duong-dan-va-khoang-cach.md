# ADMIN-USER-UI-01 — Đường dẫn quản trị và khoảng cách biểu mẫu

- Trang chi tiết tài khoản hiển thị `Quản lý tài khoản › Chi tiết tài khoản`. Mục đầu đưa về danh sách với bộ lọc, số trang và dòng tài khoản nguồn.
- Trang chi tiết nhật ký hiển thị `Nhật ký quản trị › Sự kiện #…`. Mục đầu đưa về danh sách với bộ lọc, số trang và dòng sự kiện nguồn.
- Biểu mẫu khóa và mở khóa trên danh sách tài khoản giãn 12 px sau tiêu đề thao tác, 8 px giữa nhãn lý do và ô chọn, 12 px trước nút xác nhận.

## Kiểm chứng

- `mvn -DskipTests package` thành công với Java 21. Container web đã rebuild và đạt trạng thái healthy trên `localhost:8081`.
- Bốn test chọn lọc đạt. WebKit dùng phiên Admin và MariaDB riêng để bấm hai liên kết quay lại, đối chiếu bộ lọc, số trang và dòng nguồn, đo khoảng cách biểu mẫu mở khóa ở 390 px và 1440 px, rồi xác nhận mở khóa tài khoản mẫu. [Kết quả](../qa/ADMIN-USER-UI-01/integration.txt)
- `mvn test` ghi nhận 634 test, 263 bỏ qua và 1 thất bại. Test `GiaoDienPagesTest.footerKhachGanNhanDiaChiDemoVaChiTaoIframeKhiTuongTac` vẫn chờ nhãn địa chỉ cũ trong file footer đã có thay đổi trước task.
- Log cục bộ lưu tại `docs/qa/ADMIN-USER-UI-01/`.
