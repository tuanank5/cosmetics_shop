# 13-AI-HISTORY · Triển khai và QA local

**LOCAL_QA_PASS · IN_PROGRESS · 9/19 DONE.** Owner duyệt AI-HISTORY-D8 và D9 ngày 29/11/2026. D10 tiếp tục ngoài phạm vi. Baseline `4d56db36a42e39973304528ca9bd6c598b8f6137`, branch `feat/customer-chat-history`. Candidate gồm thay đổi chưa commit trên baseline. [Quyết định](../DECISIONS.md) · [Nguồn đã test](../qa/AI-HISTORY/source.json) · [Manifest Git](../qa/AI-HISTORY/manifest.sha256)

## AI-HISTORY-F1 · Đã đóng trên fixture

Khi chưa cấu hình, giao diện lưu và worker dọn đều tắt. Operator có thể tiếp tục dọn theo D8–D9 khi ngừng ghi mới. Bật một trong hai cờ cần tên DB ledger độc lập và UUID collection biên nhận do operator xác minh. Runtime từ chối thao tác khi không khớp danh tính, kiểm unique index và TTL đã có, không tự tạo ledger hay sửa TTL. Diễn tập cutover kiểm pin sai bị chặn trước khi thay đổi dữ liệu phục hồi, rồi dùng ledger đã xác minh để đối soát hai lần. [Cấu hình và điều kiện cutover](../deployment/ai-history-restore.md)

## Chức năng đã triển khai

- Customer chọn tạo cuộc từ /chat hoặc danh sách lịch sử, gửi câu hỏi trong cuộc, xem lại theo cursor và xác nhận xóa bằng form CSRF. Mỗi cuộc tối đa 32 lượt. Form chat thông thường vẫn dùng được cho Guest. Dữ liệu từ model chỉ gồm phần văn bản đã hiển thị và qua guard lưu trữ. Thời điểm hỏi lấy khi nhận HTTP, thời điểm trả lời lấy trước khi bàn giao cho worker ghi. Không lưu prompt, vector hoặc nội dung từ chối. Khi Mongo chậm, hai worker ghi độc lập có hạn chờ 250 ms; UI báo trạng thái chưa xác nhận nếu chưa có ACK.
- Mọi truy vấn hội thoại lọc maNguoiDung từ principal. Mã cuộc ObjectId tạo trên server. Cursor/key được ký và ràng buộc với phiên, owner và phạm vi thao tác. Chỉ Customer đăng nhập hợp lệ có giao diện lưu/xem/xóa. Admin xem số liệu dọn tổng hợp. Xem lịch sử không đưa tin cũ tới TuVan_Service, embedding hay chat provider.
- Mongo standalone dùng header, 32 slot cố định, unique index owner/cuộc/seq và owner/cuộc/key (partial). Header có một pending. Publish bằng CAS trên state/version/key, worker chỉ cập nhật slot có sẵn. Xóa tăng version và chặn ngay trước khi ACK với biên nhận ở DB ledger tách riêng. Schema hiện hành dùng version và ID cuộc không tái sử dụng làm hàng rào cho writer trễ. Mỗi trang tối đa 10 lượt hoặc 10 cuộc. API lọc từng tin theo end tại biên đọc.
- Worker dọn theo lô, đối soát maxEnd theo tin đã công bố còn hạn, ghi số lỗi/backlog và cảnh báo khi quét thấy công việc trễ 24 giờ. Runtime dùng hai collection lịch sử, một collection biên nhận ở namespace riêng và tài khoản SQL hiện có. Cờ đóng giao diện/ghi độc lập với dọn dữ liệu. Không cần migration SQL mới. [Vận hành và restore](../deployment/ai-history-restore.md)

## Gate trên source bàn giao

