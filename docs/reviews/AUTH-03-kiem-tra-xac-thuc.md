# AUTH-03 · Kiểm tra xác thực BeautyShop

## Nguyên nhân lỗi đăng ký

`POST /register` trên ứng dụng dev tại `localhost:8080` trả HTTP 200 và hiển thị lỗi cấu hình email được báo. Phép thử TCP đến Redis mặc định `127.0.0.1:6379` trả `ConnectionRefused`. Sau khi ứng dụng nạp bản sửa, cùng thao tác hiển thị thông báo dành riêng cho lỗi Redis. Dịch vụ đăng ký đặt giới hạn gửi và lưu mã băm OTP trong Redis trước khi gọi Spring Mail. Bản cũ gộp lỗi kết nối Redis và lỗi SMTP vào cùng thông báo email.

Bản sửa kiểm tra kết quả ghi OTP trước khi gửi thư, trả thông báo riêng cho Redis, SMTP và thời gian chờ gửi lại, đồng thời chỉ ghi loại ngoại lệ vào log. Nếu việc dọn mã cũ gặp lỗi Redis, phiên dùng challenge mới và mã cũ tự hết hạn. Hủy đăng ký cũng dọn challenge. SMTP yêu cầu STARTTLS khi tùy chọn này bật và xác minh tên máy chủ trong chứng thư. `MAIL_FROM` rỗng lấy địa chỉ từ cấu hình username SMTP có hiệu lực.

Redis local vẫn cần được bật hoặc trỏ sang một Redis đang chạy. Chưa xác minh được Gmail chấp nhận thông tin đăng nhập SMTP hay thư đến hộp thư.

## Google và GitHub

