# UI-02 accordion · Nghiệm thu trình duyệt

**NOT RUN**: kết nối Chrome trả `Browser is not available: chrome`. Checklist này không phải kết quả kiểm thử. Không có screenshot mới.

Chuẩn bị từ gốc repo: chạy `powershell -NoProfile -ExecutionPolicy Bypass -File docs/qa/UI-02-accordion/verify-maven.ps1`, sau đó `powershell -NoProfile -ExecutionPolicy Bypass -File docs/qa/UI-02-accordion/preview-dev.ps1`. Preview ở `http://127.0.0.1:18090`, cần `.env` trỏ demo V16 hiện hành. Kết nối Chrome tại **Settings → Computer use**. Dừng instance preview khi xong.

- `/products`, desktop 1440 × 900 và 1920 × 1080: hover lần lượt ba panel. Card rộng từ 192 px có accordion trong viewport từ 1024 px, chuột fine; panel đang hover rộng hơn, focus bàn phím ưu tiên hơn hover. Khi rời chuột, panel đã chọn bằng radio trở lại mở. Ảnh không méo, không tràn khung, shadow/viền không bị cắt, tên/giá/badge vẫn rõ.
- Home: kiểm chương 05 trong carousel, “Được yêu thích nhất” và “Tất cả sản phẩm”. Các radio của cùng sản phẩm ở các mục khác nhau phải độc lập. Card hẹp dùng ảnh chính + ba nút chọn. Chuyển chương không cắt card hoặc focus vào slide inert.
- Từ catalog và cả ba khu home, mở “Xem sản phẩm” rồi quay lại bằng link nguồn và nút Back. Hash phải tới đầu toàn card, không chỉ phần tên nằm dưới ảnh. Giữ bộ lọc/trang/sort hiện hành.
- Một ảnh: chọn “Toàn ảnh”, “Cắt giữa”, “Cắt phải”; nguồn ảnh giống nhau, nhãn “3 khung cắt từ cùng một ảnh” luôn rõ. Không mô tả đây là ba góc chụp.
- Hai ảnh: tìm Vanicream; hai panel đầu là ảnh 4 oz và 16 oz, panel cuối ghi “Cắt ảnh 1”. Caption “2 ảnh biến thể · 1 khung cắt”. Xem ảnh 16 oz không tự đổi biến thể mua. Truy cập chi tiết để chọn SKU khi mua.
- Tablet 768 × 1024, mobile 390 × 844, 360 × 800, 341 × 800 và 320 × 800 với touch emulation: tap ba nút chọn có vùng cao 44 px, ảnh chính đổi đúng, không có trạng thái chỉ dùng được qua hover. Không tràn viewport, không kéo giãn sản phẩm. Kiểm zoom 200%.
- Tab vào nhóm radio, dùng các phím mũi tên/Space để chọn ảnh. Focus outline phải hiện ở label, thứ tự tiếp theo tới link chi tiết và nút yêu thích. Swiper hiện có guard bỏ qua INPUT; cần xác minh thực tế phím mũi tên đổi ảnh không chuyển chương.
- Bật giảm chuyển động và đổi preference ngay khi đang hover: không có transition nâng/zoom/mở panel, các radio vẫn đổi được lựa chọn. Kiểm cả khi JavaScript tắt: radio native và link/form SSR vẫn dùng được.
- Chặn ảnh một nguồn khi load: không còn panel hỏng có thể focus; placeholder hiện. Nếu nhóm đang focus, focus chuyển tới link chi tiết. Tên, giá, trạng thái và yêu thích vẫn thao tác được. Kiểm riêng preview video tùy chọn nếu có nguồn video hợp lệ.
- Customer đã đăng nhập: lưu/bỏ yêu thích ở catalog/home và `/account/wishlist`; thêm giỏ sản phẩm một SKU, chọn SKU cho sản phẩm nhiều biến thể và kiểm sản phẩm hết hàng. Không ghi thông tin tài khoản vào ảnh QA.

Các kiểm tra ảnh 1/2/3 bằng DTO/MVC fixture đã có trong Maven; đây không thay thế render của Chrome. Demo thật chỉ có trường hợp 1 hoặc 2 ảnh khác URL trên một sản phẩm. Ảnh chọn lọc sau nghiệm thu lưu tại `docs/ui/screenshots/UI-02-accordion/`, tối đa khoảng 10 ảnh PNG/WebP nén.
