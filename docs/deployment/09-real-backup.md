# Sao lưu và diễn tập khôi phục BeautyShop

Admin xem trạng thái tại /admin/backups. Tạo và kiểm tra archive yêu cầu ID Admin trong BACKUP_OPERATOR_IDS, BACKUP_PYTHON trỏ tới Python 3.12+ và BEAUTYSHOP_BACKUP_CONFIG trỏ tới tệp cấu hình ngoài repository. Cố định working directory có scripts/backup/archive.py. Chỉ operator triển khai được ghi vào script, interpreter và cấu hình. Tài khoản dịch vụ đọc cấu hình/certificate, đọc nguồn và tạo archive trong kho riêng.

## Chuẩn bị

1. Xác định catalog SQL và phiên bản bằng SELECT DATABASE() và flyway_schema_history qua connection thực. Kiểm tra URI Mongo, các database dữ liệu/ledger, ảnh sản phẩm và thư mục uploads. Dùng volume ngoài repository và web root, ACL giới hạn tài khoản dịch vụ, mã hóa volume staging restore.
2. Chuẩn bị certificate RSA và SHA-256 của chính tệp PEM. Máy tạo archive chỉ giữ certificate công khai. Giữ private key offline hoặc trong secret store riêng có phương án recovery.
3. Cấu hình đường dẫn tuyệt đối tới mariadb, mariadb-dump, mongodump và OpenSSL CMS. Cấp credential SQL trong file client options có ACL và Mongo trong file cấu hình JSON chứa trường uri. Khai báo hostname và port tường minh. Credential không đi qua argv.
4. JSON operator có các trường output, reserve_bytes, quota_bytes, mariadb, dump, sql_options, schema, mongodump, mongo_options, mongo_db, openssl, certificate, certificate_sha256, products, uploads. Các đường dẫn dữ liệu là thư mục thật do app dùng. Quota và reserve là byte. Đặt file khóa, credential và archive ngoài hai cây dữ liệu.
5. Đối chiếu kho với mọi static alias. Quyền tải và xóa archive chưa được cấp qua web. Khi thiếu cấu hình, trang quản trị chỉ hiển thị lịch sử tác vụ.

## Tạo và kiểm tra

Admin gửi POST có CSRF. Tác vụ có ID riêng, quota, giới hạn tần suất tạo và timeout 30 phút. SQL dump dùng single-transaction, quick, routines, events, triggers và hex-blob. Bytes đi từ client vào ZIP rồi OpenSSL CMS AES-256-GCM. Mongo dùng archive toàn namespace bao gồm metadata index. Hai cây ảnh giữ cấu trúc tương đối. Manifest trong gói ghi mốc UTC, Flyway, row counts, index, trigger, sequence và SHA-256 từng thành phần.

Nút kiểm tra đọc SHA-256 của archive và so với bản ghi SQL. File thất lạc/sai hash được báo FAILED. Tác vụ gián đoạn hoặc file .partial cần operator đối chiếu trước khi dọn. Backup online được gắn PARTIAL vì các store có thể khác thời điểm.

## Diễn tập offline

