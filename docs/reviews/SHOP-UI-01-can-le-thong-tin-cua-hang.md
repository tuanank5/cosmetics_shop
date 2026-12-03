# SHOP-UI-01 — Căn lề trang thông tin BeautyShop

- `/shop` mở trang Giới thiệu, giống `/shop/about`. Các trang dùng chung `shop/info.html` bỏ câu thông báo bản xem trước. Quyền truy cập và các header của chế độ xem trước vẫn áp dụng.
- Hai liên kết FAQ và Liên hệ thẳng với lề tiêu đề, cách khung nội dung bằng khoảng cách từ tiêu đề tới khung.
- `/shop/buying` giữ số thứ tự 1–3 và bỏ thụt lề. `/shop/contact` hiển thị mỗi kênh trên một dòng, bỏ dấu đầu dòng và phần thụt lề.

## Kiểm chứng

- `mvn -DskipTests package` thành công với Java 21. Image Docker build thành công và container web ở cổng `8081` đạt trạng thái healthy với MariaDB của stack hiện tại.
- Chrome ở 390 px và 1440 px kiểm tra bốn URL, khoảng cách quanh khung, lề danh sách và kiểu dấu đầu dòng. Trang Liên hệ có kênh đã cấu hình trong stack, nên kiểm tra dùng danh sách do ứng dụng render. [Script kiểm tra](../qa/SHOP-UI-01/browser.cjs)
- `mvn test` ghi nhận 634 test, 263 bỏ qua và 1 thất bại. `GiaoDienPagesTest.footerKhachGanNhanDiaChiDemoVaChiTaoIframeKhiTuongTac` yêu cầu nhãn địa chỉ cũ, trong khi thay đổi có sẵn tại `fragments/footer.html` đã rút gọn nhãn. Test MariaDB có điều kiện chưa chạy.
- Log cục bộ lưu tại `docs/qa/SHOP-UI-01/` gồm `test.log`, `package.log`, `docker-build.log`, `docker-up.log` và `browser.log`.
