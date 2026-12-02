# AI-KNOWLEDGE-BULK-01 — Duyệt kiến thức RAG hàng loạt

Ngày thực hiện: 03/12/2026. Repository chính: `E:\Nam 4 HK 1\WWW\cosmetics_shop`. Task mới nhất của owner thay đường dẫn ổ C cũ; đã cập nhật AGENTS.md và DECISIONS.md. Không tạo worktree, clone, bản sao mã nguồn hoặc reset. Không triển khai lại ứng dụng demo.

## Kết quả chức năng

`GET /admin/ai/knowledge` mặc định lọc DRAFT, hiển thị từng nhóm sản phẩm và SKU. Bộ lọc gồm SKU, tên sản phẩm, trạng thái kiến thức, loại trường; phân trang tối đa 50 trường, thứ tự ổn định theo sản phẩm/trường/ID. Trường không bị nhân bản khi một sản phẩm có nhiều SKU. Một sản phẩm nhiều bản nháp có thể tiếp tục ở trang sau; giao diện thông báo rõ.

Mỗi trường hiển thị nội dung đầy đủ, URL nguồn, thị trường, ngày đối chiếu do CSV khai báo, trạng thái và người/ngày duyệt. DRAFT được ghi rõ là chờ Admin đối chiếu. Checkbox chọn cả trang chỉ chọn DRAFT đang hiển thị; không đánh dấu kiểm chứng. Nội dung chưa đủ điều kiện vẫn chọn được để từ chối, nhưng ô xác nhận đối chiếu để duyệt bị khóa.

Admin đánh dấu riêng các trường đã thực sự đối chiếu với nguồn, chọn duyệt hoặc từ chối rồi xem trang xác nhận có toàn bộ nội dung/nguồn đã chọn. Chưa xác nhận thì chưa có thay đổi DB. Bước cuối yêu cầu checkbox xác nhận, CSRF và token một lần gắn với tài khoản, session, lựa chọn, chiều thao tác và hạn 15 phút. Endpoint từng trường cũ chỉ trả hướng dẫn, không còn đường tắt duyệt.

Server từ chối cả lô khi thiếu attestation, thiếu URL HTTPS/thị trường/ngày hợp lệ, nguồn không khớp hãng US theo allowlist sẵn có, trường không hợp lệ, nội dung bị guard chặn, có dấu “chưa đối chiếu/chưa kiểm chứng/mâu thuẫn” hoặc lựa chọn trùng. Hai DRAFT cùng sản phẩm/trường trong một lô duyệt bị coi là xung đột; Admin phải chọn một bằng chứng thực sự hợp lệ. Đây là kiểm tra điều kiện và xác nhận của con người, không phải máy tự chứng minh mọi phát biểu trên trang hãng.

Job giữ các trạng thái hiện có: PENDING, RUNNING, READY, FAILED, RETRY, DISABLED, INACTIVE. Có bộ lọc job, gồm lọc FAILED; hiển thị SKU, phiên bản, số lần thử, số đoạn, model, thời điểm cập nhật và lỗi. Tải lại trang để xem tiến độ mới; thao tác đồng bộ lại vẫn dùng hàng đợi và worker hiện hành.

## Giao dịch, concurrency và audit

- Quyền HTTP `/admin/**` và `@PreAuthorize` tại service tiếp tục yêu cầu ROLE_ADMIN. CSRF không có ngoại lệ mới.
- Đọc snapshot gồm ID, sản phẩm, loại trường, nội dung, nguồn, thị trường, ngày, hash, trạng thái, hãng và ID/hash các bằng chứng APPROVED trước đó. Kiểm tra ở bước xem xác nhận và ngay trước ghi.
- Transaction duyệt dùng READ_COMMITTED, khóa sản phẩm tăng dần, sau đó khóa các trường. Cập nhật DRAFT có điều kiện theo trạng thái/hash. Lựa chọn cũ hoặc reviewer khác đã thay bằng chứng làm cả lô thất bại; không tự retry bằng snapshot cũ.
- Chỉ khi duyệt hợp lệ mới chuyển APPROVED cũ của đúng sản phẩm/trường thành SUPERSEDED. Từ chối giữ nguyên APPROVED cũ. Không chỉnh giá, tồn, SKU hoặc dữ liệu giao dịch.
- KNOWLEDGE_APPROVE/KNOWLEDGE_REJECT ghi SUCCESS cùng giao dịch, FAILED sau rollback qua SuKienQuanTri_Service hiện có. Audit chỉ giữ actor, tham chiếu trường, UTC, correlation và mã trạng thái 0 → 1/-1; không lưu nội dung hoặc URL vào audit.
- Tập sản phẩm đã queue gắn với transaction, được dọn sau khi hoàn tất. Nhiều trường và cả nhiều lời gọi duyệt trong cùng transaction chỉ tăng phiên bản mỗi sản phẩm một lần. Queue và audit SUCCESS rollback cùng thay đổi kiến thức.
- Không thay đổi DongBoTriThuc_Worker, pipeline embedding, TriThuc_Repository/KhoTriThuc_Service hoặc Flyway V27. RAG tiếp tục chỉ đọc APPROVED của catalog công khai qua luồng hiện hành.