1. Phối hợp ngừng ghi đơn, kho, ảnh, scheduler, IPN và Mongo trong cửa sổ do owner phê duyệt hoặc dùng snapshot hạ tầng đồng bộ. Ghi mốc đầu/cuối, các callback và chứng từ còn chờ.
2. Xác minh hash ngoài của tệp CMS theo bản ghi tin cậy. Trên máy restore cách ly, giải mã bằng openssl cms -decrypt -binary -inform DER -in copy.cms -recip recipient.pem -inkey private.pem -out payload.zip. Bảo vệ volume chứa ZIP đã giải mã.
3. Chạy python scripts/backup/verify_restore.py payload.zip NEW_STAGING. Kiểm đủ tên tệp và từng SHA-256. Cách ly staging nếu phép kiểm thất bại.
4. Khôi phục database.sql bằng stdin binary vào MariaDB đích cách ly cùng phiên bản, có schema trống, đúng DEFINER và event scheduler tắt. Chặn kết nối tới nguồn từ host diễn tập. Khôi phục mongo.archive bằng mongorestore --archive với nsFrom/nsTo phù hợp trên tiến trình QA riêng. Copy cây uploads/products vào đường dẫn QA. Cấu hình app QA tắt SMTP thật, thanh toán, cron và tích hợp ngoài.
5. Đối chiếu manifest, số hàng, khóa duy nhất, trigger, sequence, Flyway history, dữ liệu đại diện và owner chéo SQL/Mongo. Kiểm tra metadata index, checksum và khả năng mở ảnh. Đối soát nhật ký xóa AI và TTL trước khi cho phép đọc lịch sử. [Quy trình history](ai-history-restore.md)
6. Operator ký biên bản restore và đối soát các lần ghi quanh cửa sổ snapshot trước khi đổi đích. Lập danh sách bản hết retention, bảo vệ legal hold và bản còn dùng để recovery, duyệt xóa theo danh sách. Chính sách retention cụ thể và người được tải bản thật vẫn chờ owner.

Khi AI history bật, khai báo thêm ledger_db và ledger_options với URI đúng namespace ledger. Archive có thêm mongo-ledger.archive. Nếu nguồn hoặc cấu hình bắt buộc thiếu, tác vụ thất bại.

Sau khi đối soát, operator có thể gửi biên bản ngoại tuyến cạnh archive dưới tên UUID.receipt. Biên bản CMS signed-data DER (chữ ký đính kèm nội dung) dùng certificate ký riêng được ghim bằng receipt_signer và receipt_signer_sha256 trong cấu hình. Nội dung JSON có job, sha256, reconciled=true. Khi đã khôi phục và đối chiếu, thêm restored=true và evidence_sha256 là hash SHA-256 của báo cáo. Chỉ signer độc lập giữ khóa ký. Lần kiểm tra tiếp theo xác minh chữ ký và digest, gán READY sau đối soát, VERIFIED sau biên bản phục hồi. Không cấp khóa ký cho web server.

## Mẫu cấu hình operator

Thay mọi giá trị mẫu theo kết quả khảo sát nguồn, file system và dung lượng đã duyệt. private.pem thuộc máy restore, không nằm trong tệp cấu hình này.

```json
{
  "output": "X:/beautyshop-vault/archives",
  "reserve_bytes": 5368709120,
  "quota_bytes": 21474836480,
  "mariadb": "C:/Program Files/MariaDB 12.2/bin/mariadb.exe",
  "dump": "C:/Program Files/MariaDB 12.2/bin/mariadb-dump.exe",
  "sql_options": "X:/operator-config/backup-client.cnf",
  "schema": "REPLACE_WITH_CONFIRMED_CATALOG",
  "mongodump": "C:/Program Files/MongoDB/Tools/100/bin/mongodump.exe",
  "mongo_options": "X:/operator-config/mongo.json",
  "mongo_db": "REPLACE_WITH_CONFIRMED_NAMESPACE",
  "openssl": "C:/approved-tools/openssl.exe",
  "certificate": "X:/operator-config/recipient.pem",
  "certificate_sha256": "REPLACE_WITH_PINNED_PEM_SHA256",
  "products": "X:/confirmed-source/products",
  "uploads": "X:/confirmed-source/uploads",
  "receipt_signer": "X:/operator-config/restore-signer.pem",
  "receipt_signer_sha256": "REPLACE_WITH_PINNED_SIGNER_SHA256"
}
```

Để phát hành biên bản, signer độc lập chạy openssl cms -sign -binary -nodetach -outform DER -signer signer.pem -inkey signing-key.pem -in verified.json -out UUID.receipt trên máy vận hành và chuyển biên bản tới kho nội bộ. Đối chiếu fingerprint qua kênh quản lý certificate của đơn vị. Chỉ ký khi có kết quả restore thật ứng với SHA-256 và báo cáo đã ghi trong biên bản.
