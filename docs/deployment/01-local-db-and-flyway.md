# Thiết lập local và nâng cấp MariaDB

**Nâng cấp dữ liệu hiện có qua V26.** Trước khi khởi động bản có V26 trên schema đang dùng, đối chiếu số cặp OAuth V6 theo vai trò, sao lưu mã hóa và thử khôi phục trên schema riêng. V26 lưu riêng dữ liệu lịch sử của Customer và Admin trước khi bỏ hai cột cũ. [Quy trình và câu truy vấn đối chiếu](../reviews/OAUTH-26-retire-legacy-columns.md)

## Docker Compose trên máy mới

Với JDK 21, Maven 3.9+ và Docker Compose, sao chép `.env.example` thành `.env` và điền `DB_PASSWORD`. Đặt nháy đơn quanh giá trị có dấu `#`, dấu `$` hoặc khoảng trắng.

```powershell
Copy-Item .env.example .env
# Dien DB_PASSWORD trong .env truoc khi chay.
docker compose config --quiet
docker compose up -d --wait
.\scripts\p00.ps1 -Task migrate
.\scripts\p00.ps1 -Task run
```

Compose dùng MariaDB 11.4 trên cổng host 3307, Redis 6379, MongoDB 27017 và Mailpit 1025. Hộp thư thử nghiệm ở http://127.0.0.1:8025. Image MariaDB tạo schema theo `DB_NAME` và tài khoản ứng dụng có quyền trên đúng schema. Trong lần khởi tạo volume đầu tiên, `scripts/01-beautyshop-collation.sql` đọc collation hiệu lực mà MariaDB chọn cho khai báo `DEFAULT CHARSET=utf8mb4`, kiểm tra schema được chọn đang trống rồi đặt default của schema đó. [MariaDB về charset và collation](https://mariadb.com/docs/server/reference/data-types/string-data-types/character-sets/setting-character-sets-and-collations) · [Entrypoint Docker MariaDB 11.4](https://github.com/MariaDB/mariadb-docker/blob/master/11.4/docker-entrypoint.sh)

Volume đã tồn tại giữ schema và tài khoản đã tạo. Đổi `DB_NAME` trong `.env` với volume cũ không tự cấp schema mới. Preflight ở ứng dụng kiểm schema thực tế trước Flyway. Khi muốn chạy ứng dụng trong container, dùng `docker compose -f docker-compose.yml -f compose.app.yml up -d --build app`. Container dùng host `mariadb:3306` và `DB_NAME`. Java chạy trên máy host dùng cổng đã publish. Nếu cổng đã có dịch vụ local, chỉ khởi động các dịch vụ Compose còn thiếu.

## MariaDB cài trực tiếp

Chọn tên schema mới, ví dụ `beautyshop_local`. Đặt `DB_NAME` và `DB_PORT` theo kết nối local, hoặc đặt `DB_URL=jdbc:mariadb://127.0.0.1:3306/beautyshop_local`. Biến trong shell ưu tiên hơn `.env`. Với Java trên host, `DB_URL` ưu tiên hơn `DB_NAME` và `DB_PORT`. PowerShell cảnh báo nếu URL TCP đơn giản chỉ tới schema hoặc cổng khác. Compose vẫn dùng cấu hình tên và cổng riêng của nó.

Trong phiên PowerShell cấp phát schema, nạp mật khẩu quản trị riêng qua `BEAUTYSHOP_DB_ADMIN_PASSWORD` rồi chạy:

```powershell
.\scripts\provision-db.ps1 -AdminUser root -Client 'C:\Program Files\MariaDB 12.2\bin\mariadb.exe'
Remove-Item Env:BEAUTYSHOP_DB_ADMIN_PASSWORD
```

Script dùng MariaDB TCP loopback, đọc phiên bản và `COLLATION(CONVERT('' USING utf8mb4))`, kiểm tên chưa tồn tại rồi chạy `CREATE DATABASE ... CHARACTER SET utf8mb4 COLLATE <giá trị trả về>`. Nó từ chối schema đã tồn tại. Tài khoản quản trị dùng cho bước cấp phát. Sau đó dùng DBeaver hoặc client quản trị để tạo tài khoản ứng dụng với quyền giới hạn theo schema. Chọn host account khớp cách MariaDB nhận diện kết nối, ví dụ `localhost` cho kết nối cùng máy. Escape dấu gạch dưới trong tên schema ở phạm vi GRANT.

```sql
CREATE USER 'beautyshop_app'@'localhost' IDENTIFIED BY '<MAT_KHAU_RIENG>';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, DROP, INDEX, REFERENCES,
      CREATE ROUTINE, ALTER ROUTINE, EXECUTE, TRIGGER
ON `beautyshop\_local`.* TO 'beautyshop_app'@'localhost';
```

