# IMPORT-08 — Nhập sản phẩm và biến thể từ XLSX

Nhánh feat/import08-excel-products bắt đầu từ origin/main tại 447c74a. Baseline có DATA-AI-01 và trigger đồng bộ DATA-AI-02. QA chạy với Java 21, MariaDB 11.4 và MongoDB 7.0 trong fixture riêng của máy.

## Hợp đồng import

- Vào **Quản trị → Sản phẩm và biến thể → Nhập Excel**. Mẫu XLSX có tiêu đề tiếng Việt, ví dụ hai biến thể cùng một sản phẩm và sheet INSTRUCTIONS. Backend nhận tiêu đề kỹ thuật hoặc tiêu đề tương ứng trong mẫu, theo thứ tự cột đã công bố. Danh sách ID danh mục và thương hiệu đang hoạt động có ngay trong Admin.
- PRODUCTS và VARIANTS liên kết theo product_ref. Các ref trong mỗi loại mã dùng chữ không dấu, số, gạch dưới hoặc gạch ngang và được so khớp không phân biệt hoa thường. Hệ thống sinh slug từ tên sản phẩm tiếng Việt. Slug đã có hoặc trùng trong lô được báo lỗi để tránh ghi đè.
- Giá là số nguyên VNĐ theo DTO hiện tại. Hỗ trợ ô số và chuỗi phân cách hàng nghìn như 185.000,00 ₫ hoặc 185,000.00. Giá có phần lẻ khác 0 bị từ chối. Tồn kho là int không âm. Mỗi sản phẩm có ít nhất một biến thể hợp lệ.
- Dung lượng tối đa 2 MiB, 100 sản phẩm và 300 biến thể. Bản xem trước chỉ giữ dữ liệu đã đọc trong session Admin, có hiệu lực 15 phút. Preview hiển thị dữ liệu trước/sau và lỗi từng dòng. Biên nhận lưu mã hệ thống và báo cáo từng dòng sau commit, không chứa workbook gốc.
- Cả hai cột ảnh cũ có thể NULL. IMPORT-08 chạy được trên baseline chưa có IMAGE-07. XLSX không có cột URL ảnh.

## Giao dịch và bảo mật

- Nhập mới bằng service catalog và SKU hiện có. Luồng xác nhận dùng khóa danh mục/thương hiệu, kiểm tra lại slug, cấp SKU theo bộ đếm của sản phẩm cha và ghi audit. Một lỗi ghi làm rollback biên nhận, sản phẩm, SKU và job đồng bộ của toàn lô.
- Flyway V32 tạo bảng bien_nhan_nhap_catalog. Dùng V32 để tránh V30 của Track04 và giữ V31 còn trống. SHA-256 của tệp có ràng buộc UNIQUE. Hai lần xác nhận đồng thời hoặc tải lại đúng tệp trả về cùng kết quả cho chủ biên nhận. Tệp đã được lưu lại với bytes khác vẫn qua kiểm tra slug.
- Chỉ ROLE_ADMIN có thể tải mẫu, xem trước và xác nhận. POST dùng CSRF. Biên nhận và CSV chỉ đọc được bởi Admin sở hữu biên nhận. Báo cáo preview cần đúng session.
- XLSX được kiểm tra các phần OOXML, số phần và giới hạn giải nén trước khi Apache POI đọc ô. Trình đọc chặn DTD/thực thể XML, công thức, macro, liên kết ngoài và phần ảnh nhúng. CSV được quote và bảo vệ ô văn bản bắt đầu bằng ký tự công thức.
- Trigger V27 ghi job DATA-AI-02 cùng transaction catalog. Worker chỉ đọc job đã commit và gọi provider theo cấu hình sẵn có. Import không gọi embedding trong request xác nhận.

## Kết quả QA

