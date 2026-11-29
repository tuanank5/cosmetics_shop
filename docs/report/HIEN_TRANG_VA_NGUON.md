# Hiện trạng và nguồn

Ngày kiểm tra 26/11/2026. Nhánh `main`, HEAD `38fb1ca300ce9903db033da13ee4105588ea394a`, có working tree AUTH-03 và tài liệu chưa commit trước khi soạn. Không dùng Git để suy phân công.

**Phạm vi đọc.** README, SRS v1.1, Business Rules, ERD v5, D25–D34, hướng dẫn deployment, biểu mẫu/route, service, Spring Security, repository JPA/JDBC, model Mongo, DTO/validation, advice lỗi, V1–V7, fixture, P10 và báo cáo AUTH-02/03, G1–G6. Bằng chứng chi tiết theo lớp ở Chương 2–3.

**Đọc kết quả theo mốc.** 

| Nguồn | Thời điểm | Môi trường | Kết quả |
| --- | --- | --- | --- |
| REPORT-01 | 2026-11-26, main 38fb1ca + working tree | JDK 21, Maven offline | 305 ca, 243 đạt, 0 lỗi, 62 bỏ qua; package thành công. |
| P10 | 2026-11-19, 448225d + P08–P10 | MariaDB cô lập, Chrome, một số mock | Báo cáo gốc 49 test, 0 lỗi, 0 skip và TC01–20. |
| G1–G6 | 2026-11-26, 6368b67 + diff | Các fixture theo từng checkpoint | SEC-01 đến UI-01P. Xem sổ triển khai. |
| AUTH-03 | 2026-11-26, working tree | MariaDB fixture, OAuth/OTP mô phỏng | 21/21 ca chọn lọc đạt; hạ tầng ngoài chưa xác minh. |
| DATA-01 | 2026-11-26, 6368b67 + diff | MariaDB 12.2.2 / MongoDB 6.0 | 22/22 ca fixture; 8/8 Mongo-off; thử restore riêng. |

## Bảng hiện trạng

