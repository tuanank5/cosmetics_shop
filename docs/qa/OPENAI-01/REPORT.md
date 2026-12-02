# OPENAI-01 · Tư vấn BeautyShop

## Kết quả

Ứng dụng đã trả lời qua HTTP từ trình duyệt khách mô phỏng, qua CSRF, controller, MariaDB, adapter OpenAI và HTTP upstream giả lập. Edge chạy với bản JAR thiếu khóa cũng đã trả đúng chính sách đổi trả 7 ngày ở 390 px và 1440 px.

**Smoke test OpenAI thật bị chặn.** Tiến trình hiện tại, biến môi trường Windows cấp User/Machine, cấu hình team và container app đang chạy đều thiếu khóa. Số request gửi đến OpenAI thật trong phiên này là 0. Chưa có số liệu token/latency thật, chưa xác nhận GPT-6 Luna phục vụ website thực tế. Hai lần gọi thành công trước đó do người dùng xác nhận thuộc lần kiểm tra khác.

## Kiến trúc

Trước thay đổi, dự án đã dùng Spring AI 1.1.8 và OpenAI Java SDK 4.115.0 với Responses API, giới hạn 128 output token và đọc phần văn bản đầu tiên. MariaDB mới có tùy chọn V22 native, còn Compose 11.4 dùng chỉ mục RAM phải nạp lại. Giữ adapter SDK hiện hữu, JDK 21, Spring Boot 3.5.16 và luồng lựa chọn nguồn của P09.

Hiện adapter gửi system instructions, input, giới hạn output và store=false. Bộ đọc yêu cầu response completed và ghép output_text thuộc message assistant. Lỗi, incomplete và thiếu nội dung dẫn về FAQ. Timeout HTTP 8 giây. Mỗi lỗi 5xx có tối đa một lần thử lại. Các lỗi 400/401/403/429 dừng ngay. Ngân sách 60 lần gọi provider/phút mỗi tiến trình gồm cả retry. Luồng web giới hạn 500 ký tự, 6 lượt/phút/phiên, 30 lượt/phút/tiến trình, hai worker và 12 giây mỗi câu. Prompt dùng tối đa bốn đoạn và câu hỏi hiện tại.

Nguồn gồm FAQ/chính sách đã duyệt và catalog công khai theo SKU đại diện, thương hiệu, danh mục, biến thể và loại da. Model nhận giá/tồn đang áp dụng để chọn đoạn theo nhu cầu và ngân sách. Khi trả thẻ, backend đọc lại SKU, giá, tồn, ảnh và URL. Nếu nguồn sản phẩm thay đổi trong khi chờ model, trả thiếu dữ liệu. Routine, công dụng và thành phần cần có đoạn nguồn đã duyệt trực tiếp hỗ trợ. Cột thành phần nhập tự do chưa có dấu kiểm chứng. Câu trả lời hiện trích một đoạn, chưa tổng hợp routine nhiều bước từ nhiều nguồn.

## MariaDB và re-index

Truy vấn chỉ đọc trên DB local 12.2.2 và Compose team 11.4.13 đều không thấy cột vector_nguon ở schema đang dùng. V22 có sẵn khai báo VECTOR(1536). Giữ nguyên migration đã áp dụng. V24 tạo bảng chi_muc_tu_van_json riêng, lưu vector 1536 chiều cùng SHA-256 nội dung, model, dimensions, ID đoạn, SKU/slug và thời điểm cập nhật. Tìm cosine bằng Java trên JSON cho bản 11.4. Có thể bật tìm cosine native trên bản đủ điều kiện. Đường Ollama dùng chỉ mục RAM riêng.

Admin POST /admin/ai/reindex chuẩn bị embedding theo lô tối đa 32 đoạn mới/thay đổi và công bố sau commit. Nạp lần hai trên nguồn nguyên trạng tạo 0 embedding mới. Thử sửa metadata model và dimensions trong fixture khiến hàng bị loại khỏi retrieval, lần nạp tiếp theo phục hồi hàng đó. ID đoạn duy nhất ngăn trùng. Không có tác vụ embed catalog lúc startup hoặc trong lượt hỏi. Hai DB QA riêng dùng MariaDB 11.4.13 và 11.8.10. Đã xác nhận kiểu vector(1536) bằng information_schema trên 11.8.10. Chưa nạp catalog thực tế vì thiếu khóa.

## Kiểm thử và đo lường

| Lệnh hoặc phạm vi | PASS | FAIL | ERROR | SKIPPED |
|---|---:|---:|---:|---:|
| mvn clean verify, Temurin 21.0.13, MariaDB 11.4, QA_OPENAI_WEBSITE=true và QA_VECTOR_NATIVE=false | 306 | 0 | 0 | 213 |
| mvn -Dtest=OpenAiWebsiteTest,VectorMariaDbTest,TuVanRag_MariaDb_Test test, MariaDB 11.8, native bật, P01_MARIADB_TEST=true | 7 | 0 | 0 | 1 |

