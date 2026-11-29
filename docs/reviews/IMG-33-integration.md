# IMG-33 — Tích hợp ảnh SKU

## Thay đổi

- Thêm endpoint chỉ đọc `/product-images/{SKU}/main.png`, lấy thư mục từ `BEAUTYSHOP_PRODUCT_IMAGES_DIR` (mặc định `./assets-raw/products`). Resolve canonical path và kiểm tra nằm trong image root; chỉ nhận SKU demo theo mẫu, không expose manifest hoặc directory listing. URL ảnh cũ `/img/products/**` và `/uploads/sku/**` vẫn được giữ nguyên.
- Cập nhật script seed demo đọc manifest `AI_ILLUSTRATION`, kiểm tra exact path và file tồn tại rồi lưu URL theo SKU vào `bien_the_san_pham.url_hinh_anh`. Script chỉ dành cho database demo; chạy lại seed để cập nhật URL nếu database đã được seed trước IMG-33.
- Catalog, PDP, cart, checkout, wishlist và customer order summary dùng URL SKU sẵn có; nhãn “Ảnh minh họa” chỉ hiện cho URL `/product-images/` (marker trạng thái AI). PDP reloads với `variant` đã chọn, nên ảnh/giá/tồn kho vẫn đi cùng cùng SKU.
- Fallback ảnh hỏng/thiếu giữ theo JS/template hiện có; endpoint trả 404 cho file thiếu.
- `.gitignore` chỉ cho phép các `DEMO-*/main.png` và `manifest.json` trong `assets-raw/products`; ảnh archetype/contact sheet/temp khác vẫn ignore.

## Mapping và số lượng

32/32 SKU trong manifest ánh xạ tới `/product-images/{SKU}/main.png`. `DEMO-026` ánh xạ hũ 16 oz; `DEMO-026-B` ánh xạ ảnh hũ 4 oz. Bảng đầy đủ: `docs/qa/IMG-33/sku-image-url-map.json`. Audit ảnh: `docs/qa/IMG-32/image-audit.json` (32 file, 32 SHA-256 khác nhau, 1:1).

## Kiểm chứng đã chạy

- Kiểm tra file và mapping manifest PowerShell: 32/32 tồn tại, đúng SKU và trạng thái.
- `git check-ignore`: main.png và manifest không bị ignore; archetype `jar.png` vẫn bị ignore.
- PowerShell parser cho script seed: OK.
- `mvn test`: BLOCKED — Maven local repository mặc định `C:\.m2\repository` không thể tạo trong sandbox. Thử repository tạm trong workspace: dependency Spring Boot parent chưa cache và network permission denied.
- `mvn -DskipTests package`: BLOCKED cùng nguyên nhân local repository không truy cập được.
- Do build không chạy được, chưa xác minh HTTP 200/Content-Type, HTTP 404/path traversal qua Spring MVC, render Thymeleaf, browser SKU switching/cart, MariaDB seed hoặc Docker runtime. Có unit tests cho controller nhưng chưa chạy.
- Không có Dockerfile hoặc app service trong compose hiện tại; cấu hình deploy bằng read-only mount tại `BEAUTYSHOP_PRODUCT_IMAGES_DIR` ghi ở `docs/deployment/07-product-images.md`.

## Files cần commit

- IMG-33 source: `.gitignore`, `scripts/internal/seed-demo-catalog.ps1`, `src/main/java/com/beautyshop/controller/AnhSanPham_Controller.java`, `src/main/java/com/beautyshop/repository/AnhBienTheHienThi.java`, `src/main/java/com/beautyshop/security/Security_Config.java`, `src/main/resources/application.properties`, `src/main/resources/static/css/storefront.css`, templates cart/commerce/product-card/product detail, `src/test/java/com/beautyshop/controller/AnhSanPham_ControllerTest.java`, `docs/deployment/07-product-images.md`.
- IMG-32 artifacts needed to distribute/verify image data: 32 `assets-raw/products/DEMO-*/main.png`, `assets-raw/products/manifest.json`, prompts/audit and IMG-32 report, contact sheet.
- No commit, merge, or push was performed.

- git add không thực hiện được: sandbox từ chối ghi .git/index.lock (quyền .git chỉ đọc). Không file nào được stage; các file trong phạm vi vẫn hiện ở git status để owner stage trên máy có quyền Git.
