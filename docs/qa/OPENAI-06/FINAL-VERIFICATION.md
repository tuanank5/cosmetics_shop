# Nghiệm thu DATA-AI-02 và OPENAI-06

Ngày 02/12/2026. Đầu phiên là main tại 768d4f7. DATA-AI-01 và DATA-AI-02 lần lượt nằm ở 728810b và 4f9e15e. Kiểm kê ban đầu, gồm file ngoài scope, nằm trong [TAKEOVER-AUDIT](TAKEOVER-AUDIT.md).

## Dữ liệu demo

Truy vấn SELECT/SHOW trực tiếp beautyshop_demo_20261202 ghi nhận Flyway 27 thành công. Hai bảng V27 là kien_thuc_san_pham và dong_bo_tri_thuc. Có 32 sản phẩm toàn bảng, 31 sản phẩm mang tổng cộng 32 SKU DEMO, sản phẩm aaaa có 0 SKU và 0 vector. Có 31 READY, 1 INACTIVE, 0 trường kiến thức ở mọi trạng thái. Chỉ mục chi_muc_tu_van_json có 31 đoạn product và 4 đoạn faq, model text-embedding-3-small, 1536 chiều. Cả 4 FAQ hoạt động. Tại lần đọc processlist có 10 kết nối Sleep khác tới schema. Processlist chỉ là ảnh chụp tức thời, chưa xác định chủ sở hữu từng kết nối.

Đối chiếu 140/140 SHA-256 tài sản khớp DATA-AI-01. Đối chiếu 32 SKU với after.tsv thấy ID, slug, khóa hãng/danh mục, URL ảnh cha/biến thể, giá, tạm giữ và các trường nội dung khớp. Tồn DEMO-031 khác snapshot, như báo cáo trước đã ghi nhận. Trong phiên tiếp quản, các lệnh lên demo đều chỉ đọc. Port demo 8080 tiếp tục phục vụ. Không sử dụng backup runtime-private để đối chiếu giao dịch.

## Kiểm tra chức năng

| Chức năng | Trạng thái | Bằng chứng | Vấn đề | Hành động |
|---|---|---|---|---|
| Thêm sản phẩm/SKU, kích hoạt và tìm bằng chatbot | PASS | DongBoTuDongMariaDbTest, KienThucMariaDbTest | Provider mô phỏng | Chạy thật scheduler và MariaDB ở JSON/native |
| Giá, tồn, ảnh, lặp job, job cũ và READY | PASS | KienThucMariaDbTest | Phiên bản tăng khi đang gọi provider | Kiểm tra phiên bản job và vector các slug/FAQ khác sau cập nhật |
| Restart giữa embedding | PASS | Fixture kill JVM | Job RUNNING còn lease 2 phút | JVM độc lập thu hồi sau expiry, READY và 1 vector cho qa-takeover-serum |
| Lỗi SDK, dimensions, timeout, retry | PASS | OpenAiRagTest, KienThucMariaDbTest | HTTP 401/429 và vector sai được mô phỏng | Kiểm tra adapter và chuyển trạng thái worker ở fixture |
| CSV preview, SKU, brand, kích thước, 200 dòng, UTF-8, công thức, lưu lặp và duyệt từng trường | PASS | KienThucMariaDbTest, ShoppingAdvisorMariaDbTest | Preview chỉ đọc, chưa duyệt không được dùng | Thử upload Admin, CSRF và role Customer, kiểm tra idempotency |
| Độ tin cậy nguồn | PARTIAL | KienThucSanPham_Service | Kiểm tra miền chính hãng tự động chỉ phủ các hãng Mỹ có cấu hình | Nguồn ở thị trường khác phụ thuộc quyết định duyệt từng trường |
| DEMO-026/B, 030, 031 và aaaa | PASS | ShoppingAdvisorMariaDbTest, truy vấn demo | Kiến thức còn thiếu | Hai biến thể khác ảnh/giá, xác nhận câu trả lời thiếu bằng chứng và aaaa không có thẻ |
| Hybrid SQL/keyword/vector và FAQ | PASS | TuVanSemanticTest, ShoppingAdvisorMariaDbTest, KienThucMariaDbTest | Có thể khớp loại da mà thiếu công dụng | Kiểm tra giới hạn của claim trị mụn, dữ liệu đã duyệt và FAQ |
| Responses Function Calling và Structured Outputs | PASS | OpenAiShoppingAdvisorTest chạy SDK 4.115.0 qua HTTP loopback | Jackson có thể ép kiểu số sang chuỗi | Siết kiểu và từ chối refusal; đối soát SKU và nguồn từng SKU, kiểm tra strict schema trên wire |
| Tool read-only, giá/tồn/URL và fallback | PASS | TuVan_Service, ShoppingAdvisorMariaDbTest, OpenAiShoppingAdvisorTest | Số tiền do model sinh không có giá trị đối soát | Dựng thẻ bằng catalog, giới hạn 4 tool call và 2 lượt Responses; SDK timeout 8 giây/lần, maxOutputTokens đặt trên từng request |
| Hội thoại nhiều lượt | PASS | ShoppingAdvisorMariaDbTest, TuVan_ControllerTest | Câu nối tiếp từng mất ngân sách và loại sản phẩm | Giữ điều kiện đã chuẩn hóa, kiểm tra 4 lượt, reset và đổi account |
| Live OpenAI | NOT_TESTED | LIVE_NOT_TESTED | Chưa có ngân sách live được duyệt | 0 request tính phí do phiên này khởi tạo |
| Cart/Checkout | PARTIAL | Suite controller trong takeover-suites.txt | Chưa đặt đơn qua trình duyệt | Giữ đối soát ở fixture và chạy test hồi quy Maven |

