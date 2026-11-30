# IMG-38 · Bộ ảnh theo SKU cho product card

## Danh mục và ảnh

Truy vấn chỉ đọc trên MariaDB demo trả 32 SKU hoạt động thuộc 31 sản phẩm. Danh sách gồm DEMO-001 đến DEMO-031 và DEMO-026-B. Hai biến thể DEMO-026 và DEMO-026-B cùng thuộc sản phẩm 26. Danh sách chi tiết nằm trong [active-skus.tsv](../qa/IMG-38/active-skus.tsv).

32/32 SKU có đủ bộ ảnh. Tổng cộng 96 PNG panel, trong đó 93 file được thêm trong IMG-38. Với 31 SKU, FRONT dùng lại ảnh chính diện AI có sẵn, SIDE và DETAIL là 62 ảnh AI mới tạo từ main.png của chính SKU. DEMO-003 dùng lại cả ba file IMG-37. Có 0 SKU phải fallback trong danh mục hiện tại. 96 ảnh panel đều vuông, đọc được bằng bộ giải mã PNG và có SHA-256 khác nhau. Kích thước cụ thể cùng đường dẫn lưu trong [inventory.json](../qa/IMG-38/inventory.json).

Đã đối chiếu màu, thân bao bì, kiểu nắp và vòi theo từng SKU trên các bảng ảnh. Với chai, hũ dạng trụ, góc nghiêng thể hiện qua phần mặt trên và ánh phản chiếu. Đây là ảnh minh họa AI. [FRONT](../qa/IMG-38/front.png) · [SIDE](../qa/IMG-38/side.png) · [DETAIL](../qa/IMG-38/detail.png)

## Tích hợp

- Manifest giữ các trường của main.png và thêm đối tượng views cho front, side, detail gồm đường dẫn, chiều rộng, chiều cao và SHA-256. Seed hiện hành đọc các trường cũ theo tên.
- Service đọc manifest khi khởi động và kiểm tra bộ file đủ trên đĩa. Card lấy SKU đầu tiên có ảnh hợp lệ trong truy vấn batch hiện có, theo giá rồi theo mã biến thể. Bộ ba chỉ áp dụng khi URL chính khớp SKU của dòng dữ liệu. Các SKU ngoài bộ đầy đủ dùng cơ chế ảnh/crop của UI-02. Sau khi thay bộ file hoặc manifest cần khởi động lại để cập nhật danh sách.
- Desktop dùng picture/source cho ảnh phụ, giữ lazy loading và CSS/JS của UI-02. Mobile, thiết bị cảm ứng và reduced motion chọn cùng URL front. Nếu ảnh panel tải lỗi, app.js thử main của SKU một lần rồi dùng placeholder nếu main cũng lỗi. Ba file panel có thể làm tăng dung lượng tải desktop so với một ảnh lặp lại.
- GET và HEAD phục vụ main.png, front.png, side.png và detail.png tại /product-images/{sku}/. Controller của IMG-37 kiểm tra mẫu SKU, tên file, file thường và đường dẫn thực thuộc thư mục ảnh. Spring Security cho phép yêu cầu đọc tới controller này.

## Phạm vi file

- .gitignore, assets-raw/products/manifest.json và assets-raw/products/DEMO-*/{front,side,detail}.png.
- src/main/java/com/beautyshop/dto/AnhTheSanPham_Dto.java, service/AnhTheSanPham_Service.java và security/Security_Config.java (hai đường dẫn cuối cùng tính từ com/beautyshop).
- src/main/resources/templates/fragments/product-card.html và src/main/resources/static/js/app.js.
- src/test/java/com/beautyshop/service/AnhTheSanPhamServiceTest.java, báo cáo này và docs/qa/IMG-38/. Controller ảnh, whitelist URL repository và test controller là thay đổi có sẵn của IMG-37. Truy vấn repository và hiệu ứng CSS/JS của UI-02 được sử dụng lại.

## Kiểm chứng

- HTTP đạt 217/217 trên Spring Boot và MariaDB. GET/HEAD cho 128 URL trả 200, media type image/png (server thêm charset=UTF-8), nội dung GET khớp checksum. File lạ, manifest qua endpoint và ảnh của SKU thiếu trả 404. HTML của 31 card trên ba trang catalog và 21 lần xuất hiện ở trang chủ có các URL theo SKU. Đã kiểm tra tìm kiếm, phân trang, lọc, sắp xếp, wishlist khách chuyển đăng nhập, trang chi tiết và thêm đúng biến thể vào giỏ khách. [Kết quả HTTP](../qa/IMG-38/http-results.json)
- 11/11 test JavaScript cho tilt và reset đạt. Chrome headless bị lỗi GPU và timeout ở Page.enable trước khi render. Cần Chrome thường để nghiệm thu hover đồng thời với tilt, bàn phím, giá/wishlist khi card nghiêng, tải ảnh trên mobile và console. Chưa có ảnh chụp UI hoặc kiểm tra thêm/bỏ wishlist bằng tài khoản đăng nhập. [Kết quả trình duyệt](../qa/IMG-38/browser-results.json)
- Maven test đạt 293, bỏ qua 176, tổng 469, lỗi 0. Package thành công. Maven sử dụng JDK 21.0.13, cache target/core01-m2 và build riêng target/img38-build. [Script Maven](../qa/IMG-38/verify-maven.ps1)

## Git

Thay đổi có thể tách để review trên nền UI-02 và IMG-37. Workspace còn nhiều file chưa commit từ các task khác. Nghiệm thu trực quan còn mở trước khi chốt phát hành.
