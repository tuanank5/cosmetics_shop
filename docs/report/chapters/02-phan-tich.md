# CHƯƠNG 2. PHÂN TÍCH

## 2.1 Mô hình Use case

Các tác nhân nằm ngoài ranh giới ứng dụng. Hình tổng quát gom nhóm các ca sử dụng để đọc được ở khổ A4. Danh sách bên dưới xác định từng mục tiêu nghiệp vụ và các biến thể cần tách. Ca đặt COD và khởi tạo MoMo thực hiện hai phương án của bước xác nhận checkout; mỗi phương án có kết quả, điều kiện và giao tác riêng. Giỏ Guest được hợp nhất trong xử lý sau đăng nhập theo điều kiện có snapshot giỏ.

![Hình 2.1. Use case tổng quát theo nhóm nghiệp vụ](../assets/diagrams/use-case.png)

## 2.2 Danh sách các tác nhân và mô tả

| Mã | Tên | Mục đích và quyền | Use case |
|---|---|---|---|
| ACT-01 | Khách truy cập | Anonymous. Đọc catalog, thao tác giỏ, xem FAQ, mở tư vấn, đăng ký/đăng nhập. | UC-001–008, UC-015, UC-039, UC-041 |
| ACT-02 | Customer | ROLE_CUSTOMER. Có khả năng đọc storefront và quyền trên `/account/**`, `/checkout/**`, `/orders/**` theo quyền sở hữu. | UC-005, UC-009–026 và các trang công khai |
| ACT-03 | Admin | ROLE_ADMIN. Truy cập `/admin/**`, Form Login và đăng xuất. | UC-004–005, UC-019, UC-027–038, UC-040 |
| ACT-04 | MoMo | Cổng thanh toán theo cấu hình. Nhận yêu cầu, cung cấp IPN và dữ liệu đối soát. | UC-018–019 |
| ACT-05 | Google / GitHub | Nhà cung cấp danh tính, trả callback sau khi có consent. | UC-006, UC-010 |
| ACT-06 | SMTP | Gửi thư OTP hoặc liên kết khôi phục/hỗ trợ. | UC-003, UC-007, UC-010, UC-033 |
| ACT-07 | Ollama | Cổng mô hình được cấu hình qua RagProvider cho hai luồng tư vấn. | UC-039, UC-041 |

Spring Security kiểm quyền tại backend. Các route ghi theo phiên đi qua CSRF; IPN MoMo là ngoại lệ có HMAC. Từng đơn, địa chỉ, tài khoản và yêu cầu đổi trả có điều kiện phạm vi dữ liệu bổ sung. Redis, MariaDB và MongoDB là hạ tầng kỹ thuật mô tả ở Chương 3.

## 2.3 Danh sách Use case và mô tả

**Bảng 2.1. Danh sách use case**

| Mã | Mục tiêu | Tác nhân | FR | Trạng thái |
| --- | --- | --- | --- | --- |
| UC-001 | Xem và lọc catalog · Danh sách và lựa chọn bộ lọc được hiển thị | Khách truy cập | FR-004 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-002 | Xem chi tiết và chọn SKU · Chi tiết phản ánh SKU đang chọn | Khách truy cập | FR-004 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-003 | Đăng ký bằng OTP · Tạo một tài khoản mới có email đã xác minh | Khách truy cập | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-004 | Đăng nhập bằng mật khẩu · Customer vào storefront hoặc đích hợp lệ, Admin vào vùng quản trị | Khách truy cập | FR-005, FR-006 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-005 | Đăng xuất · Các trang bảo vệ lại yêu cầu đăng nhập | Customer hoặc Admin | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-006 | Đăng nhập Google hoặc GitHub · Đăng nhập bằng định danh đã liên kết hoặc tạo Customer hợp lệ | Khách truy cập | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-007 | Yêu cầu khôi phục mật khẩu · Phản hồi chung và gửi link nếu tài khoản đủ điều kiện | Khách truy cập | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-008 | Đặt mật khẩu mới từ link · Quay về đăng nhập bằng mật khẩu mới | Khách truy cập | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-009 | Đổi hoặc thiết lập mật khẩu trong phiên · Mật khẩu mới có hiệu lực; phiên theo quy tắc thu hồi | Customer | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-010 | Liên kết danh tính OAuth · Provider được liên kết với tài khoản hiện tại | Customer | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-011 | Gỡ danh tính OAuth · Danh tính được gỡ và vẫn còn phương thức vào tài khoản | Customer | FR-005 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-012 | Xem và cập nhật hồ sơ · Trang hồ sơ phản ánh dữ liệu mới | Customer | FR-020 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-013 | Lưu địa chỉ giao hàng · Có địa chỉ chọn được ở checkout | Customer | FR-020 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-014 | Xóa địa chỉ · Danh sách địa chỉ cập nhật | Customer | FR-020 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-015 | Quản lý giỏ hàng · Giỏ hiển thị số lượng đã chấp nhận | Khách truy cập hoặc Customer | FR-006 | Có code; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| UC-016 | Tính lại báo giá và voucher · Hiện báo giá làm cơ sở xem trước | Customer | FR-007, FR-012 | Có code; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| UC-017 | Đặt đơn COD · Đơn chờ xác nhận, thanh toán UNPAID | Customer | FR-007, FR-008, FR-012 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-018 | Khởi tạo và thử lại MoMo · Có URL thanh toán và tồn giữ theo trạng thái | Customer | FR-007, FR-009, FR-010 | Có code; P10 có mô phỏng; Sandbox thật BLOCKED [6] |
| UC-019 | Xử lý IPN và đối soát MoMo · Đơn và thanh toán cập nhật theo kết quả tin cậy | MoMo | FR-009, FR-010 | Có code; P10 có mô phỏng; Sandbox thật BLOCKED [6] |
| UC-020 | Xem lịch sử và chi tiết đơn · Hiển thị đúng đơn và thao tác được phép | Customer | FR-013 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-021 | Hủy đơn của mình · Đơn chuyển trạng thái hủy nếu hợp lệ | Customer | FR-015 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-022 | Quản lý danh sách yêu thích · Danh sách hiện mục còn lưu | Customer | FR-016 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-023 | Tạo đánh giá dòng hàng · Đánh giá của dòng hàng được ghi | Customer | FR-016 | Có code; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| UC-024 | Sửa đánh giá đã gửi · Phiên bản đánh giá mới chờ duyệt | Customer | FR-016 | Có code; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| UC-025 | Gửi yêu cầu đổi trả · Yêu cầu được tạo để Admin xử lý | Customer | FR-017 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-026 | Theo dõi đổi trả · Customer biết tiến độ xử lý | Customer | FR-017 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-027 | Lưu danh mục, thương hiệu và sản phẩm · Danh sách quản trị phản ánh bản ghi mới | Admin | FR-002 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-028 | Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ · Catalog công khai cập nhật tương ứng | Admin | FR-002 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-029 | Lưu SKU, giá, tồn và ảnh · SKU hợp lệ hiển thị theo trạng thái | Admin | FR-003 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-030 | Ngừng hoạt động SKU · SKU dừng bán và giữ dữ liệu lịch sử | Admin | FR-003 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-031 | Xử lý đơn và xác nhận thu tiền · Đơn tiến theo trạng thái đúng; COD được ghi PAID khi thu | Admin | FR-011 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-032 | Khóa hoặc mở tài khoản · Tài khoản đích cập nhật trạng thái | Admin | FR-021 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-033 | Yêu cầu gửi link hỗ trợ mật khẩu · Link được gửi khi điều kiện và SMTP cho phép | Admin | FR-021 | Có code; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| UC-034 | Tạo, sửa và ngừng voucher · Voucher hợp lệ được lưu | Admin | FR-012 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-035 | Xóa voucher chưa có lịch sử · Voucher chưa có lịch sử được xóa | Admin | FR-012 | Có code; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| UC-036 | Duyệt hoặc ẩn đánh giá · Đánh giá đã duyệt có thể hiển thị công khai | Admin | FR-016 | Có code; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| UC-037 | Xử lý yêu cầu đổi trả · Customer theo dõi trạng thái mới | Admin | FR-017 | Có code; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| UC-038 | Xem thống kê theo kỳ · Hiển thị KPI từ dữ liệu hợp lệ | Admin | FR-014 | Có code; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| UC-039 | Tra cứu FAQ và hỏi trợ lý catalog · Câu trả lời gắn nguồn hoặc thông báo thiếu thông tin | Khách truy cập | FR-018 | Có code; P10 FAQ và RAG với Ollama mô phỏng [6] |
| UC-040 | Nạp lại nguồn tư vấn · Trạng thái nạp lại được phản ánh | Admin | FR-018 | Có code; P10 FAQ và RAG với Ollama mô phỏng [6] |
| UC-041 | Gửi biểu mẫu tư vấn da · Hiển thị kết quả từ bản ghi sản phẩm hoặc phản hồi thiếu dữ liệu | Khách truy cập | FR-022 | Có code; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |

## 2.4 Đặc tả các yêu cầu chức năng

Bảng bước dùng B1 và B2 để liên kết các nhánh ngoại lệ. Khi lỗi, hệ thống trả phản hồi tương ứng và không xác nhận kết quả của thao tác thất bại. Các sơ đồ hoạt động và tuần tự lược mô tả các truy vấn lặp, giao tác con và phân giải Spring MVC. Các mũi tên ghi tên phương thức khi xác định được trong source. Trạng thái bằng chứng của từng UC dùng cùng quy ước trong ma trận truy vết.

