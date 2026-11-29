# 13-AI-HISTORY · Kế hoạch kiểm thử

Baseline `4d56db36a42e39973304528ca9bd6c598b8f6137`. Dùng marker tổng hợp, hai principal Customer A/B có ID khác nhau, một Guest và một Admin. Tại thời điểm chuẩn bị, các ca dưới “ứng dụng sau phê duyệt” đều **NOT RUN**, chờ quyết định mục 8–9.

**Bản kế hoạch gốc.** Các trạng thái NOT RUN trong bảng dưới được lập trước khi owner phê duyệt ngày 29/11/2026. Kết quả trên source triển khai nằm trong [ma trận H01–H12](acceptance.md) và [verification.json](verification.json).

## Bằng chứng chạy được ở giai đoạn chuẩn bị

| Phép kiểm | Kết quả và ranh giới bằng chứng |
|---|---|
| S01, S09 | PASS. Standalone thật tạo index và 32 slot/cuộc. Mongo từ chối câu hỏi 501 và câu trả lời 4097 ký tự với mã 121. |
| S02, S03 | PASS. Cùng key chỉ công bố một lượt. Unique index chặn ghi nữa với mã 11000. B không đọc, giữ chỗ hay đánh dấu xóa được cuộc của A. B dùng lại chuỗi key cho chính cuộc của B được. Fixture trực tiếp dùng BSON Int64, chưa đi qua Spring Security. |
| S04, S07a, S07b | PASS. Sau khi chép slot nhưng chưa công bố, lượt vẫn ẩn. Dừng tiến trình Mongo, kiểm cổng thực sự mất kết nối, mở lại cùng dbpath, hoàn tất pending, replay vẫn chỉ có một lượt. |
| S05, S06 | PASS. Hai lượt cùng mốc thời gian đọc qua hai trang theo seq. Đúng biên 90 ngày, câu hỏi bị ẩn trước khi dọn, câu trả lời còn hiển thị trong 1 giây tiếp theo. Dọn một phần không làm mất câu trả lời còn hạn. |
| S08 | PASS. Giữ một bản pending cũ rồi xen thao tác đánh dấu xóa, ghi, công bố và dọn từng lô. Bản chép muộn không xuất hiện, worker trễ sau khi dọn không tạo lại slot. Cuộc của B vẫn đọc được. Đây là lịch xen thao tác xác định. |
| Regression baseline | PASS 30 lượt test qua 6 suite (28 phương thức Java, gồm hai phương thức chạy hai bộ tham số) trên MariaDB riêng, HTTP provider mock khi cần và WebKit trong các phương thức tương ứng. Bao gồm guard, FAQ, RAG, metrics, AUTH/ACCOUNT, reindex và luồng chat. Kiểm tra tên từng phương thức trong verification. Các lượt WebKit đã nằm trong 30. |

[Log Mongo](standalone.json) · [Log Maven](baseline/integration.txt) · [Danh sách phương thức, revision và hash](verification.json)

## Ma trận ứng dụng sau phê duyệt