| Gate | Kết quả |
|---|---|
| Maven mặc định, JDK 21 | 264 PASS, 0 FAIL, 147 SKIP theo điều kiện môi trường |
| Integration chọn lọc | 43 PASS, 0 FAIL, 0 SKIP. Có 13 test ứng dụng AI-HISTORY, MariaDB mới, MongoDB 6.0.8 standalone thật, Flyway V1–V11 và Hibernate validate |
| Đối chiếu không đếm lặp | 8 lượt PASS xuất hiện ở cả hai gate. **299 lượt PASS riêng biệt**, tương ứng **222 phương thức Java**. Còn **114 phương thức chưa chạy** sau đối chiếu cả hai gate. Danh sách tên trong verification |
| WebKit | Customer desktop/mobile, CSRF qua SSR, gửi/xem/xóa, cursor, Back/Forward và lỗi tải khi tắt Mongo. AUTH/ACCOUNT và AI-OPS WebKit nằm trong các phương thức integration. Không cộng thêm lượt |
| Restore | Dump BSON + metadata thật, kiểm SHA, restore namespace mới, áp ledger/expiry hai lần. 3 cuộc tổng hợp, còn 1 cuộc hợp lệ. Cuộc xóa không ghi lại được |
| Package | Maven package -DskipTests đạt. Các test đã tính ở hai gate trước |

[Ma trận H01–H12](../qa/AI-HISTORY/acceptance.md) · [Kết quả chi tiết](../qa/AI-HISTORY/verification.json) · [Browser/schema](../qa/AI-HISTORY/final/browser-schema.log) · [Đối soát restore](../qa/AI-HISTORY/final/restore.log) · [Package](../qa/AI-HISTORY/final/package.log)

## Finding và giới hạn

WebKit tái hiện liên kết cuộc nằm trong aside bị CSS ẩn ở mobile. Đã chuyển các thao tác lịch sử vào panel dùng ở cả hai viewport, chạy lại hành trình. Diễn tập restore phát hiện driver tạo partial index bằng mã BSON 2 cho string và mongosh sử dụng cursor cần duyệt bằng hasNext/next. Đã sửa script, chạy lại trên BSON thật. Sửa runner JDK 21 và cách PowerShell thu stderr của Maven. Test sửa metadata dẫn xuất và ghi sau xóa đã chạy trên store Java.

Chín file chuẩn bị gốc còn trong checkout prep. Kết quả 10 phép kiểm storage và 30 lượt baseline ở lượt chuẩn bị được lưu làm lịch sử, không cộng vào tổng trên. Manual UAT, production, provider thật, EXPLAIN ở quy mô production, diễn tập hạ tầng backup độc lập và đo SLA liên tục 24 giờ còn NOT RUN. Guard theo mẫu không bảo đảm nhận biết mọi dữ liệu cá nhân trong văn bản tự do. Production cần quyền tối thiểu, mã hóa backup, giám sát vòng quét và xác nhận ledger bao phủ mọi backup còn được phục hồi. Gói BACKUP chịu trách nhiệm ký manifest, thực thi vòng đời bản sao 30 ngày và kiểm soát cutover. Owner nghiệm thu trong AI-HISTORY-FINAL.

---

## Hồ sơ chuẩn bị trước phê duyệt

Phần dưới ghi lại thiết kế tại baseline, các tham số đề nghị và trạng thái lúc chuẩn bị. Các giá trị triển khai, kết quả và quyết định hiện hành ở phần trên.

**PREPARATION_COMPLETE / BLOCKED_OWNER đối với ghi dữ liệu thật.** Baseline `4d56db36a42e39973304528ca9bd6c598b8f6137`, tree `dd04e9cfda82b524db472b785c0c4ccf2afef313`, branch `prep/ai-history`. Tiến độ 9/19 DONE. D46 và D48 cho phép thiết kế lịch sử riêng theo Customer trên MongoDB. Mục 8–9 vẫn là đề xuất. [Phiếu quyết định trình owner](AI-HISTORY-owner-decisions-proposal.md)

## Source và điểm nối

