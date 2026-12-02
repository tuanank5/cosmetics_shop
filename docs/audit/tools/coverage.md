# Phụ lục phạm vi và điểm vào

Đã duyệt 3664 đường dẫn Git trong baseline. Đọc byte và băm SHA-256 tệp khác rỗng để so sánh nội dung. Không đưa nội dung QA, dữ liệu người dùng hoặc cấu hình runtime vào phụ lục. Các bản vá, log và ảnh trong docs là bằng chứng lịch sử. Phân tích ngữ nghĩa tập trung vào bản chạy hiện tại.

| Vùng | Tệp | Byte |
|---|---:|---:|
| .github | 2 | 1626 |
| Gốc dự án | 13 | 52968 |
| assets-raw | 129 | 215728477 |
| docs/03-roadmap-and-team.md | 1 | 29328 |
| docs/CHANGELOG-v4.md | 1 | 2013 |
| docs/DECISIONS.md | 1 | 36364 |
| docs/brand | 4 | 284945 |
| docs/data | 4 | 29688 |
| docs/deployment | 13 | 58854 |
| docs/design | 7 | 38131 |
| docs/handoff | 1 | 6841 |
| docs/prompts | 29 | 254358 |
| docs/qa | 1046 | 10589568 |
| docs/report | 240 | 18010169 |
| docs/requirements | 2 | 15660 |
| docs/reviews | 179 | 2043901 |
| docs/testing | 4 | 112713 |
| docs/ui | 1504 | 97847767 |
| scripts | 15 | 65657 |
| src/main/java | 196 | 900549 |
| src/main/resources | 173 | 1280173 |
| src/test/java | 98 | 930278 |
| src/test/resources | 1 | 326 |
| uploads | 1 | 0 |

## Điểm vào Java và bộ kiểm thử

Mỗi dòng là một compilation unit. Cột cuối trỏ tới method qua annotation, gồm handler MVC, callback framework, factory, tác vụ nền và test. Xem java-inventory.tsv để lấy cả tên, dòng, modifier và annotation của từng method.