- Cả hai điểm bắt đầu OAuth trên ứng dụng dev trả HTTP 302, có `state` và dùng callback tại `http://localhost:8080/login/oauth2/code/{registrationId}`. Google có thêm `nonce` và dùng `openid profile email`. Spring Security kiểm tra state theo phiên, chữ ký ID token Google, issuer, audience và nonce. Dịch vụ chỉ chấp nhận email Google đã xác minh. [Google OpenID Connect](https://developers.google.com/identity/openid-connect/reference)
- GitHub dùng `read:user` và `user:email`. Email hồ sơ có thể rỗng. Dịch vụ lấy địa chỉ chính đã xác minh từ `/user/emails`, kể cả khi địa chỉ đặt chế độ riêng tư. Bản sửa xử lý dữ liệu hồ sơ thiếu tên và mục email rỗng, đồng thời hiển thị hướng dẫn riêng nếu email chưa xác minh. [GitHub OAuth scopes](https://docs.github.com/en/apps/oauth-apps/building-oauth-apps/scopes-for-oauth-apps) · [Lỗi xác thực OAuth của GitHub](https://docs.github.com/en/apps/oauth-apps/maintaining-oauth-apps/troubleshooting-oauth-app-access-token-request-errors)
- Đăng nhập lại tìm tài khoản theo cặp provider và subject. Với email trùng, người dùng phải đăng nhập bằng phương thức hiện có, xác thực lại trong **Bảo mật**, chứng minh quyền với danh tính provider và xác nhận liên kết bằng POST có CSRF. Callback có lỗi lưu trữ chuyển về thông báo đăng nhập thay vì trả 500. Phản hồi lỗi không hiển thị nội dung thô từ provider.
- Tài khoản mới có quyền CUSTOMER. ADMIN dùng Form Login. Kiểm thử xác nhận đổi session ID khi đăng nhập, chặn Customer ở khu quản trị, chỉ logout khi POST có CSRF, và giữ phiên khi thực hiện callback liên kết. Ứng dụng không lưu access token của provider vào phiên.

## Đăng ký và kiểm thử

Họ tên bắt buộc và tối đa 160 ký tự. Email chuẩn hóa trước khi kiểm tra duy nhất. Mật khẩu tối thiểu 12 ký tự và tối đa 72 byte UTF-8 cho BCrypt. OTP sinh bằng `SecureRandom`, lưu HMAC, có TTL 300 giây, giới hạn 5 lần thử mỗi mã và 60 giây giữa hai lần gửi theo email/mục đích. Tài khoản chỉ được tạo sau khi mã hợp lệ, lưu BCrypt và thời điểm xác minh email, rồi chuyển về trang đăng nhập.

- **PASS** `mvn -o -B -ntp test` với JDK 21 và cache Maven trong workspace. 305 ca gồm 243 đạt, 0 lỗi, 62 bỏ qua theo điều kiện môi trường.
- **PASS** Suite Authentication và migration trên MariaDB 12.2.2 cô lập. 21/21 ca đạt, gồm OAuth callback, Form Login, OTP, Bảo mật và migration từ V5/V6 lên V7. Google dùng ID token RSA từ HTTP server giả lập. GitHub dùng token endpoint giả lập cho callback, và test riêng mô phỏng HTTP `/user` cùng `/user/emails`. Luồng đăng ký, gửi lại và lỗi SMTP dùng mock.
- **PASS** `mvn -o -B -ntp -DskipTests package` tạo JAR Spring Boot trong `target/`. `git diff --check` đạt.
- **SKIPPED** Callback Google/GitHub qua tài khoản thật, Gmail SMTP giao thư và thực thi TTL/giới hạn thử trên Redis thật. Quy tắc TTL và giới hạn thử được rà soát trong Lua. Redis không có listener tại cổng local và phiên làm việc không có quyền truy cập tài khoản thử nghiệm để hoàn tất consent hay kiểm tra hộp thư.

Lượt build đầu gặp `AccessDeniedException` khi javac dùng cache Maven ngoài workspace. Sau khi sao chép cache vào `target/auth-03-maven`, cả hai lệnh Maven chạy thành công. Log và kết quả HTTP đã lược dữ liệu nhạy cảm nằm trong [bằng chứng QA](../qa/AUTH-03/results.json).

## Chạy thử trên localhost

1. Trong môi trường tiến trình chạy ứng dụng, đặt `SPRING_PROFILES_ACTIVE=dev`, `DB_URL=jdbc:mariadb://localhost:3306/beautyshop_demo`, `DB_USER`, `DB_PASSWORD` và `AUTH_PUBLIC_URL=http://localhost:8080`. Spring Boot đọc biến của tiến trình. Khởi động lại ứng dụng sau khi chỉnh biến, bằng `.\scripts\p00.ps1 -Task run` hoặc cấu hình Run của IDE.
2. **Google.** Đặt `GOOGLE_CLIENT_ID` và `GOOGLE_CLIENT_SECRET`. Trong OAuth client loại Web application, đăng ký `http://localhost:8080/login/oauth2/code/google`. Với app ở chế độ Testing, dùng tài khoản nằm trong danh sách test users. Mở `/login`, chọn Google bằng email mới, vào `/account`, logout rồi đăng nhập lại để đối chiếu cùng tài khoản. Thử từ chối consent và thử với email đã tồn tại nhưng chưa liên kết. [Google OpenID Connect](https://developers.google.com/identity/openid-connect/reference)
3. **GitHub.** Đặt `GITHUB_CLIENT_ID` và `GITHUB_CLIENT_SECRET`. Đặt Homepage URL là `http://localhost:8080` và Authorization callback URL là `http://localhost:8080/login/oauth2/code/github`. Mở `/login`, chọn GitHub với tài khoản có email chính đã xác minh và đặt riêng tư, rồi thử đăng nhập lại. Kiểm tra lỗi khi từ chối cấp quyền và khi email chính chưa xác minh. [GitHub OAuth Apps](https://docs.github.com/en/apps/oauth-apps/building-oauth-apps/creating-an-oauth-app)
4. **OTP Gmail.** Chạy Redis local hoặc đặt `REDIS_HOST`, `REDIS_PORT` và khi cần `REDIS_USERNAME`, `REDIS_PASSWORD`, `REDIS_SSL_ENABLED`. Đặt `MAIL_HOST=smtp.gmail.com`, `MAIL_PORT=587`, `MAIL_SMTP_AUTH=true`, `MAIL_SMTP_STARTTLS=true`, `MAIL_USERNAME` là địa chỉ người gửi và `MAIL_PASSWORD` là App Password. Đặt `MAIL_FROM` khi cần chỉ định địa chỉ gửi. Có thể dùng Mailpit local với `MAIL_HOST=127.0.0.1`, `MAIL_PORT=1025` và tắt auth/STARTTLS để thử hộp thư mô phỏng. [Cấu hình Gmail SMTP](https://support.google.com/mail/answer/7104828?hl=en-GBRefer) · [Google App Passwords](https://support.google.com/accounts/answer/185833)
5. Mở `/register` và gửi OTP đến hộp thư thử nghiệm. Thử mã sai, gửi lại trong 60 giây, thử quá 5 lần, chờ mã hết hạn, rồi gửi mã mới và hoàn tất. Dùng mật khẩu đã đăng ký để vào `/account`. Kiểm tra email đã đăng ký bị từ chối và đường dẫn quản trị trả 403 với phiên CUSTOMER.

## Tệp thay đổi

- `controller/TaiKhoan_Controller.java`, `service/EmailVerification_Service.java`, `service/Email_Service.java`, `service/NguoiDung_Service.java` dưới `src/main/java/com/beautyshop/`.
- `security/OAuth2NguoiDung_Service.java`, `security/OAuth2ThaoTac.java`, `security/Security_Config.java` dưới `src/main/java/com/beautyshop/`.
- `src/main/resources/application.properties` và `src/main/resources/templates/auth/login.html`.
- `security/OAuth2NguoiDungTest.java`, `service/EmailVerificationTest.java`, `integration/OAuth2Callback_MariaDb_Test.java`, `integration/XacThuc_MariaDb_Test.java` dưới `src/test/java/com/beautyshop/`.
- Báo cáo này, `docs/qa/AUTH-03/results.json` và `docs/03-roadmap-and-team.md`.

Các bài thử localhost dùng biểu mẫu với địa chỉ fixture. Các bài thử ghi MariaDB dùng máy chủ cô lập tại cổng 33373. Flyway chạy trên schema kiểm thử riêng.
