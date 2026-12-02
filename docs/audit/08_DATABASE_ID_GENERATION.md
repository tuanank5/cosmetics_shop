# Cách tạo ID và mã nghiệp vụ theo từng bảng

Tài liệu đối chiếu **59 bảng MariaDB trong migration mặc định đến V26** và **1 bảng vector tùy chọn** tại mốc Git `444e429`. Bảng kiểm kê cũ có 58 bảng, đã gồm bảng vector. Hai bảng xuất hiện sau mốc kiểm kê là `chi_muc_tu_van_json` (V24) và `luu_tru_oauth_v6` (V26). Phần cuối ghi thêm hai bảng V27 có trong ref `origin/main` (`3cb40d5`) tại thời điểm đối chiếu. Nguồn kiểm tra là migration và mã ghi dữ liệu trong repository. [Kiểm toán schema](01_DATABASE_AUDIT.md) · [Danh mục cột CSV](database_column_inventory.csv) · [Migration mặc định](../../src/main/resources/db/migration) · [Migration vector](../../src/main/resources/db/vector)

## Đọc ID trong hệ thống

- **Khóa chính (PK)** định danh dòng. Với `BIGINT AUTO_INCREMENT`, MariaDB cấp số khi `INSERT` bỏ qua cột ID. JPA lấy số qua `GenerationType.IDENTITY`. Mã JDBC có thể lấy bằng `RETURNING` hoặc tra lại bằng khóa duy nhất, tùy luồng. Dãy tăng theo từng bảng và có thể khuyết số. [Ánh xạ tài khoản](../../src/main/java/com/beautyshop/model/NguoiDung.java) · [Ví dụ ghi đơn hàng](../../src/main/java/com/beautyshop/repository/DonHang_Repository.java)
- **Khóa ngoại (FK)** dùng lại ID của dòng được tham chiếu. **Khóa ghép** định danh dòng bằng cả tổ hợp cột. Ví dụ bản ghi trừ tồn COD lấy cặp ID của đơn và biến thể đã có.
- **Mã nghiệp vụ** phục vụ hiển thị, tra cứu hoặc thao tác như áp voucher. Ví dụ một đơn có thể có PK `42` và mã hiển thị `DH02122026-00017`. `chi_tiet_don_hang.ma_don_hang` lưu `42`. Lần thu COD của đơn đó có PK riêng, mã hiển thị `TT…` và mã yêu cầu `COD-42`.

## Tài khoản, catalog và giỏ hàng

| Bảng | Khóa chính | Cách tạo và mã liên quan | DDL |
|---|---|---|---|
| `nguoi_dung` | `ma_nguoi_dung` | Tự tăng khi tạo tài khoản. Trigger cấp `KH…` vào `ma_hien_thi` cho Customer. Admin có ID số và `ma_hien_thi = NULL`. | V1, V16 |
| `dia_chi_nguoi_dung` | `ma_dia_chi` | Tự tăng khi thêm địa chỉ. `ma_nguoi_dung` lấy từ tài khoản sở hữu địa chỉ. | V1 |
| `danh_tinh_oauth` | `ma_danh_tinh` | Tự tăng khi liên kết. Cặp `nha_cung_cap` và `ma_dinh_danh_nha_cung_cap` nhận diện tài khoản Google/GitHub. Giá trị định danh do provider cung cấp. V7 chép liên kết Customer cũ và để DB cấp PK mới. | V7 |
| `luu_tru_oauth_v6` | `ma_nguoi_dung` | V26 chép nguyên ID tài khoản của dữ liệu OAuth V6 vào bảng lưu trữ một lần. Auth hiện hành dùng `danh_tinh_oauth`. | V26 |
| `yeu_cau_dat_lai_mat_khau` | `ma_yeu_cau` | Tự tăng khi tạo yêu cầu. `token_bam` lưu hash của token đặt lại mật khẩu. | V7 |
| `thu_trang_thai_tai_khoan` | `ma_thu` | Tự tăng khi ghi thư thông báo khóa hoặc mở tài khoản vào hàng đợi. | V10 |
| `danh_muc` | `ma_danh_muc` | Tự tăng. Trigger cấp `DM…` vào `ma_hien_thi`. `duong_dan` là slug của danh mục. | V1, V15 |
| `thuong_hieu` | `ma_thuong_hieu` | Tự tăng. Trigger cấp `TH…` vào `ma_hien_thi`. `duong_dan` là slug của thương hiệu. | V1, V15 |
| `san_pham` | `ma_san_pham` | Tự tăng. Trigger cấp `SP…` vào `ma_hien_thi`. V20 cấp bù mã `SP…` cho sản phẩm cũ còn thiếu. `duong_dan` là slug sản phẩm. | V1, V15, V20 |
| `bien_the_san_pham` | `ma_bien_the` | Tự tăng. Luồng tạo mới cấp `sku` theo mã của sản phẩm cha và bộ đếm riêng của sản phẩm. | V1, V20 |
| `gio_hang` | `ma_gio_hang` | Tự tăng lần đầu tạo giỏ DB. `ma_nguoi_dung` xác định một giỏ cho mỗi tài khoản. Giỏ Guest lưu trong session. | V1 |
| `chi_tiet_gio_hang` | `ma_chi_tiet_gio_hang` | Tự tăng khi thêm SKU lần đầu vào giỏ. Cặp `ma_gio_hang`, `ma_bien_the` xác định dòng để cập nhật số lượng. | V1 |
| `ghi_nhan_gop_gio_hang` | `ma_gop` | Dùng UUID của giỏ Guest khi gộp lúc đăng nhập. Khi mua lại, Java dùng `UUID.nameUUIDFromBytes` từ chuỗi `reorder:<ID khách>:<ID đơn>:<UUID yêu cầu>` để nhận ra thao tác gửi lại. | V3 |
| `san_pham_yeu_thich` | `ma_yeu_thich` | Tự tăng khi thêm yêu thích. Cặp `ma_nguoi_dung`, `ma_san_pham` duy nhất. | V1 |

