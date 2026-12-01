# INVENTORY-UI-01 — Ẩn lô hàng minh họa khỏi form biến thể

Nhánh `fix/hide-demo-batch-fields` được tạo từ `origin/main` tại `c38002b`.

## Thay đổi

- `admin/variant/form.html` bỏ fieldset thông tin lô tham khảo ở cả trang tạo và trang sửa.
- `BienTheSanPham_Form`, `BienTheSanPham_Service` và `BienTheSanPham.capNhat` bỏ hai trường lô khỏi luồng ghi. Khi sửa, dịch vụ cập nhật bản ghi SKU đã khóa và bảo toàn hai giá trị hiện có. SKU mới lưu `NULL` ở cả hai cột.
- Danh sách SKU quản trị và chi tiết sản phẩm tiếp tục hiển thị dữ liệu lô đã lưu để tham khảo. Ánh xạ JPA và schema Flyway giữ hai cột. Giá, tồn, giữ hàng và checkout vẫn xử lý theo SKU.

## Đối chiếu đã bổ sung vào bộ test

| Kịch bản | Đối chiếu |
| --- | --- |
| Tạo SKU | HTML form bỏ fieldset và hai tên input. Sau POST, cả hai cột lô đều là `NULL`. |
| Sửa SKU đã có lô | SQL đọc trước/sau cùng giá trị `LOT-DEMO`, `2027-01-02`, kể cả khi request gửi giá trị lô khác. Cùng fixture kiểm tra giá 150.000 ₫, ảnh cũ, tồn 4, giữ 1 và khả dụng 3 sau sửa. Trạng thái ngừng bán vẫn chịu ràng buộc khi còn giữ hàng. |
| Checkout COD | Giỏ và đơn chứa đúng SKU cũ và SKU mới. Tồn giảm từ 6 xuống 5 và từ 5 xuống 4. Dữ liệu lô SKU cũ giống bản chụp SQL trước khi sửa và sau checkout. |
| Hiển thị tham khảo | Test MVC đọc mã lô trên danh sách SKU quản trị và trang chi tiết sản phẩm. |

## Kết quả chạy

- `mvn test` trên JDK 21 có 300 test đạt, 201 bỏ qua theo điều kiện môi trường và 0 lỗi. Bộ test kiểm tra cả hiển thị chi tiết sản phẩm và checkout bằng MVC. [Log Maven](../qa/INVENTORY-UI-01/mvn-test.txt)
- `mvn -DskipTests package` đóng gói thành công. [Log đóng gói](../qa/INVENTORY-UI-01/mvn-package.txt)
- Hai lớp tích hợp `BienTheSanPham_MariaDb_Test` và `DonHangCOD_MariaDb_Test` chạy bằng MockMvc trên profile `dev` với 20 test đạt, gồm 9 test biến thể/tồn kho và 11 test checkout COD. Flyway áp dụng đủ 20 migration trên schema riêng và Hibernate validate thành công. Sau checkout, truy vấn SQL độc lập xác nhận SKU cũ còn `LOT-COD` và hạn `2027-01-02`, SKU mới có hai cột lô `NULL`, và mỗi SKU có một dòng đơn COD. [Log MariaDB](../qa/INVENTORY-UI-01/mvn-test-mariadb.txt) · [Truy vấn và kết quả](../qa/INVENTORY-UI-01/sql-sau-checkout.txt)

Lượt khởi tạo MariaDB đầu tiên dừng ở Flyway V17 do collation của schema thử khác collation mặc định mà V14 dùng cho `chien_dich_thong_bao`. Lượt chạy lại dùng schema trống có collation khớp `utf8mb4_uca1400_ai_ci` trên MariaDB 12.2.2.

Kiểm tra giao diện dựa trên HTML Thymeleaf do MVC render. Chưa chạy trình duyệt thủ công. Fixture COD thay dịch vụ OTP bằng mock và chạy ghi đơn, trừ tồn trên MariaDB thật. Giữ hàng được kiểm tra qua `TonKho_Service` với fixture đơn MoMo. Lượt này chưa gọi MoMo Sandbox.