## Phạm vi sửa

OpenAiShoppingAdvisor xác minh kiểu chuỗi và từ chối kết quả có refusal. NguCanhTuVan lưu loại sản phẩm và ngân sách đã chuẩn hóa để dùng lại cho câu hỏi nối tiếp. TuVan_Service kiểm tra lại cả cận dưới, cận trên và tính bao hàm của giá khi hiển thị kiến thức theo SKU. Test mới nằm trong OpenAiShoppingAdvisorTest, ShoppingAdvisorMariaDbTest và KienThucMariaDbTest.

Các bước build dùng Java 21 với POM tạm giống pom.xml, chỉ đổi build.directory sang target/qa-takeover để bảo vệ classpath của ứng dụng 8080. Fixture DB là qa_data_ai02_20261202 và qa_data_ai02_provider_20261202. Test có điều kiện được thống kê riêng. Hai cửa sổ của cùng browser dùng chung guest session. Luồng đã đăng nhập được kiểm tra bằng MockMvc.

## Kết quả trên mã bàn giao

| Chức năng | Trạng thái | Bằng chứng | Vấn đề | Hành động |
|---|---|---|---|---|
| Suite Java 21 | PASS | [Kết quả từng suite](takeover-suites.txt) | 218 test có điều kiện bỏ qua | 549 phát hiện, 331 chạy thành công, 0 failure, 0 error. Suite native riêng 4/4 |
| Package | PASS | takeover-package.log | Lần đầu JAR QA đang được smoke test mở | Dừng đúng JVM QA rồi đóng gói thành công; SHA-256 bên dưới |
| UI chat và linh vật | PASS | [Kết quả trình duyệt](browser-takeover.json), [mobile](../../ui/screenshots/OPENAI-06/390.webp), [desktop](../../ui/screenshots/OPENAI-06/1440.webp) | Fixture dùng provider tắt, nguồn thành phần tổng hợp | Edge headless chạy 4 câu yêu cầu, tìm lại QA-SPF giá 300.000 và niacinamide. Truy vấn SKU khác trả giá 178.000, tồn 6; ảnh tải được. Kiểm tra hai tab cùng guest session, độ rộng 390/1440, robot ở trang catalog |
| Session hết hạn | PARTIAL | TuVan_ControllerTest, NguCanhTuVan.usable | Có kiểm tra session mới, reset, account, giới hạn; chưa chờ hết thời gian thật của container | Kiểm tra expires, thread và turns trong mã |
| Bảo toàn giao dịch toàn hệ thống | PARTIAL | So sánh after.tsv, images.sha256, truy vấn demo | Demo hoạt động độc lập, không có snapshot cùng thời điểm cho tài khoản/đơn/giỏ | Giới hạn toàn bộ kiểm thử ghi và JVM mới vào QA |

Các fixture trình duyệt có dữ liệu nhận diện, giá, tồn và kiến thức tổng hợp riêng. Phép thử restart dùng hai PID khác nhau (18124 rồi 16448), provider mock ngủ trong embedding ở tiến trình đầu; tiến trình phục hồi có DevTools reload và vẫn hoàn tất sau lease. Lượt native chạy trước khi thêm nhánh từ chối refusal; suite đầy đủ JSON chạy trên mã cuối có ca refusal. Hai phép thử vector dùng cùng implementation worker.

Lệnh chính gồm git status/diff/log, SELECT/SHOW trên MariaDB, Get-FileHash, mvn compile, mvn test, mvn -DskipTests package và Edge headless trên cổng QA 18962. Maven ban đầu nhận JAVA_HOME cũ, đã chạy lại bằng JDK 21. Không triển khai bản build lên demo. Không đo chi phí hoặc hành vi model thật.
SHA-256 JAR QA: F7E5AF73E534D3E2C127F14A378006729CABDD27C00319D6D2388E52003ED690
