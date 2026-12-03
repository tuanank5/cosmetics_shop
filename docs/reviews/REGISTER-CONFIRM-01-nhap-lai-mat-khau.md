# REGISTER-CONFIRM-01 — Nhập lại mật khẩu đăng ký

Trang `/register` có trường bắt buộc “Nhập lại mật khẩu” và nút hiện mật khẩu. Server kiểm tra hai giá trị trước khi băm mật khẩu và gửi OTP. Nếu bỏ trống hoặc nhập sai, biểu mẫu hiển thị lỗi tại trường tương ứng và để trống cả hai ô mật khẩu. Form POST đăng ký dùng trường `xacNhanMatKhau`.

## Kiểm chứng

- `mvn test` có 382 test đạt, 265 bỏ qua theo cấu hình mặc định và 0 lỗi. `mvn -DskipTests package` thành công.
- WebKit trên `localhost:8081` xác minh ô bắt buộc, báo lỗi khi nhập khác và xóa nội dung cả hai ô sau lỗi ở 390 px và 1440 px. Container build lại và đạt trạng thái healthy. [Kịch bản](../qa/REGISTER-CONFIRM-01/browser.cjs)
- Test trên MariaDB riêng xác minh đăng ký với hai mật khẩu khớp, hoàn tất bằng OTP mô phỏng, lưu mật khẩu BCrypt và báo trùng email. [Kết quả](../qa/REGISTER-CONFIRM-01/integration.txt)
- Log cục bộ lưu tại `docs/qa/REGISTER-CONFIRM-01/`.
