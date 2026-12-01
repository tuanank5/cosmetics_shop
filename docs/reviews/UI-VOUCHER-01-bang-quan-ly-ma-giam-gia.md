# UI-VOUCHER-01 · Bảng quản lý mã giảm giá

`/admin/vouchers` dùng bảng Admin semantic với tám cột. Phạm vi hiển thị theo slot Hàng hoặc Vận chuyển. Giá trị phần trăm, số tiền VNĐ, mức giảm tối đa và đơn tối thiểu dùng các giá trị đã lưu. Cột lượt hiển thị lượt đã dùng trên giới hạn tổng, kèm lượt đang giữ, lượt còn lại và giới hạn mỗi khách nếu có.

Cột hiệu lực ghi rõ UTC, cùng múi giờ với form chỉnh sửa. Trạng thái là Đang hiệu lực, Chưa bắt đầu, Đã hết hạn hoặc Đã tắt. Bảng dùng cùng quy ước biên thời gian với checkout, gồm thời điểm bắt đầu và kết thúc loại trừ. Bộ lọc `active` theo chế độ bật/tắt của voucher.

Liên kết tạo, sửa và form xóa giữ bộ lọc và trang nguồn. Liên kết tạo thông báo chuyển tiếp ID voucher. Xóa dùng hộp thoại xác nhận chung, CSRF và kiểm tra quyền hiện có. Hàng có lượt đã dùng hoặc đang giữ không hiển thị nút xóa. Backend tiếp tục chặn xóa voucher có tham chiếu, kể cả khi bộ đếm hiện tại bằng 0. Mã áp dụng lấy trực tiếp từ dữ liệu, gồm cả mã cũ và mã sinh theo VOUCHER-01.

## Tệp thay đổi

- `templates/admin/voucher/list.html` thay danh sách bằng bảng và bổ sung xác nhận xóa.
- `static/css/admin.css` giới hạn bố cục bảng và thao tác trong trang voucher.
- `AdminPhieuGiamGia_Controller.java` truyền một mốc giờ UTC cho mỗi lần render.
- `AdminPhieuGiamGiaPagesTest.java` và `PhieuGiamGia_MariaDb_Test.java` kiểm tra HTML, phân quyền, tham số điều hướng và hồi quy voucher.

## Kiểm chứng

| Lệnh hoặc môi trường | Kết quả |
| --- | --- |
| `mvn -B -ntp -Dtest=AdminPhieuGiamGiaPagesTest test` | 4 đạt. Bao phủ Thymeleaf, trạng thái, tiền, mã cũ và mã tự động, điều hướng, quyền Admin và CSRF. |
| `mvn -B -ntp test` với JDK 21 | 300 đạt, 201 bỏ qua theo điều kiện, 0 lỗi. |
| `mvn -B -ntp -DskipTests package` | Đóng gói thành công. |
| `P01_MARIADB_TEST=true` và `mvn -B -ntp -Dtest=PhieuGiamGia_MariaDb_Test,ThongBaoKhuyenMai_MariaDb_Test test` | 14 đạt, 1 bài trình duyệt chiến dịch bỏ qua do thiếu `NOTIFY_BROWSER_SCRIPT`. Schema MariaDB 11.4 riêng khởi tạo qua Flyway V1–V20. |
| Chrome headless với profile dev | 375, 768 và 1440 px đều vừa chiều rộng trang. Bảng cuộn nội bộ ở 375 và 768 px. Các điều khiển thao tác không chồng lên nhau và cao tối thiểu 44 px. Xác nhận xóa nhận đúng mã và thao tác hủy giữ nguyên hàng. |

Kiểm tra Chrome dùng Admin tổng hợp và bốn voucher thử nghiệm mã tiền tố `GG01122099`. Trình duyệt dừng ở bước hủy xác nhận. Xóa hợp lệ và chặn CSRF được kiểm tra trong MVC và MariaDB. Gửi thông báo tới người nhận thật nằm ngoài lần kiểm chứng này.

## Bằng chứng

- [JSON responsive](../qa/UI-VOUCHER-01/responsive.json) và [script Chrome](../qa/UI-VOUCHER-01/kiem-tra-responsive.mjs). Script nhận `VOUCHER_QA_BASE`, `VOUCHER_QA_CHROME` và `VOUCHER_QA_ADMIN_PASSWORD` từ môi trường. Tài khoản thử nghiệm là `voucher-ui-admin@example.invalid`.
- Ảnh [375 px](../ui/screenshots/UI-VOUCHER-01/voucher-375.png), [cột thao tác 375 px](../ui/screenshots/UI-VOUCHER-01/voucher-375-thao-tac.png), [768 px](../ui/screenshots/UI-VOUCHER-01/voucher-768.png) và [1440 px](../ui/screenshots/UI-VOUCHER-01/voucher-1440.png).
