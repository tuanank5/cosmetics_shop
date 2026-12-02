# OAUTH-26 · Lưu lịch sử và bỏ cột OAuth V6

Phạm vi là `nguoi_dung.nha_cung_cap_oauth` và `nguoi_dung.ma_danh_tinh_oauth`. [V26](../../src/main/resources/db/migration/V26__luu_tru_va_bo_oauth_legacy.sql) sao chép các cặp V6 còn tồn tại vào `luu_tru_oauth_v6` theo mã tài khoản và vai trò tại thời điểm migration, gồm cả Admin. Mỗi cặp là một snapshot lịch sử. Sau khi lệnh sao chép thành công, một ALTER TABLE bỏ hai cột, CHECK và unique index V6. `danh_tinh_oauth` vẫn là nguồn duy nhất của liên kết đang hoạt động. Không có lệnh ghi vào bảng liên kết hoặc thay đổi vai trò.

## Truy vết xác thực

- Google đi qua OIDC, GitHub đi qua user-info và kiểm chứng email. Cả hai cung cấp provider và subject cho luồng xử lý OAuth. [OAuth2NguoiDung_Service](../../src/main/java/com/beautyshop/security/OAuth2NguoiDung_Service.java)
- Lookup theo provider/subject, liên kết, gỡ liên kết và kiểm khóa tài khoản dựa trên `DanhTinhOAuth_Repository`, `NguoiDung_Repository` và phiên bản xác thực. [DanhTinhOAuth_Service](../../src/main/java/com/beautyshop/service/DanhTinhOAuth_Service.java)
- Code runtime không có ánh xạ hoặc truy vấn hai tên V6. V6 và backfill V7 được giữ để database mới có thể replay lịch sử Flyway. Test nâng cấp vẫn dùng cột V6 đúng ở bước chuẩn bị fixture cũ.

## Trước khi chạy trên dữ liệu chính

1. Tạm dừng rollout tự động cho đến khi kiểm xong bản sao và luồng xác thực. Khóa cửa sổ ghi trong lúc chụp dữ liệu trước và sau migration.
2. Sao lưu mã hóa schema trước V26 bằng quy trình backup đã duyệt và xác minh khôi phục trên schema riêng. Backup trước V26 giữ cả cột và ràng buộc V6 để phục hồi khi cần. Subject OAuth là dữ liệu định danh. Chỉ đưa số lượng vào log kiểm toán.
3. Đối chiếu bản ghi V6 với liên kết hiện hành bằng truy vấn số lượng dưới đây. Lưu số tổng theo vai trò. Trường hợp khác chủ, không còn liên kết hoặc Admin được giữ như lịch sử. Mọi quyết định tái liên kết thuộc luồng chứng minh danh tính hiện hành.

```sql
SELECT u.vai_tro,
       COUNT(*) AS legacy_pairs,
       SUM(CASE WHEN d.ma_nguoi_dung = u.ma_nguoi_dung THEN 1 ELSE 0 END) AS same_owner,
       SUM(CASE WHEN d.ma_nguoi_dung <> u.ma_nguoi_dung THEN 1 ELSE 0 END) AS different_owner,
       SUM(CASE WHEN d.ma_danh_tinh IS NULL THEN 1 ELSE 0 END) AS no_active_link
FROM nguoi_dung u
LEFT JOIN danh_tinh_oauth d
  ON d.nha_cung_cap = u.nha_cung_cap_oauth
 AND d.ma_dinh_danh_nha_cung_cap = u.ma_danh_tinh_oauth
WHERE u.nha_cung_cap_oauth IS NOT NULL OR u.ma_danh_tinh_oauth IS NOT NULL
GROUP BY u.vai_tro;
```

4. Sau V26, so `COUNT(*) GROUP BY vai_tro` trên `luu_tru_oauth_v6` với số tổng trên. Kiểm số dòng liên kết hiện hành và ràng buộc của `danh_tinh_oauth` trước và sau. Kiểm truy cập vào bảng lưu lịch sử theo quyền vận hành. Với lỗi sau bước tạo hoặc sao chép archive, giữ dữ liệu lại để điều tra và xác minh trạng thái schema trước khi xử lý Flyway.

## Kết quả thử nghiệm

- MariaDB 12.2.2 trên loopback, schema riêng. Fresh install áp dụng 24 migration lõi đến V26, với archive rỗng. Hai ca nâng cấp V5/V6 đều PASS. Fixture V6 lưu 3 cặp (1 Admin và 2 Customer), trong khi bảng OAuth hiện hành còn đúng 1 liên kết Customer. Cột, CHECK và unique index V6 đều vắng mặt sau nâng cấp. Flyway validate và migrate lại thành công, lần chạy lại áp 0 migration.
- 6/6 test cấu hình provider, trạng thái yêu cầu OAuth và service thật trên schema mới PASS. Test JPA dùng chứng cứ OAuth giả lập, xác nhận cả hai provider trên cùng tài khoản, từ chối đăng nhập bằng email trùng khi chưa liên kết, gỡ liên kết, tăng phiên bản xác thực và từ chối Admin có snapshot lịch sử. Không sử dụng Google/GitHub thật.
- Suite callback và xác thực đa phương thức trên MariaDB áp V26 đạt 18 PASS / 2 SKIP / 0 FAIL / 0 ERROR. Hai test WebKit cần script trình duyệt được đánh dấu SKIP theo điều kiện có sẵn. Lượt đầu bị chặn bởi `toRealPath` của controller ảnh demo. Lượt chạy được kiểm chứng dùng initializer trong output test riêng để loại đúng bean ảnh demo khỏi context fixture, giữ nguyên luồng OAuth, security filter, test và assertion. Callback Google/GitHub dùng provider giả lập, qua luồng đăng nhập, liên kết, gỡ liên kết, phân quyền và thu hồi phiên.
- Compile trực tiếp 296 tệp với target Java 21 và đóng gói Spring Boot JAR thành công. JAR chứa V26 và cả hai `.gitkeep`. Maven lifecycle chuẩn `test` / `-DskipTests package` còn gặp lỗi ZipFS ở dependency Netty trong phiên Windows này. `git diff --check` đã qua. Không có diff ở migration cũ hoặc `.gitkeep`.
- Log fixture ở `target/v07/oauth26-upgrade.log`, `target/v07/oauth26-fresh.log`, `target/v07/oauth26-http.log` và `target/v07/oauth26-jar.log`. Git từ chối tạo nhánh `oauth-v26-legacy` vì khóa ref không ghi được. Chưa tạo commit hay áp dụng V26 trên dữ liệu chính.