Nguồn luồng ghi [OAuth](../../src/main/java/com/beautyshop/service/DanhTinhOAuth_Service.java) · [Biến thể](../../src/main/java/com/beautyshop/service/BienTheSanPham_Service.java) · [Giỏ và mua lại](../../src/main/java/com/beautyshop/service/GioHang_Service.java) · [Lưu trữ OAuth V26](../../src/main/resources/db/migration/V26__luu_tru_va_bo_oauth_legacy.sql)

## Voucher, đơn hàng, thanh toán và tồn kho

| Bảng | Khóa chính | Cách tạo và mã liên quan | DDL |
|---|---|---|---|
| `phieu_giam_gia` | `ma_phieu_giam_gia` | Tự tăng. Repository cấp mã áp dụng `GG…` vào `ma_ap_dung` khi tạo voucher qua Admin. | V1, V18 |
| `thu_tu_phieu_giam_gia_ngay` | `ngay` | Repository lấy ngày Việt Nam từ giờ UTC của DB, tạo dòng với `thu_tu = 1` hoặc tăng số của dòng có ngày đó. | V18 |
| `yeu_cau_tao_phieu_giam_gia` | `ma_yeu_cau` | Controller sinh UUID cho form tạo. Repository lưu UUID để xử lý mỗi yêu cầu một lần và ghi `ma_phieu_giam_gia` sau khi tạo thành công. | V18 |
| `pham_vi_phieu_san_pham` | `ma_phieu_giam_gia`, `ma_san_pham` | Ghép ID voucher với ID sản phẩm được chọn. | V9 |
| `pham_vi_phieu_danh_muc` | `ma_phieu_giam_gia`, `ma_danh_muc` | Ghép ID voucher với ID danh mục được chọn. | V9 |
| `pham_vi_phieu_thuong_hieu` | `ma_phieu_giam_gia`, `ma_thuong_hieu` | Ghép ID voucher với ID thương hiệu được chọn. | V9 |
| `pham_vi_phieu_nguoi_dung` | `ma_phieu_giam_gia`, `ma_nguoi_dung` | Ghép ID voucher với ID khách hàng được chọn. | V9 |
| `don_hang` | `ma_don_hang` | Tự tăng. Khi checkout, repository truyền chuỗi rỗng vào `ma_don_hang_hien_thi` để trigger cấp `DH…`. Trigger giữ mã được cung cấp sẵn khi import. | V1, V15 |
| `chi_tiet_don_hang` | `ma_chi_tiet_don_hang` | Tự tăng cho từng dòng hàng. Dòng lấy `ma_don_hang`, `ma_bien_the` đã có và chụp lại SKU vào `sku_khi_dat`. | V1 |
| `tam_giu_phieu_giam_gia` | `ma_giu_phieu_giam_gia` | Tự tăng khi ghi lượt voucher của đơn. V9 đặt khóa duy nhất theo cặp đơn và slot, đồng thời theo cặp đơn và voucher. | V1, V9 |
| `tam_giu_ton_kho` | `ma_giu_ton_kho` | Tự tăng khi tạo dòng giữ tồn. Giữ hàng theo ID đơn và ID biến thể. | V1 |
| `ghi_nhan_tru_kho_cod` | `ma_don_hang`, `ma_bien_the` | Ghép ID đơn COD và ID biến thể để ghi nhận trừ tồn. | V2 |
| `lan_thanh_toan` | `ma_lan_thanh_toan` | Tự tăng cho từng lần thanh toán. Trigger cấp `TT…` vào `ma_hien_thi`. `ma_yeu_cau` là `COD-<ID đơn>` cho COD hoặc UUID do Java tạo cho MoMo. MoMo dùng `orderId = <mã hiển thị đơn>-<requestId>`. `ma_giao_dich_cong` lấy từ `transId` của cổng hoặc adapter mock. | V1, V16 |
| `van_chuyen` | `ma_van_chuyen` | Tự tăng khi tạo bản ghi vận chuyển. `ma_don_hang` nối bản ghi với đơn. | V1 |

