# 05-AI-CHATBOX — Trợ lý nổi và thẻ sản phẩm

Nhánh `feat/ai-chatbox-product-cards` xuất phát đúng commit 04 `2081bab8aef712380a1e273a3449a9c53cf11ef3`. Không có migration mới. SHA triển khai có thể tra bằng `git log -1 -- docs/reviews/05-AI-CHATBOX.md`.

Popup và trang đầy đủ dùng GET/POST /chat, CSRF session và cùng fragment trả lời Thymeleaf. Popup giữ hội thoại trong DOM của trang, không truyền định danh lịch sử. Giá, ảnh, đường dẫn, tồn và SKU do backend cung cấp. Nút thêm giỏ dùng POST /cart/items ở Guest/Customer. Nút mở trợ lý nằm trong luồng trang ở giỏ, checkout và chi tiết sản phẩm để tránh che nút giao dịch.

| Kiểm tra | Kết quả |
|---|---|
| TuVan_ControllerTest và OpenAiRagTest | PASS 6 |
| mvn -B test | PASS 301, FAIL 0, ERROR 0, SKIPPED 204 |
| mvn -B -DskipTests package, node --check, git diff --check | PASS |
| Chrome Guest/Customer/Admin, AI disabled | PASS cả ba, quyền hiển thị nút thêm giỏ đúng theo role |
| Catalog SQL thật trên MariaDB 12.2 riêng | PASS sản phẩm 1, biến thể 1, FIXTURE-A, giá 100.000 ₫, còn hàng; link chi tiết và ảnh trả HTTP 200. SKU ngừng bán có giá 1 ₫ bị loại |
| Sản phẩm thiếu ảnh | PASS hiển thị ảnh dự phòng cho sản phẩm 2 |
| Chrome 320, 360, 390, 768, 1280, 1440 px | PASS kiểm tràn chiều ngang trong panel |
| Mở bằng Enter, Esc và phục hồi focus | PASS |
| Mất mạng rồi kết nối lại | PASS hiển thị thử lại và nhận lại thẻ |
| Trang /chat đầy đủ | PASS cùng dữ liệu catalog fixture |
| API trả phí, manual screen reader, tải production | SKIPPED |

Lượt browser đầu gặp race do script kiểm focus trước khi trang mới tải xong. Lượt sau chờ document hoàn tất rồi xác minh cả ba role. Đã chỉnh độ tương phản link và nút trên card từ ảnh chụp mobile. Chưa đo timeout đầu cuối của widget trên kết nối chậm thật. Ảnh thật từ Chrome ở `docs/ui/screenshots/05-AI-CHATBOX/`. Script, kết quả Maven và JSON ở `docs/qa/05-AI-CHATBOX/`. Ảnh catalog trong bài thử là asset trong repo được tham chiếu qua URL lưu ở SKU fixture. Không có PR.

## Bàn giao các nhánh

- 01 RETURN `4c07a8bb7b1b85a49868fe8979d8110fcefc0298`, 02 REFUND `ce041775b668be31b1d8741d459785c4548d848f`. Git xác nhận quan hệ tổ tiên.
- Fetch từ checkout REFUND sạch cho origin/main `074c0406b56561ba3ca8c78b82abb378172397dc`.
- 03 `feat/reorder-price-guard` tại `bf21476b9a217f6d83a24158743b32cfdf3e2cec`. 03 và 04 được tạo độc lập từ origin/main. 05 kế thừa 04.
- Hai thư mục untracked ở checkout gốc vẫn hiện như snapshot ban đầu. Xem `root-status.txt` và `worktrees-before-commit.txt` trong thư mục QA.
