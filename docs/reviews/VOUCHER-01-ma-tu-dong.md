# VOUCHER-01 · Tự động sinh mã giảm giá

Nhánh `feat/voucher-auto-code` bắt đầu từ `origin/main` tại `677369f`.

Admin gửi form `/admin/vouchers/new` với UUID do backend cấp. MariaDB dùng UPSERT trên một hàng InnoDB cho từng ngày `Asia/Ho_Chi_Minh`. Voucher, phạm vi, UUID và bộ đếm được lưu trong cùng giao dịch. Rollback trả lại số đang cấp. Gửi lại UUID đã lưu đi qua redirect và giữ nguyên dữ liệu, kể cả khi voucher tương ứng đã được xóa. Một số đã cấp thành công không được cấp lại. Trường mã trên form sửa lấy từ database và ở chế độ chỉ đọc.

V15 cung cấp hàm định dạng và các sequence toàn cục. V16 bổ sung sequence khách hàng và thanh toán. V17 mở rộng chiến dịch và sao lưu, trong đó chiến dịch có thể tham chiếu voucher. V18 thêm hai bảng InnoDB và dùng lại hàm định dạng V15 cùng unique `uq_phieu_giam_gia_01` của V1. Nếu một mã cũ đã chiếm số đang cấp, hệ thống giữ mã cũ và lấy số kế tiếp. Các tệp Flyway V1–V17 giữ nguyên checksum. [Migration V18](../../src/main/resources/db/migration/V18__ma_phieu_giam_gia_tu_dong.sql)

## Tệp triển khai

- [AdminPhieuGiamGia_Controller](../../src/main/java/com/beautyshop/controller/admin/AdminPhieuGiamGia_Controller.java), [PhieuGiamGia_Form](../../src/main/java/com/beautyshop/dto/PhieuGiamGia_Form.java) và [form.html](../../src/main/resources/templates/admin/voucher/form.html) cấp UUID, hiển thị mã đã lưu và giữ redirect sau POST.
- [PhieuGiamGia_Service](../../src/main/java/com/beautyshop/service/PhieuGiamGia_Service.java) và [PhieuGiamGia_Repository](../../src/main/java/com/beautyshop/repository/PhieuGiamGia_Repository.java) quản lý giao dịch lưu, khóa theo ngày, gửi lại và câu lệnh cập nhật voucher.

## Kiểm chứng

MariaDB 11.4.14 chạy trên Docker với schema QA mới, chỉ lắng nghe trên loopback. Test dùng MockMvc cho form và Spring JDBC trên MariaDB cho lưu, checkout và Flyway. SMTP trong nhóm hồi quy chiến dịch dùng relay giả lập trên loopback.

| Phạm vi | Kết quả đã kiểm chứng |
| --- | --- |
| Cấp số và chuyển ngày | Lần lượt `GG01122031-00001`, `00002`, `00003` sau khi xóa số 2. Qua 00:00 giờ Việt Nam nhận `GG02122031-00001`. Mốc 99.999 tiếp tục thành `100000`. |
| Đồng thời và gửi lại | Hai Admin gửi đồng thời ba POST với hai UUID và chỉ hai voucher được tạo. Refresh theo redirect giữ nguyên số bản ghi. Gửi lại UUID sau khi xóa giữ voucher ở trạng thái đã xóa. |
| Validation và rollback | Dữ liệu không hợp lệ hiện lại form. Rollback sau khi đã cấp mã giải phóng cả số và UUID để yêu cầu thành công tiếp theo dùng số đó. |
| Sửa, xóa và trùng mã cũ | Form sửa hiển thị readonly, tham số POST tự chèn không đổi mã. Mã cũ có dạng GG vẫn áp dụng được. Quản trị cấp số kế tiếp khi gặp mã đã chiếm. |
| Nâng cấp và checkout | V17 → V18 giữ `DEMO10`, lượt `CONSUMED`, tiền giảm và tổng trên đơn. Database chặn mã trùng. Checkout COD dùng mã tự sinh, chốt một đơn cho voucher còn một lượt và giữ đúng tổng 505.000 ₫ khi có thêm voucher vận chuyển. |

- `mvn test` có 293 ca đạt và 192 ca bỏ qua theo điều kiện môi trường. `mvn -DskipTests package` đóng gói JAR thành công. Hai lệnh dùng cache Maven cục bộ. [Kết quả Maven](../qa/VOUCHER-01/maven.txt)
- `powershell.exe -NoProfile -File docs/qa/VOUCHER-01/run-mariadb.ps1 -MavenRepo <cache>` khởi tạo MariaDB QA riêng rồi dừng container sau khi chạy. 28 ca tích hợp và 18 ca Flyway đạt, không có ca bỏ qua. [Script](../qa/VOUCHER-01/run-mariadb.ps1) · [Kết quả MariaDB](../qa/VOUCHER-01/mariadb.txt) · [Kết quả Flyway](../qa/VOUCHER-01/migration.txt)
