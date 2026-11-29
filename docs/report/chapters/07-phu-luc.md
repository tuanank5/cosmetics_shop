# PHỤ LỤC

## A. Cài đặt và thao tác demo

1. Chuẩn bị JDK 21, Maven 3.9+, MariaDB và cơ sở dữ liệu dev riêng đã được cấp quyền. Đặt biến môi trường trong tiến trình khởi chạy. Dùng V1–V7 theo Flyway và giữ JPA validate [1].
2. Chạy `powershell -File scripts/p00.ps1 -Task run`, sau đó mở `http://localhost:8080/` và `/products`. Hướng dẫn runbook P10 nêu cách chuẩn bị catalog fixture và cấp quyền Admin. Với data thử, dùng schema cô lập theo cờ của từng suite.
3. Chọn sản phẩm/SKU, thêm giỏ Guest, đăng nhập Customer thử nghiệm, chọn hoặc tạo địa chỉ, báo giá và đặt COD. Trong phiên Admin riêng, mở đơn, xác nhận, đóng gói, giao và xác nhận đã thu. Customer quay lại lịch sử để đối chiếu.
4. Khi cần review, chạy MongoDB và kiểm bộ index theo runbook. Khi cần đăng ký, đặt Redis và SMTP trong môi trường thử. Kích hoạt MoMo mock hoặc AI chỉ theo runbook và ghi rõ mode. Giữ mọi bí mật ngoài tài liệu, repo và log.

| Biến (nhóm) | Ví dụ và cách dùng |
| --- | --- |
| SPRING_PROFILES_ACTIVE, DB_URL, DB_USER, DB_PASSWORD | dev; jdbc:mariadb://localhost:3306/beautyshop_demo; user và mật khẩu theo môi trường |
| MONGODB_URI | mongodb://127.0.0.1:27017/beautyshop_demo trong demo tách biệt |
| AUTH_PUBLIC_URL, REDIS_HOST, REDIS_PORT, REDIS_USERNAME, REDIS_PASSWORD, REDIS_SSL_ENABLED | http://localhost:8080; 127.0.0.1:6379; thông tin đăng nhập và TLS theo môi trường |
| MAIL_HOST, MAIL_PORT, MAIL_USERNAME, MAIL_PASSWORD, MAIL_FROM, MAIL_SMTP_AUTH, MAIL_SMTP_STARTTLS | Mailpit ở 127.0.0.1:1025 với auth/TLS false cho môi trường mô phỏng có kiểm soát |
| GOOGLE_CLIENT_ID, GOOGLE_CLIENT_SECRET, GITHUB_CLIENT_ID, GITHUB_CLIENT_SECRET | Chỉ cấp theo provider trong biến môi trường |
| MOMO_ENABLED, MOMO_MODE, MOMO_PARTNER_CODE, MOMO_ACCESS_KEY, MOMO_SECRET_KEY, MOMO_REDIRECT_URL, MOMO_IPN_URL | Tắt mặc định hoặc dùng mode mock trong fixture; Sandbox thật cần thông số riêng |
| AI_ENABLED, AI_PROVIDER, OLLAMA_BASE_URL, OLLAMA_CHAT_MODEL, OLLAMA_EMBED_MODEL | FAQ ở mặc định; bật Ollama theo hướng dẫn P09 |
| P01_MARIADB_TEST, P23_MONGO_TEST | Bật cho suite tích hợp khi có fixture cô lập đã cấu hình |

## B. Bảng route và truy vết

Bảng chi tiết dưới đây giữ các đường dẫn theo nhóm nghiệp vụ và cơ chế thực thi. Với nhóm tạo/sửa, ký pháp `{new,{id}/edit}` biểu diễn hai đường dẫn tương ứng. Sổ màn hình tại mục 3.4 bổ sung các trang chia sẻ template.