Nguồn luồng ghi [Voucher và phạm vi áp dụng](../../src/main/java/com/beautyshop/repository/PhieuGiamGia_Repository.java) · [Đơn, COD và vận chuyển](../../src/main/java/com/beautyshop/repository/DonHang_Repository.java) · [Tồn kho](../../src/main/java/com/beautyshop/repository/TonKho_Repository.java) · [MoMo](../../src/main/java/com/beautyshop/service/ThanhToanMomo_Service.java) · [Cấu trúc `orderId` của MoMo](../../src/main/java/com/beautyshop/payment/MomoGateway.java)

## Đánh giá, đổi trả, hoàn tiền và hỗ trợ

| Bảng | Khóa chính | Cách tạo và mã liên quan | DDL |
|---|---|---|---|
| `danh_gia` (MariaDB) | `ma_danh_gia` | DDL lịch sử cấp số tự tăng khi có `INSERT`. Đánh giá mới của ứng dụng được lưu ở MongoDB với `_id` riêng. | V1 |
| `yeu_cau_doi_tra` | `ma_yeu_cau_doi_tra` | Tự tăng khi khách gửi hồ sơ. Trigger cấp `DT…` vào `ma_hien_thi`. | V1, V15 |
| `chi_tiet_doi_tra` | `ma_chi_tiet_doi_tra` | Tự tăng cho từng dòng yêu cầu. Dòng dùng lại ID hồ sơ và ID của dòng hàng trong đơn. | V1 |
| `thao_tac_doi_tra` | `ma_thao_tac` | Controller cấp UUID cho form thao tác. Service lưu UUID nhận lại cùng thông tin thao tác để nhận diện yêu cầu gửi lại. | V11 |
| `kien_doi_tra` | `ma_kien` | Tự tăng khi nhận kiện mới. `tham_chieu` là mã đối chiếu kiện do người vận hành cung cấp. `ma_nhan` và `ma_xac_nhan` lấy UUID của thao tác tương ứng. | V11 |
| `dong_nhan_doi_tra` | `ma_dong_nhan` | Tự tăng khi lần đầu ghi nhận một dòng trả trong kiện. Cặp `ma_kien`, `ma_dong_tra` dùng để cập nhật dòng đã có. | V11 |
| `ket_qua_kiem_doi_tra` | `ma_kiem` | Dùng lại `thao_tac_doi_tra.ma_thao_tac` của lần kiểm định. | V11 |
| `nhap_kho_doi_tra` | `ma_dong_nhan` | Dùng lại `dong_nhan_doi_tra.ma_dong_nhan` để mỗi dòng nhận có tối đa một bản ghi nhập kho của luồng V11. | V11 |
| `ket_thuc_doi_tra` | `ma_yeu_cau` | Dùng lại `yeu_cau_doi_tra.ma_yeu_cau_doi_tra` cho bản ghi kết thúc hồ sơ. | V11 |
| `bang_chung_doi_tra` | `ma_tep` | Java sinh UUID riêng mỗi tệp chứng cứ rồi lưu cùng ID hồ sơ. `sha256` dùng đối chiếu nội dung tệp. | V21 |
| `nhat_ky_xu_ly_doi_tra` | `ma_thao_tac` | Dùng lại `thao_tac_doi_tra.ma_thao_tac` cho ghi chú hoặc bằng chứng điều chỉnh kho của thao tác. | V21 |
| `so_hoan_tien` | `ma_yeu_cau_hoan` | Java sinh UUID khi lập yêu cầu mới. Trigger cấp `HT…` vào `ma_hien_thi`. `khoa_idempotency` nhận diện lệnh lập yêu cầu, còn `ma_chung_tu` tham chiếu chứng từ thực chi. | V12, V13, V15 |
| `cuoc_ho_tro` | `ma_yeu_cau` | Dùng lại ID hồ sơ đổi trả khi ghi cuộc hỗ trợ lần đầu. | V23 |
| `tin_ho_tro` | `ma_tin` | Tự tăng khi ghi tin. Giao diện tạo UUID yêu cầu gửi (`ma_gui`). Tổ hợp ID cuộc, ID người gửi và `ma_gui` nhận diện tin gửi lại. | V23 |
| `doc_tin_ho_tro` | `ma_yeu_cau`, `ma_nguoi_doc` | Ghép ID cuộc hỗ trợ với ID người đọc. `ma_tin_cuoi` lấy ID tin mới nhất đã đọc. | V23 |

