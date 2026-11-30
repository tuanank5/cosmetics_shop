# ADMIN-PLUS · Release readiness

**Workspace có bản triển khai. Release cho dữ liệu thật còn bị chặn.** Truy vấn chỉ đọc bằng DB_URL của phiên làm việc trả về beautyshop_demo, MariaDB 12.2.2 và Flyway V16. V17 chỉ chạy trên fixture. MongoDB 6.0.8 tại namespace beautyshop_demo có collection danh_gia. Cấu hình của phiên dùng AI_HISTORY_ENABLED mặc định false. Cây uploads có một tệp khi khảo sát. Nguồn ảnh thương phẩm là assets-raw/products. Chưa kiểm chứng cấu hình override của từng tiến trình ở môi trường khác.

Lúc tiếp quản, nhánh feat/img-product-images có 200 mục trong git status --short, gồm 65 file tracked đã sửa và nhiều tệp chưa theo dõi. Các nhóm file dưới đây chỉ liệt kê phần ADMIN-PLUS, kể cả file có hunk sẵn của task trước.

## Luồng nghiệp vụ

```mermaid
flowchart LR
  A[Lưu voucher] --> B[Mở form chiến dịch]
  B --> C[Lưu nháp]
  C --> D[Xem trước theo dữ liệu hiện hành]
  D --> E[Admin xác nhận]
  E --> F[Hộp thư của Customer]
  E --> G[Outbox theo chiến dịch và Customer]
  G --> H[Kiểm lại consent, voucher, suppression và quota]
  H --> I[SMTP riêng cho quảng cáo]
  I --> J[Trạng thái từng lần xử lý]
```

| Nhóm | Trước | Sau |
|---|---|---|
| Voucher | Ba bộ chọn luôn trải kết quả, nhập ID khách thủ công | Combobox tìm server, đếm, chọn/bỏ/xóa, bàn phím, hai chế độ phạm vi khách. Các ID, quota và phép AND/OR giữ theo V9. |
| Quản trị tài khoản | Chặn tự khóa, còn có thể tác động Admin khác | Service kiểm role đích dưới khóa trước biên nhận và audit thành công. Hàng Customer có vùng mở để chọn lý do và xác nhận. |
| Thông báo | Bản nháp, xem trước, gửi web, hộp thư theo chủ | Kênh WEB/EMAIL/BOTH, voucher, bộ lọc, thời gian, xem trước HTML, xác nhận phiên, danh sách chiến dịch, hủy email chờ và kết quả. Dashboard khách liên kết tới hộp thư, danh sách hiển thị ngày/trạng thái/tóm tắt. |
| Marketing | Chỉ có SMTP giao dịch | Cấu hình riêng mặc định tắt. Consent cho địa chỉ đã xác minh, ledger đồng ý, hủy đăng ký qua bearer ngẫu nhiên riêng và POST CSRF, suppression, outbox unique, claim tuần tự hóa quota và worker nền riêng. |
| Backup | Manifest Java và diễn tập SQL/BSON/ảnh tổng hợp | Mở rộng phép đối chiếu fixture sang archive mã hóa. Runner dùng dump SQL/BSON và stream CMS. Manifest bao phủ toàn cây ảnh/upload và metadata SQL. Trang Admin cho tạo, xem, kiểm tra hash và biên bản restore ký độc lập. |

## Bảo mật và vận hành

Admin hoạt động có quyền quản trị Customer theo contract cũ; backend từ chối thay đổi trạng thái Admin đích, kể cả khi gửi request trực tiếp. Quyền Admin chưa đủ để tạo/kiểm backup. Tác vụ ghi cần allowlist, cấu hình server và CSRF. Tải và restore không được cung cấp trên HTTP.

V17 thêm bảng opt-in, lịch sử, suppression, outbox, lượt gửi, điều phối và job/audit backup. Chiến dịch cũ mặc định WEB. Migration không sinh consent từ dữ liệu cũ. Mỗi lần nhận việc phải giữ lượt trong DB trước SMTP. SMTP đã chấp nhận, từ chối chắc chắn và kết quả chưa xác định được lưu riêng. UNKNOWN không được worker tự gửi lại. Fingerprint tập nhận được đối chiếu lại khi xác nhận.

Cấu hình Gmail, hướng dẫn Admin/Customer, ngưỡng, opt-out và điều kiện gửi thử nằm trong [runbook email](../deployment/08-promotional-email.md). Danh mục nguồn, quyền, cấu hình certificate, tạo bản sao, đối soát, chữ ký biên bản và các bước restore vào đích riêng nằm trong [runbook backup](../deployment/09-real-backup.md).

## File theo nhóm và đề xuất tách commit

