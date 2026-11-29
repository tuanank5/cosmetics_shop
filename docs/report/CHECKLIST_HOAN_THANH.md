# Checklist hoàn thành báo cáo

- [x] Rà workspace và lịch sử Git, ghi nhánh/commit/working tree, giữ thay đổi có sẵn.
- [x] Dùng README, SRS, Business Rules, ERD, quyết định, cấu hình, Java, templates, migrations, test và báo cáo nghiệm thu làm nguồn.
- [x] Có mục đầu, Chương 1–5, tài liệu tham khảo và phụ lục. Mục 4.2 dùng “Hạn chế của đồ án”. Hai mục phần cứng/phần mềm dùng Heading 4.
- [x] Có 22 FR, 7 NFR, 41 đặc tả UC, 36 mô tả màn hình, 57 tình huống kiểm thử và ma trận truy vết.
- [x] Có 91 sơ đồ SVG với bản PNG, gồm hai sơ đồ mỗi UC. DOCX có 101 hình nếu tính cả 10 ảnh ứng dụng.
- [x] Đối chiếu 25 bảng MariaDB bằng metadata cấu trúc và lịch sử Flyway của schema local. Tách bảng lịch sử đánh giá khỏi collection đang dùng.
- [x] Chạy suite Maven với Java 21 và đóng gói. Tách số thực thi mới, kết quả checkpoint, fixture, mô phỏng và điều kiện ngoài môi trường.
- [x] Mở 8 trang local bằng Chrome headless, xác minh HTTP 200 và ảnh. Ghi nguồn riêng cho 2 ảnh checkpoint.
- [x] Kiểm cấu trúc file DOCX, khổ A4, lề, font, heading, danh mục dạng field và nhúng hình. Script kiểm định đối chiếu mã/ảnh với Markdown.
- [x] Xuất PDF từ cùng nguồn Markdown qua ReportLab, có mục lục và danh mục hình/bảng phân trang. PDF và DOCX được dàn trang bằng hai công cụ.
- [x] Raster hóa PDF đủ 169 trang bằng Poppler. Kiểm tra tự động không phát hiện trang trắng, mực sát mép hoặc lỗi mục lục. Kiểm tra trực quan các trang đại diện gồm bìa, danh mục, bảng, sơ đồ và ảnh. Xem [pdf-layout.json](../qa/REPORT-01/pdf-layout.json).
- [ ] Phân trang DOCX và cập nhật field trong Word. COM bị treo khi thử, LibreOffice không có trên máy chạy. DOCX vẫn có nội dung danh mục tạm thời và field để Word cập nhật. QA PDF kiểm bản dàn trang riêng.
- [ ] Nhận hai tài liệu gốc và đối chiếu định dạng mẫu. Hoàn tất thông tin bìa và bổ sung ảnh cần thiết theo danh sách.

Bằng chứng mã, cấu trúc, kiểm thử và ảnh tại [REPORT-01](../qa/REPORT-01/). Xem [điểm cần bổ sung](DIEM_CAN_BO_SUNG.md).