Nguồn luồng ghi [Hồ sơ đổi trả](../../src/main/java/com/beautyshop/repository/DoiTra_Repository.java) · [Kiểm định đổi trả](../../src/main/java/com/beautyshop/service/KiemDinhDoiTra_Service.java) · [Tệp chứng cứ](../../src/main/java/com/beautyshop/service/BangChungDoiTra_Service.java) · [Hoàn tiền](../../src/main/java/com/beautyshop/service/HoanTien_Service.java) · [Hỗ trợ](../../src/main/java/com/beautyshop/service/HoTro_Service.java)

## Thông báo, kiểm toán, sao lưu và chỉ mục tư vấn

| Bảng | Khóa chính | Cách tạo và mã liên quan | DDL |
|---|---|---|---|
| `nhat_ky_quan_tri` | `ma_nhat_ky` | Tự tăng khi ghi sự kiện audit. `correlation_id` nối các bản ghi cùng thao tác. | V7 |
| `bao_luu_nhat_ky` | `ma_nhat_ky`, `ly_do` | Ghép ID nhật ký hiện có với một lý do bảo lưu được DDL cho phép. | V8 |
| `chien_dich_thong_bao` | `ma_chien_dich` | Java sinh UUID khi tạo chiến dịch. | V14 |
| `muc_tieu_thong_bao` | `ma_chien_dich`, `ma_nguoi_dung` | Ghép UUID chiến dịch và ID khách được chọn làm đối tượng. | V14 |
| `thong_bao_nguoi_dung` | `ma_chien_dich`, `ma_nguoi_dung` | Ghép UUID chiến dịch và ID khách nhận thông báo vào hộp thư web. | V14 |
| `tuy_chon_thu` | `ma_nguoi_dung` | Dùng lại ID tài khoản khi ghi tùy chọn nhận thư. Mỗi tài khoản có một dòng tùy chọn. | V17 |
| `lich_su_dong_y` | `ma` | Tự tăng cho từng bản ghi thay đổi đồng ý nhận thư. | V17 |
| `chan_thu_quang_cao` | `email_bam` | Worker chép giá trị băm từ `thu_quang_cao.email_bam`. Giá trị được tính khi xếp thư bằng `SHA2(LOWER(email), 256)`. | V17 |
| `thu_quang_cao` | `ma` | Tự tăng cho từng thư được xếp gửi. Cặp UUID chiến dịch và ID người nhận duy nhất. | V17 |
| `dieu_phoi_thu` | `ma` | Migration nạp sẵn dòng `1` làm điểm khóa điều phối gửi thư. | V17 |
| `tac_vu_sao_luu` | `ma` | Java sinh UUID khi tạo tác vụ sao lưu. | V17 |
| `nhat_ky_sao_luu` | `ma` | Tự tăng khi ghi sự kiện sao lưu. `tac_vu` lấy UUID của tác vụ. | V17 |
| `dieu_phoi_sao_luu` | `ma` | Migration nạp sẵn dòng `1` làm điểm khóa điều phối sao lưu. | V17 |
| `lan_gui_quang_cao` | `ma` | Tự tăng cho mỗi lần gửi. `ma_thu` dùng lại ID của thư quảng cáo. | V17 |
| `bai_viet_faq` | `ma_faq` | Tự tăng. V5 nạp FAQ bằng `INSERT` để DB tự cấp ID. | V1, V5 |
| `chi_muc_tu_van_json` | `ma_vector` | Tự tăng khi chèn đoạn mới vào chỉ mục JSON. Ứng dụng dùng khóa duy nhất `ma_doan` để tìm và cập nhật đoạn. | V24 |
| `chi_muc_tu_van` | `ma_vector` | Tự tăng khi chèn đoạn mới vào chỉ mục native. Dùng cùng cách tạo `ma_doan` với bản JSON. V25 bỏ ba cột metadata của bảng native và giữ hai khóa này. Bảng được tạo khi bật native vector và DB đáp ứng phiên bản yêu cầu. | V22, V25 |

