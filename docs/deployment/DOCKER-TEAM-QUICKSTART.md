# Chạy BeautyShop bằng Docker

## Khởi động trên máy mới

Cài Git và Docker Desktop với Linux containers. Mở Docker Desktop và kiểm tra `docker version` có phần Server, `docker compose version` trả phiên bản. Java 21, Maven và các database client được cung cấp trong container.

```powershell
git clone https://github.com/tuanank5/cosmetics_shop.git
cd cosmetics_shop
Copy-Item .env.team.example .env.team
```

Khi PR #35 còn mở, dùng `git clone --branch feat/docker-team-stack https://github.com/tuanank5/cosmetics_shop.git` ở bước clone. Trên macOS/Linux dùng `cp .env.team.example .env.team`. Điền `TEAM_DB_PASSWORD` trong `.env.team` bằng mật khẩu ngẫu nhiên riêng, chẳng hạn chuỗi hex 32 ký tự trở lên từ trình quản lý mật khẩu. Giữ tài khoản mặc định `beautyshop_team_app` và schema `beautyshop_demo_team` để dùng seed. Git bỏ qua `.env.team`. Docker Compose ưu tiên các biến `TEAM_*` đã export trong shell.

Trên Windows có thể tạo file và sinh mật khẩu trong một bước, ngay sau khi `cd cosmetics_shop`.

```powershell
if (!(Test-Path .env.team)) {
    $pw = [guid]::NewGuid().ToString('N') + [guid]::NewGuid().ToString('N')
    (Get-Content -Raw .env.team.example).Replace('TEAM_DB_PASSWORD=', "TEAM_DB_PASSWORD=$pw") | Set-Content -Encoding ascii .env.team
}
```

```powershell
docker compose --env-file .env.team -f compose.team.yml up -d --build --wait --wait-timeout 300
```

