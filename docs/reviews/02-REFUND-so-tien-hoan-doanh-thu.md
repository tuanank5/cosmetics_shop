# 02-REFUND · Đối soát thu và hoàn tiền

Nhánh `feat/refund-ledger-net-revenue` kế thừa 01-RETURN tại `4c07a8bb7b1b85a49868fe8979d8110fcefc0298`. Sử dụng sổ hoàn tiền và ràng buộc giao dịch hiện có. Phase 02 không thêm migration. Migration mới nhất trên nhánh là V21 của phase 01.

Dashboard tách tiền thu, hoàn đã chi, chờ hoàn và thực thu ròng theo ngày, tháng và phương thức. Tiền thu được ghi nhận ở ngày thu, hoàn thành công ở ngày chi. Giao dịch giả lập được loại khỏi số tiền thực. Thống kê doanh số SKU giữ cách tính riêng. Trang đơn hàng quản trị hiển thị bút toán và tham chiếu chứng từ. Khách xem trạng thái trong phạm vi đơn của mình.

| Giao dịch QA trong kỳ | Đã thu (đ) | Đã hoàn (đ) | Ròng (đ) |
|---|---:|---:|---:|
| Thu thành công | 999.000 | 0 | 999.000 |
| Đang chờ hoàn | 999.000 | 0 | 999.000 |
| Hoàn thành công | 999.000 | 999.000 | 0 |
| Hoàn thất bại | 999.000 | 0 | 999.000 |

Kịch bản khác kỳ cho kết quả ròng tháng thu +999.000 đồng và tháng hoàn −999.000 đồng. Trên fixture đã hoàn cùng ngày, bộ lọc cũ trả về 0 đồng tiền thu. Đối chiếu trực tiếp bằng [SQL](../qa/02-REFUND/doi-chieu.sql) và [kết quả MariaDB](../qa/02-REFUND/doi-chieu.tsv).

## Kiểm chứng

- `mvn -B test` có 507 test, 300 đạt, 207 bỏ qua theo điều kiện chạy, 0 lỗi. [Log tổng hợp](../qa/02-REFUND/test.txt).
- `mvn -B -DskipTests package` thành công. [Kết quả đóng gói](../qa/02-REFUND/package.txt).
- Trên schema MariaDB QA riêng, 16 test hoàn tiền và 2 test thống kê đều đạt. Bộ test kiểm tra xử lý lặp, hai yêu cầu đồng thời, rollback, chứng từ sai, COD chưa thu, hàng trả chưa đủ, ghi thu và hoàn khác kỳ. [Log tích hợp](../qa/02-REFUND/mariadb.txt).
- WebKit chạy qua HTTP với tài khoản QA để kiểm tra chi tiết đơn Admin, giới hạn hiển thị chứng từ cho khách và bảng dòng tiền. [Ảnh 320 px](../ui/screenshots/02-REFUND/dong-tien-320.png), [768 px](../ui/screenshots/02-REFUND/dong-tien-768.png), [1920 px](../ui/screenshots/02-REFUND/dong-tien-1920.png).

Nguồn chứng từ COD và giao dịch MoMo bên ngoài là `BLOCKED_EXTERNAL` cho nghiệm thu thực tế. Kết quả trên dùng fixture, không chuyển tiền thật. Bộ tích hợp chạy lại có phạm vi hoàn tiền và thống kê. Chưa nghiệm thu toàn bộ các test tích hợp khác hoặc zoom trình duyệt 200%.
