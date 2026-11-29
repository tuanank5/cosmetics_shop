# 11-REFUND · Hoàn toàn phần và xác minh COD

**IN_PROGRESS · 10/19 DONE ở cấp dự án.** Owner giữ REFUND-3 A, REFUND-13 A+B và chốt REFUND-14 A điều chỉnh. Candidate ở `target/refund-11`, branch `feat/full-refund`, baseline `da8fed1590cc6945ece32bed47eaccc1ad99f3b0`. Xác minh thực chi mặc định tắt cho tới khi nghiệm thu. [Quyết định owner](../DECISIONS.md#refund--quyết-định-owner-ngày-29112026)

## Luồng đã triển khai

- V12 ghi một nghĩa vụ toàn phần cho đúng attempt. Ràng buộc DB gắn cổng và số tiền vào attempt, giữ yêu cầu và idempotency key duy nhất. V13 thêm ngày thực chi và ràng buộc mã chứng từ duy nhất. V1–V12 giữ nguyên. [V12](../../src/main/resources/db/migration/V12__so_hoan_tien.sql) · [V13](../../src/main/resources/db/migration/V13__chung_tu_hoan_cod.sql)
- Admin xem dữ liệu đã xác nhận theo các kiện và hồ sơ hợp lệ. Bao phủ tính đủ bán, đã mở và hỏng đúng SKU theo từng dòng, chỉ trong hồ sơ đúng chủ và được tạo trong cửa sổ bảy ngày kể từ giao thành công. Cách ly khác hoặc chưa nhận chưa đủ bao phủ. Khi đủ toàn đơn, POST kiểm lại dưới khóa đơn và tạo PENDING bằng toàn số thực thu, gồm phí giao thực trả sau voucher SHIP. Khi thiếu, giao diện hướng Admin xử lý đổi hàng hoặc hỗ trợ.
- COD chưa thu tiếp tục dùng hủy. Theo dõi COD đã thu độc lập và nghĩa vụ MoMo đến muộn của Payment vẫn có thể tạo PENDING theo điều kiện hiện hành. Vùng Admin dùng SSR/PRG và CSRF. Customer đọc trạng thái giới hạn theo đúng chủ đơn. MoMo chưa có adapter thực thi refund hoặc query refund. Nguồn MoMo mock vẫn có nhãn mô phỏng và không được xác minh thực chi.
- Admin đang hiệu lực có thể bấm **Đối chiếu chứng từ COD** nếu tính năng đã được mở và khoản hoàn đang PENDING. Cùng Admin có thể lập và xác minh. Gửi lặp sau khi đã xác minh trả kết quả đã lưu. Xác minh không gọi hệ thống chuyển tiền. [Ảnh kiểm đủ hàng](../ui/screenshots/REFUND/preview-return.png) · [Ảnh trạng thái trên fixture](../ui/screenshots/REFUND/preview-cod.png)
- Ghi kết quả xác minh và audit `REFUND_COD_VERIFY` cùng transaction. Kiểm tra thất bại ghi mã lý do cố định và giữ PENDING. Ledger, hàng trả, tồn, thanh toán gốc và lượt voucher được tách riêng. Việc xác minh giữ nguyên số lượng kho và lượt HÀNG/SHIP đã dùng. KPI P20 tiếp tục dựa vào số thực thu theo hợp đồng hiện có.

## Nguồn chứng từ COD

`REFUND_COD_VERIFICATION_ENABLED` mặc định `false`. Chỉ mở sau khi owner nghiệm thu nguồn ở môi trường triển khai. Ứng dụng chỉ đọc quan hệ `refund_evidence.chung_tu_thuc_chi_cod` từ schema riêng. Đơn vị quản lý nguồn kiểm soát việc cấp dữ liệu và DDL/DML ở schema này. Tài khoản kết nối ứng dụng chỉ nhận quyền SELECT trên quan hệ được cấp. Migration ứng dụng không tạo, ghi hoặc nạp dữ liệu vào nguồn. Không có màn nhập chứng từ vào ledger hay API đăng ký chứng từ.

| Trường nguồn | Giá trị cần đối chiếu |
|---|---|
| `ma_yeu_cau_hoan`, `ma_lan_thanh_toan` | Đúng mã yêu cầu và attempt ban đầu. Mỗi yêu cầu có đúng một dòng chứng cứ. |
| `ma_nguoi_nhan` | Mã Customer của đơn, do nguồn độc lập đối chiếu người nhận thực tế. |
| `so_tien`, `tien_te` | Số tiền hoàn đúng toàn khoản và `VND`. |
| `trang_thai`, `nguon`, `ngay_thuc_chi` | `PAID_FINAL`, `INDEPENDENT`, mốc UTC thực chi hợp lệ và không trong tương lai. Nguồn chỉ cấp `PAID_FINAL` khi kết quả đã chốt và bất biến. |
| `ma_chung_tu` | Mã ổn định, duy nhất trên nguồn và không chứa dữ liệu ngân hàng. Chuẩn hóa chữ hoa theo allowlist trước khi cấp cho ứng dụng. |

Đơn và ledger được khóa cùng đường xử lý tiền để tránh tranh chấp với hủy, xác nhận thanh toán và RETURN. Unique mã chứng từ phân xử khi hai yêu cầu ở hai đơn cố dùng cùng chứng từ. Với sai số tiền, sai định danh, nguồn mock, trạng thái chưa cuối, thiếu hoặc trùng dòng, timeout hoặc nguồn lỗi, khoản hoàn tiếp tục PENDING. Đọc nguồn có giới hạn hai giây. Chứng từ thử chỉ có trong schema fixture loopback. [Kế hoạch QA](../qa/REFUND/test-plan.md)

## Kiểm chứng và bàn giao

JDK 21 ghi 271 PASS và 164 SKIP trong Maven mặc định, 77 PASS và 1 SKIP trong MariaDB gồm WebKit, 2 PASS KPI và 2 PASS migration. Tổng 352 PASS, 0 FAIL và 165 SKIP. Maven package và Hibernate validate đạt. Migration kiểm fresh V1→V13 và nâng V11 qua V12 có dữ liệu PENDING lên V13. [Kết quả và số lượt](../qa/REFUND/verification.json) · [Manifest](../qa/REFUND/source.json)

Lượt tích hợp đầu có hai ca xác minh sát thời điểm ghi chứng từ trả PENDING. Đã chuyển phép đối chiếu thời gian sang UTC của cùng MariaDB và kiểm thêm chứng từ có mốc trong tương lai. [Log lượt đầu](../qa/REFUND/integration-cod-first.txt)

Nghiệm thu bằng chứng thật, CI của candidate, UAT owner và MoMo Sandbox refund/query còn mở. Giữ công tắc tắt khi chưa nghiệm thu. Đường phát lệnh chi không có trong candidate. Checkout riêng đã được đối chiếu với baseline. Chưa commit, push hoặc merge.
