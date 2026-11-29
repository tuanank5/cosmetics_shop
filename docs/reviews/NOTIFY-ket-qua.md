# 14-NOTIFY · Thông báo khuyến mãi trong website

**IN_PROGRESS.** Candidate trong checkout đợt chung, migration V14. Quyết định 11 về nhóm người nhận đang chờ owner. Gửi thật mặc định tắt qua `NOTIFY_SENDING_ENABLED=false`. Fixture chỉ gửi vào MariaDB loopback với Customer tổng hợp.

- Admin soạn nội dung và xem trước số người nhận, chọn toàn bộ Customer hoạt động hoặc mã Customer cụ thể. Xác nhận từ đúng bản nháp đã xem và phiên Admin còn hiệu lực. Nếu tập ID thay đổi, ứng dụng yêu cầu xem lại.
- Hệ thống khóa draft và chốt tập nhận trong transaction, lưu theo batch và ràng buộc duy nhất theo chiến dịch và Customer. Khi lỗi rollback, cả bản ghi nhận và trạng thái gửi quay về trước thao tác. Retry cùng draft đã gửi trả số đã ghi. Audit giữ actor, thời điểm, correlation và số người nhận.
- Customer vào **Thông báo** từ header, xem hộp thư phân trang, đọc nội dung đã escape, mở đích sản phẩm nội bộ và đánh dấu đã đọc bằng POST/CSRF. Mọi thao tác lấy mã chủ từ phiên. Đánh dấu lặp giữ mốc đọc lần đầu.
- Đích được phép là danh sách và chi tiết sản phẩm. Tính năng chỉ gửi in-app khi Admin xác nhận. Lưu voucher tiếp tục đi qua luồng riêng.

Tái lập từ checkout chung với JDK 21, MariaDB fixture và WebKit. `docs/qa/REFUND/run-fixture.ps1 -Integrated` ghi log của cả hai gói vào `docs/qa/NOTIFY/`. [Kiểm chứng](../qa/NOTIFY/verification.json)

JDK 21 test/package PASS. MariaDB dev/validation và Flyway V14 đạt. WebKit đi qua soạn, xem trước, gửi fixture, hai tab đánh dấu đọc trên mobile tắt JavaScript và mở đích sản phẩm. Bộ database kiểm từ chối CSRF, ẩn nội dung khỏi Customer khác, đổi tập nhận sau preview, gửi đồng thời và rollback/retry. Kết quả REFUND và NOTIFY nằm trong một suite tích hợp. [Log tích hợp](../qa/NOTIFY/integration.txt) · [Log WebKit](../qa/NOTIFY/browser.txt)

Các batch ghi cùng một transaction để giữ tính nguyên tử, nên chưa có số đo tải cho tập người nhận production lớn. Ca gửi thật, CI và owner UAT còn mở.
