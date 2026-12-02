# WISH-03 — Badge sản phẩm yêu thích trên header

Nhánh `feat/wish03-header-badge` được tạo từ `origin/main` tại `447c74a12c01c63722e222d9c5d14d0f4abe38ae` sau khi xác minh commit DATA-AI-01 `728810b` nằm trong lịch sử. Phiên này dùng hợp đồng nhánh được cung cấp cùng prompt WISH-03.

## Thay đổi

- Header dùng cùng kiểu badge với giỏ hàng, ẩn badge khi không có mục yêu thích và gắn nhãn truy cập theo mẫu `X sản phẩm yêu thích`. Guest giữ đường dẫn đến trang yêu thích và luồng đăng nhập hiện có.
- `GiaoDien_Advice`, `SauMua_Service` và `YeuThich_Repository` đếm một lần theo ID của Customer đã xác thực. Trang wishlist dùng lại tổng phân trang. Ràng buộc duy nhất trên `(ma_nguoi_dung, ma_san_pham)` đã có từ V1 nên nhiều SKU của một sản phẩm vẫn chỉ là một mục.
- `SauMua_Controller` trả `count` trong phản hồi POST partial và cung cấp `GET /account/wishlist/count` với `Cache-Control: no-store`. Endpoint `/account/wishlist/state` vẫn trả mảng ID như trước.
- `wishlist.js` cập nhật từ số đếm đã được máy chủ xác nhận, chống gửi trùng cùng sản phẩm, đọc lại sau thao tác chồng nhau hoặc phản hồi thất lạc, và đồng bộ tab qua BroadcastChannel, focus và khi trang hiện lại.
- Không có migration hoặc thay đổi đối với catalog, SKU, giá, tồn, ảnh, đơn hàng demo. Chỉ dùng dữ liệu tự tạo trong fixture riêng.

## Kiểm thử

| Kiểm tra | Kết quả | Bằng chứng |
| --- | --- | --- |
| `mvn -B test` | PASS. 329 đạt, 224 SKIPPED theo điều kiện chạy, 0 lỗi. | `maven-results.txt` |
| `mvn -B -DskipTests package` | PASS. | `maven-results.txt` |
| MariaDB 12.2.2 và MongoDB 8.0.12 | PASS. 51 đạt, 5 SKIPPED theo điều kiện test, 0 lỗi. Flyway áp dụng 25 migration hiện có đến V27 trên schema trống. | [Kết quả integration](integration-results.txt) |
| Phân quyền và số đếm | PASS. Chủ A/B tách biệt kể cả khi truyền ID người khác. Guest chuyển đăng nhập, Admin bị chặn. POST thiếu CSRF nhận 403. Sản phẩm có hai SKU và POST lặp vẫn chỉ tính một mục. Sản phẩm không tồn tại giữ phản hồi 409 hiện hành và số đếm đã lưu. | `WishlistBadge_MariaDb_Test` |
| Header, lỗi riêng truy vấn wishlist và số lần đếm | PASS. MVC render với 0 và 12 thẻ đều gọi phép đếm đúng một lần. Tình huống `DataAccessException` được mô phỏng tại phép đếm và trang vẫn trả 200, không có model count. | `GiaoDienPagesTest` |
| Chrome 158, đăng nhập A/B và Guest | PASS. Guest về đúng trang wishlist sau đăng nhập. A đi qua 0→1→2→1→0, tải lại giữ đúng giá trị. Logout xóa badge trên trang mới và ở tab cũ khi lấy lại focus. B có số đếm riêng. | [Kết quả Chrome](browser-results.json) |
| Chrome 158, thao tác đồng thời và lỗi | PASS. Tab giỏ đồng bộ qua BroadcastChannel và focus. Hai lần submit nhanh cùng sản phẩm tạo một POST. Khi hai phản hồi thành công về ngược thứ tự, kết quả cuối là 2. POST có CSRF không hợp lệ nhận 403 và giữ badge. Khi mất phản hồi sau ghi, UI đọc lại trạng thái và số đếm. | [Kết quả Chrome](browser-results.json) |
| Chrome 158, 1440 px và 390 px | PASS. Ba badge yêu thích, giỏ và thông báo đồng thời hiển thị trong viewport và không chồng nhau. | [1440 px](../../ui/screenshots/WISH-03/header-1440.webp) · [390 px](../../ui/screenshots/WISH-03/header-390.webp) |

## Phạm vi xác minh

Chạy Java 21 trên fixture riêng. Hồi quy gồm xác thực, catalog, giỏ và checkout COD, đánh giá, thông báo, FAQ và API RAG. Các lần gọi OAuth và OpenAI trong bộ test sử dụng fixture hoặc mock. Dữ liệu tài khoản smoke được tạo ngẫu nhiên trong mỗi lần chạy. [Script QA](run-fixture.ps1)
