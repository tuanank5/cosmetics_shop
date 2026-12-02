# OPENAI-05 · Loại da và bằng chứng về mụn

## Kết quả thực tế

Một lượt gửi form trên trình duyệt guest tới /chat với câu “Da dầu mụn thì sử dụng sản phẩm nào để giảm mụn?” đã trả thẻ **La Roche-Posay Toleriane Purifying Foaming Face Wash 400 ml** cùng lời giải thích “Các gợi ý dựa trên loại da ghi trong catalog. BeautyShop chưa có căn cứ ở đây để xác nhận hiệu quả đối với mụn.” [Ảnh website](../../ui/screenshots/OPENAI-05/chat-1440.webp)

Đã đối chiếu bằng SELECT trên beautyshop_demo_20261202. Trong 31 sản phẩm, 32 SKU, chỉ DEMO-006 ghi “Da thường, da dầu”. Danh mục Làm sạch, giá 430.000 đồng, tồn khả dụng 9. Dữ liệu catalog theo từng SKU ở [catalog.tsv](catalog.tsv), dấu — biểu thị metadata trống.

JVM đang phục vụ localhost:8080 đã dùng đường semantic có chỉ mục và chọn thẻ qua GPT. Một lượt hỏi dùng một lần tra embedding truy vấn theo luồng mã nguồn và một lần gọi Responses. Đã ghi metadata riêng của Responses bằng JFR: TLS api.openai.com, HTTP 200, model gpt-6-luna, request ID req_23c57d9613154b6d97706e6b343dac69, 301 token, 1,65 giây. Không thu request ID/usage riêng của embedding. Không chạy re-index.

## Nguyên nhân và xử lý từng trường hợp

| Nhu cầu | Hành vi trước sửa đối với DEMO-006 | Sau sửa |
|---|---|---|
| Da dầu; da thường, da dầu | Đủ chứng cứ ngay từ trước nếu nhập đúng cụm. | Hiển thị thẻ khi SKU còn hàng. |
| Da dầu dễ nổi mụn | Mẫu “dễ nổi mụn” đã được hỗ trợ nếu nhận đúng cả loại da; “da mình hay đổ dầu” có thể thiếu tiêu chí da dầu và bị loại vì thiếu nhãn da mụn. | Nhận thêm cách diễn đạt đổ dầu/bóng nhờn và “da dầu mụn”; giải thích phạm vi bằng chứng. |
| Da dầu và muốn giảm mụn | 31 SKU bị loại bởi skin_evidence. DEMO-006 qua điều kiện loại da nhưng bị unsupported_claim do mẫu “giảm mụn”. | Giữ DEMO-006 với lý do loại da và thông báo chưa xác minh công dụng đối với mụn. |
| Chỉ hỏi giảm mụn | Không có chứng cứ công dụng. | Không gợi ý thẻ, giải thích lý do. Yêu cầu điều trị rõ ràng vẫn đi qua hàng rào y khoa trước retrieval. |
| Da khô và nhạy cảm | Cụm “nhạy cảm” thiếu từ “da” thứ hai có thể bị bỏ sót. DEMO-006 không có bằng chứng cho hai loại da này. | Buộc khớp cả hai nhãn; dữ liệu thực tế có DEMO-019, 020, 021, 026 (hai SKU), 029. |
| Dưỡng ẩm dưới 300.000 đồng | DEMO-006 sai danh mục và vượt ngân sách. | Giữ điều kiện danh mục, giá và tồn; DEMO-026-B giá 245.000 đồng, khả dụng 2 đáp ứng. |

NhuCauTuVan tách yêu cầu về hiệu quả đối với mụn ra khỏi nhóm điều kiện thiếu chứng cứ chung. Các yêu cầu không có căn cứ khác (ví dụ không chứa retinol) vẫn có quyền loại ứng viên. TuVan_Service trả lời từng phần bằng câu do backend dựng. Hybrid search và ngưỡng cosine giữ nguyên. Các thẻ được kiểm lại với catalog MariaDB sau khi model chọn số thứ tự. Không suy ra loại da từ độ giống vector, tên hoặc thương hiệu. Không sửa repository, model dữ liệu, migration hay cấu hình provider.

## 16 sản phẩm thiếu loại da

| SKU | Sản phẩm |
|---|---|
| DEMO-002 | Hydrating Hyaluronic Acid Water Gel |
| DEMO-003 | Invisible Mineral Sunscreen SPF 50 |
| DEMO-004 | Hydrating Micellar Water |
| DEMO-005 | Eczema Relief Moisturizing Cream |
| DEMO-007 | Vitamin C12 Serum |
| DEMO-008 | Hyalu B5 Pure Hyaluronic Acid Serum |
| DEMO-009 | Anthelios Mineral Tinted Sunscreen for Face |
| DEMO-014 | Caffeine Solution 5% + EGCG Eye Serum |
| DEMO-015 | Caffeine 3% + Escin 1% Face Serum |
| DEMO-016 | PHA 5% Exfoliating Lip Serum |
| DEMO-017 | Squalane + Amino Acids Lip Balm |
| DEMO-018 | Radiant Tone Cleansing Gel |
| DEMO-022 | Cicalfate+ Restorative Protective Cream |
| DEMO-023 | Avène Thermal Spring Water |
| DEMO-030 | Skin Perfecting 2% BHA Liquid Exfoliant |
| DEMO-031 | Resist Youth-Extending Daily Hydrating Fluid SPF 50 |

Đối với từng SKU, đối chiếu tên, biến thể và thị trường với trang hoặc tài liệu kỹ thuật chính thức của nhà sản xuất. Lưu URL, ngày kiểm và nguyên văn chỉ định loại da để người quản trị duyệt. Nếu nguồn chỉ liệt kê thành phần hoặc mô tả chung, giữ trống loại da. Bằng chứng về loại da và bằng chứng công dụng giảm mụn cần được duyệt riêng.

Thay đổi của task này chỉ tác động bộ lọc câu hỏi nên không cần tạo lại embedding. Nếu bổ sung loại da đã duyệt, chỉ cần re-index các đoạn product:<slug> có văn bản nguồn thay đổi. Giá, SKU và tồn tiếp tục đọc trực tiếp khi trả lời. Chưa bổ sung bất kỳ thuộc tính hoặc công dụng nào vào DB.

## Kiểm thử

Fixture QA trong TuVanSemanticTest đặt SKU có nhãn “Da thường, da dầu” cạnh SKU thiếu metadata và SKU hết hàng. Kiểm tra câu có dấu/không dấu, da dầu đơn thuần, hai loại da, da dễ nổi mụn, yêu cầu giảm mụn độc lập hoặc đi kèm loại da, dưỡng ẩm dưới ngân sách, ngoài dữ liệu và lỗi upstream. Kiểm tra trực tiếp danh sách SKU, lý do, thông báo thiếu bằng chứng và việc đọc lại giá/tồn. Các fixture lỗi 401, 429, timeout dùng mock. Nhóm TuVanSemanticTest và OpenAiRagTest: 24 PASS, 0 FAIL, 0 ERROR, 0 SKIPPED.

Suite tổng dùng Maven với JDK 21 và MariaDB QA riêng trên cổng 33505; fixture tích hợp có điều kiện riêng theo tên schema openai04_qa. [Kết quả Maven và package](build.txt).

Suite tổng phát hiện 544 test: **327 PASS, 0 FAIL, 0 ERROR, 217 SKIPPED**. Đóng gói JAR thành công.
