# DATA-AI-02 — Tri thức sản phẩm

Đã kiểm chứng tự động lập chỉ mục và bảo toàn dữ liệu trên MariaDB QA riêng. Chủ dự án duyệt dùng bằng chứng QA để chuyển giai đoạn B. Demo vẫn phục vụ giao dịch trong lúc kiểm thử.

```mermaid
flowchart LR
  A[Admin lưu catalog hoặc SKU] --> T[Trigger trong transaction MariaDB]
  C[CSV UTF-8] --> P[Xem trước trong phiên Admin]
  P --> D[Bản nháp theo trường]
  D --> R[Duyệt nguồn]
  R --> T
  T --> Q[Job theo slug và phiên bản]
  Q --> W[Worker lấy lease]
  W --> E[Embedding nội dung đổi ngoài transaction]
  E --> V[Kiểm tra lease và phiên bản, ghi vector và READY]
```

V27 bổ sung hai bảng và trigger cho sản phẩm, biến thể, hãng, danh mục. Giá, ảnh, số lượng và tạm giữ nằm ngoài điều kiện trigger. Bảng kiến thức lưu bằng chứng theo trường, thị trường, ngày và người duyệt. CSV tải lên không được phép xác lập trạng thái duyệt. Bản nháp và bản bị từ chối không có trong projection tư vấn. Các SKU cùng công thức dùng chung khóa sản phẩm. Trường trống trong CSV được bỏ qua.

Admin vào /admin/ai/knowledge để xem trước, lưu nháp, duyệt từng trường hoặc đồng bộ lại sản phẩm. [Mẫu CSV](product-knowledge-template.csv) và [CSV chờ duyệt từ DATA-AI-01](data-ai-01-review.csv). File thứ hai chỉ chuyển các trường có trong nguồn seed đã đối chiếu. Demo có 0 trường được Admin duyệt ở lần kiểm tra. Trình nhập không tải URL từ máy chủ.

## Bằng chứng

- `KienThucMariaDbTest` chạy thành công trên JSON và native vector với MariaDB 12.2, Flyway và service lưu catalog/SKU thực. Provider embedding/chat và service audit được mock trong fixture. Sản phẩm chưa có SKU có 0 chunk. Thêm SKU tạo 1 chunk; hỏi bằng SKU mới trả đúng thẻ. Thêm biến thể giữ 1 chunk. Duyệt một mô tả tạo thêm 1 chunk, giữ chunk nhận diện; ẩn sản phẩm loại cả 2. Test xác nhận các vector độc lập và FAQ còn hiện diện. Cập nhật giá, tồn và ảnh giữ nguyên phiên bản job.
- Fixture kiểm tra BOM, UTF-8, nội dung có dấu phẩy, SKU lạ, lặp SKU, biến thể cùng sản phẩm đồng nhất hoặc mâu thuẫn, thiếu nguồn, công thức và chỉ dẫn không hợp lệ. Preview không ghi, lưu nháp lặp chỉ tạo một trường, duyệt lại giữ số phiên bản. Đã kiểm tra retry sau lỗi timeout mô phỏng, thu hồi lease hết hạn, hủy kết quả của job cũ khi phiên bản tăng trong lúc gọi provider.
- `mvn test` trên Java 21 phát hiện 545 test, bỏ qua 219 test có điều kiện, 0 lỗi/thất bại. `mvn -DskipTests package` thành công. Các lượt fixture bật cờ QA chạy tách riêng. Log local trong thư mục này: `final-false.log`, `final-true.log`, `maven.log`, `package.log`.
- QA đối soát riêng `qa_data_ai02_transition_20261202`: khởi tạo V26, thêm catalog fixture rồi chạy Flyway lên V27. Dump dữ liệu toàn bộ bảng cũ trừ lịch sử Flyway có cùng SHA-256 trước/sau: `71ED8AE4595ED844814FB84D2C294919C94CB1924FB30B3533B1FDDE9ABD6CF8`.
- 140 checksum ảnh khớp DATA-AI-01. Demo có 32 sản phẩm toàn bảng, 32 SKU, 2 SKU Vanicream. Đọc được 31 job READY với tổng 31 chunk sản phẩm và 1 INACTIVE; slug aaaa có 0 vector. Trạng thái trong DB không chứng minh số lần gọi OpenAI tính phí. Không đo được chi phí và chưa thực hiện live API test có ngân sách riêng.

## Thứ tự triển khai thực tế và giới hạn

Demo ghi nhận V27 lúc 21:37:52 ngày 02/12/2026, trước thời điểm QA đầu tiên ghi nhận V27 lúc 21:38:11. Lệnh migrate demo thủ công đã dừng ở preflight vì phiên bản đã là V27. Chưa xác định chắc chắn tiến trình đã áp dụng. Checkout đang được ứng dụng local sử dụng. Bản dump DATA-AI-02 943155 byte đã chứa V27; bản V26 cuối DATA-AI-01 nằm ở `runtime-private/DATA-AI-01/20261202-212454-862516.sql` với SHA-256 `9b2de3f8958e3e56671f409c9967ba21b350d464b4c4e7de8083655c5f6859cc`. Trình tự backup/QA/migration demo yêu cầu ban đầu chưa đạt. Các dump được Git bỏ qua.

Hai dump ở hai thời điểm khác nhau có chênh lệch ở biến thể, đơn, thanh toán và audit. Demo đã ghi đơn lúc 21:41 và audit lúc 21:41:59. Binary log và general log tắt. Không thể quy mọi thay đổi của toàn hệ thống đang phục vụ cho một tiến trình. Không thực hiện thao tác hoàn nguyên giao dịch. Chủ dự án duyệt dùng đối soát fixture để tiếp tục.

Ollama vẫn dùng vector store bộ nhớ của luồng cũ. Worker bền vững JSON/native áp dụng cho OpenAI; khi thiếu provider sẽ hiển thị DISABLED và kiểm tra lại. Test phục hồi dùng lease quá hạn trên DB, chưa chạy thử tắt cưỡng bức JVM. Test timeout dùng mock, chưa đo giới hạn request hoặc chi phí trên tài khoản thật.

## Tiếp quản ngày 02/12/2026

Kiểm tra lại demo bằng SELECT/SHOW xác nhận V27, 31 READY, 1 INACTIVE, 31 vector sản phẩm và 4 vector FAQ. Trên MariaDB QA, scheduler tự lập chỉ mục ở JSON và native. Thử kill JVM thực khi đang embedding rồi khởi động JVM mới đã thu hồi lease và lưu vector. CSV được kiểm tra thêm với file quá cỡ, 201 dòng, UTF-8 lỗi, CSRF và quyền Customer. 140/140 checksum ảnh khớp. [Nghiệm thu và giới hạn](../OPENAI-06/FINAL-VERIFICATION.md).
