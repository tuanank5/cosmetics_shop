# DATA-AI-01 — Nâng cấp catalog demo BeautyShop

**PASS theo phạm vi chủ dự án đã duyệt ngày 02/12/2026.** MariaDB 12.2.2 tại 127.0.0.1:3306, schema `beautyshop_demo_20261202`, chứa 31 sản phẩm demo và một sản phẩm đang hoạt động ngoài catalog (ID 32, slug `aaaa`, chưa có SKU). Chủ dự án đã duyệt giữ tổng bảng là 32 và cập nhật riêng 31 sản phẩm demo. Git và toàn bộ công việc thực hiện trong checkout chính trên ổ E: theo chỉ định riêng của task.

## Dữ liệu và nguồn

Đã đọc đủ 31 đối tượng JSONL, 32 dòng TSV, cả hai bản DRAFT JSON và CSV ở thư mục nguồn. Đã so sánh tất cả trường của hai bản DRAFT theo SKU, đối chiếu SKU, biến thể, tên, hãng và slug với seed và dữ liệu MariaDB. Có 8 hãng, 32 SKU duy nhất; hai SKU Vanicream dùng chung ID 26. [Danh sách 31 sản phẩm và 32 SKU cùng URL hãng, ngày, trạng thái và trường thiếu](source-review.tsv). [Định danh đọc từ MariaDB](identity.tsv).

| Thuộc tính | Số sản phẩm demo có dữ liệu sau cập nhật |
|---|---:|
| Mô tả tiếng Việt, nguồn hãng và ngày đối chiếu | 31 |
| Thành phần tiêu biểu | 30 |
| Loại da có bằng chứng | 21 |
| Hướng dẫn sử dụng | 28 |

Công dụng, kết cấu, vùng dùng và lưu ý được đưa vào mô tả hoặc hướng dẫn tùy bằng chứng. Trạng thái xác minh lưu ở bảng QA. Các ô thiếu bằng chứng để NULL. [So sánh từng trường trước/sau cho từng SKU](comparison.tsv).