## Hướng dẫn sử dụng

1. Đăng nhập bằng Admin, mở `/admin/ai/knowledge`; lọc SKU/tên/loại trường, giữ trạng thái DRAFT.
2. Mở URL nguồn trong từng trường, đối chiếu nội dung, thị trường và thông tin sản phẩm. Đánh dấu “Tôi đã thực sự đối chiếu…” riêng cho trường đủ bằng chứng.
3. Chọn từng trường hoặc “Chọn tất cả bản nháp trên trang”. Bỏ chọn trường còn thiếu nguồn/mâu thuẫn. Chọn “Duyệt các trường đã đối chiếu”, bấm “Xem và xác nhận”.
4. Đọc lại danh sách ở trang xác nhận, đánh dấu xác nhận toàn bộ và bấm “Xác nhận duyệt”. Khi báo dữ liệu đã đổi, quay lại tải dữ liệu mới và đối chiếu lại.
5. Để từ chối, chọn các DRAFT cần loại, chọn “Từ chối các trường đã chọn”, đọc danh sách và xác nhận. Không cần tự đánh dấu đã kiểm chứng để từ chối.
6. Xem “Tiến độ đồng bộ RAG”. Lọc FAILED để xem lỗi và dùng “Đồng bộ lại sản phẩm” khi đã xử lý nguyên nhân. READY có nghĩa worker xử lý xong, không thay cho việc kiểm chứng nội dung của Admin.

## File thay đổi

- `AGENTS.md`, `docs/DECISIONS.md`, `docs/03-roadmap-and-team.md`: đường dẫn hiện hành, quyết định theo task, tiến độ và giới hạn bàn giao.
- `src/main/java/com/beautyshop/dto/DuyetKienThuc_Form.java`: binding/validation lựa chọn, tối đa 50 trường.
- `src/main/java/com/beautyshop/controller/admin/AdminKienThuc_Controller.java`: lọc, nhóm, phân trang, xác nhận hai bước và token gắn session.
- `src/main/java/com/beautyshop/service/KienThucSanPham_Service.java`: điều kiện bằng chứng, snapshot, transaction duyệt/từ chối, audit và queue theo sản phẩm.
- `src/main/java/com/beautyshop/service/SuKienQuanTri_Service.java`: hai loại hành động audit kiến thức.
- `src/main/resources/templates/admin/chat/knowledge.html`, `knowledge-confirm.html`: chọn trường, hiển thị nguồn/trạng thái, xác nhận và lọc job.
- `src/main/resources/static/css/ai-knowledge.css`, `src/main/resources/static/js/ai-knowledge.js`: bố cục responsive, focus, chọn cả trang và bộ đếm; không tự tick kiểm chứng.
- `src/test/java/com/beautyshop/service/KienThucBulkRulesTest.java`, `KienThucBulkSecurityTest.java`, `KienThucBulkMariaDbTest.java`: quy tắc, bảo vệ service và fixture MariaDB/HTTP.
- `src/test/java/com/beautyshop/service/KienThucMariaDbTest.java`, `ShoppingAdvisorMariaDbTest.java`: cập nhật fixture regression sang hợp đồng duyệt có snapshot và tài khoản fixture Admin.
- Báo cáo này và `docs/qa/AI-KNOWLEDGE-BULK-01/`: script, cấu hình cache cục bộ, kết quả kiểm chứng và nội dung Draft PR chuẩn bị sẵn.

## Kiểm thử và bằng chứng

Kết quả cuối được ghi trong [verification.json](../qa/AI-KNOWLEDGE-BULK-01/verification.json). Maven test phát hiện **589 ca, 368 thực thi thành công, 221 bỏ qua theo điều kiện, 0 failure/error**; xem [full-tests.txt](../qa/AI-KNOWLEDGE-BULK-01/full-tests.txt). Hai regression cũ chạy bổ sung đạt **2/2** trên QA riêng, xem [regression-tests.txt](../qa/AI-KNOWLEDGE-BULK-01/regression-tests.txt). `mvn -DskipTests package` đạt BUILD SUCCESS, xem [package-tests.txt](../qa/AI-KNOWLEDGE-BULK-01/package-tests.txt); JAR ở `target/qa-ai-knowledge-bulk-01/beautyshop-0.0.1-SNAPSHOT.jar`, SHA-256 trong JSON. `git diff --check` và `node --check src/main/resources/static/js/ai-knowledge.js` đều thành công.

