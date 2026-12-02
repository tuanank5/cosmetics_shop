# OPENAI-04 · Tư vấn sản phẩm theo nhu cầu từ catalog

Baseline `1682a36`. Phạm vi gồm truy xuất, xác nhận nguồn và hiển thị kết quả tại `/chat`. Giá bán, SKU và tồn khả dụng do MariaDB cung cấp. Thao tác thêm giỏ tiếp tục đi qua form và endpoint giỏ hàng hiện hành.

## Nguyên nhân gốc

| Điểm kiểm tra | Kết quả trên baseline |
| --- | --- |
| Embedding truy vấn | Nhánh MariaDB gọi embedding khi chỉ mục có dữ liệu (`TuVan_Service.java:167–180`). Nhánh chỉ mục trống dùng từ khóa. Adapter OpenAI đặt 1536 chiều và kiểm chiều/index từng kết quả (`OpenAiRag_Config.java:46–64`). |
| Ứng viên và cosine | JSON bỏ điểm dưới `0,55`. Native dùng điều kiện tương đương `distance <= 0,45`. Hai nhánh chỉ trả ID của tối đa sáu đoạn, không trả điểm (`ChiMucVector_Repository.java:110–125`). |
| Trường hợp `dau` | Chuẩn hóa bỏ dấu chuyển cả `dầu` và `đâu` thành `dau` (`NoiDungTuVan.java:21–24`). Stoplist dùng chung xóa từ này (`TuVan_Service.java:45–46,300–302`). Code không ghi lý do lịch sử của mục này. Xử lý như từ đệm có thể hợp với `ở đâu` nhưng làm mất `dầu` khi tìm từ khóa. |
| Cụm nhu cầu | Embedding nhận câu hỏi gốc còn tìm từ khóa tách thành từ đơn. Không có bước nhận diện cụm `da dầu`, `dễ nổi mụn`, `phù hợp` hay phân biệt `kiềm dầu` với loại da (`TuVan_Service.java:169–195,300–302`). |
| Metadata | SQL đã có `loai_da_phu_hop` (`TriThuc_Repository.java:35–52`). Đoạn nguồn ghép trường này vào văn bản cùng danh mục và tên biến thể (`KhoTriThuc_Service.java:32–44`), nhưng truy xuất không đối chiếu trường riêng. |
| Bộ lọc từ khóa sau vector | Nhánh RAM lọc theo tiêu đề sau ngưỡng cosine (`TuVan_Service.java:192–195`). Tiêu đề sản phẩm thường thiếu tên loại da. Nhánh MariaDB không có bộ lọc từ khóa sau vector. |
| GPT trả 0 | Kiến trúc cũ chấp nhận một số và trả thiếu nguồn khi GPT chọn `0` (`TuVan_Service.java:202–225`, `OpenAiRag_Config.java:68–71`). Trong fixture trước sửa, không có ứng viên qua ngưỡng nên Responses không được gọi. Không có telemetry từ câu hỏi live đã báo để quy lỗi cho GPT. |
| Vì sao chỉ một đoạn | Prompt yêu cầu một chữ số, parser nhận `[1-4]` và dựng đúng một thẻ (`TuVan_Service.java:202–233`). |
| Ranh giới HTTP/UI | `TuVan_Form` bắt buộc có câu hỏi và giới hạn 500 ký tự. `TuVan_Controller` giữ CSRF, giới hạn theo session/toàn app và chuyển kết quả service vào `chat/index.html`. Template đã hỗ trợ lặp qua các thẻ. Đầu vào và route được giữ. |

## Truy xuất và xác nhận sau sửa

