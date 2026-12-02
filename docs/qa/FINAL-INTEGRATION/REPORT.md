# FINAL-INTEGRATION · BeautyShop

Thư mục bàn giao là `E:\Nam 4 HK 1\WWW\cosmetics_shop`. Tất cả lần chạy dưới đây dùng mã và JAR build tại đây. AGENTS.md quy định dùng branch trong cùng thư mục. GitHub main ban đầu ở `dc9fe0f8e94e090086239d62525ea94a28cc0253`.

## Kiểm kê và hợp nhất

[Kiểm kê từng thư mục](inventory.json) ghi branch, HEAD, trạng thái, đường dẫn untracked/ignored, merge-base, kết quả git cherry, commit chưa có trên các remote ref và chênh lệch migration. Mục primary có cả trạng thái đầu vào và ảnh chụp trong quá trình tích hợp.

| Thư mục (tên cuối) | Commit đã kiểm | Kết luận |
|---|---|---|
| cosmetics_shop | f0399c8 → c1b597b | Footer, Google Maps, overlay đóng gói Docker, QA và robot. Merge ba chiều giữ cả footer và launcher. |
| cosmetics_shop-ai, cosmetics_shop-chatbox | 2081bab, 8e5ec27 | OpenAI, Ollama, RAG, vector tùy chọn, fallback catalog/FAQ, chatbox và thẻ sản phẩm đã có trên main. |
| cosmetics_shop-return, cosmetics_shop-refund, cosmetics_shop-reorder | 4c07a8b, ce04177, bf21476 | Đổi/trả, sổ hoàn tiền, đối soát và mua lại đã có trên main. |
| cosmetics_shop-staff, cosmetics_shop-shop, cosmetics_shop-adminux | 367bb14, 4e6d92b, bff52e7 | Chat hỗ trợ khách–Admin, chính sách cửa hàng, điều hướng Admin và quản lý tài khoản đã có trên main. Hệ thống phân quyền dùng Customer và Admin. |
| cosmetics_shop-robot | e2bbc17 | SVG, animation, POST /chat, guard gửi trùng, dialog, bàn phím, reduced motion, ảnh và video được đưa vào thư mục chính. |
| cosmetics_shop-voucher-scope | 5382afc | Phạm vi voucher và tính tiền đã có. Tích hợp phần xem trước và xác nhận phạm vi của Admin. |
| cosmetics_shop-final-base | 7e0c7db | Tích hợp bằng chứng preflight. |
| cosmetics_shop-integration, cosmetics_shop-sync-qa-20261202 | dc9fe0f | Cùng commit với main ban đầu; worktree QA có thêm bằng chứng local. |
| logs/sync-integration, cosmetics_shop-ui02 | fd31e85, 63f5888 | Có trong lịch sử main; đăng ký ui02 đã mất thư mục. |
| cosmetics_shop-main-clean, cosmetics_shop-main-latest | 5123bf1, e46ae7f | Hai clone độc lập. Cả hai HEAD là tổ tiên của main; clone main-clean có file env local. |
| .v17-checkout | 6ea7b07 | Clone cũ bên trong dự án chính. Có bằng chứng untracked. |
| D:\beautyshop-footer-build-qa | bản sao QA | Đối chiếu nội dung src, assets-raw, pom. Những file khác bản tích hợp đều khớp nhánh footer f0399c8. Có bộ driver và dữ liệu build riêng. |

Git đã fetch origin, so sánh graph toàn bộ refs, ancestry và patch. `origin/anh` có merge commit cũ không có patch độc lập. Commit OTP cũ `d769eaf` được đối chiếu với OTP `734d094`, Google/GitHub OAuth `a7b5e51` và các bản hardening trên main. Mã nghiệp vụ, CRUD SKU, ảnh catalog, tồn, COD, MoMo mock, lịch sử đơn, lịch sử tư vấn và bảo mật đã có trong baseline. Có script seed demo; chưa tìm thấy task hoàn thiện mang đúng mã DEMO-01.

