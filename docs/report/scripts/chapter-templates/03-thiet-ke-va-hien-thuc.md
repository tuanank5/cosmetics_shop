# CHƯƠNG 3. THIẾT KẾ VÀ HIỆN THỰC

## 3.1 Mô hình lớp (Class Diagram)

### 3.1.1 Mô hình

Ứng dụng là monolith Java 21, Spring Boot 3.5.16 và Maven. Spring MVC nhận request/response; Thymeleaf render HTML từ máy chủ. Spring Security giữ phiên và áp dụng vai trò. Controllers gọi service; repository dùng JPA hoặc JDBC theo module. Hệ thống dùng MariaDB cho giao dịch, MongoDB cho nội dung đánh giá và Redis cho OTP/giới hạn xác thực. DTO chịu kiểm tra trường và điều kiện form. Luồng ghi dùng CSRF và chuyển hướng sau POST khi hợp đồng quy định [1, 3–4].

{{CLASS_DIAGRAMS}}

### 3.1.2 Đặc tả lớp

Phạm vi gồm entity và document trong package model, DTO đại diện cho biên kiểm tra cùng các service chính. Bản ghi JDBC ở repository biểu diễn kết quả truy vấn hoặc dữ liệu giao tiếp nội bộ. Các bảng quan hệ giao dịch và snapshot được mô tả tại mục 3.2.2.

{{CLASS_DETAILS}}

## 3.2 Cơ sở dữ liệu

### 3.2.1 Mô hình EER

Tài khoản có một vai trò lưu bằng thuộc tính. Đơn thuộc một tài khoản và có thể gắn một voucher; nhiều lần thanh toán có thể thuộc cùng đơn. Mỗi dòng đơn ghi một SKU và snapshot tại lúc đặt. Sơ đồ phân nhóm các thực thể theo phần đọc catalog và nghiệp vụ giao dịch; liên kết sang kho MongoDB ở mức logic dùng mã dòng đơn và do ứng dụng kiểm tra.

{{ER_DIAGRAMS}}

### 3.2.2 Mô hình cơ sở dữ liệu quan hệ

Từ điển phản ánh DDL V1–V7 qua metadata của MariaDB local ngày 26/11/2026. JPA dùng `ddl-auto=validate`. Bảng `danh_gia` phía SQL còn trong lịch sử schema; nội dung đánh giá đang ghi và đọc ở MongoDB qua `MongoDanhGia_Store` theo DATA-01. Khóa chéo sang SQL được đối chiếu bằng service; MongoDB không thực thi FK quan hệ. Flyway có bảng lịch sử vận hành riêng [3–4, 9–10].

{{SCHEMA}}

### 3.2.3 Các ràng buộc toàn vẹn trong CSDL

{{INTEGRITY}}

## 3.3 Phân luồng màn hình của ứng dụng

Điểm vào công khai là trang chủ, catalog và đăng nhập. Customer dùng phiên để đi giữa hồ sơ, địa chỉ, checkout, đơn và sau mua. Admin dùng điểm vào quản trị sau Form Login. Menu quản trị còn liên kết trực tiếp đến voucher, đánh giá, đổi trả và cấu hình tư vấn. Route quản trị và storefront chia theo quyền, kể cả những màn dùng chung template. Mỗi nhánh trong các hình biểu diễn một lựa chọn điều hướng thay vì trình tự bắt buộc.

{{NAV_DIAGRAMS}}

## 3.4 Màn hình của ứng dụng

Ảnh ghi nguồn theo lần chụp. Ảnh REPORT-01 dùng Chrome headless tại localhost với trang công khai. Khi chưa có ảnh hiện hành, nội dung dựa trên controller và template; ảnh checkpoint được ghi đúng mốc. Các template fragment lặp lại như header, footer, phân trang và KPI được mô tả trong màn sử dụng.

{{SCREENS}}

## 3.5 Kiểm thử chức năng ứng dụng

### 3.5.1 Những yêu cầu về tài nguyên cho kiểm thử ứng dụng

#### 3.5.1.1 Phần cứng

Phiên kiểm tài liệu thấy 12 bộ xử lý logic từ biến môi trường Windows. Truy vấn WMI CPU/RAM bị từ chối quyền. [CẦN BỔ SUNG: tên CPU, RAM và dung lượng của máy dùng nghiệm thu nếu mẫu bắt buộc.] Thông tin môi trường chạy được ghi để tái lập. Dự án chưa đo cấu hình phần cứng tối thiểu.

#### 3.5.1.2 Phần mềm

Lượt REPORT-01 chạy Windows build 26300, Temurin 21.0.13+9 và Maven 3.9.11, Boot 3.5.16. Test mặc định dùng JUnit/Spring Test và cấu hình test trong repo. Suite tùy môi trường được bỏ qua ở lượt này. Đọc metadata MariaDB local và chụp Chrome headless là hai phép thử riêng, không ghi dữ liệu nghiệp vụ.

Lệnh Maven offline dùng cache workspace `target/auth-03-maven`. Lượt đầu Maven nhận Java 17 và dừng trước khi thực thi test do class file 65. Sau khi đặt JAVA_HOME đúng JDK 21, `mvn -o -B -ntp -Dmaven.repo.local=target/auth-03-maven test` chạy 305 ca gồm 243 đạt, 0 lỗi/thất bại và 62 bỏ qua. Lệnh package tương ứng với `-DskipTests` thành công [10].

### 3.5.2 Danh sách các tình huống để kiểm tra ứng dụng

{{TESTS}}
