# CHƯƠNG 5. KHỞI NGHIỆP

## 5.1 Ý tưởng và vấn đề khách hàng

Ý tưởng vận hành một website bán mỹ phẩm trực tiếp, trong đó khách xem các biến thể, biết khả năng đặt và kiểm tra được tình trạng đơn. Vấn đề mà nhóm muốn xử lý là sự thiếu nhất quán giữa nội dung sản phẩm, tồn thực tế và thông tin sau bán. Đây là giả thuyết xuất phát từ thiết kế bài toán, chưa có dữ liệu khảo sát hay phỏng vấn để suy rộng.

## 5.2 Khách hàng mục tiêu và giá trị cung cấp

Khách hàng mục tiêu giả định là người mua cần so sánh hãng, dung tích, thành phần và mức giá trước khi đặt. Giá trị dự kiến là chọn đúng SKU, biết tổng tiền trước khi xác nhận, theo dõi đơn và gửi đổi trả theo điều kiện rõ ràng. Cửa hàng được hỗ trợ về catalog, tồn theo SKU, xử lý đơn và tổng hợp thu tiền. Khả năng tư vấn được giới hạn ở thông tin có nguồn và phạm vi trình bày trên website.

## 5.3 Mô hình kinh doanh và nguồn thu

Mô hình phù hợp với code hiện tại là nhà bán lẻ một cửa hàng, tự chịu trách nhiệm nguồn hàng và bán cho khách cuối. Nguồn thu giả định đến từ hàng hóa đã giao và đã thu tiền. Một sản phẩm phần mềm cho nhiều cửa hàng cần cơ chế cài đặt, hỗ trợ và/hoặc tách dữ liệu theo khách hàng. Mô hình sàn còn cần đăng ký người bán, kiểm duyệt theo seller và quyết toán. Hai lựa chọn này là mô hình khác, nằm ngoài phạm vi triển khai hiện hành.

## 5.4 Kênh tiếp cận và cách vận hành

Kênh giả định gồm trang danh mục, tìm kiếm tự nhiên và liên kết đến trang sản phẩm từ kênh của cửa hàng. Admin cập nhật nguồn gốc, hình ảnh có quyền, giá, tồn và thông tin sản phẩm; người phụ trách xác nhận đơn, chuẩn bị hàng, thống nhất mốc giao/thu và rà soát đổi trả. Nếu mở thử nghiệm, cần đo tỷ lệ từ xem SKU đến đặt đơn, tỷ lệ giao thành công và nguyên nhân hủy trên dữ liệu thu thập có mục đích rõ.

## 5.5 Nguồn lực, chi phí và đánh giá khả thi

Để lập kế hoạch một tháng, đặt đơn vị là đồng/tháng. Chi phí vận hành dự kiến bằng hosting + DB/backup + tên miền phân bổ theo tháng + nhân sự vận hành + hỗ trợ cố định. Biên đóng góp một đơn bằng số tiền đã thu trừ giá vốn, phí giao cửa hàng chịu, phí thanh toán và chi phí hoàn dự kiến. Điểm hòa vốn minh họa bằng chi phí cố định tháng chia biên đóng góp trung bình dương mỗi đơn. Các biến này chưa có đầu vào kiểm chứng nên chưa đưa tổng tiền hoặc dự báo doanh thu.

Khả thi kỹ thuật bước đầu dựa trên luồng COD đã được thử trong fixture. Khả thi thương mại cần dữ liệu về giá vốn, thời gian vận hành, giao hàng, pháp lý và quyền đối với catalog và hình ảnh.

## 5.6 Rủi ro và lộ trình phát triển

Thử nghiệm phạm vi hẹp với danh mục có hồ sơ quyền sử dụng và chính sách hậu mãi cụ thể. Dùng kết quả giao/thu và phản hồi để quyết định mở rộng nguồn hàng. Chuẩn bị phương án xử lý thiếu tồn, hoàn COD/thanh toán, sao lưu và phục hồi, gián đoạn mail hoặc Mongo, cũng như các câu hỏi vượt phạm vi tư vấn. Mở thanh toán điện tử và AI sau khi xác minh hạ tầng và các tiêu chí ở mục 4.3.
