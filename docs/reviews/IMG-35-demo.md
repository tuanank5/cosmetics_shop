# IMG-35 · Ảnh SKU trên database demo và website

## Database

Datasource dev thực tế dùng localhost cổng 3306 và schema beautyshop_demo. Client MariaDB kết nối qua loopback và xác minh DATABASE(), @@port, 31 slug sản phẩm và 32 SKU từ manifest. Đã kiểm tra SHA-256 của từng PNG trước khi ghi. Cả 32 URL ban đầu là NULL. Bản sao trước ghi và kết quả sau ghi nằm trong `docs/qa/IMG-35/before.tsv` và `after.tsv`. Các cột lần lượt là SKU, slug cha, ID biến thể, URL, giá, tồn và số lượng tạm giữ.

Script seed hiện có thêm tùy chọn -ImagesOnly. Chế độ này chỉ UPDATE cột URL trong transaction, ghép cả SKU lẫn slug cha và giữ ảnh upload của Admin. Nó không chạy các INSERT catalog, voucher hoặc script đơn hàng. Đã sửa lỗi Windows PowerShell 5.1 đọc cả mảng manifest thành một entry và sửa giá trị SQL NULL khi không có mapping. Đã chạy lại và kiểm tra idempotence trên demo. Kết quả cuối là 32 URL đúng trên 32 SKU. Đối chiếu toàn bộ các cột còn lại trong hai bản chụp cho kết quả giống nhau.

Lệnh tái chạy từ gốc repo với môi trường demo của phiên này:

```powershell
$cli = (Get-ChildItem 'C:\Program Files\MariaDB*\bin\mariadb.exe' | Select-Object -First 1).FullName
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\internal\seed-demo-catalog.ps1 -Database beautyshop_demo -Port 3306 -User $env:DB_USER -Client $cli -ImagesOnly
```

Rollback cho **bản chụp cụ thể của IMG-35** nằm trong `docs/qa/IMG-35/rollback.sql`. File có transaction và điều kiện khớp database, SKU, ID và URL vừa gán. Chỉ khi cần hoàn tác trên cùng demo, dùng phiên PowerShell có DB_PASSWORD, DB_USER và biến cli như trên:

```powershell
$env:MYSQL_PWD = $env:DB_PASSWORD
try {
    Get-Content .\docs\qa\IMG-35\rollback.sql | & $cli --no-defaults --protocol=tcp --skip-ssl -h 127.0.0.1 -P 3306 -u $env:DB_USER beautyshop_demo
    if ($LASTEXITCODE) { throw 'Rollback failed' }
} finally { Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue }
```

## Kiểm thử ứng dụng

Spring Boot chạy JDK 21.0.13 trên 127.0.0.1:18085, profile dev, JPA validate, Flyway tắt cho lượt nghiệm thu. MariaDB phục vụ catalog, MongoDB local có cổng mở, Redis local không lắng nghe. Các phép thử dùng phiên guest. Không gọi API thanh toán hoặc gửi email.

| Hạng mục | Kết quả thực tế |
|---|---|
| HTTP tới JAR | 32/32 GET trả 200, media type image/png, chữ ký PNG và SHA-256 response đúng. |
| Đường dẫn khác | SKU không tồn tại và SKU sai định dạng trả 404. Manifest và contact sheet trả 302, không trả nội dung file. Route cố định chỉ nhận main.png, controller kiểm tra đường dẫn thực thuộc root. |
| Catalog | Chrome đọc đủ 31 sản phẩm qua ba trang. Từng ảnh decode được, đúng sản phẩm cha, khung vuông, có badge và fallback ẩn. |
| Chi tiết | Gallery một ảnh. Bấm đổi Vanicream sang 16 oz thấy DEMO-026, 410.000 ₫, còn 4. Đổi sang 4 oz thấy DEMO-026-B, 245.000 ₫, còn 2. Cả hai ảnh decode thành công. |
| Giỏ hàng | Thêm từng biến thể qua form thật với session guest. Dòng giỏ tương ứng mang đúng SKU và URL ảnh của biến thể. |
| Nhãn và fallback | ControllerAdvice đọc trạng thái AI_ILLUSTRATION trong manifest khi khởi động và cung cấp tập URL cho template. Không đọc file lại cho mỗi request. Catalog và PDP đã kiểm tra badge trên Chrome. Khi giả lập lỗi tải ảnh trên PDP, placeholder hiển thị. |
| Đơn hàng | Truy vấn SELECT đối chiếu 206/206 dòng demo có SKU snapshot và URL của biến thể khớp. Chưa nghiệm thu màn hình đơn sau đăng nhập. Khách do seed đơn tạo có mật khẩu ngẫu nhiên không lưu, phiên QA không có tài khoản sở hữu đơn có thể đăng nhập. |

Script HTTP/Chrome và kết quả nằm trong `docs/qa/IMG-35/verify.cjs` và `live.json`. Chạy từ gốc repo bằng `node docs/qa/IMG-35/verify.cjs` khi app ở cổng 18085, đặt PLAYWRIGHT_CORE tới module playwright-core và CHROME_EXE tới Chrome trên host.

## Maven và Git

Maven offline package trên JDK 21.0.13 dùng output riêng target/img35-build. BUILD SUCCESS, 281 PASS, 0 FAIL, 0 ERROR, 175 SKIPPED. Danh sách đầy đủ từng ca và lý do nằm trong `docs/qa/IMG-35/maven.csv`. Các gate không được bật trên demo.

| Điều kiện fixture chưa bật | Số ca |
|---|---:|
| P01_MARIADB_TEST | 132 |
| LOCAL_BOOTSTRAP_MIGRATION_FIXTURE, REFUND_MIGRATION_FIXTURE, AUTH_02_MIGRATION_FIXTURE | 3 + 2 + 1 |
| ACCOUNT_OUTBOX_DB_URL | 12 |
| AI_HISTORY_IT, P23_MONGO_TEST, ARCH_01_BSON_PHASE | 13 + 9 + 1 |
| BACKUP_SYNTHETIC_FIXTURE, P21_DEMO_REPORT | 1 + 1 |

Các ca chưa chạy gồm BienTheSanPham_MariaDb_Test (6), CuaHang_MariaDb_Test (2), CatalogDonHang_MariaDb_Test (4) và DonHangCOD_MariaDb_Test (10). Không có ca nào nêu Redis hoặc API ngoài là **lý do skip trực tiếp** trong XML. Các SQL fixture có thể có thêm dependency riêng.

Danh sách file cần review trước commit nằm trong `docs/qa/IMG-35/git-files.txt`, gồm source, templates, cấu hình, script seed, tests, tài liệu, bằng chứng và đúng 33 file publish dưới assets-raw (32 main.png và manifest). Ảnh gốc IMG-32 được giữ nguyên. Không stage, commit hoặc push.
