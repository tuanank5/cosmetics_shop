# CHƯƠNG 2. PHÂN TÍCH

## 2.1 Mô hình Use case

Các tác nhân nằm ngoài ranh giới ứng dụng. Hình tổng quát gom nhóm các ca sử dụng để đọc được ở khổ A4. Danh sách bên dưới xác định từng mục tiêu nghiệp vụ và các biến thể cần tách. Ca đặt COD và khởi tạo MoMo thực hiện hai phương án của bước xác nhận checkout; mỗi phương án có kết quả, điều kiện và giao tác riêng. Giỏ Guest được hợp nhất trong xử lý sau đăng nhập theo điều kiện có snapshot giỏ.

{{USE_DIAGRAM}}

## 2.2 Danh sách các tác nhân và mô tả

| Mã | Tên | Mục đích và quyền | Use case |
|---|---|---|---|
| ACT-01 | Khách truy cập | Anonymous. Đọc catalog, thao tác giỏ, xem FAQ, mở tư vấn, đăng ký/đăng nhập. | UC-001–008, UC-015, UC-039, UC-041 |
| ACT-02 | Customer | ROLE_CUSTOMER. Có khả năng đọc storefront và quyền trên `/account/**`, `/checkout/**`, `/orders/**` theo quyền sở hữu. | UC-005, UC-009–026 và các trang công khai |
| ACT-03 | Admin | ROLE_ADMIN. Truy cập `/admin/**`, Form Login và đăng xuất. | UC-004–005, UC-019, UC-027–038, UC-040 |
| ACT-04 | MoMo | Cổng thanh toán theo cấu hình. Nhận yêu cầu, cung cấp IPN và dữ liệu đối soát. | UC-018–019 |
| ACT-05 | Google / GitHub | Nhà cung cấp danh tính, trả callback sau khi có consent. | UC-006, UC-010 |
| ACT-06 | SMTP | Gửi thư OTP hoặc liên kết khôi phục/hỗ trợ. | UC-003, UC-007, UC-010, UC-033 |
| ACT-07 | Ollama | Cổng mô hình được cấu hình qua RagProvider cho hai luồng tư vấn. | UC-039, UC-041 |

Spring Security kiểm quyền tại backend. Các route ghi theo phiên đi qua CSRF; IPN MoMo là ngoại lệ có HMAC. Từng đơn, địa chỉ, tài khoản và yêu cầu đổi trả có điều kiện phạm vi dữ liệu bổ sung. Redis, MariaDB và MongoDB là hạ tầng kỹ thuật mô tả ở Chương 3.

## 2.3 Danh sách Use case và mô tả

{{UC_LIST}}

## 2.4 Đặc tả các yêu cầu chức năng

Bảng bước dùng B1 và B2 để liên kết các nhánh ngoại lệ. Khi lỗi, hệ thống trả phản hồi tương ứng và không xác nhận kết quả của thao tác thất bại. Các sơ đồ hoạt động và tuần tự lược mô tả các truy vấn lặp, giao tác con và phân giải Spring MVC. Các mũi tên ghi tên phương thức khi xác định được trong source. Trạng thái bằng chứng của từng UC dùng cùng quy ước trong ma trận truy vết.

{{UC_SPECS}}