| Điểm trong source | Hành vi trên baseline |
|---|---|
| `controller/TuVan_Controller.java`, `dto/TuVan_Form.java`, `templates/chat/index.html` | GET lấy CSRF và dựng form. POST qua validation, hạn 6/phút/phiên và 30/phút/tiến trình rồi gọi `hoi`. Chỉ câu trả lời có `tuChoi=false` mới cho hiển thị lại câu hỏi. Session của controller giữ bộ đếm. Chưa có route đọc/xóa lịch sử. |
| `service/NoiDungTuVan.java`, `TuVan_Service.java`, `KhoTriThuc_Service.java` | Guard tối đa 500 ký tự chặn trước embedding. Khi AI tắt, thiếu chỉ mục hoặc provider lỗi, luồng hiện hành có thể trả FAQ. RAG chọn đoạn từ nguồn đã lọc và đọc lại giá/tồn theo SKU. `TraLoi` là đầu ra hiển thị. |
| `security/Security_Config.java`, `PhienNguoiDung`, `TrangThaiTaiKhoan_Filter` | GET/POST `/chat` công khai, CSRF cho POST. `/account/**` cần CUSTOMER. Login mật khẩu và OAuth đều cho principal có `getMaNguoiDung()`. Username là email và có thể thay đổi. Phiên chịu kiểm phiên bản xác thực và tình trạng tài khoản. |
| `repository/MongoDanhGia_Store.java`, `review/MongoDanhGia_Config.java` | Review dùng MongoTemplate, index và kiểm tra khi phục hồi. `spring.data.mongodb.uri` đọc `MONGODB_URI`. Timeout chọn server/kết nối/đọc là 2/2/5 giây. Harness ACCOUNT tạo MariaDB riêng; AI-OPS có HTTP mock, WebKit và mẫu khởi động Mongo loopback. [Runbook Mongo](../deployment/07-mongodb-danh-gia.md) |

## Hai collection đề nghị

Mọi thao tác dùng owner BSON Int64 từ principal MariaDB còn hiệu lực. Insert/bulk insert gắn owner từ server. Đọc, update, delete, CAS và dọn theo lô đều lọc owner + ID cuộc. Danh sách lọc owner. Worker nhận cặp owner/cuộc từ job nội bộ và giữ cặp đó đến từng lệnh. Hai collection có schema version riêng. Không tạo FK, bảng SQL, thay đổi collection/index `danh_gia` hoặc lưu bản sao transcript ở Redis, session, audit, metrics hay log.

| Collection | Document và index |
|---|---|
| `cuoc_tu_van` | Header có `maNguoiDung, maCuoc, state, epoch, version, createdAt, last, maxExpiresAt`. ID cuộc do server sinh. `last` là thứ tự cuối đã công bố. Header có tối đa một `pending` chứa key, thứ tự và cặp tin đã kiểm; không lưu mảng transcript hoặc tiêu đề sinh từ câu hỏi. Unique `(maNguoiDung,maCuoc)`, index danh sách `(maNguoiDung,state,createdAt DESC,maCuoc DESC)`. |
| `luot_tu_van` | Mỗi slot có owner, ID cuộc, epoch, seq và tối đa hai tin `q,a`. Mỗi tin có `text,at,end` riêng. Đề nghị 32 lượt/cuộc, 500 ký tự/câu hỏi, 4096 ký tự/câu trả lời và 32 KiB BSON/document kể cả header. Validate kiểu, kích thước UTF-8 và danh sách trường tại app/Mongo. Cuộc đầy thì tạo cuộc mới bằng thao tác riêng. Vượt giới hạn lưu thì trả nguyên câu trả lời đã duyệt cùng trạng thái chưa lưu. |
| Khóa và dọn | Unique `(maNguoiDung,maCuoc,seq DESC)` phục vụ paging. Unique partial `(maNguoiDung,maCuoc,key)` cho key kiểu string, để các slot trống cùng tồn tại. Đánh giá thêm index cho `q.end` và `a.end` bằng explain/tải mẫu. TTL toàn document sẽ xóa cả tin còn hạn khi hai mốc khác nhau. |

**Đọc và phân trang.** Đề nghị GET dưới `/account/chat-history` và `/{maCuoc}`; HTTP no-store. Danh sách sắp theo khóa bất biến `(createdAt,maCuoc)`. Chi tiết sắp `seq DESC`, chốt `last` làm trần trang đầu, trang sau dùng `seq < before`. Mặc định 20, tối đa 32, lấy thêm một dòng để quyết định còn trang. Cursor ký HMAC và ràng buộc owner, phạm vi, epoch, trần, khóa cuối, phiên bản và hạn dùng. Đối chiếu principal kể cả khi chữ ký đúng. Cursor sai trả 400; cuộc sai chủ/đã xóa trả 404. Kiểm lại header ACTIVE/epoch và hạn từng tin trước khi trả. Danh sách chỉ hiện cuộc có tin đã công bố còn hạn. Nếu metadata dẫn xuất cũ, tiếp tục quét từ khóa cuối đã xét. Response đã truyền cho người dùng trước điểm xóa không thể thu hồi.

