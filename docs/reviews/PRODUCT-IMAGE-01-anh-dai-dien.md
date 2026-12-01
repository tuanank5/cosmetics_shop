# PRODUCT-IMAGE-01 · Upload ảnh đại diện sản phẩm

Nhánh `feat/product-main-image` bắt đầu từ `origin/main` tại `32bbe4c`.

Admin có thể chọn, xem trước, thay hoặc xóa ảnh trong form thêm/sửa sản phẩm. Ảnh là tùy chọn. Backend kiểm tra PNG/JPEG theo đuôi tệp, MIME và nội dung giải mã, giới hạn tệp 2 MB và mỗi chiều 2048 px. Dịch vụ ảnh SKU hiện có ghi lại nội dung ảnh theo định dạng đã kiểm tra và dùng tên UUID. Ứng dụng chỉ phục vụ file thường theo tên hợp lệ, với kiểu nội dung ảnh và kiểm tra tham chiếu. Upload qua POST quản trị yêu cầu vai trò Admin và CSRF.

V19 thêm `san_pham.url_anh_dai_dien` có thể để trống. Ảnh cha dùng kho file và tuyến đọc upload đang dùng cho SKU (`/uploads/sku/`). Khi rollback, dịch vụ xóa file mới. Khi commit thay ảnh hoặc xóa ảnh, dịch vụ kiểm tra tham chiếu của cả hai bảng trong giao dịch mới trước khi dọn file cũ. [Migration V19](../../src/main/resources/db/migration/V19__anh_dai_dien_san_pham.sql)

| Vị trí | Thứ tự ưu tiên |
| --- | --- |
| Danh sách và card | Ảnh cha → ảnh theo biến thể hoặc bộ ảnh demo hiện có → khung giữ chỗ. |
| Chi tiết lần đầu | Ảnh cha → ảnh của biến thể đang hiển thị → khung giữ chỗ. |
| Chi tiết sau khi chọn biến thể | Ảnh của biến thể đã chọn → ảnh cha → khung giữ chỗ. |

## Tệp chính

- [Form quản trị](../../src/main/resources/templates/admin/catalog/form.html), [DTO](../../src/main/java/com/beautyshop/dto/DanhMucSanPhamThuongHieu_Form.java), [controller](../../src/main/java/com/beautyshop/controller/admin/AdminDanhMucSanPhamThuongHieu_Controller.java) và [dịch vụ catalog](../../src/main/java/com/beautyshop/service/DanhMucSanPhamThuongHieu_Service.java) xử lý form, lỗi, ảnh hiện tại và giao dịch lưu.
- [Dịch vụ ảnh](../../src/main/java/com/beautyshop/service/AnhBienTheSanPham_Service.java), [model sản phẩm](../../src/main/java/com/beautyshop/model/SanPham.java), [repository sản phẩm](../../src/main/java/com/beautyshop/repository/SanPham_Repository.java), [repository cửa hàng](../../src/main/java/com/beautyshop/repository/CuaHang_Repository.java) và các template catalog xử lý lưu trữ, tham chiếu và thứ tự hiển thị.

## Kiểm chứng

- MariaDB 11.4.14 trong Docker, với database QA riêng trên loopback. 17 ca đạt, gồm tạo mới có hoặc không ảnh, giữ ảnh khi sửa, thay PNG bằng JPEG, xóa ảnh, giữ file cũ khi còn SKU tham chiếu và dọn file mới khi insert/update vướng lỗi trùng slug. Các ca còn kiểm tra tên tệp đi ra ngoài thư mục, tệp rỗng, giả MIME/đuôi, giới hạn byte/kích thước, Guest, Customer và thiếu CSRF. [Kết quả MariaDB](../qa/PRODUCT-IMAGE-01/mariadb.txt) · [Script](../qa/PRODUCT-IMAGE-01/run-mariadb.ps1)
- Edge headless, Tomcat và MariaDB QA. Đăng nhập bằng Admin fixture, xem trước PNG, nhận lỗi file giả và lỗi kích cỡ, kiểm tra form ở 375, 768 và 1440 px, upload multipart qua giao diện, reload, nhận HTTP 413 khi buộc gửi tệp quá lớn và xóa ảnh. [Kết quả trình duyệt](../qa/PRODUCT-IMAGE-01/browser.json)
- Flyway kiểm schema mới và nâng V18 → V19. Git đối chiếu 32 ảnh chính và 96 ảnh góc theo SKU. Test kiểm tra URL demo vẫn phục vụ ảnh PNG. [Đối chiếu ảnh demo](../qa/PRODUCT-IMAGE-01/demo-assets.txt)
- `mvn test` có 293 ca đạt và 197 ca bỏ qua theo điều kiện môi trường. `mvn -DskipTests package` đóng gói JAR thành công. Hai lệnh dùng cache Maven cục bộ. [Kết quả Maven](../qa/PRODUCT-IMAGE-01/maven.txt)

```powershell
npm.cmd install --prefix target/product-image-browser --ignore-scripts --no-audit --no-fund playwright@1.56.1
powershell.exe -NoProfile -File docs/qa/PRODUCT-IMAGE-01/run-mariadb.ps1 -MavenRepo (Join-Path $env:USERPROFILE '.m2/repository') -Playwright target/product-image-browser/node_modules/playwright
```
