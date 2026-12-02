# Chuyển thời gian nghiệp vụ sang giờ Việt Nam

Từ V34, các cột thời gian nghiệp vụ kiểu `DATETIME` trong MariaDB dùng giờ Việt Nam. Migration tăng các mốc UTC lịch sử thêm 7 giờ, giữ phần microsecond và giá trị NULL. Thời hạn tương đối, mã nghiệp vụ đã cấp, giá và tồn kho được giữ nguyên. Các mốc hiệu lực thông báo đã lưu theo giờ Việt Nam được giữ nguyên.

Lọc đơn, nhật ký và dashboard dùng ngày Việt Nam. Admin nhập giờ hiệu lực voucher trực tiếp theo giờ Việt Nam. Giao diện hiển thị theo cùng múi giờ và đã bỏ các chú thích giờ UTC. MongoDB vẫn lưu các mốc tuyệt đối để so sánh và hết hạn chính xác. Nguồn chứng từ hoàn tiền và bảng cấp phép dọn audit có hợp đồng UTC riêng. Thời điểm thực chi được đổi sang giờ Việt Nam khi ghi vào sổ hoàn tiền.

## Triển khai

Chụp bản sao lưu trước khi nâng cấp và dừng các tiến trình ghi trong lúc chạy V34 và chuyển sang bản ứng dụng mới. V34 chuyển dữ liệu theo quy ước UTC của schema cũ. Các cột cũ dùng mặc định `CURRENT_TIMESTAMP` cần được đối chiếu nếu database từng chạy với múi giờ khác UTC hoặc từng nhập dữ liệu lưu sẵn theo giờ Việt Nam. Khi đó cần chuẩn hóa riêng các bản ghi đó trước khi nâng cấp. Nếu phục hồi về phiên bản cũ, dùng cặp ứng dụng và snapshot tương ứng.

V34 được phát triển trên `main` đã có V27. Khi tích hợp các nhánh có migration riêng, rà lại các cột và biểu thức sinh thời gian mới trước khi chạy V34 trên schema tích hợp.

## Kiểm thử

| Kiểm tra | Kết quả |
| --- | --- |
| Java 21 và Maven | PASS. `mvn -B test` phát hiện 550 test, 328 chạy, 222 bỏ qua và 0 lỗi. `mvn -B -DskipTests package` tạo JAR thành công. |
| MariaDB 11.4 và MongoDB 7.0 | PASS. 96 test được phát hiện, 92 chạy, 4 bỏ qua và 0 lỗi. Gồm lọc đơn theo ngày, cấp mã, audit, đặt lại mật khẩu, COD, MoMo mô phỏng, hoàn tiền, đổi trả, voucher, thông báo và RAG. |
| Flyway V27 → V34 | PASS. Mốc 17:30:00.123456 được chuyển sang 00:30:00.123456 hôm sau, hạn 15 phút và mã đã cấp được giữ. Giá trị mặc định tiếp tục ghi giờ Việt Nam khi session MariaDB đặt múi giờ −04:00. |
| Edge 1440px và 390px | PASS. Trình duyệt đặt múi giờ Los Angeles vẫn hiển thị giờ hiệu lực voucher 00:30 ngày 01/12/2026. Thuộc tính HTML xác nhận offset +07:00. [Desktop](../../ui/screenshots/VN-TIME/voucher-1440.png) và [mobile](../../ui/screenshots/VN-TIME/voucher-390.png). |
| Dịch vụ bên ngoài và dữ liệu đang vận hành | SKIPPED. Kiểm thử dùng database QA riêng và mô phỏng dịch vụ ngoài. |
