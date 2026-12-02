# Kiểm toán tinh giản BeautyShop

**Kết luận ngày 02/12/2026, baseline Git `16cb28d`.** Có thể dọn **hai import, một method không còn caller trong monolith và hai file giữ chỗ rỗng** mà không cần đổi schema hay quy tắc nghiệp vụ. **Chưa có bảng hoặc cột nào đủ bằng chứng để xóa ngay.** Phần đáng xem xét nhất là hai cột OAuth V6, một mốc thời gian giỏ và ba trường có thể suy ra từ mã đoạn vector. Các thay đổi này có điều kiện nghiệm thu khác nhau và nên được duyệt riêng.

## Hiện trạng đã kiểm kê

| Thước đo | Kết quả | Quy ước đếm |
|---|---:|---|
| Tệp Git của baseline | 3.664 | Đọc byte toàn bộ cây được theo dõi. Chỉ mục phân vùng gồm nguồn, scripts, CI, ảnh gốc, bằng chứng, prompts và tài liệu. Không dùng .env, dữ liệu runtime hay target làm mã nguồn. |
| Migration | 23 | 22 script mặc định, 1 script V22 riêng cho native vector. V5 là migration dữ liệu. |
| MariaDB do dự án khai báo | **57 bảng / 361 cột lõi** | **58 bảng / 374 cột** khi có native vector. Tách journal Flyway, 8 sequence, 8 trigger, 1 hàm. |
| Java main | **196 tệp, 416 kiểu, 1.398 method** | 186 class (gồm 11 class ẩn danh), 171 record, 35 enum, 24 interface. Đếm cây cú pháp bằng JDK 21. 191 constructor riêng; loại accessor và constructor do trình biên dịch tự sinh. |
| Java test | 98 tệp, 122 kiểu, 743 method | 109 class, 12 record, 1 annotation type. 5 constructor riêng. Method trong test bao gồm cả helper/fixture. |
| Persistence | 9 JPA entity, 1 mapped superclass, 1 lớp @Document | JDBC cho nhiều bảng nghiệp vụ. Mongo còn có 3 collection vận hành lịch sử/xóa ngoài collection đánh giá. |
| Giao diện web | 74 template, 12 CSS, 24 JS | Gồm fragment, trang lỗi và file vendor; không tính tệp license là JS. |
| Phân tích SQL | 1.135 literal, đoạn câu lệnh hoặc dòng script có dấu hiệu SQL | Bao gồm main, test, migration và script. Đây không phải số câu SQL riêng biệt hoặc số query đã thực thi. |

Kiến trúc hiện tại là monolith Java 21, Spring Boot 3.5.16, Spring MVC/Thymeleaf. SQL lưu giao dịch và chứng từ chính. MongoDB lưu nội dung review và lịch sử tư vấn. Quyết định chức năng gần nhất mở rộng thiết kế ban đầu cho nhiều provider, refund thực chi, đổi trả V21 và hỗ trợ V23. SRS, quyết định owner và migration được đọc cùng nhau khi có khác biệt với tài liệu cũ. Ví dụ D32 yêu cầu lưu bảng review SQL lịch sử, còn mục 04-AI cho phép native vector bên cạnh fallback. [POM](../../pom.xml) · [Quyết định](../DECISIONS.md) · [Phạm vi và điểm vào](tools/coverage.md)

## Phân loại 374 cột

| KEEP | UNUSED | REDUNDANT | INEFFECTIVE | OVERENGINEERED | INFRASTRUCTURE | UNCERTAIN |
|---:|---:|---:|---:|---:|---:|---:|
| 324 | 0 | 5 | 1 | 0 | 36 | 8 |

KEEP bao gồm cả khóa hoặc cột thực thi ràng buộc dù không có getter hay màn hình riêng. INFRASTRUCTURE bao gồm bằng chứng vận hành và lịch sử phải giữ. REDUNDANT xét khả năng biểu diễn cùng thông tin. INEFFECTIVE ở đây giới hạn ở tác động nghiệp vụ tìm thấy trong ứng dụng. OVERENGINEERED có một phát hiện ở bước serialize Java, không gán vào cột SQL. Phân loại thể hiện bằng chứng hiện có, không phải kết quả đo lưu lượng production. [Chi tiết theo cột](01_DATABASE_AUDIT.md) · [CSV đầy đủ](database_column_inventory.csv)

## Quyết định theo mức độ tác động