### UC-001. Xem và lọc catalog

**Mục tiêu:** Danh sách và lựa chọn bộ lọc được hiển thị. **Kích hoạt:** Mở danh sách sản phẩm. **Tác nhân:** Khách truy cập.

**Điều kiện trước:** Catalog có thể truy cập công khai. **Dữ liệu:** Từ khóa, danh mục, thương hiệu, khoảng giá, sắp xếp, trang.

**Điều kiện sau:** Danh sách và lựa chọn bộ lọc được hiển thị. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.2. Luồng chính UC-001**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách sản phẩm | Chuẩn hóa tham số và hiển thị danh sách |
| B2 | Chọn bộ lọc hoặc trang | Truy vấn lại SKU phù hợp và dựng thẻ |

**Ngoại lệ và luồng thay thế:** B2: không có kết quả thì hiện trạng thái rỗng. **Kiểm tra và quy tắc:** Chỉ sản phẩm, nhóm và SKU đang hoạt động; SKU có thể hết hàng.

**Truy vết:** FR-004 · MH-001, MH-002 · `GET /products`. `CuaHang_Controller` → `CuaHang_Service.timSanPham` → CuaHang_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-001. Test repo: CuaHang_MariaDb_Test.

![Hình 2.2. Hoạt động UC-001 – Xem và lọc catalog](../assets/diagrams/uc-001-activity.png)

![Hình 2.3. Tuần tự UC-001 – Xem và lọc catalog](../assets/diagrams/uc-001-sequence.png)

### UC-002. Xem chi tiết và chọn SKU

**Mục tiêu:** Chi tiết phản ánh SKU đang chọn. **Kích hoạt:** Mở thẻ sản phẩm. **Tác nhân:** Khách truy cập.

**Điều kiện trước:** Có sản phẩm đang công khai. **Dữ liệu:** Slug, variant tùy chọn.

**Điều kiện sau:** Chi tiết phản ánh SKU đang chọn. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.3. Luồng chính UC-002**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở thẻ sản phẩm | Đọc sản phẩm và biến thể đang hoạt động |
| B2 | Chọn biến thể | Hiển thị SKU, giá, ảnh, tồn và trạng thái mua |

**Ngoại lệ và luồng thay thế:** B1: slug không hợp lệ trả 404; B2: không còn tồn hiển thị hết hàng. **Kiểm tra và quy tắc:** Ưu tiên SKU khả dụng rồi đến SKU hoạt động khi chọn mặc định.

**Truy vết:** FR-004 · MH-001, MH-003 · `GET /products/{slug}`. `CuaHang_Controller` → `CuaHang_Service.chiTiet` → CuaHang_Repository, BienTheSanPham_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-002. Test repo: CuaHang_MariaDb_Test.

![Hình 2.4. Hoạt động UC-002 – Xem chi tiết và chọn SKU](../assets/diagrams/uc-002-activity.png)

![Hình 2.5. Tuần tự UC-002 – Xem chi tiết và chọn SKU](../assets/diagrams/uc-002-sequence.png)

### UC-003. Đăng ký bằng OTP

**Mục tiêu:** Tạo một tài khoản mới có email đã xác minh. **Kích hoạt:** Gửi thông tin đăng ký. **Tác nhân:** Khách truy cập; phối hợp SMTP.

**Điều kiện trước:** Phiên chưa đăng nhập; Redis và SMTP sẵn sàng khi thử thật. **Dữ liệu:** Họ tên, email, mật khẩu, OTP.

**Điều kiện sau:** Tạo một tài khoản mới có email đã xác minh. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.4. Luồng chính UC-003**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Gửi thông tin đăng ký | Kiểm tra dữ liệu, gắn challenge với phiên và gửi OTP |
| B2 | Nhập mã nhận được | Xác minh mã, lưu tài khoản CUSTOMER và chuyển trang đăng nhập |

**Ngoại lệ và luồng thay thế:** B1: trùng email hoặc Redis/SMTP lỗi; B2: mã sai/hết hạn thì cho thử hoặc gửi lại theo giới hạn. **Kiểm tra và quy tắc:** Tên tối đa 160; mật khẩu từ 12 ký tự và tối đa 72 byte UTF-8; TTL 300 giây, 5 thử, 60 giây gửi lại.

**Truy vết:** FR-005 · MH-005 · `GET/POST /register; POST /register/{verify-otp,resend-otp,cancel}`. `TaiKhoan_Controller` → `NguoiDung_Service.dangKyDaXacThuc` → Redis, SMTP, NguoiDung_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-003. Test repo: XacThuc_MariaDb_Test.

![Hình 2.6. Hoạt động UC-003 – Đăng ký bằng OTP](../assets/diagrams/uc-003-activity.png)

![Hình 2.7. Tuần tự UC-003 – Đăng ký bằng OTP](../assets/diagrams/uc-003-sequence.png)

### UC-004. Đăng nhập bằng mật khẩu

**Mục tiêu:** Customer vào storefront hoặc đích hợp lệ, Admin vào vùng quản trị. **Kích hoạt:** Mở form đăng nhập. **Tác nhân:** Khách truy cập.

**Điều kiện trước:** Có tài khoản đang hoạt động. **Dữ liệu:** Email và mật khẩu.

**Điều kiện sau:** Customer vào storefront hoặc đích hợp lệ, Admin vào vùng quản trị. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.5. Luồng chính UC-004**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở form đăng nhập | Cấp biểu mẫu có CSRF |
| B2 | Gửi thông tin xác thực | Đối chiếu BCrypt, thiết lập phiên, gộp giỏ Guest nếu là Customer và có snapshot |

**Ngoại lệ và luồng thay thế:** B2: sai mật khẩu hoặc tài khoản bị khóa thì không cấp phiên; lỗi gộp giỏ có phản hồi riêng. **Kiểm tra và quy tắc:** Gộp dùng khóa định danh snapshot và kiểm tồn/giá hiện hành.

**Truy vết:** FR-005, FR-006 · MH-004, MH-036 · `GET/POST /login`. `Bootstrap_Controller` → `Spring Security Form Login → LoginSuccess_Handler` → NguoiDung_Repository, GioHang_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-004. Test repo: XacThuc_MariaDb_Test, LoginRedirectTest.

![Hình 2.8. Hoạt động UC-004 – Đăng nhập bằng mật khẩu](../assets/diagrams/uc-004-activity.png)

![Hình 2.9. Tuần tự UC-004 – Đăng nhập bằng mật khẩu](../assets/diagrams/uc-004-sequence.png)

### UC-005. Đăng xuất

**Mục tiêu:** Các trang bảo vệ lại yêu cầu đăng nhập. **Kích hoạt:** Chọn đăng xuất. **Tác nhân:** Customer hoặc Admin.

**Điều kiện trước:** Đã có phiên xác thực. **Dữ liệu:** Yêu cầu POST kèm CSRF.

**Điều kiện sau:** Các trang bảo vệ lại yêu cầu đăng nhập. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.6. Luồng chính UC-005**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn đăng xuất | Áp dụng cấu hình CSRF |
| B2 | Gửi yêu cầu với phiên hiện hành | Hủy phiên và chuyển về trang chủ |

**Ngoại lệ và luồng thay thế:** B2: thiếu CSRF bị từ chối. **Kiểm tra và quy tắc:** Logout qua POST theo cơ chế Spring Security.

**Truy vết:** FR-005 · tác vụ nền · `POST /logout`. `Spring Security` → `LogoutFilter` → HTTP session. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-005. Test repo: XacThuc_MariaDb_Test.

![Hình 2.10. Hoạt động UC-005 – Đăng xuất](../assets/diagrams/uc-005-activity.png)

![Hình 2.11. Tuần tự UC-005 – Đăng xuất](../assets/diagrams/uc-005-sequence.png)

### UC-006. Đăng nhập Google hoặc GitHub

**Mục tiêu:** Đăng nhập bằng định danh đã liên kết hoặc tạo Customer hợp lệ. **Kích hoạt:** Chọn nhà cung cấp. **Tác nhân:** Khách truy cập; phối hợp Google hoặc GitHub.

**Điều kiện trước:** Có cấu hình client của provider và email đã xác minh. **Dữ liệu:** Provider, consent, định danh provider.

**Điều kiện sau:** Đăng nhập bằng định danh đã liên kết hoặc tạo Customer hợp lệ. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.7. Luồng chính UC-006**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn nhà cung cấp | Khởi tạo OAuth và lưu state theo phiên |
| B2 | Đồng ý tại provider | Xử lý callback, đối chiếu provider/subject, chỉ cấp phiên CUSTOMER hoạt động |

**Ngoại lệ và luồng thay thế:** B2: email trùng chưa liên kết yêu cầu xác thực tài khoản cũ; thiếu email đã xác minh thì từ chối. **Kiểm tra và quy tắc:** Google OIDC có nonce; GitHub lấy email chính đã xác minh.

**Truy vết:** FR-005 · MH-004 · `GET /oauth2/authorization/{provider}; GET /login/oauth2/code/{registrationId}`. `Spring Security` → `OAuth2NguoiDung_Service → OAuth2ThaoTac` → Provider OAuth, danh_tinh_oauth · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-006. Test repo: OAuth2Callback_MariaDb_Test, OAuth2NguoiDungTest.

![Hình 2.12. Hoạt động UC-006 – Đăng nhập Google hoặc GitHub](../assets/diagrams/uc-006-activity.png)

