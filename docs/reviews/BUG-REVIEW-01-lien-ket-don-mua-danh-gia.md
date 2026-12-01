# BUG-REVIEW-01 · Liên kết đơn mua trong trang duyệt đánh giá

## Nguyên nhân và tái hiện

`reviews.html` dùng trực tiếp `maDonHang` từ document MongoDB để dựng liên kết. `AdminSauMua_Controller` đọc trang đánh giá theo bộ lọc, nhưng trước bản sửa chỉ đối chiếu tên sản phẩm với MariaDB. Khi Admin mở liên kết, `AdminDonHang_Controller` gọi `DonHang_Service.chiTietAdmin`. `DonHang_Repository.timDon` tìm khóa đơn trong schema đang chạy. Khi không có hàng tương ứng, service trả 404. Query string giữ bộ lọc đánh giá vẫn hợp lệ.

Đối chiếu chỉ đọc trên Compose local ghi nhận MariaDB `beautyshop_demo` có 121 đơn và không có đơn 122. Collection `danh_gia` cùng tên database ở MongoDB local có 0 document tại thời điểm kiểm tra. Vì vậy chưa xác nhận được document gốc hay schema SQL nguồn của báo cáo. Việc chuyển schema SQL mà vẫn dùng kho review cũ là một cách tái hiện đã kiểm chứng với fixture riêng.

1. Trên bản `c38002b`, chạy dev với MariaDB và MongoDB riêng. Trong MongoDB, nạp đánh giá chờ duyệt 5 sao chứa `maDonHang=122`. Dùng schema MariaDB trống đã chạy Flyway V1–V20, nơi thiếu đơn 122.
2. Đăng nhập Admin, mở `/admin/reviews?status=CHO_DUYET&stars=5&page=0`. Trang trả HTTP 200 nhưng render “Xem đơn mua” trỏ tới `/admin/orders/122`.
3. Gửi GET tới địa chỉ đơn cùng bộ lọc được render. Bản gốc trả HTTP 404. [HTTP trước sửa](../qa/BUG-REVIEW-01/http-before.json)

## Cách sửa

- `DanhGia_Repository` và `SauMua_Service` đối chiếu theo lô các dòng đơn của trang hiện tại. Liên kết chỉ xuất hiện khi khóa dòng đơn, đơn hàng, chủ đơn, sản phẩm và biến thể đều khớp một đơn `DELIVERED`.
- `DanhGia_Document`, `DanhGia_Store` và `MongoDanhGia_Store` ghi thêm `dauVetDon` khi tạo đánh giá mới. Dấu vết gồm mã hiển thị và thời điểm tạo đơn lấy từ SQL. Với document cũ thiếu dấu vết, bản sửa yêu cầu SQL ghi nhận đã giao vào hoặc trước mili giây tạo đánh giá. Các document cũ khớp toàn bộ khóa và thời gian vẫn có thể không phân biệt được nếu hai schema chứa chứng từ đồng nhất. Việc tách `MONGODB_URI` theo từng schema độc lập vẫn cần thiết. [Cấu hình dev hiện hành](../deployment/01-local-db-and-flyway.md)
- `templates/admin/user/reviews.html` thay liên kết lỗi bằng trạng thái “Không tìm thấy đơn mua trong database hiện tại” và mã tham chiếu gốc có thể mở để tra cứu. Phần tra cứu chỉ có ID đơn, dòng đơn và đánh giá. Bản sửa không dùng ID trùng để ghi đè hoặc gán lại dữ liệu.
- Quyền `ROLE_ADMIN`, route chi tiết và “Quay lại đánh giá” dùng hợp đồng hiện hành. Test kiểm chính xác trạng thái, sao, sản phẩm, trang và mốc focus. Khách chưa đăng nhập được chuyển đến đăng nhập, Customer nhận 403 ở cả trang duyệt và chi tiết Admin.

Không có migration MariaDB, thao tác chỉnh sửa document cũ hoặc dọn MongoDB thật. Dữ liệu đặt hàng tổng hợp chỉ dùng trong hai kho QA riêng.

## Kiểm chứng

| Kiểm tra | Kết quả |
| --- | --- |
| `mvn -B -ntp -Dtest=AdminDanhGiaPagesTest,SauMuaDanhGiaServiceTest,DanhGiaPagesTest test` | 17 đạt. |
| `mvn -o -B -ntp test` với JDK 21 | 300 đạt, 202 bỏ qua theo điều kiện, 0 lỗi. |
| `mvn -o -B -ntp -DskipTests package` | Thành công. |
| `mvn -o -B -ntp -Dtest=SauMua_MongoDanhGia_Test,MongoDanhGia_Store_Test test` | 13 đạt, 2 bài phục hồi/mô phỏng gián đoạn MongoDB bỏ qua theo điều kiện môi trường, 0 lỗi với `P01_MARIADB_TEST=true`, `P23_MONGO_TEST=true` trên MariaDB 11.4 và MongoDB 7.0 riêng. |
| HTTP và Chrome headless | Đơn hợp lệ 200, quay lại bộ lọc 200, đánh giá mồ côi có trạng thái và không render liên kết, GET trực tiếp đơn vắng vẫn 404. |

- [HTTP sau sửa](../qa/BUG-REVIEW-01/http-after.json) và [script HTTP/Chrome](../qa/BUG-REVIEW-01/kiem-tra-http.mjs).
- [Danh sách có đánh giá hợp lệ và mồ côi](../ui/screenshots/BUG-REVIEW-01/review-hop-le-va-mo-coi.png) và [chi tiết đơn với đường quay lại đánh giá](../ui/screenshots/BUG-REVIEW-01/chi-tiet-don-tu-danh-gia.png).
