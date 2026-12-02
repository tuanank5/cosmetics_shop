# OPENAI-06 — Tư vấn mua sắm theo bằng chứng

Đã kiểm chứng trên MariaDB 12.2 với catalog QA gồm 31 sản phẩm, 32 SKU lấy từ nguồn DATA-AI-01. Luồng CSV qua HTTP được kiểm tra đến bước lưu nháp; fixture duyệt từng trường qua service Admin. Giao dịch fixture được rollback. Demo chưa có trường tri thức nào được quản trị viên duyệt ở thời điểm đối soát. Nguồn chờ duyệt có trong [CSV DATA-AI-01](../DATA-AI-02/data-ai-01-review.csv).

```mermaid
flowchart TD
  Q[Câu hỏi tại /chat] --> S[Kiểm tra nội dung, phiên và ngữ cảnh]
  S --> I[Nhận diện nhu cầu, SKU, vùng dùng và ngân sách]
  I --> C[Catalog công khai, giá và tồn MariaDB]
  I --> K[Trường kiến thức đã duyệt và FAQ]
  C --> R[Ứng viên hợp lệ theo tiêu chí]
  K --> R
  V[Tìm vector JSON hoặc native và kiểm tra content hash] --> R
  R --> T[OpenAI yêu cầu công cụ chỉ đọc]
  T --> J[Backend xác thực tham số và truy vấn]
  J --> O[Responses API với JSON Schema strict]
  O --> F[Đọc lại sản phẩm và dựng thẻ tại server]
  R --> F
  K --> F
```

## Phạm vi chức năng

- SQL dùng điều kiện công khai cho SKU, sản phẩm, danh mục, hãng và các bộ lọc thương mại có tham số. Bộ chọn kết hợp SKU/tên chính xác, từ đồng nghĩa tiếng Việt, loại da đã duyệt, mục đích, ngân sách và rerank vector. Giá/tồn được đọc khi trả lời. Tối đa ba thẻ có giá, tồn khả dụng, ảnh, URL và thao tác giỏ hàng do server xác định.
- Truy vấn thành phần, kết cấu, vùng sử dụng và so sánh tra các trường đã duyệt. Thiếu bằng chứng sẽ được nêu rõ. Không dùng tương đồng ngữ nghĩa làm căn cứ khẳng định công dụng. Hai SKU cùng sản phẩm vẫn có hai thẻ khác nhau khi khách yêu cầu so sánh cụ thể.
- SDK OpenAI Java 4.115.0 dùng Responses API. Sáu công cụ là searchProducts, getProductDetails, getPriceAndStock, searchVerifiedKnowledge, compareProducts và getStorePolicies. Backend giới hạn tool call, số SKU, kiểm tra SKU thuộc tập ứng viên và nguồn trả về. JSON Schema strict bao gồm câu trả lời, intent, lựa chọn, lý do, nguồn, điều kiện còn thiếu và câu hỏi tiếp theo. Chỉ kết quả đã kiểm tra được dùng để chọn sản phẩm. Server dựng câu trả lời và nguồn hiển thị. Các truy vấn bằng chứng trực tiếp đi theo nhánh đọc dữ liệu. FAQ và Ollama giữ nhánh điều phối sẵn có.
- State hội thoại chỉ lưu loại da và tối đa ba SKU trong HTTP session, theo tài khoản và cuộc trò chuyện. Tối đa sáu lượt trong 15 phút. POST /chat/reset có CSRF. Luồng lưu lịch sử tùy chọn vẫn kiểm tra quyền sở hữu. Form đang chờ phản hồi và linh vật giữ các thành phần giao diện hiện hành.
- Admin xem request, lỗi và token trong /admin/ai. Khi cấu hình đơn giá embedding USD cho một triệu token bằng `app.ai.openai.embedding-usd-per-million`, hệ thống tính chi phí embedding theo lượng token provider báo. Lượt QA dùng dữ liệu mô phỏng; không có số chi phí OpenAI thực để báo cáo.

## Kiểm thử

