# UI-USER-01 · Chi tiết tài khoản Admin

Trang `/admin/users/{id}` dùng lại bố cục, bảng và badge của khu vực Admin. Header hiển thị họ tên, mã khách hàng và trạng thái hoạt động. Hai bảng tóm tắt dùng vai trò thực tế của hồ sơ và chỉ báo xác minh email, thiết lập mật khẩu và liên kết Google/GitHub. Mã khách hàng, tên và email thiếu hoặc rỗng hiển thị “Chưa có thông tin”.

Lịch sử khóa/mở hiển thị thời điểm UTC, mã Admin, lý do, kết quả gửi thư và số lần gửi thử. Mã correlation nằm trong mục “Mã đối chiếu” có thể mở theo từng dòng. Card đặt lại mật khẩu giải thích tác động của liên kết mới và dùng hộp thoại xác nhận chung. Nút gửi có mặt khi `duDieuKien` đúng. Điều hướng và form giữ giá trị tìm kiếm, trạng thái, vai trò, trang và mốc quay lại hàng đã chọn.

## Thay đổi

- `AdminBaoMatTaiKhoan_Controller.java` chuyển vai trò và trạng thái từ projection hiện có sang model. Vai trò và trạng thái của tài khoản được truyền riêng với bộ lọc danh sách.
- `templates/admin/user/detail.html` và `static/css/admin.css` hiển thị bố cục, bảng, dữ liệu trống và card đặt lại mật khẩu.
- `AdminBaoMatTaiKhoanPagesTest.java` kiểm tra HTML render, trường thiếu, tham số điều hướng, quyền Admin và CSRF.

## Kiểm chứng

| Lệnh hoặc môi trường | Kết quả |
| --- | --- |
| `mvn -B -Dtest=AdminBaoMatTaiKhoanPagesTest test` | 3 đạt |
| `mvn -B test` với JDK 21 | 296 đạt, 201 bỏ qua theo điều kiện, 0 lỗi |
| `mvn -B -DskipTests package` | Đóng gói thành công |
| `P01_MARIADB_TEST=true` và `mvn -B -Dtest=XacThucDaPhuongThuc_MariaDb_Test,DocView_MariaDb_Test test` | 11 đạt trên MariaDB 11.4 riêng, Flyway đến V20. Kiểm tra luồng reset với mail mô phỏng và xác nhận HTML chỉ nhận các trường cần hiển thị. |
| Chrome headless với profile dev và dữ liệu MariaDB tổng hợp | 375, 768 và 1440 px đều vừa chiều rộng trang. Bảng lịch sử cuộn trong khung ở 375 px và hiển thị đủ cột ở hai kích thước còn lại. Mã đối chiếu mở được. Hộp thoại xác nhận mở và hủy được ở cả ba kích thước. |
| `git diff --check` | Đạt |

Kiểm thử trình duyệt dùng tài khoản và lịch sử tổng hợp. Lần kiểm tra Chrome hủy ở bước xác nhận. Gửi thư thật và OAuth nhà cung cấp thật nằm ngoài phạm vi kiểm chứng.

## Bằng chứng

- [Kết quả responsive](../qa/UI-USER-01/responsive.json) và [script Chrome](../qa/UI-USER-01/kiem-tra-responsive.mjs).
- Ảnh Chrome [375 px](../ui/screenshots/UI-USER-01/chi-tiet-375.png), [768 px](../ui/screenshots/UI-USER-01/chi-tiet-768.png) và [1440 px](../ui/screenshots/UI-USER-01/chi-tiet-1440.png).