![Hình 2.13. Tuần tự UC-006 – Đăng nhập Google hoặc GitHub](../assets/diagrams/uc-006-sequence.png)

### UC-007. Yêu cầu khôi phục mật khẩu

**Mục tiêu:** Phản hồi chung và gửi link nếu tài khoản đủ điều kiện. **Kích hoạt:** Mở form quên mật khẩu. **Tác nhân:** Khách truy cập; phối hợp SMTP.

**Điều kiện trước:** Có cấu hình hạ tầng xác thực để gửi thư thật. **Dữ liệu:** Email, địa chỉ nguồn của request.

**Điều kiện sau:** Phản hồi chung và gửi link nếu tài khoản đủ điều kiện. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.8. Luồng chính UC-007**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở form quên mật khẩu | Hiển thị form và bảo vệ CSRF |
| B2 | Gửi email | Áp dụng giới hạn tần suất và tạo yêu cầu nếu đủ điều kiện |

**Ngoại lệ và luồng thay thế:** B2: email không tồn tại hoặc không đủ điều kiện vẫn dùng phản hồi chung. **Kiểm tra và quy tắc:** Token lưu dạng băm; giá trị bí mật chỉ nằm trong link gửi.

**Truy vết:** FR-005 · MH-006 · `GET/POST /forgot-password`. `DatLaiMatKhau_Controller` → `MatKhau_Service.quenMatKhau` → Redis, MariaDB, SMTP. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-007. Test repo: XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.14. Hoạt động UC-007 – Yêu cầu khôi phục mật khẩu](../assets/diagrams/uc-007-activity.png)

![Hình 2.15. Tuần tự UC-007 – Yêu cầu khôi phục mật khẩu](../assets/diagrams/uc-007-sequence.png)

### UC-008. Đặt mật khẩu mới từ link

**Mục tiêu:** Quay về đăng nhập bằng mật khẩu mới. **Kích hoạt:** Mở link. **Tác nhân:** Khách truy cập.

**Điều kiện trước:** Có link đã gửi và còn hiệu lực. **Dữ liệu:** Token, mật khẩu mới và xác nhận.

**Điều kiện sau:** Quay về đăng nhập bằng mật khẩu mới. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.9. Luồng chính UC-008**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở link | Kiểm định dạng và hiệu lực của token |
| B2 | Gửi mật khẩu mới | Kiểm tra lại token, băm mật khẩu, tiêu thụ token và tăng phiên bản xác thực |

**Ngoại lệ và luồng thay thế:** B1 hoặc B2: token sai, hết hạn hoặc đã dùng bị từ chối. **Kiểm tra và quy tắc:** Giới hạn BCrypt, so khớp xác nhận, token sử dụng một lần.

**Truy vết:** FR-005 · MH-007 · `GET/POST /reset-password`. `DatLaiMatKhau_Controller` → `MatKhau_Service.datLai` → YeuCauDatLaiMatKhau_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-008. Test repo: XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.16. Hoạt động UC-008 – Đặt mật khẩu mới từ link](../assets/diagrams/uc-008-activity.png)

![Hình 2.17. Tuần tự UC-008 – Đặt mật khẩu mới từ link](../assets/diagrams/uc-008-sequence.png)

### UC-009. Đổi hoặc thiết lập mật khẩu trong phiên

**Mục tiêu:** Mật khẩu mới có hiệu lực; phiên theo quy tắc thu hồi. **Kích hoạt:** Mở Bảo mật. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer và bằng chứng xác thực theo phương thức hiện có. **Dữ liệu:** Mật khẩu mới, xác nhận, bằng chứng hiện hành.

**Điều kiện sau:** Mật khẩu mới có hiệu lực; phiên theo quy tắc thu hồi. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.10. Luồng chính UC-009**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở Bảo mật | Hiển thị phương thức đã thiết lập |
| B2 | Gửi yêu cầu đổi mật khẩu | Kiểm tra bằng chứng, ghi BCrypt và cập nhật phiên bản xác thực |

**Ngoại lệ và luồng thay thế:** B2: sai bằng chứng hoặc mật khẩu không hợp lệ thì báo lỗi. **Kiểm tra và quy tắc:** Không cho thay credential chỉ dựa vào email do người dùng khai.

**Truy vết:** FR-005 · MH-008 · `GET /account/security; POST /account/security/password`. `BaoMatTaiKhoan_Controller` → `MatKhau_Service.doi` → NguoiDung_Repository, nhat_ky_quan_tri · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-009. Test repo: XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.18. Hoạt động UC-009 – Đổi hoặc thiết lập mật khẩu trong phiên](../assets/diagrams/uc-009-activity.png)

![Hình 2.19. Tuần tự UC-009 – Đổi hoặc thiết lập mật khẩu trong phiên](../assets/diagrams/uc-009-sequence.png)

### UC-010. Liên kết danh tính OAuth

**Mục tiêu:** Provider được liên kết với tài khoản hiện tại. **Kích hoạt:** Xác thực lại và chọn provider. **Tác nhân:** Customer; phối hợp Google, GitHub hoặc SMTP.

**Điều kiện trước:** Phiên Customer và phương thức hiện có để xác thực lại. **Dữ liệu:** Provider, bằng chứng xác thực lại, xác nhận liên kết.

**Điều kiện sau:** Provider được liên kết với tài khoản hiện tại. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.11. Luồng chính UC-010**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Xác thực lại và chọn provider | Tạo yêu cầu liên kết gắn với phiên |
| B2 | Hoàn tất provider và xác nhận POST | Kiểm tra proof và tính duy nhất trước khi ghi liên kết |

**Ngoại lệ và luồng thay thế:** B2: callback sai phiên, danh tính đã thuộc người khác hoặc thiếu proof thì từ chối. **Kiểm tra và quy tắc:** Một subject mỗi provider chỉ thuộc một tài khoản; mỗi Customer có tối đa một danh tính/provider.

**Truy vết:** FR-005 · MH-008 · `POST /account/security/oauth/{provider}; POST /account/security/{oauth/confirm,email/send,email/verify,reauth/password}`. `BaoMatTaiKhoan_Controller` → `OAuth2ThaoTac` → danh_tinh_oauth · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-010. Test repo: OAuth2Callback_MariaDb_Test, XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.20. Hoạt động UC-010 – Liên kết danh tính OAuth](../assets/diagrams/uc-010-activity.png)

![Hình 2.21. Tuần tự UC-010 – Liên kết danh tính OAuth](../assets/diagrams/uc-010-sequence.png)

### UC-011. Gỡ danh tính OAuth

**Mục tiêu:** Danh tính được gỡ và vẫn còn phương thức vào tài khoản. **Kích hoạt:** Mở mục phương thức đăng nhập. **Tác nhân:** Customer.

**Điều kiện trước:** Đã liên kết provider và có xác thực lại hợp lệ. **Dữ liệu:** Provider cần gỡ.

**Điều kiện sau:** Danh tính được gỡ và vẫn còn phương thức vào tài khoản. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.12. Luồng chính UC-011**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở mục phương thức đăng nhập | Hiển thị danh tính đã liên kết |
| B2 | Xác nhận gỡ liên kết | Kiểm tra điều kiện và xóa liên kết hợp lệ |

**Ngoại lệ và luồng thay thế:** B2: từ chối khi đây là phương thức đăng nhập cuối hoặc thiếu proof. **Kiểm tra và quy tắc:** Gỡ qua POST có CSRF.

**Truy vết:** FR-005 · MH-008 · `POST /account/security/oauth/{provider}/unlink`. `BaoMatTaiKhoan_Controller` → `OAuth2ThaoTac` → danh_tinh_oauth · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-011. Test repo: XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.22. Hoạt động UC-011 – Gỡ danh tính OAuth](../assets/diagrams/uc-011-activity.png)

![Hình 2.23. Tuần tự UC-011 – Gỡ danh tính OAuth](../assets/diagrams/uc-011-sequence.png)

### UC-012. Xem và cập nhật hồ sơ

**Mục tiêu:** Trang hồ sơ phản ánh dữ liệu mới. **Kích hoạt:** Mở hồ sơ. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer hoạt động. **Dữ liệu:** Họ tên, số điện thoại tùy chọn.

**Điều kiện sau:** Trang hồ sơ phản ánh dữ liệu mới. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.13. Luồng chính UC-012**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở hồ sơ | Đọc hồ sơ của phiên |
| B2 | Gửi thông tin thay đổi | Kiểm tra DTO, khóa tài khoản và lưu hồ sơ của chính chủ |

**Ngoại lệ và luồng thay thế:** B2: form sai hiển thị lỗi; vai trò/trạng thái không hợp lệ bị từ chối. **Kiểm tra và quy tắc:** Mã tài khoản lấy từ phiên.

**Truy vết:** FR-020 · MH-009 · `GET/POST /account`. `TaiKhoan_Controller` → `NguoiDung_Service.capNhatHoSo` → NguoiDung_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-012. Test repo: XacThuc_MariaDb_Test.

![Hình 2.24. Hoạt động UC-012 – Xem và cập nhật hồ sơ](../assets/diagrams/uc-012-activity.png)

![Hình 2.25. Tuần tự UC-012 – Xem và cập nhật hồ sơ](../assets/diagrams/uc-012-sequence.png)

### UC-013. Lưu địa chỉ giao hàng