| Có thể làm sau phê duyệt | Lợi ích cụ thể | Điều kiện |
|---|---|---|
| Bỏ import ở Checkout_Controller:4 và BangChungDoiTra_Service:4 | Bớt 2 phụ thuộc tên không dùng | Compile và test checkout/upload |
| Bỏ ReturnStatus.buocTiepTheo:13 | Tránh duy trì một bảng chuyển trạng thái cũ song song với service kiểm định | Không có consumer của JAR bên ngoài; giữ enum, handler và quy tắc chuyển thật |
| Bỏ .gitkeep của static/img và static/js | Bớt 2 file rỗng khi các thư mục đã có tài nguyên được track | So entries JAR và asset URLs |
| Dùng lại chuỗi vector đã validate | Một lần chuyển đổi cho mỗi search thay vì hai lần | So kết quả và điều kiện từ chối vector lỗi |
| Xét riêng ScrollTrigger 3.15.1 | 44.694 byte JS đóng gói hiện chưa thấy loader trong main | Kiểm URL công khai, quyết định UI và hồ sơ license |
| Xét R1–R3 | Tối đa 3 cột lõi, thêm 3 cột ở native vector; có thể bớt một lệnh ghi mỗi lần thay đổi giỏ | Có bằng chứng lịch sử, đối soát external reader, rollback/restore và test hai cấu hình |

**Bắt buộc giữ** kiểm tra quyền và quyền sở hữu ở backend, CSRF/HMAC, thu hồi phiên, giao dịch COD, thứ tự khóa SKU/voucher, idempotency và đối soát MoMo; snapshot dòng đơn, sổ hoàn có chứng từ, lịch sử kiểm định, consent, audit và backup. Giữ review SQL theo D32, Mongo cho review hiện hành và ledger của lịch sử AI. Mã lô/hạn dùng trên SKU cũ vẫn được hiển thị ở PDP dù form mới không còn nhập hai trường này. [Đối chiếu dữ liệu](03_REDUNDANCY_AUDIT.md) · [Đánh giá thiết kế](04_OVERENGINEERING_AUDIT.md)

## Kiểm chứng và giới hạn

- `git status --short --branch` ban đầu chỉ có AGENTS.md đã sửa sẵn về đúng workspace. Quy tắc làm việc trong repository chính đã nằm ở đầu file. Công việc kiểm toán tạo tài liệu và công cụ trong docs/audit.
- `java docs/audit/tools/JavaInventory.java` phân tích cú pháp tất cả 294 file Java ở src. `node docs/audit/tools/coverage.cjs` kiểm kê Git và đối chiếu nội dung. `node docs/audit/tools/inventory.cjs` phân rã DDL, đối chiếu annotation và SQL. `verify.ps1` dùng bộ trích cột độc lập, so từng cặp bảng–cột và xác thực tệp/số dòng bằng chứng.
- Kiểm tĩnh đã qua với 58 bảng, 374 cột và 130 đường dẫn bằng chứng có thật trong CSV. Một literal có thể ghép thêm alias, projection, SELECT * hoặc fragment ở runtime. CSV tách bằng chứng trực tiếp khỏi tham chiếu chưa phân giải. Màn hình của một nghiệp vụ không tự chứng minh từng cột của bảng đó được render.
- Đã thử `mvn -o -B test` và `mvn -o -B -DskipTests package` với cache offline. Lần chạy cuối dừng ở **testCompile**, khi javac không truy cập được JAR phụ thuộc; JUnit chưa chạy và chưa xác nhận đóng gói thành công. MariaDB và MongoDB dạng Windows service báo Stopped. Không chạy migration, checkout, gateway hay restore trên database thật trong kiểm toán này. Log trước đây trong docs/qa chỉ cung cấp bối cảnh. [Kết quả Maven](tools/maven-results.txt)
- Chưa có số liệu truy cập từ app ngoài repo, CDC, báo cáo vận hành, layout vật lý database triển khai hoặc browser/network trace mới. Danh sách an toàn giới hạn ở phạm vi mã được kiểm toán. Tám cột UNCERTAIN tiếp tục được giữ.
- Các báo cáo nằm trong workspace. Git từ chối tạo `.git/index.lock` khi stage riêng `docs/audit` vì thư mục .git chỉ đọc trong phiên này. Chưa có commit hoặc PR.

## Đọc kết quả

1. [Kiểm toán database và MongoDB](01_DATABASE_AUDIT.md), [inventory từng cột](database_column_inventory.csv).
2. [Mã và tài nguyên chưa dùng](02_DEAD_CODE_AUDIT.md).
3. [Thành phần trùng hoặc chỉ ghi](03_REDUNDANCY_AUDIT.md).
4. [Thiết kế đáng tinh giản và các bất biến phải giữ](04_OVERENGINEERING_AUDIT.md).
5. [So sánh trước/sau, thứ tự triển khai và kế hoạch kiểm thử](05_SIMPLIFICATION_PLAN.md).

Báo cáo là điểm dừng trước phê duyệt. Mọi con số “sau” trong kế hoạch là kịch bản có điều kiện.
