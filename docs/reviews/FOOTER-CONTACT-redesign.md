# BeautyShop · Footer và liên hệ

Checkout E, nhánh `feat/footer-contact-redesign`. Bắt đầu từ `dc9fe0f`, trùng GitHub main khi fetch. Commit giao diện `543a404`, Docker `d17d6c3`. Các file chưa được theo dõi của owner giữ nguyên.

Footer cũ gom chính sách và tài khoản vào cùng một nhóm. Footer mới có bốn nhóm, chính sách chia lưới, nhóm tài khoản thu gọn vẫn phân quyền. Footer và popup dùng chung danh sách kênh đã kiểm tra. Facebook và Instagram chưa cấu hình hiển thị biểu tượng mờ trong hàng mạng xã hội. Số gọi 0345749384 và Zalo hoạt động mặc định. Chỉ mở Maps khi có HTTPS thuộc host và dạng đường dẫn cho phép. Chủ cửa hàng chưa cung cấp Facebook, Instagram, Messenger, email, địa chỉ và địa điểm Maps. Trạng thái duyệt nội dung chính sách giữ theo cấu hình hiện hành.

Các file giao diện gồm fragments/footer.html, fragments/contact.html, css/contact.css, css/storefront.css, js/contact.js, img/contact-icons.svg và img/brand/zalo.svg. Logo Zalo dùng đường vector từ [Simple Icons](https://github.com/simple-icons/simple-icons/blob/develop/icons/zalo.svg). Backend và cấu hình gồm LienHeCuaHang.java, GiaoDien_Advice.java, LienHeCuaHangTest.java và .env.example. Đóng gói gồm Dockerfile, .dockerignore, compose.app.yml và README.md.

| Kiểm tra | Kết quả |
| --- | --- |
| Maven JDK 21, bản sao source và ảnh catalog riêng để tránh ghi vào target của Java ở 8081 | PASS, 303 đạt, 209 SKIPPED, 0 lỗi |
| Maven package, Node syntax và git diff --check | PASS |
| Docker Compose config và build multi-stage từ checkout E | PASS |
| Kiểm tra image | Build context chỉ nhận pom, src/main và ảnh catalog theo mẫu. Runtime dùng JRE 21, tài khoản beautyshop. Biến kết nối được truyền khi chạy |
| Docker HTTP và browser trước lần build cuối | PASS trên hai cấu hình kênh. Chi tiết ở bằng chứng runtime |
| Docker HTTP trên image cuối | BLOCKED, API Docker Desktop trả HTTP 500, cổng web QA timeout |
| Website thật của các kênh tùy chọn | SKIPPED, thiếu URL chính thức |
| Schema | Không thêm migration. Flyway khởi tạo database QA riêng |

Lượt đầu thiếu thư mục ảnh catalog trên image và bản sao test. Đã đưa assets vào cả hai, chạy lại thành công. Ổ C từng hết chỗ trong lần kiểm tra cuối. Bộ driver Playwright vừa cài và cache bánh xe Python của lượt QA đã chuyển tới D:\beautyshop-footer-build-qa để giải phóng chỗ.

Bằng chứng trong [docs/qa/FOOTER-CONTACT](../qa/FOOTER-CONTACT/) và [ảnh desktop/mobile](../ui/screenshots/FOOTER-CONTACT/). Project Docker dành riêng kiểm thử là `beautyshop-footer-qa`, cổng ứng dụng 18410. File compose.qa.yml trong bộ bằng chứng tách cổng các dịch vụ phụ trợ khỏi host.