**Mục tiêu:** Có địa chỉ chọn được ở checkout. **Kích hoạt:** Chọn thêm hoặc sửa địa chỉ. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer. **Dữ liệu:** Tên nhận, số điện thoại, địa chỉ, cờ mặc định.

**Điều kiện sau:** Có địa chỉ chọn được ở checkout. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.14. Luồng chính UC-013**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn thêm hoặc sửa địa chỉ | Dựng form và kiểm quyền sở hữu với bản ghi hiện có |
| B2 | Lưu địa chỉ | Kiểm hợp lệ và đồng bộ địa chỉ mặc định trong giao dịch |

**Ngoại lệ và luồng thay thế:** B2: dữ liệu sai giữ form; địa chỉ không thuộc phiên không được sửa. **Kiểm tra và quy tắc:** Duy trì một địa chỉ mặc định khi danh sách còn địa chỉ.

**Truy vết:** FR-020 · MH-010, MH-011 · `GET /account/addresses; GET/POST /account/addresses/{new,{id}/edit}`. `DiaChiNguoiDung_Controller` → `DiaChiNguoiDung_Service.luu` → DiaChiNguoiDung_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-013. Test repo: XacThuc_MariaDb_Test.

![Hình 2.26. Hoạt động UC-013 – Lưu địa chỉ giao hàng](../assets/diagrams/uc-013-activity.png)

![Hình 2.27. Tuần tự UC-013 – Lưu địa chỉ giao hàng](../assets/diagrams/uc-013-sequence.png)

### UC-014. Xóa địa chỉ

**Mục tiêu:** Danh sách địa chỉ cập nhật. **Kích hoạt:** Mở sổ địa chỉ. **Tác nhân:** Customer.

**Điều kiện trước:** Địa chỉ thuộc Customer. **Dữ liệu:** ID địa chỉ.

**Điều kiện sau:** Danh sách địa chỉ cập nhật. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.15. Luồng chính UC-014**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở sổ địa chỉ | Hiển thị danh sách của Customer |
| B2 | Gửi thao tác xóa | Kiểm ownership, xóa và chọn lại mặc định nếu cần |

**Ngoại lệ và luồng thay thế:** B2: ID không thuộc phiên trả lỗi không tìm thấy. **Kiểm tra và quy tắc:** Địa chỉ snapshot trên đơn giữ theo dữ liệu lúc đặt.

**Truy vết:** FR-020 · MH-010 · `POST /account/addresses/{id}/delete`. `DiaChiNguoiDung_Controller` → `DiaChiNguoiDung_Service.xoa` → DiaChiNguoiDung_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-014. Test repo: XacThuc_MariaDb_Test.

![Hình 2.28. Hoạt động UC-014 – Xóa địa chỉ](../assets/diagrams/uc-014-activity.png)

![Hình 2.29. Tuần tự UC-014 – Xóa địa chỉ](../assets/diagrams/uc-014-sequence.png)

### UC-015. Quản lý giỏ hàng

**Mục tiêu:** Giỏ hiển thị số lượng đã chấp nhận. **Kích hoạt:** Thêm SKU từ trang sản phẩm. **Tác nhân:** Khách truy cập hoặc Customer.

**Điều kiện trước:** Có SKU hoạt động để thêm. **Dữ liệu:** SKU, số lượng, CSRF.

**Điều kiện sau:** Giỏ hiển thị số lượng đã chấp nhận. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.16. Luồng chính UC-015**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Thêm SKU từ trang sản phẩm | Đọc SKU, giá và khả dụng, cập nhật giỏ |
| B2 | Đổi số lượng hoặc xóa bằng số lượng 0 | Áp dụng giới hạn tồn và trả danh sách/tóm tắt |

**Ngoại lệ và luồng thay thế:** B1/B2: thiếu tồn hoặc tham số sai báo lỗi; giỏ rỗng có hướng về catalog. **Kiểm tra và quy tắc:** SKU định danh mục giỏ; hỗ trợ form khi không có JavaScript.

**Truy vết:** FR-006 · MH-003, MH-012, MH-036 · `GET /cart; POST /cart/items; POST /cart/items/{variant}/quantity`. `GioHang_Controller` → `GioHang_Service.datSoLuongCustomer hoặc datSoLuongKhach` → HTTP session hoặc GioHang_Repository · MariaDB. Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp. Ca thiết kế TC-015. Test repo: GioHangPagesTest, GioHangRepositoryTest.

![Hình 2.30. Hoạt động UC-015 – Quản lý giỏ hàng](../assets/diagrams/uc-015-activity.png)

![Hình 2.31. Tuần tự UC-015 – Quản lý giỏ hàng](../assets/diagrams/uc-015-sequence.png)

### UC-016. Tính lại báo giá và voucher

**Mục tiêu:** Hiện báo giá làm cơ sở xem trước. **Kích hoạt:** Mở checkout. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer có mục giỏ để báo giá. **Dữ liệu:** Địa chỉ chọn, mã voucher tùy chọn.

**Điều kiện sau:** Hiện báo giá làm cơ sở xem trước. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.17. Luồng chính UC-016**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở checkout | Đọc giỏ và địa chỉ của Customer |
| B2 | Gửi mã hoặc yêu cầu tính lại | Tính subtotal, giảm, vận chuyển và tổng tiền server-side |

**Ngoại lệ và luồng thay thế:** B2: voucher không hợp lệ hiển thị lý do; giá và tồn vẫn kiểm lại khi đặt. **Kiểm tra và quy tắc:** Phí 25.000 đồng, miễn khi sau giảm đạt 500.000 đồng.

**Truy vết:** FR-007, FR-012 · MH-013 · `GET /checkout; POST /checkout/quote`. `Checkout_Controller` → `PhieuGiamGia_Service.xemTruoc` → Checkout repository và voucher · MariaDB. Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp. Ca thiết kế TC-016. Test repo: CheckoutPagesTest, ShippingFeePolicyTest.

![Hình 2.32. Hoạt động UC-016 – Tính lại báo giá và voucher](../assets/diagrams/uc-016-activity.png)

![Hình 2.33. Tuần tự UC-016 – Tính lại báo giá và voucher](../assets/diagrams/uc-016-sequence.png)

### UC-017. Đặt đơn COD

**Mục tiêu:** Đơn chờ xác nhận, thanh toán UNPAID. **Kích hoạt:** Kiểm tra giỏ và địa chỉ trên checkout. **Tác nhân:** Customer.

**Điều kiện trước:** Giỏ có hàng đủ tồn, địa chỉ thuộc Customer. **Dữ liệu:** ID địa chỉ, voucher tùy chọn, lựa chọn COD.

**Điều kiện sau:** Đơn chờ xác nhận, thanh toán UNPAID. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.18. Luồng chính UC-017**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Kiểm tra giỏ và địa chỉ trên checkout | Hiện các mục và số tiền tính server-side |
| B2 | Xác nhận đặt COD | Khóa SKU, tính lại tổng, lưu snapshot, trừ tồn, ghi thanh toán và cập nhật giỏ trong giao dịch |

**Ngoại lệ và luồng thay thế:** B2: thiếu tồn, địa chỉ sai hoặc voucher hết lượt thì rollback. **Kiểm tra và quy tắc:** Khóa theo thứ tự SKU, trừ tồn theo khóa đơn–SKU, không lấy giá từ client.

**Truy vết:** FR-007, FR-008, FR-012 · MH-013 · `POST /checkout`. `Checkout_Controller` → `DonHang_Service.datCOD` → DonHang_Repository, TonKho_Service, PhieuGiamGia_Service · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-017. Test repo: DonHangCOD_MariaDb_Test.

![Hình 2.34. Hoạt động UC-017 – Đặt đơn COD](../assets/diagrams/uc-017-activity.png)

![Hình 2.35. Tuần tự UC-017 – Đặt đơn COD](../assets/diagrams/uc-017-sequence.png)

### UC-018. Khởi tạo và thử lại MoMo

**Mục tiêu:** Có URL thanh toán và tồn giữ theo trạng thái. **Kích hoạt:** Chọn MoMo và xác nhận. **Tác nhân:** Customer; phối hợp MoMo hoặc adapter mock.

**Điều kiện trước:** MoMo được bật, giỏ và địa chỉ hợp lệ hoặc đơn mình được thử lại. **Dữ liệu:** Địa chỉ, giỏ, voucher hoặc ID đơn.

**Điều kiện sau:** Có URL thanh toán và tồn giữ theo trạng thái. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.19. Luồng chính UC-018**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn MoMo và xác nhận | Tạo đơn chờ thanh toán và giữ tồn/lượt voucher |
| B2 | Mở điểm thanh toán hoặc bấm thử lại khi đủ điều kiện | Tạo hoặc tái sử dụng lần thanh toán theo trạng thái |

**Ngoại lệ và luồng thay thế:** B1: hết tồn hoặc tính năng tắt; B2: cổng chưa rõ thì giữ để đối soát. **Kiểm tra và quy tắc:** Tạm giữ 15 phút theo thiết kế; chưa rõ kết quả không giải phóng chỉ do timeout trình duyệt.

**Truy vết:** FR-007, FR-009, FR-010 · MH-013, MH-016 · `POST /checkout; POST /orders/{id}/momo/retry; GET /payment/momo/mock/{id}`. `Checkout_Controller, Momo_Controller` → `DonHang_Service.datMomo → Momo_Facade.batDau` → TonKho_Service, ThanhToanMomo_Service · MariaDB; cổng thanh toán. P10 có mô phỏng; Sandbox thật BLOCKED [6]. Ca thiết kế TC-018. Test repo: Momo_MariaDb_Test.

