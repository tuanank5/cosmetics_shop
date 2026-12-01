# 03-REORDER — Mua lại theo giá hiện hành

Nhánh `feat/reorder-price-guard`, baseline sau fetch `074c0406b56561ba3ca8c78b82abb378172397dc`. Commit triển khai tra bằng `git log -1 -- docs/reviews/03-REORDER.md`. Không có migration. V21 thuộc nhánh RETURN. Git xác nhận RETURN 4c07a8bb là tổ tiên REFUND ce041775. Checkout gốc trên main còn hai thư mục untracked theo bàn giao.

POST mua lại dùng hợp đồng ownership, CSRF, HMAC và biên nhận có sẵn. Kết quả bổ sung giá snapshot, giá bán và mức thay đổi theo SKU. Checkout lưu một báo giá trong phiên trong 10 phút. POST tiêu thụ mã một lần và so sánh lại giá, lượng, tồn, voucher và phí trong giao dịch dưới khóa trước khi ghi đơn. Báo giá mới hơn trong tab khác thay báo giá cũ.

| Kiểm chứng | Kết quả |
|---|---|
| Maven trên JDK mặc định 17 | ERROR, compiler yêu cầu Java 21 |
| Suite trước cập nhật test cho contract mới | FAIL, 9 assertion theo contract cũ |
| MuaLaiTest và CheckoutPagesTest, JDK 21 | PASS 36 |
| DonHangCOD_MariaDb_Test với container MariaDB 11.4.13 riêng | PASS 14, gồm 250.000 → 290.000 và 210.000, chặn POST cũ, xác nhận lại, đối chiếu snapshot hai đơn |
| mvn -B test | PASS 300, FAIL 0, ERROR 0, SKIPPED 204 |
| mvn -B -DskipTests package | PASS |
| Chrome, HTTP loopback và fixture MariaDB riêng | PASS mua lại, chênh +40.000 ₫, mã báo giá tại checkout, kiểm tràn ngang tại 320/768/1920 px |
| git diff --check | PASS |

Bằng chứng tại `docs/qa/03-REORDER/` và `docs/ui/screenshots/03-REORDER/`. Chưa xác minh thủ công bàn phím và zoom 200%. Smoke trình duyệt dùng MariaDB 12.2 cục bộ cách ly, suite tích hợp dùng 11.4.13. Không có PR.
