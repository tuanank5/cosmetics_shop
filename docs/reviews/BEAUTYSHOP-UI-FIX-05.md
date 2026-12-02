# BEAUTYSHOP-UI-FIX-05

## Bàn giao

- Nhánh `feat/ui-fix-05` từ `origin/main` tại `03896a4`.
- Commit triển khai `5ff0fa09e57d42320361d87f255a0233c45886c8`.
- Draft PR [#50](https://github.com/tuanank5/cosmetics_shop/pull/50) vào `main`..

## Thay đổi

| Khu vực | Trước | Sau |
|---|---|---|
| Hỗ trợ đổi hàng | Hộp thư chỉ tìm mã và chỉ truy vấn bảng cuộc hội thoại. Hồ sơ mở trực tiếp có thể biến mất khỏi danh sách. | Hộp thư hai cột hiển thị khách hàng, mã, trạng thái, số chưa đọc, tin cuối và giờ cập nhật. Tìm theo tên hoặc mã, lọc theo trạng thái và mở trực tiếp. Hồ sơ chưa có cuộc, cuộc rỗng và cuộc có tin nhắn có trạng thái riêng. Trên mobile có nút về hộp thư. |
| Đổi trả Admin | Thông tin hồ sơ, sản phẩm, chứng cứ và kiểm định nằm trong các dòng chữ rời. | Header hồ sơ, bảng thông tin, bảng sản phẩm với SKU đặt hàng, bằng chứng, tiến trình giờ Việt Nam, người thực hiện và khu vực thao tác riêng. |
| Đổi trả Customer | Dùng chung nội dung dày với Admin, liên hệ nằm trên các dòng riêng. | Dùng chung khung bảng, có trạng thái và số lượng khách cần theo dõi. Hai nút liên hệ nằm cùng nhóm. Các bảng rộng cuộn trong vùng riêng. |
| Chat AI | Textarea dùng cùng dữ liệu hiển thị với bubble, nên câu hỏi xuất hiện lại sau khi xử lý. Form bắt đầu mới thiếu căn chỉnh. | Chỉ bubble lấy câu hỏi đã gửi. Composer rỗng khi được chấp nhận, giữ bản nháp khi validation hoặc giới hạn lượt từ chối. Câu hỏi bị bộ lọc nội dung chặn vẫn theo quy tắc riêng tư hiện hành. Gợi ý, nút bắt đầu mới và composer có vị trí riêng. |
| Checkout | Mã vận chuyển thủ công tồn tại ở biểu mẫu báo giá, form đặt đơn và bộ xử lý JavaScript. | Giữ ba chế độ ưu đãi. Mã hàng có thể chọn hoặc gõ, nút áp dụng cùng hàng. Mã vận chuyển tự động được lấy từ báo giá lưu trong session. Tổng kết thể hiện tiền hàng, phí giao và từng khoản giảm. |

## Tệp sửa

- Hộp thư trong `HoTro_Controller.java`, `HoTro_Service.java`, `support/room.html`, `support.js` và `support.css`.
- Đổi trả trong `DoiTra_Repository.java`, `return/detail.html`, `return-detail.css` và fragment `fragments/head.html`.
- Chat AI trong `TuVan_Controller.java`, `chat/index.html`, `chat.js` và CSS theo phạm vi trang.
- Checkout trong `Checkout_Controller.java`, `Checkout_Form.java`, `Analytics_Web_Config.java`, `order/checkout.html`, `checkout.js` và `reference-pages.css`.
- Hồi quy trong `CheckoutPagesTest.java`, `TuVan_ControllerTest.java`, `KiemDinhDoiTra_MariaDb_Test.java`, `Momo_MariaDb_Test.java` và `docs/qa/UI-REDESIGN-01/checkout.test.mjs`.

## Nghiệp vụ đã kiểm tra

- Inbox truy vấn hồ sơ đổi hàng và trạng thái liên hệ hiện hành. API tin nhắn tiếp tục dùng kiểm tra phiên, quyền sở hữu, CSRF, cursor, dấu đã đọc và khoá idempotency hiện có. CHAT-01 tiếp tục hoạt động theo luồng riêng.
- Chi tiết đổi trả chỉ đọc. Biểu mẫu duyệt, từ chối, bổ sung, nhận, kiểm định, đối chiếu, điều chỉnh và đóng hồ sơ giữ route, điều kiện trạng thái và mã thao tác. Điều chỉnh tồn dùng hộp thoại xác nhận chung. Số lượng kiểm định chỉ hiển thị khi hồ sơ có dữ liệu nhận theo dòng. Quyền truy cập bằng chứng giữ ở endpoint hiện có.
- Checkout vẫn dùng phí giao, ngưỡng miễn phí, chọn ưu đãi tự động và kiểm lại báo giá trong transaction. Mã vận chuyển đến từ giá trị server đã xác nhận. Ca MVC gửi tham số giả để xác minh thao tác đặt đơn dùng giá trị server. Các ca MoMo chọn cả hai ưu đãi qua AUTO và vẫn kiểm tra lượt giữ, IPN và đối soát.
- Chat giữ context, reset, card sản phẩm và nguồn đã xác minh. RAG kiểm thử bằng provider HTTP mô phỏng. Browser chat dùng fallback của ứng dụng QA.

## Kết quả kiểm thử

| Kiểm tra | PASS | FAIL | ERROR | SKIPPED | NOT RUN |
|---|---:|---:|---:|---:|---:|
| Maven toàn bộ với Java 21 (`mvn -B test`) | 367 | 0 | 0 | 264 | 0 |
| Hồi quy MariaDB 11.4 mới, gồm Thymeleaf và luồng COD/MoMo | 73 | 0 | 0 | 4 | 0 |
| `mvn -B -DskipTests -Dmaven.jar.forceCreation=true package` | 1 | 0 | 0 | 0 | 0 |
| DOM checkout (`node --test`) | 5 | 0 | 0 | 0 | 0 |
| Cú pháp JavaScript của ba trang và kịch bản Edge | 4 | 0 | 0 | 0 | 0 |
| Edge tại 1440, 768 và 390 px | 47 | 0 | 0 | 0 | 0 |
| `git diff --check` | 1 | 0 | 0 | 0 | 0 |
| Phạm vi bổ sung bên dưới | 0 | 0 | 0 | 0 | 4 |

Edge mở trang thật với ứng dụng QA, kiểm tra tràn trang, căn hàng voucher, chuyển inbox/phòng trên mobile và lỗi JavaScript. Các ca tương tác xác nhận kết nối WebSocket, gửi một lần dù gọi gửi hai lần, tải lại vẫn có tin, Admin thấy đúng tin và chat AI xóa bản nháp khi thành công.

## Bằng chứng và phạm vi chưa chạy

- [Kịch bản Edge](../qa/BEAUTYSHOP-UI-FIX-05/browser.mjs) và [kết quả](../qa/BEAUTYSHOP-UI-FIX-05/browser.json).
- [Ảnh sau thay đổi](../ui/screenshots/BEAUTYSHOP-UI-FIX-05/) là ảnh từ tài khoản và dữ liệu tổng hợp QA. Phần trước thay đổi được mô tả trong bảng đối chiếu.
- Log Maven cục bộ nằm trong `docs/qa/BEAUTYSHOP-UI-FIX-05/`. Ca MariaDB chạy trên container và schema QA riêng. Flyway migration và cơ sở dữ liệu demo giữ nguyên.
- NOT RUN gồm ảnh trước thay đổi, OpenAI live, kiểm tra bàn phím thủ công toàn bộ trang và bộ kiểm thử lịch sử MongoDB độc lập cần `mongod.exe` cùng `mongosh.exe`. Hồi quy mặc định có các ca đơn vị về lưu, đọc và giới hạn lịch sử.