![Hình 2.36. Hoạt động UC-018 – Khởi tạo và thử lại MoMo](../assets/diagrams/uc-018-activity.png)

![Hình 2.37. Tuần tự UC-018 – Khởi tạo và thử lại MoMo](../assets/diagrams/uc-018-sequence.png)

### UC-019. Xử lý IPN và đối soát MoMo

**Mục tiêu:** Đơn và thanh toán cập nhật theo kết quả tin cậy. **Kích hoạt:** Gửi thông báo hoặc yêu cầu truy vấn trạng thái. **Tác nhân:** MoMo; phối hợp Admin hoặc tác vụ định kỳ.

**Điều kiện trước:** Có attempt tương ứng với đơn và kênh đã cấu hình. **Dữ liệu:** Payload có chữ ký hoặc ID đơn đối soát.

**Điều kiện sau:** Đơn và thanh toán cập nhật theo kết quả tin cậy. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.20. Luồng chính UC-019**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Gửi thông báo hoặc yêu cầu truy vấn trạng thái | Xác thực chữ ký/lược đồ hoặc truy vấn cổng |
| B2 | Cung cấp kết quả tham chiếu và số tiền | Đối chiếu thực thể, trạng thái, chốt hoặc giải phóng đúng một lần |

**Ngoại lệ và luồng thay thế:** B1: chữ ký sai bị từ chối; B2: lặp, sai số tiền và thành công muộn xử lý riêng. **Kiểm tra và quy tắc:** Browser return hiển thị thông báo; chỉ kết quả đã xác thực quyết định giao dịch.

**Truy vết:** FR-009, FR-010 · MH-015, MH-016, MH-017, MH-036 · `POST /payment/momo/ipn; POST /admin/orders/{id}/momo/reconcile; GET /payment/momo/return`. `Momo_Controller` → `Momo_Facade.nhanIPN → ThanhToanMomo_Service.nhanIPN` → MariaDB và adapter MoMo. P10 có mô phỏng; Sandbox thật BLOCKED [6]. Ca thiết kế TC-019. Test repo: Momo_MariaDb_Test, MomoHttpContractTest.

![Hình 2.38. Hoạt động UC-019 – Xử lý IPN và đối soát MoMo](../assets/diagrams/uc-019-activity.png)

![Hình 2.39. Tuần tự UC-019 – Xử lý IPN và đối soát MoMo](../assets/diagrams/uc-019-sequence.png)

### UC-020. Xem lịch sử và chi tiết đơn

**Mục tiêu:** Hiển thị đúng đơn và thao tác được phép. **Kích hoạt:** Mở lịch sử. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer. **Dữ liệu:** ID đơn nếu xem chi tiết.

**Điều kiện sau:** Hiển thị đúng đơn và thao tác được phép. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.21. Luồng chính UC-020**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở lịch sử | Đọc các đơn thuộc Customer |
| B2 | Chọn đơn | Kiểm ownership và đọc dòng hàng, trạng thái, thanh toán |

**Ngoại lệ và luồng thay thế:** B2: ID của người khác hoặc không tồn tại trả 404. **Kiểm tra và quy tắc:** Order, Payment và Return có trạng thái riêng.

**Truy vết:** FR-013 · MH-014, MH-015, MH-036 · `GET /orders; GET /orders/{id}`. `DonHang_Controller` → `DonHang_Service.chiTietCustomer` → DonHang_Repository, QuyenDonHang_Service · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-020. Test repo: DonHangCOD_MariaDb_Test.

![Hình 2.40. Hoạt động UC-020 – Xem lịch sử và chi tiết đơn](../assets/diagrams/uc-020-activity.png)

![Hình 2.41. Tuần tự UC-020 – Xem lịch sử và chi tiết đơn](../assets/diagrams/uc-020-sequence.png)

### UC-021. Hủy đơn của mình

**Mục tiêu:** Đơn chuyển trạng thái hủy nếu hợp lệ. **Kích hoạt:** Mở đơn và xem khả năng hủy. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer có đơn thuộc sở hữu. **Dữ liệu:** ID đơn.

**Điều kiện sau:** Đơn chuyển trạng thái hủy nếu hợp lệ. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.22. Luồng chính UC-021**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở đơn và xem khả năng hủy | Tính khả năng hủy theo trạng thái |
| B2 | Gửi xác nhận hủy | Kiểm tra lại ownership, trạng thái và hoàn tài nguyên theo giao dịch |

**Ngoại lệ và luồng thay thế:** B2: đơn người khác trả 404; đã đóng gói hoặc trạng thái không cho phép thì bị chặn. **Kiểm tra và quy tắc:** Hoàn kho/voucher đúng một lần; đã thu tiền xem nhánh hoàn.

**Truy vết:** FR-015 · MH-015 · `POST /orders/{id}/cancel`. `DonHang_Controller` → `DonHang_Service.huyCustomer` → DonHang_Repository, TonKho_Service · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-021. Test repo: DonHangCOD_MariaDb_Test.

![Hình 2.42. Hoạt động UC-021 – Hủy đơn của mình](../assets/diagrams/uc-021-activity.png)

![Hình 2.43. Tuần tự UC-021 – Hủy đơn của mình](../assets/diagrams/uc-021-sequence.png)

### UC-022. Quản lý danh sách yêu thích

**Mục tiêu:** Danh sách hiện mục còn lưu. **Kích hoạt:** Chọn yêu thích trên sản phẩm. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer. **Dữ liệu:** ID sản phẩm, hành động thêm hoặc bỏ.

**Điều kiện sau:** Danh sách hiện mục còn lưu. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.23. Luồng chính UC-022**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn yêu thích trên sản phẩm | Tạo liên kết user–sản phẩm hợp lệ |
| B2 | Mở wishlist hoặc chọn bỏ | Đọc danh sách hoặc xóa liên kết của phiên |

**Ngoại lệ và luồng thay thế:** B1: sản phẩm không hợp lệ không được lưu; danh sách rỗng hiển thị chỉ dẫn. **Kiểm tra và quy tắc:** Khóa duy nhất theo người dùng và sản phẩm.

**Truy vết:** FR-016 · MH-003, MH-018 · `GET /account/wishlist; POST /account/wishlist/{id}; POST /account/wishlist/{id}/delete`. `SauMua_Controller` → `SauMua_Service.themYeuThich hoặc xoaYeuThich` → YeuThich_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-022. Test repo: SauMua_MariaDb_Test.

![Hình 2.44. Hoạt động UC-022 – Quản lý danh sách yêu thích](../assets/diagrams/uc-022-activity.png)

![Hình 2.45. Tuần tự UC-022 – Quản lý danh sách yêu thích](../assets/diagrams/uc-022-sequence.png)

### UC-023. Tạo đánh giá dòng hàng

**Mục tiêu:** Đánh giá của dòng hàng được ghi. **Kích hoạt:** Mở biểu mẫu từ đơn. **Tác nhân:** Customer.

**Điều kiện trước:** Chủ dòng hàng và đơn đã DELIVERED. **Dữ liệu:** ID dòng hàng, sao, bình luận.

**Điều kiện sau:** Đánh giá của dòng hàng được ghi. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.24. Luồng chính UC-023**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở biểu mẫu từ đơn | Kiểm đơn, người mua và khả năng đánh giá |
| B2 | Gửi sao và bình luận | Kiểm DTO và ghi một tài liệu chờ duyệt |

**Ngoại lệ và luồng thay thế:** B2: trùng dòng đơn, trạng thái sai hoặc Mongo bận thì thông báo lỗi. **Kiểm tra và quy tắc:** Mỗi dòng tối đa một đánh giá; 1–5 sao, nội dung tối đa 1.000 ký tự.

**Truy vết:** FR-016 · MH-003, MH-015, MH-019, MH-036 · `GET/POST /orders/items/{id}/review`. `SauMua_Controller` → `SauMua_Service.luuDanhGia` → MariaDB kiểm đơn; MongoDanhGia_Store ghi nội dung. Bằng chứng G1–G6/DATA-01 trên fixture [7, 9]. Ca thiết kế TC-023. Test repo: SauMua_MongoDanhGia_Test, MongoDanhGia_Store_Test.

![Hình 2.46. Hoạt động UC-023 – Tạo đánh giá dòng hàng](../assets/diagrams/uc-023-activity.png)

![Hình 2.47. Tuần tự UC-023 – Tạo đánh giá dòng hàng](../assets/diagrams/uc-023-sequence.png)

### UC-024. Sửa đánh giá đã gửi

**Mục tiêu:** Phiên bản đánh giá mới chờ duyệt. **Kích hoạt:** Mở đánh giá hiện có. **Tác nhân:** Customer.

**Điều kiện trước:** Đánh giá tồn tại và thuộc chủ dòng hàng đủ điều kiện. **Dữ liệu:** ID dòng, sao, nội dung, phiên bản theo form.

**Điều kiện sau:** Phiên bản đánh giá mới chờ duyệt. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.25. Luồng chính UC-024**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở đánh giá hiện có | Đọc nội dung và phiên bản |
| B2 | Gửi chỉnh sửa | Đối chiếu phiên bản, cập nhật nội dung và đưa về chờ duyệt |

**Ngoại lệ và luồng thay thế:** B2: phiên bản cũ hoặc kho lỗi thì không ghi đè. **Kiểm tra và quy tắc:** Giữ duy nhất theo dòng đơn; lần sửa phải duyệt lại.