Lượt tập trung đầu tiên đạt 36/36; bộ test mới sau bổ sung có **40 ca** nằm trong suite đầy đủ: 21 quy tắc, 1 bảo vệ service, 18 MariaDB/MockMvc. Các ca bao gồm token/CSRF/quyền, CSV trùng chỉ tạo DRAFT, nhiều SKU, nhiều sản phẩm, queue một lần, hai reviewer đồng thời, snapshot cũ, supersede, reject, request lặp và rollback sau khi đã ghi. Bảy test cũ ban đầu bị lỗi do temp ngoài workspace; sau cấu hình JVM startup dùng thư mục tạm trong repo, chạy lại riêng đạt 7/7 rồi suite đầy đủ đạt như trên. Không sửa test cũ để bỏ qua lỗi môi trường.

Database ghi cho test mới được cố định trước Flyway là `qa_ai_knowledge_bulk_01_20261203`; regression cũ chạy trên `qa_data_ai02_bulk_20261203`. Cả hai là schema QA riêng trên MariaDB 12.2.2; không sao chép dữ liệu demo. V27 chạy nguyên bản trên schema QA mới. Provider AI được mô phỏng ở regression worker; không gọi OpenAI thật để xác minh nghiệp vụ duyệt.

Các lệnh Maven dùng Java 21, POM tạm ngay gốc repository chỉ đổi output sang `target/qa-ai-knowledge-bulk-01`; source vẫn là dự án chính. Không đè `target/classes` đang có. Cache dependency và thư mục tạm đều ở trong `target/`; không lưu bằng chứng ngoài project. POM tạm được xóa khi script kết thúc.

Chạy lại từ gốc repo với DB_USER/DB_PASSWORD trong môi trường (không ghi vào log):

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File docs/qa/AI-KNOWLEDGE-BULK-01/verify.ps1 -Mode Full
powershell -NoProfile -ExecutionPolicy Bypass -File docs/qa/AI-KNOWLEDGE-BULK-01/verify.ps1 -Mode Regression
powershell -NoProfile -ExecutionPolicy Bypass -File docs/qa/AI-KNOWLEDGE-BULK-01/verify.ps1 -Mode Package
```

Trong môi trường phiên này thêm `-CacheSettings docs/qa/AI-KNOWLEDGE-BULK-01/maven-cache-settings.xml` để chỉ đọc dependency đã cài và cache lại trong workspace; không dùng mạng. Có thể đổi JavaHome/MariaDbClient theo máy. Script từ chối thiếu credentials và không nhận tên database thật làm tham số.

## Giới hạn bàn giao

- Chưa có QA trực quan bằng trình duyệt: Browser runtime không tìm được browser và danh sách browser rỗng. HTML/Thymeleaf, binding và hành vi HTTP đã kiểm bằng MockMvc; chưa có ảnh chụp desktop/mobile hoặc kiểm chứng thực tế bằng bàn phím/thiết bị hỗ trợ.
- Không tự đối chiếu trang hãng hoặc duyệt dữ liệu thật. Checkbox là attestation của Admin; cần vận hành thực tế để xác nhận nguồn và giải quyết mâu thuẫn ngữ nghĩa.
- 221 ca có điều kiện chưa chạy không được tính là PASS. Regression worker bổ sung dùng vector JSON và provider mô phỏng; chưa chạy lại native vector và chưa kiểm embedding/OpenAI thật.
- Không deploy/restart demo. Không đổi Flyway, ảnh, CSV demo, giá/tồn/SKU hoặc lịch sử thật. Các kết quả test ghi chỉ thuộc QA; không lấy chúng làm bằng chứng đã nghiệm thu nội dung thật.
- `.git` của phiên chỉ có quyền đọc: tạo branch bị từ chối ghi lock ref. Không commit lên main. Chưa thể commit/push hoặc tạo Draft PR; kiểm tra GitHub cũng bị chặn kết nối. Nội dung Draft PR nằm trong `docs/qa/AI-KNOWLEDGE-BULK-01/draft-pr-body.md`. Không merge.
- Các file local có từ trước được giữ nguyên: `.v17-checkout/`, `docs/prompts/NangCap/`, `docs/qa/OPENAI-06/verification.txt`, các thư mục/báo cáo/ảnh `SYNC-GITHUB-MAIN`. Không đưa chúng vào phạm vi commit task.
