# PR50-RESOLVE · TIME-02 và UI-FIX-05

PR hiện có [#50](https://github.com/tuanank5/cosmetics_shop/pull/50) dùng branch feat/ui-fix-05. Main khi ghép là 6b79538a9249893f2831725516933399f10940b8. HEAD tính năng ban đầu 19148e0d35c248c1dc7a6e15a0b779b40c0d08ed. Merge commit xử lý conflict là a8a2acef7f8f35723a07b5ad7ec09411cf20309e, có cả hai HEAD làm parent. PR tiếp tục mở để owner nghiệm thu.

## Hai file conflict

Trong src/main/resources/templates/order/checkout.html, giữ nút Chọn mã, bố cục ô voucher, báo giá và tổng thanh toán từ UI-FIX-05. Hạn voucher dùng gioVietNam.utc(v.hetHan). UI tiếp tục dùng AUTO/MANUAL/NONE, không có input ship. Controller lấy mã vận chuyển từ báo giá server.

Trong src/main/resources/templates/return/detail.html, giữ nguyên bố cục bảng thông tin hồ sơ, sản phẩm, bằng chứng và tiến trình của UI-FIX-05. Phép so sánh tự động với HEAD tính năng xác nhận toàn bộ template giống bản UI-FIX-05 sau ba thay thế formatter ở lucNhan/lucKiem/lucChot. Các form, route, CSRF, điều kiện trạng thái và phân biệt Admin/Customer giữ nguyên. Ba mốc trên dùng gioVietNam.utc. Timeline m.gioVietNam() và đợt nhận d.gioVietNam() gọi LanThanhToan_Dto.gioVietNam, vốn chuyển tiếp một lần tới formatter TIME-02. Không truyền kết quả đã đổi giờ vào formatter UTC lần nữa.

Các file khác trong merge đến từ main TIME-02. Manifest migration trùng main tới V33. Git không có entry unmerged và hai template không còn conflict markers.

## Kiểm chứng

- PASS Maven test Java 21. Phát hiện 635 ca, gồm 371 PASS, 0 FAIL, 0 ERROR và 264 SKIPPED. Trong đó có formatter, CheckoutPagesTest và render Thymeleaf.
- PASS Maven package và git diff --check.
- PASS MariaDB QA riêng pr50_qa, 45 PASS, 0 FAIL, 0 ERROR và 1 SKIPPED trong 46 ca. Gồm COD, giá và tồn, voucher AUTO/MANUAL/NONE, MoMo mock giữ/chốt/giải phóng, idempotency, đổi trả/kiểm định, quyền sở hữu và CSRF. Ca browser hook tùy chọn bị SKIPPED.
- PASS Node DOM checkout, 5 ca và 0 FAIL/SKIPPED.
- PASS Chrome riêng với schema pr50_ui. Customer thêm SKU vào giỏ, dùng Chọn mã, nhận báo giá hợp lệ và chuyển MANUAL. UTC 31/12/2030 21:29:55 hiển thị 01/01/2031 04:29:55. Kiểm checkout ở 1440 và 390 px, không có input ship và không tràn trang.
- PASS Chrome tạo yêu cầu đổi hàng, Admin duyệt và đi qua CONTACTED/RECEIVED/EXCHANGED/COMPLETED, Customer tải lại thấy hoàn tất. Bảng sản phẩm tồn tại ở cả hai giao diện, ảnh Admin 1440 và Customer 390. Mảng pageerror của cả hai phiên rỗng.
- NOT RUN dịch vụ MoMo/OpenAI live. Không dùng database demo cho fixture. QA schema và dữ liệu thử được giữ trong container riêng với database demo.

Lượt dựng fixture browser đầu có ERROR vì thiếu mã hiển thị đơn bắt buộc. Đã bổ sung vào script QA và dùng schema QA mới. Lượt browser đầu trên schema mới có FAIL vì innerText loại phần details đã đóng sau AJAX, khiến assertion không đọc được hạn voucher. Probe cuối dùng textContent để đối chiếu nội dung render và đạt. Mã ứng dụng không cần sửa cho hai lỗi fixture này. Log cũ được giữ cùng log cuối. Dòng nhãn RETURN WebKit trong log là nhãn của runner kế thừa. Browser thực tế dùng Playwright chromium với channel chrome.

[Bằng chứng](../qa/PR50-RESOLVE/) · [Ảnh kiểm thử](../ui/screenshots/PR50-RESOLVE/).
