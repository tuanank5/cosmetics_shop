# ADMIN-PLUS · Voucher, tài khoản Admin, chiến dịch email và backup

Draft PR này phụ thuộc nhánh CORE-01 tại `62ee7fe`. Head `1ba4a49` gồm năm commit cho voucher UX, guard khóa tài khoản, notification và marketing, quản trị backup, V17 và QA. V15/V16 thuộc base. PR cần review trên diff từ CORE-01, rồi kiểm tra lại base và CI sau khi CORE-01 merge.

V17 bổ sung consent/suppression, outbox và audit backup. Customer cũ giữ trạng thái chưa opt-in. Kênh marketing mặc định tắt. Backup yêu cầu operator allowlist và kho mã hóa do vận hành cấu hình.

Maven trên tree PR chạy 469 bài: 281 PASS, 188 SKIPPED, package thành công. Kiểm thử bổ sung dùng MariaDB, MongoDB, SMTP loopback, restore fixture và Chrome. Trong 188 bài skip, bộ fixture trước bao phủ 60; gate nâng cấp trực tiếp từ V14 bổ sung một bài. Hai đường nâng cấp cần review là V14 qua V15/V16 tới V17 và V16 tới V17 có Customer cũ.

Backup nguồn thật và khôi phục chính archive đó còn chờ nghiệm thu. Gmail SMTP thật và xác nhận Inbox/Spam cũng còn mở. Nếu có lỗi, dừng worker marketing và đối soát UNKNOWN trước khi gửi lại. Nếu lỗi migration, cách ly bản nâng cấp, bảo vệ nguồn và phục hồi sang đích QA để đối soát trước khi chuyển lưu lượng.
