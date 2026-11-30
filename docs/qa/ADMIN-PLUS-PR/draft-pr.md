# ADMIN-PLUS · Voucher, bảo vệ tài khoản Admin, chiến dịch email và backup

## Phạm vi review

Form voucher có bộ chọn tìm kiếm nhiều đối tượng; backend kiểm tra lại phạm vi Customer. Service khóa tài khoản kiểm tra vai trò đích. Admin soạn, xem trước và xác nhận chiến dịch; Customer quản lý consent, đọc thông báo và hủy email quảng cáo. Worker dùng outbox bền vững, xử lý kết quả SMTP chưa xác định và kiểm tra lại tư cách nhận. Backup dùng quyền operator phía server, archive mã hóa, manifest và biên bản restore.

## Dependency và schema

Yêu cầu CORE-01 cung cấp V15 và V16 trước V17. PR thêm V17 để lưu consent, suppression, trạng thái chiến dịch/email và audit backup. Tài khoản cũ giữ trạng thái chưa opt-in. Khi công bố Draft PR, điền link CORE-01 và SHA base đã đối chiếu ở đây. Chưa có base remote đủ điều kiện tại thời điểm soạn.

## Kiểm chứng

Candidate gồm main 63f5888, snapshot CORE-01 và năm patch ADMIN-PLUS. Java 21, Maven test 281 PASS, 188 SKIPPED, 0 lỗi; package thành công. Fixture SQL/Mongo/SMTP cô lập chạy 67/67 PASS. Đối chiếu theo định danh test, 60 trong 188 ca skip đã chạy bổ sung, 128 chưa thực thi; 7 ca fixture còn lại đã chạy trong Maven mặc định. Chrome kiểm tra sáu trang ở 1440, 768 và 390 px. CI trên SHA của nhánh PR cần chạy lại sau khi base được công bố.

## Vận hành và rollback

Marketing mặc định tắt; tạo và xác minh backup cần operator allowlist cùng cấu hình ngoài web root. Restore từ archive fixture và SMTP loopback đã được kiểm thử. Backup nguồn thật, restore của bản nguồn, Gmail SMTP thật và xác nhận hộp thư đến còn chờ nghiệm thu. Không deploy khi những gate này còn mở. Nếu có lỗi gửi, tắt worker, hủy thư chờ và đối soát UNKNOWN. Nếu có lỗi nâng cấp, giữ nguồn được bảo vệ, diễn tập restore trên đích riêng và đối soát giao dịch trước khi đổi lưu lượng.