1. Bóc tách tên và SKU so với catalog, ưu tiên tên đầy đủ và thương hiệu. Nhận diện cụm tiếng Việt có dấu hoặc không dấu cho loại da, danh mục công dụng và ngân sách VND. Cụm như `da nhờn` và `da mặt đổ dầu` được đưa về cùng loại da. `Phù hợp` mô tả ý định tư vấn. `Kiềm dầu` và các yêu cầu tác dụng trên mụn cần chứng cứ riêng.
2. Nếu chỉ mục đã nạp, gọi embedding truy vấn một lần. Câu hỏi giữ bản gốc và được bổ sung nhãn loại da/danh mục chuẩn khi nhận diện được. Đọc tối đa 16 đoạn kèm cosine và đối chiếu hash với nguồn công khai hiện hành. Với OpenAI, cấu trúc hash cũ vẫn đọc được. Cần re-index một lần để tính lại vector cho văn bản sản phẩm đã thay đổi.
3. Đối chiếu điều kiện với dữ liệu công khai trước khi tạo shortlist. Dùng cosine để xếp thứ tự sản phẩm có bằng chứng. Không dùng 0,55 làm ngưỡng chấp nhận sản phẩm. Giữ 0,55 làm mốc ưu tiên bổ sung cho FAQ có tiêu đề phù hợp. Sản phẩm khớp loại da ở 0,42 vẫn đủ điều kiện. Sản phẩm đạt 0,91 nhưng thiếu loại da bị loại trong phép thử.
4. Gửi tối đa sáu sản phẩm đã lọc để model chọn tối đa ba số thứ tự khác nhau. Server kiểm tra cú pháp, số lượng, tính duy nhất và chỉ số trong shortlist. Model chỉ trả chỉ số. Với `0`, hệ thống dùng kết quả đã đủ điều kiện độc lập và ghi nhãn theo catalog. Với định dạng sai, hệ thống trả thiếu nguồn. Khi provider lỗi, dùng catalog đã qua cùng bộ đối chiếu hoặc FAQ.
5. Đọc lại dữ liệu trước khi dựng thẻ, áp điều kiện giá, tồn và bằng chứng lần nữa. Tồn khả dụng bằng tồn kho trừ lượng tạm giữ. Cho biết hết hàng khi tra cứu chính xác tên/SKU. Ca tư vấn loại SKU hết hàng khỏi đề xuất. Lý do trên thẻ lấy từ loại da, danh mục, giá biến thể hoặc tên/SKU đã đối chiếu. Trả URL của từng SKU cùng lý do và giữ form thêm giỏ có CSRF.

Chẩn đoán gồm chế độ retrieval, nhóm tiêu chí, điểm được làm tròn, số dưới 0,55, số vector cũ/hết công khai, số ứng viên và lý do bị loại (`skin_evidence`, `category_evidence`, `budget`, `stock`...). Chỉ ghi trạng thái chọn của model và số mục hợp lệ. Log không ghi câu hỏi, prompt, nội dung riêng tư, giá trị khóa hoặc Authorization header.

Các thay đổi chính nằm ở `NhuCauTuVan.java:27–101` (nhận diện và kiểm điều kiện), `TuVan_Service.java:174–338` (truy xuất, chọn, xác minh lại), `ChiMucVector_Repository.java:114–129` (cosine), `KhoTriThuc_Service.java:37–53` (nguồn công khai), `TriThuc_Repository.java:39–61` (biến thể hiện hành), `OpenAiRag_Config.java:67–72` (chỉ dẫn chọn), `templates/chat/index.html:61–81` và `static/css/reference-pages.css` (thẻ sản phẩm). Không có migration mới.

## Dữ liệu đã rà soát

Kiểm kê [catalog demo](../../data/product-research.csv) theo 31 mã sản phẩm `verified=yes`, gồm 32 SKU. Có 15 sản phẩm ghi loại da và 16 thiếu. Có 12 sản phẩm liệt kê thành phần và 19 thiếu. Trường thành phần hiện diện có thể chỉ liệt kê những thành phần được chọn để mô tả. Cả 31 sản phẩm có danh mục và mô tả ngắn. Các mô tả chủ yếu nêu công dụng ở cấp danh mục. Nguồn catalog đã duyệt có 1 sản phẩm ghi rõ da dầu (`R006`), 7 ghi da nhạy cảm và 12 ghi da khô hoặc thiếu ẩm. Không thấy dòng đã duyệt ghi sản phẩm trị mụn hoặc phù hợp riêng cho da dễ nổi mụn. Vì vậy một catalog giống dữ liệu demo chỉ có thể đề xuất một sản phẩm da dầu nếu SKU còn hàng. Tư vấn đôi khi chỉ khớp loại da và giải thích giới hạn bằng chứng về mụn.

Quy trình bổ sung dữ liệu đề xuất dùng trường loại da, mô tả và thành phần sẵn có. Người quản trị ghi điều kiện áp dụng, URL nhà sản xuất, ngày đối chiếu và phạm vi công dụng mỹ phẩm trong hồ sơ duyệt. Chỉ thêm vào dữ liệu tư vấn sau khi người phụ trách đối chiếu đúng sản phẩm/biến thể và nạp lại. Cần tiêu chí duyệt rõ trước khi mở tư vấn theo thành phần, hoạt chất, công dụng chuyên biệt hoặc quy trình nhiều bước.

## Kiểm chứng