Đường dẫn Java bên dưới tương đối với src/main/java/com/beautyshop. Tên template tương đối với src/main/resources/templates. Khi tách commit, chọn từng hunk với git add -p và đối chiếu git diff --cached, đặc biệt ở các file dùng chung với UI2–UI6. Dùng worktree sạch hoặc nhánh tích hợp có đủ các commit tiên quyết trước khi chạy lại từng nhóm.

1. **Admin security** — service/NguoiDung_Service.java, admin/user/list.html, test service/ThuTaiKhoan_MariaDb_Test.java.
2. **Voucher UX** — dto/PhieuGiamGia_Form.java, service/PhieuGiamGia_Service.java, repository/PhieuGiamGia_Repository.java, repository/LuaChonQuanTri_Repository.java, controller/admin/AdminLuaChon_Controller.java, admin/voucher/form.html, static/js/admin-picker.js, static/css/admin.css, test integration/PhieuGiamGia_MariaDb_Test.java. Tách phần CTA trong admin/voucher/list.html cùng chiến dịch.
3. **Migration** — src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql cùng các assertion phiên bản trong bootstrap/LocalDatabaseMigration_MariaDb_Test.java và integration/HoanTienMigration_MariaDb_Test.java. Không sửa nội dung V1–V16.
4. **Notification inbox** — auth/account.html, notification/inbox.html, notification/compose.html, notification/preview.html, admin/voucher/list.html, dto/ThongBaoKhuyenMai_Form.java, repository/ThongBaoKhuyenMai_Repository.java, service/ThongBaoKhuyenMai_Service.java, controller/admin/AdminThongBaoKhuyenMai_Controller.java. Giữ commit tích hợp kênh đi cùng service email hoặc ngay sau commit tạo service.
5. **Email marketing** — controller/TuyChonThu_Controller.java, service/ThuQuangCao_Service.java, service/GuiThuQuangCao_Worker.java, security/Security_Config.java, application.properties, notification/preferences.html, notification/unsubscribe.html, static/js/promo-unsubscribe.js, test integration/KhuyenMaiEmail_MariaDb_Test.java.
6. **Backup** — backup/QuanLySaoLuu_Service.java, controller/admin/AdminSaoLuu_Controller.java, admin/backups.html, fragments/admin-nav.html, scripts/backup/archive.py, scripts/backup/verify_restore.py, scripts/backup/.gitignore, test integration/BanSaoFixture_MariaDb_Test.java. Fixture Java gốc tiếp tục kiểm manifest, owner và chứng từ; nhánh QA mới còn chạy đúng hàm tạo archive CMS và đối chiếu đích restore thứ hai.
7. **QA/docs** — docs/qa/ADMIN-PLUS/, docs/ui/screenshots/ADMIN-PLUS/, hai runbook, báo cáo này, docs/DECISIONS.md, docs/requirements/01-srs.md, docs/requirements/02-business-rules.md, docs/design/02-erd.md và docs/03-roadmap-and-team.md. Giữ target, runtime, key, archive, SQL dump, log thô và địa chỉ nhận ngoài Git.

## Kết quả kiểm chứng

| Phép kiểm | Kết quả | Phạm vi quan sát |
|---|---|---|
| Maven JDK 21 · test và -DskipTests package | PASS | 481 test được liệt kê, 293 đạt, 188 bỏ qua; package đạt. Suite tích hợp riêng 41/41 đạt. Maven 3.9.11, Temurin 21.0.13, Spring Boot 3.5.16, Flyway 11.7.2. Dùng thư mục build tách riêng và cache Maven trong project. |
| Migration | PASS | Tạo schema QA tới V16, chèn Customer đã xác minh, nâng V17, migrate lại 0 thay đổi. Legacy giữ tài khoản, không có consent hay thư tự sinh. |
| Quyền Admin | PASS | Hai Admin bị chặn hai chiều cho cả khóa/mở, giữ trạng thái và không có audit SUCCESS. Suite tài khoản kiểm khóa/mở Customer, phiên bị thu hồi, self-lock, form cũ và replay. |
| Voucher | PASS | Chrome chọn nhiều, bỏ một, nạp edit, xóa tất cả và thao tác bàn phím. MariaDB kiểm nhóm rỗng SELECTED bị chặn, lưu voucher không tạo chiến dịch, CRUD và tính mã. |
| Chiến dịch và SMTP | PASS trên relay loopback | Một người nhận đúng, scope voucher giới hạn cả nhóm ALL, email-only độc lập inbox, double-click, xác nhận preview, kiểm đọc theo chủ, liên kết sản phẩm, consent và opt-out. Có MIME HTML/text, opt-out hủy hàng chờ, SMTP 450 rồi retry, 550, xác thực thất bại, UNKNOWN khi mất xác nhận, giới hạn quota và phục hồi lease hết hạn. |
| Backup và restore | PASS trên fixture | SQL và MongoDB thật với nội dung tổng hợp. Đã giải mã CMS, kiểm manifest, phục hồi schema mới và namespace Mongo riêng; đối chiếu counts, unique index, trigger, vị trí sequence, owner và dữ liệu đơn–attempt–refund–voucher–tồn. BSON và metadata index được so trực tiếp; bytes main/front/side/detail đối chiếu với nguồn. |
| Tình huống backup lỗi | PASS trong phạm vi fixture | Sai/thiếu file, đường dẫn vượt staging, sai checksum, quota, thiếu dung lượng và quyền ghi. Hai trường hợp cuối dùng lỗi filesystem mô phỏng; không làm đầy ổ thật hoặc đổi ACL của project. |
| Browser | PASS | Chrome headless ở 1440, 768 và 390 px. Sáu trang gồm voucher, users, Admin notifications, inbox, preferences và backups. Đã kiểm tràn ngang và ngoại lệ JS. [JSON](../qa/ADMIN-PLUS/browser.json) · [Ảnh desktop](../ui/screenshots/ADMIN-PLUS/backup-1440.png) · [Ảnh mobile](../ui/screenshots/ADMIN-PLUS/backup-390.png) |
| Kiểm chứng sớm | FAIL đã sửa | Build dùng target mặc định gặp test class cũ. Build tách biệt khắc phục. QA cũng phát hiện checkbox trống khi bind form, thời điểm job dùng giờ local và ZIP qua Windows pipe. Các bản sửa được kiểm lại trên fixture. |

