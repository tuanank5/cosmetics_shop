# IMAGE-07 — Gallery ảnh sản phẩm chung

Nhánh `feat/image07-admin-gallery` bắt đầu từ `origin/main` tại `447c74a`, chứa baseline DATA-AI-01 `728810b`. QA chạy với Java 21, MariaDB 11.4 và MongoDB 7.0 trên các fixture riêng. Lần nâng cấp demo dùng bản seed 31 sản phẩm và 32 SKU của repo.

## Triển khai

- Form thêm và sửa sản phẩm có ba ô upload tùy chọn, xem trước, thay, xóa, đổi thứ tự và chọn ảnh đại diện. Form SKU tiếp tục quản lý ảnh của từng biến thể qua đường dẫn riêng.
- Flyway `V29__thu_vien_anh_san_pham.sql` tạo quan hệ một-nhiều `anh_san_pham`. Ràng buộc MariaDB giới hạn vị trí từ 1 đến 3, URL duy nhất và tối đa một ảnh chính mỗi sản phẩm. Service chọn ảnh hợp lệ đầu tiên nếu chưa có ảnh chính. `san_pham.url_anh_dai_dien` vẫn dùng cho dữ liệu cũ và đường dẫn dự phòng. V28 đã được nhánh Voucher05 sử dụng.
- Upload chỉ nhận PNG/JPEG tối đa 2 MB và 2048 × 2048 px mỗi tệp. Backend đối chiếu magic bytes, MIME và phần mở rộng, kiểm tra nội dung và kích thước trước khi giải mã, rồi ghi lại với UUID. Endpoint `/uploads/product/{filename}` phục vụ tệp đã xác thực và có tham chiếu.
- `APP_UPLOADS_PRODUCT_DIR` đặt vị trí lưu file, mặc định `uploads/product` trên volume uploads hiện có. Tệp mới nằm trong `.staged` đến khi transaction metadata commit. Lỗi lưu hoặc rollback dọn tệp tạm. Tệp cũ chỉ được dọn sau commit nếu hết tham chiếu. Đơn hàng hiện đọc ảnh qua biến thể của order item.
- Khóa hàng sản phẩm tuần tự hóa các lần sửa gallery. `galleryRevision` phát hiện lần gửi lại hoặc form cũ sau khi gallery đã đổi.
- PDP chọn ảnh đại diện mới khi có gallery. Nút thumbnail hỗ trợ click, Tab, Enter/Space, phím mũi tên, Home và End. Ảnh lỗi quay về ảnh đại diện rồi tới ảnh dự phòng nếu cần. Ảnh SKU đang chọn có nhãn riêng. Gallery được fetch cùng truy vấn sản phẩm để PDP vẫn dùng hai truy vấn catalog.

## Kết quả kiểm thử

| Kiểm tra | Trạng thái | Kết quả |
| --- | --- | --- |
| `mvn -B test` | PASS | 555 test được phát hiện, 330 chạy, 225 skip, 0 thất bại hoặc lỗi. |
| `mvn -B -DskipTests package` | PASS | Đóng gói JAR thành công. |
| Suite theo phạm vi IMAGE-07 trên fixture riêng | PASS | 78 test chạy, 0 thất bại hoặc lỗi. Bao gồm upload 1–3 ảnh, chặn ảnh thứ tư, chọn ảnh chính, reorder, thay và xóa, MIME giả, ảnh hỏng, tên không hợp lệ, vượt byte và kích thước, rollback, gửi form cũ, 403/CSRF, 404 và giữ ảnh còn tham chiếu. Hồi quy catalog, ảnh SKU, đăng nhập, giỏ hàng, checkout COD và giới hạn truy vấn PDP. |
| Kiểm thử lại sau khi chốt V29 | PASS | 8 test trên fixture sạch, gồm gallery, upload, Edge và giới hạn truy vấn PDP. Một schema QA khác áp dụng liên tiếp V28 của Voucher05 và V29 của IMAGE-07, validate 27 migration. |
| Edge 1440px và 390px | PASS | Submit multipart thật, giữ thứ tự và ảnh chính sau reload, thumbnail, phím điều hướng, dự phòng khi HTTP 404, xóa ảnh phụ. [Kết quả Edge](browser.json) · [Luồng upload ảnh cũ trên form mới](browser-legacy-regression.json). |
| Flyway và dữ liệu demo | PASS | Schema QA sạch khởi tạo tới V29. Fixture 31 sản phẩm và 32 SKU nâng từ V27 lên V29, validate 26 migration. SHA-256 của snapshot ID, slug, URL ảnh, giá, tồn và tạm giữ giống nhau. 129 tệp thuộc `assets-raw/products` khớp checksum. [Snapshot tổng hợp](demo.json). |
| Hai SKU Vanicream và product card demo | PASS | HTTP trả đúng ảnh `DEMO-026` và `DEMO-026-B` theo biến thể đã chọn. Cả 8 lượt GET ảnh khớp dữ liệu trên đĩa. Card giữ markup tilt và ba góc thuộc cùng SKU. [Kết quả HTTP](demo-http.json). |
| Hồi quy wishlist, review, FAQ và RAG | PASS | 6 test wishlist/review/đơn liên quan chạy trên MongoDB fixture. 9 test tích hợp FAQ/RAG chạy với dữ liệu và provider kiểm thử, 2 test trình duyệt AI tùy chọn SKIPPED. [Tóm tắt Maven](test-summary.txt). |

Ảnh chụp Edge dùng sản phẩm fixture riêng. [Admin 1440px](../../ui/screenshots/IMAGE-07/admin-1440.png) · [Admin 390px](../../ui/screenshots/IMAGE-07/admin-390.png) · [Storefront 1440px](../../ui/screenshots/IMAGE-07/storefront-1440.png) · [Storefront 390px](../../ui/screenshots/IMAGE-07/storefront-390.png).

## Hợp đồng cho IMPORT-08

- Có thể tạo `san_pham` và `bien_the_san_pham` với URL ảnh NULL trước và sau khi IMAGE-07 merge. Sản phẩm không ảnh không cần dòng `anh_san_pham`.
- Form Admin nhận `gallerySlots[0..2].file`, `.position`, `.remove`, `galleryPrimary` theo chỉ số ô 0–2 và `galleryRevision` từ lần GET. Backend sinh URL mới và xác thực file. Excel tiếp tục nhập dữ liệu sản phẩm và SKU mà không nhận URL ảnh tùy ý hay ghi thẳng metadata gallery.

## Giới hạn

- Nếu chuyển tệp sau commit gặp lỗi I/O, ảnh đã commit còn trong staging và endpoint thử công bố lại khi được truy cập. Chưa diễn tập máy chủ bị ngắt đột ngột giữa các bước ghi tệp và commit.
- QA đối chiếu dữ liệu trên fixture của task. `beautyshop_demo_20261202`, nhà cung cấp thanh toán và nhà cung cấp AI trực tiếp thuộc phạm vi SKIPPED.
- Lần thử bật toàn bộ nhóm tùy chọn MariaDB có lỗi thiếu fixture hoàn tiền và cạn kết nối. Các nhóm liên quan tới IMAGE-07 được chạy lại trên schema riêng, với giới hạn pool phù hợp. Bảng trên ghi kết quả của các lần chạy cuối.
