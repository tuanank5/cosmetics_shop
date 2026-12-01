# Flyway V17 trên MariaDB 12.2.2

Ngày 01-12-2026. BeautyShop đã chạy từ checkout riêng `.v17-checkout`, nhánh `fix/flyway-v17`, tại `5123bf12430a1e2cc301ee785d486386a3d2702a`. Origin là `https://github.com/tuanank5/cosmetics_shop.git`. Workspace ban đầu ở `feat/img-product-images`, HEAD `5016474`, có thay đổi chưa commit. GitHub không truy cập được từ shell. Checkout lấy từ bản sao cục bộ `cosmetics_shop-main-clean` có cả main và origin/main đúng SHA yêu cầu.

## Nguyên nhân và cách sửa

Flyway từ chối khởi động trên `beautyshop_demo` vì lịch sử đã ghi V17 với `success=0`. Metadata xác nhận V1–V16 thành công, 5/7 cột và 3/9 bảng đã tồn tại. Hai cột thiếu là `hieu_luc_tu` và `hieu_luc_den`. Checksum của lần thất bại là **1490427686**. File tại commit tham chiếu có checksum **1516480124**. Chưa thu được SQL hoặc log gốc của lần chạy lịch sử để chứng minh hai bản có cùng nội dung hay cùng dòng lỗi. Metadata database cũ (bằng chứng QA lưu cục bộ: old-metadata.tsv)

Trên database mới có cùng collation với database cũ, V1–V16 thành công. V17 thất bại ở dòng 21, câu `CREATE TABLE thu_quang_cao`, khi tạo FK từ `thu_quang_cao.ma_chien_dich` đến `chien_dich_thong_bao.ma_chien_dich`. Cả hai là CHAR(36). V14 khai báo CHARSET=utf8mb4 nên khóa cha nhận collation mặc định của charset trên máy này, `utf8mb4_uca1400_ai_ci`. Bảng con V17 kế thừa `utf8mb4_unicode_ci` từ database. MariaDB trả 1005/HY000, errno 150, và chỉ đích danh cột trong SHOW WARNINGS. Các câu DDL trước đó đã hoàn tất, giải thích ba bảng tồn tại sau lỗi. Với file tham chiếu, cả bảy cột nằm trong cùng một ALTER TABLE. SQL nguyên văn (bằng chứng QA lưu cục bộ: failed-statement.sql) · Chẩn đoán MariaDB (bằng chứng QA lưu cục bộ: mariadb-diagnostic.txt) · Flyway tái hiện (bằng chứng QA lưu cục bộ: repro-flyway.txt)

Đã sửa hướng dẫn cấp database mới thành `CREATE DATABASE beautyshop CHARACTER SET utf8mb4;`. Trước khi tạo từng schema QA, truy vấn information_schema phải trả về 0 và CREATE DATABASE phải thành công. Database đối chứng dùng cùng server, credentials, JAR và migration. Database chạy demo dùng collation `utf8mb4_uca1400_ai_ci`. V1–V17 và checksum đã phát hành được giữ nguyên. [Runbook](../deployment/01-local-db-and-flyway.md)

## Kết quả

