# CHƯƠNG 4. KẾT LUẬN

## 4.1 Kết quả đạt được

BeautyShop đã hiện thực luồng catalog, giỏ, mua COD, giao và xác nhận thu tiền; các giao tác kho và voucher được kiểm theo trạng thái. P10 đã ghi nhận một lượt Chrome E2E và các tình huống đồng thời trên MariaDB cô lập [6]. Ở checkpoint G1–G6, báo cáo ghi nhận kết quả về phân quyền, MongoDB, điều hướng, khả năng thao tác với bàn phím và phân trang trên fixture [7]. Luồng OTP, khôi phục và định danh OAuth đã có code; bằng chứng AUTH-03 phân biệt rõ callback, gửi mail mô phỏng và nhà cung cấp thật [8].

Lượt soạn báo cáo chạy lại bộ Maven với Java 21 và đóng gói JAR. Các thông tin đo được, nguồn và điều kiện chạy nằm ở mục 3.5. Số ca trong suite tự động và số tình huống truy vết trong báo cáo là hai đơn vị đếm khác nhau.

## 4.2 Hạn chế của đồ án

- P10 chặn kiểm MoMo Sandbox thật do thiếu merchant và IPN HTTPS công khai. Mock kiểm contract và chuyển trạng thái; nghiệm thu Sandbox cần đối soát thực tế.
- AUTH-03 ghi nhận Redis local từ chối kết nối ở lần quan sát, chưa xác nhận OTP qua Gmail hay consent/callback Google và GitHub bằng tài khoản thật. Người dùng chưa thể hoàn tất OTP trên môi trường thiếu Redis/SMTP tương ứng.
- RAG có fallback FAQ. Lượt P10 chứng minh đường mô phỏng Ollama, chưa chứng minh đáp ứng của model thật. Biểu mẫu tư vấn da cũng dùng RagProvider và xếp hạng danh sách sản phẩm từ catalog; mức kiểm chứng ở đây dừng ở bài thử có kiểm soát. Admin có thao tác nạp lại nguồn, còn yêu cầu CRUD FAQ chưa xác định route tương ứng.
- Nội dung đánh giá dựa vào MongoDB; khi kho mất kết nối hoặc thiếu index bắt buộc, màn giao diện có thể báo tạm thời không tải được. Các giao dịch SQL còn hoạt động trong fixture DATA-01 [9].
- Chưa có dữ liệu tải đại diện để kết luận độ trễ P95. Mốc G1–G6 chỉ xác nhận ở fixture; sổ triển khai vẫn ghi các gói CART-01 đến QA-01 theo phạm vi kế tiếp. Những gói cải tiến này và các chức năng nền cùng tên có phạm vi khác nhau.
- Chưa có bằng chứng thể hiện hệ thống được công bố trên host production. Chưa đủ ảnh phiên hiện hành cho mọi màn hình; các ảnh checkpoint cũ được gắn nhãn theo nguồn.

## 4.3 Hướng phát triển

Ưu tiên kiểm lại COD và phân quyền trên dữ liệu demo cô lập, sau đó chạy các gói cải tiến đang chờ theo thứ tự phụ thuộc. Khi có hạ tầng, nghiệm thu Redis/SMTP và OAuth thật với tài khoản thử nghiệm. Chạy MoMo Sandbox qua HTTPS sau khi có merchant, ghi kết quả cho IPN trùng và giao dịch không xác định, rồi kiểm backup/restore đồng thời SQL và Mongo. Đo hiệu năng catalog với bộ tải và kích cỡ dữ liệu được nêu rõ trước khi so sánh với NFR-001. FR-019 chỉ xem xét khi có mục tiêu dữ liệu và tiêu chí đánh giá độc lập.
