# REVIEW-06 — Đánh giá sau giao hàng

## Baseline và phạm vi

- Branch `feat/review06-customer-ux` xuất phát từ `origin/main` tại `e4c7d3d`, đã chứa DATA-AI-01 (`728810b`).
- Màn hình thiếu lối vào trước khi sửa là [danh sách đơn trên cổng 8080](http://127.0.0.1:8080/orders). Template baseline chỉ có “Xem đơn”. Chi tiết `/orders/{id}` có liên kết chữ cho đơn đã giao với cùng nhãn ở cả hai trạng thái. HTTP guest trên 8080 trả 302 về đăng nhập. Cổng 8081 chưa có ứng dụng tại preflight, sau đó dùng cho fixture. Bỏ qua đăng nhập và thao tác ghi trên instance đang chạy ở 8080 vì chưa xác minh được cấu hình DB của tiến trình đó.
- Danh sách và chi tiết đơn hiển thị CTA riêng cho mỗi dòng đã giao. Trang tài khoản dẫn đến danh sách đã lọc theo `DELIVERED`. MariaDB đọc các dòng đủ điều kiện theo lô và MongoDB đọc các mã đã đánh giá theo người mua.
- Giữ endpoint tạo/sửa, phát hành sau duyệt và các truy vấn phân trang công khai. Tạo trùng trả 409 và dẫn về đánh giá đã có. Gửi lại nội dung sửa giống hệt giữ nguyên phiên bản và trạng thái hiển thị. Lệnh duyệt và ẩn đều so phiên bản tại thao tác ghi MongoDB.
- Không có migration mới. Flyway khởi tạo fixture MariaDB trống bằng 25 migration có sẵn đến V27. Integration dùng MongoDB fixture riêng, còn smoke HTTP dùng cơ sở MongoDB riêng cho trình duyệt. Dữ liệu kiểm thử nằm trong fixture cục bộ. Thay đổi cục bộ trong `AGENTS.md` được giữ ngoài branch diff.

## Kết quả

| Trạng thái | Kiểm tra | Bằng chứng |
| --- | --- | --- |
| PASS | Java 21, `mvn -B test` | 329 đạt, 221 bỏ qua theo điều kiện môi trường, 0 lỗi |
| PASS | `mvn -B -DskipTests package` | JAR Spring Boot đóng gói thành công |
| PASS | `SauMua_MongoDanhGia_Test` và `MongoDanhGia_Store_Test` với MariaDB/MongoDB thật | 13 đạt, 2 bỏ qua theo cấu hình. Chủ đơn và người khác, đơn chưa giao, POST thiếu CSRF, gửi trùng, sửa lặp, phiên bản cũ, ẩn, điểm trung bình, phân trang, HTML escaping |
| PASS | Chrome 1440px và 390px trên cổng 8081 | 21 kiểm tra. Đơn đã giao 8 ngày vẫn có CTA, sử dụng bàn phím và nhãn radio, gửi và thấy liên kết sửa, bình luận chờ duyệt được giữ ngoài storefront. [Kết quả trình duyệt](browser-smoke.json) |
| PASS | Storefront khi ứng dụng fixture trỏ tới cổng MongoDB không có dịch vụ | HTTP 200, cảnh báo rõ, không hiện số sao, số lượng hoặc trạng thái rỗng gây nhầm. [Kết quả](mongo-unavailable.json) |
| PASS | Hồi quy trong bộ mặc định và các ca fixture liên quan | Auth, catalog, cart, checkout, wishlist, review và chat/RAG theo dữ liệu hoặc mock của từng test |
| SKIPPED | Kiểm thử độc lập bằng trình đọc màn hình, đăng nhập kiểm tra trên instance 8080 và gọi dịch vụ AI live | Kiểm tra nhãn HTML và bàn phím bằng Chrome. Luồng có đăng nhập kiểm trên fixture 8081. |

Ảnh Chrome gồm [danh sách 1440px](../../ui/screenshots/REVIEW-06/orders-1440.webp), [danh sách 390px](../../ui/screenshots/REVIEW-06/orders-390.webp), [form 1440px](../../ui/screenshots/REVIEW-06/review-1440.webp) và [form 390px](../../ui/screenshots/REVIEW-06/review-390.webp).
