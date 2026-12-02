# CLEANUP-08 · Dọn mã chết và mã cũ

Baseline `9b0205e`. Phạm vi dựa vào [kết quả xác minh](../audit/07_CLEANUP_VERIFICATION_RESULT.md).

- B01/B02 bỏ import thừa trong `Checkout_Controller` và `BangChungDoiTra_Service`. F02 bỏ hai file giữ chỗ 0 byte trong `static/img` và `static/js`.
- B04 chuyển `DoiTraFixture` sang API phân trang rồi bỏ hai overload một tham số trong `SauMua_Service` và `DoiTra_Repository`. Phép thử repository MariaDB giữ đúng thứ tự, tổng theo owner/Admin và tra cứu theo mã đơn.
- D09/D10/D13 thêm [V25 của native vector](../../src/main/resources/db/vector/V25__bo_metadata_lap_chi_muc_vector.sql). Writer native ngừng ghi ba trường suy ra từ mã đoạn. Writer JSON V24 tiếp tục ghi ba trường theo schema hiện hành. `VectorMariaDbTest` kiểm schema tương ứng. Ca thử V22→V25 giữ được vector đã có. Cả native và JSON cho cùng top-k và cùng kết quả khi reindex, đổi hoặc xóa đoạn, với embedding fixture.
- Giữ D04, D08 và các mục còn thiếu bằng chứng từ báo cáo 07. Hai cột OAuth V6 chứa lịch sử chưa backfill của Admin trong fixture. Mốc sửa giỏ còn cần hồi quy E2E. `ReturnStatus.buocTiepTheo()` còn cần xác nhận API Java và hồi quy hồ sơ cũ. ScrollTrigger còn cần bằng chứng về URL public. Các cột snapshot và metadata vận hành còn lại tiếp tục được giữ.

## Kiểm chứng

- Lệnh kiểm bắt buộc `mvn test` và `mvn -DskipTests package` chạy offline bằng cache tại workspace, cùng dừng khi javac đóng ZipFS của dependency Netty. Compile trực tiếp với `--release 21` và classpath đã phân giải hoàn tất cả 295 tệp Java.
- Surefire chạy trực tiếp trên output đã biên dịch, **81 PASS, 0 FAIL, 0 ERROR, 0 SKIP**. Đóng gói trực tiếp thành công. JAR có favicon, app.js và V25, hai file giữ chỗ đã vắng mặt. Chưa có kết quả PASS của toàn bộ Maven lifecycle hoặc integration suite HTTP. Log ở `target/v07/implementation-verified.log`, `target/v07/implementation-package.log`, `target/v07/implementation-vector.log` và `target/v07/implementation-returns.log`.
- MariaDB 12.2.2 fixture chạy loopback 49317 và đã dừng sau kiểm. V25 chỉ áp trên schema thử. Không thực hiện migration trên database chính.
- Git báo Permission denied khi tạo `.git/refs/heads/cleanup-dead-legacy.lock`. Thay đổi nằm trong working tree để chủ repo có thể kiểm và commit trên nhánh. Chưa tạo nhánh, commit hoặc merge. Trạng thái sửa sẵn của `AGENTS.md` và các báo cáo kiểm toán được giữ.
