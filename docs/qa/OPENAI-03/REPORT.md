# OPENAI-03 · LIVE PASS trên localhost:8080

**GPT-6 Luna đã trả lời qua website BeautyShop.** 4 lượt POST của guest gồm 3 lượt gọi Responses thành công và 1 lượt ngoài nguồn được xử lý tại ứng dụng. Không gọi Embeddings API trên luồng chỉ mục trống. Đã đối chiếu TLS peer, HTTP status, request ID, model do API trả và token usage. Không trích xuất khóa từ JVM.

## Nguyên nhân và cấu hình hiệu lực

Trước sửa, GET /chat trên cổng 8080 trả 200 và nhãn dành cho provider đã cấu hình. Listener là JVM PID 3168 chạy BeautyShop, có tham số profile dev. Kiểm tra tên lớp đã nạp bằng jcmd xác nhận OpenAIOkHttpClient và implementation embedding OpenAiRag_Config$1; không thấy OllamaChatModel. Mười cổng TCP của pool JDBC trong PID này khớp với HOST trong information_schema.processlist của schema beautyshop_demo_20261202. Schema mặc định của shell Codex là một schema khác. SELECT COUNT(*) trên bảng chi_muc_tu_van_json của **schema đang phục vụ website** trả 0 trước và sau live.

Trong bản 9fa327c, TuVan_Service.hoi dòng 120 kiểm tra chỉ mục trong RAM và số đoạn trong DB. Sau khởi động với bảng rỗng, hàm trả duPhong ngay, bỏ qua cả hai API. Đây là nguyên nhân trực tiếp của thông báo FAQ. Không có bằng chứng về lỗi 401, 403, 429, DNS, TLS hoặc model trên luồng gặp lỗi ban đầu vì nó chưa gửi request.

| Kiểm tra | Kết quả |
|---|---|
| AI_ENABLED, provider và bean | Giá trị hiệu lực true, openai. GET gọi daCauHinh, yêu cầu enabled và có RagProvider. Việc adapter OpenAI thực sự nhận response từ xa xác nhận bean và điều kiện Spring. |
| Hiện diện API key | JVM website **true**; shell Codex **false**. Bean trả null khi key trống. Khóa trong JVM đã được upstream chấp nhận. |
| Profile và model | application.properties:6–10,63–68 đặt mặc định. application-dev.properties không override app.ai. OPENAI_CHAT_MODEL được ưu tiên, kế đến OPENAI_MODEL, cuối cùng gpt-6-luna. Upstream thực tế trả gpt-6-luna. |
| Launcher | scripts/p00.ps1:24,58 import môi trường rồi gọi Maven cùng shell. scripts/local-env.ps1:25 chỉ set biến vắng mặt. Không cần sửa launcher. |
| UI | TuVan_Controller.java:50, templates/chat/index.html:30 dùng trạng thái bean ở GET. GET không kiểm quyền model hay độ đầy chỉ mục. POST hiển thị kết quả thực tế của từng lượt. |
| Ollama | OllamaRag_Config.java:20,23 yêu cầu bật AI và chọn riêng provider ollama. Không đổi provider trong task. |

## Sửa và chẩn đoán

- src/main/java/com/beautyshop/service/TuVan_Service.java:121,169–180,216. Khi OpenAI có provider, chưa có chỉ mục RAM và DB chưa có đoạn của model, tìm đoạn theo từ khóa trong cùng nguồn công khai đã lọc của KhoTriThuc_Service. Dùng ngưỡng từ khóa hiện có, xếp hạng và giới hạn 4 đoạn rồi gọi cùng pipeline Responses để chọn nguồn. Thiếu đoạn phù hợp trả thiếu thông tin. Giá, tồn, URL vẫn đọc từ catalog hiện hành. Chỉ mục có dữ liệu tiếp tục dùng vector search. Dời phép đếm vào worker để lỗi đọc chỉ mục đi qua xử lý lỗi service. ChiMucVector_Repository.java:42 lọc model, dimensions và trạng thái công khai.
- TuVan_Service.java:170,355 ghi loại retrieval hoặc lớp lỗi worker. OpenAiRag_Config.java:34,75,126 ghi chẩn đoán cấu hình bằng boolean và hỗ trợ JFR event com.beautyshop.OpenAIResponse lấy metadata từ raw response. HTTP 4xx/5xx và timeout vẫn qua adapter cũ. Incomplete/failed/thiếu assistant output_text phát sinh lỗi xử lý sau HTTP; website vẫn tra FAQ khi provider lỗi. Không đưa prompt, nội dung trả lời, header xác thực hay message exception vào event.
- src/test/java/com/beautyshop/ai/OpenAiWebsiteTest.java bổ sung hồi quy FAQ khi bảng rỗng, xác nhận có cuộc gọi chat mock, 0 cuộc gọi embedding và bảng vẫn rỗng; tiếp tục kiểm tra luồng sau re-index.