Các merge local là `c1b597b` (robot + footer), `8132406` (bằng chứng baseline), `b9c1e40` (voucher). Hai xung đột ở roadmap và admin.css đều là phần bổ sung độc lập. Giữ cả tiến độ refund, robot, voucher và cả hai nhóm CSS cho thao tác trả hàng và voucher. Bộ test lịch sử Mongo cũ chỉ chấp nhận V1–V21; cập nhật kỳ vọng thêm V23 của chat nhân viên. V22 vector có bảng lịch sử riêng. Tree Git của thư mục db ở baseline và bản tích hợp cùng mã `020bd3abbc44c6d9c0ad9bedea7ae1787bcb8f96`.

## Kết quả chạy

| Kiểm tra | Trạng thái | Bằng chứng |
|---|---|---|
| Git diff --check, Maven clean test, package Java 21 | PASS | 514 ca, 303 đạt, 211 bỏ qua. [Test](test.txt), [package](package.txt). |
| MariaDB 12.2.2 cô lập | PASS | 208 ca, 168 đạt, 40 bỏ qua do cờ fixture riêng. Gồm COD, khóa tồn, phạm vi voucher, hoàn tiền, kiểm định, MoMo, auth, catalog/ảnh. [Suite DB](db.txt). |
| Flyway khởi tạo và nâng cấp schema cũ | PASS | 22/22. Schema thử riêng, gồm trạng thái lỗi và drift; vector V22 có fixture kiểm tra riêng. [Upgrade](upgrade.txt), [vector](vector.txt). |
| MongoDB standalone và lịch sử chat | PASS | 13/13, gồm quyền chủ sở hữu, lưu/đọc, xóa, khôi phục, mất kết nối và WebKit. [History](history.txt). |
| Trang chủ, catalog, ảnh và link sản phẩm, robot, contact, responsive | PASS | Chrome; năm chiều rộng 320–1440 px, focus, phím, submit trùng, lỗi thật, thiếu key và giảm chuyển động. [Robot](robot.json), [video](../../ui/screenshots/FINAL-INTEGRATION/robot-demo.webm). |
| SKU, giỏ, checkout, voucher, lịch sử đơn, mua lại, MoMo mock | PASS | Chrome thực hiện thanh toán mock, mua lại, đặt COD với voucher và cập nhật tồn SKU qua Admin. [Luồng mua hàng](commerce.json). |
| Đổi trả, hoàn tiền, dashboard, quản lý tài khoản | PASS trong phạm vi mô phỏng | Chrome duyệt, chuyển các trạng thái đổi hàng đến hoàn tất; tạo yêu cầu hoàn cho giao dịch fixture đủ điều kiện. Chứng từ thực chi ngoài hệ thống chưa xác minh. Chức năng quản lý người dùng và chat hỗ trợ dùng quyền Admin; chưa thấy module nhân sự/role STAFF riêng. |
| Đăng ký OTP, Mailpit và đăng nhập | PASS | Nhập form trên Chrome, lấy OTP của người dùng fixture từ Mailpit và đăng nhập. Luồng HTTP bổ sung kiểm tra reset, thu hồi phiên và chống dùng lại. [Chrome](commerce.json), [HTTP và Chrome](full-browser.json). |
| Chat nhân viên, widget và cửa hàng | PASS | Hai phiên khách/Admin kiểm tra STOMP, ownership, reconnect và dữ liệu lưu. Footer kiểm đường dẫn Google Maps với cấu hình fixture, các trang chính sách và hai nút ở góc đối diện. [Tích hợp](full-browser.json), [Maps](maps.json). |
| Docker Compose | PASS cấu hình, BLOCKED runtime | `docker compose config --quiet` đạt. Bốn service mặc định là MariaDB, Redis, MongoDB, Mailpit. `docker compose ps` trả HTTP 500 từ Docker Desktop cả với API mặc định lẫn v1.45. Overlay app có sẵn là tùy chọn. Không thao tác volume. |
| Model bên ngoài, OAuth nhà cung cấp, thanh toán/hoàn tiền thật | SKIPPED | Thiếu API key OpenAI được xác nhận cho lần chạy. Đã dùng luồng catalog/FAQ, mock và test callback. Không phát sinh thanh toán thật. |
| Database demo đang dùng | BLOCKED | Truy vấn SELECT chỉ đọc xác nhận V17 success=0. Database này cần phục hồi có đối chiếu trước buổi demo. Kết quả fixture không chứng nhận database này sẵn sàng. |

