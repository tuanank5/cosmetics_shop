# 01 RETURN · Đổi hàng và trả toàn bộ

Baseline 074c040 trên nhánh feat/return-simplified-evidence. V21 thêm loại hồ sơ, metadata bằng chứng và nhật ký thao tác. Hồ sơ V11–V20 có loại NULL duy trì đường kiểm định cũ.

Đổi hàng có các bước duyệt, trao đổi, nhận, đổi và hoàn tất. Trả toàn bộ yêu cầu đủ lượng từng dòng, vẫn kiểm bảy ngày, DELIVERED và ownership. Luồng nhanh kiểm số lượng nhận cùng chứng từ; kiện nhiều tình trạng hoặc có sai lệch dùng phần kiểm định mở rộng. Lệnh điều chỉnh kho khóa SKU, có mã chống lặp, delta suy ra từ tồn trước/sau và lý do. Hành động nhận/đối chiếu của hồ sơ mới không tăng tồn. REFUND chỉ dùng kết quả trả toàn bộ hoặc kết quả legacy, giữ quy tắc tiền thực thu và chứng từ SUCCEEDED.

Tệp được kiểm phần mở rộng, signature, số lượng, dung lượng và hash; UUID ngoài webroot. Đọc qua route owner/Admin, quota được kiểm dưới khóa hồ sơ. Bổ sung khi chờ duyệt/cần bổ sung. Mặc định video 40 MiB, ảnh 2 MiB/ảnh, tối đa ba ảnh và một video. Thư mục mặc định runtime-private/return-evidence, owner cần cấu hình storage bền và chính sách lưu giữ khi vận hành.

Java 21. Maven mặc định 506 test, 300 đạt, 206 skipped. Build JAR đạt. MariaDB 11.4 riêng: 29 test, 28 đạt, 1 skipped (browser REFUND); fresh/upgrade Flyway, rollback, retry, legacy, ownership, lỗi/quota upload và đổi trả mới. WebKit desktop Admin/mobile Customer chạy qua HTTP loopback. Chưa nghiệm thu kiện vật lý, production storage hoặc dịch vụ hoàn tiền thật. [Kết quả](../qa/01-RETURN/).
