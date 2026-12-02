# VOUCHER-05 — Chọn ưu đãi tại checkout

## Phạm vi

- Branch `feat/voucher05-best-discount` dựa trên `origin/main` tại `447c74a`, đã chứa DATA-AI-01. Git fetch cuối kiểm tra V28 chưa có trên main. `AGENTS.md` có sửa cục bộ và nằm ngoài commit.
- Checkout có ba chế độ **Tự chọn ưu đãi tốt nhất**, **Không sử dụng** và **Chọn hoặc nhập mã**. Hai ô gợi ý riêng cho hàng và vận chuyển vẫn nhận mã khách tự nhập. Danh sách ghi loại, mức giảm dự kiến, điều kiện và hạn.
- Thuật toán thử cả lựa chọn bỏ slot. Với mỗi phương án hàng, service phân bổ giảm hàng rồi tính phí giao và kiểm điều kiện vận chuyển trên tiền hàng sau phân bổ. Tổng thấp hơn thắng. Khi bằng nhau, ưu tiên không áp dụng nếu không tiết kiệm và giữ thứ tự ID ổn định. Gợi ý vận chuyển có thể phụ thuộc mã hàng đi kèm.
- Giới hạn 128 ứng viên hoạt động đủ điều kiện sơ bộ trước khi tính các cặp. Vượt giới hạn, chế độ tự chọn yêu cầu khách chuyển chế độ. Quota tổng và theo khách tiếp tục gồm lượt giữ và đã dùng. Schema hiện hành không có ngân sách tiền riêng cho voucher.
- Migration [V28](../../../src/main/resources/db/migration/V28__cho_phep_goi_y_phieu_giam_gia.sql) thêm cờ gợi ý. Admin chủ động bật cho mã được phép hiển thị. Mã cũ mặc định dùng theo cách nhập riêng. Truy vấn gợi ý lọc đối tượng Customer trước khi đưa mã vào báo giá.
- Phiên lưu hai mã đã báo giá qua hợp đồng `BaoGiaXacNhan`. Đặt đơn kiểm lại giá, tồn, quyền và quota của hai mã trong transaction COD/MoMo hiện hành. Mã thủ công được giữ khi báo giá lại. Giỏ hàng và dữ liệu demo nằm ngoài phạm vi.

## Kết quả

| Trạng thái | Kiểm tra | Kết quả |
| --- | --- | --- |
| PASS | Java 21, `mvn -B test` | 329 đạt, 222 bỏ qua theo điều kiện, 0 lỗi |
| PASS | `mvn -B -DskipTests package` | Đóng gói JAR thành công |
| PASS | MariaDB 11.4 trống, voucher, COD và MoMo mock | 33 đạt. Bao gồm V28, tối ưu hai slot, phần trăm có trần, min-spend sau phân bổ, phạm vi hàng, mã riêng, mã khách khác, quota, lượt cuối đồng thời, báo giá cũ, rollback và release. Lần chạy lại trên fixture đã có dữ liệu báo trùng khóa của các ca dùng mã cố định. Kết quả chốt lấy từ schema trống. |
| PASS | Hồi quy hoàn tiền trên MariaDB fixture | 15 đạt, 1 bỏ qua theo cấu hình. Fixture chứng từ dùng schema riêng `refund_evidence`. |
| PASS | Chrome 1440px và 390px | 15 kiểm tra. Giá auto 485.000 ₫, đổi chế độ bằng bàn phím, giữ mã riêng khi nhập tay và quay lại auto khi chọn rõ. [Kết quả trình duyệt](browser-smoke.json) |
| SKIPPED | MoMo live và dữ liệu demo dùng chung | Kiểm thử thanh toán dùng mock và fixture riêng. |

Ảnh Chrome gồm [checkout 1440px](../../ui/screenshots/VOUCHER-05/checkout-1440.webp) và [checkout 390px](../../ui/screenshots/VOUCHER-05/checkout-390.webp).
