# Breadcrumb trang cập nhật SKU từ Excel

Trang quản trị cập nhật SKU dùng fragment Thymeleaf `breadcrumbTrail`. Hai mục cha “Sản phẩm” và “Tạo sản phẩm bằng Excel” dùng `class="crumb-parent"` và giữ URL hiện hành. Mục “Cập nhật SKU từ Excel” có `aria-current="page"`.

## Kiểm chứng

- Render template bằng Thymeleaf với HTTP context giả lập. HTML có đủ hai mục cha, đúng URL và đúng nhãn trang hiện tại.
- `mvn -DskipTests package` thành công với Java 21 và kho Maven cục bộ.
- `mvn test` ghi nhận 690 ca, 287 ca được bỏ qua theo cấu hình, 0 ca sai khẳng định và 7 lỗi quyền truy cập thư mục tạm. Chạy lại riêng `BanSaoFixture_ManifestTest` và `AnhSanPham_ControllerTest` với đủ quyền, cả 7 ca đều đạt.
- `git diff --check` đạt. Kiểm chứng tập trung vào HTML render, chưa chạy trên trình duyệt với MariaDB.
