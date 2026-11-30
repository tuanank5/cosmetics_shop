# ADMIN-PLUS — nghiệm thu trước phát hành, 30/11/2026

**READY_FOR_PR = YES** cho phạm vi ADMIN-PLUS trên nền workspace đã kiểm thử. **READY_FOR_LIVE_RELEASE = NO**. Cần diễn tập khôi phục chính bản sao nguồn và hoàn tất smoke test một hộp thư trước khi bật vận hành. Nhánh `feat/img-product-images`, HEAD `5016474`, có cả công việc chưa commit của những task trước. PR tách ra cần CI trên đúng tập thay đổi của PR.

| Gate | Kết quả | Bằng chứng |
|---|---|---|
| Backup nguồn thật | BLOCKED_ENVIRONMENT | Chưa cấu hình kho ngoài Git, ACL, quota, certificate đã ghim và operator. Phiên làm việc chỉ được ghi trong workspace cho dữ liệu dự án. |
| Restore bản nguồn trên QA | BLOCKED_ENVIRONMENT | Chưa có archive nguồn hoặc khóa giải mã được bàn giao cho máy restore. Backup và restore fixture mã hóa đã chạy thành công. |
| Gmail SMTP thật | BLOCKED_CONFIG | Thiếu credential marketing, origin, thông tin đơn vị gửi và người nhận thử được owner phê duyệt. Số thư Gmail đã gửi trong lượt này bằng 0. |
| Email đến Inbox/Spam | NOT_VERIFIED | Chờ xác nhận của người kiểm soát hộp thư sau smoke test. |
| Marketing consent, suppression, unsubscribe, outbox | PASS trên QA | Đã chạy kiểm tra điều kiện trước gửi, hủy thư chờ, retry, mất phản hồi, hạn mức, lỗi xác thực và SMTP chấp nhận qua relay loopback. |
| V16 → V17 trên QA | PASS | Customer cũ đã xác minh vẫn tồn tại, bảng consent và outbox có 0 hàng. Chạy migrate lần kế tiếp thực hiện 0 migration. |
| V17 trên demo | NOT_APPLIED | SELECT trên nguồn trả về V16, số bảng trong tập `thu_quang_cao`, `tac_vu_sao_luu` bằng 0. |

## Kiểm kê nguồn và công cụ

MariaDB 12.2.2 tại localhost:3306, catalog `beautyshop_demo`. MongoDB 6.0.8 tại 127.0.0.1:27017, namespace `beautyshop_demo`, collection `danh_gia`. Đã truy vấn cả hai nguồn ở chế độ đọc. Theo cấu hình workspace, AI history mặc định tắt, không có override tương ứng trong môi trường phiên hoặc tệp env của dự án. Trước mỗi lần sao lưu, operator đối chiếu lại cấu hình hiệu lực của tiến trình dịch vụ, kể cả ledger nếu bật history.

Kho `assets-raw/products` có 32 thư mục sản phẩm đủ main/front/side/detail.png, tổng cộng 128 ảnh ở bốn góc này. Archive cần lấy cả cây. Gốc `uploads` có một tệp .gitkeep, chưa có thư mục con `sku`. Đã xác minh Python 3.14.10, OpenSSL 3.6.5, MariaDB client/dump 12.2.2 và MongoDB dump/restore tools 100.7.5. Client dump có single-transaction, quick, routines, events, triggers. Chưa cấp và thử quyền đọc đối tượng bằng tài khoản backup riêng.

## Backup lần đầu trên Windows 11

1. Owner chỉ định tài khoản dịch vụ, operator, volume NTFS ngoài Git/web root, dung lượng dự phòng, hạn lưu, người duyệt xóa, máy restore cách ly và cửa sổ dừng ghi/đối soát. Ví dụ dưới đây dùng ổ X đã được cấp; chỉ áp dụng trên hai thư mục **mới, trống**. Kiểm tra volume, BitLocker, dung lượng, không có junction, alias web hoặc chia sẻ công khai. Kiểm tra cả quyền của share nếu có.

