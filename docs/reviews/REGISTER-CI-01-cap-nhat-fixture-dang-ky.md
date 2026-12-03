# REGISTER-CI-01 — Cập nhật fixture đăng ký

Docker CI trên `db08d98` nhận HTTP 200 từ POST `/register` vì fixture chỉ gửi `matKhau`. Server đã bắt buộc `xacNhanMatKhau`, nên trả lại form. [Lượt CI lỗi](https://github.com/tuanank5/cosmetics_shop/actions/runs/47029728633)

Thêm `xacNhanMatKhau` với cùng giá trị mật khẩu trong kịch bản HTTP của Docker và kịch bản trình duyệt `FINAL-INTEGRATION`. Kiểm tra cú pháp Python và cấu trúc hai kịch bản đã đạt. [Kết quả cục bộ](../qa/REGISTER-CI-01/python.txt)
