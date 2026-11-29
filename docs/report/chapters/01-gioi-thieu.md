# CHƯƠNG 1. GIỚI THIỆU

## 1.1 Tổng quan

BeautyShop là website thương mại điện tử cho một cửa hàng bán mỹ phẩm đa thương hiệu. Khách truy cập có thể xem catalog và tạo giỏ theo phiên. Customer đăng nhập để đặt hàng và thao tác với dữ liệu cá nhân. Admin duy trì catalog, xử lý đơn và theo dõi vận hành. Biến thể là đơn vị quản lý giá và tồn. Cửa hàng lưu giá, tên vật phẩm và địa chỉ tại thời điểm đặt để đơn cũ vẫn đối chiếu được khi catalog hoặc hồ sơ thay đổi [1–3].

## 1.2 Mục tiêu đề tài

Mục tiêu tổng quát là hiện thực luồng bán lẻ trực tuyến từ tìm sản phẩm đến hoàn tất đơn đã thu tiền. Các đầu ra cần đối chiếu gồm catalog tìm/lọc theo thuộc tính, kiểm soát quyền và sở hữu theo phiên, báo giá do máy chủ tính, giao dịch đặt COD có kiểm tra tồn, màn hình vận hành và tài liệu có thể sinh lại. MoMo Sandbox và trợ lý có truy xuất nguồn là mục tiêu có điều kiện [2–3].

## 1.3 Phạm vi đề tài

- Trong phạm vi cốt lõi có storefront, hồ sơ/địa chỉ, giỏ, COD, lịch sử/hủy đơn, catalog và điều phối xử lý thủ công.
- Phạm vi mở rộng có wishlist, đánh giá, đổi trả, thống kê, MoMo dev/mock, FAQ/RAG và biểu mẫu tư vấn da. Mức kiểm chứng tích hợp thật được ghi theo từng nguồn.
- Ngoài phạm vi MVP có nhiều nhà bán, tự động hóa giao vận, đồng bộ ERP, dự báo, nhiều lô/FEFO và thanh toán production. FR-019 giữ trong danh sách yêu cầu tương lai.
- Demo dùng dữ liệu được chuẩn bị riêng. P10 ghi nhận quy mô demo trong lần thử ngày 19/11; con số đó không đại diện catalog live hay dữ liệu thương mại.

## 1.4 Mô tả yêu cầu chức năng

Mã FR-001 đến FR-019 giữ nội dung của FR-01 đến FR-19 trong SRS. FR-020–022 là mã truy vết bổ sung cho các luồng có tài liệu hoặc mã nguồn dự án. Mức ưu tiên của các mã bổ sung để trống khi nguồn không quy định.

**Bảng 1.1. Yêu cầu chức năng**