| UC | HTTP / route | Xử lý | Màn hình |
| --- | --- | --- | --- |
| UC-001 | GET /products | CuaHang_Controller | MH-001, MH-002 |
| UC-002 | GET /products/{slug} | CuaHang_Controller | MH-001, MH-003 |
| UC-003 | GET/POST /register; POST /register/{verify-otp,resend-otp,cancel} | TaiKhoan_Controller | MH-005 |
| UC-004 | GET/POST /login | Bootstrap_Controller | MH-004, MH-036 |
| UC-005 | POST /logout | Spring Security | — |
| UC-006 | GET /oauth2/authorization/{provider}; GET /login/oauth2/code/{registrationId} | Spring Security | MH-004 |
| UC-007 | GET/POST /forgot-password | DatLaiMatKhau_Controller | MH-006 |
| UC-008 | GET/POST /reset-password | DatLaiMatKhau_Controller | MH-007 |
| UC-009 | GET /account/security; POST /account/security/password | BaoMatTaiKhoan_Controller | MH-008 |
| UC-010 | POST /account/security/oauth/{provider}; POST /account/security/{oauth/confirm,email/send,email/verify,reauth/password} | BaoMatTaiKhoan_Controller | MH-008 |
| UC-011 | POST /account/security/oauth/{provider}/unlink | BaoMatTaiKhoan_Controller | MH-008 |
| UC-012 | GET/POST /account | TaiKhoan_Controller | MH-009 |
| UC-013 | GET /account/addresses; GET/POST /account/addresses/{new,{id}/edit} | DiaChiNguoiDung_Controller | MH-010, MH-011 |
| UC-014 | POST /account/addresses/{id}/delete | DiaChiNguoiDung_Controller | MH-010 |
| UC-015 | GET /cart; POST /cart/items; POST /cart/items/{variant}/quantity | GioHang_Controller | MH-003, MH-012, MH-036 |
| UC-016 | GET /checkout; POST /checkout/quote | Checkout_Controller | MH-013 |
| UC-017 | POST /checkout | Checkout_Controller | MH-013 |
| UC-018 | POST /checkout; POST /orders/{id}/momo/retry; GET /payment/momo/mock/{id} | Checkout_Controller, Momo_Controller | MH-013, MH-016 |
| UC-019 | POST /payment/momo/ipn; POST /admin/orders/{id}/momo/reconcile; GET /payment/momo/return | Momo_Controller | MH-015, MH-016, MH-017, MH-036 |
| UC-020 | GET /orders; GET /orders/{id} | DonHang_Controller | MH-014, MH-015, MH-036 |
| UC-021 | POST /orders/{id}/cancel | DonHang_Controller | MH-015 |
| UC-022 | GET /account/wishlist; POST /account/wishlist/{id}; POST /account/wishlist/{id}/delete | SauMua_Controller | MH-003, MH-018 |
| UC-023 | GET/POST /orders/items/{id}/review | SauMua_Controller | MH-003, MH-015, MH-019, MH-036 |
| UC-024 | GET /orders/items/{id}/review; POST /orders/items/{id}/review/edit | SauMua_Controller | MH-019 |
| UC-025 | GET/POST /orders/{id}/returns/new | SauMua_Controller | MH-015, MH-020 |
| UC-026 | GET /account/returns; GET /account/returns/{id} | SauMua_Controller | MH-021, MH-022 |
| UC-027 | GET /admin/catalog/{section}; GET/POST /admin/catalog/{section}/{new,{id}/edit} | AdminDanhMucSanPhamThuongHieu_Controller | MH-023, MH-024 |
| UC-028 | POST /admin/catalog/{section}/{id}/delete | AdminDanhMucSanPhamThuongHieu_Controller | MH-023 |
| UC-029 | GET /admin/catalog/products/{productId}/variants; GET/POST đường dẫn new hoặc {variantId}/edit | AdminBienTheSanPham_Controller | MH-025, MH-026, MH-036 |
| UC-030 | POST /admin/catalog/products/{productId}/variants/{variantId}/delete | AdminBienTheSanPham_Controller | MH-025 |
| UC-031 | GET /admin/orders; GET /admin/orders/{id}; POST /admin/orders/{id}/status | AdminDonHang_Controller | MH-014, MH-015 |
| UC-032 | GET /admin/users; POST /admin/users/{id}/status | AdminNguoiDung_Controller | MH-027 |
| UC-033 | GET /admin/users/{id}; POST /admin/users/{id}/password-reset | AdminBaoMatTaiKhoan_Controller | MH-027, MH-028 |
| UC-034 | GET /admin/vouchers; GET/POST /admin/vouchers/{new,{id}/edit} | AdminPhieuGiamGia_Controller | MH-029, MH-030 |
| UC-035 | POST /admin/vouchers/{id}/delete | AdminPhieuGiamGia_Controller | MH-029 |
| UC-036 | GET /admin/reviews; POST /admin/reviews/{id}/visibility | AdminSauMua_Controller | MH-031 |
| UC-037 | GET /admin/returns; GET /admin/returns/{id}; POST /admin/returns/{id}/status | AdminSauMua_Controller | MH-021, MH-022 |
| UC-038 | GET /admin/dashboard | AdminTongQuan_Controller | MH-032 |
| UC-039 | GET/POST /chat | TuVan_Controller | MH-033 |
| UC-040 | GET /admin/ai; POST /admin/ai/reindex | AdminTuVan_Controller | MH-035 |
| UC-041 | GET/POST /tu-van-da | TuVanDa_Controller | MH-034 |