| File | Kiểu | Method | Điểm vào (dòng) |
|---|---:|---:|---|
| src/main/java/com/beautyshop/BeautyShopApplication.java | 1 | 1 |  |
| src/main/java/com/beautyshop/ai/AiMetrics.java | 8 | 11 | supportsContext:91, onStart:95, onStop:99 |
| src/main/java/com/beautyshop/ai/ChatMetrics_Config.java | 1 | 1 | chatRequests:15 |
| src/main/java/com/beautyshop/ai/OllamaRag_Config.java | 1 | 1 | ollamaRag:22 |
| src/main/java/com/beautyshop/ai/OpenAiRag_Config.java | 3 | 6 | openAi:27, embed:40, dimensions:41, call:42 |
| src/main/java/com/beautyshop/ai/RagProvider.java | 1 | 0 |  |
| src/main/java/com/beautyshop/backup/BanSaoFixture_Manifest.java | 3 | 4 |  |
| src/main/java/com/beautyshop/backup/QuanLySaoLuu_Service.java | 1 | 14 | kichHoatWorker:72 |
| src/main/java/com/beautyshop/bootstrap/FlywayPreflight_Config.java | 1 | 1 | beautyShopFlywayMigration:9 |
| src/main/java/com/beautyshop/bootstrap/LocalDatabaseMigration.java | 1 | 2 |  |
| src/main/java/com/beautyshop/bootstrap/MariaDbCollationPreflight.java | 2 | 3 |  |
| src/main/java/com/beautyshop/cart/GioKhach.java | 1 | 5 |  |
| src/main/java/com/beautyshop/cart/ThongBaoGopGio.java | 1 | 5 |  |
| src/main/java/com/beautyshop/config/HoTroSocket_Config.java | 2 | 7 | registerStompEndpoints:44, configureMessageBroker:48, configureWebSocketTransport:53, configureClientInboundChannel:58, preSend:60 |
| src/main/java/com/beautyshop/config/LienHeCuaHang.java | 1 | 4 |  |
| src/main/java/com/beautyshop/config/XacThuc_Config.java | 1 | 1 | passwordResetExecutor:10 |
| src/main/java/com/beautyshop/controller/AnhBienTheSanPham_Controller.java | 1 | 1 | anh:23 |
| src/main/java/com/beautyshop/controller/AnhMinhHoa_Advice.java | 1 | 1 | urlAnhMinhHoa:34 |
| src/main/java/com/beautyshop/controller/AnhSanPham_Controller.java | 1 | 1 | image:35 |
| src/main/java/com/beautyshop/controller/AnhTaiLen_Advice.java | 1 | 3 |  |
| src/main/java/com/beautyshop/controller/BangChungDoiTra_Controller.java | 1 | 4 | gui:23, cuaKhach:34, cuaAdmin:40 |
| src/main/java/com/beautyshop/controller/BaoMatTaiKhoan_Controller.java | 3 | 14 | xem:71, bangMatKhau:87, batDauOAuth:103, guiMa:119, xacMinh:148, lienKet:181, go:203, doiMatKhau:224 |
| src/main/java/com/beautyshop/controller/Bootstrap_Controller.java | 1 | 3 | home:58, login:99 |
| src/main/java/com/beautyshop/controller/Checkout_Controller.java | 1 | 6 | baoGia:44, checkout:85, datDon:98 |
| src/main/java/com/beautyshop/controller/CuaHang_Controller.java | 1 | 3 | danhSach:37, chiTiet:93 |
| src/main/java/com/beautyshop/controller/DatLaiMatKhau_Controller.java | 2 | 7 | toString:22, quen:28, yeuCau:34, datLai:43, luu:60 |
| src/main/java/com/beautyshop/controller/DiaChiNguoiDung_Controller.java | 1 | 6 | danhSach:24, form:33, luu:43, xoa:63 |
| src/main/java/com/beautyshop/controller/DonHang_Controller.java | 1 | 4 | danhSach:41, chiTiet:60, muaLai:87, huy:97 |
| src/main/java/com/beautyshop/controller/GiaoDien_Advice.java | 1 | 3 | khungTrang:37 |
| src/main/java/com/beautyshop/controller/GioHang_Controller.java | 1 | 5 | gioHang:29, them:48, datSoLuong:75 |
| src/main/java/com/beautyshop/controller/GopGioNotice_Config.java | 2 | 3 | addInterceptors:20, postHandle:26 |
| src/main/java/com/beautyshop/controller/HoTro_Controller.java | 1 | 7 | room:22, inbox:31, history:39, send:45, read:51, resolve:57 |
| src/main/java/com/beautyshop/controller/HoanTien_Controller.java | 1 | 1 | xem:17 |
| src/main/java/com/beautyshop/controller/KhoaLichSu.java | 1 | 3 |  |
| src/main/java/com/beautyshop/controller/LichSuTuVan_Controller.java | 1 | 8 | list:22, create:31, detail:35, delete:46 |
| src/main/java/com/beautyshop/controller/Momo_Controller.java | 1 | 7 | ipn:33, quayLai:68, trangMock:73, chotMock:79, thuLai:90, doiSoat:104 |
| src/main/java/com/beautyshop/controller/NguonDieuHuong.java | 5 | 41 |  |
| src/main/java/com/beautyshop/controller/PhienMuaLai.java | 1 | 2 |  |
| src/main/java/com/beautyshop/controller/SauMua_Controller.java | 2 | 14 | bindDoiTra:35, danhGia:40, luuDanhGia:52, taoDoiTra:81, taoDoiTra:87, yeuCau:108, chiTiet:117, yeuThich:127, nguonYeuThich:141, trangThaiYeuThich:149, datYeuThich:159, datYeuThichTaiCho:168 |
| src/main/java/com/beautyshop/controller/TaiKhoan_Controller.java | 1 | 10 | dangKy:45, dangKy:54, xacThucOTP:96, guiLaiOTP:145, huyDangKy:194, taiKhoan:212, capNhatHoSo:229 |
| src/main/java/com/beautyshop/controller/ThongBaoKhuyenMai_Advice.java | 1 | 1 | huyHieu:18 |
| src/main/java/com/beautyshop/controller/ThongBaoKhuyenMai_Controller.java | 1 | 4 | hopThu:21, chiTiet:29, daDoc:35, mo:41 |
| src/main/java/com/beautyshop/controller/ThongTinCuaHang_Advice.java | 1 | 2 | hienLienKet:21, daDuyet:24 |
| src/main/java/com/beautyshop/controller/ThongTinCuaHang_Controller.java | 1 | 3 | gioiHanBanXemTruoc:44, docTrang:52, faq:65 |
| src/main/java/com/beautyshop/controller/TuVan_Controller.java | 2 | 5 | chat:47, hoi:57 |
| src/main/java/com/beautyshop/controller/TuyChonThu_Controller.java | 1 | 4 | xem:15, luu:20, huy:26, xacNhan:28 |
| src/main/java/com/beautyshop/controller/admin/AdminBaoMatTaiKhoan_Controller.java | 1 | 3 | xem:35, yeuCau:65 |
| src/main/java/com/beautyshop/controller/admin/AdminBienTheSanPham_Controller.java | 1 | 7 | danhSach:28, form:45, luu:51, ngungHoatDong:74, trangThai:79 |
| src/main/java/com/beautyshop/controller/admin/AdminDanhMucSanPhamThuongHieu_Controller.java | 1 | 9 | index:31, list:36, edit:57, save:68, trangThai:94, ngungHienThiSanPham:107 |
| src/main/java/com/beautyshop/controller/admin/AdminDonHang_Controller.java | 1 | 3 | danhSach:23, chiTiet:42, chuyen:64 |
| src/main/java/com/beautyshop/controller/admin/AdminHoanTien_Controller.java | 1 | 3 | xem:27, xacMinhCod:38, tao:48 |
| src/main/java/com/beautyshop/controller/admin/AdminLuaChon_Controller.java | 1 | 1 | tim:16 |
| src/main/java/com/beautyshop/controller/admin/AdminNguoiDung_Controller.java | 1 | 4 | danhSach:34, trangThai:62 |
| src/main/java/com/beautyshop/controller/admin/AdminPhieuGiamGia_Controller.java | 1 | 6 | xemPhamVi:36, danhSach:44, hienForm:57, luu:71, xoa:96 |
| src/main/java/com/beautyshop/controller/admin/AdminSaoLuu_Controller.java | 1 | 3 | trang:17, tao:24, kiemTra:30 |
| src/main/java/com/beautyshop/controller/admin/AdminSauMua_Controller.java | 1 | 17 | danhGia:35, hienThi:81, yeuCau:113, chiTiet:123, trangThai:139, doiHang:145, dieuChinh:151, nhanDu:157, bindDongTra:164, nhan:169, doiChieu:177, kiem:184, chot:194, dong:200 |
| src/main/java/com/beautyshop/controller/admin/AdminThongBaoKhuyenMai_Controller.java | 1 | 6 | choPhepEmail:29, soan:32, tao:43, xemTruoc:62, huyHang:75, gui:83 |
| src/main/java/com/beautyshop/controller/admin/AdminTongQuan_Controller.java | 1 | 3 | trangQuanTri:19, dashboard:22 |
| src/main/java/com/beautyshop/controller/admin/AdminTuVan_Controller.java | 1 | 2 | trangThai:20, napLai:27 |
| src/main/java/com/beautyshop/controller/admin/NhatKyQuanTri_Controller.java | 1 | 3 | list:40, detail:52 |
| src/main/java/com/beautyshop/controller/admin/PhienDoiTrangThai.java | 2 | 2 |  |
| src/main/java/com/beautyshop/controller/admin/VanHanhNhatKy_Controller.java | 1 | 1 | chay:15 |
| src/main/java/com/beautyshop/domain/catalog/NhomDanhMucSanPhamThuongHieu.java | 1 | 1 |  |
| src/main/java/com/beautyshop/dto/AnhTheSanPham_Dto.java | 3 | 3 |  |
| src/main/java/com/beautyshop/dto/BienTheSanPham_Form.java | 1 | 13 |  |
| src/main/java/com/beautyshop/dto/BoLocDanhSachAdmin.java | 1 | 2 |  |
| src/main/java/com/beautyshop/dto/BoLocDonHangAdmin.java | 4 | 1 |  |
| src/main/java/com/beautyshop/dto/BoLocThongKe_Form.java | 1 | 6 |  |
| src/main/java/com/beautyshop/dto/Checkout_Form.java | 1 | 6 |  |
| src/main/java/com/beautyshop/dto/DangKy_Form.java | 1 | 7 |  |
| src/main/java/com/beautyshop/dto/DanhGia_Form.java | 1 | 4 |  |
| src/main/java/com/beautyshop/dto/DanhMucSanPhamThuongHieu_Form.java | 1 | 24 |  |
| src/main/java/com/beautyshop/dto/DiaChiHienThi.java | 1 | 0 |  |
| src/main/java/com/beautyshop/dto/DiaChiNguoiDung_Form.java | 1 | 9 |  |
| src/main/java/com/beautyshop/dto/DoiTra_Form.java | 2 | 8 |  |
| src/main/java/com/beautyshop/dto/HoSo_Form.java | 1 | 4 |  |
| src/main/java/com/beautyshop/dto/HoanTien_Form.java | 1 | 0 |  |
| src/main/java/com/beautyshop/dto/LanThanhToan_Dto.java | 1 | 3 |  |
| src/main/java/com/beautyshop/dto/MatKhauMoi_Form.java | 1 | 5 |  |
| src/main/java/com/beautyshop/dto/MucCatalogAdmin.java | 1 | 0 |  |
| src/main/java/com/beautyshop/dto/PhanTrang.java | 2 | 4 |  |
| src/main/java/com/beautyshop/dto/PhieuGiamGia_Form.java | 4 | 34 |  |
| src/main/java/com/beautyshop/dto/ThongBaoKhuyenMai_Form.java | 3 | 0 |  |
| src/main/java/com/beautyshop/dto/TuVan_Form.java | 1 | 2 |  |
| src/main/java/com/beautyshop/inventory/InventoryRules.java | 1 | 1 |  |
| src/main/java/com/beautyshop/model/BienTheSanPham.java | 1 | 21 |  |
| src/main/java/com/beautyshop/model/DanhGia_Document.java | 1 | 30 |  |
| src/main/java/com/beautyshop/model/DanhMuc.java | 1 | 5 | getMa:21, getTen:24, ganTen:27 |
| src/main/java/com/beautyshop/model/DanhTinhOAuth.java | 1 | 2 |  |
| src/main/java/com/beautyshop/model/DiaChiNguoiDung.java | 1 | 7 |  |
| src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java | 1 | 8 |  |
| src/main/java/com/beautyshop/model/NguoiDung.java | 2 | 14 |  |
| src/main/java/com/beautyshop/model/NhatKyQuanTri.java | 1 | 0 |  |
| src/main/java/com/beautyshop/model/SanPham.java | 1 | 15 | getMa:25, getTen:28, ganTen:31 |
| src/main/java/com/beautyshop/model/ThuongHieu.java | 1 | 5 | getMa:21, getTen:24, ganTen:27 |
| src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java | 1 | 4 |  |
| src/main/java/com/beautyshop/order/BaoPhuHoanTien.java | 5 | 3 |  |
| src/main/java/com/beautyshop/order/NganSachHoanTien.java | 1 | 3 |  |
| src/main/java/com/beautyshop/order/OrderState_Policy.java | 1 | 1 |  |
| src/main/java/com/beautyshop/order/OrderStatus.java | 1 | 1 |  |
| src/main/java/com/beautyshop/order/ReturnStatus.java | 1 | 2 |  |
| src/main/java/com/beautyshop/payment/MockPaymentGateway.java | 1 | 4 | maGateway:12, tao:14, doiSoat:19 |
| src/main/java/com/beautyshop/payment/MomoGateway.java | 3 | 5 |  |
| src/main/java/com/beautyshop/payment/MomoReconciliation_Job.java | 1 | 1 | doiSoatDonHetHan:26 |
| src/main/java/com/beautyshop/payment/MomoSignature.java | 2 | 5 |  |
| src/main/java/com/beautyshop/payment/Momo_Settings.java | 1 | 6 |  |
| src/main/java/com/beautyshop/payment/SandboxMomoGateway.java | 1 | 6 | maGateway:33, tao:35, doiSoat:50 |
| src/main/java/com/beautyshop/recommendation/DiemPhoBien_Policy.java | 4 | 3 |  |
| src/main/java/com/beautyshop/repository/AnhBienTheHienThi.java | 1 | 1 |  |
| src/main/java/com/beautyshop/repository/BienTheSanPham_Repository.java | 1 | 8 |  |
| src/main/java/com/beautyshop/repository/CuaHang_Repository.java | 5 | 23 |  |
| src/main/java/com/beautyshop/repository/DanhGiaMongo_Repository.java | 1 | 3 |  |
| src/main/java/com/beautyshop/repository/DanhGia_Repository.java | 4 | 5 |  |
| src/main/java/com/beautyshop/repository/DanhGia_Store.java | 9 | 25 | equals:115, hashCode:121, toString:124 |
| src/main/java/com/beautyshop/repository/DanhMucSanPhamThuongHieu_Repository.java | 1 | 6 |  |
| src/main/java/com/beautyshop/repository/DanhMuc_Repository.java | 1 | 3 |  |
| src/main/java/com/beautyshop/repository/DanhTinhOAuth_Repository.java | 1 | 3 |  |
| src/main/java/com/beautyshop/repository/DiaChiNguoiDung_Repository.java | 1 | 3 |  |
| src/main/java/com/beautyshop/repository/DoiTra_Repository.java | 8 | 16 |  |
| src/main/java/com/beautyshop/repository/DonHangCatalog_Repository.java | 2 | 3 |  |
| src/main/java/com/beautyshop/repository/DonHang_Repository.java | 8 | 31 |  |
| src/main/java/com/beautyshop/repository/GioHang_Repository.java | 2 | 11 |  |
| src/main/java/com/beautyshop/repository/GoiYSanPham_Repository.java | 1 | 1 |  |
| src/main/java/com/beautyshop/repository/HoanTien_Repository.java | 9 | 14 |  |
| src/main/java/com/beautyshop/repository/LichSuTuVan_Store.java | 6 | 20 |  |
| src/main/java/com/beautyshop/repository/LuaChonQuanTri_Repository.java | 2 | 2 |  |
| src/main/java/com/beautyshop/repository/MongoDanhGia_Store.java | 1 | 19 | taoIndex:72, cuaChuMuc:112, tao:119, sua:138, congKhai:148, danhSachAdmin:154, datHienThi:181, tomTatNhieu:203, tomTatCuaHang:226, thongKe:238 |
| src/main/java/com/beautyshop/repository/NguoiDung_Repository.java | 6 | 19 |  |
| src/main/java/com/beautyshop/repository/NhatKyQuanTri_Repository.java | 1 | 1 |  |
| src/main/java/com/beautyshop/repository/PhieuGiamGia_Repository.java | 8 | 31 |  |
| src/main/java/com/beautyshop/repository/SanPham_Repository.java | 1 | 3 |  |
| src/main/java/com/beautyshop/repository/ThanhToanMomo_Repository.java | 2 | 13 |  |
| src/main/java/com/beautyshop/repository/ThongBaoKhuyenMai_Repository.java | 4 | 13 |  |
| src/main/java/com/beautyshop/repository/ThongKe_Repository.java | 16 | 24 |  |
| src/main/java/com/beautyshop/repository/ThuongHieu_Repository.java | 1 | 3 |  |
| src/main/java/com/beautyshop/repository/TonKho_Repository.java | 3 | 6 |  |
| src/main/java/com/beautyshop/repository/TraCuuNhatKy_Repository.java | 2 | 3 |  |
| src/main/java/com/beautyshop/repository/TriThuc_Repository.java | 4 | 6 |  |
| src/main/java/com/beautyshop/repository/YeuCauDatLaiMatKhau_Repository.java | 1 | 6 |  |
| src/main/java/com/beautyshop/repository/YeuThich_Repository.java | 3 | 7 |  |
| src/main/java/com/beautyshop/review/MongoDanhGia_Config.java | 1 | 1 | thoiGianChoMongo:18 |
| src/main/java/com/beautyshop/security/LoginSuccess_Handler.java | 1 | 4 | onAuthenticationSuccess:34 |
| src/main/java/com/beautyshop/security/NguoiDungDetails_Service.java | 1 | 1 | loadUserByUsername:18 |
| src/main/java/com/beautyshop/security/OAuth2Client_Config.java | 2 | 5 | beautyShopOAuthClients:20, matches:55 |
| src/main/java/com/beautyshop/security/OAuth2LoginSuccess_Handler.java | 1 | 0 |  |
| src/main/java/com/beautyshop/security/OAuth2NguoiDung_Service.java | 2 | 6 | loadUser:41 |
| src/main/java/com/beautyshop/security/OAuth2ThaoTac.java | 7 | 15 | resolve:130, resolve:141, loadAuthorizationRequest:152, saveAuthorizationRequest:157, removeAuthorizationRequest:179, loadAuthorizedClient:197, saveAuthorizedClient:203, removeAuthorizedClient:207 |
| src/main/java/com/beautyshop/security/PhienNguoiDung.java | 1 | 5 | getAttributes:56, getName:61 |
| src/main/java/com/beautyshop/security/Security_Config.java | 3 | 5 | securityFilterChain:34, postProcess:58, passwordEncoder:106, matches:109, sessionMutexListener:117 |
| src/main/java/com/beautyshop/security/TrangThaiTaiKhoan_Filter.java | 1 | 2 | shouldNotFilter:22, doFilterInternal:29 |
| src/main/java/com/beautyshop/service/AnhBienTheSanPham_Service.java | 2 | 9 | afterCompletion:125 |
| src/main/java/com/beautyshop/service/AnhTheSanPham_Service.java | 1 | 1 |  |
| src/main/java/com/beautyshop/service/BangChungDoiTra_Service.java | 4 | 6 | afterCompletion:61 |
| src/main/java/com/beautyshop/service/BaoGiaXacNhan.java | 2 | 5 |  |
| src/main/java/com/beautyshop/service/BienTheSanPham_Service.java | 1 | 12 |  |
| src/main/java/com/beautyshop/service/ChiMucVector_Repository.java | 3 | 6 |  |
| src/main/java/com/beautyshop/service/CuaHang_Service.java | 3 | 7 |  |
| src/main/java/com/beautyshop/service/DanhMucSanPhamThuongHieu_Service.java | 1 | 15 |  |
| src/main/java/com/beautyshop/service/DanhTinhOAuth_Service.java | 2 | 9 |  |
| src/main/java/com/beautyshop/service/DiaChiNguoiDung_Service.java | 2 | 7 |  |
| src/main/java/com/beautyshop/service/DonHang_Service.java | 2 | 22 |  |
| src/main/java/com/beautyshop/service/DonLichSuTuVan_Job.java | 2 | 4 | start:35 |
| src/main/java/com/beautyshop/service/DonNhatKy_Service.java | 2 | 1 |  |
| src/main/java/com/beautyshop/service/EmailVerification_Service.java | 1 | 5 |  |
| src/main/java/com/beautyshop/service/Email_Service.java | 1 | 6 |  |
| src/main/java/com/beautyshop/service/GioHang_Service.java | 3 | 10 |  |
| src/main/java/com/beautyshop/service/GoiYPhoBien_Service.java | 1 | 2 | goiY:52 |
| src/main/java/com/beautyshop/service/GoiYSanPham_Service.java | 1 | 1 |  |
| src/main/java/com/beautyshop/service/GuiThuQuangCao_Worker.java | 3 | 13 | kichHoatWorker:50 |
| src/main/java/com/beautyshop/service/GuiThuTaiKhoan_Job.java | 2 | 4 | chay:32 |
| src/main/java/com/beautyshop/service/HoTro_Service.java | 4 | 12 | afterCommit:138 |
| src/main/java/com/beautyshop/service/HoanTien_Service.java | 3 | 13 |  |
| src/main/java/com/beautyshop/service/HoiDapCuaHang_Service.java | 4 | 4 |  |
| src/main/java/com/beautyshop/service/KhoTriThuc_Service.java | 2 | 3 |  |
| src/main/java/com/beautyshop/service/KiemDinhDoiTra_Service.java | 9 | 23 |  |
| src/main/java/com/beautyshop/service/LichSuTuVan_Service.java | 1 | 8 |  |
| src/main/java/com/beautyshop/service/LyDoTaiKhoan.java | 1 | 2 |  |
| src/main/java/com/beautyshop/service/MatKhau_Service.java | 5 | 18 |  |
| src/main/java/com/beautyshop/service/Momo_Facade.java | 1 | 8 |  |
| src/main/java/com/beautyshop/service/NgungHoatDongCatalog_Service.java | 2 | 4 |  |
| src/main/java/com/beautyshop/service/NguoiDung_Service.java | 2 | 11 |  |
| src/main/java/com/beautyshop/service/NhatKyQuanTri_Service.java | 1 | 2 |  |
| src/main/java/com/beautyshop/service/NoiDungTuVan.java | 1 | 2 |  |
| src/main/java/com/beautyshop/service/PhieuGiamGia_Service.java | 5 | 24 |  |
| src/main/java/com/beautyshop/service/QuyenDonHang_Service.java | 1 | 1 |  |
| src/main/java/com/beautyshop/service/SauMua_Service.java | 7 | 20 |  |
| src/main/java/com/beautyshop/service/SuKienQuanTri_Service.java | 4 | 8 | afterCompletion:50 |
| src/main/java/com/beautyshop/service/ThanhToanMomo_Service.java | 1 | 9 |  |
| src/main/java/com/beautyshop/service/ThongBaoKhuyenMai_Service.java | 2 | 17 |  |
| src/main/java/com/beautyshop/service/ThongKe_Service.java | 9 | 33 |  |
| src/main/java/com/beautyshop/service/ThuQuangCao_Service.java | 1 | 10 |  |
| src/main/java/com/beautyshop/service/ThuTrangThaiTaiKhoan.java | 4 | 5 |  |
| src/main/java/com/beautyshop/service/TonKho_Service.java | 1 | 8 |  |
| src/main/java/com/beautyshop/service/TrangChu_Service.java | 6 | 6 |  |
| src/main/java/com/beautyshop/service/TuVan_Service.java | 8 | 22 | afterCompletion:94, afterCommit:104 |
| src/main/java/com/beautyshop/shipping/ShippingFee_Policy.java | 1 | 1 |  |
| src/test/java/com/beautyshop/ai/AiMetricsHttpTest.java | 1 | 1 | readTimeoutKhongTaoPhanHoiGia:16 |
| src/test/java/com/beautyshop/ai/OpenAiRagTest.java | 1 | 1 | responsesAndEmbeddingUseLoopbackOnly:13 |
| src/test/java/com/beautyshop/backup/BanSaoFixture_ManifestTest.java | 1 | 6 | lapVaKiemTraThanhPhanByteShaVaIndex:35, tuChoiThayDoiCungDoDaiSauKhiLapManifest:45, tuChoiThieuBsonHoacThuaThanhPhan:52, tuChoiThieuIndexVaAnhKhongHopLe:62 |
| src/test/java/com/beautyshop/bootstrap/LocalDatabaseMigration_MariaDb_Test.java | 1 | 10 | nangCapVaGiuNguoiDungTuLichSuChinhThuc:20, nangCapV19CapMaSanPhamCuVaGiuSku:61, nangCapV18GiuDuongDanAnhBienThe:111, nangCapV17GiuMaVoucherDonHangVaLichSu:141, tuChoiSchemaCuKhongCoLichSu:249, tuChoiChecksumKhongKhopTruocKhiChayBanMoi:267 |
| src/test/java/com/beautyshop/bootstrap/MariaDbCollationPreflight_MariaDb_Test.java | 1 | 7 | blocksEmptyMismatchBeforeHistoryCreation:17, usesExistingParentAtV16AndVerifiesCompletedV17:26, recognizesRealFailedMigrationAndPreservesPartialDdl:47 |
| src/test/java/com/beautyshop/config/LienHeCuaHangTest.java | 1 | 4 | hienThiCacKenhDuocCauHinhHopLe:7, anKenhTrongSaiGiaoThucVaTrangMangXaHoiChung:18, chiChapNhanLienKetDiaDiemGoogleMapsQuaHttps:28 |
| src/test/java/com/beautyshop/controller/AnhSanPham_ControllerTest.java | 1 | 3 | servesOnlyExistingSkuMainAsPng:18, servesOnlyNamedAngleFilesAndRejectsOtherPaths:28, rejectsUnknownSkuAndMissingImage:37 |
| src/test/java/com/beautyshop/controller/AnhTaiLenAdviceTest.java | 1 | 5 | oversizedRequestCannotReadAdminDataWithoutAdminRole:29, adminGetsExistingSkuFormWithImageFieldErrorAndNoWrite:38, unrelatedUploadOnlyGetsGeneric413:58 |
| src/test/java/com/beautyshop/controller/BoLocDonKhachTest.java | 1 | 3 | chiDungNguonNoiBoVaXuLyTrangBien:11, duongVeGiuBoLocVaCoTrangCoDinh:23, ngaySaiBiTuChoiVaSortLaChiNhanGiaTriDaDuyet:33 |
| src/test/java/com/beautyshop/controller/BootstrapPagesTest.java | 1 | 5 | publicPagesRenderInVietnamese:37, homeLinksToTheExistingCatalogDiscoveryControls:52, heroMotionLoadsLocallyInOrderOnlyOnHome:64, editorialMediaIsOptionalAndDeferredWithoutChangingDiscoveryLinks:86, loginRequiresCsrfAndRejectsUnknownUser:102 |
| src/test/java/com/beautyshop/controller/CheckoutPagesTest.java | 1 | 22 | baoGiaDemSoLuongTuCungDanhSachGio:72, accessFollowsExistingRolesAndCsrf:83, getQuotesTheDefaultAddressWithoutRequiringInteraction:93, successfulQuoteUsesOnlyServerAmountsAndRetainsContract:103, confirmedZeroDiscountIsNotAnErrorOrAnInventedPromotion:113, voucherErrorsKeepTheCodeWithoutClaimingAConfirmedTotal:120, quoteFailuresRequireARefresh:137, invalidAddressCannotProduceConfirmedQuote:143, emptyCartAndMissingAddressesDisableOrdering:152, quoteRejectsCartWhenASecondSkuIsNoLongerAvailable:161, failedSubmitAfterValidQuoteKeepsCodeAndInvalidatesAllDerivedAmounts:171, codStillSubmitsDirectlyAndIgnoresClientPriceOrQuoteFlags:184, invalidSubmitDoesNotCallOrderService:192, oversizedVoucherAndUnknownPaymentCannotReportSuccess:200, momoOffDirectSubmitReliesOnExistingServiceGuard:208, momoOnRendersCorrectLabelAndPreservesSubmitter:215, momoCommittedButGatewayUnclearReturnsPendingOrder:226 |
| src/test/java/com/beautyshop/controller/DanhGiaPagesTest.java | 1 | 5 | formDanhGiaLaNhomRadioSaoCoBoDemVaGioiHan1000:76, formSuaHienSaoDaChonVaBaoChoDuyet:90, khoDanhGiaLoiKhiLuuThiHienLoiThanThienGiuNoiDung:103, noiDungQuaDaiBiChanTaiForm:113 |
| src/test/java/com/beautyshop/controller/GiaoDienPagesTest.java | 2 | 36 | defaultErrorViewResolver:58, footerGuestChiCoDichCongKhai:78, footerCustomerCoDanhSachCaNhan:87, footerAdminCoQuanTriVaKhongCoDichCustomer:96, wishlistTrongHeaderDanhChoGuestVaCustomer:109, badgeDemDonViVaCoTenTruyCap:127, currentChiDanhDauDungTrang:143, menuKhamPhaDungDichBoLocVaGiuFormTimKiem:159, menuKhamPhaGiuDungVaiTro:173, catalogFragmentsFormatMoneyEscapeNamesAndKeepPaginationFilters:183, catalogExplainsEmptyStatesAndEscapesTheSearchValueInBothFieldAndChip:210, homeHienSanPhamNoiBatTruocFooterVaDungLaiTheSanPham:228, homeChuong5VanHienLoiMoiKhiRongHoacCatalogLoi:260, catalogAnhCoFallbackSsrVaKhongGuiUrlRong:276, accordionRenderNguonAnhVaKhongLongRadioTrongLinkChiTiet:303, catalogOptionalPreviewDoesNotInventWishlistPostOrChangeTheProductLink:328, catalogDemBaBoLocKhongDemTuKhoaSapXepHayPhanTrang:349, catalogChiChapNhanHaiTrangThaiHienThiBoLoc:370, catalogTienDoLayDungPageVaTuDocLaiTrangCuoi:382, catalogKhongBiaKhoangKhiPageRongNhungTongConSanPham:411, productReturnKeepsOnlyTypedSourceAndRespectsContextPath:442, guestCanCompareSkusAndOnlySubmitTheCurrentSku:470, soldOutSelectionHasItsOwnImageAndPublicReviewsButNoPurchaseForm:489, khoDanhGiaLoiThiTrangChiTietVanHienVaBaoTamThoi:515, danhGiaPhanTrangGiuBienTheVaNeoVeKhuDanhGia:527, theSanPhamHienSaoTrungBinhTuMotTruyVanTomTat:542, productActionsFollowTheAuthenticatedRole:566, registerValidationKeepsSafeFieldsAndLinksErrorsWithoutEchoingPassword:578, loginKeepsPasswordFormWhenNoOAuthProviderIsConfigured:592, guestBadgeCountsUnitsAndNavigationMarksCurrentPage:600, bootErrorsUseVietnameseViewsAndDoNotExposeDetails:612, errorPageOffersAdminDashboardOnlyToAdmin:627 |
| src/test/java/com/beautyshop/controller/GioHangPagesTest.java | 1 | 9 | themGuestDangDoiMutexSeTheoPhienKhachVuaDangNhap:52, gioTrongCoLoiMuaSamVaKhongCoNutThanhToan:78, tamTinhChinhXacTheoSoLuongTrongGioKeCaKhiTonGiam:87, tuCapNhatChiLaTangTangCuongVaGiuNguyenFormKhongJs:107, postSoLuongVanPrgVeGioHang:123, anhDemoTrongJarHienVoiKieuMimeDung:134, haiSkuCungSanPhamGiuDungAnhThuongHieuVaLienKet:148, thieuMetadataVanHienDongGioVaKhongNapAnhNgoaiRoute:166, xoaVanGuiQuantityBangKhongVaCanCsrf:181 |
| src/test/java/com/beautyshop/controller/MomoHttpContractTest.java | 1 | 2 | ipnKeepsEmptyProtocolBodiesForMalformedOversizedConflictAndThrottledRequests:14 |
| src/test/java/com/beautyshop/controller/ThongTinCuaHang_ControllerTest.java | 1 | 4 | macDinhTatCaTrangVaLinkXemTruoc:15, productionTatKeCaKhiBatCoVaKemProfileDev:21, coXemTruocMoDongThoiTrangVaLinkTrenDev:27, duyetChinhSachMoTrangProduction:32 |
| src/test/java/com/beautyshop/controller/TrangChuPagesTest.java | 1 | 11 | sauChuongTheoThuTuVoiNeoVaTieuDeRieng:52, chuongLoiHienBanTinhToiGianVaTrangVanRender:94, logoThuongHieuTrenHeaderHeroVaFooter:113, cssHeroChiNapOTrangChu:132, danhSachRongCungDungBanTinh:138, haiKhuSanPhamSauChuong6TruocFooterDungThuTuVaSoThe:166, sapXepGiaVaThamSoLaRoiVeMoiNhat:190, danhSachRongHoacLoiThiAnKhuVaTrangVanRender:209 |
| src/test/java/com/beautyshop/controller/TuVan_ControllerTest.java | 1 | 5 | trangChatRenderDungFormFaqChoGuestVaTaiKhoanDangNhap:33, guiCauHoiHienCauTraLoiVaNguonDaKiemTra:48, chatEscapesContentAndShowsVerifiedFaqWhenAiIsUnavailable:73, cauHoiQuaDaiKhongGoiService:86, cauHoiVuotGioiHanKhongHienLaiHoacGoiService:98 |
| src/test/java/com/beautyshop/controller/admin/AdminBaoMatTaiKhoanPagesTest.java | 1 | 4 | hienThiDuLieuTaiKhoanVaGiuBoLocDanhSach:48, taiKhoanKhoaVaDuLieuThieuVanHienThi:87, customerKhongCoQuyenXemHoacYeuCauDatLai:106 |
| src/test/java/com/beautyshop/controller/admin/AdminCatalogSecurityTest.java | 1 | 5 | guestMustLogIn:31, customerCannotReadOrWriteCatalogAdmin:37, adminCanRenderFormButNeedsCsrfToSubmit:49, statusPostCanCsrfVaChiNhanNhomVaGiaTriHopLe:63, routesCuChiConSoftStopSanPham:82 |
| src/test/java/com/beautyshop/controller/admin/AdminDanhGiaPagesTest.java | 1 | 5 | adminLocTrangThaiSaoSanPhamPhanTrangVaGuiPhienBan:64, clampTrangCuoiGiuFlashVaDatFocusVaoKetQua:108, giuBoLocVaTrangSauKhiDuyetHoacAn:135, adminBoLocKhongHopLeVeMacDinhVaKhoLoiVanHienTrang:151, adminDuyetSaiPhienBanHoacKhoLoiThiBaoLoiQuaFlash:163 |
| src/test/java/com/beautyshop/controller/admin/AdminDashboardPagesTest.java | 1 | 6 | guestBiChuyenToiDangNhap:54, customerBiTuChoi:59, adminXemDashboardVaDuongDanGocChuyenHuong:66, boLocSaiHienThongBaoKhongPhai500:95, dashboardV2HienTamTheVaCacBangMoi:118 |
| src/test/java/com/beautyshop/controller/admin/AdminPhieuGiamGiaPagesTest.java | 1 | 5 | bangHienThiMaGiaTriHieuLucVaGiuBoLoc:47, phieuTatVaDanhSachTrong:91, xoaCanCsrfVaQuayLaiBoLoc:108, customerKhongDuocXemHoacXoaVoucherAdmin:119 |
| src/test/java/com/beautyshop/dto/AnhTheSanPhamTest.java | 1 | 5 | motAnhDuocGhiRoLaBaKhungCatCungNguon:11, haiAnhGiuCaHaiVaChiThemMotKhungCat:20, baAnhDauTienPhanBietUrlVaKhongTuNhanLaBaGocChup:29, thieuAnhKhongSinhUrlGiaHayPanelRong:40 |
| src/test/java/com/beautyshop/dto/LanThanhToanTest.java | 1 | 1 | hienThiDuLieuLuuVaThoiGianVietNam:8 |
| src/test/java/com/beautyshop/integration/AdminOrderList_MariaDb_Test.java | 3 | 9 | locHieuLucVaDemCungMotTapDon:38, locNgayTheoGioVietNamVaGiuKhoangNgayKhiQuayLai:87, phanTrangOnDinhVaGiuBoLocQuaPost:112 |
| src/test/java/com/beautyshop/integration/AiOpsBrowser.java | 1 | 1 |  |
| src/test/java/com/beautyshop/integration/AnhDaiDienSanPham_MariaDb_Test.java | 2 | 12 | trinhDuyetThucUploadXemTruocVaResponsive:43, taoThayXoaAnhVaHienThiTheoBienThe:65, kiemTraNoiDungKichThuocVaQuyenGhi:128, loiLuuDatabaseDonAnhMoiVaGiuAnhCu:154 |
| src/test/java/com/beautyshop/integration/Audit_MariaDb_Test.java | 1 | 9 | commitRollbackVaKetQuaRieng:42, dryRunKhongTinhHoSoChuaCoNguonDuyet:59, luuLaiDanhMucKhongSinhSuccess:72, batchBoundaryBaoLuuReplayVaRollback:90, rangBuocCorrelationActionVaBaoLuuDonChoDoiSoat:137, adminKhongDuocPhanCong:163 |
| src/test/java/com/beautyshop/integration/BanSaoFixture_MariaDb_Test.java | 2 | 4 | dumpVaPhucHoiSqlBsonIndexVaAnhSangDichRieng:37 |
| src/test/java/com/beautyshop/integration/BienTheSanPham_MariaDb_Test.java | 1 | 17 | haiDonCanhTranhMotSkuVaRetryKhongCapLanHai:51, checkoutDaDocSkuVanDungSoTonMoiNhatSauKhiKhoa:75, giuChotVaTraHangCoIdempotencyVaKhongTuGiaiPhongKhiHetHan:100, rollbackCheckoutHoanCaTonVaDauGhiNhan:124, crudSkuVaAnhKiemTraQuyenSoHuuBienTheVaTonDangGiu:137, haiMuoiYeuCauDongThoiCapLienTiepTheoCungSanPham:253, maDaBiChiemVaSanPhamThieuMaDuocXuLyAnToan:280, customerKhongDuocQuanTriSku:300 |
| src/test/java/com/beautyshop/integration/CatalogDonHang_MariaDb_Test.java | 2 | 16 | trangThaiDonQuyetDinhCoDuocNgungSku:56, kiemTraToanBoSkuVaCacDuongLuuTrangThai:77, donKetThucVanChanNeuTonThanhToanHoacDoiTraConTreo:125, checkoutVaNgungHoatDongTuanTu:169 |
| src/test/java/com/beautyshop/integration/CuaHang_MariaDb_Test.java | 1 | 7 | locTiengVietSapXepTheoSkuVaPhanTrang:29, chonSkuDocGiaTonVaAnhHienHanh:84 |
| src/test/java/com/beautyshop/integration/DangKyOtp_TestSupport.java | 1 | 1 |  |
| src/test/java/com/beautyshop/integration/DanhMucSanPhamThuongHieu_MariaDb_Test.java | 1 | 10 | catalogCrudUsesV1ConstraintsAndPreservesProducts:38, mucChuaCoSanPhamVanGiuBanGhiVaGanTrangThaiLap:102, trangThaiChaChiDoiVisibilityVaGiuSkuFkCungSnapshotDon:126 |
| src/test/java/com/beautyshop/integration/DocView_MariaDb_Test.java | 3 | 12 | gioKhachDocNhieuSkuTrongMotTruyVan:41, doCotSoTruyVanVaHtmlCuaNhungDuongDoc:77, dto01Sql:225 |
| src/test/java/com/beautyshop/integration/DoiTraFixture.java | 3 | 13 | doiTraNhieuMucChiNhapPhanDuBanVaGiuNguyenThanhToan:45, haiYeuCauDongThoiKhongVuotSoLuongDaMua:119 |
| src/test/java/com/beautyshop/integration/DonHangCOD_MariaDb_Test.java | 2 | 26 | bangLichSuThanhToanGiuQuyenHienThiVaLienKetHoanTien:49, skuMoiVaDemoGiuMaQuaGioVaDatCod:92, checkoutHuyVaGiaoCodEndToEnd:144, checkoutHetHangGiuNguyenMucKhacVaAdminHuyHoanTonMotLan:301, haiCustomerTranhSkuVaRollbackKhoVoucherVaGio:330, voucherConMotLuotChiChoMotDonKhiHaiSkuKhacNhau:380, quotaKhachVaRollbackHaiSlot:422, haiPostMuaLaiCungYeuCauChiGhiMotLan:464, locDonCustomerCungPredicateChoCountVaTrang:528, khoaTrangThaiSanPhamDenKhiGhiGioHoanTat:552, formMuaLaiChiApDungChoDonVaPhienDaCap:614, rollbackRetryVaHaiYeuCauTranhDonViCuoi:631, xacNhanLaiGiaVaBaoToanDonGoc:690 |
| src/test/java/com/beautyshop/integration/GoiYPhoBienDemoReport_Test.java | 1 | 1 | inBangDiemTop5:29 |
| src/test/java/com/beautyshop/integration/GoiYSanPham_MariaDb_Test.java | 1 | 6 | demBanDanhGiaYeuThichDungDieuKien:28 |
| src/test/java/com/beautyshop/integration/HoanTienMigration_MariaDb_Test.java | 1 | 3 | freshTuV1VaValidate:11, nangV11CoAttemptVaV12CoYeuCauCho:19 |
| src/test/java/com/beautyshop/integration/HoanTien_MariaDb_Test.java | 1 | 32 | codDaThuChoDoiSoatReplayVaKiemQuyenCsrf:61, haiAdminKhacKhoaMotAttemptVaKhoaDungLaiChoDonKhac:102, cungKhoaDongThoiTraCungMaVaThuLaiKhiMatPhanHoi:127, rollbackGiuLedgerVaAuditNguyenTu:140, mariaDbChanVuotTranSaiAttemptVaHaiNghiaVu:158, codChuaThuHuyDongThoiVaPaidThieuMocThuBiChan:177, haiHoSoChiTaoYeuCauKhiDuVaBaoGomPhiThucTra:195, cungAdminXacMinhCoChungTuVaReplayChiGhiAuditMotLan:241, thuLaiGiuPendingKhiNguonLoiMockHoacChungTuKhongKhop:273, haiYeuCauDongThoiCungChungTuChiMotYeuCauThanhCong:323, xacMinhCodRollbackCungAuditVaChanPhienAdminCu:343, momoDenMuonCallbackLapVaGiuNguyenHangVaVoucherDangHeld:410, webKitRefundSsr:451, soTienThangThuVaThangHoanDocLap:526 |
| src/test/java/com/beautyshop/integration/HttpLoi_MariaDb_Test.java | 3 | 10 | sec01Trace:53, httpThucGiuStatusSoHuuRoleCsrfVaErrorDispatch:83 |
| src/test/java/com/beautyshop/integration/KhuyenMaiEmail_MariaDb_Test.java | 1 | 11 | nangCapV16KhongBatConsentCu:89, backupCanAllowlistVaCsrf:107, hanMucVaTuChoiXacThucSmtp:123, chienDichVoucherChiGuiNhomDaChon:148, retryHanMucVaMatPhanHoi:172, xacNhanGuiThuVaHopThuTheoChu:201 |
| src/test/java/com/beautyshop/integration/KiemDinhDoiTra_MariaDb_Test.java | 1 | 12 | bangChungRiengTuCoGioiHanVaKiemNoiDung:26, doiHangMoiChiChinhKhoBangLenhRieng:54, traDuChiDoiChieuKhongNhapKho:78, haiAdminVaRollbackGiuaHaiDong:98, kienSaiChuaNhanVaHaiPostCungMa:181, bienBayNgayVaHoSoCu:225, giuChungTuHaiSlotVaAttempt:274, nhieuDotReplayVaChungTuNghiaVu:341, webKitKiemDinhVaXemTheoChu:396 |
| src/test/java/com/beautyshop/integration/LichSuMongoFixture.java | 1 | 4 |  |
| src/test/java/com/beautyshop/integration/LichSuTuVan_Mongo_Test.java | 1 | 22 | ledgerConfigurationFailsClosedBeforeNamespaceWrites:92, topologyFlywayAndJpa:118, ownerGuardProviderAndCsrf:134, validationAccessAndOutputBoundaries:167, listCursorSurvivesInsertAndDelete:190, permissionRotationAndDisabledWriter:208, concurrentReplayAndDeletion:226, stalledPublisherCannotResurrectDeletedConversation:246, repairDerivedMetadataAndReportLateDeletion:265, boundsCursorAndExpiry:286, crashAfterSlotAndRecover:310, webKitHistory:343, restoreDeletedAndExpired:344 |
| src/test/java/com/beautyshop/integration/MaNghiepVu_MariaDb_Test.java | 1 | 1 | capMaQuaNgayRollbackVaNhieuKetNoi:27 |
| src/test/java/com/beautyshop/integration/Momo_MariaDb_Test.java | 3 | 18 | doiSoatHaiSlotDenGatewayVaRangBuocSql:49, ipnKySaiSaiSoTienVaReplayKhongTruTonHaiLan:84, retryTransportGiuMaCuRetrySauTuChoiCoMaMoiVaDoiSoat:142, chiGiaiPhongKhiCongXacNhanHetHanVaDanhDauThanhCongMuon:172, haiRetrySauFailedChiTaoMotLanMoi:216, giuQuotaKhachVaChoDoiSoatKhoanDaThu:245, rollbackSauKhiGiuSlotDau:273, callbackDongThoiVaAttemptCuSauKhiDaChot:300, huyVaCallbackChayDuaKhongTraQuaLuot:326 |
| src/test/java/com/beautyshop/integration/MongoTat_MariaDb_Test.java | 1 | 2 | trangChinhVanChayKhiMongoTat:33 |
| src/test/java/com/beautyshop/integration/OAuth2Callback_MariaDb_Test.java | 2 | 17 | webkitDatLaiMatKhauVaXacThucLaiGoogleTrenHaiTab:84, callbackDoiCodeKiemStateVaDangNhapBangUserId:142, googleOidcKiemChuKyNonceVaEmailDaXacMinh:165, baCachLoginCungIdVaMoiPhienGopGioDungMotLan:184, webKitKhoaMoBaPhuongThuc:262, callbackDenMuonVaThuHoiPhien:305, callbackLienKetGiuPhienVaChiGhiSauXacNhanPost:358, oauthChuaCoMatKhauCanCallbackDungDanhTinhVaOtpDeThietLap:414, haiPhienGoDongThoiVanConMotDuongDangNhap:446, oauthFixture:533 |
| src/test/java/com/beautyshop/integration/PhieuGiamGia_MariaDb_Test.java | 1 | 19 | maTranPhamViVaCheckout:76, endpointPhamViChiDocVaKiemTraDauVao:137, luuPhamViQuotaVaAuditChiGhiKhiThayDoi:152, chonRongKhongMoRongVaLuuKhongGuiThongBao:170, adminCrudGiuMaVaKhoaQuyenGhi:181, kiemTraThoiGianDieuKienDonVaTranGiam:242, capMaTheoNgayVietNamVaRollbackKhongMatSo:290, taoDongThoiVaGuiLaiCungMotForm:319, maCuCungDinhDangDuocGiuVaBoQuaKhiCapMa:353 |
| src/test/java/com/beautyshop/integration/QuanTriFixture.java | 1 | 0 |  |
| src/test/java/com/beautyshop/integration/SauMua_MariaDb_Test.java | 1 | 4 | danhGiaDaGiaoChiChuMucVaChiCongKhaiSauDuyet:32, yeuThichYeuCauDangNhapIdempotentVaChiThayGioCuaMinh:96, timTaiChoTheoChuVaChongThanhCongGiaKhiSkuDaTat:119 |
| src/test/java/com/beautyshop/integration/SauMua_MongoDanhGia_Test.java | 1 | 3 | adminChiMoDonKhopVaQuayLaiDungBoLoc:39 |
| src/test/java/com/beautyshop/integration/ThongBaoKhuyenMai_MariaDb_Test.java | 1 | 11 | luaChonTuCatalogVaCacTrangTaiKhoan:38, chanSanPhamNgungBanTruocKhiGui:66, thayDoiNguoiNhanVaQuyenDocHaiTab:83, toanBoCustomerRollbackVaGuiLai:134, chanDichNgoaiVaCustomerKhongDuocSoan:151, webKitSoanGuiVaDocHaiTabKhongJs:163 |
| src/test/java/com/beautyshop/integration/ThongKe_MariaDb_Test.java | 1 | 6 | doanhThuTheoNgayVietNamLoaiDonHuyVaCustomerBiChan:49, trangDashboardRenderTrenMariaDb:162 |
| src/test/java/com/beautyshop/integration/ThongTinCuaHang_MariaDb_Test.java | 1 | 4 | shippingLienHeNoIndexVaKhongCoThaoTacGhi:38, faqGioiHanDauVaoVaEscapeTuKhoa:54, faqVaChatDocCungBanCapNhatChiTuNguonHopLe:64, webKitDiTuFooterDenChinTrangVaTimBangBanPhim:96 |
| src/test/java/com/beautyshop/integration/TuVanFaq_MariaDb_Test.java | 1 | 5 | webKitFaqVaTrangThaiChuaKiem:28, faqTimTiengVietLocNguonVaEscapeHtml:35, faqMauVeBienTheDungCungNoiDungTrongMariaDbVaTrangTuVan:55, duongDanTuVanCuDaGo:67, csrfGioiHanKyTuVaTanSuat:74 |
| src/test/java/com/beautyshop/integration/TuVanRag_MariaDb_Test.java | 1 | 13 | ragCoNguonGiaTonMoiVaFallbackKhiModelSaiHoacLoi:76, customerKhongDuocNapChiMuc:132, cauHoiChuaDuLieuCaNhanKhongGoiEmbeddingHayChat:144, phanBietIndexQueryChatVaAuditKhiRollback:176, haiWorkerQuaHanVaYeuCauThuBaDungFaq:240, webKitReindexAdmin:268 |
| src/test/java/com/beautyshop/integration/XacThucDaPhuongThuc_MariaDb_Test.java | 1 | 14 | oauthGiuaCacLanDangNhapNhanDungIdVaKhongGhiDeEmail:58, goCanPhuongThucConLaiVaHaiProviderDungCungNguoiDung:82, haiCustomerTranhCungDanhTinhChiGhiNhanChoMotChu:100, doiMatKhauTuChoiTrungVaChoThuLaiCungPhien:129, adminGuiLinkKhachTuDatTokenChiMotLanVaPhienCuBiThuHoi:149, capLinkMoiVoHieuLinkCuVaChiChoDungTrongMuoiLamPhut:198, taiKhoanChiCoOAuthDaXacMinhEmailVanCanQuyenTaiProvider:238, smtpThatBaiKhongDoiHashVaHetHanLink:252, guestThayCungPhanHoiVaPostCanCsrf:266 |
| src/test/java/com/beautyshop/integration/XacThucMigration_MariaDb_Test.java | 1 | 1 | baoToanIdLichSuVaChiChuyenDanhTinhCoBangChung:13 |
| src/test/java/com/beautyshop/integration/XacThuc_MariaDb_Test.java | 1 | 22 | dangKyBcryptEmailDuyNhatVaKhongNhanVaiTroTuClient:56, customerVaAdminDangNhapDungQuyenVaLogoutCoCsrf:82, gioGuestGopMotLanVaKiemTraTonLai:113, noticeCheckoutChiDungMotLanQuaHaiTabVaChiTietTonDuong:148, haiThietBiCungTaiKhoanMoiSnapshotGopMotLanVaCoNoticeRieng:188, rollbackGopKhongPhatNoticeVaThuLaiCungSnapshot:222, haiRequestGopCungSnapshotKhongCongHaiLan:267, serviceChiChoPhepChuDon:286, hoSoVaDiaChiChiChoPhepChuTaiKhoan:315, adminTimPhanTrangKhoaMoVaThuHoiPhienCu:387, luuDiaChiSongSongChiCoMotMacDinh:457, gioiHanMuoiDiaChiTuMayChuVanChoPhepSua:485 |
| src/test/java/com/beautyshop/inventory/InventoryRulesTest.java | 1 | 2 | availableSubtractsReserved:7, reservedCannotExceedOnHand:10 |
| src/test/java/com/beautyshop/order/BaoPhuHoanTienTest.java | 1 | 3 | duHangTraTheoHaiDotBaoGomPhiDaTra:17, cachLyKhacVaMucChuaNhanKhongChoRaSoTien:26, duHangVanCanThanhToanKhopVaKhongDemLapDongNhan:36 |
| src/test/java/com/beautyshop/order/NganSachHoanTienTest.java | 1 | 4 | truCaDaHoanVaDangGiuDenBienSoTienThucThu:9, chiGiuToanPhanTuNganSachDuongConNguyen:17, tuChoiSoAmLeDongVaVuotKieuDecimal:26 |
| src/test/java/com/beautyshop/order/OrderStatePolicyTest.java | 1 | 2 | allowNormalProgress:7, blockInvalidProgress:11 |
| src/test/java/com/beautyshop/payment/MomoReconciliationJobTest.java | 1 | 1 | tiepTucKhiMotDonLoiVaQuayLaiSauLoCuoi:12 |
| src/test/java/com/beautyshop/payment/MomoSignatureTest.java | 1 | 3 | hmacSha256MatchesRfc4231Case2:9, ipnCanonicalFieldOrderingMatchesCaptureWallet:18, mockOnlyEnabledInDevOrTestWithoutProd:27 |
| src/test/java/com/beautyshop/recommendation/DiemPhoBienPolicyTest.java | 1 | 6 | banNhieuNhungDanhGiaThapVanBiSanPhamCanBangVuotQua:24, itDanhGiaBiKeoVeTrungBinhCuaHang:47, khongCoDuLieuThiBaoCuaHangMoiVaHoaDiemTheoNgayTaoMoiHon:63, trongSoCongLaiBangMot:76 |
| src/test/java/com/beautyshop/repository/CuaHangNoiBatRepositoryTest.java | 1 | 6 | anhTheChiDocSkuVaCayDanhMucDangHoatDongTheoThuTuOnDinh:20, chiLaySanPhamActiveConHangMoiNhatVaGioiHanSoLuong:42 |
| src/test/java/com/beautyshop/repository/CuaHangTimKiemThanhPhanTest.java | 1 | 7 | timTrongThanhPhanChiLaySanPhamDangBan:59, phanTramVaGachDuoiVanDuocEscape:68, timKiemCuVanHoatDong:77, truyVanTrangChuChiDemSanPhamDangBan:85 |
| src/test/java/com/beautyshop/repository/GioHangRepositoryTest.java | 1 | 5 | haiSkuKhongNhanDongVaKhongLayGioNguoiKhac:37, ngungHienThiVanGiuGioVaGia:59, anhUploadVaAnhDemoTrongJarDuocGiu:69, anhNgoaiMauBiLoai:77 |
| src/test/java/com/beautyshop/repository/MongoDanhGiaStoreNghiTest.java | 2 | 7 | loiKetNoiThiNghiRoiThuLaiSauKhoangNghi:29, maKhongPhaiObjectIdThiKhongGoiMongo:56, getZone:69, withZone:70, millis:71, instant:72 |
| src/test/java/com/beautyshop/repository/MongoDanhGia_Store_Test.java | 2 | 17 | taoMauSaoLuu:67, haiNguoiGhiCungMucChiMotLanThanhCong:75, indexSaiChanGhiVaKhongSuaDuLieu:97, khoiDongKhiMongoTatRoiTaoIndexTruocGhiSauPhucHoi:112, getZone:122, withZone:123, instant:124, indexDuocTaoVaKhoaDuyNhatChanTrungDongDon:161, aggregationTrungBinhPhanBoNhieuSanPhamVaToanCuaHang:185, findAndModifyTheoPhienBanVaTrangThaiLocAdmin:222, phanTrangAdminVaCongKhaiMoiNhatTruoc:261, khiTrungThoiDiemThiSapTheoIdVaDemDungBoLocQuaCacTrang:275 |
| src/test/java/com/beautyshop/repository/ReviewBsonCompatibilityTest.java | 1 | 4 | documentRoundTripAcrossPackageVersions:25 |
| src/test/java/com/beautyshop/repository/ThuTuNhatKyTest.java | 1 | 1 | sortCoKhoaPhanXuVaMacDinhAnToan:7 |
| src/test/java/com/beautyshop/security/LoginRedirectTest.java | 2 | 8 | users:48, adminDangNhapTrucTiepVaoDashboard:63, adminBiChanTaiUrlAdminQuayLaiDungUrlDo:68, adminBoQuaUrlNgoaiAdminHoacKhacHost:75, customerGiuNguyenLuongCu:86, customerVanGopGioKhachSauDangNhap:95, kiemTraUrlAdminDaLuu:113 |
| src/test/java/com/beautyshop/security/OAuth2BaselineTest.java | 1 | 3 | missingOrPartialCredentialsLeaveOAuthDisabled:13, onlyRegistersProvidersWithBothCredentials:20, placeholderDoesNotEnableProviderAndBothCanBeConfigured:37 |
| src/test/java/com/beautyshop/security/OAuth2YeuCauTest.java | 1 | 1 | chiMotLanLayDuocYeuCauDaLuuTrongPhien:18 |
| src/test/java/com/beautyshop/service/AdminServiceMethodSecurityTest.java | 2 | 8 | nguoiDungRepository:33, thongKeRepository:39, thongKeService:40, nguoiDungService:41, customerBiTuChoiKhiGoiServiceAdmin:49, khachChuaDangNhapBiTuChoi:57, methodCustomerDungChungKhongBiChan:62, adminDuocGoi:69 |
| src/test/java/com/beautyshop/service/AnhTheSanPhamServiceTest.java | 2 | 8 | docTheoLoLoaiMaTrungVaKhongCongKhaiUrlNgoaiNguonChoPhep:17, boAnhTheoSkuThucCuaBienThe:30, trangRongKhongTruyVanVaLoiAnhChoPhepTemplateGiuAnhChinh:46 |
| src/test/java/com/beautyshop/service/CheckoutIntegrityTest.java | 1 | 16 | quoteDoesNotConsumeVoucherAndSubmissionUsesCurrentSkuPrice:54, giaoNhieuChieuVaMinSpendTrenHangDuDieuKien:64, shipXetMinSpendSauPhanBoVaTuBoKhiPhiBangKhong:80, shipChiXetDongThuocPhamViSauKhiTruPhanBoVaGiamToiDaBangPhi:98, phanBoDongDuTheoIdOnDinh:117, previouslyValidQuoteDoesNotBypassExpiredVoucherAtSubmit:126, foreignAddressCannotCreateOrder:132, emptyCartCannotCreateOrder:136, stockChangeAfterQuoteIsCheckedAtSubmit:141, validSmallPercentageCanRoundToZeroAndBlankCodeDoesNotApplyVoucher:147, chiTietMomoDungCungTrangThaiChoHienThiVaBuocTiepTheo:154, momoDisabledIsRejectedByUnchangedService:171, momoUsesOnlineReservationAndServerAmountsWithoutCallingGateway:175 |
| src/test/java/com/beautyshop/service/GoiYPhoBienServiceTest.java | 1 | 6 | giuThuTuXepHangVaCatSoLuong:47, danhGiaTuStoreDuocGhepVaoDiemBayes:64, storeLoiThiBoThanhPhanDanhGiaVanXepHangTheoBan:78, cuaHangMoiRoiVeSanPhamMoiNhat:89 |
| src/test/java/com/beautyshop/service/HoanTienGateTest.java | 1 | 1 | khiTatXacMinhKhongDocNguonChungTuVaKhongGhiLedger:17 |
| src/test/java/com/beautyshop/service/KiemDinhDoiTraTest.java | 1 | 1 | duBanCanChecklistVaPhanLoaiDuLuongNhan:8 |
| src/test/java/com/beautyshop/service/LichSuTuVanTest.java | 1 | 3 | defaultsDisableSavingAndCleanupWithoutMongoOrSql:27, filterBothSidesAndExcludeAdmin:51, slowStoreDoesNotExhaustChatThreads:60 |
| src/test/java/com/beautyshop/service/MatKhauMoiTest.java | 1 | 2 | soSanhVoiHashHienTaiVaDatLanDauKhiChuaCoHash:10, kiemXacNhanSoKyTuVaSoByteUtf8:22 |
| src/test/java/com/beautyshop/service/MuaLaiTest.java | 1 | 1 | dungTonVaSoLuongHienTai:15 |
| src/test/java/com/beautyshop/service/NoiDungTuVanTest.java | 1 | 2 | locTruocKhiChiaDoanHoacTimNguon:11, chiLapChiMucUrlDaDuyetVaCatalogCongKhaiSach:21 |
| src/test/java/com/beautyshop/service/SauMuaDanhGiaServiceTest.java | 3 | 20 | danhGiaCongKhaiChiDocLaiMotLanVaPhanBietLoiKho:66, br16DonDaGiaoCuaChinhNguoiMuaThiTaoChoDuyet:82, br16ChuaGiaoHoacKhongPhaiChuDonThiKhongGhiStore:95, moiDongDonChiMotDanhGia:106, suaThiAnChoDuyetLaiVaAdminDuyetSaiPhienBanBiTuChoi:114, phienBanKhongHopLeHoacThieuBiChanTruocKhiGoiStore:138, noiDungQuaDaiHoacSoSaoNgoaiKhoangBiChan:145, khoDanhGiaLoiThiTrangSanPhamVaTheVanChayCoCoBao:158, cuaChuMuc:203, tao:210, sua:230, congKhai:246, danhSachAdmin:255, datHienThi:266, tomTatNhieu:280, tomTatCuaHang:302, thongKe:308 |
| src/test/java/com/beautyshop/service/SnapshotAuditTest.java | 1 | 1 | chiChapNhanKieuNghiepVu:8 |
| src/test/java/com/beautyshop/service/ThongKeServiceTest.java | 1 | 14 | doanhThuLoaiDonHuyVaSoSanhKyTruocTheoGioVietNam:71, kyTrongHienThiTrangThaiRongVaKhongSoSanh:142, chiSoVaCanhBaoMoiDungGioGiaoNguongTonVaTrangThaiLanThanhToan:161, boLocSaiTraVeKyMacDinhKemLoi:230 |
| src/test/java/com/beautyshop/service/ThuTaiKhoanSmtpTest.java | 1 | 1 | relayFixture:21 |
| src/test/java/com/beautyshop/service/ThuTaiKhoan_MariaDb_Test.java | 1 | 18 | chanThayDoiQuanTriVienDuoiKhoa:43, haiAdminVaRollback:75, replayDongThoiVaThuHoiQuyenAdmin:101, hetLeaseKhongGuiLai:126, leaseNguoiNhanVaKetQuaGui:141, thuLaiDungLichVaDungSauBonLan:177, workerHetLeaseTruocKhiGhiKetQua:199, phanBietKhongDoiVaFormCuSauKhoaMo:212, rollbackTheoTungDiemVaRetry:222, sauSmtpMatKetNoiKhiGhiSent:261, workerChiThayEventSauCommitVaGiuThuTu:281, khoaAdminTrongKhiGhi:305, workerCuTraVeSauKhiPollerDaThuHoiLease:333 |
| src/test/java/com/beautyshop/service/TrangChuServiceTest.java | 2 | 9 | loaiDaTachChuanHoaDemTheoBoLocVaLayToiDaNam:28, nghiThucLayDuongDanTheoTenDanhMucVaBoLienKetKhiKhongCoSanPham:48, hoatChatChiHienKhiCoSanPhamKhopTuKhoa:63, chuanHoaVietHoaChuDau:77, getTenDanhMuc:86, getDuongDan:87, getSoSanPham:88 |
| src/test/java/com/beautyshop/service/VectorMariaDbTest.java | 1 | 1 | fixture:20 |
| src/test/java/com/beautyshop/shipping/ShippingFeePolicyTest.java | 1 | 3 | feeBelowThreshold:8, freeAtThreshold:11, rejectNegativeAmount:14 |

