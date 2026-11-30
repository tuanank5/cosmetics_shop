# UI-04 · Dashboard tài khoản

Trang auth/account.html dùng hai cột cho form và năm thẻ điều hướng, chuyển thành một cột ở chiều rộng 760 px trở xuống. reference-pages.css định kiểu avatar, email chỉ đọc, label, focus và liên kết. TaiKhoan_Controller.java và NguoiDung_Service.java lấy trạng thái xác minh email từ projection bảo mật theo tài khoản đang đăng nhập.

MockMvc kiểm tra cập nhật tên, đọc lại hồ sơ, CSRF và truy cập cả năm đích. WebKit kiểm tra email chỉ đọc, số lượng thẻ và chiều rộng trang ở 360/390/768/1440 px.

[Bằng chứng QA và kết quả chung](../qa/UI-05/results.md)
