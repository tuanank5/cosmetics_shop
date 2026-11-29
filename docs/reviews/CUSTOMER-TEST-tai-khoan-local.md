# Tài khoản CUSTOMER dùng để kiểm thử local

Tạo một tài khoản thử đang hoạt động trong MariaDB local, database `beautyshop_demo`. Dùng Spring Security BCrypt để băm mật khẩu và thêm tài khoản bằng `INSERT` trực tiếp. Luồng OTP nằm ngoài phạm vi kiểm thử này.

Truy vấn MariaDB xác nhận vai trò `CUSTOMER` và trạng thái kích hoạt. Kiểm tra HTTP qua `GET /login`, `POST /login` với CSRF và `GET /account` trong cùng phiên. Trang `/account` trả HTTP 200 và hiển thị hồ sơ của tài khoản mới.
