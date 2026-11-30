# UI-02 · Premium product card hover

Ngày thực hiện: 30/11/2026. Đã hoàn thiện CSS và kiểm chứng HTTP/Maven; **nghiệm thu trực quan Chrome còn mở**. Không commit hoặc push.

## Khảo sát và phạm vi

Đã đối chiếu README, SRS, Business Rules, ERD v5, DECISIONS và prompt UI-02. Giữ thiết kế Dark Luxury được duyệt tại P15-V. Không có thay đổi hoặc xung đột nghiệp vụ cần quyết định mới.

- `templates/fragments/product-card.html`: `.product-tile` bao cả link `.store-card`, form yêu thích và nút video hiện hành. Được dùng tại trang chủ chương 05, “Được yêu thích nhất”, “Tất cả sản phẩm”, danh mục và kết quả tìm kiếm trong `templates/product/list.html`.
- `templates/auth/wishlist.html`: `.wishlist-card` có bố cục riêng, ảnh dùng `fragments/commerce :: image`; chia sẻ cùng khối CSS tương tác với `.product-tile`.
- `templates/product/detail.html` hiện không có một lưới “sản phẩm liên quan” riêng. Gợi ý sản phẩm tại trang chủ đi qua fragment trên. `/chat` trình bày câu trả lời và liên kết nguồn, không có product card ảnh cần hiệu ứng này. Các `.home-tile` cho loại da/thành phần là liên kết nhóm lọc.
- File CSS đã có thay đổi chưa commit trước phiên UI-02, gồm phần hover cơ bản và crop ảnh. Đã giữ phần đó, hoàn thiện token, focus và phạm vi selector; không ghi đè các thay đổi khác của workspace. Bản chênh riêng của phiên nằm ở `docs/qa/UI-02/implementation.patch`.

## Kết quả giao diện trong mã

Một khối CSS trong `src/main/resources/static/css/storefront.css` áp dụng cho cả hai loại card: nâng 4 px, ảnh scale 1.04, ring champagne `#bba077`, tiêu đề `#dfc699`, shadow mềm và transition 240 ms với `cubic-bezier(.2,.65,.3,1)`. Di chuyển cả frame chứa hành động để nút yêu thích luôn đi cùng card. Ring bằng box-shadow không đổi kích thước; không thêm margin, padding hoặc thay đổi cột lưới khi hover.

Hover chỉ nằm trong `(hover: hover) and (pointer: fine)`. Transform và transition chỉ có khi thêm `(prefers-reduced-motion: no-preference)`. `focus-visible` có outline 3 px, card được nhấn viền và tên qua `:has(:focus-visible)` mà không cần nâng/zoom khi dùng bàn phím. Không thêm JavaScript animation hoặc `will-change` thường trực.

Chỉ scale ảnh có `data-catalog-image` hoặc `data-commerce-image` trong vùng media tương ứng. Giữ `object-fit: contain`, crop tại khung ảnh, không transform badge, fallback, giá hoặc nút. Giữ nguyên ảnh IMG-35, nhãn minh họa và xử lý lỗi ảnh hiện hành trong `app.js`. Không sửa overflow của Swiper để tránh lộ chương ẩn; các lưới product có khoảng cách/padding hiện hành. Khả năng không cắt/chồng trong render thật còn trong checklist.

Các hành động hiện có luôn hiển thị. Không thêm nút nhanh mới. Giữ nguyên link chi tiết, form yêu thích, CSRF, tồn kho, chọn biến thể và giỏ. Wishlist chỉ có form thêm trực tiếp khi `maBienTheDuyNhat != null` và còn hàng; nhiều SKU vẫn dẫn đến `#pdp-variants`. Không sửa Java, template, database hoặc contract HTTP.

## Kiểm chứng