**Quyền và provider.** Service chỉ nhận Customer còn hiệu lực; từ chối Admin kể cả khi principal có cả hai role. Bỏ qua owner từ form, email hoặc URL. POST xóa kiểm CSRF và owner trong điều kiện update. Guest/Admin trên `/chat` giữ hành vi hiện tại. Lịch sử chỉ nhận văn bản sau validation, rate limit, guard và kiểm lại mọi trường định lưu. Lượt bị từ chối tạo 0 lần ghi, kể cả metadata rỗng. Trang xem/xóa chỉ gọi store, DTO dùng riêng và escape văn bản. D10 ngoài phạm vi. Không chuyển transcript vào RAG/Ollama, không gọi provider khi xem lại.

## Giao thức standalone đề nghị

1. **Khởi tạo.** Tạo header CREATING và 32 slot rỗng với owner/ID/epoch. Kiểm đủ slot đúng schema trước CAS sang ACTIVE. Chi phí 32 document rỗng/cuộc cho phép worker sau này chỉ cập nhật slot tồn tại, không upsert nội dung. Tạo mới có key riêng và ID server cấp, repair chỉ khi còn đúng thế hệ. Giới hạn tạo cuộc theo owner, dọn orphan rỗng sau crash và đo tải trước production.
2. **Reserve.** Server cấp key cho form, ký ràng buộc owner/cuộc/epoch và hạn ngắn (đề nghị 10 phút). Sau khi có câu trả lời đủ điều kiện, đọc ACTIVE/version rồi tra key đã công bố. Cùng key phải so khớp HMAC có khóa của dữ liệu yêu cầu chuẩn hóa để phát hiện đổi payload; không ghi raw text vào log. Nếu đã commit, trả trạng thái cũ sau kiểm expiry. Cùng key đang pending thì tiếp tục lượt cũ; key khác đang pending nhận bận hoặc đợi ngắn. CAS bằng owner + cuộc + ACTIVE + epoch + version + pending trống, ghi một cặp tin và hai thời điểm bất biến vào header, có journal ACK. Gửi lại cùng POST có thể gọi model thêm trước bước lưu; idempotency ở đây bảo vệ số lượt lưu.
3. **Công bố.** Chép pending vào đúng slot trống bằng update không upsert. Nếu mất ACK, đọc lại key/seq; khác key thì dừng ghi và đối soát. CAS cuối theo owner/state/epoch/version/key để đặt last, cập nhật hạn hiển thị và xóa pending. Đây là điểm từ đó lượt xuất hiện khi đọc. Dừng sau reserve thì header đủ dữ liệu để tiếp tục; dừng sau chép thì slot vẫn ẩn; mất response sau commit thì trả replay. Cạnh tranh sau khi tra key bị chắn bằng version. Không cấp lại seq, không kéo dài hạn hoặc tạo key mới khi retry muộn.
4. **Mongo chậm/lỗi.** Cô lập I/O history khỏi worker RAG bằng executor/hàng đợi hữu hạn, circuit breaker riêng và ngân sách chờ ngắn (đề nghị 150 ms, cần benchmark). Customer vẫn nhận nguyên `TraLoi`. Nếu timeout sau gửi, hiện “Chưa xác nhận đã lưu”. Nếu không gửi được, hiện “Chưa lưu lịch sử”. Không báo thành công khi chỉ enqueue. Trang đọc lỗi có trạng thái thử lại, phân biệt với danh sách rỗng. Không bật ghi dự phòng ngoài Mongo, thay đổi timeout của review hoặc chặn startup/luồng Guest vì history mất kết nối.
5. **Hết hạn.** Chỉ hiển thị từng tin có `end > now`; dùng giờ UTC server và mốc gốc cho cả API, render, retry và repair. Batch xóa nội dung hết hạn trong pending và slot bằng điều kiện theo từng tin. Khi chép pending, lọc theo giờ database ngay tại thao tác ghi để worker trễ không chép lại tin quá hạn. Giữ biên nhận key/seq trong cửa sổ replay. Khi không còn tin/việc đang chờ, dọn slot rỗng và header theo giao thức đóng cuộc.
6. **Xóa trong lúc ghi.** Đổi ACTIVE → DELETING bằng CAS, tăng epoch và xóa pending. Từ đây reserve và publish mới thất bại, đọc/cursor cũ cũng bị chặn. Worker đã giữ pending **trước điểm chặn** có thể chép vào slot cũ trong lúc dọn, nhưng không thể công bố lượt. Dọn từng lô theo owner/cuộc/thế hệ cũ, xác nhận hết slot rồi xóa header. Worker trễ sau xóa chỉ update được 0 dòng. Append/retry không có quyền tái tạo cuộc. Điều kiện ghi biên nhận độc lập trước khi xác nhận với Customer, đóng namespace restore và đối chiếu tombstone sau snapshot ở [đề xuất mục 9](AI-HISTORY-owner-decisions-proposal.md).

