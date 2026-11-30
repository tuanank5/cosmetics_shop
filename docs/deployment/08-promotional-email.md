# Email khuyến mãi BeautyShop

Kênh quảng cáo tắt mặc định. APP_PROMO_EMAIL_ENABLED điều khiển kênh riêng. Trước khi đưa binary mới vào môi trường có dữ liệu, hoàn thành backup, diễn tập restore và quy trình nâng cấp V17.

| Biến | Giá trị hoặc cách cấu hình |
|---|---|
| APP_PROMO_EMAIL_ENABLED | Bật có chủ đích. Tắt để dừng nhận chiến dịch email và để worker dừng ở lượt kiểm tiếp theo. |
| PROMO_MAIL_HOST, PROMO_MAIL_PORT | Production dùng smtp.gmail.com và 587 với STARTTLS bắt buộc, kiểm chứng chứng thư. |
| PROMO_MAIL_PASSWORD | App Password riêng của tài khoản gửi, cấp qua secret store. Sender cố định là beautyshop.support@gmail.com. |
| PROMO_PUBLIC_URL | Origin HTTPS của website. Bỏ dấu / cuối. |
| PROMO_SENDER_NAME, PROMO_SENDER_ADDRESS, PROMO_SENDER_CONTACT | Tên pháp nhân, địa chỉ kinh doanh và liên hệ thật do đơn vị vận hành cung cấp. |
| PROMO_MAIL_DAILY_LIMIT, PROMO_MAIL_RATE_LIMIT, PROMO_MAIL_BATCH_SIZE | Mặc định 30 lượt/24 giờ toàn ứng dụng, 2 lượt/phút, 5 mỗi batch. Giới hạn trên lần lượt 50, 5, 10. Mỗi hộp thư tối đa một chiến dịch trong 24 giờ. |

Người quản lý hộp thư bật 2-Step Verification, kiểm tra tài khoản hỗ trợ App Password, tạo mật khẩu ứng dụng riêng và đưa thẳng vào secret store. Khi thu hồi quyền, tắt worker rồi thu hồi App Password bên Google. [Hướng dẫn chính thức của Google](https://support.google.com/mail/answer/185833)

Customer mở **Tài khoản → Thông báo → Cài đặt nhận email khuyến mãi**. Hệ thống ghi nguồn, UTC, phiên bản chính sách và băm địa chỉ tại thời điểm lựa chọn. Chỉ tài khoản đang hoạt động, đã xác minh và có consent cho chính địa chỉ đó mới đủ điều kiện. Có thể tắt trong tài khoản hoặc mở liên kết ở cuối email rồi xác nhận. GET mở trang, POST có CSRF ghi thay đổi.

Admin mở **Thông báo khuyến mãi** hoặc **Tạo thông báo cho mã giảm giá** trong danh sách voucher, nhập nội dung, thời gian, đích nội bộ, kênh và đối tượng. Kiểm số lượng trong trang xem trước, xác nhận riêng khi chọn tất cả. Phạm vi khách hàng của voucher tiếp tục lọc tập nhận. Mỗi email có một người nhận, subject bắt đầu bằng [QC], gồm text và HTML. [Nghị định 91/2020/NĐ-CP](https://vanban.chinhphu.vn/?docid=200773&pageid=27160)

Admin xem kết quả theo chiến dịch và hủy thư chờ trong trang xem trước. QUEUED là thư chờ, PROCESSING là lượt đã giữ, ACCEPTED_BY_SMTP là relay chấp nhận. UNKNOWN cần đối soát thủ công. FAILED là dừng thử, CANCELLED là dừng gửi. SMTP không biết người nhận đã mở email hay chưa. Bằng chứng QA chỉ ghi số lượng và trạng thái.

Ở profile qa/test, cấu hình PROMO_MAIL_HOST=127.0.0.1, cổng SMTP cô lập và dữ liệu giả, PROMO_SENDER_INFO cho footer thử nghiệm. Trước khi gửi thử bằng Gmail, owner phải kiểm soát địa chỉ thử và xác nhận rõ lần gửi.