## Live E2E

Spring Boot dev trên cổng 8080 nạp lớp vừa biên dịch trong JVM có sẵn. Gửi form HTTP guest với session cookie và CSRF. Không đăng nhập admin, chạy migration thủ công, seed hay re-index trên dữ liệu thực tế.

| Lượt | Website | Upstream và đối chiếu |
|---|---|---|
| FAQ đổi trả | HTTP 200, 4055 ms, nhãn RAG, 7 ngày và /account/returns | Thành công trước khi bật ghi metadata; không có request ID/usage cho lượt này. |
| Moisturizing Cream cho da khô | HTTP 200, 2178 ms, nhãn RAG | TLS api.openai.com, HTTP 200, 2,00 s, 536 token. SKU DEMO-001, 355.000 đồng, khả dụng 2, /products/demo-r001?variant=1 khớp SELECT trên MariaDB. |
| Quỹ đạo Sao Hải Vương | HTTP 200, 84 ms, trả chưa đủ thông tin, không gắn thẻ sản phẩm | Không có đoạn phù hợp và không phát sinh event Responses; cùng phiên ghi với lượt sản phẩm. |
| FAQ xác nhận model | HTTP 200, 1186 ms, RAG, 7 ngày và /account/returns | TLS api.openai.com, HTTP 200, **gpt-6-luna**, 1,10 s, 250 token. |

[HTTP website](website.txt) · [Request ID sản phẩm và usage](product-upstream.txt) · [Request ID FAQ, model do upstream trả và usage](faq-upstream.txt)

Hai lượt có telemetry ghi nhận 786 token. Bộ đọc telemetry đầu tiên chưa giải mã trường model kiểu union của SDK ở lượt sản phẩm. Đã sửa và xác nhận trường model trong lượt FAQ cuối. Không có số tổng token cho cả ba lượt. Số 3 đếm các lời gọi Responses thành công của kịch bản; lượt đầu không có bản ghi từng HTTP attempt. Embedding thật chưa được gọi trong task này. Tìm theo từ khóa khi chỉ mục rỗng phụ thuộc từ ngữ chung giữa câu hỏi và nguồn; có thể bỏ sót từ đồng nghĩa.

## Kiểm thử và khởi động

Maven 3.9.11 trên JDK 21.0.13. Nhóm OpenAiWebsiteTest, OpenAiRagTest, TuVanRag_MariaDb_Test, VectorMariaDbTest, TuVan_ControllerTest có **14 PASS, 0 FAIL, 0 ERROR, 1 SKIPPED** (fixture WebKit admin). Các upstream mock kiểm tra lỗi 400/401/403/429/500, timeout, incomplete, dữ liệu embedding và fallback. Dùng MariaDB 11.4 riêng cho QA. [Kết quả nhóm AI](tests.txt) · [Kết quả suite Maven và package](build.txt)

Khi cần khởi động lại, dùng PowerShell đã cấp khóa và cấu hình DB đúng schema của website. Chạy `$env:AI_ENABLED='true'`, `$env:AI_PROVIDER='openai'`, `$env:OPENAI_CHAT_MODEL='gpt-6-luna'` rồi `.\scripts\p00.ps1 -Task run` từ repository sau khi dừng phiên ứng dụng cũ. Kiểm tra log cấu hình `key_present=true` và hỏi FAQ từ /chat. Không cần re-index để thực hiện phép thử này.

File thay đổi gồm ba file Java nêu trên và sáu file trong docs/qa/OPENAI-03 gồm REPORT.md, tests.txt, build.txt, website.txt, faq-upstream.txt và product-upstream.txt.

Suite Maven tổng có 306 PASS, 0 FAIL, 0 ERROR, 213 SKIPPED. Đóng gói JAR thành công.
