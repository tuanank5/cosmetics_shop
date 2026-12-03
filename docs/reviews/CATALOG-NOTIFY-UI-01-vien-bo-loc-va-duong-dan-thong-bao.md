# CATALOG-NOTIFY-UI-01 — Viền nút lọc và đường dẫn thông báo

- Nút “Xóa tất cả” trên `/products` có viền trắng khi bộ lọc hoặc kiểu sắp xếp đang áp dụng. Nút đưa khách về `/products`.
- Danh sách thông báo hiển thị `Trang chủ › Tài khoản › Thông báo` theo mẫu trang Đơn hàng. Trang chi tiết và cài đặt nhận email có thêm liên kết “Thông báo” để quay lại danh sách.

## Kiểm chứng

- Chrome kiểm tra viền trắng, thao tác xóa bộ lọc và trạng thái ẩn nút sau khi xóa ở 390 px và 1440 px. [Script Chrome](../qa/CATALOG-NOTIFY-UI-01/catalog.cjs)
- Test tích hợp `ThongBaoKhuyenMai_MariaDb_Test#thayDoiNguoiNhanVaQuyenDocHaiTab` đạt trên MariaDB riêng. Test xác minh thứ tự và đích các liên kết ở danh sách, trang chi tiết và trang cài đặt nhận email trong phiên Customer. [Kết quả](../qa/CATALOG-NOTIFY-UI-01/integration.txt)
- `mvn -DskipTests package` thành công với Java 21. Image Docker build thành công và container web cục bộ trên cổng `8081` đạt trạng thái healthy.
- `mvn test` ghi nhận 634 test, 263 bỏ qua và 1 thất bại. Test `GiaoDienPagesTest.footerKhachGanNhanDiaChiDemoVaChiTaoIframeKhiTuongTac` vẫn yêu cầu nhãn địa chỉ cũ trong footer đã có chỉnh sửa trước task.
- Log kiểm tra lưu tại `docs/qa/CATALOG-NOTIFY-UI-01/`.