## Kết quả kiểm tra trên baseline

| Phạm vi | Đã chạy | Còn cần kiểm |
|---|---|---|
| MongoDB 6.0.8 standalone trên loopback | 10/10 phép kiểm đạt. Hai owner tổng hợp, unique key, giới hạn chiều dài, cursor, hết hạn từng tin, dừng và mở lại Mongo giữa hai bước ghi, worker ghi muộn khi xóa. | Tải thực, hai instance đồng thời, header đầy, cleanup sau sự cố kéo dài và phục hồi backup. |
| Ứng dụng JDK 21 và MariaDB fixture | 30 lượt PASS qua 6 suite, 0 lỗi và 0 skip. Có 28 phương thức Java, hai phương thức chạy hai bộ tham số. Bốn lượt có WebKit đã tính trong tổng. | H01–H12 ở test plan đều NOT RUN cho tính năng mới. Cần đo độ trễ, số call và kết quả lưu thật qua HTTP khi Mongo ngừng phục vụ. |

Khi nối worker dọn, cần có danh sách công việc bền vững theo owner và cuộc, có thể xây lại từ danh sách ID tài khoản tin cậy rồi quét index từng owner theo cursor. Giữ định danh owner đã đóng tài khoản đến khi hoàn tất dọn. Tránh để mất một lần lên lịch đồng nghĩa giữ nội dung hết hạn vô thời hạn. Đo số việc trễ và tuổi tin quá hạn, không xuất nội dung. Cần kiểm riêng khả năng worker phục hồi backlog.

## File dự kiến sau phê duyệt

| Phạm vi | File/lớp và consumer dự kiến |
|---|---|
| Dữ liệu | Hai model `CuocTuVan_Document`, `LuotTuVan_Document` dưới `src/main/java/com/beautyshop/model/`. Store riêng dưới `repository/`, service lịch sử và worker retention/repair dưới `service/`. Kiểm index riêng theo collection. |
| HTTP/UI | DTO cursor, form và view model riêng. Controller Customer cho list/detail/delete, điểm nối lưu ở `TuVan_Controller` sau kết quả. Link theo role trong `templates/chat/index.html`, trang danh sách/chi tiết/confirm SSR. Tận dụng `PhienNguoiDung`, matcher `/account/**` và CSRF hiện hành. `TuVan_Service`, `RagProvider` và dashboard Admin không cần đọc kho này. |
| Vận hành và QA | Cờ history mặc định tắt, executor/timeout riêng; runbook Mongo/backup và manifest BSON/index mở rộng sau khi duyệt. Test method security, Mongo standalone, MockMvc và WebKit trong `src/test`, runner ở `docs/qa/AI-HISTORY/`. Không cần Flyway. |

**Bàn giao.** Phần độc lập đã có fixture chỉ nhận marker tổng hợp và regression trên ứng dụng baseline. Chưa có đường ghi/đọc lịch sử Customer mới trong ứng dụng. Sau khi owner chốt mục 8–9, tiếp tục từ checkout này với các ca còn NOT RUN, gồm cả restore và phân quyền đầu cuối. [Kết quả máy đọc](../qa/AI-HISTORY/verification.json) · [Test plan](../qa/AI-HISTORY/test-plan.md)