| FR | UC | Màn hình / API | Service / dữ liệu | TC / mức |
| --- | --- | --- | --- | --- |
| FR-004 | UC-001 | MH-001, MH-002 · GET /products | CuaHang_Service.timSanPham · CuaHang_Repository · MariaDB | TC-001: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-004 | UC-002 | MH-001, MH-003 · GET /products/{slug} | CuaHang_Service.chiTiet · CuaHang_Repository, BienTheSanPham_Repository · MariaDB | TC-002: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-005 | UC-003 | MH-005 · GET/POST /register; POST /register/{verify-otp,resend-otp,cancel} | NguoiDung_Service.dangKyDaXacThuc · Redis, SMTP, NguoiDung_Repository · MariaDB | TC-003: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005, FR-006 | UC-004 | MH-004, MH-036 · GET/POST /login | Spring Security Form Login → LoginSuccess_Handler · NguoiDung_Repository, GioHang_Repository · MariaDB | TC-004: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-005 |  · POST /logout | LogoutFilter · HTTP session | TC-005: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-006 | MH-004 · GET /oauth2/authorization/{provider}; GET /login/oauth2/code/{registrationId} | OAuth2NguoiDung_Service → OAuth2ThaoTac · Provider OAuth, danh_tinh_oauth · MariaDB | TC-006: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-007 | MH-006 · GET/POST /forgot-password | MatKhau_Service.quenMatKhau · Redis, MariaDB, SMTP | TC-007: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-008 | MH-007 · GET/POST /reset-password | MatKhau_Service.datLai · YeuCauDatLaiMatKhau_Repository · MariaDB | TC-008: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-009 | MH-008 · GET /account/security; POST /account/security/password | MatKhau_Service.doi · NguoiDung_Repository, nhat_ky_quan_tri · MariaDB | TC-009: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-010 | MH-008 · POST /account/security/oauth/{provider}; POST /account/security/{oauth/confirm,email/send,email/verify,reauth/password} | OAuth2ThaoTac · danh_tinh_oauth · MariaDB | TC-010: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-005 | UC-011 | MH-008 · POST /account/security/oauth/{provider}/unlink | OAuth2ThaoTac · danh_tinh_oauth · MariaDB | TC-011: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-020 | UC-012 | MH-009 · GET/POST /account | NguoiDung_Service.capNhatHoSo · NguoiDung_Repository · MariaDB | TC-012: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-020 | UC-013 | MH-010, MH-011 · GET /account/addresses; GET/POST /account/addresses/{new,{id}/edit} | DiaChiNguoiDung_Service.luu · DiaChiNguoiDung_Repository · MariaDB | TC-013: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-020 | UC-014 | MH-010 · POST /account/addresses/{id}/delete | DiaChiNguoiDung_Service.xoa · DiaChiNguoiDung_Repository · MariaDB | TC-014: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-006 | UC-015 | MH-003, MH-012, MH-036 · GET /cart; POST /cart/items; POST /cart/items/{variant}/quantity | GioHang_Service.datSoLuongCustomer hoặc datSoLuongKhach · HTTP session hoặc GioHang_Repository · MariaDB | TC-015: NOT RUN cho ca thủ công; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| FR-007, FR-012 | UC-016 | MH-013 · GET /checkout; POST /checkout/quote | PhieuGiamGia_Service.xemTruoc · Checkout repository và voucher · MariaDB | TC-016: NOT RUN cho ca thủ công; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| FR-007, FR-008, FR-012 | UC-017 | MH-013 · POST /checkout | DonHang_Service.datCOD · DonHang_Repository, TonKho_Service, PhieuGiamGia_Service · MariaDB | TC-017: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-007, FR-009, FR-010 | UC-018 | MH-013, MH-016 · POST /checkout; POST /orders/{id}/momo/retry; GET /payment/momo/mock/{id} | DonHang_Service.datMomo → Momo_Facade.batDau · TonKho_Service, ThanhToanMomo_Service · MariaDB; cổng thanh toán | TC-018: NOT RUN cho ca thủ công; P10 có mô phỏng; Sandbox thật BLOCKED [6] |
| FR-009, FR-010 | UC-019 | MH-015, MH-016, MH-017, MH-036 · POST /payment/momo/ipn; POST /admin/orders/{id}/momo/reconcile; GET /payment/momo/return | Momo_Facade.nhanIPN → ThanhToanMomo_Service.nhanIPN · MariaDB và adapter MoMo | TC-019: NOT RUN cho ca thủ công; P10 có mô phỏng; Sandbox thật BLOCKED [6] |
| FR-013 | UC-020 | MH-014, MH-015, MH-036 · GET /orders; GET /orders/{id} | DonHang_Service.chiTietCustomer · DonHang_Repository, QuyenDonHang_Service · MariaDB | TC-020: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-015 | UC-021 | MH-015 · POST /orders/{id}/cancel | DonHang_Service.huyCustomer · DonHang_Repository, TonKho_Service · MariaDB | TC-021: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-016 | UC-022 | MH-003, MH-018 · GET /account/wishlist; POST /account/wishlist/{id}; POST /account/wishlist/{id}/delete | SauMua_Service.themYeuThich hoặc xoaYeuThich · YeuThich_Repository · MariaDB | TC-022: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-016 | UC-023 | MH-003, MH-015, MH-019, MH-036 · GET/POST /orders/items/{id}/review | SauMua_Service.luuDanhGia · MariaDB kiểm đơn; MongoDanhGia_Store ghi nội dung | TC-023: NOT RUN cho ca thủ công; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| FR-016 | UC-024 | MH-019 · GET /orders/items/{id}/review; POST /orders/items/{id}/review/edit | SauMua_Service.luuDanhGia · MariaDB kiểm đơn; MongoDanhGia_Store | TC-024: NOT RUN cho ca thủ công; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| FR-017 | UC-025 | MH-015, MH-020 · GET/POST /orders/{id}/returns/new | SauMua_Service.yeuCau · DoiTra_Repository · MariaDB | TC-025: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-017 | UC-026 | MH-021, MH-022 · GET /account/returns; GET /account/returns/{id} | SauMua_Service.chiTiet · DoiTra_Repository · MariaDB | TC-026: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-002 | UC-027 | MH-023, MH-024 · GET /admin/catalog/{section}; GET/POST /admin/catalog/{section}/{new,{id}/edit} | DanhMucSanPhamThuongHieu_Service.save · DanhMuc_Repository, ThuongHieu_Repository, SanPham_Repository · MariaDB | TC-027: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-002 | UC-028 | MH-023 · POST /admin/catalog/{section}/{id}/delete | DanhMucSanPhamThuongHieu_Service.remove · Repository catalog · MariaDB | TC-028: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-003 | UC-029 | MH-025, MH-026, MH-036 · GET /admin/catalog/products/{productId}/variants; GET/POST đường dẫn new hoặc {variantId}/edit | BienTheSanPham_Service.luu · BienTheSanPham_Repository · MariaDB; thư mục ảnh | TC-029: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-003 | UC-030 | MH-025 · POST /admin/catalog/products/{productId}/variants/{variantId}/delete | BienTheSanPham_Service.ngungHoatDong · BienTheSanPham_Repository · MariaDB | TC-030: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-011 | UC-031 | MH-014, MH-015 · GET /admin/orders; GET /admin/orders/{id}; POST /admin/orders/{id}/status | DonHang_Service.chuyenAdmin · DonHang_Repository và kho/thanh toán · MariaDB | TC-031: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-021 | UC-032 | MH-027 · GET /admin/users; POST /admin/users/{id}/status | NguoiDung_Service.datTrangThai · NguoiDung_Repository · MariaDB | TC-032: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-021 | UC-033 | MH-027, MH-028 · GET /admin/users/{id}; POST /admin/users/{id}/password-reset | MatKhau_Service.adminYeuCau · MariaDB, SMTP | TC-033: NOT RUN cho ca thủ công; AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| FR-012 | UC-034 | MH-029, MH-030 · GET /admin/vouchers; GET/POST /admin/vouchers/{new,{id}/edit} | PhieuGiamGia_Service.luuAdmin · PhieuGiamGia_Repository · MariaDB | TC-034: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-012 | UC-035 | MH-029 · POST /admin/vouchers/{id}/delete | PhieuGiamGia_Service.xoaAdmin · PhieuGiamGia_Repository · MariaDB | TC-035: NOT RUN cho ca thủ công; Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| FR-016 | UC-036 | MH-031 · GET /admin/reviews; POST /admin/reviews/{id}/visibility | SauMua_Service.datHienThi · MongoDanhGia_Store | TC-036: NOT RUN cho ca thủ công; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| FR-017 | UC-037 | MH-021, MH-022 · GET /admin/returns; GET /admin/returns/{id}; POST /admin/returns/{id}/status | SauMua_Service.chuyenDoiTra · DoiTra_Repository · MariaDB | TC-037: NOT RUN cho ca thủ công; Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| FR-014 | UC-038 | MH-032 · GET /admin/dashboard | ThongKe_Service.tongQuan · ThongKe_Repository · MariaDB; MongoDanhGia_Store | TC-038: NOT RUN cho ca thủ công; Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| FR-018 | UC-039 | MH-033 · GET/POST /chat | TuVan_Service.hoi · FAQ và catalog · MariaDB; vector store và Ollama tùy cấu hình | TC-039: NOT RUN cho ca thủ công; P10 FAQ và RAG với Ollama mô phỏng [6] |
| FR-018 | UC-040 | MH-035 · GET /admin/ai; POST /admin/ai/reindex | TuVan_Service.napLai · MariaDB và vector store tùy cấu hình | TC-040: NOT RUN cho ca thủ công; P10 FAQ và RAG với Ollama mô phỏng [6] |
| FR-022 | UC-041 | MH-034 · GET/POST /tu-van-da | TuVanDaService.tuVan · BienTheSanPham_Repository · MariaDB; RagProvider.chat qua Ollama | TC-041: NOT RUN cho ca thủ công; Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| FR-001 | UC-001, UC-002 | MH-001–003 | Catalog demo | TC-056, P10 |
| FR-019 | — | — | Ý tưởng ngoài MVP | NOT RUN – chưa hiện thực |