**Truy vết:** FR-016 · MH-019 · `GET /orders/items/{id}/review; POST /orders/items/{id}/review/edit`. `SauMua_Controller` → `SauMua_Service.luuDanhGia` → MariaDB kiểm đơn; MongoDanhGia_Store. Bằng chứng G1–G6/DATA-01 trên fixture [7, 9]. Ca thiết kế TC-024. Test repo: SauMua_MongoDanhGia_Test.

![Hình 2.48. Hoạt động UC-024 – Sửa đánh giá đã gửi](../assets/diagrams/uc-024-activity.png)

![Hình 2.49. Tuần tự UC-024 – Sửa đánh giá đã gửi](../assets/diagrams/uc-024-sequence.png)

### UC-025. Gửi yêu cầu đổi trả

**Mục tiêu:** Yêu cầu được tạo để Admin xử lý. **Kích hoạt:** Mở form đổi trả. **Tác nhân:** Customer.

**Điều kiện trước:** Đơn thuộc Customer, đã giao và còn hạn. **Dữ liệu:** ID đơn, dòng hàng, lượng đề nghị, lý do.

**Điều kiện sau:** Yêu cầu được tạo để Admin xử lý. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.26. Luồng chính UC-025**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở form đổi trả | Kiểm điều kiện và hiển thị lượng có thể yêu cầu |
| B2 | Gửi các mục cần đổi trả | Xác minh số lượng, lý do và ghi yêu cầu |

**Ngoại lệ và luồng thay thế:** B1/B2: quá hạn hoặc số lượng không hợp lệ thì từ chối. **Kiểm tra và quy tắc:** Trong 7 ngày theo chính sách; lượng yêu cầu không vượt lượng còn đủ điều kiện.

**Truy vết:** FR-017 · MH-015, MH-020 · `GET/POST /orders/{id}/returns/new`. `SauMua_Controller` → `SauMua_Service.yeuCau` → DoiTra_Repository · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-025. Test repo: SauMua_MariaDb_Test.

![Hình 2.50. Hoạt động UC-025 – Gửi yêu cầu đổi trả](../assets/diagrams/uc-025-activity.png)

![Hình 2.51. Tuần tự UC-025 – Gửi yêu cầu đổi trả](../assets/diagrams/uc-025-sequence.png)

### UC-026. Theo dõi đổi trả

**Mục tiêu:** Customer biết tiến độ xử lý. **Kích hoạt:** Mở danh sách đổi trả. **Tác nhân:** Customer.

**Điều kiện trước:** Phiên Customer. **Dữ liệu:** ID yêu cầu tùy chọn.

**Điều kiện sau:** Customer biết tiến độ xử lý. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.27. Luồng chính UC-026**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách đổi trả | Hiển thị yêu cầu của phiên |
| B2 | Chọn yêu cầu | Kiểm quyền sở hữu và đọc trạng thái/mục trả |

**Ngoại lệ và luồng thay thế:** B2: ID ngoài phạm vi sở hữu trả 404. **Kiểm tra và quy tắc:** Tách trạng thái đổi trả khỏi thanh toán và giao hàng.

**Truy vết:** FR-017 · MH-021, MH-022 · `GET /account/returns; GET /account/returns/{id}`. `SauMua_Controller` → `SauMua_Service.chiTiet` → DoiTra_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-026. Test repo: SauMua_MariaDb_Test.

![Hình 2.52. Hoạt động UC-026 – Theo dõi đổi trả](../assets/diagrams/uc-026-activity.png)

![Hình 2.53. Tuần tự UC-026 – Theo dõi đổi trả](../assets/diagrams/uc-026-sequence.png)

### UC-027. Lưu danh mục, thương hiệu và sản phẩm

**Mục tiêu:** Danh sách quản trị phản ánh bản ghi mới. **Kích hoạt:** Chọn nhóm và thao tác tạo hoặc sửa. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; tham chiếu hợp lệ khi sửa sản phẩm. **Dữ liệu:** Section, tên, slug, trạng thái và dữ liệu đặc thù.

**Điều kiện sau:** Danh sách quản trị phản ánh bản ghi mới. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.28. Luồng chính UC-027**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Chọn nhóm và thao tác tạo hoặc sửa | Dựng form theo loại đối tượng |
| B2 | Gửi dữ liệu | Kiểm định dạng, trùng slug, FK và lưu |

**Ngoại lệ và luồng thay thế:** B2: slug trùng hoặc tham chiếu lỗi thì giữ form. **Kiểm tra và quy tắc:** Slug do server xác minh, các quan hệ catalog được kiểm ở DB.

**Truy vết:** FR-002 · MH-023, MH-024 · `GET /admin/catalog/{section}; GET/POST /admin/catalog/{section}/{new,{id}/edit}`. `AdminDanhMucSanPhamThuongHieu_Controller` → `DanhMucSanPhamThuongHieu_Service.save` → DanhMuc_Repository, ThuongHieu_Repository, SanPham_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-027. Test repo: DanhMucSanPhamThuongHieu_MariaDb_Test, AdminCatalogSecurityTest.

![Hình 2.54. Hoạt động UC-027 – Lưu danh mục, thương hiệu và sản phẩm](../assets/diagrams/uc-027-activity.png)

![Hình 2.55. Tuần tự UC-027 – Lưu danh mục, thương hiệu và sản phẩm](../assets/diagrams/uc-027-sequence.png)

### UC-028. Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ

**Mục tiêu:** Catalog công khai cập nhật tương ứng. **Kích hoạt:** Mở danh sách quản trị. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin và bản ghi tồn tại. **Dữ liệu:** Nhóm, ID.

**Điều kiện sau:** Catalog công khai cập nhật tương ứng. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.29. Luồng chính UC-028**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách quản trị | Hiển thị đối tượng và thao tác |
| B2 | Xác nhận thao tác xóa | Ngừng hiển thị sản phẩm hoặc xóa nhóm khi tham chiếu cho phép |

**Ngoại lệ và luồng thay thế:** B2: nhóm có sản phẩm tham chiếu bị từ chối xóa. **Kiểm tra và quy tắc:** Sản phẩm chuyển trạng thái để giữ lịch sử.

**Truy vết:** FR-002 · MH-023 · `POST /admin/catalog/{section}/{id}/delete`. `AdminDanhMucSanPhamThuongHieu_Controller` → `DanhMucSanPhamThuongHieu_Service.remove` → Repository catalog · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-028. Test repo: DanhMucSanPhamThuongHieu_MariaDb_Test.

![Hình 2.56. Hoạt động UC-028 – Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ](../assets/diagrams/uc-028-activity.png)

![Hình 2.57. Tuần tự UC-028 – Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ](../assets/diagrams/uc-028-sequence.png)

### UC-029. Lưu SKU, giá, tồn và ảnh

**Mục tiêu:** SKU hợp lệ hiển thị theo trạng thái. **Kích hoạt:** Mở danh sách và biểu mẫu SKU. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin và sản phẩm tồn tại. **Dữ liệu:** SKU, giá, tồn, ảnh tùy chọn, trạng thái và dữ liệu biến thể.

**Điều kiện sau:** SKU hợp lệ hiển thị theo trạng thái. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.30. Luồng chính UC-029**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách và biểu mẫu SKU | Kiểm quan hệ SKU–sản phẩm |
| B2 | Gửi dữ liệu và ảnh | Kiểm số lượng giữ, trùng SKU, định dạng & dung lượng; lưu ảnh bằng UUID |

**Ngoại lệ và luồng thay thế:** B2: ảnh sai định dạng, tồn thấp hơn lượng giữ hoặc trùng SKU trả lỗi. **Kiểm tra và quy tắc:** 0 ≤ tồn giữ ≤ tồn thực; MIME và phần mở rộng phải phù hợp.

**Truy vết:** FR-003 · MH-025, MH-026, MH-036 · `GET /admin/catalog/products/{productId}/variants; GET/POST đường dẫn new hoặc {variantId}/edit`. `AdminBienTheSanPham_Controller` → `BienTheSanPham_Service.luu` → BienTheSanPham_Repository · MariaDB; thư mục ảnh. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-029. Test repo: BienTheSanPham_MariaDb_Test.

![Hình 2.58. Hoạt động UC-029 – Lưu SKU, giá, tồn và ảnh](../assets/diagrams/uc-029-activity.png)

![Hình 2.59. Tuần tự UC-029 – Lưu SKU, giá, tồn và ảnh](../assets/diagrams/uc-029-sequence.png)

### UC-030. Ngừng hoạt động SKU

**Mục tiêu:** SKU dừng bán và giữ dữ liệu lịch sử. **Kích hoạt:** Mở danh sách SKU của sản phẩm. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin, SKU thuộc sản phẩm. **Dữ liệu:** ID sản phẩm và SKU.

**Điều kiện sau:** SKU dừng bán và giữ dữ liệu lịch sử. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.31. Luồng chính UC-030**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách SKU của sản phẩm | Dựng thao tác theo bản ghi |
| B2 | Chọn ngừng hoạt động | Kiểm SKU đúng chủ thể và cập nhật trạng thái |

**Ngoại lệ và luồng thay thế:** B2: SKU không thuộc sản phẩm hoặc điều kiện tồn giữ không cho phép thì từ chối. **Kiểm tra và quy tắc:** Ngừng hoạt động thay cho xóa lịch sử SKU.