~~~powershell
Get-Volume -DriveLetter X
Get-BitLockerVolume -MountPoint 'X:'
$svc = Read-Host 'Tai khoan Windows chay dich vu'
$vault = 'X:\beautyshop-vault\archives'
$cfg = 'X:\operator-config'
foreach ($dir in @($vault,$cfg)) {
    if (Test-Path -LiteralPath $dir) { throw 'Can thu muc moi da duyet' }
    New-Item -ItemType Directory -Path $dir -ErrorAction Stop | Out-Null
    $access = if ($dir -eq $vault) { 'M' } else { 'RX' }
    icacls $dir /inheritance:r /grant:r '*S-1-5-32-544:(OI)(CI)F' '*S-1-5-18:(OI)(CI)F' "${svc}:(OI)(CI)$access"
    if ($LASTEXITCODE) { throw 'Kiem tra lai ACL' }
    icacls $dir
}
~~~

2. Trên máy restore riêng, trong volume mã hóa và thư mục giới hạn ACL, dùng `openssl req -x509 -newkey rsa:3072 -sha256 -days 365 -keyout private.pem -out recipient.pem`. Nhập passphrase qua prompt, quản lý recovery riêng. Chỉ chuyển public PEM sang thư mục cấu hình của máy backup. So `(Get-FileHash recipient.pem -Algorithm SHA256).Hash.ToLowerInvariant()` với fingerprint nhận qua kênh độc lập. Kiểm tra ngày hết hạn. Signer cho biên bản restore dùng cặp khóa riêng.
3. Tạo JSON theo mẫu runbook 09. Thay schema, mongo_db bằng catalog đã xác minh, đặt products = đường dẫn tuyệt đối tới assets-raw/products và uploads = đường dẫn tuyệt đối tới uploads. Đặt quota_bytes/reserve_bytes theo dung lượng đã duyệt, openssl theo executable đã kiểm tra. Trong sql_options dùng nhóm [client] và credential tài khoản backup có quyền đọc bảng, view, trigger, routines và events cần dump. Trong mongo_options dùng JSON có uri của namespace với host:port tường minh. Tạo các tệp bằng công cụ quản trị secret vào thư mục cấu hình đã bảo vệ. Kiểm tra ACL hiệu lực trên từng tệp, quyền đọc nguồn, quyền ghi vault dưới đúng tài khoản dịch vụ, giữ quyền sửa config/script cho operator triển khai.
4. Bootstrap khi demo còn V16 bằng CLI hiện có trong cửa sổ đã duyệt. Đối chiếu lại nguồn ngay trước khi chạy. Giữ audit riêng ghi người thực hiện, UUID, UTC, kết quả, dung lượng, Flyway, SHA-256 vào sổ vận hành hạn chế quyền. Với cấu hình đã kiểm tra trong lượt này, chạy từ gốc checkout:

~~~powershell
$env:BEAUTYSHOP_BACKUP_CONFIG = 'X:\operator-config\backup.json'
$env:BACKUP_PYTHON = (Get-Command python.exe).Source
$env:BACKUP_EXPECT_SCHEMA = 'beautyshop_demo'
$env:BACKUP_EXPECT_SQL_HOST = 'localhost'
$env:BACKUP_EXPECT_SQL_PORT = '3306'
$env:BACKUP_EXPECT_MONGO = 'beautyshop_demo'
$env:BACKUP_EXPECT_MONGO_HOSTS = '127.0.0.1:27017'
$env:BACKUP_EXPECT_PRODUCTS = (Resolve-Path 'assets-raw/products').Path
$env:BACKUP_EXPECT_SKU = Join-Path (Resolve-Path uploads).Path 'sku'
$job = [guid]::NewGuid().ToString()
& $env:BACKUP_PYTHON -I scripts/backup/archive.py create $job
if ($LASTEXITCODE) { throw 'Dung, kiem tra archive va nhat ky' }
& $env:BACKUP_PYTHON -I scripts/backup/archive.py verify $job
if ($LASTEXITCODE) { throw 'Kiem tra archive that bai' }
~~~