## Liên kết HTML, CSS và JavaScript

Đầu mối là nơi đầu tiên trong mã ứng dụng dùng tên file hoặc tên view. Với view ghép động, trang lỗi theo mã HTTP, import CSS hoặc tên trùng, phải đối chiếu resolver. Kết quả rỗng giữ UNCERTAIN. Các file vendor có thể tự mô tả trong comment, vì vậy kết quả không chứng minh script đã chạy trong browser.

| Tài nguyên | Đầu mối trong main |
|---|---|
| src/main/resources/static/css/admin.css | src/main/resources/static/css/storefront.css:878, src/main/resources/templates/fragments/head.html:16 |
| src/main/resources/static/css/assistant.css | src/main/resources/templates/fragments/head.html:17 |
| src/main/resources/static/css/base.css | src/main/resources/templates/fragments/head.html:9 |
| src/main/resources/static/css/brand-hero.css | src/main/resources/static/css/storefront.css:674, src/main/resources/templates/fragments/head.html:15 |
| src/main/resources/static/css/components.css | src/main/resources/templates/fragments/head.html:10 |
| src/main/resources/static/css/contact.css | src/main/resources/templates/fragments/head.html:19 |
| src/main/resources/static/css/product-accordion.css | src/main/resources/templates/fragments/head.html:13 |
| src/main/resources/static/css/reference-pages.css | src/main/resources/templates/fragments/head.html:14 |
| src/main/resources/static/css/storefront.css | src/main/resources/templates/fragments/head.html:12 |
| src/main/resources/static/css/support.css | src/main/resources/templates/fragments/head.html:20 |
| src/main/resources/static/css/tokens.css | src/main/resources/templates/fragments/head.html:8 |
| src/main/resources/static/css/vendor/swiper-14.4.0.min.css | src/main/resources/templates/fragments/head.html:11 |
| src/main/resources/static/js/admin-picker.js | src/main/resources/templates/admin/voucher/form.html:72, src/main/resources/templates/notification/compose.html:52 |
| src/main/resources/static/js/app.js | src/main/resources/templates/fragments/head.html:21 |
| src/main/resources/static/js/assistant.js | src/main/resources/templates/fragments/head.html:18 |
| src/main/resources/static/js/cart.js | src/main/resources/templates/cart/index.html:106 |
| src/main/resources/static/js/catalog-preview.js | src/main/resources/templates/product/list.html:124 |
| src/main/resources/static/js/chat.js | src/main/resources/templates/chat/index.html:124 |
| src/main/resources/static/js/checkout.js | src/main/resources/templates/order/checkout.html:180 |
| src/main/resources/static/js/contact.js | src/main/resources/templates/fragments/contact.html:25 |
| src/main/resources/static/js/dashboard.js | src/main/resources/templates/admin/dashboard.html:434 |
| src/main/resources/static/js/home-carousel.js | src/main/resources/templates/home/index.html:197 |
| src/main/resources/static/js/home-motion.js | src/main/resources/templates/home/index.html:194 |
| src/main/resources/static/js/home-story.js | src/main/resources/templates/home/index.html:195 |
| src/main/resources/static/js/order-detail.js | src/main/resources/templates/order/customer-detail.html:151, src/main/resources/templates/order/detail.html:174 |
| src/main/resources/static/js/product-card-3d.js | src/main/resources/templates/fragments/head.html:22 |
| src/main/resources/static/js/promo-unsubscribe.js | src/main/resources/templates/notification/unsubscribe.html:6 |
| src/main/resources/static/js/return-evidence.js | src/main/resources/templates/return/detail.html:163, src/main/resources/templates/return/form.html:32 |
| src/main/resources/static/js/review-form.js | src/main/resources/templates/order/review.html:32 |
| src/main/resources/static/js/support.js | src/main/resources/templates/support/room.html:45 |
| src/main/resources/static/js/vendor/ScrollTrigger-3.15.1.min.js | Chưa phân giải |
| src/main/resources/static/js/vendor/chart-4.6.1.umd.min.js | src/main/resources/templates/admin/dashboard.html:433 |
| src/main/resources/static/js/vendor/gsap-3.15.1.min.js | src/main/resources/templates/home/index.html:193 |
| src/main/resources/static/js/vendor/swiper-14.4.0.min.js | src/main/resources/templates/home/index.html:196 |
| src/main/resources/static/js/voucher-scope.js | src/main/resources/templates/admin/voucher/form.html:73 |
| src/main/resources/static/js/wishlist.js | src/main/resources/templates/auth/wishlist.html:68, src/main/resources/templates/home/index.html:198, src/main/resources/templates/product/detail.html:128 |
| src/main/resources/templates/admin/audit/detail.html | src/main/java/com/beautyshop/controller/admin/NhatKyQuanTri_Controller.java:57 |
| src/main/resources/templates/admin/audit/list.html | src/main/java/com/beautyshop/controller/admin/NhatKyQuanTri_Controller.java:49 |
| src/main/resources/templates/admin/backups.html | src/main/java/com/beautyshop/controller/admin/AdminSaoLuu_Controller.java:13 |
| src/main/resources/templates/admin/catalog/form.html | src/main/java/com/beautyshop/controller/admin/AdminDanhMucSanPhamThuongHieu_Controller.java:122 |
| src/main/resources/templates/admin/catalog/list.html | src/main/java/com/beautyshop/controller/admin/AdminDanhMucSanPhamThuongHieu_Controller.java:54 |
| src/main/resources/templates/admin/chat/index.html | src/main/java/com/beautyshop/controller/admin/AdminTuVan_Controller.java:24 |
| src/main/resources/templates/admin/dashboard-kpi.html | src/main/resources/templates/admin/dashboard.html:49 |
| src/main/resources/templates/admin/dashboard.html | src/main/java/com/beautyshop/controller/NguonDieuHuong.java:63, src/main/java/com/beautyshop/controller/admin/AdminTongQuan_Controller.java:20, src/main/java/com/beautyshop/security/LoginSuccess_Handler.java:25 |
| src/main/resources/templates/admin/user/detail.html | src/main/java/com/beautyshop/controller/admin/AdminBaoMatTaiKhoan_Controller.java:62 |
| src/main/resources/templates/admin/user/list.html | src/main/java/com/beautyshop/controller/admin/AdminNguoiDung_Controller.java:59 |
| src/main/resources/templates/admin/user/reviews.html | src/main/java/com/beautyshop/controller/admin/AdminSauMua_Controller.java:78 |
| src/main/resources/templates/admin/variant/form.html | src/main/java/com/beautyshop/controller/AnhTaiLen_Advice.java:58, src/main/java/com/beautyshop/controller/admin/AdminBienTheSanPham_Controller.java:107 |
| src/main/resources/templates/admin/variant/list.html | src/main/java/com/beautyshop/controller/admin/AdminBienTheSanPham_Controller.java:42 |
| src/main/resources/templates/admin/voucher/form.html | src/main/java/com/beautyshop/controller/admin/AdminPhieuGiamGia_Controller.java:117 |
| src/main/resources/templates/admin/voucher/list.html | src/main/java/com/beautyshop/controller/admin/AdminPhieuGiamGia_Controller.java:54 |
| src/main/resources/templates/auth/account.html | src/main/java/com/beautyshop/controller/TaiKhoan_Controller.java:225 |
| src/main/resources/templates/auth/address-form.html | src/main/java/com/beautyshop/controller/DiaChiNguoiDung_Controller.java:83 |
| src/main/resources/templates/auth/addresses.html | src/main/java/com/beautyshop/controller/DiaChiNguoiDung_Controller.java:30 |
| src/main/resources/templates/auth/forgot-password.html | src/main/java/com/beautyshop/controller/DatLaiMatKhau_Controller.java:31 |
| src/main/resources/templates/auth/login.html | src/main/java/com/beautyshop/controller/Bootstrap_Controller.java:104 |
| src/main/resources/templates/auth/register.html | src/main/java/com/beautyshop/controller/TaiKhoan_Controller.java:50 |
| src/main/resources/templates/auth/reset-password.html | src/main/java/com/beautyshop/controller/DatLaiMatKhau_Controller.java:57 |
| src/main/resources/templates/auth/security.html | src/main/java/com/beautyshop/controller/BaoMatTaiKhoan_Controller.java:84 |
| src/main/resources/templates/auth/wishlist.html | src/main/java/com/beautyshop/controller/SauMua_Controller.java:138 |
| src/main/resources/templates/cart/index.html | src/main/java/com/beautyshop/controller/GioHang_Controller.java:45 |
| src/main/resources/templates/chat/history.html | src/main/java/com/beautyshop/controller/LichSuTuVan_Controller.java:29 |
| src/main/resources/templates/chat/index.html | src/main/java/com/beautyshop/controller/TuVan_Controller.java:54, src/main/java/com/beautyshop/controller/admin/AdminTuVan_Controller.java:24 |
| src/main/resources/templates/error.html | src/main/java/com/beautyshop/ai/AiMetrics.java:31, src/main/java/com/beautyshop/bootstrap/MariaDbCollationPreflight.java:80, src/main/java/com/beautyshop/controller/AnhTaiLen_Advice.java:41 |
| src/main/resources/templates/error/400.html | Chưa phân giải |
| src/main/resources/templates/error/403.html | Chưa phân giải |
| src/main/resources/templates/error/404.html | Chưa phân giải |
| src/main/resources/templates/error/409.html | Chưa phân giải |
| src/main/resources/templates/error/413.html | src/main/java/com/beautyshop/controller/AnhTaiLen_Advice.java:41 |
| src/main/resources/templates/error/429.html | Chưa phân giải |
| src/main/resources/templates/error/500.html | Chưa phân giải |
| src/main/resources/templates/fragments/admin-nav.html | src/main/resources/templates/fragments/header.html:111 |
| src/main/resources/templates/fragments/admin-table.html | src/main/resources/templates/admin/catalog/form.html:13, src/main/resources/templates/admin/catalog/list.html:20, src/main/resources/templates/admin/variant/form.html:41 |
| src/main/resources/templates/fragments/assistant-robot.html | src/main/resources/templates/fragments/footer.html:76 |
| src/main/resources/templates/fragments/commerce.html | src/main/resources/templates/auth/wishlist.html:28, src/main/resources/templates/chat/index.html:8, src/main/resources/templates/fragments/footer.html:93 |
| src/main/resources/templates/fragments/contact.html | src/main/resources/templates/fragments/footer.html:63 |
| src/main/resources/templates/fragments/error.html | src/main/resources/templates/error.html:6, src/main/resources/templates/error/400.html:6, src/main/resources/templates/error/403.html:6 |
| src/main/resources/templates/fragments/footer.html | src/main/resources/templates/admin/audit/detail.html:21, src/main/resources/templates/admin/audit/list.html:30, src/main/resources/templates/admin/backups.html:11 |
| src/main/resources/templates/fragments/head.html | src/main/resources/templates/admin/audit/detail.html:3, src/main/resources/templates/admin/audit/list.html:3, src/main/resources/templates/admin/backups.html:1 |
| src/main/resources/templates/fragments/header.html | src/main/resources/templates/admin/audit/detail.html:4, src/main/resources/templates/admin/audit/list.html:4, src/main/resources/templates/admin/backups.html:2 |
| src/main/resources/templates/fragments/lich-su-thanh-toan.html | src/main/resources/templates/order/customer-detail.html:61, src/main/resources/templates/order/detail.html:85 |
| src/main/resources/templates/fragments/nav-fields.html | src/main/resources/templates/admin/voucher/form.html:14, src/main/resources/templates/order/detail.html:138, src/main/resources/templates/return/fields.html:4 |
| src/main/resources/templates/fragments/product-card.html | src/main/resources/templates/home/index.html:127, src/main/resources/templates/product/list.html:114 |
| src/main/resources/templates/fragments/rating.html | src/main/resources/templates/admin/user/reviews.html:49, src/main/resources/templates/fragments/product-card.html:66, src/main/resources/templates/product/detail.html:98 |
| src/main/resources/templates/fragments/ui.html | src/main/resources/templates/admin/audit/list.html:29, src/main/resources/templates/admin/backups.html:3, src/main/resources/templates/admin/catalog/form.html:7 |
| src/main/resources/templates/fragments/wishlist.html | src/main/resources/templates/auth/wishlist.html:17, src/main/resources/templates/fragments/product-card.html:75, src/main/resources/templates/home/index.html:7 |
| src/main/resources/templates/home/index.html | src/main/java/com/beautyshop/controller/Bootstrap_Controller.java:96 |
| src/main/resources/templates/notification/compose.html | src/main/java/com/beautyshop/controller/admin/AdminThongBaoKhuyenMai_Controller.java:40 |
| src/main/resources/templates/notification/detail.html | src/main/java/com/beautyshop/controller/ThongBaoKhuyenMai_Controller.java:32 |
| src/main/resources/templates/notification/inbox.html | src/main/java/com/beautyshop/controller/ThongBaoKhuyenMai_Controller.java:26 |
| src/main/resources/templates/notification/preferences.html | src/main/java/com/beautyshop/controller/TuyChonThu_Controller.java:18 |
| src/main/resources/templates/notification/preview.html | src/main/java/com/beautyshop/controller/admin/AdminThongBaoKhuyenMai_Controller.java:72 |
| src/main/resources/templates/notification/unsubscribe.html | src/main/java/com/beautyshop/controller/TuyChonThu_Controller.java:27 |
| src/main/resources/templates/order/checkout.html | src/main/java/com/beautyshop/controller/Checkout_Controller.java:48 |
| src/main/resources/templates/order/customer-detail.html | src/main/java/com/beautyshop/controller/DonHang_Controller.java:84 |
| src/main/resources/templates/order/detail.html | src/main/java/com/beautyshop/controller/admin/AdminDonHang_Controller.java:61 |
| src/main/resources/templates/order/list.html | src/main/java/com/beautyshop/controller/DonHang_Controller.java:57, src/main/java/com/beautyshop/controller/admin/AdminDonHang_Controller.java:39 |
| src/main/resources/templates/order/momo-mock.html | src/main/java/com/beautyshop/controller/Momo_Controller.java:76 |
| src/main/resources/templates/order/momo-return.html | src/main/java/com/beautyshop/controller/Momo_Controller.java:70 |
| src/main/resources/templates/order/refunds.html | src/main/java/com/beautyshop/controller/HoanTien_Controller.java:22, src/main/java/com/beautyshop/controller/admin/AdminHoanTien_Controller.java:35 |
| src/main/resources/templates/order/review.html | src/main/java/com/beautyshop/controller/SauMua_Controller.java:78 |
| src/main/resources/templates/product/detail.html | src/main/java/com/beautyshop/controller/CuaHang_Controller.java:120 |
| src/main/resources/templates/product/list.html | src/main/java/com/beautyshop/controller/CuaHang_Controller.java:90 |
| src/main/resources/templates/return/detail.html | src/main/java/com/beautyshop/controller/SauMua_Controller.java:124, src/main/java/com/beautyshop/controller/admin/AdminSauMua_Controller.java:136 |
| src/main/resources/templates/return/fields.html | src/main/resources/templates/return/detail.html:59 |
| src/main/resources/templates/return/form.html | src/main/java/com/beautyshop/controller/SauMua_Controller.java:105 |
| src/main/resources/templates/return/list.html | src/main/java/com/beautyshop/controller/SauMua_Controller.java:114, src/main/java/com/beautyshop/controller/admin/AdminSauMua_Controller.java:120 |
| src/main/resources/templates/shop/faq.html | src/main/java/com/beautyshop/controller/ThongTinCuaHang_Controller.java:76, src/main/resources/templates/fragments/footer.html:42, src/main/resources/templates/shop/info.html:75 |
| src/main/resources/templates/shop/info.html | src/main/java/com/beautyshop/controller/ThongTinCuaHang_Controller.java:62 |
| src/main/resources/templates/support/room.html | src/main/java/com/beautyshop/controller/HoTro_Controller.java:28 |

## Nội dung trùng byte

374 nhóm tệp khác rỗng có cùng SHA-256 trong baseline. Bản chụp trước/sau hoặc fixture trùng vẫn có thể là bằng chứng riêng. Sau đây là các nhóm có tài nguyên runtime và bản khác ngoài runtime (tối đa 12 ví dụ).

Không thấy nhóm trùng byte chứa tài nguyên tĩnh runtime khác rỗng.
