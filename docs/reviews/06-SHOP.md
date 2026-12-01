# 06-SHOP — Chính sách và liên hệ

Nhánh `feat/shop-policies-contact-widget` từ `074c0406b56561ba3ca8c78b82abb378172397dc`. Không có migration.

Hotline và Zalo dùng số 0345749384. Facebook, Instagram, Messenger và địa chỉ lấy từ cấu hình owner. Nội dung chính sách ở chế độ chờ duyệt. Cờ `SHOP_POLICIES_APPROVED=true` mở bốn trang trên prod sau khi duyệt. Cờ preview giới hạn ở dev/test và giữ noindex/no-store. Widget nằm ở góc đối diện trợ lý AI và nằm trong luồng trang chi tiết sản phẩm.

- Maven test PASS 301, FAIL 0, ERROR 0, SKIPPED 203. Package và Git diff check PASS.
- HTTP profile prod trên fixture riêng với cờ mô phỏng duyệt PASS cho bốn trang và footer. Việc bật cờ trong fixture chỉ xác nhận đường publish.
- Chrome 320/390/768/1440 PASS hiển thị, kích thước panel, Escape và trả focus. Script dùng click dự phòng khi CDP không phát sinh click qua Enter.
- SKIPPED kiểm tra nhấp ra các nền tảng live, zoom 200% và công bố chính sách thật. Owner cần duyệt nội dung và cung cấp liên kết xã hội, địa chỉ chính thức nếu muốn hiển thị.

Bằng chứng `docs/qa/06-SHOP/` và `docs/ui/screenshots/06-SHOP/`.
