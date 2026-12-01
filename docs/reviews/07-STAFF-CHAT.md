# 07-STAFF-CHAT — Hỗ trợ đổi hàng

Nhánh `feat/staff-realtime-chat` có baseline 01 `4c07a8bb` và 06 `4e6d92b`. V23 thêm ba bảng phòng, tin và mốc đọc. V21 dành cho RETURN và V22 dành cho chỉ mục vector tùy chọn.

- Customer mở cuộc từ hồ sơ đổi hàng của mình. Admin mở inbox từ menu hoặc hồ sơ. Danh sách hiển thị tình trạng, mốc chưa đọc và tìm theo mã hồ sơ.
- WebSocket STOMP gửi thông báo cập nhật sau commit. Handshake dùng phiên Spring Security và Origin cho phép. Mỗi SUBSCRIBE truy vấn lại tài khoản và hồ sơ. Cấm STOMP SEND từ trình duyệt. Tin được gửi qua HTTP POST có CSRF, kiểm quyền, khóa phiên bản tài khoản, kiểm độ dài và giới hạn 15 tin/phút. Unique request ID chống ghi trùng khi retry. Chỉ gửi nội dung qua HTTP kiểm quyền từng lần.
- Lịch sử dùng cursor và mốc đọc riêng từng người. HTTPS GET đồng bộ khi reconnect hoặc broker lỗi. Nội dung dạng text thuần. Ảnh và video tiếp tục được đọc qua hồ sơ đổi hàng.
- Mặc định `SUPPORT_ALLOWED_ORIGINS=http://localhost:8080`. Đặt đúng origin khi đổi cổng hoặc triển khai HTTPS. UAT local mở hồ sơ đổi hàng trong hai profile browser, đăng nhập Customer chủ hồ sơ và Admin, rồi gửi qua lại.

Maven PASS 301, FAIL 0, ERROR 0, SKIPPED 206. Package và diff check PASS. Chrome trên MariaDB 12.2 riêng PASS nhận thông báo STOMP, trả lời hai chiều, text HTML hiển thị nguyên văn, reload, reconnect, gửi đồng thời một request ID, từ chối GET/SUBSCRIBE ngoài chủ, Guest và thiếu CSRF. Redis và MongoDB được cấu hình không truy cập trong fixture Browser. Chưa kiểm ngắt MariaDB trong lúc gửi, zoom 200%, phân trang đầy đủ trên lịch sử dài và tải production.

Bằng chứng tại `docs/qa/07-STAFF-CHAT/` và `docs/ui/screenshots/07-STAFF-CHAT/`.
