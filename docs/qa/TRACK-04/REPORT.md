# TRACK-04 — Phân tích truy cập first-party

Nhánh `feat/track04-user-analytics` bắt đầu từ `origin/main` tại `447c74a12c01c63722e222d9c5d14d0f4abe38ae`. Commit DATA-AI-01 `728810b` có trong baseline. Áp dụng hợp đồng nhánh được cung cấp cùng prompt.

## Phạm vi dữ liệu và quyền chọn

- Tắt đo lường mặc định. Khách và Customer có nút đồng ý hoặc từ chối và có thể thay đổi ở `/analytics/privacy` ngay cả khi chính sách cửa hàng chính chưa được công bố. Tùy chọn này tách khỏi đăng nhập, giỏ, thanh toán và hỗ trợ.
- Bảng analytics ghi UUID sự kiện, UTC, mã loại và nhóm trang đã định nghĩa, mã sản phẩm/biến thể khi cần, dấu băm lựa chọn và mã phiên theo cửa sổ 30 phút. Tìm kiếm chỉ ghi rằng thao tác xảy ra. Hệ thống không ghi nội dung tìm kiếm hoặc chat, địa chỉ IP, thông tin liên hệ hay ID tài khoản vào bảng analytics.
- Cookie first-party hết hạn sau 30 ngày. Khi rút lại đồng ý, xóa lựa chọn và sự kiện liên quan trong MariaDB. Worker kiểm tra lại lựa chọn dưới khóa trước khi ghi, nên các sự kiện đang chờ không được ghi lại sau khi thu hồi. Báo cáo loại sự kiện quá 30 ngày ngay cả khi job dọn đang tồn đọng.
- CSRF giữ nguyên. Endpoint ghi mở tiện ích chỉ nhận hai loại được ánh xạ từ URL cố định và từ chối mọi body hoặc query string. Không có endpoint nhận đơn, user ID, SKU hay route từ browser. Admin đọc báo cáo tổng hợp sau kiểm tra `ROLE_ADMIN` ở cả HTTP và service.

## Tích hợp và giới hạn đo lường

- `Analytics_Adapter` nhận kết quả giỏ/wishlist đã qua xử lý và đơn COD đã commit. MVC interceptor ghi nhận trang, tìm kiếm, sản phẩm, checkout có hàng, voucher được báo giá thành công và trang hỗ trợ/AI. Hai tiện ích dùng script cùng origin sau khi đồng ý.
- `order_completed` cần đơn thuộc đúng chủ và đã ở trạng thái đủ điều kiện. COD tính đơn đã đặt, MoMo cần bản ghi PAID đúng số tiền. Điều kiện trên MoMo được kiểm ở lần mở chi tiết đơn sau thanh toán. Khi nối kết quả IPN/đối soát sau các PR khác, dùng cùng kiểm tra nghiệp vụ và khóa chống trùng. Đơn không được đọc lại sau thanh toán MoMo có thể chưa được đo trong bản này. ID đơn và chủ chỉ dùng khi đối chiếu, khóa chống trùng được băm cùng khóa ngẫu nhiên riêng của MariaDB.
- Dashboard phân biệt lượt xem, phiên và đơn. Phễu đếm các phiên mà lần xuất hiện đầu tiên của từng bước đúng thứ tự trong cùng cửa sổ. Không diễn giải số liệu opt-in thành tỷ lệ chuyển đổi toàn cửa hàng.
- Hàng đợi trong bộ nhớ tối đa 2.048 sự kiện, mỗi lô lấy tối đa 128. Kho nhận tối đa 120 sự kiện mỗi cửa sổ và 2.400 sự kiện còn giữ mỗi lựa chọn. Dashboard hiển thị độ dài hàng đợi, số lần bỏ qua khi đầy, nhóm ghi lỗi và thời gian lô gần nhất. Analytics là dữ liệu đo lường có thể thiếu khi quá tải hoặc khởi động lại tiến trình.