| Nhóm chức năng | Yêu cầu gốc | Controller / hàm thực hiện | Kho / tích hợp | Trạng thái | Mức kiểm chứng / hạn chế |
| --- | --- | --- | --- | --- | --- |
| Xem và lọc catalog | FR-004 | CuaHang_Controller / CuaHang_Service.timSanPham | CuaHang_Repository · MariaDB | Có | Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| Xem chi tiết và chọn SKU | FR-004 | CuaHang_Controller / CuaHang_Service.chiTiet | CuaHang_Repository, BienTheSanPham_Repository · MariaDB | Có | Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| Đăng ký bằng OTP | FR-005 | TaiKhoan_Controller / NguoiDung_Service.dangKyDaXacThuc | Redis, SMTP, NguoiDung_Repository · MariaDB | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Đăng nhập bằng mật khẩu | FR-005, FR-006 | Bootstrap_Controller / Spring Security Form Login → LoginSuccess_Handler | NguoiDung_Repository, GioHang_Repository · MariaDB | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Đăng xuất | FR-005 | Spring Security / LogoutFilter | HTTP session | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Đăng nhập Google hoặc GitHub | FR-005 | Spring Security / OAuth2NguoiDung_Service → OAuth2ThaoTac | Provider OAuth, danh_tinh_oauth · MariaDB | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Yêu cầu khôi phục mật khẩu | FR-005 | DatLaiMatKhau_Controller / MatKhau_Service.quenMatKhau | Redis, MariaDB, SMTP | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Đặt mật khẩu mới từ link | FR-005 | DatLaiMatKhau_Controller / MatKhau_Service.datLai | YeuCauDatLaiMatKhau_Repository · MariaDB | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Đổi hoặc thiết lập mật khẩu trong phiên | FR-005 | BaoMatTaiKhoan_Controller / MatKhau_Service.doi | NguoiDung_Repository, nhat_ky_quan_tri · MariaDB | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Liên kết danh tính OAuth | FR-005 | BaoMatTaiKhoan_Controller / OAuth2ThaoTac | danh_tinh_oauth · MariaDB | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Gỡ danh tính OAuth | FR-005 | BaoMatTaiKhoan_Controller / OAuth2ThaoTac | danh_tinh_oauth · MariaDB | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Xem và cập nhật hồ sơ | FR-020 | TaiKhoan_Controller / NguoiDung_Service.capNhatHoSo | NguoiDung_Repository · MariaDB | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Lưu địa chỉ giao hàng | FR-020 | DiaChiNguoiDung_Controller / DiaChiNguoiDung_Service.luu | DiaChiNguoiDung_Repository · MariaDB | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Xóa địa chỉ | FR-020 | DiaChiNguoiDung_Controller / DiaChiNguoiDung_Service.xoa | DiaChiNguoiDung_Repository · MariaDB | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Quản lý giỏ hàng | FR-006 | GioHang_Controller / GioHang_Service.datSoLuongCustomer hoặc datSoLuongKhach | HTTP session hoặc GioHang_Repository · MariaDB | Có | Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| Tính lại báo giá và voucher | FR-007, FR-012 | Checkout_Controller / PhieuGiamGia_Service.xemTruoc | Checkout repository và voucher · MariaDB | Có | Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| Đặt đơn COD | FR-007, FR-008, FR-012 | Checkout_Controller / DonHang_Service.datCOD | DonHang_Repository, TonKho_Service, PhieuGiamGia_Service · MariaDB | Có | Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| Khởi tạo và thử lại MoMo | FR-007, FR-009, FR-010 | Checkout_Controller, Momo_Controller / DonHang_Service.datMomo → Momo_Facade.batDau | TonKho_Service, ThanhToanMomo_Service · MariaDB; cổng thanh toán | Có | P10 có mô phỏng; Sandbox thật BLOCKED [6] |
| Xử lý IPN và đối soát MoMo | FR-009, FR-010 | Momo_Controller / Momo_Facade.nhanIPN → ThanhToanMomo_Service.nhanIPN | MariaDB và adapter MoMo | Có | P10 có mô phỏng; Sandbox thật BLOCKED [6] |
| Xem lịch sử và chi tiết đơn | FR-013 | DonHang_Controller / DonHang_Service.chiTietCustomer | DonHang_Repository, QuyenDonHang_Service · MariaDB | Có | Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| Hủy đơn của mình | FR-015 | DonHang_Controller / DonHang_Service.huyCustomer | DonHang_Repository, TonKho_Service · MariaDB | Có | Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| Quản lý danh sách yêu thích | FR-016 | SauMua_Controller / SauMua_Service.themYeuThich hoặc xoaYeuThich | YeuThich_Repository · MariaDB | Có | Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| Tạo đánh giá dòng hàng | FR-016 | SauMua_Controller / SauMua_Service.luuDanhGia | MariaDB kiểm đơn; MongoDanhGia_Store ghi nội dung | Có | Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| Sửa đánh giá đã gửi | FR-016 | SauMua_Controller / SauMua_Service.luuDanhGia | MariaDB kiểm đơn; MongoDanhGia_Store | Có | Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| Gửi yêu cầu đổi trả | FR-017 | SauMua_Controller / SauMua_Service.yeuCau | DoiTra_Repository · MariaDB | Có | Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| Theo dõi đổi trả | FR-017 | SauMua_Controller / SauMua_Service.chiTiet | DoiTra_Repository · MariaDB | Có | Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| Lưu danh mục, thương hiệu và sản phẩm | FR-002 | AdminDanhMucSanPhamThuongHieu_Controller / DanhMucSanPhamThuongHieu_Service.save | DanhMuc_Repository, ThuongHieu_Repository, SanPham_Repository · MariaDB | Có | Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| Ngừng hiển thị sản phẩm hoặc xóa nhóm hợp lệ | FR-002 | AdminDanhMucSanPhamThuongHieu_Controller / DanhMucSanPhamThuongHieu_Service.remove | Repository catalog · MariaDB | Có | Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| Lưu SKU, giá, tồn và ảnh | FR-003 | AdminBienTheSanPham_Controller / BienTheSanPham_Service.luu | BienTheSanPham_Repository · MariaDB; thư mục ảnh | Có | Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| Ngừng hoạt động SKU | FR-003 | AdminBienTheSanPham_Controller / BienTheSanPham_Service.ngungHoatDong | BienTheSanPham_Repository · MariaDB | Có | Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| Xử lý đơn và xác nhận thu tiền | FR-011 | AdminDonHang_Controller / DonHang_Service.chuyenAdmin | DonHang_Repository và kho/thanh toán · MariaDB | Có | Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| Khóa hoặc mở tài khoản | FR-021 | AdminNguoiDung_Controller / NguoiDung_Service.datTrangThai | NguoiDung_Repository · MariaDB | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Yêu cầu gửi link hỗ trợ mật khẩu | FR-021 | AdminBaoMatTaiKhoan_Controller / MatKhau_Service.adminYeuCau | MariaDB, SMTP | Có | AUTH-02/03 [8], test fixture; nhà cung cấp thật còn điều kiện |
| Tạo, sửa và ngừng voucher | FR-012 | AdminPhieuGiamGia_Controller / PhieuGiamGia_Service.luuAdmin | PhieuGiamGia_Repository · MariaDB | Có | Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| Xóa voucher chưa có lịch sử | FR-012 | AdminPhieuGiamGia_Controller / PhieuGiamGia_Service.xoaAdmin | PhieuGiamGia_Repository · MariaDB | Có | Code và test liên quan; xem checkpoint khi có [4, 6–9] |
| Duyệt hoặc ẩn đánh giá | FR-016 | AdminSauMua_Controller / SauMua_Service.datHienThi | MongoDanhGia_Store | Có | Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| Xử lý yêu cầu đổi trả | FR-017 | AdminSauMua_Controller / SauMua_Service.chuyenDoiTra | DoiTra_Repository · MariaDB | Có | Kết quả lịch sử P10, fixture MariaDB 19/11/2026 [6] |
| Xem thống kê theo kỳ | FR-014 | AdminTongQuan_Controller / ThongKe_Service.tongQuan | ThongKe_Repository · MariaDB; MongoDanhGia_Store | Có | Bằng chứng G1–G6/DATA-01 trên fixture [7, 9] |
| Tra cứu FAQ và hỏi trợ lý catalog | FR-018 | TuVan_Controller / TuVan_Service.hoi | FAQ và catalog · MariaDB; vector store và Ollama tùy cấu hình | Có | P10 FAQ và RAG với Ollama mô phỏng [6] |
| Nạp lại nguồn tư vấn | FR-018 | AdminTuVan_Controller / TuVan_Service.napLai | MariaDB và vector store tùy cấu hình | Có | P10 FAQ và RAG với Ollama mô phỏng [6] |
| Gửi biểu mẫu tư vấn da | FR-022 | TuVanDa_Controller / TuVanDaService.tuVan | BienTheSanPham_Repository · MariaDB; RagProvider.chat qua Ollama | Có | Maven REPORT-01 có test liên quan [10]; phạm vi assertion theo lớp |
| Cá nhân hóa / sentiment / dự báo | FR-019 | Chưa tìm thấy thực thi yêu cầu | — | Ngoài MVP | NOT RUN |

## Điểm cần phân biệt

- SRS mô tả Form Login nền. D33–D34 và source bổ sung OTP, OAuth và khôi phục theo phiên.
- ERD SQL giữ bảng đánh giá V1. Từ DATA-01, MongoDB xử lý nội dung hiện hành.
- SRS nói quản trị FAQ; mã hiện có nạp lại nguồn ở `/admin/ai`, chưa xác định màn CRUD FAQ.
- Catalog, giỏ, wishlist và đơn đã có mức nền. Các gói cải tiến cùng tên CART-01 đến QA-01 còn chờ trong sổ triển khai.
- Dashboard P10 và dashboard kỳ hiện tại khác phạm vi. Chỉ báo số liệu của mốc đã quan sát.
- Không tìm thấy hai file mẫu dưới tên quy chuẩn hay tên gốc trong workspace hoặc lịch sử Git.