Mở [BeautyShop](http://localhost:8081) và [Mailpit](http://localhost:8025). MariaDB, MongoDB, Redis và SMTP truy cập qua mạng của project `beautyshop_team`. Chỉ hai cổng web bind vào loopback. Các volume của project tách riêng khỏi dữ liệu MariaDB/MongoDB cài trực tiếp và Compose chạy Java trên host.

Nếu cổng đang dùng, đổi `TEAM_APP_PORT` hoặc `TEAM_MAILPIT_PORT` trong `.env.team` rồi chạy lại lệnh khởi động và dùng các URL mới. Docker lấy URL đăng nhập và origin của chat hỗ trợ từ cổng web đã chọn.

## Đăng nhập Google và GitHub

Khai báo cặp `GOOGLE_CLIENT_ID` và `GOOGLE_CLIENT_SECRET` hoặc `GITHUB_CLIENT_ID` và `GITHUB_CLIENT_SECRET` trong `.env.team`. Trang đăng nhập hiện nút tương ứng khi cấu hình đủ cặp của nhà cung cấp. Đăng ký callback theo cổng web đang dùng. Với cổng mặc định, URL là `http://localhost:8081/login/oauth2/code/google` và `http://localhost:8081/login/oauth2/code/github`.

Sau khi lưu `.env.team`, tạo lại container web để áp dụng cấu hình mới.

```powershell
docker compose --env-file .env.team -f compose.team.yml up -d --no-deps --wait app
```

## Dữ liệu và tài khoản demo

Chọn một chế độ seed sau khi stack healthy. Nếu lần đầu chọn `catalog`, có thể chọn `full` sau. Seed dùng mã và dữ liệu nguồn của repo.

```powershell
# Catalog, 31 sản phẩm, 32 SKU, ảnh, danh mục, thương hiệu và voucher
docker compose --env-file .env.team -f compose.team.yml run --build --rm demo catalog

# Catalog và khoảng 120 đơn, khách hàng và lượt yêu thích mô phỏng
docker compose --env-file .env.team -f compose.team.yml run --build --rm demo full
```

Mở `/products/demo-r026` để xem sản phẩm có hai SKU. Voucher `DEMO10` giảm 10%, tối đa 50.000 ₫, cho đơn từ 200.000 ₫, trong 30 ngày kể từ lần nạp đầu. Seed lại giữ giá, tồn và lượt dùng hiện có. `full` bỏ qua tạo đơn khi đã thấy đơn demo. Nên nạp `full` trước khi nhóm bắt đầu thao tác checkout trên cùng stack.

Đăng ký tại `/register` với email thử thuộc `example.test`, lấy OTP trong Mailpit và đăng nhập tại `/login`. SMTP của stack dùng Mailpit. Chatbox dùng FAQ/catalog tích hợp khi chạy cấu hình mặc định. Để thử liên kết bản đồ có thể khai báo `TEAM_CONTACT_ADDRESS` và `TEAM_GOOGLE_MAPS_URL` trong `.env.team`.

Để cấp Admin, đăng ký và xác minh OTP cho một tài khoản riêng. Đăng nhập thử với quyền Customer và đăng xuất. Mở SQL shell ngay trong MariaDB container bằng tài khoản ứng dụng.

```powershell
docker compose --env-file .env.team -f compose.team.yml exec mariadb sh
```

```sh
MYSQL_PWD="$MARIADB_PASSWORD" mariadb --no-defaults -h mariadb -u "$MARIADB_USER" "$MARIADB_DATABASE"
```

Chạy [giao dịch cấp quyền Admin](03-cap-quyen-admin.md) trong SQL shell. Sau khi commit đúng một hàng, đăng nhập lại và mở `/admin/dashboard`.

## Vận hành và cập nhật

```powershell
docker compose --env-file .env.team -f compose.team.yml ps
docker compose --env-file .env.team -f compose.team.yml logs --tail 120 app
docker compose --env-file .env.team -f compose.team.yml restart app
docker compose --env-file .env.team -f compose.team.yml stop
docker compose --env-file .env.team -f compose.team.yml up -d --wait --wait-timeout 300
git pull --ff-only
docker compose --env-file .env.team -f compose.team.yml up -d --build --wait --wait-timeout 300
```

`ps` cần hiển thị cả năm service ở trạng thái `healthy`. Để kiểm Flyway, chạy `SELECT version, success FROM flyway_schema_history ORDER BY installed_rank;` trong SQL shell. Bản này có 24 migration lõi thành công tới V26. Log app cho biết preflight, Flyway và thời điểm khởi tạo JPA. Image MariaDB có thể ghi mật khẩu root ngẫu nhiên vào log lúc init, nên chỉ chia sẻ phần đã lọc.

Script collation chạy khi MariaDB khởi tạo volume trống. Với volume cũ, đổi tên schema, user hoặc mật khẩu trong file cấu hình không cấp lại tài khoản hiện có. Với `BEAUTYSHOP_DB_COLLATION_MISMATCH`, `BEAUTYSHOP_DB_V17_FAILED`, `BEAUTYSHOP_DB_V17_SCHEMA_DRIFT` hoặc lỗi checksum, giữ volume để sao lưu và đối chiếu. Flyway tự dừng khi điều kiện không đạt. Xem [runbook collation và Flyway](01-local-db-and-flyway.md) để kiểm tra bản sao; lịch sử migration giữ nguyên.

## Sao lưu và diễn tập phục hồi

Ví dụ PowerShell từ gốc repo dùng bản sao vật lý của năm named volumes. Dừng stack để dữ liệu nhất quán. Dùng thư mục riêng cho mỗi lần sao lưu. Bảo vệ archive và giữ riêng cấu hình `.env.team` gốc để phục hồi đúng tài khoản MariaDB. Ghi lại phiên bản image khi sao lưu và dùng cùng phiên bản khi phục hồi.

```powershell
$volumes = 'mariadb_data','mongodb_data','redis_data','mailpit_data','uploads'
$backup = (New-Item -ItemType Directory "runtime-private/team-backup-$(Get-Date -Format yyyyMMdd-HHmmss)").FullName
docker compose --env-file .env.team -f compose.team.yml stop
if ($LASTEXITCODE) { throw 'Cannot stop the stack' }
foreach ($volume in $volumes) {
    $name = "beautyshop_team_$volume"
    docker volume inspect $name --format '{{.Name}}'
    if ($LASTEXITCODE) { throw "Missing volume $name" }
    docker run --rm --user 0 --mount "type=volume,src=$name,dst=/data,readonly" --mount "type=bind,src=$backup,dst=/backup" --entrypoint tar redis:7-alpine -czf "/backup/$volume.tgz" -C /data .
    if ($LASTEXITCODE) { throw "Backup failed for $volume" }
}
docker compose --env-file .env.team -f compose.team.yml up -d --wait --wait-timeout 300
```

Khôi phục vào project mới với cổng trống. Dùng `$backup` và `$volumes` của khối trên, hoặc đặt lại đường dẫn tuyệt đối tới thư mục đã sao lưu. Kiểm tra image, tài khoản và mật khẩu tương ứng với backup. Chạy từ shell đã dùng khi sao lưu hoặc đặt lại danh sách năm volume.

```powershell
$restore = "beautyshop_team_restore_$(Get-Date -Format yyyyMMddHHmmss)"
if (docker volume ls -q --filter "name=^${restore}_") { throw 'Restore volumes already exist' }
foreach ($volume in $volumes) {
    if (!(Test-Path "$backup/$volume.tgz" -PathType Leaf)) { throw "Missing archive for $volume" }
}
foreach ($volume in $volumes) {
    $name = "${restore}_$volume"
    docker volume create --label "com.docker.compose.project=$restore" --label "com.docker.compose.volume=$volume" $name
    if ($LASTEXITCODE) { throw "Cannot create $name" }
    docker run --rm --user 0 --mount "type=volume,src=$name,dst=/data" --mount "type=bind,src=$backup,dst=/backup,readonly" --entrypoint tar redis:7-alpine -xzpf "/backup/$volume.tgz" -C /data
    if ($LASTEXITCODE) { throw "Restore failed for $volume" }
}
$env:TEAM_APP_PORT = '18081'
$env:TEAM_MAILPIT_PORT = '18025'
try {
    docker compose --env-file .env.team -p $restore -f compose.team.yml up -d --wait --wait-timeout 300
} finally {
    Remove-Item Env:TEAM_APP_PORT,Env:TEAM_MAILPIT_PORT
}
```

So sánh Flyway, số lượng catalog và đơn, review MongoDB, ảnh đã upload và hộp thư giữa bản gốc và bản khôi phục. Khi quản lý bản khôi phục, luôn dùng đúng `-p $restore` và hai cổng của bản đó.