- **Maven PASS** trên JDK 21.0.13, Maven 3.9.11, cache offline `target/core01-m2`: 457 lượt, **281 PASS**, 176 SKIPPED, 0 FAIL, 0 ERROR. Các fixture tích hợp chưa bật vẫn SKIPPED, không được coi là đã chạy. Đóng gói `-DskipTests package` thành công.
- Đã thử `mvn -o test`; repository mặc định `C:\.m2\repository` không ghi được. Cache `target/maven-repository` thiếu dependency phù hợp. Cache `target/core01-m2` giải quyết dependency, nhưng `target/test-classes` chung có test đã xóa khỏi source gây sáu lỗi liên kết binary. Chạy lại bằng POM tạm ở gốc repo với output `target/ui02-build` đã đạt; không clean/xóa đầu ra các task khác. Script xóa POM tạm khi xong. Log lượt đầu giữ để đối chiếu, kết quả cuối nằm trong hai log `*-isolated.log` và `maven-results.json`.
- **Dev MariaDB PASS**: chạy JAR UI-02 trên loopback cổng 18089 với profile dev. Preflight xác nhận schema demo V16; Flyway validate đủ 16 migration, báo schema hiện hành và không chạy migration mới; JPA validate thành công. MongoDB local sẵn sàng. Không seed, không thanh toán, không gửi mail, không kích hoạt AI hoặc thông báo. Đã dừng instance QA khi xong.
- **HTTP 28/28 PASS**: trang chủ render 21 card dùng chung; catalog có 31 sản phẩm duy nhất qua ba trang; tìm Vanicream và tìm không có kết quả; lọc thương hiệu và giá tăng dần; 32/32 PNG khớp SHA-256 manifest; mỗi card catalog có ảnh, nhãn minh họa và fallback ẩn. CSS được JAR phục vụ khớp file nguồn.
- **Hành động Guest qua HTTP PASS**: yêu thích chuyển tới đăng nhập; chọn riêng hai biến thể Vanicream và POST form thật với CSRF, giỏ chứa đúng `DEMO-026-B`/`DEMO-026` cùng URL ảnh tương ứng. POST thiếu CSRF bị từ chối 403. Chỉ ghi giỏ trong session Guest, không tạo đơn hoặc trừ kho. Đây là kiểm tra HTTP, chưa phải click trên trình duyệt.
- **Chrome/render NOT RUN**: selector Chrome trả không khả dụng, danh sách browser kết nối rỗng. Chưa xác minh bằng render ở desktop/tablet/mobile, keyboard navigation, touch, reduced motion thực thi, độ mượt, fallback runtime, clipping carousel hoặc thao tác yêu thích Customer đã đăng nhập. Không có screenshot UI-02 và không dùng screenshot cũ làm bằng chứng. Checklist chi tiết nằm trong `docs/qa/UI-02/browser-checklist.md`.

Giới hạn công cụ theo [Browser SKILL.md](C:/Users/phamm/.codex/plugins/cache/openai-bundled/browser/26.818.61809/skills/control-in-app-browser/SKILL.md): “An explicit browser request is a hard constraint: use only that browser and never fall back to another browser surface.” Task yêu cầu Chrome nhưng Chrome chưa kết nối, vì vậy không thay bằng browser khác hoặc công cụ điều khiển ngoài quy trình này. Có thể kết nối Chrome tại **Settings → Computer use** để tiếp tục checklist.

## File thay đổi và bằng chứng

- Mã chạy: `src/main/resources/static/css/storefront.css`.
- Tiến độ: `docs/03-roadmap-and-team.md` (bổ sung riêng UI-02, không đổi trạng thái nghiệm thu các WP khác).
- Báo cáo: `docs/reviews/UI-02-product-card-hover.md`.
- Script QA: `docs/qa/UI-02/verify-maven.ps1`, `preview-dev.ps1`, `verify-http.mjs`.
- Kết quả: `docs/qa/UI-02/http-results.json`, `maven-results.json`, `browser-status.json`, `dev-preflight.txt`, `implementation.patch`, `browser-checklist.md`.
- Log tại `docs/qa/UI-02/maven-test-isolated.log`, `maven-package-isolated.log`, `maven-test.log`, `maven-package.log`, `dev.log` (log bị Git ignore theo quy ước hiện hành, vẫn có trong repository trên máy).

Tái chạy Maven bằng `powershell -NoProfile -ExecutionPolicy Bypass -File docs/qa/UI-02/verify-maven.ps1`. Khởi động dev bằng script preview trong checklist, đợi app sẵn sàng, sau đó chạy `node docs/qa/UI-02/verify-http.mjs`. HTTP QA yêu cầu catalog demo 31 sản phẩm và hai SKU Vanicream còn hàng. Không có mock mới trong UI-02. Không mở PR.
