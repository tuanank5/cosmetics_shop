# Runtime Docker và Chrome

Kiểm tra trước thay đổi trên Java ở cổng 8081. Thuộc tính JVM `user.dir` trỏ tới checkout E, contact.js đã biên dịch khớp SHA-256 của source ban đầu. Không có build metadata để khẳng định SHA của toàn bộ tiến trình.

Trên lượt chạy container thành công, Chrome nhận HTTP 200 tại /, /products, /cart, /login, /shop/contact và chín URL chính sách trong chế độ preview. Container chạy Temurin 21.0.13.1, UID/GID 999. Mạng và volume MariaDB 11.4, Redis, MongoDB, Mailpit thuộc project beautyshop-footer-qa.

| Viewport | Cột footer | Kênh ngoài mặc định trong popup | Kênh ngoài với cấu hình fixture |
| --- | --- | --- | --- |
| 320 | 1 | 1 | 5 |
| 390 | 1 | 1 | 5 |
| 768 | 2 | 1 | 5 |
| 1024 | 2 | 1 | 5 |
| 1440 | 4 | 1 | 5 |

Chrome xác nhận kích thước launcher, hai launcher tách vị trí, không tràn ngang, icon Zalo tải được, đúng href hotline/Zalo, trạng thái Maps, Facebook, Instagram và Messenger. Enter mở, focus vào nút đóng, Escape đóng và trả focus, click nền và nút đóng hoạt động. AI mở được sau đó. Không có lỗi console ở lượt chạy đạt. Liên kết ngoài được đối chiếu href và target, không gửi người dùng tới các tài khoản fixture.

Sau lượt trên, chỉnh validator Maps và volume uploads, chạy lại Maven và build Docker thành công. Image cuối bắt đầu khởi tạo JPA, thư mục uploads ghi được với UID 999. Trong lần kiểm tra HTTP cuối, ổ C cạn dung lượng và API Linux Engine của Docker Desktop trả 500 cả với lệnh version. HTTP cuối ở 18410 hết thời gian chờ. Không khởi động lại Docker Desktop vì có các dịch vụ khác đang sử dụng. Trạng thái phục vụ của các container sau sự cố chưa xác minh được.