Chạy hai script từ root: powershell -ExecutionPolicy Bypass -File docs/qa/ADMIN-PLUS/verify-maven.ps1 và powershell -ExecutionPolicy Bypass -File docs/qa/ADMIN-PLUS/run-fixture.ps1. Đã chạy node --check cho picker, JS unsubscribe và kịch bản Chrome; parser Python kiểm ba script sao lưu/QA. [Tổng hợp số liệu](../qa/ADMIN-PLUS/results.json) · [Log tích hợp đã lọc](../qa/ADMIN-PLUS/integration.txt)

## Gate vận hành và rollback

| Gate | Trạng thái | Bằng chứng hoặc điều kiện còn thiếu |
|---|---|---|
| Luồng nghiệp vụ trong workspace | IMPLEMENTED | Bản chạy tích hợp với voucher, tài khoản, thông báo web và session hiện hành. |
| Gửi Gmail thật | BLOCKED_CONFIG | Chưa có secret marketing, thông tin đơn vị gửi, địa chỉ test opt-in và xác nhận gửi thật. QA chỉ dùng socket SMTP loopback. |
| Backup dữ liệu thật | BLOCKED_ENVIRONMENT | Workspace là vùng ghi được phép, không có kho ngoài repo và khóa người nhận đã cấu hình. Không tạo archive chứa dữ liệu khách hàng thật. |
| Quyền tải và retention thực | BLOCKED_CONFIG | Chưa có chính sách owner cho tải/xóa. Web không có endpoint download/restore. Dọn có phê duyệt theo runbook. |
| Nhận thư thật trong inbox, tỷ lệ bounce thực, đối soát IPN và ledger AI thật | NOT_VERIFIED | Cần vận hành có người chịu trách nhiệm và dữ liệu đủ điều kiện. |
| Migration nguồn | SKIPPED | Giữ nguồn V16 tới khi có bản mã hóa khôi phục được trên QA độc lập. |

Nếu cần rollback sau rollout, tắt marketing và dừng worker backup, đợi giao dịch đang chạy, đối chiếu các lượt PROCESSING/UNKNOWN. Giữ consent, suppression, ledger và audit. Khôi phục binary tương thích với schema đã mở rộng sau kiểm tra Flyway validate. Không xóa migration đã chạy, không phát lại email chưa rõ kết quả. Nếu cần phục hồi dữ liệu, chạy trên đích mới, xác nhận owner và đối soát trước đổi đích. Chưa nghiệm thu rollback binary V16 trên dữ liệu production. Chưa chạy tạo và kiểm archive qua UI với allowlist, certificate, ACL và kho lưu production. Kiểm tra cuối trên nguồn vẫn trả V16, chưa có bảng thu_quang_cao.

Điều kiện commit là review diff theo nhóm, xác minh từng commit có đủ dependency và chạy lại build sạch trên revision định commit. Điều kiện release gồm backup thực có restore và đối soát, cấu hình operator, khóa, thông tin đơn vị gửi, nghiệm thu Gmail một người nhận có consent và chốt retention. [Bằng chứng kiểm thử](../qa/ADMIN-PLUS/)
