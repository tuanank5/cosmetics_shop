# Phân tích lần chạy lỗi và hồi quy

| Lượt và triệu chứng | Phân loại | Cách xác định | Điều chỉnh | Kết quả kiểm tra lại |
| --- | --- | --- | --- | --- |
| Baseline đầu tiên qua script có 1 lỗi render ảnh `DEMO-026-B`. | Môi trường QA | So đối chiếu baseline trước khi thêm test với assertion URL trong test giao diện. Runner đã trỏ thư mục ảnh sang thư mục trống ngay trong pha Maven. | Giữ đường dẫn ảnh mặc định trong Maven. Chỉ dùng thư mục ảnh riêng, đã tạo, với ứng dụng HTTP fixture. | Maven chạy lại 640 lượt với 377 PASS, 0 FAIL, 263 SKIP. |
| Sáu lớp MariaDB báo 40 lỗi context. App HTTP chưa khởi động. | Môi trường QA | Flyway preflight báo `BEAUTYSHOP_DB_COLLATION_MISMATCH`. Schema QA được tạo với collation cũ, MariaDB 12.2.2 chờ mặc định `utf8mb4_uca1400_ai_ci`. | Chỉ định charset `utf8mb4` và dùng collation mặc định của server riêng. | 40/40 lượt tích hợp PASS. |
| App fixture báo thư mục Product Image không tồn tại. | Môi trường QA | Constructor dùng `Path.toRealPath()`. Stack trace trỏ đến thư mục ảnh của fixture vừa chọn. | Tạo thư mục trong work directory trước khi chạy JAR. | App khởi động và nhận request. |
| Maven repackage không đổi được tên JAR. HTTP trả 500 với `NoClassDefFoundError` cùng thời điểm. | Xung đột build fixture | Hai lượt chẩn đoán chạy chồng thời gian. JVM HTTP còn đọc JAR trong khi Maven ghi lại đúng file. | Copy JAR đã đóng gói sang thư mục runtime riêng của mỗi lượt. | Build và app qua được giai đoạn từng lỗi. |
| Xem phạm vi voucher nhận 406. | Header của test | Request khai báo `Accept: text/html`, endpoint trả DTO JSON. Log Spring báo “No acceptable representation”. | Dùng `Accept: application/json`. Kiểm lại Content-Type và dữ liệu phạm vi. | Xem ca UC007 trong [TEST_CASES.md](TEST_CASES.md). |
| IPN với `{}` nhận 401, test ban đầu đợi 400 rỗng. | Kỳ vọng của test | JSON có cú pháp hợp lệ. `Momo_Facade.nhanIPN` trả 401 khi payload không đủ điều kiện xác thực. Đọc lại unit test của controller cho payload sai cú pháp. | Tách payload sai cú pháp (400, body rỗng) và payload đúng cú pháp, thiếu dữ liệu xác thực (401, lỗi JSON). | Xem hai ca IPN trong [TEST_CASES.md](TEST_CASES.md). |

Bằng chứng của các lỗi fixture và assertion trước khi sửa được lưu theo từng lượt trong [docs/qa/QA-WWW](../qa/QA-WWW/). Các lượt có lỗi được giữ để đối chiếu lịch sử. Không sửa Controller, Service, migration hay SecurityConfig trong nhiệm vụ này.

## Hợp đồng cần lưu ý khi chấm

- Lỗi nghiệp vụ trên form có thể trả **200 và thông báo validation**. Hủy/xác nhận bị từ chối có thể trả **302 và flash lỗi**. Cần đọc nội dung hoặc thực hiện GET kế tiếp để đánh giá. Nếu phiếu chấm đòi mọi lỗi nghiệp vụ trả mã 4xx với JSON, đó là chênh lệch với hợp đồng MVC đang chạy.
- Guest đi vào trang được bảo vệ nhận 302 đến login. Sai quyền nhận 403. Đơn thiếu hoặc ngoài quyền sở hữu nhận 404. Checkbox và trường form được bind phía server như hiện hành.
- Docker daemon không khả dụng trong phiên. MariaDB Windows thực hiện vai trò database tích hợp. Suite mặc định bỏ qua các ca có điều kiện về DB, MongoDB, browser, migration lịch sử hoặc API ngoài. Không dùng kết quả của fixture mock để xác nhận MoMo Sandbox hay SMTP thật.
