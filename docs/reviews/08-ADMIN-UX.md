# 08-ADMIN-UX — Quản trị và xác thực

Nhánh `feat/admin-ux-auth-cleanup` từ REFUND `ce041775` để kiểm giao diện có sổ hoàn và đổi trả mới. Không có migration.

- Bỏ liên kết Sao lưu dữ liệu khỏi menu. HTTP trực tiếp của Admin trả 200 và Customer nhận 403 trên fixture.
- Thêm khoảng cách, vùng bấm và xuống dòng cho thao tác đổi trả. Giữ quy trình theo từng loại hồ sơ.
- Ghi chẩn đoán lỗi callback OAuth qua allowlist mã lỗi, tên lớp và dấu hiệu thao tác tài khoản. Hợp đồng Google reauthentication, state/nonce và xác nhận trước liên kết giữ theo baseline.
- Baseline đã có bảng voucher, tài khoản, đơn, giao hàng và lịch sử thanh toán. V18–V20 dùng lại. Nhánh REFUND cung cấp sổ hoàn tiền. Liên kết đơn mua trên trang review đã có đối chiếu SQL trong BUG-REVIEW-01.
- Admin yêu cầu gửi link reset cho Customer đủ điều kiện qua luồng sẵn có. Test dùng mock email/Redis để kiểm token, link, CSRF và phiên. Bài test này độc lập với SMTP thực.

Maven PASS 300, FAIL 0, ERROR 0, SKIPPED 207. Suite MariaDB 11.4 riêng PASS 28, FAIL/ERROR 0, SKIPPED 11. Package và diff check PASS. Chrome/HTTP Admin PASS ở 320/390/768/1440 cho trang đổi hàng, và HTTP 200 với tài khoản, đơn, voucher, sao lưu. Buyer's backup 403. OAuth Google live là `BLOCKED_EXTERNAL`. Mailpit đầu cuối và zoom 200% SKIPPED tại phase 08.

Bằng chứng `docs/qa/08-ADMIN-UX/` và `docs/ui/screenshots/08-ADMIN-UX/`.
