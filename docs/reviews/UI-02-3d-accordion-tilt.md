# UI-02 · 3D Accordion + Mouse Tilt trong workspace gốc

30/11/2026 · Triển khai tại `E:\Nam 4 HK 1\WWW\cosmetics_shop`, nhánh `feat/img-product-images`. Không chỉnh `cosmetics_shop-ui02`, không chạy bộ cài, không tạo demo HTML/ZIP, không stage/commit/push/merge.

**Mã đã tích hợp và đạt Maven, HTTP, unit test JavaScript. Nghiệm thu render/hover/tilt/responsive còn BLOCKED_ENVIRONMENT.** Không dùng kết quả HTTP hoặc VM để khẳng định hiệu ứng đã render đúng trên trình duyệt.

## Khảo sát và bảo toàn workspace

Đã kiểm đường dẫn, branch, status, diff, AGENTS và các tài liệu yêu cầu của dự án. Workspace có CORE-01, UI-01 và các thay đổi UI-02 trước đó chưa commit. Phần chọn ảnh theo lô và các trường hợp 1/2/3 nguồn đã có trong source gốc; lượt này giữ nguyên Java/backend, URI ảnh, schema, migration, giá, tồn, thanh toán và hợp đồng wishlist/giỏ.

Tham khảo CSS/JS tại `D:\Downloads\BeautyShop_UI02_3D_Real\project` về flex 1 → 4, easing 500 ms, perspective và ánh sáng. Không sao chép đè file hoặc thực thi script cài đặt. Giữ credit Uiverse/MIT ở đầu CSS, HTML và JavaScript đã sửa/thêm.

Snapshot hash các thay đổi sẵn có nằm tại `docs/qa/UI-02-3d/workspace-before.json`; đối chiếu cuối phiên ở `workspace-preservation.json`. `implementation.patch` ghi chênh lệch **so với đầu lượt này**, vì `git diff` so với HEAD còn bao gồm các task đang làm.

## Cơ chế tích hợp

- Fragment thật `productCard` được dùng ở `/products`, kết quả tìm kiếm/lọc, home chương sản phẩm nổi bật, khu phổ biến và tất cả sản phẩm. Các nơi này nhận hiệu ứng ngay qua head chung, không có bước chép code thủ công.
- Giữ các radio/label/fieldset native bên ngoài link chi tiết. Desktop từ 1024 px, fine pointer, hỗ trợ hover và không yêu cầu giảm chuyển động: ba panel rộng bằng nhau khi chưa tương tác; hover/focus tăng `flex-grow` từ 1 lên 4 trong 500 ms. Ảnh đóng lấy vùng crop của khung chung bằng `100cqw`; khi mở chuyển về chiều rộng panel, `object-fit: contain`, scale 1.02 để thấy sản phẩm rõ hơn. Không thay đổi kích thước toàn card khi mở panel.
- Namespace mới `.bs-product-3d*` thay phần CSS accordion cũ trong chính `product-accordion.css`. Không nạp một stylesheet Uiverse song song. CSS chặn transform hover cũ trên outer `.product-tile` riêng của component này; card wishlist/cart/order/payment/admin không nhận tilt.
- Outer article giữ nguyên vị trí để đo tọa độ. `.bs-product-3d__surface` bên trong xoay bằng `rotateX`/`rotateY`, perspective 1100 px, giới hạn hai trục ±6°. Lớp media dùng `translateZ(14px)` và các lớp nội dung có độ sâu nhỏ hơn. Rời chuột xóa biến góc, surface trở về trạng thái ban đầu qua transition 230 ms.
- JavaScript lưu điểm mới nhất và chỉ xếp tối đa một `requestAnimationFrame`; không tạo loop khi idle. Không lấy bounding box của phần đang xoay, tránh phản hồi tọa độ từ transform của chính nó. Reset khi rời/cancel/down con trỏ, focus, lỗi ảnh, blur/resize/pagehide, tài liệu ẩn hoặc đổi media preference. Chạm, đang giữ chuột hoặc trỏ lên nút/form không kích hoạt tilt.
- Ánh sáng radial champagne 17% đi theo `--bs-pointer-x/y`, nằm trong vùng ảnh và không bắt pointer event. Tên, hãng, giá, review/rating, badge tồn và wishlist giữ bên ngoài lớp sáng. Focus-visible ưu tiên hơn chuột; khi dùng bàn phím card không nghiêng.
- Tablet/mobile/coarse pointer hoặc reduced motion: một ảnh chính toàn cảnh, không tilt, không ánh sáng động, không transition accordion. Radio phụ ẩn khỏi tab order ở chế độ một ảnh. JavaScript tắt vẫn có ảnh chính, metadata và link; desktop vẫn có accordion CSS/native focus.
- Preview video giữ nguyên nhánh poster/video của fragment và `catalog-preview.js`. Khi phát video, surface không xoay, lớp sáng tắt và accordion được ẩn nếu hiện diện. Wishlist là form hiện hành độc lập, không thêm nút giỏ hoặc thay SKU từ lựa chọn ảnh.