**Truy vết:** FR-003 · MH-025 · `POST /admin/catalog/products/{productId}/variants/{variantId}/delete`. `AdminBienTheSanPham_Controller` → `BienTheSanPham_Service.ngungHoatDong` → BienTheSanPham_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-030. Test repo: BienTheSanPham_MariaDb_Test.

![Hình 2.60. Hoạt động UC-030 – Ngừng hoạt động SKU](../assets/diagrams/uc-030-activity.png)

![Hình 2.61. Tuần tự UC-030 – Ngừng hoạt động SKU](../assets/diagrams/uc-030-sequence.png)

### UC-031. Xử lý đơn và xác nhận thu tiền

**Mục tiêu:** Đơn tiến theo trạng thái đúng; COD được ghi PAID khi thu. **Kích hoạt:** Mở danh sách và chọn đơn. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; có đơn đang xử lý. **Dữ liệu:** ID đơn và trạng thái đích.

**Điều kiện sau:** Đơn tiến theo trạng thái đúng; COD được ghi PAID khi thu. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.32. Luồng chính UC-031**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở danh sách và chọn đơn | Đọc chi tiết và các chuyển trạng thái hợp lệ |
| B2 | Xác nhận trạng thái hoặc giao hàng và thu tiền COD | Kiểm chuyển trạng thái; cập nhật đơn và bản ghi liên quan theo giao dịch |

**Ngoại lệ và luồng thay thế:** B2: nhảy bước hoặc thao tác đơn đang chờ thanh toán không hợp lệ thì từ chối. **Kiểm tra và quy tắc:** Tách trạng thái đơn và thanh toán; giao COD và xác nhận thu tiền cùng transaction.

**Truy vết:** FR-011 · MH-014, MH-015 · `GET /admin/orders; GET /admin/orders/{id}; POST /admin/orders/{id}/status`. `AdminDonHang_Controller` → `DonHang_Service.chuyenAdmin` → DonHang_Repository và kho/thanh toán · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-031. Test repo: DonHangCOD_MariaDb_Test, Momo_MariaDb_Test.

![Hình 2.62. Hoạt động UC-031 – Xử lý đơn và xác nhận thu tiền](../assets/diagrams/uc-031-activity.png)

![Hình 2.63. Tuần tự UC-031 – Xử lý đơn và xác nhận thu tiền](../assets/diagrams/uc-031-sequence.png)

### UC-032. Khóa hoặc mở tài khoản

**Mục tiêu:** Tài khoản đích cập nhật trạng thái. **Kích hoạt:** Tìm tài khoản trong danh sách. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin và bản ghi đích tồn tại. **Dữ liệu:** ID tài khoản, cờ kích hoạt.

**Điều kiện sau:** Tài khoản đích cập nhật trạng thái. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.33. Luồng chính UC-032**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Tìm tài khoản trong danh sách | Hiển thị trạng thái tài khoản |
| B2 | Gửi thao tác khóa hoặc mở | Kiểm quyền, phiên bản phiên và mức thay đổi được phép |

**Ngoại lệ và luồng thay thế:** B2: Admin tự khóa hoặc phiên Admin lỗi thời thì bị chặn. **Kiểm tra và quy tắc:** Khóa tăng phiên bản xác thực, mở không làm phiên cũ sống lại.

**Truy vết:** FR-021 · MH-027 · `GET /admin/users; POST /admin/users/{id}/status`. `AdminNguoiDung_Controller` → `NguoiDung_Service.datTrangThai` → NguoiDung_Repository · MariaDB. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-032. Test repo: XacThuc_MariaDb_Test, AdminServiceMethodSecurityTest.

![Hình 2.64. Hoạt động UC-032 – Khóa hoặc mở tài khoản](../assets/diagrams/uc-032-activity.png)

![Hình 2.65. Tuần tự UC-032 – Khóa hoặc mở tài khoản](../assets/diagrams/uc-032-sequence.png)

### UC-033. Yêu cầu gửi link hỗ trợ mật khẩu

**Mục tiêu:** Link được gửi khi điều kiện và SMTP cho phép. **Kích hoạt:** Mở chi tiết tài khoản. **Tác nhân:** Admin; phối hợp SMTP.

**Điều kiện trước:** Phiên Admin, Customer đích đủ điều kiện. **Dữ liệu:** ID tài khoản, lý do hỗ trợ.

**Điều kiện sau:** Link được gửi khi điều kiện và SMTP cho phép. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.34. Luồng chính UC-033**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở chi tiết tài khoản | Hiển thị thông tin/phương thức hỗ trợ khả dụng |
| B2 | Gửi yêu cầu với lý do | Kiểm trạng thái, giới hạn gửi và ghi nhật ký phù hợp |

**Ngoại lệ và luồng thay thế:** B2: tài khoản không đủ điều kiện hoặc SMTP lỗi có phản hồi. **Kiểm tra và quy tắc:** Admin chỉ yêu cầu hỗ trợ, không biết token hoặc đặt hộ mật khẩu.

**Truy vết:** FR-021 · MH-027, MH-028 · `GET /admin/users/{id}; POST /admin/users/{id}/password-reset`. `AdminBaoMatTaiKhoan_Controller` → `MatKhau_Service.adminYeuCau` → MariaDB, SMTP. AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện. Ca thiết kế TC-033. Test repo: XacThucDaPhuongThuc_MariaDb_Test.

![Hình 2.66. Hoạt động UC-033 – Yêu cầu gửi link hỗ trợ mật khẩu](../assets/diagrams/uc-033-activity.png)

![Hình 2.67. Tuần tự UC-033 – Yêu cầu gửi link hỗ trợ mật khẩu](../assets/diagrams/uc-033-sequence.png)

### UC-034. Tạo, sửa và ngừng voucher

**Mục tiêu:** Voucher hợp lệ được lưu. **Kích hoạt:** Mở biểu mẫu. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin. **Dữ liệu:** Mã, loại, mức, ngưỡng, trần, thời hạn, lượt, trạng thái.

**Điều kiện sau:** Voucher hợp lệ được lưu. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.35. Luồng chính UC-034**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở biểu mẫu | Hiển thị dữ liệu và trạng thái hiện thời |
| B2 | Gửi thông tin voucher | Kiểm loại, tỷ lệ, số lượt đã dùng/giữ, thời hạn và mã |

**Ngoại lệ và luồng thay thế:** B2: lỗi trùng, giá trị, khoảng thời gian hoặc giới hạn thì giữ form. **Kiểm tra và quy tắc:** FIXED/PERCENT; thời gian nhập UTC; ngừng qua cờ hoạt động.

**Truy vết:** FR-012 · MH-029, MH-030 · `GET /admin/vouchers; GET/POST /admin/vouchers/{new,{id}/edit}`. `AdminPhieuGiamGia_Controller` → `PhieuGiamGia_Service.luuAdmin` → PhieuGiamGia_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-034. Test repo: PhieuGiamGia_MariaDb_Test.

![Hình 2.68. Hoạt động UC-034 – Tạo, sửa và ngừng voucher](../assets/diagrams/uc-034-activity.png)

![Hình 2.69. Tuần tự UC-034 – Tạo, sửa và ngừng voucher](../assets/diagrams/uc-034-sequence.png)

### UC-035. Xóa voucher chưa có lịch sử

**Mục tiêu:** Voucher chưa có lịch sử được xóa. **Kích hoạt:** Xem mục voucher. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; voucher tồn tại. **Dữ liệu:** ID voucher.

**Điều kiện sau:** Voucher chưa có lịch sử được xóa. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.36. Luồng chính UC-035**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Xem mục voucher | Hiển thị voucher và thao tác |
| B2 | Xác nhận xóa | Khóa và kiểm mức sử dụng/tham chiếu |

**Ngoại lệ và luồng thay thế:** B2: có lịch sử hoặc tham chiếu thì từ chối. **Kiểm tra và quy tắc:** Ngừng hoạt động là thao tác áp dụng với voucher cần giữ lịch sử.

**Truy vết:** FR-012 · MH-029 · `POST /admin/vouchers/{id}/delete`. `AdminPhieuGiamGia_Controller` → `PhieuGiamGia_Service.xoaAdmin` → PhieuGiamGia_Repository · MariaDB. Code và test liên quan; xem checkpoint khi có [4, 6–9]. Ca thiết kế TC-035. Test repo: PhieuGiamGia_MariaDb_Test.

![Hình 2.70. Hoạt động UC-035 – Xóa voucher chưa có lịch sử](../assets/diagrams/uc-035-activity.png)

![Hình 2.71. Tuần tự UC-035 – Xóa voucher chưa có lịch sử](../assets/diagrams/uc-035-sequence.png)

### UC-036. Duyệt hoặc ẩn đánh giá

**Mục tiêu:** Đánh giá đã duyệt có thể hiển thị công khai. **Kích hoạt:** Lọc danh sách đánh giá. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; kho review khả dụng. **Dữ liệu:** ID document, cờ hiển thị và phiên bản.

**Điều kiện sau:** Đánh giá đã duyệt có thể hiển thị công khai. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.37. Luồng chính UC-036**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Lọc danh sách đánh giá | Đọc document theo trạng thái, sản phẩm và trang |
| B2 | Chọn duyệt hoặc ẩn | Kiểm phiên bản và ghi trạng thái |

**Ngoại lệ và luồng thay thế:** B2: phiên bản cũ hoặc Mongo không sẵn sàng thì hiện lỗi. **Kiểm tra và quy tắc:** Duyệt phiên bản cụ thể; sửa nội dung cần duyệt lại.