| Mã | Tên | Tác nhân | Ưu tiên | Yêu cầu / quy tắc | Hiện thực |
| --- | --- | --- | --- | --- | --- |
| FR-001 | Catalog demo | Khách truy cập | P0 | Catalog 30–50 sản phẩm demo, nhiều hãng; SKU hiển thị theo quy tắc hoạt động. | P10 có fixture 31 sản phẩm, 32 SKU; không nêu số lượng live. |
| FR-002 | Quản trị catalog | Admin | P0 | CRUD nhóm, hãng, sản phẩm; kiểm tham chiếu, giữ lịch sử. | Có Admin MVC; xóa sản phẩm chuyển trạng thái. |
| FR-003 | Quản lý biến thể | Admin | P0 | Giá, tồn, ảnh và mã SKU riêng; BR03–04. | Có cập nhật SKU/ảnh; ngừng hoạt động giữ đối chiếu lịch sử. |
| FR-004 | Tìm kiếm và chi tiết | Khách truy cập | P0 | Tìm, lọc, sắp xếp và phân trang catalog; chọn SKU. | Có tìm/lọc và trang chi tiết; hiệu năng P95 chưa đo. |
| FR-005 | Xác thực và phân quyền | Khách truy cập, Customer, Admin | P0 | Đăng ký, đăng nhập, đăng xuất; BCrypt, role backend. D33–D34 bổ sung OAuth/khôi phục. | Có session, OTP, OAuth và reset; hạ tầng thật chưa đủ bằng chứng. |
| FR-006 | Giỏ và hợp nhất | Khách truy cập, Customer | P0 | Giỏ Guest theo session, Customer theo DB; gộp một lần; BR01–02. | Có snapshot và ghi nhận gộp; tiếp tục hoàn thiện UX theo CART-01. |
| FR-007 | Checkout | Customer | P0 | Chọn địa chỉ, tính lại tổng, lưu snapshot; BR05. | Có báo giá/đặt đơn; địa chỉ thuộc Customer. |
| FR-008 | Đặt COD | Customer | P0 | Tạo đơn và trừ kho trong transaction; BR07. | Có luồng COD; P10 từng chạy E2E. |
| FR-009 | Thanh toán MoMo | Customer, MoMo, Admin | P1 có điều kiện | Tạo lần thanh toán, nhận IPN có HMAC, xử lý idempotent; BR08–10. | Có adapter mock/Sandbox; Sandbox thật chưa nghiệm thu. |
| FR-010 | Tạm giữ và đối soát | Customer, MoMo, Admin | P1 theo MoMo | Giữ SKU 15 phút, giữ lượt voucher, đối soát trước giải phóng; BR06, BR10. | Có logic và fixture mock; cổng thật chưa nghiệm thu. |
| FR-011 | Vận hành đơn | Admin | P0 | Cập nhật giao hàng, chặn trạng thái sai; BR13–15. | Có chuyển trạng thái và xác nhận COD. |
| FR-012 | Phí giao và voucher | Customer, Admin | P0 | Một voucher/đơn; FIXED/PERCENT, giới hạn; miễn phí từ 500.000 sau giảm; BR11–12. | Có khai báo, báo giá, sử dụng/giữ và hoàn. |
| FR-013 | Đơn thuộc Customer | Customer | P0 | Chỉ xem chi tiết và lịch sử của mình; BR18. | Có kiểm ownership và trả 404 với đơn khác. |
| FR-014 | Thống kê | Admin | P0 | Tách đơn và doanh thu đã thu. | Có dashboard theo kỳ; không có số liệu vận hành thương mại được xác nhận. |
| FR-015 | Hủy đơn | Customer | P0 | Hủy khi chưa đóng gói và đủ điều kiện; hoàn tài nguyên đúng một lần; BR13–14. | Có hủy và xử lý trạng thái hoàn; chưa chứng minh hoàn tiền cổng thật. |
| FR-016 | Wishlist và đánh giá | Customer, Admin | P1 | Wishlist; đánh giá sau DELIVERED mỗi dòng tối đa một; BR16. | Wishlist ở MariaDB; nội dung đánh giá ở MongoDB, Admin duyệt. |
| FR-017 | Đổi trả | Customer, Admin | P1 | Đề nghị trong 7 ngày theo BR17, xử lý thủ công. | Có yêu cầu theo dòng và theo dõi; không tự nhập kho. |
| FR-018 | FAQ và RAG | Khách truy cập, Admin | P1 | Trả lời có nguồn, giá/tồn hiện tại, từ chối ngoài phạm vi; BR19. | Có FAQ/RAG; Ollama kiểm mô phỏng ở P10. |
| FR-019 | Cá nhân hóa, sentiment và forecast | Chưa chốt | P2 | Định hướng ngoài nghĩa vụ MVP. | Chưa có bằng chứng hiện thực nhóm yêu cầu này; xếp hạng hiện có không được tính như dự báo/cá nhân hóa. |
| FR-020 | Hồ sơ và địa chỉ | Customer | — | Quản lý thông tin sở hữu, địa chỉ mặc định; D26 và P05. | Có form và kiểm sở hữu. |
| FR-021 | Quản trị tài khoản | Admin | — | Tìm/khóa/mở; hỗ trợ reset an toàn theo D26, D34. | Có chức năng và nhật ký hỗ trợ; SMTP thật chưa kiểm hết. |
| FR-022 | Tư vấn da theo biểu mẫu | Khách truy cập | — | Hiện trạng ghi nhận route /tu-van-da và tích hợp tùy cấu hình. | Có MVC và service riêng; chỉ kết luận theo test có kiểm soát. |

## 1.5 Mô tả yêu cầu phi chức năng

**Bảng 1.2. Yêu cầu phi chức năng**

| Mã | Nhóm | Mục tiêu | Cách kiểm | Kết quả |
| --- | --- | --- | --- | --- |
| NFR-001 | Hiệu năng | Mục tiêu P95 catalog dưới 2 giây có điều kiện tải theo SRS. | Chạy tải với dataset, concurrency và percentile xác định. | NOT RUN |
| NFR-002 | Bảo mật | BCrypt, CSRF, quyền backend, ownership, upload được kiểm. | MockMvc, HTTP fixture SEC-01, AUTH-03; kiểm HTTPS khi có host. | Có test fixture; HTTPS công khai chưa nghiệm thu |
| NFR-003 | Dễ dùng | Tiếng Việt, phản hồi form, responsive và ưu tiên mobile. | Ảnh chụp và thao tác bàn phím/no-JS ở UI-01C, UI-01P. | Đã ghi ở checkpoint; chưa audit toàn tuyến |
| NFR-004 | Tương thích | JDK 21, MVC HTML, MariaDB dev/prod; giao diện dùng trình duyệt. | Chạy package, HTTP local; ghi cỡ viewport và Chrome. | Maven/Chrome local quan sát được; chưa kiểm ma trận trình duyệt |
| NFR-005 | Toàn vẹn | Snapshot, tiền DECIMAL/BigDecimal, kiểm tồn và thao tác lặp. | Kiểm transaction/isolation, voucher và DDL V1–V7. | Bằng chứng P10/DATA-01; metadata local [10] |
| NFR-006 | Bảo trì | Monolith MVC tách tầng, cấu hình theo profile, migration tăng phiên bản. | Đối chiếu POM, source, mapping; biên dịch và package. | Build thành công; chưa định lượng chi phí bảo trì |
| NFR-007 | Triển khai | Artifact JAR, cấu hình qua môi trường, backup và phục hồi. | Lặp build, di chuyển DB trống và phục hồi vào đích riêng. | JAR mới; P10/DATA-01 có restore fixture; host công khai BLOCKED |
