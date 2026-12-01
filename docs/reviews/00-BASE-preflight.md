# 00-BASE · Bàn giao baseline BeautyShop

Ngày 02/12/2026. Worktree mới tại `E:\Nam 4 HK 1\WWW\cosmetics_shop-final-base`, nhánh `feature/beautyshop-final-base`. Fetch trong worktree sạch và ls-remote cùng xác nhận main tại `074c0406b56561ba3ca8c78b82abb378172397dc`. Checkout gốc trước/sau ở main cùng SHA, status đầu có `?? .v17-checkout/`; snapshot cuối còn ghi nhận thêm `?? docs/prompts/NangCap/`. Cả hai đều ở ngoài commit baseline. Các worktree sync-integration, ui02 (Git đánh dấu prunable) và voucher-scope được giữ tại chỗ. Commit voucher-scope 5382afc thuộc nhánh riêng.

## Môi trường và kiểm chứng

Maven 3.9.11 mặc định dùng Java 17. Đã chọn Temurin 21.0.13 bằng JAVA_HOME của tiến trình build. Trước startup, 8080 có java, 27017 có mongod, 3306 có mysqld; MariaDB Docker 11.4 dùng 3307. Redis 7 healthy trên 6379. Mailpit 1.27 đã bind SMTP 1025 và UI 8025. Với bài kiểm tra này, MariaDB 11.4, Mongo 7.0 và Redis 7 chạy bằng ba container QA riêng trên cổng loopback động. Không thử phát thư. Compose khai báo đủ bốn dịch vụ.

Đã đọc cấu hình chung, dev/prod, tên biến trong .env.example và scripts/p00.ps1. Profile mặc định dev; dev/prod dùng Flyway và JPA validate, baseline-on-migrate=false. p00 có test/package/run/migrate/demo và có thể lấy DB URL local. Khi chạy fixture, truyền URL, mật khẩu ngẫu nhiên và profile riêng trong môi trường tiến trình. Cờ AI_ENABLED, ACCOUNT_MAIL_ENABLED, APP_PROMO_EMAIL_ENABLED mặc định tắt.

- `mvn -B test`: 503 trường hợp, 300 đạt, 203 skipped, 0 failure/error. Số skip theo suite trong [test.txt](../qa/00-BASE/test.txt). Những suite cần DB, Mongo, migration, browser hoặc fixture riêng chỉ chạy khi có điều kiện tương ứng.
- `mvn -B -DskipTests package`: BUILD SUCCESS. [Package](../qa/00-BASE/package.txt).
- MariaDB riêng, profile dev,qa và P01_MARIADB_TEST=true. Checkout COD 12, voucher 7, thống kê 2; 21/21 đạt, 0 skip. Đây là lượt riêng. [Integration](../qa/00-BASE/mariadb.txt).
- JAR khởi động trên schema trống base00_smoke và cổng loopback tự cấp. GET /, /products, /login trả 200; /admin trả 302 cho guest. [HTTP](../qa/00-BASE/http.txt). Chưa nghiệm thu hình ảnh trình duyệt, responsive, zoom hoặc luồng OAuth/thanh toán thật ở phase nền tảng.

## Ma trận triển khai

| Phase | Trạng thái | Căn cứ hiện tại và phần cần nghiệm thu |
|---|---|---|
| 00 | ALREADY_IMPLEMENTED | Worktree sạch, build, smoke và fixture riêng đã chạy. |
| 01 RETURN | PARTIAL | KiemDinhDoiTra_Service, DoiTra_Repository và V11 đã có kiểm định. Kiểm lại đổi một phần, điều chỉnh kho thủ công có audit, yêu cầu bổ sung và quyền đọc ảnh/video. Nơi lưu video dài hạn cần owner chốt. |
| 02 REFUND | PARTIAL | HoanTien_Service và V12 đã có so_hoan_tien. ThongKe_Repository lọc PAID theo tổng đơn; kiểm doanh thu khi PENDING, hoàn thành công và callback lặp, tránh đếm hai lần. |
| 03 REORDER | PARTIAL | POST /orders/{id}/reorder đã có tại DonHang_Controller. Tái dùng giỏ và giá hiện hành; cần test đổi giá trước checkout, SKU ngừng bán, ownership và snapshot cũ. |
| 04 AI | PARTIAL / BLOCKED_EXTERNAL | TuVan_Service dựng SimpleVectorStore trong RAM, OllamaRag_Config cấu hình Ollama. Cần provider, lưu vector bền và fallback chạy được trên MariaDB 11.4. Kiểm model, quyền tài khoản và chi phí trước thử API thật. |
| 05 AI CHATBOX | PARTIAL | Có chat/index.html, history và chat.js. Cần đối chiếu widget, ảnh/giá/link từ catalog và ba tiêu chí xếp hạng bằng fixture. |
| 06 SHOP | PARTIAL / BLOCKED_EXTERNAL | Footer có Zalo/FB/IG có điều kiện, SHOP_PREVIEW_ENABLED mặc định false. Cần kiểm hotline, widget và layout. Owner duyệt chính sách, URL mạng xã hội, email, địa chỉ trước công khai. |
| 07 STAFF CHAT | MISSING | Có chat AI và trang Admin tư vấn. Chưa tìm thấy kênh realtime Customer–Admin hỗ trợ đổi hàng trong source main. Cần hợp đồng hội thoại, ownership, lưu lịch sử và test hai phiên. |
| 08 ADMIN UX | PARTIAL / BLOCKED_EXTERNAL | Có DanhTinhOAuth_Service, xử lý mật khẩu và AdminSaoLuu_Controller; admin-nav.html còn link backups. Chỉ ẩn mục menu. OAuth tài khoản thật cần chủ tài khoản thao tác. |
| 09 INTEGRATION | MISSING | Báo cáo SYNC-MAIN là bằng chứng lịch sử. Chưa có kết quả tích hợp cho các nhánh 01–08 của bộ này. |

## Hợp đồng cho các phase sau

Dùng baseline này cho các nhánh độc lập 01, 03, 04, 06 và 08. Tách 02 từ SHA 01 đã kiểm; 05 từ SHA 04; chuẩn bị 07 trên nhánh tích hợp riêng chứa đúng SHA 01 và 06. Phase 09 ghép tip đã nghiệm thu theo thứ tự phụ thuộc, đối chiếu SHA trước/sau và kiểm tra diff so với main mới fetch. Mỗi phase ghi baseline, tip, migration, test chạy/bỏ qua, smoke, UI và gate ngoài. Việc push hoặc merge main cần yêu cầu riêng.

Flyway hiện có 20 migration. V18 cấp mã voucher, V19 ảnh đại diện, V20 mã SKU đã có. Giữ checksum V1–V20. Trước khi viết migration, đối chiếu danh sách trên tất cả nhánh phụ thuộc và thống nhất số kế tiếp; mỗi version có đúng một chủ sở hữu. Chạy fresh install và upgrade từ schema QA V20, kiểm collation và khóa ngoại. Khi gặp collision đã được áp dụng, dừng tích hợp để xử lý lịch sử thay vì sửa migration đã triển khai.

Giữ session, ownership, CSRF, audit, idempotency và transaction; không dùng dữ liệu demo để thử. Test giao dịch gồm trả một phần/toàn bộ, số tiền thực hoàn, tồn theo SKU và giữ nguyên snapshot. Giao diện từng phase cần kiểm bàn phím, focus, zoom 200%, dải 320–1920 px, empty/loading/error. External gate ghi riêng; hiện chưa xác minh key OpenAI, OAuth thật, policy đã duyệt, lưu video dài hạn hoặc dịch vụ trả phí.