Checkout này tạo `ma_doan` bằng mã nguồn nối `:` và vị trí đoạn bắt đầu từ `0`. Ví dụ `faq:7:0` lấy PK `7` của FAQ và `product:kem-duong:0` lấy slug `kem-duong` từ catalog. [Nguồn tri thức](../../src/main/java/com/beautyshop/service/KhoTriThuc_Service.java) · [Tách đoạn](../../src/main/java/com/beautyshop/service/TuVan_Service.java) · [Ghi chỉ mục](../../src/main/java/com/beautyshop/service/ChiMucVector_Repository.java)

Nguồn luồng ghi [Chiến dịch và hộp thư](../../src/main/java/com/beautyshop/repository/ThongBaoKhuyenMai_Repository.java) · [Gửi và chặn thư](../../src/main/java/com/beautyshop/service/GuiThuQuangCao_Worker.java) · [Sao lưu](../../src/main/java/com/beautyshop/backup/QuanLySaoLuu_Service.java) · [Audit](../../src/main/java/com/beautyshop/service/SuKienQuanTri_Service.java)

## Cách tính mã hiển thị, mã voucher và SKU

Tám mã trong bảng dưới dùng mẫu `<tiền tố>ddMMyyyy-<số thứ tự>`, ví dụ `DH02122026-00001`. Trigger `BEFORE INSERT` gọi hàm `dinh_dang_ma_nghiep_vu`, chuyển timestamp UTC sang UTC+7 để lấy ngày và đệm số thứ tự đến ít nhất 5 chữ số. Mỗi loại có một sequence riêng, bắt đầu từ `1`, tăng `1` và tiếp tục qua ngày mới. Rollback có thể để lại khoảng trống. V15–V16 giữ dữ liệu đã có. V20 cấp bù riêng mã `SP…` còn trống từ ngày tạo sản phẩm. [V15](../../src/main/resources/db/migration/V15__ma_nghiep_vu.sql) · [V16](../../src/main/resources/db/migration/V16__ma_khach_hang_va_thanh_toan.sql) · [V20](../../src/main/resources/db/migration/V20__ma_bien_the_tu_dong.sql)

| Tiền tố | Cột đích | Sequence | Mốc tính ngày |
|---|---|---|---|
| `DH` | `don_hang.ma_don_hang_hien_thi` | `thu_tu_dh` | `ngay_tao`. Cấp khi giá trị đầu vào là chuỗi rỗng. |
| `DM` | `danh_muc.ma_hien_thi` | `thu_tu_dm` | Giờ UTC hiện tại trong câu lệnh ghi. |
| `TH` | `thuong_hieu.ma_hien_thi` | `thu_tu_th` | Giờ UTC hiện tại trong câu lệnh ghi. |
| `SP` | `san_pham.ma_hien_thi` | `thu_tu_sp` | `ngay_tao`. |
| `DT` | `yeu_cau_doi_tra.ma_hien_thi` | `thu_tu_dt` | `ngay_yeu_cau`. |
| `HT` | `so_hoan_tien.ma_hien_thi` | `thu_tu_ht` | `ngay_tao`. |
| `KH` | `nguoi_dung.ma_hien_thi` | `thu_tu_kh` | `ngay_tao`. Chỉ cấp cho vai trò `CUSTOMER`. |
| `TT` | `lan_thanh_toan.ma_hien_thi` | `thu_tu_tt` | `ngay_tao`. |

