# AI-KNOWLEDGE-UX-02 — Trường kiến thức bị chặn

Modal liệt kê các trường bị chặn ở đầu danh sách, với tên sản phẩm, SKU, tên trường và nguyên nhân lấy từ `blocked_reason` do server render. Nếu ô kiểm chứng bị vô hiệu hóa mà thiếu lý do, giao diện báo ô đang bị khóa. Thẻ tương ứng có viền, biểu tượng, nhãn chữ và lý do. Nội dung và nguồn vẫn xem được.

“Chỉ hiển thị trường bị chặn” và “Hiển thị tất cả” thay đổi các thẻ nhìn thấy. Nút “Đi đến trường này” chuyển focus vào tiêu đề thẻ, cuộn vùng nội dung modal và làm nổi bật thẻ. “Bỏ chọn N trường bị chặn” đóng modal, cập nhật checkbox và đưa focus về số đếm. Thao tác này chỉ đổi lựa chọn trên trang. Các trường còn lại chưa kiểm chứng vẫn cần xác nhận nguồn. Bộ đếm phân biệt trường bị chặn với trường hợp lệ chưa kiểm chứng.

Các thay đổi giao diện nằm trong `knowledge.html`, `ai-knowledge.js` và `ai-knowledge.css`. Kiểm thử DOM mở rộng trong `docs/qa/AI-KNOWLEDGE-UX-01/selection.test.cjs`. Backend và trang xác nhận cuối giữ nguyên. Kiểm thử ghi chỉ dùng schema QA.

JavaScript 14/14 PASS trong mô phỏng DOM, gồm 50 trường hợp lệ, 50 có 2 hoặc 10 trường bị chặn, tất cả bị chặn, một trường bị chặn, lọc qua lại, điều hướng, bỏ chọn và thống kê. JS syntax và `git diff --check` PASS. Visual QA 1440/768/390px NOT RUN vì không có browser kết nối. Chưa có ảnh hoặc kết quả đo layout thật.

Git không tạo được `.git/index.lock` do quyền ghi. Kiểm tra trước và sau đều không thấy lock tồn tại. Thay đổi UX-01 và UX-02 nằm trong repository hiện tại. PR #44 vẫn mở ở trạng thái Draft và trỏ tới `452aa46342c322238e789a88f7f903f37316e27d`. Script publish của UX-01 đã bổ sung đường dẫn UX-02 để chạy khi Git có quyền ghi.

Bằng chứng nằm tại `docs/qa/AI-KNOWLEDGE-UX-02/`.

Java 21.0.13 và Maven 3.9.11: 370 PASS, 221 SKIPPED, 0 FAIL/ERROR. Package PASS. Ca MariaDB kiểm luồng APPROVE/REJECT, trường bị chặn và bộ lọc/phân trang.