Hai lượt có test chồng lặp. Maven clean verify phát hiện 519 test. Các fixture có điều kiện môi trường riêng chiếm số skip, gồm MariaDB, MongoDB và trình duyệt. Lượt native bỏ qua WebKit admin do thiếu AI_OPS_BROWSER. mvn -DskipTests package thành công. Compose team vượt qua config --quiet.

OpenAiRagTest kiểm tra cấu hình bật/tắt, thiếu/có khóa, reasoning trước message, nhiều output_text tiếng Việt, thiếu nội dung, incomplete/failed, HTTP 400/401/403/429/500, timeout, model sai và vector sai chiều. OpenAiWebsiteTest dùng HTTP loopback qua cả hai endpoint, kiểm request chat model/max tokens/store, re-index hai lượt, đăng phiên khách qua HTTP và kiểm tra HTML tiếng Việt cùng URL nguồn. Có kiểm tra khóa fixture không xuất hiện trong HTML. TuVanRag_MariaDb_Test dùng Ollama mock cho hồi quy logic dùng chung gồm giá/tồn đổi, hết hàng, sản phẩm ẩn, chống injection và fallback. TuVan_ControllerTest bao phủ giới hạn tần suất và escape HTML.

Ở lượt HTTP website mock trên MariaDB 11.4, latency index/query/chat lần lượt là 37/3/5 ms. Upstream giả lập trả 5 token cho từng request embedding và bỏ trống usage của chat. Đây là số đo loopback. Script browser.mjs gửi form bằng Edge ở hai chiều rộng, kiểm tra FAQ và tràn ngang, lưu ảnh WebP dưới docs/ui/screenshots/OPENAI-01/.

## Chạy local và Docker

1. Cấu hình DB, chọn JDK 21 cho cả JAVA_HOME và Maven. Cấp OPENAI_API_KEY qua môi trường của tiến trình. Các mặc định là AI_ENABLED=true, AI_PROVIDER=openai, OPENAI_CHAT_MODEL=gpt-6-luna, OPENAI_EMBEDDING_MODEL=text-embedding-3-small, OPENAI_EMBEDDING_DIMENSIONS=1536 và OPENAI_MAX_OUTPUT_TOKENS=800. Tên cũ OPENAI_MODEL vẫn hoạt động. Chỉ mục hiện yêu cầu đúng 1536 chiều.
2. Local chạy `mvn spring-boot:run`. Với Compose team chạy `docker compose --env-file .env.team -f compose.team.yml up -d --build app`. Với Compose local chạy `docker compose -f docker-compose.yml -f compose.app.yml up -d --build app`.
3. Admin vào /admin/ai nạp lại sau khi duyệt hoặc đổi nguồn. Guest vào /chat hỏi “Đổi trả trong bao lâu?”. Kiểm tra nhãn RAG, URL /account/returns và log metadata model, status, latency, tokens. Không dùng FAQ dự phòng làm bằng chứng live.

Chế độ JSON duyệt các vector khả dụng mỗi truy vấn, phù hợp catalog nhỏ. Chưa đo hiệu năng với dữ liệu lớn hoặc API thật. Kiểm thử team dùng container QA và lệnh kiểm cấu hình Compose, chưa triển khai lại dịch vụ của nhóm.

## File thay đổi

- `.env.example`
- `README.md`
- `compose.app.yml`
- `compose.team.yml`
- `docs/deployment/05-chatbot-rag.md`
- `docs/qa/OPENAI-01/REPORT.md`
- `docs/qa/OPENAI-01/browser.mjs`
- `docs/qa/OPENAI-01/maven.txt`
- `docs/ui/screenshots/OPENAI-01/chat-1440.webp`
- `docs/ui/screenshots/OPENAI-01/chat-390.webp`
- `src/main/java/com/beautyshop/ai/OpenAiRag_Config.java`
- `src/main/java/com/beautyshop/controller/TuVan_Controller.java`
- `src/main/java/com/beautyshop/service/ChiMucVector_Repository.java`
- `src/main/java/com/beautyshop/service/KhoTriThuc_Service.java`
- `src/main/java/com/beautyshop/service/TuVan_Service.java`
- `src/main/resources/application.properties`
- `src/main/resources/db/migration/V24__chi_muc_tu_van_json.sql`
- `src/main/resources/templates/chat/index.html`
- `src/test/java/com/beautyshop/ai/OpenAiRagTest.java`
- `src/test/java/com/beautyshop/ai/OpenAiWebsiteTest.java`
- `src/test/java/com/beautyshop/integration/QuanTriFixture.java`
- `src/test/java/com/beautyshop/integration/TuVanRag_MariaDb_Test.java`
- `src/test/java/com/beautyshop/service/VectorMariaDbTest.java`