5. Đối chiếu SHA-256 với audit. Bản online có trạng thái PARTIAL. Trên máy restore, chặn kết nối nguồn, tắt scheduler, SMTP, IPN và event scheduler. Giải mã CMS trên volume mã hóa, kiểm manifest bằng verify_restore.py, restore SQL qua stdin binary, BSON và metadata qua mongorestore vào namespace QA trên server riêng. Đối chiếu số hàng từng bảng, Flyway V16 và checksum, trigger, unique index, vị trí sequence, số đơn và quan hệ đơn–chi tiết–Customer; mở bốn ảnh của một SKU và đối chiếu SHA-256 toàn bộ cây file. So index/bản ghi Mongo và đối chiếu quan hệ sở hữu. Lưu kết quả dạng số đếm hoặc hash, lập biên bản có chữ ký gắn UUID và digest. Hướng dẫn giải mã, ký và trạng thái READY/VERIFIED có trong [runbook backup](../deployment/09-real-backup.md).
6. Sau khi nâng cấp đã duyệt, Admin UI dùng ROLE_ADMIN, ID thuộc BACKUP_OPERATOR_IDS, cấu hình ngoài repo, Python tuyệt đối và POST có CSRF. Audit nằm trong nhat_ky_sao_luu. Kiểm tra lịch sử tạo, hash và trạng thái. Retention hiện do operator lập danh sách, đối chiếu legal hold và duyệt xóa. Chưa phê duyệt retention và quyền truy xuất archive thật.

## Smoke test Gmail bằng PowerShell phiên hiện tại

Dùng một deployment staging riêng đã xác minh V17, với một Customer do owner kiểm soát, đã xác minh email và tự opt-in. Trước khi bật worker, kiểm tra đúng DB và kiểm tra số hàng QUEUED, RETRY_PENDING, PROCESSING đều bằng 0 bằng truy vấn bên dưới. Cần kiểm soát các instance khác và quyền tạo chiến dịch trong cửa sổ smoke test. Tránh khởi động binary V17 với DB_URL trỏ demo.

~~~sql
SELECT DATABASE();
SELECT trang_thai, COUNT(*) FROM thu_quang_cao GROUP BY trang_thai;
~~~