Lần thử đầu với thư mục target cũ gặp bytecode khác phiên bản. Đã lưu nguyên target cũ ở `logs/final-integration-target-backup`, sau đó chạy build sạch. Bộ fixture lần này ở `logs/final-integration-fixtures`. Suite history chạy với schema MariaDB riêng và WebKit đúng phiên bản. Bộ QA voucher cũ còn nhắm tới ô nhập mã đã chuyển sang tự sinh; kiểm tra Chrome ở trên dùng giao diện hiện hành. Redis và Mailpit của lần nghiệm thu chạy trên loopback, độc lập với các volume Docker hiện có.

## Bảo toàn và chạy dự án

Ref phục hồi trước khi tích hợp nằm dưới `backup/final-20261202/{footer-robot,voucher,base}`. Giữ 15 stash, dữ liệu upload, cấu hình môi trường cá nhân và dữ liệu QA riêng ngoài commit. Đã kiểm phạm vi file và quét các Git blob mới để tìm khóa riêng, token nhà cung cấp và URI có credential.

Với database demo riêng đã xác minh Flyway và bốn dịch vụ đang sẵn sàng, mở PowerShell tại thư mục chính, cấu hình biến môi trường theo README rồi chạy:

```powershell
mvn -B -DskipTests package
java -jar target/beautyshop-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

Ứng dụng mặc định ở http://localhost:8080. Trên database mới, dùng quy trình seed có sẵn của repo theo README và kiểm tra đúng DB đích trước khi chạy. Với hạ tầng Compose đã cấu hình, dùng `docker compose up -d --wait`. Đừng trỏ lần khởi động demo vào schema đang lỗi V17.

## GitHub và biên bản sau đồng bộ

PR [#32](https://github.com/tuanank5/cosmetics_shop/pull/32) đã merge nhánh `integrate/final-demo-20261202` sau khi cả hai check đạt. [CI push](https://github.com/tuanank5/cosmetics_shop/actions/runs/46836113232), [CI pull request](https://github.com/tuanank5/cosmetics_shop/actions/runs/46836183873) và [CI trên main sau merge](https://github.com/tuanank5/cosmetics_shop/actions/runs/46836559945) đều thành công.

SHA bàn giao mã ứng dụng là `e4e9709031f2b3b4cba1daffd66c5243dba049db`. Sau khi fast-forward, HEAD, origin/main và GitHub main cùng SHA này. Bản cập nhật biên bản sau đó chỉ chứa tài liệu QA. Xem [chi tiết đóng đợt](closeout.json).

Đã gỡ 14 worktree bằng Git, lưu nguyên hai clone main-clean và main-latest làm bản khôi phục và prune đăng ký ui02 đã mất thư mục. Git chỉ còn một worktree. Thư mục WWW chỉ còn một thư mục cosmetics_shop. Các branch và 15 stash vẫn có thể tra cứu.

- Dữ liệu ignored và untracked của các worktree trên ổ E, cùng hai clone, được chuyển trên cùng volume tới `logs/final-worktree-archive/`. Đối chiếu NTFS file ID trước và sau từng lần chuyển. Các thư mục nguồn được kiểm tra HEAD, ancestry, thay đổi tracked và tiến trình trước khi gỡ.
- Dữ liệu local của ba worktree trên ổ D nằm tại `D:\BeautyShopBackups\final-integration-20261202\`. [Danh sách đường dẫn theo từng thư mục](closeout.json).
- Giữ clone cũ `.v17-checkout/` bên trong thư mục chính vì có bằng chứng QA untracked của người dùng. Giữ bản sao thường `D:\beautyshop-footer-build-qa` vì chứa bộ driver và dữ liệu build ngoài Git. Mã nguồn trong bản sao đã được so với bản tích hợp. Các thư mục này không có chức năng đã hoàn thành còn thiếu trên main.
- Các tệp untracked ban đầu trong thư mục chính, ảnh upload, file env và dữ liệu demo tiếp tục nằm ngoài commit. Khi cần xem SHA hiện hành sau bản cập nhật biên bản, đối chiếu `git rev-parse HEAD origin/main` với `git ls-remote origin refs/heads/main`.