| Nhóm | Phép kiểm |
| --- | --- |
| 1. Vanicream theo tên | Trùng tên với một hãng khác, chọn Vanicream. Tra đúng SKU yêu cầu. |
| 2. Da dầu | Giữ 3 sản phẩm có trường da dầu ở điểm 0,47 / 0,41 / 0,33. Loại 0,91 thiếu metadata và 0,60 hết hàng. |
| 3. Da khô | Hai sản phẩm có loại da khô. |
| 4. Da nhạy cảm | Hai sản phẩm có trường da nhạy cảm. |
| 5. Ngân sách | `dưới 200.000đ` loại giá đúng bằng 200.000. Có ca khoảng 200–250 nghìn và trên 250k. |
| 6. Nhiều điều kiện | Sữa rửa mặt, da dầu, dưới 250k. Dựng lại thẻ khi giá, SKU hoặc tồn thay đổi. |
| 7. Cách diễn đạt tương đương | Việt có dấu, không dấu, `da nhờn`, `da mặt đổ dầu`. |
| 8. Ngoài dữ liệu | Câu hỏi thiên văn không có thẻ. Loại chỉ số model trùng, ngoài phạm vi hoặc chứa văn bản tự tạo. |
| 9. Công dụng điều trị | Không suy diễn trị mụn, kiềm dầu hoặc không chứa retinol. Chỉ có yêu cầu da dễ nổi mụn và thiếu nguồn thì không có thẻ. |
| 10. Tồn khả dụng | Bỏ SKU hết hàng khỏi tư vấn. Tra cứu đích danh hiển thị hết hàng. Kiểm lại khi dữ liệu thay đổi trong lượt gọi. |
| 11. Re-index | Nạp lại nội dung không đổi không gọi embedding lặp trên chỉ mục MariaDB. Kiểm JSON và native. |
| 12. Fallback | Provider 401, 429, timeout dùng nguồn đã kiểm tra. Bộ kiểm adapter dùng upstream HTTP giả lập. |

### Đo trên MariaDB QA và trình duyệt

| Cùng câu hỏi về da dầu, dễ nổi mụn | Baseline | OPENAI-04 |
| --- | --- | --- |
| Chỉ mục JSON sau khi nạp | 7 đoạn từ fixture | 7 đoạn từ cùng fixture |
| Cosine hai sản phẩm đủ điều kiện | 0,48 và 0,42 theo vector fixture, bị ngưỡng 0,55 loại | Top 7 trước đối chiếu gồm `[0.48, 0.42, 0, 0, 0, 0, 0]`, không có nguồn cũ/hết công khai |
| Lượt POST được kiểm trong MockMvc | 1 embedding truy vấn, 0 lần gọi model chọn | 1 embedding truy vấn, 1 lần gọi model chọn. 3 SKU, 2 phù hợp, 1 loại do hết hàng |
| Kết quả website | 0 thẻ, thông báo thiếu nguồn | 2 thẻ có giá và tồn vừa cập nhật, lý do theo catalog, liên kết đúng SKU. Guest thêm đúng SKU vào giỏ |

Ảnh cùng kịch bản trên Edge headless và dữ liệu thử riêng. Hai sản phẩm trong ảnh là fixture, dùng ảnh minh họa sẵn có. [Trước trên desktop](../../ui/screenshots/OPENAI-04/before-1440.webp) · [Sau trên desktop](../../ui/screenshots/OPENAI-04/after-1440.webp) · [Sau trên mobile](../../ui/screenshots/OPENAI-04/after-390.webp)

[Script chạy MariaDB fixture](run-fixture.ps1) tạo datadir mới theo lượt, chỉ bind loopback. Dùng `-BaselineJar` trỏ JAR của `1682a36` dựng trong repository để tái hiện bản trước sửa. Dùng `-Capture` để chụp bản sau. [Script trình duyệt](browser.mjs) kiểm số thẻ, overflow ngang và giỏ hàng. Các phép thử không ghi vào database cửa hàng.

JDK 21 chạy `mvn -o -Dmaven.repo.local=target/v07/m2 test` với 319 đạt, 218 bỏ qua theo điều kiện fixture, 0 lỗi. `TuVanSemanticTest` có 15 phép thử đạt. `mvn -o -Dmaven.repo.local=target/v07/m2 -DskipTests package` thành công. Ma trận MariaDB 12.2 gồm website, native, JSON, adapter OpenAI HTTP giả lập và hồi quy Ollama HTTP giả lập, với 9 đạt và 1 ca WebKit admin bỏ qua. Baseline chạy riêng đạt 1 phép thử tái hiện. [Kết quả kiểm chứng](verification.txt)

## Live OpenAI và giới hạn

Không có API key được cấp cho phiên QA này qua môi trường hoặc tệp cấu hình local. Không phát sinh request hoặc token OpenAI live. Cosine từ fixture được chọn để tái hiện điểm thất bại và kiểm thứ tự. Chưa đo phân bố điểm hay chất lượng chọn của GPT-6 Luna trên 55 đoạn ở phiên live đã báo. Chỉ mục JSON tính cosine trên các đoạn đủ điều kiện rồi lấy 16 đoạn. Chưa đo hiệu năng trên catalog lớn hơn demo.
