# REGISTER-TOGGLE-01 — Đồng bộ hai nút mắt khi đăng ký

Form `/register` giữ nút mắt ở cả hai ô mật khẩu. Bấm một nút sẽ đổi kiểu hiển thị của cả hai ô và trạng thái của hai icon. Giá trị nhập và con trỏ được giữ khi đổi trạng thái. Chỉ form đăng ký có thuộc tính nhóm, nên các form khác tiếp tục điều khiển từng ô riêng.

## Kiểm chứng

- WebKit ở 390 px và 1440 px xác nhận giữ hai nút, bật từ nút thứ nhất, tắt từ nút thứ hai, giữ giá trị nhập và hiện/ẩn riêng trên `/login`. Container web đã build lại và đạt trạng thái healthy. [Kịch bản](../qa/REGISTER-CONFIRM-01/browser.cjs)
- Test đăng nhập Customer, Admin và đăng xuất đạt trên MariaDB riêng. `mvn -DskipTests package` thành công. [Kết quả tích hợp](../qa/REGISTER-TOGGLE-01/integration.txt)
- Lượt `mvn test` đầu dừng khi fixture SMTP local chờ phản hồi. Lượt chạy lại đạt 382 test, 265 bỏ qua theo cấu hình mặc định và 0 lỗi. Cả năm ca SMTP đều đạt ở lượt này.
- Log cục bộ tại `docs/qa/REGISTER-TOGGLE-01/`.
