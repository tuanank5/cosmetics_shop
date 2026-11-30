# Git release · CORE-01 và ADMIN-PLUS · 30/11/2026

**Sáu commit đã tạo trong checkout độc lập** `target/git-release-stack`. Base đã đối chiếu qua GitHub API là [main@63f5888](https://github.com/tuanank5/cosmetics_shop/commit/63f5888773bafc23dd8a294117871a9e460cc570). Cả hai head hiện chỉ có ở máy này. Chưa có URL PR hay CI trên remote cho hai SHA. Working tree gốc vẫn trên `feat/img-product-images@5016474`, index trống.

| Nhánh | Base | Head |
|---|---|---|
| feat/core-01-business-codes | main · 63f5888773bafc23dd8a294117871a9e460cc570 | 62ee7feb4922875080d9b1bc6074f771ab448877 |
| feat/admin-plus | feat/core-01-business-codes · 62ee7feb4922875080d9b1bc6074f771ab448877 | 1ba4a49e58ba40bd8d78924dc59c4a7b7eda466b |

| Commit | Phạm vi đã stage và kiểm tra |
|---|---|
| 62ee7fe | CORE-01, 57 đường dẫn đúng manifest. File order/customer-detail chỉ lấy hai hunk hiển thị mã. Diff migration chỉ thêm V15 và V16. |
| b622666 | Voucher UX, 9 tệp. Selector, DTO, kiểm tra Customer mới chọn và test voucher. |
| 819aaae | Admin security, 3 tệp. Guard theo vai trò tài khoản đích, UI và regression tài khoản. |
| acda7f4 | Notification và marketing, 21 tệp. Consent, outbox, hủy đăng ký, liên kết chiến dịch/voucher. |
| 1d54805 | Backup, 8 tệp. Quyền operator, job/audit, archive, xác minh restore. |
| 1ba4a49 | V17, QA và tài liệu, 33 tệp. V1–V16 giữ nguyên so với base CORE-01. |

CORE-01 có tree `471da8b4b2b7fa974c4b202415a9b07116027e94`, trùng snapshot trước khi commit. Từng patch ADMIN-PLUS được kiểm SHA-256, apply --index --check, so staged tree với manifest và kiểm diff --check trước commit. Tổng diff ADMIN-PLUS có 71 tệp riêng biệt. Danh mục trước đó chỉ rõ hunk dùng chung, gồm account.html, Security_Config, admin.css, voucher repository/service; phần dashboard UI-04 và thay đổi UI/ảnh độc lập giữ ở workspace gốc. [Danh mục CORE-01](../qa/CORE-01/release/stage-files.txt) · [Hai hunk chi tiết đơn](../qa/CORE-01/release/customer-detail.patch) · [Danh mục ADMIN-PLUS theo hunk](../qa/ADMIN-PLUS-PR/hunks.md) · [SHA-256 và Git tree từng nhóm](../qa/ADMIN-PLUS-PR/patch-checks.json)

## QA trên cây mã đã commit

| Phép kiểm | CORE-01 · 62ee7fe | ADMIN-PLUS · 1ba4a49 |
|---|---|---|
| Maven test, Java 21 | 457 bài, 281 PASS, 176 SKIPPED, 0 lỗi | 469 bài, 281 PASS, 188 SKIPPED, 0 lỗi |
| Spring Boot package | PASS | PASS |
| Migration mới | V14 → V15 → V16 trên schema QA mới; legacy, rollback, 48 lượt cấp mã với pool 12 luồng được kiểm theo fixture | V14 → V15 → V16 → V17 trên schema QA mới; V16 → V17 riêng với Customer cũ, kiểm chạy lặp và consent |

CORE-01 được test trên staged tree rồi xác nhận SHA tree của commit. ADMIN-PLUS được test sau khi commit. Maven mặc định sử dụng JDBC bị vô hiệu hóa; integration khởi động MariaDB QA cổng loopback động. Đã đối chiếu CRC32 nội dung với lịch sử Flyway QA: V14 = -1377653175, V15 = 1961304180, V16 = -1617065937, V17 = 1516480124. [QA CORE-01](../qa/GIT-CORE01-ADMINPLUS/core/) · [QA ADMIN-PLUS](../qa/GIT-CORE01-ADMINPLUS/admin/)

Workspace hỗn hợp trước đây có 293 PASS; tree tách có 281 PASS. Mười hai định danh chỉ thuộc các thay đổi ảnh/giao diện bị loại: AnhTheSanPhamTest (4), GiaoDienPagesTest (3), AnhTheSanPhamServiceTest (3), AnhSanPham_ControllerTest (1), CuaHangNoiBatRepositoryTest (1). [Đối chiếu lần tách trước](ADMIN-PLUS-pr-preparation.md)

Fixture trên head ADMIN-PLUS đạt **68/68 PASS**, gồm regression phân quyền, consent/suppression/outbox với SMTP loopback, backup mã hóa và restore fixture. Chrome kiểm sáu trang ở 1440, 768 và 390 px, danh sách lỗi rỗng. Trong 188 bài Maven mặc định skip, **60** bài từng PASS ở bộ fixture trước, **128** bài chưa chạy lúc đó. Lượt này chạy lại 60 bài và thêm MaNghiepVu_MariaDb_Test cho đường V14 → V17, nên **61 PASS bổ sung, 127 chưa chạy**. Bảy bài còn lại trong 68 trùng lượt mặc định. Tổng bao phủ trên head là 342/469 định danh PASS. [Log fixture](../qa/GIT-CORE01-ADMINPLUS/admin/integration.txt) · [Đối chiếu 188 ca](../qa/GIT-CORE01-ADMINPLUS/admin/skipped-coverage.tsv) · [Browser](../qa/GIT-CORE01-ADMINPLUS/admin/browser.json)

Đã kiểm tên đường dẫn và các dòng thêm của cả sáu commit để phát hiện đuôi tệp credential/archive/build/log, khối private key/certificate và địa chỉ email ngoài fixture hoặc địa chỉ gửi công khai. Các phép kiểm trên không phát hiện trường hợp vi phạm. Máy QA giữ các file runtime trong target, ngoài lịch sử Git.

## Git, CI và công bố

Shared Git directory của workspace gốc có quyền đọc trong sandbox. Lỗi FETCH_HEAD trước đây phù hợp giới hạn đó. Lần này dùng ls-remote để kiểm tra mà không ghi Git metadata; HTTPS từ shell tới github.com:443 không kết nối được. GitHub connector đọc được main, báo quyền push ở mức repository và trả 422 cho cả hai commit mới vì object chưa có ở remote. Connector tạo commit phía server; không có thao tác đẩy Git pack của sáu commit cục bộ, giữ nguyên SHA. Đã chuẩn bị bước publish bằng Git/gh từ Windows thông thường.

Workflow duy nhất ở base và hai head là Maven CI, chỉ chạy test/package với contents:read trên push và pull_request. Không có lệnh deploy hoặc migrate nguồn thật trong workflow. Push/PR có thể kích hoạt tích hợp do host cấu hình ngoài Git; quyền và cấu hình các tích hợp đó chưa được xác minh trong phiên. Owner kiểm tra hai nhánh tính năng cùng sự kiện PR không nối vào production trước khi chạy lệnh công bố. [Workflow tại base](https://github.com/tuanank5/cosmetics_shop/blob/63f5888773bafc23dd8a294117871a9e460cc570/.github/workflows/ci.yml)

Trên PowerShell Windows có kết nối GitHub, đăng nhập Git và gh bằng tài khoản có quyền push/tạo PR, rồi chạy:

~~~powershell
Set-Location -LiteralPath 'E:\Nam 4 HK 1\WWW\cosmetics_shop'
powershell -NoProfile -ExecutionPolicy Bypass -File .\docs\qa\GIT-CORE01-ADMINPLUS\publish.ps1
~~~

Script chỉ thao tác Git trong checkout riêng, kiểm origin, SHA main, SHA hai head và ancestry. Thứ tự là push CORE-01 → mở PR vào main → push ADMIN-PLUS → mở Draft PR vào CORE-01. Khi chạy lại, script chấp nhận remote branch đúng SHA và dùng PR mở đúng base, dừng nếu thấy xung đột. Không force-push hoặc merge. Đã kiểm cú pháp PowerShell; các bước ghi GitHub chỉ thực thi khi chạy script trên máy có kết nối. [Script publish](../qa/GIT-CORE01-ADMINPLUS/publish.ps1) · [Body PR CORE-01](../qa/GIT-CORE01-ADMINPLUS/core-pr.md) · [Body Draft PR ADMIN-PLUS](../qa/GIT-CORE01-ADMINPLUS/admin-pr.md)

Bundle `target/git-core01-adminplus.bundle` đã qua git bundle verify, chứa hai head và yêu cầu base 63f5888. SHA-256 `a6326f7e6faaae7f66c68d61eeceb644303dda797b09a96ccc7a1c889d7e7f75`. Đây là Git bundle chỉ chứa object thay đổi so với base, dùng để chuyển sáu commit sang clone có base nếu cần. Không đưa bundle vào PR.

## Điều kiện merge và live release

Merge cần PR đã công bố, review và CI theo SHA thực. CORE-01 vào main trước; khi đổi base của ADMIN-PLUS sang main, kiểm tra ancestry và diff còn đúng năm commit, đặc biệt nếu CORE-01 được squash. Live release vẫn chờ backup nguồn thật, restore và đối soát chính archive đó, cấu hình vận hành, smoke Gmail tới một hộp thư opt-in do owner kiểm soát và xác nhận Inbox/Spam. Phiên này chỉ dùng dữ liệu fixture cho migration, SMTP và backup/restore. [Các gate vận hành và rollback](ADMIN-PLUS-final-release-gates.md)