| Kiểm tra | Trạng thái | Bằng chứng |
| --- | --- | --- |
| Maven trên Java 21 | PASS | mvn -B test phát hiện 558 test, 332 chạy, 226 skip, không lỗi hoặc thất bại. mvn -B -DskipTests package tạo JAR. [Tóm tắt lệnh](test-summary.txt). |
| Mẫu XLSX | PASS | Trình đọc ứng dụng xác nhận được ba sheet, Unicode, 1 sản phẩm và 2 biến thể. [Kiểm tra workbook](template-inspect.ndjson). |
| Import và bảo mật | PASS | 9 test gồm 1 sản phẩm/1 SKU, 10/15, file có sheet sai, ref trùng, danh mục/thương hiệu không hợp lệ, giá VND, công thức, macro, liên kết ngoài, DTD, tỷ lệ giải nén, file lớn, CSV an toàn, CSRF, 403, 404 và chủ biên nhận. |
| Xác nhận và mua hàng | PASS | Hai xác nhận đồng thời chỉ tạo một biên nhận. Slug bị chiếm sau preview làm rollback sản phẩm, SKU và job của cả lô. Một SKU nhập không ảnh được mua COD và tồn giảm từ 6 xuống 5. |
| Edge 1440px và 390px | PASS | Tải mẫu, upload thật 1 sản phẩm/2 SKU, xem trước, xác nhận, tải CSV và tìm lại biên nhận khi retry. Đo chiều cao dòng để kiểm tra chữ không chồng lên nhau ở 390px. [Kết quả Edge](browser.json). |
| Flyway | PASS | Fixture demo nâng từ V27 lên V32 và validate 26 migration. Kiểm tra riêng bộ V28 Voucher05, V29 IMAGE-07, V30 Track04 và V32 IMPORT-08, validate 29 migration. |
| Dữ liệu demo | PASS | 31 sản phẩm, 32 SKU và 129 tệp ảnh giữ cùng SHA-256 trước và sau khi nâng cấp và chạy lô kiểm thử. Snapshot catalog so khớp ID, tên, slug, URL ảnh, SKU, giá, tồn, tạm giữ và trạng thái. [Dữ liệu đối chiếu](demo.json). |
| Catalog, SKU, auth, wishlist, review, COD, FAQ và RAG | PASS | Hồi quy tích hợp với MariaDB và MongoDB fixture. COD và RAG được chạy lại trên schema chưa seed, 19 test đạt, 1 smoke AI tùy chọn SKIPPED. Một smoke FAQ tùy chọn cũng SKIPPED. |

## Bằng chứng giao diện

- [Bản xem trước 1440px](../../ui/screenshots/IMPORT-08/preview-1440.png) và [390px](../../ui/screenshots/IMPORT-08/preview-390.png).
- [Kết quả nhập 1440px](../../ui/screenshots/IMPORT-08/result-1440.png) và [390px](../../ui/screenshots/IMPORT-08/result-390.png).
- Mẫu Excel [PRODUCTS](../../ui/screenshots/IMPORT-08/xlsx-products.png), [VARIANTS](../../ui/screenshots/IMPORT-08/xlsx-variants.png) và [INSTRUCTIONS](../../ui/screenshots/IMPORT-08/xlsx-instructions.png).

## Giới hạn

- File mẫu dùng ID minh họa. Admin tra ID đang hoạt động của môi trường trước khi tải dữ liệu thật.
- Import chỉ tạo mới. Workbook có ảnh, bảng Excel mở rộng, macro hoặc metadata công thức cần được rút gọn về hai sheet dữ liệu tĩnh của mẫu trước khi nhập.
- Provider AI thật và database beautyshop_demo_20261202 thuộc phạm vi SKIPPED.
- Lần gom hồi quy chung với demo seed gặp va chạm SKU cố định ở test COD và khác tập nguồn kỳ vọng ở test RAG. Hai nhóm đạt khi chạy trên schema trống với dữ liệu do từng test tự chuẩn bị.
