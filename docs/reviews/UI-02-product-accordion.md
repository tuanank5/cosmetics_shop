# UI-02 · Product image accordion

30/11/2026 · Đã triển khai và đạt Maven/HTTP trên demo. **Render Chrome, responsive và thao tác bàn phím thực tế còn NOT RUN**. Không commit hoặc push.

## Ảnh và fallback

Schema hiện tại có một `bien_the_san_pham.url_hinh_anh` cho mỗi SKU, không có gallery nhiều góc của cùng SKU. Bộ IMG-35 có 32 PNG riêng trên 31 sản phẩm; Vanicream có hai SKU với hai ảnh. Giữ README, SRS, BR, ERD v5, DECISIONS và nghiệp vụ hiện hành. Không thêm cột/bảng hoặc tạo ảnh mới.

Card dùng nguồn SKU đang hoạt động, thuộc sản phẩm/thương hiệu/danh mục đang hoạt động. Lấy ảnh theo một truy vấn chỉ đọc cho các mã sản phẩm đang hiển thị, sắp xếp theo giá rồi mã biến thể; loại URL trùng và URL ngoài whitelist ảnh hiện hành. Không truy vấn từng card. Không đổi truy vấn tính giá, badge tồn, bộ lọc hoặc chọn SKU mua hàng.

- Từ 3 URL khác nhau: dùng 3 ảnh đầu tiên theo thứ tự trên, giữ toàn ảnh với `object-fit: contain`. Ghi “Ảnh các biến thể sản phẩm”; không gọi là ba góc chụp cùng SKU.
- 2 URL: dùng cả hai ảnh, panel thứ ba là crop của ảnh đầu và ghi “Cắt ảnh 1”. Caption “2 ảnh biến thể · 1 khung cắt”. Trường hợp này đã chạy trên Vanicream thật trong demo.
- 1 URL: chọn **phương án fallback 2** của prompt, ba panel từ cùng ảnh, tên “Toàn ảnh / Cắt giữa / Cắt phải”, caption “3 khung cắt từ cùng một ảnh”. Không giả vờ có ảnh chụp mới. 30 sản phẩm demo thuộc trường hợp này.
- Không có ảnh: giữ placeholder hiện hành, không render radio/URL rỗng. Nếu tải ảnh lỗi, ẩn nhóm panel và ghi chú, hiện placeholder; chuyển focus tới link chi tiết nếu focus đang nằm trong nhóm bị ẩn. Chưa chạy kịch bản lỗi ảnh bằng Chrome.
- Preview video tùy chọn giữ ưu tiên nguồn media hiện hành và nhánh một poster/video; không tự tạo gallery cho video. Không thêm video demo.

Endpoint vẫn là `/product-images/{SKU}/main.png`, `/uploads/sku/{UUID}.png|jpg` hoặc các ảnh local hợp lệ dưới `/img/products/`. Toàn bộ 32 ảnh IMG-35 được đối chiếu response HTTP với SHA-256 trong manifest. Nhãn “Ảnh minh họa” được giữ nếu bộ ảnh có nguồn AI.

## Tương tác và accessibility

CSS mới scope bằng `.bs-product-accordion*`; không thêm rule `.card` toàn cục. Khung ảnh giữ tỷ lệ cũ, dark/charcoal, viền champagne, khoảng cách nhỏ. Kế thừa nâng/shadow của UI-02 và zoom riêng ảnh đang hover 1.04 lần. Accordion mở bằng `flex-grow`, transition 240 ms; không dùng animation JavaScript.

Desktop từ 1024 px, có hover/fine pointer và card rộng từ 192 px: hiện ba panel cạnh nhau; hover hoặc focus mở panel tương ứng. Khi focus và hover khác nhau, focus được ưu tiên. Card hẹp, tablet/mobile: hiện một ảnh chính và ba lựa chọn phía dưới, chọn bằng tap. Container query giúp card nhỏ trong home không ép ba panel quá hẹp.

Chọn ảnh dùng radio/label/fieldset/legend native, nên hoạt động với bàn phím và khi tắt JavaScript. Lựa chọn mặc định là panel đầu; tên nhóm riêng theo origin và mã sản phẩm để các khu home độc lập. Có focus-visible trên label, vùng chọn cao 44 px. Motion chỉ khai báo khi `prefers-reduced-motion: no-preference`. Đây là điều kiện trong mã; chưa xác minh bằng computed style hoặc render trên thiết bị.

Các điều khiển ảnh nằm ngoài link chi tiết, không lồng radio/button vào anchor. Giữ URL và query hiện hành. Hash quay lại card giữ tên cũ, chuyển ID lên toàn article để thấy cả ảnh; `home-carousel.js` lưu ID từ article khi bấm link. Các phím radio không gọi handler tùy biến; Swiper vendor hiện có guard bỏ qua INPUT. Việc chọn ảnh chỉ đổi nội dung nhìn thấy, không ghi SKU vào form giỏ.

Tên, giá “Từ”, review, badge và link “Xem sản phẩm” nằm dưới ảnh; form yêu thích độc lập được giữ nguyên. `/account/wishlist` tiếp tục dùng bố cục và nghiệp vụ hiện hành, không biến lựa chọn ảnh thành chọn SKU. Backend giỏ, tồn, giá, CSRF, quyền và schema không sửa.

## Kiểm chứng đã chạy

