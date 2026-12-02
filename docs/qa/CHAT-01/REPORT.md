# CHAT-01 · Chat hỗ trợ chung

Nhánh `feat/chat01-live-support` dựa trên `origin/main` tại `447c74a`, đã chứa DATA-AI-01 `728810b`. Hợp đồng nhánh được cung cấp trong hội thoại.

## Audit và phạm vi

- V23 dùng mã hồ sơ đổi hàng làm khóa phòng. Tất cả Admin đang hiệu lực có thể xem cùng phòng. Bảng `doc_tin_ho_tro` khóa theo hồ sơ và người đọc. CHAT-01 giữ các route, bảng và kênh STOMP của luồng này.
- Customer mở chat chung từ popup **Liên hệ** hoặc footer. Mỗi Customer có một phòng và có thể mở lại sau khi Admin đánh dấu đã xử lý. Hộp thư Admin có lọc trạng thái và phân trang. Mọi Admin đang hiệu lực có thể trả lời.
- V29 tạo bốn bảng InnoDB cho phòng, tin nhắn, mốc đọc và lịch sử trạng thái. ID phòng là UUID. Phiên bản V28 đã có trên nhánh voucher. Script Docker CI lấy số migration và phiên bản mới nhất từ các migration hiện có để hỗ trợ thứ tự hợp nhất.
- Room lock giữ thứ tự khi nhiều người gửi cùng lúc. Các POST kiểm tra phiên, quyền phòng và CSRF. Mỗi người gửi có giới hạn 15 tin/phút. `requestId` khớp với người gửi, phòng và nội dung để xác nhận khi gửi lại.
- STOMP dùng lại broker với endpoint riêng, xác thực phiên HTTP, origin và CSRF khi kết nối, kiểm tra quyền từng kênh, chặn client `SEND`. Payload WebSocket chỉ là tín hiệu cập nhật. HTTP trả nội dung đã lưu có cursor `before`/`after`. Khi mất kết nối, giao diện tiếp tục đồng bộ qua HTTP và thử nối lại.
- Khách thấy nhãn **Admin**. JSON khách chỉ chứa ID tin, cờ vai trò, nội dung và thời gian. Hộp thư chung chỉ có mã phòng, trạng thái và số chưa đọc. Admin xem mã người gửi và chuyển trạng thái trong nhật ký nội bộ. Nội dung được gắn vào DOM bằng `textContent`.
- **BLOCKED · Guest chat.** Guest cần đăng nhập. Không tạo phòng qua phiên Guest. Chat chung dùng MariaDB và tách khỏi AI RAG và hồ sơ đổi trả.

## Môi trường

Java 21, MariaDB 12.2 và MongoDB 6.0 trên loopback. Dùng instance và schema fixture riêng. Thông tin đăng nhập fixture được tạo khi chạy và truyền qua biến môi trường. Schema demo và stash `AGENTS.md` được giữ nguyên.

## Kết quả

- **PASS** `mvn -B test` báo 554 ca, 0 failure, 0 error và 225 skipped theo điều kiện của suite mặc định. `mvn -B -DskipTests package` qua. [Bằng chứng Maven](maven-results.txt)
- **PASS** Suite tập trung báo 49 ca, 0 failure, 0 error và 13 skipped theo điều kiện của fixture lịch sử AI. Cả 5 ca mới đều qua. Hồi quy auth, catalog, COD và review MongoDB qua. [Bằng chứng Maven](maven-results.txt)
- **PASS** Hai ca hồi quy riêng của lịch sử AI với `AI_HISTORY_IT=true`. Kiểm tra quyền sở hữu, CSRF và ranh giới dữ liệu đầu ra trên fixture MariaDB/MongoDB. [Bằng chứng Maven](maven-results.txt)
- **PASS** Chrome 1440 px và 390 px với 2 Customer, 2 Admin và 1 Guest trong các phiên cô lập. Kiểm tra gửi đồng thời và liên tiếp, mốc đọc từng Admin, đóng/mở lại, lọc hộp thư, audit, chống XSS, reconnect và truy xuất tin bị lỡ. Hai route V23 vẫn đọc và gửi/nhận tin theo hồ sơ riêng. [Kết quả Chrome](browser-results.json) · [Script smoke](browser-smoke.cjs) · [Admin 1440 px](../../ui/screenshots/CHAT-01/room-1440.png) · [Customer 390 px](../../ui/screenshots/CHAT-01/room-390.png)
- **PASS** HTTP từ chối Guest, Customer truy cập inbox hoặc phòng khác, CSRF thiếu hoặc sai, tin quá dài, request trùng với nội dung khác và gửi quá hạn mức. Chrome kiểm chứng STOMP từ chối origin khác, CSRF thiếu hoặc thuộc phiên khác, đăng ký phòng chéo, đăng ký inbox từ Customer và `SEND` trực tiếp.
- **PASS** Flyway chạy 26 migration tới V29 trên schema trắng. Các script SQL hiện có được giữ nguyên. Kiểm tra cú pháp Bash của script Docker qua.
- **SKIPPED** Docker Compose trên máy này vì Docker Engine chưa chạy. Kết quả Flyway và ứng dụng trong báo cáo lấy từ MariaDB/MongoDB fixture chạy trực tiếp.

Script Chrome nhận URL loopback và dùng `CHAT01_USERS` với bốn mục `customerA`, `customerB`, `adminA`, `adminB` có trường `username` và `password`. `CHAT01_LEGACY_ID` trỏ tới một hồ sơ đổi hàng fixture của Customer A. Có thể đặt `CHAT01_PLAYWRIGHT` để trỏ tới Playwright Core.
