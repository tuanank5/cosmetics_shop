# IMG-34 · Kiểm thử Maven trên Windows

Hai lần gọi [4] và [5] của `catalogAnhCoFallbackSsrVaKhongGuiUrlRong` dùng ảnh upload và ảnh catalog cũ. Trong storefront.css, khung mặc định là 4:5 còn khung ảnh AI của IMG-33 là 1:1. Template đã ghi chiều cao 400 cho cả hai loại. Sửa `src/main/resources/templates/fragments/product-card.html` để xuất 400 × 500 cho ảnh cũ và 400 × 400 cho ảnh SKU minh họa. Bổ sung DEMO-026-B vào `src/test/java/com/beautyshop/controller/GiaoDienPagesTest.java`. Assertion kiểm tra URL và kích thước trên cùng thẻ img, đồng thời giữ các ca ảnh trống, fallback, eager và lazy loading.

Sáu lỗi liên kết nhị phân xuất phát từ hai lớp trong target/test-classes không có source tương ứng trong checkout. OAuth2NguoiDungTest.class gọi constructor nhận RestClient.Builder và RestTemplate trong khi OAuth2NguoiDung_Service hiện dùng constructor không tham số. EmailVerificationTest.class gọi constructor Email_Service ba tham số trong khi source nhận JavaMailSender và một String. Bytecode cũ còn tham chiếu GuiOTP_Exception mà EmailVerification_Service hiện không khai báo. Các symbol thiếu thuộc chính dự án. Sau khi biên dịch lại trong thư mục sạch, Surefire không phát hiện hai lớp cũ. Không sửa phụ thuộc, dịch vụ xác thực hoặc cơ chế SMTP/Redis.

Môi trường kiểm chứng dùng Maven 3.9.11 và JDK 21.0.13. Clean trực tiếp trong target vướng quyền xóa object của repository fixture ai-history-13. Lượt kiểm chứng dùng bản POM tạm chỉ đổi build.directory thành target/img34-build, cache Maven offline trong workspace và java.io.tmpdir trong target. Không bật fixture MariaDB hoặc chạy migration/seed trên database của dự án.

Lượt clean test phát hiện 456 test, gồm 281 đạt, 0 thất bại, 0 lỗi và 175 bỏ qua. So với 463 test ban đầu, hai lớp bytecode cũ chứa tổng cộng tám ca, còn test danh mục thêm một ca. GiaoDienPagesTest đạt 66/66, AnhSanPham_ControllerTest đạt 2/2 và ThuTaiKhoanSmtpTest đạt 5/5 với SMTP fixture. OAuth2BaselineTest và OAuth2YeuCauTest đạt tổng cộng 4/4. Kết quả này không xác minh OAuth nhà cung cấp hay SMTP/Redis thật. Đã tính lại SHA-256 của cả 32 main.png, tất cả khớp manifest IMG-32.

Bằng chứng từng suite nằm ở `docs/qa/IMG-34/clean-test.txt` và `docs/qa/IMG-34/test.txt`.
Lượt mvn test thứ hai cũng đạt 281, thất bại 0, lỗi 0 và bỏ qua 175. Maven đóng gói JAR thành công (docs/qa/IMG-34/package.txt).
