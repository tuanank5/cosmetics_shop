# IMG-36 · Nghiệm thu và chuẩn bị Pull Request

**Đủ điều kiện mở PR sau khi người phụ trách tạo nhánh, stage, commit và push. Chưa đủ điều kiện merge ở trạng thái Git hiện tại.** Nhánh đang kiểm tra là main. Index chưa có thay đổi. Một thành viên pull ngay lúc này sẽ chưa nhận được bộ ảnh.

## Kết quả

| Trạng thái | Hạng mục | Bằng chứng và giới hạn |
|---|---|---|
| PASS | File và mapping | Đọc manifest, đối chiếu research CSV và SELECT trên beautyshop_demo. 32 SKU thuộc 31 sản phẩm, đúng slug cha, tên biến thể và URL tương đối. Tất cả PNG có SHA-256 đúng, 32 hash khác nhau. DEMO-026 là 16 oz và DEMO-026-B là 4 oz. |
| PASS | HTTP ẩn danh | Tải lại 32/32 ảnh từ JAR đang chạy ở loopback cổng 18085. Media type image/png và hash của từng response khớp file. SKU sai định dạng và SKU thiếu trả 404. |
| PASS | Phạm vi endpoint | Route GET/HEAD chỉ khớp một segment SKU và tên main.png. Regex giới hạn ký tự, toRealPath và startsWith kiểm tra cả đích thực khi có liên kết. Các URL manifest.json và contact-sheet.png ở cả /product-images/ và /assets-raw/products/ đều trả 302 tới http://127.0.0.1:18085/login khi gọi ẩn danh. Bảo vệ đường dẫn còn dựa trên route cố định và root nằm ngoài static resources. Không suy ra an toàn chỉ từ 302. |
| BLOCKED | Phạm vi chưa thử trực tiếp | Chưa thử các URL metadata bằng phiên đã đăng nhập hoặc kiểm thử symlink qua HTTP. Controller kiểm tra mẫu SKU và vị trí file, không xác thực nội dung PNG hoặc tra DB ở mỗi request. Chỉ mount bộ ảnh đã duyệt, read-only. |
| PASS | Seed ảnh | So sánh before.tsv với after.tsv của IMG-35 sau khi chuẩn hóa riêng cột URL cho kết quả giống nhau. Chế độ -ImagesOnly chỉ UPDATE url_hinh_anh khi SKU/slug khớp và URL cũ thuộc diện được cập nhật. IMG-35 đã chạy lặp thành công. IMG-36 chỉ SELECT. |
| FAIL | So khớp tuyệt đối với snapshot demo | Duy nhất DEMO-020 có tồn hiện tại 2 so với 3 ở cả hai snapshot IMG-35. Giá và lượng tạm giữ khớp trên 32 dòng. Chưa xác định tác nhân thay đổi sau IMG-35. Không có bằng chứng seed ảnh gây chênh lệch, không khôi phục tồn. |
| PASS | Danh mục, PDP, guest cart | Bằng chứng Chrome IMG-35 tại docs/qa/IMG-35/live.json cho 31 sản phẩm, hai biến thể Vanicream, chuyển ảnh/giá/tồn, thêm đúng SKU, badge và fallback giả lập. IMG-36 xác nhận lại HTTP/DB, không chạy lại Chrome. |
| BLOCKED | Đơn sau đăng nhập | IMG-35 xác minh SQL trên 206 dòng đơn. Chưa nghiệm thu trang đơn bằng tài khoản sở hữu đơn. |
| PASS | Maven | Đọc toàn bộ maven.csv IMG-35. 456 ca, 281 PASS, 175 SKIPPED, 0 FAIL, 0 ERROR. JAR đóng gói thành công. IMG-36 chỉ sửa tài liệu. |
| PASS | Hợp đồng deployment | JAR IMG-35 không chứa bộ ảnh. application.properties ánh xạ BEAUTYSHOP_PRODUCT_IMAGES_DIR. Controller và Advice dùng cùng root. Nhãn dựa trên SKU, image và status trong manifest, cache khi khởi động. Restart khi đổi manifest. |
| BLOCKED | Fresh clone và container | Đã đối chiếu lệnh với p00.ps1, local-env.ps1, seed-demo.ps1, .env.example và Compose. Chưa có commit để nghiệm thu clone sạch. Chưa chạy ứng dụng từ container. |
| NOT APPLICABLE | Service Java trong Compose hiện tại | Compose chỉ cung cấp dịch vụ phụ trợ. Cấu hình mount mẫu dành cho service Java riêng. |
| PASS | Git ignore và phạm vi | git ls-files --others --exclude-standard dưới assets-raw trả đúng danh sách 32 main.png và manifest. Contact sheet, archetype, target và .env bị ignore. git diff --check thành công. Không có thay đổi JavaScript runtime. QA có script Node verify.cjs. Danh sách file text đã kiểm tra dấu hiệu key/token phổ biến và mật khẩu gán trực tiếp. TSV chỉ có dữ liệu sản phẩm demo. |
| BLOCKED | Git tracking | git ls-files -- assets-raw chưa trả file nào. Đã chuẩn bị danh sách stage chính xác. Cần người phụ trách stage và kiểm tra index. |

