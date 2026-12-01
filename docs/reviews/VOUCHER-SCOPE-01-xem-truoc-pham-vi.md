# VOUCHER-SCOPE-01 · Xem trước phạm vi mã giảm giá

Trang tạo và sửa voucher gửi ba giá trị từ picker đến `POST /admin/vouchers/scope-preview` sau 220 ms. Mỗi thay đổi hủy request cũ, tăng số phiên bản và xóa xác nhận cũ. Endpoint dùng session Admin, CSRF, transaction chỉ đọc và truy vấn tham số hóa. Mỗi trường giới hạn 4.000 ký tự, kiểm tra ID dương và tồn tại. Số truy vấn phụ thuộc số chiều (tối đa ba), độc lập với số sản phẩm và SKU.

Phạm vi catalog và điều kiện khách hàng được xét riêng. Checkout và preview dùng cùng ba chiều. Trong SQL, mỗi tập khác rỗng tạo một điều kiện IN và các điều kiện ghép bằng AND. Sản phẩm khả dụng phải có ít nhất một SKU bật, còn tồn sau tạm giữ, đồng thời sản phẩm, danh mục và thương hiệu đang bật. Tổng SKU gồm cả biến thể tạm ngừng. Danh sách sắp theo tên rồi ID, tối đa 20 sản phẩm. Số tổng lấy trên toàn bộ phạm vi. Quy tắc tính tiền, phân bổ, slot hàng/vận chuyển và dữ liệu lịch sử giữ nguyên. Chức năng dùng schema V20 hiện có.

## Kết quả ma trận trên MariaDB

Fixture gồm A thuộc Son/Dior với hai SKU, B thuộc Son/L’Oréal và C thuộc Kem/Dior.

| Sản phẩm | Danh mục | Thương hiệu | Kết quả đạt |
|---|---|---|---|
| — | — | Dior | A, C |
| — | Son | — | A, B |
| A | — | — | A |
| — | Son | Dior | A |
| A | Son | Dior | A |
| A | — | L’Oréal | Rỗng, cảnh báo mâu thuẫn |
| — | — | — | Tổng bằng COUNT(*) toàn catalog |
| A, B | — | — | A, B |
| — | — | Dior, L’Oréal | A, B, C |

Hai SKU của A được đếm là một sản phẩm. Voucher lưu theo Son và Dior nhận thêm sản phẩm mới thỏa cả hai nhóm. Test đọc lại form sửa, so tập sản phẩm trong preview với tập dòng được checkout phân bổ giảm giá. Test riêng kiểm tra kho bị giữ hết và sản phẩm tắt khi SKU còn tồn.

Khi giao các nhóm rỗng, sản phẩm cụ thể trái danh mục/thương hiệu hoặc hai nhóm đều có sản phẩm nhưng không giao nhau sẽ có cảnh báo mâu thuẫn. Nhóm mới chưa có sản phẩm, sản phẩm ngừng bán và nhóm hết tồn có cảnh báo về khả dụng. Hai loại đều cần đánh dấu xác nhận để lưu. Kiểm tra tại service trước khi ghi voucher. Test POST trực tiếp kiểm cả lượt bị từ chối và lượt xác nhận giữ nguyên ID.

## Kiểm chứng

- JDK 21, `mvn -B test` phát hiện 505 test, đạt 300, bỏ qua 205 theo điều kiện fixture. Danh sách lớp và số lượng tại [skipped.txt](../qa/VOUCHER-SCOPE-01/skipped.txt).
- `mvn -B -DskipTests package` thành công. [Kết quả Maven](../qa/VOUCHER-SCOPE-01/test.txt) · [Package](../qa/VOUCHER-SCOPE-01/package.txt).
- MariaDB 11.4 trong container riêng chỉ bind loopback. Lượt cuối chạy trên schema mới với Flyway và Hibernate validate. Bốn suite Admin voucher, voucher MariaDB, checkout COD và checkout integrity đạt 39/39, gồm cả slot vận chuyển. Lượt đầu phát hiện test gọi service sau khi MockMvc dọn ngữ cảnh đăng nhập. Đã khôi phục authentication fixture cho lần gọi đó và kiểm lại. [Chi tiết](../qa/VOUCHER-SCOPE-01/mariadb.txt).
- Endpoint từ chối Guest, Customer, thiếu CSRF, ID sai định dạng, ID không tồn tại và trường quá dài. Preview thành công giữ nguyên số voucher. Mã truy vấn preview chỉ thực hiện SELECT.
- Edge chạy JAR với tài khoản tổng hợp tại 1440, 768 và 390 px. Đã thao tác picker, kiểm tra số liệu, giới hạn danh sách và chiều rộng panel. Giả lập lỗi mạng giữ nguyên ID và trường đã nhập. Khi tắt JS, gửi form sửa không hợp lệ và nhận lại dữ liệu đã nhập. Ảnh trước dùng template từ checkout main với cùng JAR QA. [Script](../qa/VOUCHER-SCOPE-01/browser.cjs) · [Kết quả](../qa/VOUCHER-SCOPE-01/browser.txt) · [Ảnh trước/sau](../ui/screenshots/VOUCHER-SCOPE-01/).
- Đã kiểm tra cú pháp Node cho picker, preview và script QA. Chưa đo tải trên catalog production hoặc thử bằng trình đọc màn hình. Các fixture tích hợp ngoài phạm vi bốn suite nêu trên không được chạy lại trong lượt MariaDB.

## File triển khai

- Java: `AdminPhieuGiamGia_Controller.java`, `PhieuGiamGia_Form.java`, `PhieuGiamGia_Service.java`, `PhieuGiamGia_Repository.java`, `GioHang_Repository.java`.
- Giao diện: `templates/admin/voucher/form.html`, `static/js/admin-picker.js`, `static/js/voucher-scope.js`, `static/css/admin.css`.
- Kiểm thử: `PhieuGiamGia_MariaDb_Test.java`, script và kết quả tại `docs/qa/VOUCHER-SCOPE-01/`.
- Tiến độ: `docs/03-roadmap-and-team.md`.