Owner đăng nhập đúng beautyshop.support@gmail.com, bật xác minh hai bước và tạo App Password riêng nếu tài khoản cho phép. Cấu hình MAIL_* hiện có thuộc kênh giao dịch. Worker marketing lấy mật khẩu từ PROMO_MAIL_PASSWORD. Nhập trực tiếp trong PowerShell riêng trên host staging. [Hướng dẫn Google](https://support.google.com/accounts/answer/185833)

~~~powershell
$env:APP_PROMO_EMAIL_ENABLED = 'false'
$env:PROMO_MAIL_HOST = 'smtp.gmail.com'
$env:PROMO_MAIL_PORT = '587'
$env:PROMO_PUBLIC_URL = Read-Host 'HTTPS origin cong khai cua staging, khong co / cuoi'
$env:PROMO_SENDER_NAME = Read-Host 'Ten don vi gui'
$env:PROMO_SENDER_ADDRESS = Read-Host 'Dia chi kinh doanh'
$env:PROMO_SENDER_CONTACT = Read-Host 'Lien he cua don vi'
$env:PROMO_MAIL_DAILY_LIMIT = '1'
$env:PROMO_MAIL_RATE_LIMIT = '1'
$env:PROMO_MAIL_BATCH_SIZE = '1'
$appSecret = Read-Host 'App Password cua tai khoan gui' -AsSecureString
$env:PROMO_MAIL_PASSWORD = [Net.NetworkCredential]::new('', $appSecret).Password.Replace(' ','')
$appSecret.Dispose()
Remove-Variable appSecret
~~~

Sau xác nhận của owner cho đúng một người nhận, đặt `$env:APP_PROMO_EMAIL_ENABLED = 'true'` rồi khởi động tiến trình staging từ chính phiên này. Vào /admin/notifications, chọn **Email → Customer được chọn**, chọn một tài khoản thử, link sản phẩm nội bộ hợp lệ, mở xem trước. Chỉ xác nhận khi màn hình có đúng một người nhận email. Kiểm tra đúng một hàng outbox và trạng thái cuối. Với UNKNOWN, dừng để đối soát. Khi ACCEPTED_BY_SMTP, owner xem Inbox và Spam, kiểm From, [QC], một To, CC/BCC, hai phần text/plain và text/html, link sản phẩm và link hủy đăng ký. Ghi thời điểm và kết quả, giữ email, header và token ngoài Git.

Kết thúc bằng cách dừng instance smoke, đặt `$env:APP_PROMO_EMAIL_ENABLED = 'false'`, chạy `Remove-Item Env:PROMO_MAIL_PASSWORD`, khởi động lại với flag tắt và kiểm tra lại số hàng chờ. Hủy chiến dịch thử còn chờ qua quản trị, đối soát PROCESSING/UNKNOWN trước khi thử lại. Owner thu hồi App Password dùng riêng cho smoke khi hoàn tất. Trong lượt nghiệm thu này flag giữ mặc định false, không tạo chiến dịch thật; demo còn chưa có bảng outbox.

## Bằng chứng kiểm thử và giới hạn

Maven mặc định trước đó chạy 481 bài, 293 PASS, 188 SKIPPED, 0 lỗi. Đã đọc các phần tử skipped của 86 báo cáo Surefire XML và lưu đủ [188 định danh test](../qa/ADMIN-PLUS-FINAL/default-skipped.txt). Điều kiện skip gồm P01_MARIADB_TEST (135), AI_HISTORY_IT (13), ACCOUNT_OUTBOX_DB_URL (13), P23_MONGO_TEST (9), DB_URL chưa trỏ account_app cô lập (8), LOCAL_BOOTSTRAP_MIGRATION_FIXTURE (3), REFUND_MIGRATION_FIXTURE (2) và mỗi biến BACKUP_SYNTHETIC_FIXTURE, P21_DEMO_REPORT, CORE01_FRESH_URL, AUTH_02_MIGRATION_FIXTURE, ARCH_01_BSON_PHASE (1). Danh sách không có ca gửi Gmail thật. Kết quả package cũ đã được đối chiếu lại SHA-256 của JAR, khớp `bd2a2671a4aa0b5aa25c5f8b3945db7ac446a1723ca00864cc39020eeff1fe2c`. Lượt final bổ sung hai SKU vào fixture browser để ca chọn hai sản phẩm chạy độc lập trên database QA trống. Thay đổi mã chỉ nằm trong ThongBaoKhuyenMai_MariaDb_Test. [Kết quả Maven và 41/41 integration lần trước](../qa/ADMIN-PLUS/results.json)

Đã chạy lại Maven offline với Java 21 qua `docs/qa/ACCOUNT/run-fixture.ps1`, cache `target/core01-m2`, cổng SQL loopback riêng và schema QA mới mỗi lượt. Lượt thứ nhất chạy 52 bài, 51 PASS, 1 SKIPPED do chưa cấp browser script. Lượt thứ hai chạy 15/15 PASS cho audit và xác thực đa phương thức. [Log integration](../qa/ADMIN-PLUS-FINAL/integration.txt) · [Log security](../qa/ADMIN-PLUS-FINAL/security/integration.txt)

| Phạm vi | Kiểm chứng |
|---|---|
| Authorization | 12/12 XacThuc, 6/6 Audit, 9/9 XacThucDaPhuongThuc. Có kiểm tra khóa Customer, thu hồi phiên, giới hạn quyền Admin và kiểm tra chủ sở hữu inbox. |
| Consent, suppression, unsubscribe | xacNhanGuiThuVaHopThuTheoChu thử cả trước/sau opt-in, email chưa xác minh, tài khoản khóa, địa chỉ bị chặn, hủy và tác vụ chờ. |
| Outbox marketing | hanMucVaTuChoiXacThucSmtp, retryHanMucVaMatPhanHoi, chienDichVoucherChiGuiNhomDaChon và xacNhanGuiThuVaHopThuTheoChu đã chạy. Test so subject, người nhận duy nhất, HTML/text và link hủy bằng relay QA. |
| Email tài khoản | 15/15 ThuTaiKhoan. Credential giao dịch tiếp tục độc lập với marketing. |
| Backup/restore | 4/4 kiểm manifest, 1/1 dump và restore fixture vào đích riêng với cờ ADMIN_PLUS_ARCHIVE_TEST. backupCanAllowlistVaCsrf kiểm quyền, CSRF và đánh dấu job gián đoạn. |
| Flyway | nangCapV16KhongBatConsentCu trong KhuyenMaiEmail_MariaDb_Test chạy trên schema mới cùng instance QA. SELECT cuối cùng trên demo tiếp tục trả về V16. |

### Kết quả browser và package

Chạy riêng ca browser lần đầu phát hiện fixture trống làm picker thiếu hai sản phẩm. Đã sửa test tự tạo hai SKU. Lượt chạy đồng thời với Maven toàn bộ suite gặp timeout 5 giây ở /login. Lượt chạy tuần tự trên database QA mới sau đó **PASS** với Chrome, 6 trang ở 1440, 768 và 390 px, không ghi nhận pageerror. Tổng các ca fixture cuối cùng có kết quả PASS là **67 ca khác nhau** (51 + 15 + 1), gồm **60/188** định danh bị skip ở Maven mặc định. 128 định danh còn lại chưa được chạy lại trong đợt fixture này. [Lỗi fixture ban đầu](../qa/ADMIN-PLUS-FINAL/browser/initial.txt) · [Timeout](../qa/ADMIN-PLUS-FINAL/browser/concurrent.txt) · [Lượt browser cuối](../qa/ADMIN-PLUS-FINAL/browser/integration.txt) · [Kết quả từng viewport](../qa/ADMIN-PLUS-FINAL/browser/browser.json)

Sau sửa fixture, chạy lại `mvn test` và `mvn -DskipTests package` với Java 21, Maven offline, POM kiểm thử dùng đúng source của checkout và build directory riêng. Lần test đầu có 7 lỗi trong 77 bài khi dùng thư mục tạm mặc định. Lần chạy với java.io.tmpdir, TEMP và TMP thuộc target hoàn thành **293 PASS, 188 SKIPPED, 0 FAIL, 0 ERROR**. Đối chiếu từng định danh skipped khớp lượt trước. JAR mới có SHA-256 `2ff19cd9319d077ed06299c101ca22c6b33b7c1dccb1dc496f67a2d9362eba90`. [Lần đầu](../qa/ADMIN-PLUS-FINAL/maven-initial.txt) · [Maven test](../qa/ADMIN-PLUS-FINAL/maven-test.txt) · [Package](../qa/ADMIN-PLUS-FINAL/maven-package.txt)

## Rollback và tách PR

Nếu restore sai checksum, số hàng, quan hệ, index, ảnh hoặc dữ liệu liên store, giữ nguồn V16, cách ly bản khôi phục, điều tra và thực hiện lại cửa sổ sao lưu. Nếu Gmail xác thực lỗi hoặc relay mất phản hồi, dừng worker, kiểm tra audit và cô lập campaign trước lần thử kế tiếp. Sau khi V17 đã được triển khai ở môi trường thật, cần kiểm tra binary cũ tương thích schema hoặc phục hồi sang đích mới từ bản đã diễn tập, đối soát giao dịch phát sinh rồi mới chuyển lưu lượng. Không có thao tác rollback database nào trong lượt kiểm tra này.

Index Git trống khi khảo sát; working tree đã có 79 tệp tracked sửa và nhiều tệp mới. `git diff --check` không báo lỗi khoảng trắng trên diff tracked. Đề xuất tách theo hunk và kiểm tra diff staged của từng commit, nhất là file dùng chung của IMG, UI và các migration V15/V16:

1. **Voucher UX** — form/list voucher, picker, DTO, repository/service phạm vi và test voucher.
2. **Admin security** — thay đổi trạng thái trong NguoiDung_Service, UI danh sách tài khoản, test quyền và thu hồi phiên.
3. **Notification và email marketing** — campaign, inbox, tùy chọn consent, worker, cấu hình marketing và test SMTP fixture.
4. **Backup** — service/controller, template, archive.py, verify_restore.py, test manifest và restore.
5. **Migration và QA/docs** — V17 cùng hồ sơ triển khai và bằng chứng; đưa V17 vào cùng PR hoặc làm dependency trước khi khởi động bản dùng schema mới. Chỉ chọn các thay đổi ADMIN-PLUS. Không có commit, push hoặc merge trong lượt này.