| ID | Gate và fixture | Assertion cần lưu bằng chứng |
|---|---|---|
| H01 | Customer A/B đăng nhập mật khẩu và OAuth. A tạo cuộc, B thử list/detail/trang sau, append và delete cùng ID, gửi cả owner khác từ client. | Query mỗi thao tác có owner từ principal. Không lộ cuộc A, phản hồi sai chủ giống ID vắng, trước/sau số tin và trạng thái A giống nhau. A đổi email vẫn thấy đúng lịch sử. Session đã thu hồi không truy cập được. |
| H02 | Guest, Admin, principal có hai role. GET list/detail và POST có/thiếu CSRF. | Guest chat vẫn dùng được, có 0 bản ghi Guest. Admin chỉ có metrics tổng hợp, không có link/API/export xem transcript. Dữ liệu owner không có trong HTML/JSON Admin. POST thiếu CSRF không sửa Mongo. Kiểm ở cả matcher và service. |
| H03 | Câu hợp lệ, bị guard từ chối, validation quá dài, OTP/token giả, rate limit và nguồn FAQ bị loại. | So sánh delta số header, slot có nội dung, pending và số call theo loại. Mỗi request bị từ chối có 0 ghi/0 call. Với nguồn FAQ bị loại, kiểm riêng marker của nguồn không vào provider hay bản ghi. Với các marker PII thử nghiệm, kiểm không lưu PII, credential, prompt, nguồn nội bộ hoặc đầu ra bị chặn. Kiểm log, session, metrics, Mongo và HTML. |
| H04 | Cùng key gửi đồng thời từ hai worker, mất ACK sau reserve/copy/publish, thay payload hoặc phát lại sau expiry. | Một cặp tin, mốc tạo/hết hạn ban đầu giữ nguyên, key khác hợp lệ vẫn có lượt riêng. Key sai owner/cuộc/epoch/chữ ký hoặc đổi payload không thể đọc hay sửa lượt cũ. So số call provider riêng với số lượt lưu. |
| H05 | Tắt Mongo trước submit, sau từng bước ghi, ngắt mạng và phục hồi. Cho executor đầy và thử đồng thời Guest/Customer. | Giữ câu trả lời và FAQ, thời gian trả trong ngân sách đã chốt. UI phân biệt chưa lưu/chưa xác nhận, tải lỗi/thực sự rỗng. Không cản review hoặc bootstrap. Sau mở lại chỉ hoàn tất pending hợp lệ. Không có lịch sử dự phòng trong SQL, Redis hoặc log. |
| H06 | Xóa lặp, đọc trang 2 hoặc ghi đồng thời từ 2 instance; tiến trình dừng trước và sau ghi biên nhận, sau đánh dấu, giữa các lô. | Sau DELETING, cursor và retry cũ không đọc/ghi được. ACK chỉ khi đã tạo biên nhận bền và chặn truy cập. Trước ACK có thể gửi lại thao tác. Hết lô không còn tin, pending, metadata đọc được. Customer B không bị tác động. |
| H07 | 0, 1, 20, 21, 32 và 33 lượt, cùng timestamp, chèn giữa hai trang. Cursor sửa, tái dùng chéo owner, hết hạn. | Thứ tự ổn định, không lặp/bỏ tin đã công bố trong biên trang. Cursor gắn owner + epoch + trần. Kiểm danh sách và chi tiết. Check explain và examined keys/docs trên dữ liệu mẫu, giới hạn hàng và BSON header/slot 32 KiB. Kiểm Unicode dài, 500/501, 4096/4097 và escape HTML. |
| H08 | Đồng hồ điều khiển tại biên expiry −1 ms, đúng biên, +1 ms cho từng phía. Tạm dừng dọn, ngắt/retry từng lô, sửa pending cũ. | API, list, SSR, replay và cache đều ẩn đúng tin trước dọn. Không gia hạn vì đọc, ghi tiếp, repair hoặc restore. Dọn hết bản sao trong header/slot mà không mất tin chưa hết hạn. Theo dõi backlog/SLA bằng metadata. |
| H09 | WebKit desktop/mobile, JS bật/tắt. Xem history rỗng, có dữ liệu, unavailable, hết hạn và đang xóa. Back/Forward, tải thêm, focus, logout rồi Back. | Không lẫn lỗi với rỗng. Có thao tác thử lại, kết quả xóa và thông báo lưu rõ ràng, no-store trên response riêng tư. Không lộ lịch sử cho session sau. Manual accessibility/UAT ghi riêng. |
| H10 | Đếm request mock HTTP và chụp snapshot metrics trước/sau list/detail/paging/refresh/delete rồi gửi một câu mới. | Mỗi lượt xem tạo 0 query embedding, 0 index embedding, 0 chat call. Payload của câu mới không có marker của cuộc trước. D10 ngoài phạm vi. Guest FAQ, D35, D41 và Admin reindex/AUDIT có kết quả như baseline. |
| H11 | Tạo snapshot, xóa cuộc, cho từng tin còn lại hết hạn, restore bản cũ sang namespace cách ly. Thử thiếu journal hoặc sai mapping chủ SQL. | Trước mở đọc/ghi phải có manifest BSON và index đúng, đủ biên nhận xóa sau snapshot. Không hồi sinh nội dung, không giao cuộc cho ID tái dùng. Thiếu điều kiện thì giữ cách ly. Kiểm quyền backup, hạn archive và nhật ký truy cập đã che nội dung. |
| H12 | Cờ ghi tắt/bật và rollback khi có dữ liệu. Kiểm SQL migration, review Mongo, runner JDK 21 và màn thực tế. | Khi tắt không tạo hội thoại. Khi rollback vẫn dọn đúng hạn và giữ quyền riêng tư. Chạy Maven test/package, integration Mongo/MariaDB, WebKit, review backup rồi ghi PASS/FAIL/SKIP theo kết quả từng gate. |

## Chạy lại đúng phạm vi

Từ checkout chuẩn bị trên Windows, dùng `python docs/qa/AI-HISTORY/run-fixture.py` với `mongod.exe` và `mongosh.exe` trong PATH. Có thể chọn cổng trống qua `AI_HISTORY_FIXTURE_PORT`. Runner tự tạo dbpath và DB riêng dưới target, ghi bằng chứng JSON ra stdout khi các phase đều hoàn tất. Không dùng URI dịch vụ thật.

Regression dùng JDK 21, Maven offline có cache, MariaDB fixture, Playwright Core/WebKit đã cài. Tạo thư mục evidence mới trong project. Chạy harness `docs/qa/ACCOUNT/run-fixture.ps1` với `-Checkout`, `-MavenRepo`, `-PlaywrightCore`, `-EvidenceDirectory`, `-SkipMigration` và `-Suite` gồm sáu tên ở verification. Trỏ `AI_OPS_BROWSER` tới `docs/qa/AI-OPS/browser.cjs`. Harness chọn cổng MariaDB động, tắt mail và dùng URI Mongo không có dịch vụ. Raw XML ở target có thể chứa thuộc tính môi trường, chỉ xuất tên suite/method, kết quả và tổng số. Không đưa datadir hoặc toàn bộ system properties vào hồ sơ.

Chỉ định danh H01–H12 là gate nghiệm thu tương lai. Trong đợt chuẩn bị, manual UAT, tải production, diễn tập restore và provider thật đều **NOT RUN**. [Đề xuất owner](../../reviews/AI-HISTORY-owner-decisions-proposal.md)