**Truy vết:** FR-016 · MH-031 · `GET /admin/reviews; POST /admin/reviews/{id}/visibility`. `AdminSauMua_Controller` → `SauMua_Service.datHienThi` → MongoDanhGia_Store. Bằng chứng G1–G6/DATA-01 trên fixture [7, 9]. Ca thiết kế TC-036. Test repo: SauMua_MongoDanhGia_Test, AdminDanhGiaPagesTest.

![Hình 2.72. Hoạt động UC-036 – Duyệt hoặc ẩn đánh giá](../assets/diagrams/uc-036-activity.png)

![Hình 2.73. Tuần tự UC-036 – Duyệt hoặc ẩn đánh giá](../assets/diagrams/uc-036-sequence.png)

### UC-037. Xử lý yêu cầu đổi trả

**Mục tiêu:** Customer theo dõi trạng thái mới. **Kích hoạt:** Mở yêu cầu cụ thể. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; yêu cầu tồn tại. **Dữ liệu:** ID yêu cầu, trạng thái đích.

**Điều kiện sau:** Customer theo dõi trạng thái mới. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.38. Luồng chính UC-037**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở yêu cầu cụ thể | Hiển thị mục và bước tiếp theo |
| B2 | Xác nhận quyết định hoặc tiến độ | Kiểm chuyển trạng thái và lưu kết quả |

**Ngoại lệ và luồng thay thế:** B2: chuyển trạng thái sai bị từ chối. **Kiểm tra và quy tắc:** Quy trình thủ công, không tự nhập lại kho hoặc đổi thanh toán.

**Truy vết:** FR-017 · MH-021, MH-022 · `GET /admin/returns; GET /admin/returns/{id}; POST /admin/returns/{id}/status`. `AdminSauMua_Controller` → `SauMua_Service.chuyenDoiTra` → DoiTra_Repository · MariaDB. Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6]. Ca thiết kế TC-037. Test repo: SauMua_MariaDb_Test.

![Hình 2.74. Hoạt động UC-037 – Xử lý yêu cầu đổi trả](../assets/diagrams/uc-037-activity.png)

![Hình 2.75. Tuần tự UC-037 – Xử lý yêu cầu đổi trả](../assets/diagrams/uc-037-sequence.png)

### UC-038. Xem thống kê theo kỳ

**Mục tiêu:** Hiển thị KPI từ dữ liệu hợp lệ. **Kích hoạt:** Mở dashboard. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin. **Dữ liệu:** Khoảng ngày và ngưỡng tồn.

**Điều kiện sau:** Hiển thị KPI từ dữ liệu hợp lệ. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.39. Luồng chính UC-038**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở dashboard | Đọc kỳ mặc định và KPI |
| B2 | Đổi kỳ hoặc ngưỡng | Xác thực bộ lọc, tính KPI, so sánh kỳ, báo tình trạng dữ liệu |

**Ngoại lệ và luồng thay thế:** B2: bộ lọc sai kèm phản hồi; Mongo lỗi thì phần review unavailable. **Kiểm tra và quy tắc:** Kỳ theo múi giờ Việt Nam; doanh thu dùng điều kiện thanh toán đã thu.

**Truy vết:** FR-014 · MH-032 · `GET /admin/dashboard`. `AdminTongQuan_Controller` → `ThongKe_Service.tongQuan` → ThongKe_Repository · MariaDB; MongoDanhGia_Store. Bằng chứng G1–G6/DATA-01 trên fixture [7, 9]. Ca thiết kế TC-038. Test repo: ThongKe_MariaDb_Test, ThongKeServiceTest.

![Hình 2.76. Hoạt động UC-038 – Xem thống kê theo kỳ](../assets/diagrams/uc-038-activity.png)

![Hình 2.77. Tuần tự UC-038 – Xem thống kê theo kỳ](../assets/diagrams/uc-038-sequence.png)

### UC-039. Tra cứu FAQ và hỏi trợ lý catalog

**Mục tiêu:** Câu trả lời gắn nguồn hoặc thông báo thiếu thông tin. **Kích hoạt:** Mở trang tư vấn. **Tác nhân:** Khách truy cập; phối hợp Ollama khi bật RAG.

**Điều kiện trước:** Catalog/FAQ có nguồn; tùy chọn RAG đã bật nếu dùng. **Dữ liệu:** Câu hỏi văn bản.

**Điều kiện sau:** Câu trả lời gắn nguồn hoặc thông báo thiếu thông tin. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.40. Luồng chính UC-039**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở trang tư vấn | Hiển thị chế độ và form |
| B2 | Gửi câu hỏi | Tra FAQ/căn cứ catalog; RAG truy xuất khi bật và đọc lại giá/tồn từ nguồn |

**Ngoại lệ và luồng thay thế:** B2: dữ liệu không đủ hoặc AI không khả dụng thì dùng fallback phù hợp. **Kiểm tra và quy tắc:** Không tự ghi dữ liệu giao dịch hay chẩn đoán da.

**Truy vết:** FR-018 · MH-033 · `GET/POST /chat`. `TuVan_Controller` → `TuVan_Service.hoi` → FAQ và catalog · MariaDB; vector store và Ollama tùy cấu hình. P10 FAQ và RAG với Ollama mô phỏng [6]. Ca thiết kế TC-039. Test repo: TuVanFaq_MariaDb_Test, TuVanRag_MariaDb_Test.

![Hình 2.78. Hoạt động UC-039 – Tra cứu FAQ và hỏi trợ lý catalog](../assets/diagrams/uc-039-activity.png)

![Hình 2.79. Tuần tự UC-039 – Tra cứu FAQ và hỏi trợ lý catalog](../assets/diagrams/uc-039-sequence.png)

### UC-040. Nạp lại nguồn tư vấn

**Mục tiêu:** Trạng thái nạp lại được phản ánh. **Kích hoạt:** Mở quản trị tư vấn. **Tác nhân:** Admin.

**Điều kiện trước:** Phiên Admin; RAG bật nếu nạp vector. **Dữ liệu:** Yêu cầu nạp lại.

**Điều kiện sau:** Trạng thái nạp lại được phản ánh. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.41. Luồng chính UC-040**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở quản trị tư vấn | Hiển thị chế độ và trạng thái dữ liệu |
| B2 | Chọn nạp lại | Đọc catalog/FAQ và cập nhật chỉ mục khi chế độ cho phép |

**Ngoại lệ và luồng thay thế:** B2: tắt RAG hoặc provider lỗi thì không khẳng định chỉ mục mới thành công. **Kiểm tra và quy tắc:** Nguồn từ catalog/FAQ có thể kiểm chứng.

**Truy vết:** FR-018 · MH-035 · `GET /admin/ai; POST /admin/ai/reindex`. `AdminTuVan_Controller` → `TuVan_Service.napLai` → MariaDB và vector store tùy cấu hình. P10 FAQ và RAG với Ollama mô phỏng [6]. Ca thiết kế TC-040. Test repo: TuVanRag_MariaDb_Test.

![Hình 2.80. Hoạt động UC-040 – Nạp lại nguồn tư vấn](../assets/diagrams/uc-040-activity.png)

![Hình 2.81. Tuần tự UC-040 – Nạp lại nguồn tư vấn](../assets/diagrams/uc-040-sequence.png)

### UC-041. Gửi biểu mẫu tư vấn da

**Mục tiêu:** Hiển thị kết quả từ bản ghi sản phẩm hoặc phản hồi thiếu dữ liệu. **Kích hoạt:** Mở biểu mẫu tư vấn da. **Tác nhân:** Khách truy cập; phối hợp Ollama khi bật mô hình.

**Điều kiện trước:** Biểu mẫu có dữ liệu hợp lệ; cần provider để xếp hạng khi có ứng viên. **Dữ liệu:** Loại da, vấn đề, độ nhạy cảm, nhu cầu.

**Điều kiện sau:** Hiển thị kết quả từ bản ghi sản phẩm hoặc phản hồi thiếu dữ liệu. Khi thất bại, áp dụng phản hồi ở nhánh tương ứng.

**Bảng 2.42. Luồng chính UC-041**

| Bước | Actor | System |
| --- | --- | --- |
| B1 | Mở biểu mẫu tư vấn da | Hiển thị trường nhập và mô tả |
| B2 | Gửi thông tin | Kiểm DTO, lấy tối đa 8 ứng viên từ catalog, gọi mô hình chọn tối đa 3 mã và kiểm mã thuộc danh sách |

**Ngoại lệ và luồng thay thế:** B2: không có ứng viên thì phản hồi theo catalog; lỗi provider hoặc dạng kết quả sai thì hiện lỗi. **Kiểm tra và quy tắc:** Khác luồng chatbot FAQ/RAG; mô tả vấn đề không quá 1.000 ký tự.

**Truy vết:** FR-022 · MH-034 · `GET/POST /tu-van-da`. `TuVanDa_Controller` → `TuVanDaService.tuVan` → BienTheSanPham_Repository · MariaDB; RagProvider.chat qua Ollama. Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp. Ca thiết kế TC-041. Test repo: TuVanDaControllerTest, TuVanDaServiceTest.

![Hình 2.82. Hoạt động UC-041 – Gửi biểu mẫu tư vấn da](../assets/diagrams/uc-041-activity.png)

![Hình 2.83. Tuần tự UC-041 – Gửi biểu mẫu tư vấn da](../assets/diagrams/uc-041-sequence.png)