## Các test bỏ qua

Nguồn đối chiếu từng test và lý do là docs/qa/IMG-35/maven.csv. Không có skip trực tiếp do thiếu API bên ngoài hoặc Redis được ghi trong Surefire.

| Gate | Số ca | Ảnh hưởng |
|---|---:|---|
| P01_MARIADB_TEST | 132 | Liên quan trực tiếp có BienTheSanPham (6), CuaHang (2), CatalogDonHang (4), DonHangCOD (10). Chưa có đầy đủ regression DB của catalog, SKU và đặt đơn. Guest cart đã thử trên Chrome, không thay thế việc kiểm tra merge giỏ sau đăng nhập và đơn thuộc người mua. |
| LOCAL_BOOTSTRAP_MIGRATION_FIXTURE, REFUND_MIGRATION_FIXTURE, AUTH_02_MIGRATION_FIXTURE | 3 + 2 + 1 | Migration và tương thích database, đặc biệt khi khởi tạo môi trường mới. |
| ACCOUNT_OUTBOX_DB_URL | 12 | Outbox tài khoản. |
| AI_HISTORY_IT, P23_MONGO_TEST, ARCH_01_BSON_PHASE | 13 + 9 + 1 | Lịch sử AI, review Mongo và tương thích BSON. |
| BACKUP_SYNTHETIC_FIXTURE, P21_DEMO_REPORT | 1 + 1 | Backup và báo cáo demo. |

## Nội dung PR đề xuất

**Nhánh** `feat/img-product-images`  
**Commit** `feat(catalog): serve SKU product images and label AI illustrations`  
**Tiêu đề PR** Tích hợp 32 ảnh SKU cho catalog, trang chi tiết và giỏ hàng BeautyShop

PR đưa bộ ảnh IMG-32 và manifest vào repository, phục vụ ảnh qua Spring MVC từ thư mục cấu hình ngoài JAR. Seed demo gán URL theo SKU. Template lấy metadata AI để hiển thị nhãn “Ảnh minh họa”. Hai biến thể Vanicream có ảnh riêng.

Kiểm thử gồm Maven 281 đạt, 175 bỏ qua, Chrome guest qua catalog/PDP/giỏ, HTTP và SHA-256 cho 32 ảnh. Trang đơn sau đăng nhập, clone mới và container ứng dụng còn chờ nghiệm thu. Thay đổi không yêu cầu migration schema.

### Checklist trước merge

- [x] Đối chiếu ảnh, manifest, URL database và response thật.
- [x] Đọc báo cáo IMG-32 tới IMG-35 và kiểm tra diff/code/ignore.
- [ ] Chủ nhánh stage đúng danh sách, review diff và kết quả CI trên commit thực.
- [ ] Trên checkout sạch, kiểm tra đủ 33 file được track và chạy demo theo docs/deployment/07-product-images.md.
- [ ] Review trang đơn bằng tài khoản sở hữu đơn trên fixture phù hợp. Ghi nhận kết quả hoặc giới hạn được chấp nhận trong PR.
- [ ] Nếu deploy bằng container, xác minh read-only mount và khả năng đọc manifest trước khi triển khai.

Danh sách đầy đủ từng file nằm ở docs/qa/IMG-36/stage-files.txt (UTF-8 không BOM). Bao gồm source/config/test IMG-33/34/35, tài liệu QA/review và asset chính thức. Các lệnh bên dưới dành cho người phụ trách sau khi review, chưa được thực hiện trong IMG-36.

```powershell
git switch -c feat/img-product-images
git add --pathspec-from-file=docs/qa/IMG-36/stage-files.txt
git diff --cached --check
git diff --cached --stat
git ls-files -- assets-raw/products
```

Sau khi pull, chạy từ gốc repo. Hướng dẫn docs/deployment/07-product-images.md ghi các biến DB_NAME/DB_URL cần cùng trỏ tới demo, các bước migrate, seed, khởi động và kiểm tra hai biến thể. Database đã seed có thể dùng -ImagesOnly theo docs/reviews/IMG-35-demo.md. Khi chạy ngoài gốc repo, cấu hình thư mục chứa manifest bằng BEAUTYSHOP_PRODUCT_IMAGES_DIR.
