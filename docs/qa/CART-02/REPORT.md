# CART-02 — Đơn giản hóa tóm tắt giỏ hàng

Nhánh `feat/cart02-simple-summary` bắt đầu từ `origin/main` tại `447c74a12c01c63722e222d9c5d14d0f4abe38ae`. Commit DATA-AI-01 `728810b` nằm trong lịch sử baseline.

## Thay đổi

- [Trang giỏ hàng](../../../src/main/resources/templates/cart/index.html) hiển thị tổng tiền hàng trước ưu đãi, ghi chú về bước thanh toán và nút đi tiếp theo vai trò. Tổng tiền lấy từ đơn giá hiện hành nhân số lượng từng SKU.
- [Controller](../../../src/main/java/com/beautyshop/controller/GioHang_Controller.java) bỏ xử lý báo giá cho tham số `hang` và `ship` cũ trên `GET /cart`. Hai tham số được bỏ qua khi mở lại liên kết cũ.
- [CSS](../../../src/main/resources/static/css/storefront.css) chỉnh khoảng cách và cỡ chữ trong khối tổng, giới hạn trong `.cart-page`. Cơ chế cập nhật tổng sau thay đổi số lượng tiếp tục dùng cấu trúc `dl` hiện hành.
- [Kiểm thử MVC](../../../src/test/java/com/beautyshop/controller/GioHangPagesTest.java) bao phủ giỏ Guest khi mở liên kết cũ và nút thanh toán của Customer.

## Kiểm chứng

Java 21.0.13.1, Maven 3.9.15, MariaDB 12.2.2 và MongoDB 6.0. Fixture tích hợp và fixture trình duyệt chạy trên máy hiện tại với tiến trình cơ sở dữ liệu riêng. Fixture trình duyệt nạp 31 sản phẩm và 32 SKU từ bộ seed có sẵn. Mọi thao tác dữ liệu và giỏ chạy trên fixture riêng.

| Kiểm tra | Trạng thái | Kết quả |
| --- | --- | --- |
| `mvn -B test` theo cấu hình CI mặc định | PASS | 330 PASS, 221 SKIPPED theo điều kiện của bộ test, 0 lỗi. |
| Kiểm thử tập trung với MariaDB | PASS | 115/115. Bao phủ giỏ Guest/Customer, BigDecimal, hợp nhất giỏ, tồn kho, CSRF 403 và 404, COD, hai loại voucher và phí giao hàng. Test truy vấn thô ghi 1 SELECT cho mỗi lượt đọc giỏ có 1 và 7 SKU khi trì hoãn tác vụ lập chỉ mục nền trong fixture. |
| Hồi quy mở rộng với MariaDB và MongoDB | FAIL | 578 ca, 2 lỗi assertion, 69 SKIPPED. `DocView_MariaDb_Test` quan sát 4 và 1 SELECT qua bộ đếm toàn server rồi qua khi chạy tập trung. `TuVanRag_MariaDb_Test` không thấy thông báo dự kiến sau khi tắt sản phẩm fixture. Các lớp MVC giỏ hàng, checkout và tích hợp COD, voucher, đăng nhập, đánh giá MongoDB đã qua trong lượt này. |
| `mvn -B -DskipTests package` | PASS | Tạo JAR Spring Boot. |
| Chrome 1440 × 900, Guest | PASS | Giỏ trống, một và hai SKU, tăng/giảm/xóa qua giao diện, tổng hai SKU 750.000 ₫. Nút thanh toán chuyển Guest sang đăng nhập. [Ảnh desktop](../../ui/screenshots/CART-02/guest-desktop-1440.webp) |
| Chrome 390 × 844, Customer | PASS | Giỏ Guest mang sang tài khoản sau đăng nhập. Tổng 355.000 ₫, điều khiển và nút thanh toán bấm được, trang không cuộn ngang. [Ảnh mobile](../../ui/screenshots/CART-02/customer-mobile-390.webp) |
| Báo giá tại checkout | PASS | Checkout nhận hai mã. Từ 355.000 ₫ tiền hàng cộng 25.000 ₫ phí giao, mã hàng giảm 35.500 ₫ và mã vận chuyển giảm 10.000 ₫. Tổng báo giá 334.500 ₫. [Kết quả trình duyệt](browser-smoke.json) |
| Script VM cũ của BIZ-UX-01 | FAIL | Script dừng tại phép so sánh số lượng ở dòng 180. Đã đối chiếu cả script và `cart.js` với baseline, hai đầu vào giống hệt. Ca tăng/giảm và cập nhật tiền hàng đã qua trên Chrome. |
| `git diff --check` | PASS | Đã kiểm tra các đường dẫn thay đổi trước khi commit. |

## Dữ liệu và phạm vi

Task không cần migration. Flyway áp dụng 25 migration hiện có tới V27 trên schema fixture trình duyệt. Sau smoke, fixture vẫn có 31 sản phẩm, 32 SKU và 0 đơn, hai SKU đã dùng đều giữ giá và tồn ban đầu. Luồng ghi `/cart/items`, bảo vệ CSRF, hợp nhất giỏ sau đăng nhập và báo giá checkout tiếp tục dùng các hợp đồng hiện hành. Smoke trình duyệt dừng ở báo giá. Đặt hàng và hồi quy backend được kiểm tra trong Maven trên fixture chuyên biệt.
