# Đánh giá độ phức tạp so với nghiệp vụ

## Rút gọn được ở phạm vi cục bộ

**O1 · OVERENGINEERED ở bước chuẩn bị truy vấn vector.** `src/main/java/com/beautyshop/service/ChiMucVector_Repository.java:79–90` gọi `vector(embedding)` hai lần trên cùng đối tượng để bind hai tham số của cùng truy vấn. Mỗi lần kiểm 1.536 phần tử rồi tạo một chuỗi. Phép so khoảng cách trong WHERE và thứ tự ORDER BY có hai mục đích riêng. Chỉ cần validate và serialize một lần, sau đó bind cùng chuỗi ở cả hai vị trí.

| Trước | Nếu phê duyệt | Tiêu chí nghiệm thu |
|---|---|---|
| 2 lượt kiểm chiều/phần tử và 2 lần Arrays.toString mỗi lần search | 1 lần chuyển đổi, 2 tham số JDBC, cùng câu SQL và ngưỡng 0,45 | So kết quả và thứ tự top-6 trên cùng fixture, vẫn từ chối sai chiều, NaN và infinity. Chạy `src/test/java/com/beautyshop/service/VectorMariaDbTest.java:30–44`. |

Lợi ích là bớt một phép chuyển đổi cho mỗi lượt tìm. Chưa có số đo latency end-to-end. Rủi ro thấp nếu binding giữ thứ tự; tránh viết lại biểu thức SQL khi chưa có EXPLAIN và phép đo trên MariaDB hỗ trợ VECTOR.

**O2 · UNCERTAIN về lợi ích hợp nhất scheduler.** `service/DonLichSuTuVan_Job.java:20,35–39` tự quản một ScheduledExecutorService, trong khi bốn job khác dùng @Scheduled. Timer có start/stop riêng, giới hạn batch và điều kiện kích hoạt theo ledger. `payment/MomoReconciliation_Job.java:12` hiện bật scheduling cho cả ứng dụng. Tập trung hóa việc bật lịch có thể làm rõ ownership; dùng chung thread với cleanup Mongo chậm có thể trì hoãn thanh toán, thư và backup. Chỉ cân nhắc nếu đo được độ trễ hoặc có nhu cầu đổi lifecycle. File liên quan gồm hai class trên và cấu hình Spring scheduling. Phép thử cần cover history bật/tắt, Mongo timeout, shutdown, job đối soát vẫn chạy đúng nhịp và không tạo hai worker. Kế hoạch hiện tại giữ nguyên scheduler.

## Thiết kế nhìn phức tạp nhưng có bằng chứng phải giữ

| Quy trình | Chi phí thiết kế đang mua được điều gì? | Điểm kiểm chứng |
|---|---|---|
| Checkout đồng thời | Transaction bao phủ giỏ, SKU, voucher, chứng từ COD và snapshot. Sai thứ tự khóa hoặc chia transaction có thể tạo đơn mà chưa trừ tồn. | `service/DonHang_Service.java:62–83,132`, `repository/GioHang_Repository.java:35–45,85`, `docs/design/03-order-payment-inventory.md`. |
| MoMo và hoàn | Giữ tồn trước giao tiếp cổng, đối soát giao dịch chưa rõ, chống IPN lặp. Sổ hoàn tách số đã thu khỏi yêu cầu và ngày thực chi. | `controller/Momo_Controller.java:33,104`, `service/ThanhToanMomo_Service.java:75–82`, `payment/MomoReconciliation_Job.java:26`, V12–V13. |
| Đổi trả V11/V21 | V11 lưu kiện, dòng nhận, kết quả kiểm, nhập kho và lệnh đóng. V21 thêm loại yêu cầu cho hồ sơ mới, chứng cứ và nhật ký điều chỉnh. Hồ sơ cũ vẫn tiếp tục được xử lý theo thiết kế khi tạo. | `service/KiemDinhDoiTra_Service.java:98,120,259,298,338`, `docs/DECISIONS.md` mục RETURN ngày 02/12. |
| Hỗ trợ thời gian thực | Filter của session và quyền đọc đúng hồ sơ dùng cả khi truy cập lại hoặc nhận message. Mã gửi chống retry và con trỏ đọc có mục đích riêng. | `config/HoTroSocket_Config.java:44–60`, `service/HoTro_Service.java:37–56`, `V23__tro_chuyen_ho_tro.sql:1–30`. |
| Mongo lịch sử AI | Dựng trước tối đa 32 slot và publish bằng so phiên bản cho phép xử lý crash và xóa trong khi đang ghi. Lọc hạn từng tin và ledger chống phục hồi tin đã xóa. | `repository/LichSuTuVan_Store.java:109–116,136–176,218–229`; `scripts/ai-history/reconcile-restore.js`; quyết định AI-HISTORY trong `docs/DECISIONS.md`. |
| Backup và thư | Hai hàng điều phối độc lập dùng khóa DB cho các worker khác nhau. Ghép chúng sẽ tạo tranh chấp giữa hai loại tải. Việc tạo archive và kiểm restore cần tiếp tục độc lập. | `backup/QuanLySaoLuu_Service.java:53,83`, `service/GuiThuQuangCao_Worker.java:69`, `scripts/backup/archive.py:124–133`, `scripts/backup/verify_restore.py:9–20`. |
| JPA và JDBC cùng tồn tại | JPA xử lý catalog, tài khoản và quan hệ. JDBC dùng SQL động cho phạm vi voucher, snapshot, khóa và báo cáo. Số lượng repository không chứng minh cần đổi toàn hệ thống sang một cơ chế. | `model/SanPham.java:9,35,39`, `repository/PhieuGiamGia_Repository.java:268–303`, `repository/ThongKe_Repository.java:242`. |
| AI mặc định tắt, FAQ fallback, nhiều provider | Có điểm vào theo cấu hình, vector có điều kiện MariaDB. Quyết định 04-AI giữ Ollama cho fixture và cho phép OpenAI khi bật. Quyết định tính năng P1 khác với việc tìm mã chết. | `ai/OllamaRag_Config.java:22`, `ai/OpenAiRag_Config.java:27`, `service/ChiMucVector_Repository.java:24–34`, `src/main/resources/application.properties`. |

Đường dẫn Java rút gọn tính từ `src/main/java/com/beautyshop/`. Không có đề xuất thay đổi hợp đồng security, HTTP, thanh toán, giao dịch hoặc kiểm soát tồn trong kiểm toán này.
