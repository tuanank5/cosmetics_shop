# BEAUTYSHOP-TIME-02 · Hiển thị giờ Việt Nam

[PR #49](https://github.com/tuanank5/cosmetics_shop/pull/49) dùng nhánh hiện có `fix/vietnam-local-time`, trạng thái Draft. Commit triển khai `3a87bad1f45324ac0e98541fdb05928579f4fc7c` ghép HEAD cũ `f7d7235b9d6dc39d68207aafd084e32927552b67` với main `03896a4b38bf06213d6e84caee172284eb829366`. Checkout ban đầu trên main, sạch đối với file tracked, không có commit main chưa push hay merge/rebase/cherry-pick dở. Danh sách untracked trước khi chuyển nhánh và kết quả đối chiếu nằm trong [thư mục QA](../qa/BEAUTYSHOP-TIME-02/).

## Quyết định và Flyway

PR cũ cộng 7 giờ vào các DATETIME lịch sử, đổi mặc định của cột, trigger, writer, truy vấn và lịch chạy. Ca seed cũ của TIME-01 cho thấy một giá trị đã là 03:15 giờ Việt Nam thành 10:15. Owner xác nhận chỉ chuyển múi giờ ở tầng trình bày. Toàn bộ migration, repository, service nghiệp vụ, lịch chạy, seed và cấu hình Compose của PR hiện trùng main. Ba conflict tại verify-compose.sh, KienThucSanPham_Service.java và order/list.html được giải quyết theo quyết định mới. Script Compose và nghiệp vụ RAG giữ bản tích hợp main. Template danh sách đơn giữ đầy đủ logic main và dùng formatter cho nhánh Customer.

Đối chiếu lịch sử thật cho thấy hai fixture QA fi03_vn_seed và fi03_vn_time đã chạy V34 với checksum 1107788507. Cả hai vẫn được giữ nguyên. Main và fixture nghiệm thu dùng 30 migration tới V33. Tất cả bảng MariaDB, gồm đơn, payment, voucher, giữ kho, user, đổi trả, thông báo, chat, tracking, RAG và biên nhận import, giữ schema main. Lượt validate/migrate trên fixture V33 có bản ghi giờ lịch sử và voucher chỉ thực thi 0 migration. Hash dump toàn bộ dữ liệu và lịch sử Flyway trước/sau trùng khớp. [Lịch sử](../qa/BEAUTYSHOP-TIME-02/history.txt) · [Hash và validate](../qa/BEAUTYSHOP-TIME-02/flyway.txt)

Database từng chạy V34 cần được tách khỏi bản ứng dụng này. Nếu phải giữ dữ liệu đó, dùng snapshot trước V34 và đối chiếu các phát sinh sau snapshot hoặc lập mapping theo nguồn cho từng nhóm dữ liệu. Không bỏ qua Flyway validate, đổi checksum, chạy repair hoặc trừ 7 giờ hàng loạt. Không thực hiện thao tác ghi lên database demo.

## Hợp đồng hiển thị

| Nguồn và trường | Cách hiển thị và phạm vi |
| --- | --- |
| Đơn và payment · don_hang.ngay_tao, thời điểm tạo/thanh toán, giao hàng | Writer đặt đơn, giao hàng, COD và MoMo cùng fixture đơn dùng UTC. Danh sách và chi tiết đơn Customer, lịch sử payment, vận chuyển và chi tiết Admin trình bày giờ Việt Nam. Hàng dashboard đã được service đổi giờ giữ nguyên. |
| Voucher · bat_dau_luc, ket_thuc_luc | Hợp đồng P11 và so sánh hạn dùng theo UTC. Danh sách Admin và hạn tại checkout hiển thị giờ Việt Nam. Thuộc tính HTML datetime có hậu tố Z vẫn biểu diễn cùng thời điểm. Form nhập voucher và bộ lọc ngày audit tiếp tục ghi rõ UTC theo hợp đồng hiện hành. |
| Đổi trả, kiểm định và hoàn tiền | Timeline nhận, kiểm, chốt, thời gian tạo bút toán và thực chi dùng hợp đồng UTC của return/refund. Formatter dùng cho màn hình Customer và Admin. |
| Audit, hoạt động tài khoản, backup, notification | Thời gian audit, lịch sử trạng thái tài khoản, giờ tạo/log backup, gửi thông báo và lần đổi đồng ý email lấy từ writer UTC. Inbox, preference, nhật ký và chi tiết Admin hiển thị theo giờ Việt Nam. |
| Chat Customer/Admin, AI history và vận hành | HoTroChung_Service trả ISO có Z. JavaScript dùng Intl với Asia/Ho_Chi_Minh và giữ chuỗi thiếu offset ở dạng gốc. Chat đổi trả đã định dạng tại backend. Mongo createdAt và AI metrics là Instant. Ngày duyệt kiến thức và worker cap_nhat do writer UTC tạo. |
| Thời gian đã là giờ Việt Nam, ngày lịch | Kỳ thống kê, ngày nhóm tracking, ngày hết hạn minh họa, ngày đối chiếu nguồn và ngày nghiệp vụ của mã không dịch ngày. Giá trị thời gian hiển thị dashboard đã chuẩn hóa và khung hiệu lực marketing theo giờ địa phương giữ nguyên. |
| Nguồn chưa xác định | Không gán UTC chung cho mọi LocalDateTime. Điển hình là nguoi_dung.ngay_tao trong seed/import cũ có thể dùng giờ session MariaDB. Giá trị dạng đồng hồ hoặc chuỗi không rõ nguồn không tự cộng 7 giờ. Không thể suy ra múi giờ gốc của một DATETIME nhập tay từ chính giá trị đó. |

Email trạng thái tài khoản đã chuyển UTC sang giờ Việt Nam trong main. Đã rà soát biên nhận import, xuất dữ liệu, báo cáo và lịch sử giao dịch. Hợp đồng CSV/API hiện hành và dữ liệu máy đọc giữ nguyên. Formatter chỉ phục vụ hiển thị, không dùng để tính hạn voucher, TTL, giữ kho hoặc thời gian retry.

## Kiểm chứng

| Lệnh hoặc tình huống | Kết quả |
| --- | --- |
| mvn -B test | 371 PASS, 0 FAIL, 0 ERROR, 263 SKIPPED trong 634 ca. Bao gồm UTC qua nửa đêm/cuối tháng/cuối năm, Instant, offset +07, giá trị giờ địa phương, null, ngày lịch và nguồn chưa biết. |
| mvn -B -DskipTests package, git diff --check | PASS. Nhóm dashboard/analytics chạy riêng sau khi chuẩn hóa định dạng ngày lịch, 6 PASS. |
| MariaDB integration | 85 PASS, 0 FAIL, 0 ERROR, 3 SKIPPED. Đơn COD, MoMo mock, voucher, đổi trả, thông báo, Chat, xác thực, reset, tracking và Import Excel. Các browser smoke tùy chọn của đổi trả, notification và import bị SKIPPED trong lượt này. |
| RAG/knowledge/worker | 3 PASS trên schema riêng và provider mock. Kiểm tra worker độc lập xác nhận PENDING chạy ngay, RETRY tương lai chưa chạy, RETRY đến hạn được lấy và lịch thử lại còn 59 giây. |
| OTP | PASS qua EmailVerification_Service và Redis QA thật, email mock. TTL đọc được 299 giây, mã hết hạn bị từ chối. |
| Flyway | PASS validate, migrate và validate lại. Manifest main trùng cả 30 tên/version/checksum. |
| Chrome 1440 và 390 px | PASS với trình duyệt đặt America/Los_Angeles. Cùng bản ghi voucher UTC 02/12 21:29:55 hiển thị 03/12 04:29:55. UTC 31/12 20:15:00 hiển thị 01/01 năm kế tiếp 03:15:00. |
| Dịch vụ OpenAI/MoMo/SMTP thật, migrate demo, E2E trên mọi màn hình | NOT RUN. Phạm vi trình duyệt thực tế là danh sách voucher Admin. |

Lượt unit đầu có 1 FAIL vì assertion của màn hình tài khoản còn mong 09:30 UTC. Sau khi cập nhật assertion thành 16:30 giờ Việt Nam, suite đạt. Lượt dựng fixture đầu có ERROR ở quyền TRIGGER do dump QA mang theo DEFINER cũ. Đã tạo schema QA mới từ manifest main, kiểm toàn bộ checksum và thử lại thành công. Probe worker ban đầu có 1 FAIL do fixture coi PENDING là trạng thái có hạn chờ. SQL của main chỉ áp dụng hạn chờ cho RUNNING/RETRY/DISABLED. Probe cuối kiểm cả hai trạng thái theo hợp đồng đó.

[Bằng chứng QA](../qa/BEAUTYSHOP-TIME-02/) · [Ảnh 1440 px](../ui/screenshots/BEAUTYSHOP-TIME-02/voucher-1440.png) · [Ảnh 390 px](../ui/screenshots/BEAUTYSHOP-TIME-02/voucher-390.png)

## GitHub Actions

Trên commit triển khai 3a87bad, cả Maven CI và Docker team stack đều PASS cho sự kiện push và pull_request. Workflow Compose build ứng dụng, khởi động stack trên volume CI mới, kiểm Flyway/Hibernate, schema và seed trong môi trường CI cô lập. Commit kế tiếp chứa báo cáo và bằng chứng. Trạng thái CI theo HEAD hiện hành xem tại [Checks của PR #49](https://github.com/tuanank5/cosmetics_shop/pull/49/checks). [Maven CI trên mã triển khai](https://github.com/tuanank5/cosmetics_shop/actions/runs/46977460307) · [Compose trên mã triển khai](https://github.com/tuanank5/cosmetics_shop/actions/runs/46977460215).