- Eucerin R018–R021 có khác biệt giữa nháp và JSONL về loại da. Hướng dẫn của hãng xác nhận R018 dùng được cho mọi loại da kể cả da nhạy cảm. FAQ R019–R021 xác nhận cùng phạm vi. Với R020, phần giới thiệu nhắc ban đêm nhưng hướng dẫn sử dụng cho phép sáng hoặc tối. [Hướng dẫn Eucerin](https://www.eucerinus.com/about-skin/basic-skin-knowledge/steps-for-a-skincare-routine) · [Gel-Cream](https://www.eucerinus.com/products/immersive-hydration/immersive-hydration-gel-cream).
- R009 có nhiều màu và mức SPF. Giữ hướng dẫn dùng chung của hãng, tránh gán SPF cụ thể cho SKU. R010, R016 và R017 là sản phẩm môi; R014 dành cho vùng mắt. Da thiếu nước là tình trạng. R003 chỉ mô tả phù hợp với da dễ nổi mụn. [Anthelios](https://www.laroche-posay.us/our-products/sunscreen/tinted-sunscreen/anthelios-mineral-tinted-sunscreen-for-face-with-spf-antheliosmineraltintedsunscreen.html).
- R011–R013 lấy thành phần từ danh sách hoặc phần công bố công thức của Bioderma. R016 dùng hướng dẫn thoa lên môi sạch, khô vào buổi tối cách ngày. R022 dùng hướng dẫn của Avène và tên thành phần cụ thể. [Bioderma Hydrabio Toner](https://www.bioderma.us/en/p/all-products/face-care/face-moisturizer-and-daily-skincare/hydrabio-toner.html) · [The Ordinary](https://theordinary.com/pha-5-exfoliating-lip-serum-100721.html?pp=0) · [Avène](https://www.aveneusa.com/cicalfate-restorative-protective-cream-benefits-uses-and-how-to-apply).
- R030–R031 có ít nội dung công bố truy xuất được ngoài tên và đặc tính sản phẩm. Loại da và hướng dẫn để trống. Đánh giá người dùng không được dùng làm bằng chứng. Cột research_note lưu ghi chú ban đầu của bản nháp; kết quả cuối nằm trong snapshot sau cập nhật.

## Sao lưu và triển khai

`mariadb-dump --single-transaction --quick --hex-blob --triggers --events --routines` trả mã 0. Bản trước thay đổi nằm trong `runtime-private/DATA-AI-01/pre-update.sql`, dung lượng 920309 byte, chứa câu lệnh nạp dữ liệu và dấu kết thúc dump. SHA-256 là `BFB35FF21907F453C06D0D68D7AB93D1D043EE727C37A4C102504EC67A48CE00`. Đã xác nhận Git bỏ qua backup. Chưa diễn tập phục hồi.

`py -3 scripts/update-demo-product-content.py` kiểm tra schema, Flyway, tạo và kiểm tra backup riêng cho từng lần chạy. Transaction kiểm tra định danh theo SKU, slug, tên, hãng, quan hệ và đối chiếu nhị phân bốn trường nội dung trước COMMIT. Lỗi SQL dẫn tới ROLLBACK. Lần đầu đổi 31 dòng; đợt bổ sung bằng chứng đổi 9 dòng trong cùng tập 31; lần chạy lại cuối cùng đổi 0. Đã đồng bộ CSV nguồn thực tế và lệnh INSERT seed. Seed toàn bộ không được chạy trên database đang sử dụng.

## Kết quả kiểm chứng

| Kiểm tra | Trước | Sau |
|---|---:|---:|
| Sản phẩm demo / tổng bảng sản phẩm | 31 / 32 | 31 / 32 |
| SKU / SKU của Vanicream Moisturizing Cream | 32 / 2 | 32 / 2 |
| File trong cây ảnh, gồm manifest và 32 main.png | 140 | 140, khớp từng SHA-256 |
| Flyway | V26 | V26, validate thành công 24 migration |
| Hibernate | | validate thành công 9 entity |
| Bảng nghiệp vụ ngoài san_pham | dump dữ liệu sắp theo khóa chính | cùng SHA-256 |

[Snapshot trước](before.tsv) · [Snapshot sau](after.tsv) · [Checksum toàn bộ cây ảnh](images.sha256). Đã so khớp ID, khóa ngoại, slug, giá, tồn, tạm giữ và URL ảnh gồm cả NULL. Sản phẩm ID 32 khớp toàn bộ trường trong snapshot. Hai bản dump logic các bảng ngoài san_pham có cùng SHA-256 `677F30D258FE9596F035AF751F4A47E889D069BC5C2A134E7C529BE3B6C3BCFC`. Bao gồm biến thể, tài khoản, giỏ, đơn, thanh toán và lịch sử. Chỉ bốn cột nội dung của san_pham xuất hiện trong SET.

Đã đọc lại nội dung tiếng Việt bằng utf8mb4. GET /products trả HTTP 200 và có liên kết sản phẩm demo. GET /products/demo-r026 với variant=26 và variant=27 trả đúng mô tả mới và đúng URL ảnh chính của từng SKU. Bytes nhận qua từng endpoint ảnh khớp SHA-256 của main.png trên đĩa. Kiểm tra ở mức HTML và HTTP.

`mvn test` dùng Temurin 21.0.13: 544 test được phát hiện, 326 chạy, 218 skipped, 0 lỗi, 0 thất bại. `mvn -DskipTests package` thành công. Lần gọi ban đầu Maven dùng JAVA_HOME trỏ Java 17 và lỗi class version; đã đặt lại JAVA_HOME cho tiến trình và chạy lại thành công trên Java 21. Đã gọi riêng Flyway.validate() và Hibernate hbm2ddl.auto=validate trên schema đích.

## RAG giai đoạn sau

KhoTriThuc_Service hiện ghép tên, hãng, danh mục và loại da. Bổ sung projection cho mô tả, thành phần và cách dùng; truyền vùng sử dụng, công dụng, lưu ý, ngày và URL bằng chứng cùng trạng thái xác minh theo trường. Liên kết hai SKU R026 với một hồ sơ sản phẩm. Đọc giá/tồn từ catalog tại thời điểm trả lời. Task này chỉ cập nhật dữ liệu catalog và seed.
