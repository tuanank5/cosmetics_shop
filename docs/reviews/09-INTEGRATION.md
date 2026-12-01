# 09-INTEGRATION — BeautyShop

Nhánh `integrate/beautyshop-final` xuất phát từ `origin/main` tại `074c0406b56561ba3ca8c78b82abb378172397dc`. SHA bàn giao xem bằng `git log -1 -- docs/reviews/09-INTEGRATION.md`.

- 01 RETURN `4c07a8bb7b1b85a49868fe8979d8110fcefc0298`
- 02 REFUND `ce041775b668be31b1d8741d459785c4548d848f`
- 03 REORDER `bf21476b9a217f6d83a24158743b32cfdf3e2cec`
- 04 AI `2081bab8aef712380a1e273a3449a9c53cf11ef3`
- 05 AI CHATBOX `8e5ec27eb2b2c5e1e231b29de42fb56b9be2780c`
- 06 SHOP `4e6d92bf89f25dddc3292bc34b17455d3dcd88c2`
- 07 STAFF CHAT `367bb14113953dfec8a060aa8457535bfd9c766e`
- 08 ADMIN UX `bff52e78931b39330cdd408542626c7094e6f45e`

Giải quyết xung đột đồng thời ở tài liệu, header/footer, POM và menu Admin. Giữ hai launcher ở hai góc trên trang danh sách, dùng dialog để chỉ mở một panel. Ở checkout và chi tiết sản phẩm, launcher AI nằm trong luồng trang. Admin vào Hỗ trợ khách hàng từ menu, và vào Sao lưu dữ liệu bằng URL trực tiếp.

Regression phát hiện cấu hình tải file của RETURN làm mất mã HTTP 413 cho ảnh SKU quá 2 MB nếu form còn lỗi khác. Kiểm tra giới hạn SKU trước khi xử lý lỗi form để dùng lại trang 413 của SKU. Giới hạn video bằng chứng và hợp đồng lỗi form của ảnh đại diện giữ theo các luồng của chúng. Cập nhật ghi mốc đọc chat theo READ COMMITTED và upsert giá trị sau khi xác minh tin thuộc phòng, xử lý lỗi đồng thời ghi nhận trong smoke.

## Dữ liệu và cấu hình

- V1–V20 khớp byte với origin/main. V21 bổ sung loại hồ sơ, chứng cứ và nhật ký đổi trả. V23 tạo ba bảng hỗ trợ có khóa ngoại tới hồ sơ và người dùng. Flyway mặc định áp dụng 22 migration từ V1 tới V23. V22 chỉ có trong lịch sử riêng của kho vector khi opt-in trên MariaDB có hỗ trợ. JPA validate chạy trên fixture.
- Fixture dùng tên schema riêng trên loopback. Dùng collation mặc định của utf8mb4 để cột khóa ngoại V14 và V17 đồng nhất. Lần thử đặt collation khác bị từ chối ở V17. Giữ nguyên migration hiện có và dựng lại schema QA với collation phù hợp.
- Lưu cấu hình OpenAI, OAuth và SMTP trong secret store hoặc môi trường của ứng dụng. Kết quả cục bộ dùng tài khoản fixture. Duyệt nội dung chính sách trước khi bật `SHOP_POLICIES_APPROVED`. Đặt đúng `SUPPORT_ALLOWED_ORIGINS` cho địa chỉ website. Để cờ MoMo live và đối soát thực chi theo cấu hình triển khai đã duyệt.
- Trước nâng cấp thực, sao lưu SQL cùng lịch sử Flyway, ghi phiên bản ứng dụng, snapshot ảnh chứng cứ và MongoDB theo đúng namespace. Diễn tập khôi phục trên bản sao riêng và kiểm đếm đơn, ledger, tồn và liên kết chứng cứ. Nếu cần quay về trước thay đổi schema, khôi phục vào namespace riêng, đối chiếu giao dịch phát sinh sau mốc backup rồi mới chuyển lưu lượng theo runbook.

## Bằng chứng

- `docs/qa/09-INTEGRATION/` chứa kết quả Maven và script tạo fixture MariaDB, MongoDB, Redis, SMTP loopback. `docs/ui/screenshots/09-INTEGRATION/` chứa ảnh chụp Chrome.
- Demo theo các báo cáo 01–08 trong `docs/reviews/`. Luồng đổi hàng mở từ hồ sơ đổi trả. Admin tìm phòng theo mã hồ sơ. FAQ và thẻ catalog cùng dùng `/chat` khi AI tắt.

## Smoke HTTP và giao diện

Chrome và fixture MariaDB 12.2.2 xác nhận GET bốn trang chính sách, checkout render mã báo giá, thẻ AI fallback dùng SKU và giá SQL, hai nút nổi vừa ở 320/360/390/768/1024/1280/1440/1920 px, dialog mở lần lượt. Admin mở direct backup và các bảng quản trị. Hai phiên độc lập gửi tin hỗ trợ và đồng bộ sau reconnect. RequestId lặp đồng thời nhận cùng ID. Khách khác bị từ chối xem và subscribe.

Mailpit và Redis riêng nhận OTP đăng ký và thư reset do Admin yêu cầu. HTTP xác nhận tạo tài khoản, đăng nhập, đổi mật khẩu, thu hồi phiên cũ và không dùng lại được link. Bài kiểm tra lưu kết quả boolean, không lưu mã OTP, link reset, session hoặc mật khẩu. Vector trên cùng fixture xác nhận V22 và kết quả cosine cho FIXTURE-A.

## Gate còn mở

OpenAI, Google OAuth và MoMo Sandbox thật ở trạng thái EXTERNAL_REQUIRED. Nội dung chính sách chính thức cần owner duyệt trước khi bật cờ. Chưa kiểm thử trình đọc màn hình, zoom 200%, gián đoạn MariaDB khi gửi chat hoặc tải production. Smoke native dùng dữ liệu vector tổng hợp. Chất lượng truy hồi của embedding thật còn mở.

## Kết quả cuối

- `mvn -B clean test` PASS 302, FAIL 0, ERROR 0, SKIPPED 209. `mvn -B -DskipTests package` PASS.
- MariaDB 11.4, MongoDB 7, Redis và Mailpit fixture. Suite tích hợp PASS 180, FAIL 0, ERROR 0, SKIPPED 41. Bao gồm COD, MoMo mock, upload SKU 413, voucher, ảnh/auto SKU, giá mua lại, đổi và trả, đối soát 999.000 ₫, số liệu theo múi giờ Việt Nam, OAuth callback fixture và đối chiếu review SQL/Mongo. Các bài có cờ khác giữ trạng thái SKIPPED theo log.
- Clean và nâng cấp schema theo suite Flyway PASS 22, FAIL 0, ERROR 0, SKIPPED 0. Fixture V10 dùng năm trạng thái của V10, V20 và V21 giữ dữ liệu tài khoản. Refund migration riêng xác nhận backfill từ V11/V12. Đối chiếu lại checksum và dữ liệu legacy sau nâng cấp.
- Smoke Chrome/HTTP và native vector PASS. `git diff --check` PASS. Báo cáo Surefire XML được đối chiếu với các dòng tổng hợp Maven. XML của lớp chạy lại phản ánh lượt mới nhất.