| Nhóm theo đề bài | Bằng chứng |
|---|---|
| 1–3, 10–11 | Service Admin thêm sản phẩm/SKU. Test scheduler riêng chỉ chờ job READY và hỏi chatbot theo SKU, tên, hãng, danh mục; không gọi worker trực tiếp hoặc re-index. [JSON](scheduler-false.txt), [native](scheduler-true.txt). |
| 4–9, 12 | Fixture kiểm tra DRAFT bị loại, trường duyệt thêm một chunk, hash/model/dimensions, sửa thương mại không tăng phiên bản. Cập nhật riêng demo-002 giữ nguyên các kết quả và hash của demo-001, demo-006, demo-026, FAQ. [JSON](../DATA-AI-02/regression-false.txt), [native](../DATA-AI-02/regression-true.txt). |
| 13–15 | Worker nhận timeout, HTTP 429 mô phỏng, thu hồi lease quá hạn trên DB và loại kết quả của phiên bản cũ. Chưa chạy thử kill/restart cả JVM. |
| 16–26 | Kiểm tra BOM, dấu phẩy có quote, tiếng Việt, SKU trùng/lạ, sai hãng, thiếu nguồn, nhiều biến thể xung đột, preview chỉ đọc, lưu nháp lặp và nội dung nhập không hợp lệ. MockMvc kiểm tra upload → preview → save draft. [Kết quả fixture CSV và tư vấn](final.txt). |
| 27–29 | DEMO-006 cho da dầu và làm sạch, DEMO-002 cho da dầu và dưỡng ẩm, DEMO-003 có trường tình trạng da duyệt riêng. Kiểm tra câu hỏi mụn không sinh khẳng định điều trị. |
| 30–35 | So sánh DEMO-026/026-B có giá và ảnh riêng, nguồn Vanicream. Kiểm tra thành phần DEMO-006, trường thiếu của DEMO-030/031, slug không có ứng viên. Demo aaaa được kiểm tra trực tiếp với trạng thái INACTIVE và 0 chunk. |
| 36–37 | Kiểm tra kế thừa loại da sau câu “Tôi da dầu”, lọc ngân sách, tham chiếu SKU của lượt trước và thẻ SKU hết hàng. Khi thiếu bằng chứng so sánh kết cấu, trả lời giới hạn đó. |
| 38–41 | SDK thật gọi HTTP loopback mô phỏng: sáu function tool, function_call_output, strict schema, store=false, từ chối tool/SKU sai và JSON lỗi. Kiểm tra timeout, key thiếu, session khác tài khoản/cuộc, FAQ và Ollama mô phỏng. [Tương thích FAQ/Ollama](provider-compatibility.txt). |
| 42 | Chưa chạy live API có ngân sách kiểm thử. Các kết quả HTTP loopback là mock. 31 job READY quan sát ở demo không phải bằng chứng live cho sáu công cụ hoặc chất lượng câu trả lời. |

[Toàn bộ suite Java 21](final.txt) · [Maven package](package.txt) · [Snapshot bảo toàn](preservation.json). Các bản build giai đoạn B nằm trong target/qa-openai06 để tách khỏi thư mục lớp đang được ứng dụng local sử dụng. Không khởi động lại ứng dụng đang phục vụ người dùng nhằm triển khai bản B.

## Đối soát và giới hạn

Giai đoạn B không thêm migration. So với snapshot DATA-AI-01, 140 checksum ảnh, toàn bộ URL ảnh, ID, SKU, slug, giá, khóa liên kết và bốn trường nội dung sản phẩm khớp. Tồn DEMO-031 có thay đổi trong khi demo có giao dịch đồng thời. Quyết định của chủ dự án về dùng fixture cho kiểm chứng trước khi chuyển giai đoạn được ghi trong [báo cáo DATA-AI-02](../DATA-AI-02/REPORT.md).

Nguồn cho kiến thức chuyên sâu cần quản trị viên duyệt từng trường. Hệ thống không tự phê duyệt CSV theo cờ verified. Câu trả lời so sánh mức độ như “nhẹ nhất” cần bằng chứng so sánh trực tiếp. Nhánh OpenAI bền vững đã thử với JSON/native; Ollama được kiểm tra trên HTTP mô phỏng theo chế độ bộ nhớ hiện hành. Hai ca WebKit phụ thuộc môi trường trình duyệt trong suite tương thích chưa chạy.

Lần chạy suite cuối ghi nhận 549 test, 329 chạy, 220 skipped, 0 lỗi, 0 thất bại. Đóng gói JAR thành công. Kiểm tra HTTP bổ sung xác nhận hai tài khoản dùng cùng session thử nghiệm không chia sẻ loại da; phiên mới và thao tác reset xóa ảnh hưởng của lượt trước. Lần đọc cuối trên demo có 31 product chunk và 4 FAQ chunk của text-embedding-3-small, 1536 chiều. [Prompt bàn giao phần nghiệm thu vận hành](HANDOFF.md).

## Nghiệm thu tiếp quản ngày 02/12/2026

Xác nhận commit B có sẵn là 768d4f7. Đã sửa ép kiểu Structured Outputs, xử lý refusal, giữ ngân sách và danh mục qua lượt hỏi tiếp theo và lọc lại giá theo đúng hai cận. Suite cuối phát hiện 549 test, chạy đạt 331, bỏ qua 218. Native riêng chạy đạt 4/4. Package Java 21 và browser smoke trên fixture thành công. LIVE_NOT_TESTED. [Kiểm kê Git đầu phiên](TAKEOVER-AUDIT.md) · [Nghiệm thu chi tiết](FINAL-VERIFICATION.md).
