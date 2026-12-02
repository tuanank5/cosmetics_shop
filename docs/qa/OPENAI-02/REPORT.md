# OPENAI-02 · Kiểm chứng website và đường truyền khóa

**GPT-6 Luna chưa chạy thật trên website trong lượt QA này. Số request đến OpenAI thật là 0.** Chưa xác minh quyền truy cập model, quota, request ID, token hoặc độ trễ live.

## Chẩn đoán

Trên nhánh `feat/ai-live-openai`, xuất phát từ `c7999e0`. Trong phiên kiểm tra, biến `OPENAI_API_KEY` trống hoặc vắng mặt ở cả Process, Windows User và Machine. Không có file `.env` local. Mô hình cấu hình team do Compose nội suy từ shell và `.env.team` cũng cho kết quả khóa trống, với `AI_ENABLED=true`, `AI_PROVIDER=openai`, `OPENAI_CHAT_MODEL=gpt-6-luna`. Container app team đang chạy thiếu khóa.

Cả hai file Compose khai báo `OPENAI_API_KEY: ${OPENAI_API_KEY:-}`. Spring đọc `app.ai.openai.api-key=${OPENAI_API_KEY:}`. Thử nội suy bằng một giá trị đánh dấu tổng hợp trong tiến trình con cho kết quả khớp chính xác. Chỉ trả boolean khi so sánh. Đầu vào cấp tiến trình đã thiếu khóa trước bước Compose. Không xác định được terminal nào từng giữ khóa trong lần gọi thành công trước đây. Biến môi trường đặt trong một PowerShell chỉ được tiến trình con khởi tạo sau đó kế thừa.

## Cấp khóa cho lần kiểm tra live

Trong PowerShell riêng trên máy dev, dùng prompt ẩn dưới đây hoặc inject khóa từ secret store. Chạy lệnh khởi động trong cùng shell. Ví dụ với website local đã cấu hình MariaDB và JDK 21:

```powershell
$secureKey = Read-Host 'OpenAI API key' -AsSecureString
try {
    $env:OPENAI_API_KEY = [System.Net.NetworkCredential]::new('', $secureKey).Password
    if ([string]::IsNullOrWhiteSpace($env:OPENAI_API_KEY)) { throw 'Thiếu khóa' }
    $env:AI_ENABLED = 'true'
    $env:AI_PROVIDER = 'openai'
    $env:OPENAI_CHAT_MODEL = 'gpt-6-luna'
    mvn spring-boot:run
} finally {
    Remove-Item Env:OPENAI_API_KEY -ErrorAction SilentlyContinue
    $secureKey.Dispose()
}
```

Để chạy bằng Docker dev, thay lệnh Maven trong khối trên bằng `docker compose --env-file .env.team -f compose.team.yml up -d --build --force-recreate --no-deps app`. Container cần được tạo lại để nhận môi trường mới. Ai có quyền quản trị Docker có thể đọc môi trường container. Tránh xuất bản kết quả `docker inspect` hoặc `docker compose config` khi có khóa. Khi dùng DB QA nhỏ, admin nạp chỉ mục một lần, khách gửi một câu FAQ có nguồn ở /chat. Lưu riêng metadata của lần live, gồm request ID do upstream trả nếu có, usage và latency. Việc nạp khóa và bước live này chưa diễn ra trong OPENAI-02.

## Kết quả HTTP

| Phiên kiểm tra | Tình huống | Quan sát |
|---|---|---|
| JAR thật, thiếu khóa | GET /chat rồi POST có cookie và CSRF | Trang GET thông báo AI chưa cấu hình. POST trả HTTP 200, nguồn /account/returns, thời hạn 7 ngày và nhãn FAQ. Đo được 315 ms cho POST. |
| Website HTTP thật, upstream OpenAI loopback | FAQ có dẫn nguồn | HTTP 200, nhãn RAG, trả 7 ngày và link chính sách từ FAQ trong MariaDB. |
| Cùng upstream mock | “Tôi cần sản phẩm cho da khô” | SKU QA-OPENAI02 trên thẻ. Sau index, giá đổi từ 155.000 thành 175.000 đồng, kho 7 giữ 4. HTML trả 175.000 đồng và 3 sản phẩm khả dụng. Link /products/serum-qa-openai02?variant=<ID do MariaDB cấp> mở HTTP 200 và trang chi tiết có cùng SKU. |
| Cùng upstream mock | Câu hỏi thiên văn ngoài nguồn | HTTP 200, thông báo chưa đủ thông tin. Không xuất SKU/link fixture. Không gọi Responses cho câu hỏi này. |
| Cùng upstream mock trả 429 | Hỏi chính sách đổi trả | Guest nhận HTTP 200, nhãn AI chưa sẵn sàng, FAQ 7 ngày và nguồn nội bộ. Chỉ một lần gọi Responses cho lượt này. |

Test dùng MariaDB 11.4 riêng và fixture SKU tổng hợp. Bốn lượt hỏi trong một session khách dùng HTTP và CSRF thật. Toàn bộ upstream embedding/chat của kịch bản này chạy ở loopback. Kết quả kiểm tra xác nhận đường đi của dữ liệu, đối chiếu nguồn và xử lý lỗi. Chất lượng tìm kiếm theo ngữ nghĩa của model thật vẫn cần được đánh giá bằng khóa hợp lệ.

## Số đo và bằng chứng

Lượt website mock gửi một batch embedding khi index, bốn query embedding và ba request Responses, trong đó một request trả 429. Mỗi response embedding fixture khai báo 5 token, tổng 25 token mô phỏng. Fixture chat không cấp usage hoặc request ID. Độ trễ upstream loopback theo lượt FAQ là 7 ms cho embedding và 13 ms cho chat. Với sản phẩm là 5 ms và 3 ms. Các số đo chi tiết ở [maven.txt](maven.txt).

JDK 21, lệnh `mvn -Dtest=OpenAiWebsiteTest,OpenAiRagTest,TuVanRag_MariaDb_Test,VectorMariaDbTest,TuVan_ControllerTest test` với QA_OPENAI_WEBSITE=true, QA_VECTOR_NATIVE=false và P01_MARIADB_TEST=true đạt **14 PASS, 0 FAIL, 0 ERROR, 1 SKIPPED**. Test WebKit admin yêu cầu AI_OPS_BROWSER và được bỏ qua. TuVanRag_MariaDb_Test dùng Ollama mô phỏng cho các hồi quy chung. Kết quả suite tổng và đóng gói ở [build.txt](build.txt).

Thay đổi mã trong OPENAI-02 chỉ ở `src/test/java/com/beautyshop/ai/OpenAiWebsiteTest.java`. Không có thay đổi cấu hình production hoặc triển khai lại container team.

Suite tổng Maven phát hiện 519 test, gồm **306 PASS, 0 FAIL, 0 ERROR, 213 SKIPPED**. Kết quả suite tổng và nhóm test tập trung có phần chồng lặp. Đóng gói JAR thành công.
