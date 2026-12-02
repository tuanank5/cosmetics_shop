# AI-ROBOT · Linh vật tư vấn BeautyShop

Robot dùng SVG nhiều lớp dựng trực tiếp bằng Thymeleaf. Nút mở và avatar dùng chung hình học và bảng gradient. CSS chuyển động từng nhóm SVG. JavaScript đồng bộ biểu cảm với dialog, request và phản hồi từ `/chat`. Nút rộng 92 px trên desktop và 68 px trên mobile. Giỏ hàng, checkout và chi tiết sản phẩm dùng vị trí inline trong footer.

| Tương tác | Biểu hiện |
| --- | --- |
| Chờ | Bay nhẹ 5 px, bóng thu lại, đầu và ăng-ten nghiêng, mắt chớp |
| Rê chuột | Mắt hướng về con trỏ, sáng lên, tay chào |
| Mở chat | Avatar vẫy chào, con trỏ nhập nằm trong ô câu hỏi |
| Chờ phản hồi | Mắt nhìn lên, đèn ăng-ten nhấp nháy |
| Nhận phản hồi | Miệng và tay cử động ngắn rồi nghỉ |
| Lỗi hoặc AI chưa sẵn sàng | Đầu nghiêng, mắt đổi màu, hiển thị thông báo và nút thử lại |

## Kiểm chứng

- Java 21, `mvn -B test` đạt 511 ca được phát hiện, 302 chạy đạt, 209 bỏ qua. `mvn -B -DskipTests package` thành công. [Test](../qa/AI-ROBOT/maven-test.txt) · [Package](../qa/AI-ROBOT/maven-package.txt).
- Chrome chạy ứng dụng Spring Boot profile dev trên MariaDB fixture riêng, với dữ liệu danh mục tổng hợp. Luồng hỏi đáp dùng GET/POST, CSRF và HTML của controller thật. AI tắt và API key để trống. Câu hỏi xếp hạng kích hoạt trạng thái nói. Câu hỏi tìm sản phẩm kích hoạt thông báo AI chưa sẵn sàng cùng thẻ từ catalog dự phòng.
- Kiểm tra transform bay và chớp mắt theo thời gian, hoạt ảnh vẫy, mở/đóng, Enter, Space, Escape, Shift+Enter, focus, một POST khi submit hai lần, validation máy chủ, thử lại thủ công, ảnh, thương hiệu, giá và liên kết sản phẩm. Kiểm tra widget liên hệ, chế độ giảm chuyển động, dashboard Admin và tràn ngang ở 320, 390, 768, 1024, 1440 px. [Kịch bản](../qa/AI-ROBOT/browser.py) · [Kết quả](../qa/AI-ROBOT/browser.json).
- CSS và JavaScript của widget tăng tổng cộng khoảng 1,5 KiB khi so sánh nội dung gzip với bản gốc. Fragment SVG nguồn khoảng 1 KiB gzip. Đây là số đo tài nguyên, chưa đo FPS hay dung lượng truyền của cả trang trên điện thoại thật.
- Video và ảnh chụp từ trình duyệt thật. [Video](../ui/screenshots/AI-ROBOT/robot-demo.webm) · [Trang chủ](../ui/screenshots/AI-ROBOT/robot-storefront.webp) · [Thẻ sản phẩm](../ui/screenshots/AI-ROBOT/robot-product.webp) · [Chat ở 320 px](../ui/screenshots/AI-ROBOT/chat-320.webp).
- Chưa gọi model bên ngoài bằng API key thật, kiểm tra Safari/iOS vật lý hoặc đối soát lịch sử đã lưu trong MongoDB. Widget sử dụng cùng URL và các trường POST như trước.

Để chạy lại sau khi package, dùng Chrome, Python Playwright với ffmpeg đã cài, MariaDB 12.2 và Java 21, rồi chạy `./docs/qa/AI-ROBOT/run.ps1` từ gốc worktree. Fixture dùng cổng 33436 và 18436 trên loopback.
