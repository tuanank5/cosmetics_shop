# Ảnh sản phẩm AI theo SKU (IMG-33)

Ảnh PNG/JPEG do Admin tải từ form sản phẩm cha hoặc SKU nằm trong cùng kho `app.uploads.sku-dir` (mặc định `uploads/sku`) và dùng tuyến đọc `/uploads/sku/`. Thư mục này thuộc cây uploads được sao lưu. Ảnh demo được phục vụ từ cây riêng bên dưới. [Ảnh đại diện sản phẩm](../reviews/PRODUCT-IMAGE-01-anh-dai-dien.md)

Website chỉ công khai endpoint cố định `/product-images/{SKU}/main.png`; endpoint kiểm tra SKU và đường dẫn thực sau resolve, không phục vụ manifest hoặc liệt kê thư mục.

## Cấu hình thư mục

Mặc định ứng dụng đọc `./assets-raw/products` tương đối với working directory. Khi deploy, đặt `BEAUTYSHOP_PRODUCT_IMAGES_DIR` thành đường dẫn tuyệt đối của thư mục được mount/copy từ repository. Ví dụ container:

```text
BEAUTYSHOP_PRODUCT_IMAGES_DIR=/opt/beautyshop/assets-raw/products
```

Mount `assets-raw/products` read-only tại đường dẫn đó. Repo hiện không có Dockerfile hoặc dịch vụ web trong Compose; khi đóng gói ứng dụng cần đưa thư mục SKU đã được Git theo dõi vào image hoặc mount volume. Không mount toàn bộ `assets-raw` ở một public static server.

## Gán URL cho demo catalog

`scripts/internal/seed-demo-catalog.ps1` đọc manifest, chỉ nhận trạng thái `AI_ILLUSTRATION` và URL đúng mẫu, xác nhận file tồn tại rồi lưu URL SKU vào `bien_the_san_pham.url_hinh_anh`. Chạy lại script seed demo trên database demo để cập nhật URL ảnh hiện có; không chạy trên database production. Giá, SKU và tồn kho không được thay đổi khi cập nhật URL của SKU đã tồn tại.

Nhãn “Ảnh minh họa” lấy từ trạng thái AI_ILLUSTRATION trong manifest. Ứng dụng đọc manifest lúc khởi động, nên cần restart khi đổi metadata. Trang đơn đọc URL hiện tại qua ID biến thể của dòng đơn. SKU và giá khi đặt được lưu riêng trong dòng đơn.

## Sau khi clone hoặc pull bản có IMG-36

Chạy PowerShell từ gốc repository. Cần JDK 21, Maven 3.9+, MariaDB client trên PATH và Docker Compose nếu dùng dịch vụ local của dự án. Kiểm tra bằng `mvn -v` và `Get-Command mariadb`. Với checkout mới, tạo cấu hình riêng:

```powershell
if (!(Test-Path .env)) { Copy-Item .env.example .env }
```

Trong .env đặt DB_NAME=beautyshop_demo, DB_PORT=3307, DB_USER=beautyshop và DB_URL=jdbc:mariadb://127.0.0.1:3307/beautyshop_demo. Tự đặt DB_PASSWORD. Biến môi trường có sẵn trong terminal được ưu tiên, nên kiểm tra DB_URL và DB_NAME trước khi chạy. Với volume Compose mới, MariaDB tạo schema và cấp quyền từ các giá trị này ngay lần khởi tạo đầu tiên. Với instance đang có dữ liệu, chuẩn bị schema demo riêng và cấp quyền theo [hướng dẫn MariaDB](01-local-db-and-flyway.md).

```powershell
docker compose up -d --wait
.\scripts\p00.ps1 -Task migrate
if ($LASTEXITCODE) { throw 'Migration failed' }
.\scripts\seed-demo.ps1
.\scripts\p00.ps1 -Task run
```

Mở http://localhost:8080/products và http://localhost:8080/products/demo-r026, chọn 16 oz rồi 4 oz và thêm vào giỏ. Với demo đã có dữ liệu, chế độ -ImagesOnly và hướng dẫn backup/rollback ở [báo cáo IMG-35](../reviews/IMG-35-demo.md).

## Container ứng dụng

Compose hiện chạy các dịch vụ phụ trợ, Java mặc định chạy trên host. Nếu triển khai JAR bằng image ứng dụng riêng, thêm cấu hình sau vào **service chạy Java** của Compose, với file Compose đặt ở gốc checkout:

```yaml
environment:
  BEAUTYSHOP_PRODUCT_IMAGES_DIR: /opt/beautyshop/products
volumes:
  - ./assets-raw/products:/opt/beautyshop/products:ro
```

Cấu hình DB_URL theo hostname của MariaDB mà container truy cập được. Giữ cả manifest.json và các thư mục SKU trong volume. Thư mục này phải tồn tại, user chạy Java phải có quyền đọc.
