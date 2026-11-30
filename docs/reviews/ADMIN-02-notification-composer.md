# ADMIN-02 · Soạn thông báo khuyến mãi

notification/compose.html thay danh sách mã Customer và đường dẫn nhập tay bằng nhóm nhận, bộ chọn khách và lựa chọn đích catalog/sản phẩm. notification/preview.html hiển thị nhóm, nội dung, trang đích và số người đủ điều kiện theo database. AdminThongBaoKhuyenMai_Controller.java kiểm tra lựa chọn đích. ThongBaoKhuyenMai_Service.java và ThongBaoKhuyenMai_Repository.java kiểm tra slug của sản phẩm đang bán và khách hàng đủ điều kiện.

Bộ chọn dùng chung endpoint Admin và admin-picker.js của ADMIN-01. Tìm khách theo tên, mã hoặc email qua POST có CSRF. Kết quả chỉ hiển thị tên và mã phân biệt. Chọn sản phẩm theo tên, SKU hoặc slug. Luồng hiện hành lưu bản nháp, xác nhận số người nhận và phiên bản trước khi gửi vào hộp thư trong ứng dụng. Lặp thao tác gửi được xử lý bởi service hiện tại.

WebKit soạn bản nháp một người nhận và kiểm tra bản xem trước. Test MariaDB kiểm tra gửi, gửi lặp, rollback, quyền đọc và thay đổi tập người nhận trên fixture cô lập.

[Bằng chứng QA và kết quả chung](../qa/UI-05/results.md)

Form giải thích phạm vi gửi khi chọn tất cả khách hàng. Khi chuyển sang nhóm được chọn, bộ chọn thay lời giải thích. Trang xem trước có liên kết mở đích nội bộ đã được service kiểm tra.