- **Maven PASS:** JDK 21.0.13, Maven 3.9.11, cache offline `target/core01-m2`, build riêng `target/ui02-accordion-build`; 467 lượt, **291 PASS, 176 SKIPPED, 0 FAIL, 0 ERROR**. `-DskipTests package` thành công. Các fixture bị skip không được coi là đã chạy.
- **10 ca mới:** DTO chọn ảnh cho 1/2/3+, URL trùng/rỗng và nhãn AI; service đọc theo lô, lọc URL và lỗi dữ liệu phụ; JPQL thật trên H2 kiểm active hierarchy và thứ tự; MVC render thật Thymeleaf cho cả 1/2/3 ảnh, escape tên sản phẩm và kiểm radio không nằm trong link. Nguồn ảnh trong các test 3+ là fixture đường dẫn, không phải ảnh mới nạp lên website.
- **MariaDB dev PASS:** chạy JAR final trên loopback cổng 18090, schema demo V16. Giữ Flyway bật, target 16 và JPA validate. Log xác nhận đủ migration hiện hành, không nâng schema. Không seed, không tạo đơn hoặc gửi mail/thanh toán. Instance QA đã dừng khi xong.
- **HTTP 37/37 PASS:** home có 21 card; catalog có 31 sản phẩm qua ba trang; 30 card một nguồn có nhãn crop đúng, card Vanicream dùng hai URL riêng và một crop; radio có nhóm độc lập, một lựa chọn mặc định; link không chứa điều khiển lồng; hash nằm trên toàn card. Tìm kiếm, rỗng, lọc hãng và sort giá vẫn đúng. CSS mới được JAR phục vụ khớp file nguồn.
- **Guest actions qua HTTP PASS:** yêu thích chuyển đăng nhập; chọn riêng 4 oz/16 oz qua PDP, POST form CSRF thật vào giỏ session, giỏ chứa đúng `DEMO-026-B`/`DEMO-026` và URL ảnh; thiếu CSRF trả 403. Không gọi checkout, không trừ kho. Đây là HTTP, không phải click trình duyệt.
- **NOT RUN:** render desktop/tablet/mobile, hover mượt, touch, keyboard/focus, giảm chuyển động thực thi, clipping carousel, lỗi ảnh runtime, Back/scroll/focus thực tế và thao tác wishlist Customer đã đăng nhập. Không có screenshot mới, không dùng ảnh của task trước làm chứng cứ cho accordion.

Chrome trả `Browser is not available: chrome`. Theo [Browser SKILL.md](C:/Users/phamm/.codex/plugins/cache/openai-bundled/browser/26.818.61809/skills/control-in-app-browser/SKILL.md), “An explicit browser request is a hard constraint: use only that browser and never fall back to another browser surface.” Yêu cầu Chrome của UI-02 chưa có kết nối nên không thay bằng một trình duyệt khác hoặc công cụ điều khiển ngoài quy trình. Kết nối tại **Settings → Computer use**, rồi chạy checklist trong `docs/qa/UI-02-accordion/browser-checklist.md` để chốt phần này.

## File thay đổi

- `src/main/java/com/beautyshop/dto/AnhTheSanPham_Dto.java`: kế hoạch ba panel và nhãn fallback.
- `src/main/java/com/beautyshop/service/AnhTheSanPham_Service.java`: đọc ảnh theo lô, chỉ đọc.
- `src/main/java/com/beautyshop/repository/CuaHang_Repository.java`: projection/query ảnh theo cùng điều kiện công khai.
- `src/main/java/com/beautyshop/controller/CuaHang_Controller.java`, `Bootstrap_Controller.java`: cấp model ảnh cho catalog và các khu home.
- `src/main/resources/templates/fragments/product-card.html`: ba panel native, nhãn ảnh, link chi tiết và hash toàn card.
- `src/main/resources/templates/fragments/head.html`: nạp stylesheet scope mới.
- `src/main/resources/static/css/product-accordion.css`: layout, hover, touch, focus và motion.
- `src/main/resources/static/js/app.js`: fallback cho media nhiều panel, xử lý focus khi ảnh lỗi.
- `src/main/resources/static/js/home-carousel.js`: giữ khả năng quay lại đúng card.
- Test: `src/test/java/com/beautyshop/dto/AnhTheSanPhamTest.java`, `src/test/java/com/beautyshop/service/AnhTheSanPhamServiceTest.java`, `src/test/java/com/beautyshop/repository/CuaHangNoiBatRepositoryTest.java`, `src/test/java/com/beautyshop/controller/GiaoDienPagesTest.java`.
- `docs/03-roadmap-and-team.md`: bổ sung tiến độ accordion, không đổi nghiệm thu các WP khác.
- Báo cáo hiện tại và `docs/qa/UI-02-accordion/`: script Maven/dev/HTTP, checklist, kết quả JSON, log và ignore runtime.

Các thay đổi sẵn có của task khác trong workspace được giữ nguyên, bao gồm `storefront.css` của lượt hover trước. Không sửa ảnh, manifest, database migration hoặc `pom.xml`. POM kiểm chứng sinh tạm ở gốc, chỉ đổi thư mục build và được xóa sau khi chạy.

Bằng chứng: `docs/qa/UI-02-accordion/http-results.json`, `maven-results.json`, `browser-status.json`, `dev-preflight.txt`; các log `maven-test-isolated.log`, `maven-package-isolated.log`, `dev.log` nằm cùng thư mục, bị Git ignore theo quy ước hiện hành nhưng tồn tại trong repo trên máy. Script tái chạy: `verify-maven.ps1`, `preview-dev.ps1`, `verify-http.mjs`. Không commit, push hoặc mở PR.
