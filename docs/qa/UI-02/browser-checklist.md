# UI-02 · Kiểm tra trực quan còn mở

Trạng thái: **NOT RUN**. Browser runtime trả `Browser is not available: chrome`; danh sách trình duyệt kết nối là `[]`. Chưa có ảnh chụp hoặc kết quả render của UI-02. Kết nối Chrome qua **Settings → Computer use** để chạy checklist này.

Chuẩn bị từ gốc repository:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File docs/qa/UI-02/verify-maven.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File docs/qa/UI-02/preview-dev.ps1
```

Preview ở `http://127.0.0.1:18089`; cần `.env` hiện hành trỏ database demo V16. Lệnh preview chỉ chấp nhận schema demo đã ở V16, giữ Flyway bật và JPA validate, không seed. Dừng preview sau kiểm tra.

- Desktop Chrome 1440 × 900 và 1920 × 1080: mở `/`, chương 05, các mục sản phẩm bên dưới carousel, `/products` và `/products?q=Vanicream`. Rê chuột tại ảnh, tên, viền dưới và trái tim. Xác nhận nâng 4 px, ảnh zoom nhẹ trong khung, không rung ở cạnh, không che nhãn hoặc nội dung, không chồng card. Chuyển chương 04 → 05 → 06, kiểm đủ biên trên/dưới và shadow của card trong Swiper.
- Tablet 768 × 1024, mobile 390 × 844 và 360 × 800 với touch emulation: card không nâng/zoom khi chạm, nút yêu thích luôn hiện, nội dung và nút không tràn viewport. Kiểm xoay màn hình và zoom trình duyệt 200%.
- Bàn phím: Tab/Shift+Tab qua link card và nút yêu thích; có outline 3 px và trạng thái viền/tên, Enter mở đúng chi tiết, Enter/Space thực hiện đúng nút. Không nhảy vào chương carousel ẩn. Không lấy pointer hover làm bằng chứng cho `focus-visible`.
- Reduced motion: bật `prefers-reduced-motion: reduce`, reload; ảnh và card không transform, không transition; focus và hành động vẫn hoạt động. Đổi preference trong khi đang hover và kiểm trở về trạng thái tĩnh.
- Ảnh: chặn request một ảnh catalog và một ảnh wishlist rồi reload để kiểm fallback thực thi. Nhãn “Ảnh minh họa” giữ nguyên trong khung khi hover; ảnh không méo/mờ, badge tồn kho và giá không bị che.
- Customer đã đăng nhập: lưu/bỏ yêu thích tại catalog và `/account/wishlist`, kiểm phản hồi và số lượng. Sản phẩm một SKU còn hàng thêm đúng SKU; nhiều SKU mở chọn biến thể; hết hàng không thêm được. Kiểm bằng cả chuột, bàn phím và cảm ứng.
- Không JavaScript: reload catalog, dùng link card, form yêu thích và chọn SKU/giỏ theo SSR/PRG. Kiểm pagination, tìm kiếm và filter qua form.

Chỉ đánh dấu PASS sau khi chạy thật. HTTP QA chỉ chứng minh nội dung và contract server, không chứng minh layout, độ mượt, media query, focus hoặc chức năng JavaScript. Ảnh chọn lọc lưu tại `docs/ui/screenshots/UI-02/` (tối đa khoảng 10 ảnh, không chứa thông tin tài khoản cá nhân).