## Nguồn ảnh và fallback

Giữ dữ liệu `anhTheSanPham`/`thumbnail` đang được backend hiện hành cung cấp. Không tạo ảnh, lấy ảnh Internet, chuyển URL IMG-32–IMG-36 hoặc sửa database.

- Từ 3 URL hợp lệ của cùng sản phẩm: giữ 3 nguồn đã chọn bởi bộ ảnh hiện hành.
- Hai nguồn: giữ hai ảnh biến thể và một crop của ảnh đầu; caption vẫn “2 ảnh biến thể · 1 khung cắt”. Vanicream demo đã kiểm HTTP cho trường hợp này.
- Một nguồn: ba panel dùng cùng URL, crop khác nhau; giữ caption “3 khung cắt từ cùng một ảnh”, không mô tả thành ba góc chụp thật. Desktop ưu tiên vùng trên/thân trong trạng thái đóng và toàn cảnh hơn khi mở. Tên crop/dữ liệu nguồn được giữ theo model hiện có.
- Nhãn “Ảnh minh họa” vẫn lấy từ manifest AI và nằm trên lớp ánh sáng.
- Không có ảnh: giữ placeholder cũ, không render nhóm panel. Tải ảnh lỗi: `app.js` vẫn xử lý `data-catalog-image`/`data-catalog-placeholder`; ẩn cả nhóm, hiện placeholder, chuyển focus tới link nếu nhóm đang focus. Chỉ đổi tên class trạng thái sang namespace mới; không sửa xử lý ảnh của cart/order.

## Kết quả kiểm thử thực tế

- **Maven PASS:** JDK 21.0.13, Maven 3.9.11, offline cache có sẵn `target/core01-m2`, build riêng `target/ui02-3d-build`. `mvn test` qua POM tạm chỉ đổi thư mục output: **467 lượt, 291 PASS, 176 SKIPPED, 0 FAIL, 0 ERROR**. `mvn -DskipTests package` đạt, gồm lần đóng gói cuối sau thay đổi static assets. Không clean target của các task khác. Các fixture bị skip không được tính là đã chạy.
- **JavaScript 11/11 PASS:** `node --test docs/qa/UI-02-3d/tilt.test.mjs` thực thi chính file JS trong VM với DOM/media/RAF stub. Kiểm gom frame, tọa độ mới nhất, clamp ±6°, ánh sáng 0–100%, idle, reset và guard cho touch/nút/focus/video/lỗi ảnh/reduced motion. Đây là unit test vòng đời, không phải DOM/render thật.
- **HTTP MariaDB 38/38 PASS:** JAR final chạy dev tại loopback cổng 18091, schema demo V16, Flyway enabled/target 16 và JPA validate; không seed hoặc nâng database. `/` có 21 card; catalog đủ 31 sản phẩm qua ba trang; tìm kiếm, rỗng, lọc hãng và sort giữ nguyên. Native group độc lập giữa các khu home, radio không lồng trong link. 32 PNG trả về khớp SHA-256 manifest. CSS và JS mới do JAR phục vụ khớp source cuối.
- **Guest actions qua HTTP PASS:** nút yêu thích dẫn tới login; chọn rõ 4 oz và 16 oz trên PDP, POST CSRF thật vào giỏ session, nhận đúng `DEMO-026-B` và `DEMO-026` cùng URL ảnh; POST thiếu CSRF trả 403. Không checkout, tạo đơn hoặc trừ kho. Đây không phải xác nhận click/focus trên browser hay yêu thích của Customer đã đăng nhập.
- **Thymeleaf PASS:** các MVC test hiện hành gồm render 1/2/3 ảnh, không ảnh, escaping, tiền, điều hướng và nhánh preview video. Lượt này chỉ cập nhật selector kỳ vọng sang namespace mới.
- **Browser BLOCKED_ENVIRONMENT:** công cụ Browser trả “No browser is available”. Đã thử Chrome headless local `158.0.8127.37` trên trang thật bằng CDP, profile/cache/log đều trong repo. Lượt đầu GPU process thoát với `-1073741790`, báo “GPU process isn't usable”, `Page.enable` timeout. Lượt dự phòng in-process không kết nối được endpoint ổn định. Không chạy được các assertion render và không có ảnh chụp.