## Migration và phát hành

`V30__phan_tich_truy_cap.sql` tạo các bảng analytics riêng. V28 và V29 đã được dùng ở [PR #40](https://github.com/tuanank5/cosmetics_shop/pull/40) và [PR #45](https://github.com/tuanank5/cosmetics_shop/pull/45). Khi hợp nhất cần áp dụng các migration V28/V29 trước V30 hoặc xác nhận thứ tự với owner trước khi triển khai. Fixture không dùng dữ liệu demo.

## Kiểm thử

Kiểm thử trên Java 21 theo [script fixture](run-fixture.ps1). Báo cáo phân biệt lần chạy trên fixture với thanh toán hoặc xác thực nhà cung cấp thật.

| Kiểm tra | Kết quả | Bằng chứng |
| --- | --- | --- |
| `mvn -B test` | PASS. 331 đạt, 226 SKIPPED theo cấu hình và 0 lỗi. Ba unit test TRACK-04 kiểm tra giới hạn hàng đợi, lô ghi, mốc UTC, thu hồi và lỗi tải dashboard. | [Kết quả Maven](maven-results.txt) |
| `mvn -B -DskipTests package` | PASS. | [Kết quả Maven](maven-results.txt) |
| MariaDB 12.2.2 và MongoDB 8.0.12 | PASS. 42 đạt, 3 SKIPPED do chưa bật test WebKit tùy chọn, 0 lỗi. Flyway chạy 26 migration trên schema trống đến V30. Hồi quy gồm danh mục, xác thực, COD, wishlist, review, thống kê và FAQ. | [Kết quả integration](integration-results.txt) |
| Integration TRACK-04 chạy lại | PASS cả năm test. Xác minh Guest và Customer, HTTP 401/403/404, chặn payload và ID giả, giới hạn ghi sau 320 sự kiện, hết hạn, rút đồng ý khi còn sự kiện trong hàng đợi, voucher hợp lệ và bị từ chối, COD và MoMo fixture chống trùng, cùng dashboard theo quyền. | [Kết quả integration](integration-results.txt) |
| Chrome 1440 px và 390 px | PASS. Bốn kịch bản bao gồm mặc định chưa thu thập, từ chối, đồng ý, mở trợ lý, dashboard có dữ liệu và thu hồi về trạng thái rỗng. Banner hiển thị cả hai lựa chọn và bảng admin cuộn trong vùng riêng trên mobile. | [Kết quả Chrome](browser-results.json) · [Banner 1440](../../ui/screenshots/TRACK-04/consent-1440.webp) · [Banner 390](../../ui/screenshots/TRACK-04/consent-390.webp) · [Dashboard 1440](../../ui/screenshots/TRACK-04/dashboard-1440.webp) · [Dashboard 390](../../ui/screenshots/TRACK-04/dashboard-390.webp) |
| CSRF và liên kết quyền riêng tư | Lượt smoke đầu phát hiện token tạo muộn khi render và URL chính sách có thể bị ẩn theo cấu hình. Đã sửa và xác nhận PASS trên bản cuối chạy qua `/analytics/privacy`. | [Kết quả Chrome](browser-results.json) |

## Giới hạn rà soát quyền riêng tư

Thiết kế công khai mục đích, quyền từ chối và thu hồi, trường lưu và thời hạn. Rà soát pháp lý trước phát hành production và quy trình khôi phục bản sao lưu nằm ngoài bằng chứng kỹ thuật của PR này. Nếu bản sao lưu chứa analytics, quy trình khôi phục cần gỡ dữ liệu analytics cũ để tránh khôi phục lựa chọn đã thu hồi. [Luật Bảo vệ dữ liệu cá nhân 91/2025/QH15](https://vanban.chinhphu.vn/?classid=1&docid=214590&pageid=27160&typegroup=) · [Nghị định 356/2025/NĐ-CP](https://vanban.chinhphu.vn/?docid=216387&pageid=27160)
