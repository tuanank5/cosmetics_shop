# FLYWAY-V17-PERMANENT-FIX · MariaDB 11.4 và 12.2

## Nguyên nhân và checksum

V14 khai báo `DEFAULT CHARSET=utf8mb4` cho `chien_dich_thong_bao`. V17 tạo `thu_quang_cao` theo default của schema. Khóa ngoại giữa hai cột `ma_chien_dich` kiểu CHAR(36) đòi collation tương thích. Khi schema mặc định `utf8mb4_unicode_ci`, chạy Flyway trần trên cả hai fixture tái hiện lỗi MariaDB 1005 tại `thu_quang_cao`. Lần kiểm tra trước xác định errno 150 trực tiếp ở MariaDB. [Đối chứng cũ](FLYWAY-V17-mariadb.md)

| Server thử nghiệm thực tế | Default server | Collation hiệu lực của `utf8mb4` |
|---|---|---|
| MariaDB 11.4.10 Windows | `latin1 / latin1_swedish_ci` | `utf8mb4_general_ci` |
| MariaDB 12.2.2 Windows | `utf8mb4 / utf8mb4_uca1400_ai_ci` | `utf8mb4_uca1400_ai_ci` |

Git log và reflog tìm thấy V17 ở `1ba4a49` và `e51b1fc` cùng blob `7402689b2538326d5150cc4269cb950a622d770c`. File hiện hành được Flyway ghi checksum `1516480124` trên cả hai fixture. V14 ghi `-1377653175`. Toàn bộ cây migration giữ Git SHA `020bd3abbc44c6d9c0ad9bedea7ae1787bcb8f96`, khớp `488ca59`. V17 trong lịch sử lỗi của `beautyshop_demo` có checksum `1490427686` và thiếu hai cột hiệu lực mà SQL hiện hành thêm trong cùng ALTER TABLE. Fixture lỗi chạy SQL hiện hành có đủ hai cột này. Không tìm thấy bản SQL hay log gốc giải thích chính xác khác biệt checksum. [Metadata cũ](../qa/FLYWAY-V17-PERMANENT-FIX/old-metadata.tsv)

## Thay đổi đã triển khai

- Java kiểm default schema, collation khóa cha/khóa con, FK và lịch sử V17 trước `migrate()` ở cả Spring Boot lẫn CLI. Với V17 đang chờ và V14 đã chạy, preflight dùng collation khóa cha thực tế. Với V17 đã thành công, nó kiểm cặp cột và FK hiện có. Khi lệch hoặc V17 lỗi, mã lỗi kèm schema, phiên bản, thông tin collation và runbook.
- PowerShell `provision-db.ps1` đọc `VERSION()` và `COLLATION(CONVERT('' USING utf8mb4))`, xác nhận tên schema chưa tồn tại, rồi tạo bằng `CREATE DATABASE ... CHARACTER SET utf8mb4 COLLATE ...`. Tài khoản cấp schema tách khỏi tài khoản chạy app. `p00.ps1` cảnh báo khi `DB_URL` xung đột với tên/cổng trong cấu hình local.
- Docker giữ image `mariadb:11.4` và thêm SQL init cho lần tạo data directory đầu tiên. Script dùng default charset thực tế, yêu cầu schema trống rồi chạy `ALTER DATABASE CHARACTER SET utf8mb4 COLLATE ...` trên schema được chọn. Volume cũ đi qua kiểm tra Java. [Entrypoint MariaDB 11.4](https://github.com/MariaDB/mariadb-docker/blob/master/11.4/docker-entrypoint.sh)
- Flyway phải vượt qua V17 trước khi chạy migration mới. Giữ nguyên V14/V17 bảo vệ việc validate các schema đã áp dụng lịch sử chính thức. [Thiết lập Windows, Docker và truy vấn DBeaver](../deployment/01-local-db-and-flyway.md)

## Ma trận kiểm thử

| Kiểm tra | Trạng thái |
|---|---|
| MariaDB 11.4.10 và 12.2.2, quy trình PowerShell | PASS trên hai server Windows cô lập. Tạo schema mới, từ chối tên đã tồn tại, khởi động bằng user giới hạn theo schema. |
| Schema mới, V1–V16 giữ lịch sử, lỗi thực ở V17, schema đã hoàn tất | PASS. 3 ca trên mỗi phiên bản. Kiểm fail-fast trước lịch sử, lịch sử V16 khi bị chặn, V17 thành công và giữ trạng thái dở dang sau lỗi. |
| Flyway, Hibernate, Tomcat và HTTP | PASS trên cả hai phiên bản. 22 bản ghi thành công, cao nhất V23. Kiểm FK và checksum, CLI validate, Spring Boot dev validate và GET / 200. |
| Maven sạch và đóng gói | PASS. 517 ca, 303 đạt, 214 bỏ qua theo điều kiện, 0 lỗi. Ba ca collation chạy riêng trên từng phiên bản. |
| Hồi quy MariaDB 12.2.2 | PASS. 52 đạt, 3 bỏ qua theo điều kiện. Gồm OAuth callback, COD, MoMo mock, voucher và đổi trả. |
| SQL init Compose | PASS khi chạy đúng file init bằng client MariaDB trên cả hai phiên bản. Từ chối schema đã migrate. `docker compose config --quiet` PASS. |
| Container mới, volume cũ và app chạy trong container | BLOCKED. Docker Desktop không phục vụ truy vấn container. Luồng kiểm chứng dùng server MariaDB native nên chưa xác nhận entrypoint và vòng đời volume Docker ở lần này. |
| Hoàn tác V17 đã lỗi dở trên bản sao dữ liệu demo | BLOCKED. Đã khôi phục dump vào server QA, giữ được lịch sử lỗi. Thiếu SQL gốc có checksum lỗi và snapshot trước DDL để diễn tập hoàn tác an toàn. |

[MariaDB 11.4.10](../qa/FLYWAY-V17-PERMANENT-FIX/11.4.10.txt) · [MariaDB 12.2.2](../qa/FLYWAY-V17-PERMANENT-FIX/12.2.2.txt) · [Kịch bản QA](../qa/FLYWAY-V17-PERMANENT-FIX/run.ps1)

## Bản sao khôi phục và rollback

Truy vấn chỉ đọc trên `beautyshop_demo` thấy 5/7 cột V17 ở bảng chiến dịch, ba bảng đầu của V17 và FK số hiện hữu. Bảng `thu_quang_cao` và các bảng sau nó chưa có. Metadata không cho biết đối tượng nào tồn tại trước lần lỗi. Restore dump vào MariaDB 12.2.2 riêng trả mã 0. Bản restore có 53 đối tượng bảng/sequence, 68 FK, 9 người dùng, 127 đơn hàng và 0 chiến dịch. Số dòng trên là số đo của snapshot, chưa đối chiếu với dòng dữ liệu hiện tại của database gốc. Bản restore vẫn bị preflight chặn đúng mã V17 failed. Truy vấn V17 lần cuối trên database gốc xác nhận `17 / 1490427686 / 0`. Dùng runbook để đối chiếu lịch sử và chọn snapshot trước V17 hoặc chuyển dữ liệu bằng phương án riêng đã kiểm thử. Rollback ứng dụng bằng cách quay lại bản JAR trước thay đổi. Rollback chuyển dữ liệu cần dừng ghi và đối soát phần thay đổi phát sinh trước khi chuyển lại kết nối. [Runbook phục hồi](../deployment/01-local-db-and-flyway.md)
