Admin có thể lọc kiến thức theo SKU/sản phẩm/trạng thái/loại trường, chọn các bản nháp trên trang và duyệt hoặc từ chối cả lô sau bước xác nhận. Mỗi trường được duyệt phải có xác nhận đối chiếu nguồn riêng; CSV chỉ tạo DRAFT.

Server kiểm snapshot, bằng chứng APPROVED cũ, ROLE_ADMIN và CSRF; audit cùng transaction, rollback cả lô và queue mỗi sản phẩm một lần/giao dịch. Giữ Flyway V27, worker embedding và dữ liệu demo. BULK-02 bổ sung test hai Admin khác nhau với session/token riêng và audit đúng actor; không viết lại phần triển khai BULK-01.

Validation Java 21, MariaDB QA:

- Full: 590 ca, 369 PASS, 0 FAIL/ERROR, 221 SKIPPED; đủ inventory tên và lý do.
- Regression kiến thức/worker và tư vấn: 2/2 PASS, provider mô phỏng/vector JSON.
- Package thành công. Sau khi tích hợp main, xem thêm các log `post-merge-*` nếu được tạo bởi script release.

Browser QA 1440px/390px còn NOT RUN vì runtime không cung cấp browser, kể cả sau khi thử kết nối lại. Chưa kiểm provider thật/native vector. Không deploy hoặc duyệt 210 DRAFT thật trên demo. Chi tiết: `docs/reviews/AI-KNOWLEDGE-BULK-02-qa-git-pr.md`; bằng chứng: `docs/qa/AI-KNOWLEDGE-BULK-02/verification.json`.
