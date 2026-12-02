# FIX-DATA-AI-FLAKY-TEST — Kiểm thử worker tư vấn

[Maven CI trên PR #40](https://github.com/tuanank5/cosmetics_shop/actions/runs/46932537270/job/143645075189) trả hai sản phẩm `OIL-1`, `OIL-2` tại assertion danh sách rỗng ở dòng 143. Hai worker trao việc qua `SynchronousQueue`. `Future.get()` có thể trả về trước khi worker quay lại chờ nhận việc, khiến tác vụ kế tiếp bị từ chối. Fallback đọc catalog hiện hành trước lúc mock model có cơ hội làm rỗng fixture. Probe cục bộ giữ hai worker ở thời điểm bàn giao và tái hiện đúng assertion với hai lần BUSY, không có timeout hay lỗi bên trong worker. Cơ chế này đã có ở baseline `origin/main` tại `447c74a`.

`TuVan_Service` cho phép truyền executor qua constructor nội bộ. Spring vẫn tạo pool hai worker với cùng hàng đợi trực tiếp, deadline và xử lý fallback. Từ chối tác vụ trên production vẫn có thể xảy ra khi pool chưa nhận được việc. Trong trường hợp đó fallback đọc và lọc catalog hiện hành, còn đường đã gọi model tiếp tục đọc lại tập ứng viên trước khi trả lời. Chẩn đoán xác nhận sự phụ thuộc vào lịch thread của fixture, chưa ghi nhận vi phạm fail-closed trên production.

`TuVanSemanticTest` chạy tác vụ bằng `FutureTask` ngay trong thread kiểm thử, giữ nguyên assertion danh sách rỗng và xác minh mock model được gọi. Ca riêng mô phỏng executor từ chối để kiểm fallback, chỉ số BUSY và xác nhận model/embedding chưa được gọi.

## Kiểm chứng

- PASS `mvn -B test`. Có 329 ca đạt, 221 ca bỏ qua theo cấu hình và 0 lỗi.
- PASS `mvn -B -DskipTests package`.
- PASS 250/250 vòng cho mỗi ca tồn kho đổi và worker bận. Mỗi vòng tạo fixture mới, gọi test nguyên vẹn và dọn executor.
- PASS `TuVanRag_MariaDb_Test` với schema MariaDB 11.4 riêng và provider HTTP mock. Có 5 ca đạt, gồm bão hòa hai worker thật, và 1 ca trình duyệt bỏ qua theo cấu hình.
- Log cục bộ ở `docs/qa/FIX-DATA-AI-FLAKY-TEST/`. Không dùng provider AI live.
