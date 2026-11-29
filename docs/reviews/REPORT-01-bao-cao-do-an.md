# REPORT-01 · Báo cáo đồ án BeautyShop

Biên soạn trên main tại 38fb1ca cộng working tree AUTH-03 ngày 26/11/2026. Tài liệu nằm trong [docs/report](../report/README.md). Các thay đổi đang có được bảo toàn. Truy vấn MariaDB chỉ đọc metadata.

Maven với Java 21 đạt 243 ca, bỏ qua 62, không có thất bại/lỗi. Package thành công. App local trả HTTP 200 ở 8 trang công khai và Chrome headless tạo 8 ảnh. Trình duyệt tích hợp chưa có phiên kết nối. Lượt Chrome sandbox không tạo ảnh, lượt quyền ngoài sandbox thành công. Bằng chứng tại [docs/qa/REPORT-01](../qa/REPORT-01/) và [docs/ui/screenshots/REPORT-01](../ui/screenshots/REPORT-01/).

Hai mẫu gốc chưa tìm thấy qua tên quy chuẩn, tên gốc hoặc lịch sử Git. Đề cương, phép ánh xạ và định dạng theo thông tin người dùng đã ghi. [Điểm cần bổ sung](../report/DIEM_CAN_BO_SUNG.md)

Kiểm cấu trúc DOCX thành công, gồm A4, lề, font, Heading 4, ba field danh mục, 147 bảng và 101 hình. Render DOCX qua LibreOffice bị chặn vì thiếu soffice; Word COM kẹt khi mở và phân trang. PDF được tạo độc lập từ cùng Markdown, có 169 trang A4. Đã raster hóa toàn bộ PDF và rà trực quan chín trang đại diện. [Kiểm cấu trúc](../qa/REPORT-01/report-structure.json) · [Kiểm PDF](../qa/REPORT-01/pdf-layout.json)
