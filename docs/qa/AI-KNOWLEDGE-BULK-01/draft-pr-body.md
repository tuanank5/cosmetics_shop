Admin trước đây phải duyệt từng trường riêng lẻ tại `/admin/ai/knowledge`. Thay đổi này nhóm kiến thức theo sản phẩm, thêm lọc/phân trang, chọn tối đa 50 trường trên trang, đối chiếu nguồn riêng từng trường và trang xác nhận duyệt/từ chối cả lô.

Server kiểm tra snapshot và bằng chứng cũ, giữ ROLE_ADMIN/CSRF, audit cùng giao dịch, rollback toàn bộ khi lỗi và queue mỗi sản phẩm đúng một lần trong giao dịch. CSV chỉ tạo DRAFT; chặn thiếu nguồn, nội dung chưa kiểm chứng và các bản nháp xung đột. Giữ V27 và worker embedding hiện hành. Trang job có lọc FAILED.

Validation trên Java 21/MariaDB QA riêng:

- Maven test: 589 ca được phát hiện, 368 thực thi thành công, 221 bỏ qua theo điều kiện; 0 failure/error. Gồm 40 ca mới (18 MariaDB/MockMvc).
- Hai regression nhập kiến thức/worker và tư vấn cũ: 2/2 thành công, provider mô phỏng.
- Bản package và đường dẫn bằng chứng: xem `verification.json` và `package-tests.txt` cùng thư mục.

Không ghi demo, không deploy/restart ứng dụng hoặc gọi OpenAI thật. Chưa kiểm QA trực quan trên trình duyệt và chưa chạy lại native vector. Báo cáo đầy đủ file, hướng dẫn sử dụng và giới hạn: `docs/reviews/AI-KNOWLEDGE-BULK-01-duyet-kien-thuc-hang-loat.md`.