Đặt `DB_USER=beautyshop_app`, nạp `DB_PASSWORD` của tài khoản này và chạy `p00.ps1 -Task migrate` rồi `p00.ps1 -Task run`. Schema dùng tên `beautyshop_demo_*` riêng khi chạy `-Task demo`. Tách `MONGODB_URI` theo môi trường nếu cần dữ liệu đánh giá độc lập. Với IntelliJ hoặc `java -jar`, khai báo các biến trong cấu hình tiến trình. Production lấy secrets từ secret store.

## Kiểm tra trong DBeaver

Mở SQL Editor trên đúng kết nối và chọn schema cần kiểm:

```sql
SELECT DATABASE(), VERSION(), COLLATION(CONVERT('' USING utf8mb4)) AS utf8mb4_default;
SELECT SCHEMA_NAME, DEFAULT_CHARACTER_SET_NAME, DEFAULT_COLLATION_NAME
FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = DATABASE();

SELECT TABLE_NAME, COLUMN_NAME, CHARACTER_SET_NAME, COLLATION_NAME
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = DATABASE() AND COLUMN_NAME = 'ma_chien_dich'
  AND TABLE_NAME IN ('chien_dich_thong_bao', 'thu_quang_cao');

-- Chạy khi bảng flyway_schema_history đã tồn tại.
SELECT version, checksum, success FROM flyway_schema_history ORDER BY installed_rank;
```

| Trạng thái | Hành vi trước Flyway |
|---|---|
| Schema mới | Default phải là `utf8mb4` với collation hiệu lực ở truy vấn trên. Dùng script cấp schema mới nếu khác. |
| V17 đang chờ, đã có bảng cha từ V14 | Default của schema phải khớp collation thực tế của khóa cha. V17 kế thừa default này cho khóa con. Mã lỗi `BEAUTYSHOP_DB_COLLATION_MISMATCH` ghi cả giá trị thực tế và cần tương thích. |
| V17 thành công | Kiểm hai cột và FK. Flyway vẫn kiểm checksum và áp dụng phiên bản còn thiếu, Hibernate vẫn dùng `validate`. |
| V17 thất bại | Mã lỗi `BEAUTYSHOP_DB_V17_FAILED` chỉ ra checksum đã ghi. Dừng trước migrate. |
| Có bảng nhưng thiếu lịch sử, hoặc checksum khác | Đối chiếu nguồn SQL với lịch sử và schema trên bản sao. Flyway giữ `baseline-on-migrate=false`. |

Nếu database đã áp dụng V5 trước đợt FAQ UI-COPY-01 và Flyway báo khác checksum, dùng schema mới cho môi trường demo hoặc diễn tập chuyển dữ liệu trên bản sao. `-Task migrate` nâng schema và validate Flyway. `-Task run` mở web và kiểm schema bằng Hibernate.

## V17 có `success=0`

1. Ghi nhận metadata, checksum và các bảng/cột/FK hiện có. Xác định phiên bản app và SQL thật được dùng trong lần chạy lỗi. MariaDB có thể đã commit từng câu DDL, vì vậy lịch sử thất bại và phần DDL đã hoàn tất cần được đối chiếu riêng.
2. Giữ nguyên database nguồn. Sao lưu MariaDB, MongoDB và ảnh upload nếu có. Restore dump vào **server QA riêng**, trong schema có tên mới. Kiểm mã thoát, lỗi restore, toàn bộ row count, ràng buộc và lịch sử. Lưu kết quả đối chiếu trước khi thử bất kỳ thay đổi nào.
3. Nếu xác định được SQL gốc và trạng thái trước lần lỗi, ưu tiên khôi phục snapshot trước V17 lên server QA, xác nhận checksum V1–V16, kiểm collation khóa cha rồi diễn tập migrate. Nếu chỉ còn snapshot sau lỗi, lập bảng đối chiếu từng DDL cùng kiểm tra dữ liệu và FK phụ thuộc trước khi đề xuất hoàn tác trên bản sao. Với dữ liệu phát sinh sau snapshot, lập và kiểm thử phương án chuyển dữ liệu đã đối soát sang schema mới.
4. Chỉ đổi cấu hình sang schema thay thế sau khi Flyway validate, Hibernate validate, kiểm tra HTTP và dữ liệu đều đạt. Giữ snapshot và cấu hình cũ để rollback. Nếu bản triển khai mới đã nhận ghi, dừng ghi và đối soát phần dữ liệu phát sinh trước khi chuyển ngược. Việc chỉnh lịch sử hoặc sửa DDL nguồn cần phương án và phê duyệt riêng.

Bản sao dump `beautyshop_demo` đã restore thành công để kiểm tra. Phục hồi schema đến trạng thái có thể migrate tiếp còn **BLOCKED** vì thiếu SQL gốc có checksum lịch sử. [Báo cáo và bằng chứng](../reviews/FLYWAY-V17-permanent-fix.md)
