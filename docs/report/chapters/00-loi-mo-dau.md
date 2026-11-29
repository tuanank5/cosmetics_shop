# LỜI MỞ ĐẦU

Khi cùng một sản phẩm mỹ phẩm có nhiều dung tích hoặc quy cách, thông tin khách chọn phải theo đúng biến thể từ trang chi tiết đến giỏ và đơn hàng. Nếu giá và tồn chỉ được hiển thị ở trình duyệt, báo giá có thể sai khi khách quay lại giỏ hoặc khi hai người cùng đặt SKU cuối. Sau khi đặt, khách cần theo dõi đúng đơn của mình, còn người quản trị cần biết khi nào hàng đã giao và khi nào đã thu tiền.

Nhóm chọn xây dựng BeautyShop để thực hành thiết kế quy trình trên trong mô hình một cửa hàng bán trực tiếp cho khách. Luồng chính đi từ catalog, tài khoản và giỏ hàng đến đặt COD, xử lý đơn, giao hàng và xác nhận thu tiền. Báo cáo trình bày các yêu cầu, thiết kế, cài đặt và bằng chứng kiểm thử của từng phần. Các tích hợp cần hạ tầng bên ngoài được trình bày theo mức kiểm chứng thực tế.

| Thuật ngữ | Ý nghĩa trong báo cáo |
|---|---|
| SKU | Định danh biến thể bán được, có giá và tồn riêng. |
| COD | Thanh toán khi nhận hàng. |
| OTP / BCrypt | Mã dùng một lần / thuật toán băm mật khẩu. |
| IPN / HMAC | Thông báo thanh toán máy chủ đến máy chủ / mã xác thực thông điệp bằng khóa. |
| RAG | Sinh câu trả lời có truy xuất nguồn trước khi gọi mô hình. |
| CSRF / DTO | Giả mạo yêu cầu theo phiên / đối tượng truyền dữ liệu giữa các tầng. |
| PRG / EER | POST–Redirect–GET / mô hình thực thể–liên kết mở rộng. |