**Chưa kiểm chứng:** desktop 1440/1280, tablet 768, mobile 390/320 về layout thực; mở từng panel, góc tilt và reset được vẽ, độ mượt, ánh sáng/độ tương phản, clipping trong carousel, click wishlist/detail thực, focus và reduced motion runtime, ảnh lỗi runtime, video phát thật và console của trang. Các mảng console/exception rỗng trong JSON không phải PASS vì trang chưa chạy. Không dùng demo hoặc screenshot cũ thay bằng chứng.

Khác biệt đáng kể với tham chiếu: giữ nguồn nhiều ảnh và điều khiển radio native của source mới nhất; góc tilt 6° cho cả hai trục; article đứng yên và surface xoay riêng; mobile/reduced motion luôn về một ảnh. Việc tương đồng trực quan với video tham chiếu vẫn chưa được nghiệm thu.

## File thay đổi riêng trong lượt 3D

1. `src/main/resources/templates/fragments/product-card.html`: wrapper surface, namespace, credit; giữ model và hành động.
2. `src/main/resources/templates/fragments/head.html`: nạp JS mới trên storefront.
3. `src/main/resources/static/css/product-accordion.css`: thay CSS accordion cũ bằng accordion/3D/lighting/focus/mobile.
4. `src/main/resources/static/js/product-card-3d.js` **mới**: pointer/RAF/cleanup, không ghi nghiệp vụ.
5. `src/main/resources/static/js/app.js`: đổi class fallback nhiều panel sang namespace mới.
6. `src/test/java/com/beautyshop/controller/GiaoDienPagesTest.java`: sửa selector của bài render hiện có.
7. `docs/03-roadmap-and-team.md`: ghi tiến độ và giới hạn nghiệm thu.
8. Báo cáo này và `docs/qa/UI-02-3d/`: script QA, kết quả, patch và hash bảo toàn workspace.

`storefront.css`, `catalog-preview.js`, các fragment wishlist/rating, toàn bộ Java/backend và migration **không sửa trong lượt này**. Diff hiện tại vẫn có phần UI-02 từ các lượt trước (model ảnh theo lô, phục hồi hash và test liên quan); xem báo cáo `UI-02-product-accordion.md` khi cân nhắc commit tổng UI-02, tránh stage toàn bộ workspace có CORE-01/UI-01.

## Bằng chứng và tái chạy

Tại `docs/qa/UI-02-3d/`: `maven-results.json`, `http-results.json`, `tilt-tests.log`, `browser-results.json`, `browser-attempt-initial.json`, `chrome-initial.log`, `chrome.log`, `maven-test-isolated.log`, `maven-package-isolated.log`, `dev.log`, `dev-preflight.txt`, `workspace-before.json`, `workspace-preservation.json`, `implementation.patch`. Log bị Git ignore theo quy ước nhưng tồn tại trong project. Không có screenshot mới tại `docs/ui/screenshots/UI-02/`.

Script QA (không phải bộ cài): `verify-maven.ps1`, `preview-dev.ps1`, `verify-http.mjs`, `tilt.test.mjs`, `browser-qa.mjs`. Từ gốc repo, chạy Maven bằng `powershell -NoProfile -ExecutionPolicy Bypass -File docs/qa/UI-02-3d/verify-maven.ps1`; preview dùng script tương ứng, HTTP dùng `node docs/qa/UI-02-3d/verify-http.mjs`; browser dùng `node docs/qa/UI-02-3d/browser-qa.mjs` khi host cho phép Chrome hoạt động. Instance dev QA đã dừng sau xác minh. Không yêu cầu người dùng chép code, không commit tự động.