| Hạng mục | Kết quả | Bằng chứng |
|---|---|---|
| Flyway trên test_beautyshop_v17_repro_20261201 | FAIL có chủ đích tại V17, errno 150 | Log (bằng chứng QA lưu cục bộ: repro-flyway.txt) |
| Flyway trên test_beautyshop_v17_clean_20261201 | PASS, 17/17 bản ghi success=1 và validate sau migrate thành công | Log (bằng chứng QA lưu cục bộ: clean-flyway.txt), lịch sử và DDL (bằng chứng QA lưu cục bộ: clean-schema.tsv) |
| Schema và seed | PASS, đủ 7 cột, 9 bảng, 8 FK mới, unique và index của outbox, seed ma=1 ở hai bảng điều phối, 4 FAQ hoạt động | Đối chiếu (bằng chứng QA lưu cục bộ: checks.tsv), cột, constraint và index toàn schema (bằng chứng QA lưu cục bộ: schema-inventory.tsv) |
| Maven 3.9.11, Java 21.0.13 | PASS sau khi đặt java.io.tmpdir trong target. Lần đầu có 7 lỗi quyền ghi Temp. Lần cuối 293 đạt, 188 bỏ qua theo điều kiện của suite, 0 lỗi | mvn test (bằng chứng QA lưu cục bộ: maven-test.txt) |
| Đóng gói | PASS | mvn -DskipTests package (bằng chứng QA lưu cục bộ: maven-package.txt) |
| Spring Boot 3.5.16 dev, Hibernate ddl-auto=validate, Tomcat | PASS, khởi tạo EntityManagerFactory, cổng 18717, GET / trả HTTP 200. MariaDB ghi nhận 10 kết nối khác trên schema demo mới | Startup (bằng chứng QA lưu cục bộ: startup.txt), HTTP (bằng chứng QA lưu cục bộ: http.txt), kết nối (bằng chứng QA lưu cục bộ: checks.tsv) |
| Consent, lọc người nhận, voucher, inbox/ownership, outbox và retry, hủy đăng ký, quyền backup và ghi nhận tác vụ gián đoạn | PASS 5/5 phương thức liên quan của KhuyenMaiEmail_MariaDb_Test trên test_beautyshop_v17_features_qa_20261201. SMTP dùng relay mô phỏng ở loopback | Kết quả (bằng chứng QA lưu cục bộ: features-qa.txt) |
| Chạy các phương thức trên chỉ với profile dev | FAIL 3/5 trên test_beautyshop_v17_features_20261201. Worker chỉ chấp nhận cấu hình relay cục bộ dưới test/qa. Đã chạy lại với dev,qa trên database mới | Lần dev (bằng chứng QA lưu cục bộ: features.txt) |
| Gửi SMTP thật, tạo archive thật và diễn tập restore bản dump cũ | SKIPPED. Kiểm thử backup ở trên xác minh quyền và trạng thái SQL | [Runbook restore](../deployment/09-real-backup.md) |

## Lệnh và datasource

Dùng Maven offline cùng cache dependency cục bộ, JDK 21 và thư mục tạm nằm trong checkout. Đã chạy `mvn -o test`, `mvn -o -DskipTests package`, sau đó `java -jar target/beautyshop-0.0.1-SNAPSHOT.jar --migrate-only` với DB_URL riêng cho từng schema đối chứng. Bài test chức năng chọn đúng năm phương thức qua `-Dtest` và tắt riêng EnabledIfEnvironmentVariableCondition trong lần chạy giới hạn đó vì lớp test mặc định chỉ nhận tên account_app. Khai báo DB_URL và MONGODB_URI riêng trong từng tiến trình, dùng dev,qa cho SMTP mô phỏng.

Để khởi động lại từ checkout sửa lỗi trong phiên có Java 21, Maven và DB_USER/DB_PASSWORD hợp lệ, dùng các giá trị sau. Phiên kiểm chứng đã dùng thêm `-Offline` với cache Maven trong `target/qa-m2`. Database demo chứa seed của migration. Dữ liệu thử nghiệp vụ nằm trong database chức năng riêng.

```powershell
$env:DB_URL = 'jdbc:mariadb://127.0.0.1:3306/test_beautyshop_v17_clean_20261201'
$env:MONGODB_URI = 'mongodb://127.0.0.1:27017/test_beautyshop_v17_clean_20261201'
$env:SERVER_ADDRESS = '127.0.0.1'
$env:SERVER_PORT = '18717'
.\scripts\p00.ps1 -Task run
```

## Database cũ và bàn giao

Chỉ đọc metadata trên beautyshop_demo. File `E:\BeautyShopBackups\beautyshop_demo_before_v17_repair.sql` vẫn ở vị trí cũ. Trước khi đề xuất phục hồi dữ liệu cũ, cần diễn tập restore cách ly, tìm đúng artifact V17 có checksum 1490427686 và log lỗi gốc, đối chiếu schema, dữ liệu và lịch sử trên bản sao. Sau đó trình owner phương án chuyển dữ liệu và rollback. Mọi thao tác trên database gốc cần phê duyệt riêng.

Thay đổi trong nhánh gồm `docs/deployment/01-local-db-and-flyway.md`, báo cáo này và các bằng chứng tại `docs/qa/FLYWAY-V17/`. Việc phát hành tài liệu này không đồng nghĩa đã triển khai production.