| NFR | UC và màn hình | Lớp / kho | Kiểm chứng |
| --- | --- | --- | --- |
| NFR-001 | UC-001 · MH-002 | CuaHang_Repository | TC-055 NOT RUN |
| NFR-002 | UC-003–011, 019–021, 027–038 | Security_Config, QuyenDonHang_Service, MongoDanhGia_Store | P10 TC08/13/19, SEC-01, AUTH-03; TC-050–052 BLOCKED |
| NFR-003 | UC-001–004, 015, 038 | Templates/CSS/JS | P10 TC20, UI-01C/P; TC-054 smoke |
| NFR-004 | UC-001, 004, 015, 039, 041 | Spring MVC, Thymeleaf, MariaDB | TC-054 PASS, Maven build |
| NFR-005 | UC-015–025, 029–031, 034–037 | DonHang_Service, TonKho_Service, MongoDanhGia_Store | TC-042–049 và TC-057 lịch sử |
| NFR-006 | Nhóm MVC/Service/Repository xuyên UC | pom.xml, V1–V7 và source | Maven test/package REPORT-01 PASS |
| NFR-007 | UC-017, 023, 038 | MariaDB, MongoDB, Flyway | JAR mới, restore lịch sử DATA-01; host BLOCKED |

## C. Phân công theo tài liệu dự án

| Vai trò | Phân công theo roadmap [5] |
|---|---|
| A | Catalog, SKU, tồn kho. |
| B | Xác thực, địa chỉ, voucher và dashboard. |
| C | Giỏ, COD, đơn, vận chuyển và MoMo theo điều kiện. |
| D | Giao diện, đánh giá, đổi trả, demo AI và tài liệu. |

[CẦN BỔ SUNG: ánh xạ A–D sang họ tên, MSSV và lớp đã xác nhận, tên giảng viên/khoa/trường và tên đề tài chính thức dùng trên bìa.]

## D. Dữ liệu và hình ảnh

Hồ sơ `docs/data/product-research.csv` ghi nguồn tham khảo catalog. Kịch bản và hướng dẫn seed trong `docs/deployment/06-p10-demo.md` mô tả tái tạo dữ liệu demo. Có URL hoặc manifest nguồn chưa đủ để kết luận có giấy phép phân phối ảnh. Cần xác nhận quyền cho mục đích công bố và sử dụng thương mại. Ảnh báo cáo lấy từ ứng dụng chạy hoặc checkpoint dự án, có ghi provenance tại mục 3.4.