- **Voucher `GG02122026-00001`** dùng cùng hàm định dạng. Repository tăng bộ đếm theo ngày Việt Nam trong giao dịch lưu voucher và bỏ qua mã đã có. Ngày mới dùng dòng đếm riêng, bắt đầu từ `1`. Sửa voucher giữ mã đã phát. [V18](../../src/main/resources/db/migration/V18__ma_phieu_giam_gia_tu_dong.sql) · [Repository voucher](../../src/main/java/com/beautyshop/repository/PhieuGiamGia_Repository.java)
- **SKU `SP02122026-00012-BT001`** ghép mã hiển thị của sản phẩm cha với `-BT` và số thứ tự có ít nhất 3 chữ số. Khi tạo biến thể qua Admin, service khóa dòng sản phẩm, tăng `san_pham.so_thu_tu_bien_the` và bỏ qua SKU đã có. Sửa hoặc ngừng bán giữ SKU cũ. V20 khởi tạo bộ đếm từ hậu tố cao nhất của các SKU cũ khớp mẫu của chính sản phẩm đó. Script nạp demo có thể truyền SKU và mã voucher sẵn có vào SQL. [Service biến thể](../../src/main/java/com/beautyshop/service/BienTheSanPham_Service.java) · [V20](../../src/main/resources/db/migration/V20__ma_bien_the_tu_dong.sql) · [Nạp catalog demo](../../scripts/internal/seed-demo-catalog.ps1)

## Định danh do framework và MongoDB quản lý

| Bảng hoặc collection | Khóa | Cách cấp hoặc dùng |
|---|---|---|
| `flyway_schema_history` | `installed_rank` | Flyway ghi thứ hạng thứ tự áp dụng cho journal của migration chính. |
| `lich_su_vector` | `installed_rank` | Flyway dùng journal và thứ hạng riêng cho location `db/vector` khi native vector hoạt động. |
| `danh_gia` (MongoDB) | `_id` | MongoDB cấp `ObjectId` lúc upsert tạo document. `maChiTietDonHang` dùng ID dòng đơn MariaDB làm khóa duy nhất để mỗi dòng chỉ có một đánh giá. |
| `cuoc_tu_van` | `_id` | MongoDB tự cấp định danh document. Java tạo thêm `maCuoc` bằng `new ObjectId().toHexString()`. Ứng dụng tra theo cặp `maNguoiDung`, `maCuoc`. |
| `luot_tu_van` | `_id` | MongoDB tự cấp định danh document. Java chép cặp chủ sở hữu và cuộc tư vấn, rồi tạo sẵn `seq` từ 1 đến 32 cho từng cuộc. |
| `bien_nhan_xoa` | `_id` | MongoDB tự cấp khi upsert biên nhận. Cặp `maNguoiDung`, `maCuoc` được lấy từ cuộc bị xóa và có index duy nhất trong kho biên nhận. |

Nguồn [Ghi chú lưu trữ của audit](tools/storage-notes.md) · [Ghi review](../../src/main/java/com/beautyshop/repository/MongoDanhGia_Store.java) · [Ghi lịch sử tư vấn](../../src/main/java/com/beautyshop/repository/LichSuTuVan_Store.java)

## Hai bảng bổ sung từ V27 trên `origin/main`

| Bảng | Khóa chính | Cách tạo và mã liên quan |
|---|---|---|
| `kien_thuc_san_pham` | `ma` | MariaDB cấp `BIGINT AUTO_INCREMENT` khi lưu mục tri thức. Cặp ID sản phẩm, tên trường và giá trị `bam` hợp thành khóa duy nhất để phát hiện mục trùng. |
| `dong_bo_tri_thuc` | `slug` | V27 lấy `san_pham.duong_dan` để nạp hàng đợi ban đầu. Trigger cũng dùng slug đó khi thay đổi dữ liệu catalog liên quan và xếp lại slug cũ khi đổi đường dẫn. Worker sinh UUID riêng cho cột `khoa` khi nhận việc. |

Nguồn đối chiếu trong Git là `origin/main:src/main/resources/db/migration/V27__kien_thuc_va_hang_doi.sql` và các lớp `KienThucSanPham_Service`, `DongBoTriThuc_Worker` tại `3cb40d5`.
