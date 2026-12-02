# MAP-09 · Bản đồ ở footer khách hàng

Nhánh `feat/map09-footer-location` xuất phát từ `origin/main` tại `447c74a`. Baseline chứa commit DATA-AI-01 `728810b`. Hợp đồng nhánh được cung cấp trong hội thoại.

## Triển khai

- Footer đặt cột **Bản đồ** bên phải mục **Liên hệ** trên desktop và bên dưới mục **Liên hệ** trên mobile. Địa chỉ 12 Nguyễn Văn Bảo, Gò Vấp, TP. Hồ Chí Minh, Việt Nam có nhãn **Vị trí tham khảo / địa chỉ demo**. Google Maps trả về tên trường, địa chỉ và Place ID `ChIJMW9T77PedDERexVWybe4e4s`. [Google Maps](https://www.google.com/maps/search/?api=1&query=Industrial+University+of+Ho+Chi+Minh+City&query_place_id=ChIJMW9T77PedDERexVWybe4e4s) · [Địa chỉ trên trang IUH](https://ptchc.iuh.edu.vn/vi/co-cau-to-chuc.html)
- Nút **Xem bản đồ tại đây** kích hoạt iframe cao 192 px với `loading="lazy"`, tiêu đề cho trình đọc màn hình và `referrerpolicy="no-referrer"`. Liên kết HTTPS **Mở Google Maps** luôn hiển thị và dùng được khi JavaScript tắt hoặc iframe bị chặn. Địa chỉ nhúng dùng điểm công khai và không cần API key.
- Phạm vi mã gồm `fragments/footer.html`, `contact.css`, `footer-map.js` và test. Không có migration, thay đổi CSP, cấu hình môi trường, endpoint hoặc thao tác ghi dữ liệu. Fixture MariaDB và MongoDB chạy riêng trên loopback. Dữ liệu demo và stash `AGENTS.md` được giữ nguyên.

## Bằng chứng

- **PASS** `node --test docs/qa/MAP-09/footer-map.test.cjs`. Hai ca kiểm tra khởi tạo phía trình duyệt. [Test JavaScript](footer-map.test.cjs)
- **PASS** `mvn -B test` bằng Java 21. Maven báo 550 ca, 0 failure, 0 error và 221 skipped theo điều kiện của suite mặc định. `GiaoDienPagesTest` qua 70 ca, gồm test render footer MAP-09. `TrangChuPagesTest` qua 8 ca. [Tóm tắt Maven](maven-results.txt)
- **FAIL** Suite mở rộng `mvn -o -B test` với `P01_MARIADB_TEST` và `P23_MONGO_TEST` báo 577 ca, 1 failure, 0 error và 69 skipped. Ca còn lỗi là `TuVanRag_MariaDb_Test.ragCoNguonGiaTonMoiVaFallbackKhiModelSaiHoacLoi` tại assertion phản hồi fallback sau khi tắt sản phẩm trong fixture. Các nhóm auth, catalog, checkout và đánh giá MongoDB đã qua. [Tóm tắt Maven](maven-results.txt)
- **PASS** `mvn -o -B -Dtest=TuVanRag_MariaDb_Test test` chạy riêng trên schema trống. Cả 5 ca được thực thi đều qua, gồm ca lỗi trong suite mở rộng. Một ca trình duyệt của RAG skipped theo cấu hình fixture. [Tóm tắt Maven](maven-results.txt)
- **PASS** `mvn -B -DskipTests package` bằng Java 21. JAR khởi động trên fixture MariaDB 12.2.2 và MongoDB 6.0. Flyway đưa schema thử nghiệm mới lên V27 bằng các migration đã có.
- **PASS** Chrome 1440 px và 390 px với tùy chọn nền sáng/tối của trình duyệt. Trình duyệt nhận phản hồi Google Maps thật và xác nhận Place ID của IUH. Kịch bản chặn yêu cầu iframe mô phỏng ad blocker và kiểm tra liên kết dự phòng mở đúng URL. Trước tương tác, cả bốn lượt ghi nhận 0 yêu cầu Google Maps. Kiểm tra thêm bằng bàn phím, tiêu đề iframe, giới hạn chiều cao và tràn ngang. [Script smoke](browser-smoke.cjs) · [Kết quả](browser-results.json) · [Desktop](../../ui/screenshots/MAP-09/footer-1440.png) · [Mobile](../../ui/screenshots/MAP-09/footer-390.png)
- **PASS** Hồi quy Chrome cho popup Liên hệ, trợ lý AI, đăng nhập, giỏ hàng, chi tiết sản phẩm, checkout và footer Admin. Khi JavaScript bị tắt, liên kết dự phòng vẫn hiển thị. Các kiểm tra thanh toán chỉ tới trang checkout của fixture.

Script smoke nhận origin loopback của ứng dụng đang chạy. Đặt `MAP09_PLAYWRIGHT` nếu Playwright Core chưa có trong Node module path. Fixture cần một sản phẩm có slug `fixture-a`, một khách có địa chỉ và sản phẩm trong giỏ, và một Admin. Truyền thông tin truy cập qua `MAP09_BUYER_USERNAME`, `MAP09_ADMIN_USERNAME` và `MAP09_FIXTURE_PASSWORD`.
