# Cách đọc và trình bày bộ kiểm thử

## Unit Test của Service

Mở [DonHangTransitionsTest](../../src/test/java/com/beautyshop/service/DonHangTransitionsTest.java). Mỗi test có một mã đơn cố định của Mockito. Test tạo `DonHang_Service` thật, cài sẵn kết quả cho repository rồi gọi phương thức cần kiểm tra. `assertThatThrownBy` kiểm tra lỗi nghiệp vụ. `verifyNoInteractions(kho, voucher)` kiểm tra thêm hệ quả là hệ thống chưa trả tồn hoặc lượt voucher. Ca gửi lại hủy thiết lập trạng thái CANCELLED và kiểm tra service chỉ khóa/đọc đơn. Hai lần hủy được kiểm chứng ở tầng HTTP.

Trong [CheckoutIntegrityTest](../../src/test/java/com/beautyshop/service/CheckoutIntegrityTest.java), giá client/giỏ khác giá SKU đã khóa. Assertion trên số tiền `BigDecimal`, thứ tự nghiệp vụ và lời gọi lưu kiểm tra server tính đúng, phí ship và voucher đúng hợp đồng. Mock dependency giúp đặt chính xác điều kiện lỗi và tách nhánh khỏi lưu trữ, thời gian, gateway. Một mock trả kết quả theo setup, nên test không tự chứng minh ràng buộc SQL hoặc rollback.

## MockMvc và Spring Security

Mở [DonHangPagesTest](../../src/test/java/com/beautyshop/controller/DonHangPagesTest.java) và [AdminDonHangPagesTest](../../src/test/java/com/beautyshop/controller/admin/AdminDonHangPagesTest.java). `@WebMvcTest` dựng bộ lọc và DispatcherServlet rồi gửi request trong JVM. `@Import(Security_Config.class)` đưa cấu hình thật vào slice. `@MockitoBean` giúp điều khiển kết quả Service. `.with(user(...).roles(...))` mô phỏng principal đã xác thực, `.with(csrf())` thêm token kiểm thử hợp lệ. `status()`, `redirectedUrl()` và `flash()` lần lượt khóa hợp đồng HTTP, đích PRG và thông báo cho bước GET. Với enum sai, Spring trả 400 ở bước binding nên service phải chưa được gọi.

Ca 404 trên MockMvc dùng lỗi giả lập từ Service. Ca Customer thứ hai trên Newman đăng nhập thật và truy cập ID của đơn do Customer thứ nhất tạo. Mỗi ca xác nhận một ranh giới khác nhau.

## Integration Test và giao dịch

Mở [DonHangCOD_MariaDb_Test](../../src/test/java/com/beautyshop/integration/DonHangCOD_MariaDb_Test.java) và tìm `haiCustomerTranhSkuVaRollbackKhoVoucherVaGio`. Hai khách thực thi với hai ngữ cảnh, cùng có cơ hội mua SKU. Đọc lại cơ sở dữ liệu để chứng minh kết quả tồn, số đơn và giỏ sau commit/rollback. `@Transactional` trên Service tổ chức khóa, kiểm tra lại, ghi đơn, ghi xuất kho/voucher và làm rỗng giỏ trong một giao dịch. Kiểm lỗi giữa luồng mà kiểm cả dữ liệu sau giao dịch mới phát hiện ghi dở dang. Test chỉ gọi đối tượng bằng `new` không đi qua Spring proxy, nên test unit không thực thi `@Transactional`.

[Momo_MariaDb_Test](../../src/test/java/com/beautyshop/integration/Momo_MariaDb_Test.java) dùng adapter mock và chữ ký sinh trong phiên test. IPN trùng và callback đồng thời phải giữ đúng một lần trừ tồn và chốt lượt. [ThongKe_MariaDb_Test](../../src/test/java/com/beautyshop/integration/ThongKe_MariaDb_Test.java) đặt giao dịch quanh ranh giới giờ Việt Nam và đối chiếu thu tiền; yêu cầu thời gian sai được kiểm ở AdminDashboardPagesTest.

## Postman với HTML, session và CSRF

Mỗi thư mục chạy theo thứ tự. Request đầu tiên xác nhận catalog fixture. GET form đọc input ẩn `_csrf`; POST login gửi `username`, `password` và token đó. Cookie jar lưu `JSESSIONID`, kể cả khi server đổi ID sau login. Request GET của phiên đã xác thực đọc token mới. POST dữ liệu gửi form URL-encoded. Đăng xuất trước khi đổi vai trò. Tắt tự theo redirect để kiểm mã 302 và Location. Request GET kế tiếp mới kiểm flash và dữ liệu render.

ID biến thể lấy từ form thêm giỏ, mã báo giá và địa chỉ từ form checkout, mã đơn từ Location của POST checkout, ID voucher từ link edit. Assertion về chính xác tổng Dashboard phụ thuộc fixture 150.000 đồng/SKU và ship 25.000 đồng; chỉ tính COD đã thu và MoMo mock đã báo PAID. Báo cáo máy chỉ lưu status, tên assertion và kết quả.

## Chẩn đoán

| Triệu chứng | Kiểm tra |
| --- | --- |
| 302 bất ngờ tới login | Kiểm cookie hiện hành, thứ tự login, auto-follow redirect và trạng thái phiên trong cookie jar. |
| 403 | Kiểm phân quyền và token thuộc cùng phiên trước khi kết luận. Có ca thiết kế gửi thiếu CSRF để xác nhận cơ chế này. |
| POST trả 200 | Đọc lỗi field, lỗi global hoặc điều kiện miền trên HTML. HTTP 200 không chứng minh ghi thành công. |
| POST trả 302 nhưng dữ liệu chưa đổi | Đọc GET tại Location. Flash có thể là lỗi; đối chiếu trạng thái, số lượng hoặc giá trị mới. |
| Surefire SKIP | Xem điều kiện `@EnabledIfEnvironmentVariable`, profile và hạ tầng của test. |
| Flyway từ chối khởi động | Kiểm URL của schema QA và collation server mặc định. Không đổi migration đã áp dụng. |
| Newman không khởi chạy | Kiểm Java/Maven, MariaDB Windows, Node/npm, cổng loopback, schema v2.1 và npm cache trong repo. |
