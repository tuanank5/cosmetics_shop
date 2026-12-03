# ERD v5 – SQL tiếng Việt không dấu

Đây là sơ đồ ERD cho migration `V1__khoi_tao_co_so_du_lieu.sql`. Không dùng ERD v4 tiếng Anh làm nguồn tham chiếu nữa.

### Bổ sung MASTER-UPGRADE · V34

`bien_nhan_cap_nhat_sku` dùng UUID làm PK, FK Admin, hash payload, số dòng và thời điểm UTC để chống ghi lặp lô UPDATE. `van_chuyen` bổ sung mã vận đơn, đơn vị, bàn giao UTC, ngày dự kiến (DATE), ghi chú giao thất bại và phiên bản. `lich_su_van_chuyen` tham chiếu đơn/Admin, giữ mốc trạng thái và metadata vận chuyển, có index `(ma_don_hang, ma_moc)`. Không backfill lịch sử giả cho đơn cũ. [Hợp đồng vận hành](../deployment/sku-update-and-shipping.md).

```mermaid
erDiagram
  nguoi_dung {
    bigint ma_nguoi_dung PK
    varchar email
    varchar mat_khau_bam
    varchar ho_ten
    varchar so_dien_thoai
    varchar vai_tro
    boolean kich_hoat
    date ngay_tao
  }
  dia_chi_nguoi_dung {
    bigint ma_dia_chi PK
    bigint ma_nguoi_dung
    varchar ten_nguoi_nhan
    varchar so_dien_thoai
    varchar dia_chi_chi_tiet
    boolean la_mac_dinh
  }
  danh_muc {
    bigint ma_danh_muc PK
    varchar ten_danh_muc
    varchar duong_dan
    boolean dang_hoat_dong
  }
  thuong_hieu {
    bigint ma_thuong_hieu PK
    varchar ten_thuong_hieu
    varchar duong_dan
    boolean dang_hoat_dong
  }
  san_pham {
    bigint ma_san_pham PK
    bigint ma_danh_muc
    bigint ma_thuong_hieu
    varchar ten_san_pham
    varchar duong_dan
    text mo_ta
    text thanh_phan
    text huong_dan_su_dung
    varchar loai_da_phu_hop
    boolean dang_hoat_dong
    date ngay_tao
  }
  bien_the_san_pham {
    bigint ma_bien_the PK
    bigint ma_san_pham
    varchar sku
    varchar ten_bien_the
    decimal gia_ban
    int so_luong_trong_kho
    int so_luong_tam_giu
    varchar url_hinh_anh
    varchar ma_lo_minh_hoa
    date han_su_dung_minh_hoa
    boolean dang_hoat_dong
  }
  gio_hang {
    bigint ma_gio_hang PK
    bigint ma_nguoi_dung
    date ngay_cap_nhat
  }
  chi_tiet_gio_hang {
    bigint ma_chi_tiet_gio_hang PK
    bigint ma_gio_hang
    bigint ma_bien_the
    int so_luong
  }
  phieu_giam_gia {
    string slot
    int gioi_han_khach
    bigint ma_phieu_giam_gia PK
    varchar ma_ap_dung
    varchar loai_giam_gia
    decimal gia_tri_giam
    decimal muc_giam_toi_da
    decimal don_toi_thieu
    int gioi_han_su_dung
    int so_luot_da_dung
    int so_luot_tam_giu
    date bat_dau_luc
    date ket_thuc_luc
    boolean dang_hoat_dong
  }
  don_hang {
    decimal phi_chuan
    decimal giam_van_chuyen
    bigint ma_don_hang PK
    varchar ma_don_hang_hien_thi
    bigint ma_nguoi_dung
    bigint ma_phieu_giam_gia
    varchar ten_nguoi_nhan
    varchar sdt_nguoi_nhan
    varchar dia_chi_khi_dat
    decimal tam_tinh
    decimal so_tien_giam
    decimal phi_van_chuyen
    decimal tong_thanh_toan
    varchar trang_thai
    varchar phuong_thuc_thanh_toan
    date ngay_tao
    date ngay_giao_thanh_cong
  }
  chi_tiet_don_hang {
    decimal giam_hang
    bigint ma_chi_tiet_don_hang PK
    bigint ma_don_hang
    bigint ma_bien_the
    varchar sku_khi_dat
    varchar ten_san_pham_khi_dat
    varchar ten_bien_the_khi_dat
    decimal don_gia
    int so_luong
  }
  tam_giu_phieu_giam_gia {
    string slot
    decimal so_tien_giam
    bigint ma_giu_phieu_giam_gia PK
    bigint ma_phieu_giam_gia
    bigint ma_don_hang
    varchar trang_thai
    date ngay_tao
  }
  tam_giu_ton_kho {
    bigint ma_giu_ton_kho PK
    bigint ma_don_hang
    bigint ma_bien_the
    int so_luong
    varchar trang_thai
    date het_han_luc
    date ngay_tao
  }
  lan_thanh_toan {
    bigint ma_lan_thanh_toan PK
    bigint ma_don_hang
    varchar ma_yeu_cau
    varchar ma_giao_dich_cong
    varchar cong_thanh_toan
    decimal so_tien
    varchar trang_thai
    date ngay_tao
    date ngay_thanh_toan
  }
  van_chuyen {
    bigint ma_van_chuyen PK
    bigint ma_don_hang
    varchar trang_thai
    date ngay_gui_hang
    date ngay_giao_thanh_cong
  }
  danh_gia {
    bigint ma_danh_gia PK
    bigint ma_nguoi_dung
    bigint ma_san_pham
    bigint ma_chi_tiet_don_hang
    int so_sao
    text noi_dung
    boolean hien_thi
    date ngay_tao
  }
  san_pham_yeu_thich {
    bigint ma_yeu_thich PK
    bigint ma_nguoi_dung
    bigint ma_san_pham
  }
  yeu_cau_doi_tra {
    bigint ma_yeu_cau_doi_tra PK
    bigint ma_don_hang
    bigint ma_nguoi_dung
    varchar trang_thai
    text ly_do
    date ngay_yeu_cau
  }
  chi_tiet_doi_tra {
    bigint ma_chi_tiet_doi_tra PK
    bigint ma_yeu_cau_doi_tra
    bigint ma_chi_tiet_don_hang
    int so_luong
  }
  bai_viet_faq {
    bigint ma_faq PK
    varchar cau_hoi
    text cau_tra_loi
    varchar url_nguon
    date ngay_cap_nhat
    boolean dang_hoat_dong
  }
  nguoi_dung ||--o{ dia_chi_nguoi_dung : "ma_nguoi_dung"
  danh_muc ||--o{ san_pham : "ma_danh_muc"
  thuong_hieu ||--o{ san_pham : "ma_thuong_hieu"
  san_pham ||--o{ bien_the_san_pham : "ma_san_pham"
  nguoi_dung ||--o{ gio_hang : "ma_nguoi_dung"
  gio_hang ||--o{ chi_tiet_gio_hang : "ma_gio_hang"
  bien_the_san_pham ||--o{ chi_tiet_gio_hang : "ma_bien_the"
  nguoi_dung ||--o{ don_hang : "ma_nguoi_dung"
  phieu_giam_gia ||--o{ don_hang : "ma_phieu_giam_gia"
  don_hang ||--o{ chi_tiet_don_hang : "ma_don_hang"
  bien_the_san_pham ||--o{ chi_tiet_don_hang : "ma_bien_the"
  phieu_giam_gia ||--o{ tam_giu_phieu_giam_gia : "ma_phieu_giam_gia"
  don_hang ||--o{ tam_giu_phieu_giam_gia : "ma_don_hang"
  don_hang ||--o{ tam_giu_ton_kho : "ma_don_hang"
  bien_the_san_pham ||--o{ tam_giu_ton_kho : "ma_bien_the"
  don_hang ||--o{ lan_thanh_toan : "ma_don_hang"
  don_hang ||--o{ van_chuyen : "ma_don_hang"
  nguoi_dung ||--o{ danh_gia : "ma_nguoi_dung"
  san_pham ||--o{ danh_gia : "ma_san_pham"
  chi_tiet_don_hang ||--o{ danh_gia : "ma_chi_tiet_don_hang"
  nguoi_dung ||--o{ san_pham_yeu_thich : "ma_nguoi_dung"
  san_pham ||--o{ san_pham_yeu_thich : "ma_san_pham"
  don_hang ||--o{ yeu_cau_doi_tra : "ma_don_hang"
  nguoi_dung ||--o{ yeu_cau_doi_tra : "ma_nguoi_dung"
  yeu_cau_doi_tra ||--o{ chi_tiet_doi_tra : "ma_yeu_cau_doi_tra"
  chi_tiet_don_hang ||--o{ chi_tiet_doi_tra : "ma_chi_tiet_don_hang"
```

Chi tiết khóa ngoại, UNIQUE, CHECK xem trực tiếp SQL. Bảng và cột xem `docs/data/bang_doi_chieu_ten.csv`.

Các lớp ánh xạ JPA và document đánh giá nằm trong package `com.beautyshop.model` từ ARCH-01. Tên vật lý của bảng, cột và collection giữ theo hợp đồng ở tài liệu này.

P02 bổ sung [V2](../../src/main/resources/db/migration/V2__ghi_nhan_tru_kho_cod.sql) với bảng `ghi_nhan_tru_kho_cod`. Khóa chính ghép `(ma_don_hang, ma_bien_the)` đồng thời tham chiếu `don_hang` và `bien_the_san_pham`. Cột `so_luong` ghi số lượng đã trừ cho lần COD để retry an toàn.

P04 bổ sung [V3](../../src/main/resources/db/migration/V3__ghi_nhan_gop_gio_hang.sql) với bảng `ghi_nhan_gop_gio_hang`. Khóa chính `ma_gop` là mã snapshot giỏ Guest và `ma_nguoi_dung` tham chiếu tài khoản nhận giỏ.

P05 dùng khóa ngoại địa chỉ trong V1. [V4](../../src/main/resources/db/migration/V4__them_phien_ban_xac_thuc.sql) thêm `nguoi_dung.phien_ban_xac_thuc` để khóa tài khoản thu hồi phiên đăng nhập cũ.

AUTH dùng hai khóa duy nhất của `danh_tinh_oauth` để gắn mỗi danh tính với một Customer và mỗi Customer với tối đa một danh tính mỗi nhà cung cấp. Bảng `yeu_cau_dat_lai_mat_khau` lưu hash token, chủ sở hữu, phiên bản xác thực, hạn và thời điểm tiêu thụ. Các phương thức đăng nhập dùng chung `ma_nguoi_dung` cho đơn và giỏ. [Migration V7](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql)

BR21 dùng quan hệ hiện có từ danh mục/thương hiệu qua sản phẩm và SKU tới dòng đơn, đơn hàng, lượt giữ và đổi trả. Kho vẫn theo SKU. Audit metadata mã lô và mô hình FEFO đề xuất nằm trong [checkpoint ADMIN-UX-BIZ-01](../reviews/ADMIN-UX-BIZ-01-tiep-tuc.md).

### REFUND V12–V13

`so_hoan_tien` tham chiếu duy nhất đến một `lan_thanh_toan` qua khóa gồm attempt, cổng và số tiền. Bao phủ nối từ `chi_tiet_don_hang` qua `chi_tiet_doi_tra` đến `dong_nhan_doi_tra`, `kien_doi_tra` và kết quả kiểm định đang được dòng nhận tham chiếu. Chỉ lấy kiện đã xác nhận trong hồ sơ hợp lệ. V13 thêm ngày thực chi và unique cho mã chứng từ, đồng thời bắt buộc ngày thực chi khi COD SUCCEEDED. Quan hệ bằng chứng chỉ đọc nằm ngoài schema ứng dụng. [Quyết định REFUND](../DECISIONS.md#refund--quyết-định-owner-ngày-29112026)

### NOTIFY V14

`chien_dich_thong_bao` giữ draft, đích và nhóm người nhận. `muc_tieu_thong_bao` giữ mã Customer đã chọn. Khi phát, `thong_bao_nguoi_dung` lưu snapshot người nhận theo khóa ghép chiến dịch và tài khoản, cùng ngày đọc nullable. Ngày phát, tổng người nhận và correlation audit được ghi cùng transaction với các bản ghi hộp thư. [Phạm vi fixture](../reviews/NOTIFY-ket-qua.md)

P23 không đổi schema MariaDB. Nội dung đánh giá (sao, bình luận, trạng thái duyệt, phiên bản) lưu ở MongoDB, collection `danh_gia`, khóa duy nhất `maChiTietDonHang` (mã dòng đơn MariaDB). Điều kiện đánh giá BR16 vẫn kiểm trên các bảng MariaDB `chi_tiet_don_hang`, `don_hang` trước khi ghi. Từ DATA-01, bảng MariaDB `danh_gia` chỉ giữ lịch sử và được đưa vào bản sao lưu SQL. Ứng dụng dùng duy nhất MongoDB cho nội dung đánh giá. Từ BUG-REVIEW-01, document mới có dấu vết đơn gồm mã hiển thị và thời điểm tạo đơn SQL. Trường này tùy chọn với document cũ. Cấu trúc document và index xem [báo cáo P23](../reviews/P23-danh-gia-mongodb.md).

V9 bổ sung bốn quan hệ giữa phiếu và sản phẩm, danh mục, thương hiệu, người dùng. Mỗi quan hệ dùng khóa chính ghép hai ID và FK về hai bảng nguồn. Chứng từ lượt có unique (đơn, slot) và (đơn, phiếu). Cột phiếu cũ của đơn tiếp tục trỏ tới mã HÀNG. V9 giữ bộ đếm và tiền đơn cũ, giữ trạng thái HELD/CONSUMED/RELEASED có sẵn, ánh xạ COD từ đơn có mã. Snapshot theo dòng và phí chuẩn chưa được ghi thời điểm cũ có giá trị NULL. [Migration V9](../../src/main/resources/db/migration/V9__phieu_giam_gia_hai_slot.sql)

V10 tạo `thu_trang_thai_tai_khoan`. Hai FK trỏ về Admin và tài khoản đích. Mã thao tác duy nhất là biên nhận đổi trạng thái và liên kết logic với correlation của sự kiện audit. Worker đọc bản chụp người nhận đã xác minh. Các projection Admin chỉ đọc metadata. Lease, lịch và số lần gửi nằm trên cùng event. Tài khoản cũ không phát sinh thư khi nâng cấp. [Migration V10](../../src/main/resources/db/migration/V10__thu_trang_thai_tai_khoan.sql)

## V11 · Kiểm định hàng trả

`yeu_cau_doi_tra.phien_ban_kiem` xác định phiên bản form. NULL đánh dấu hồ sơ cũ. Mỗi `thao_tac_doi_tra` tham chiếu hồ sơ và Admin, lưu UUID duy nhất, thời điểm UTC và dấu kiểm đầu vào cho replay. `kien_doi_tra` liên kết thao tác nhận/xác nhận và có mã kiện vật lý duy nhất. `dong_nhan_doi_tra` nối kiện với dòng trả, unique (kiện, dòng trả). `ket_qua_kiem_doi_tra` giữ lịch sử kết luận của từng dòng nhận; FK ghép trên dòng nhận ràng buộc kết luận đang chọn thuộc đúng dòng. `nhap_kho_doi_tra` dùng dòng nhận làm PK, tham chiếu SKU và thao tác xác nhận. `ket_thuc_doi_tra` giữ mã chứng từ giải quyết nghĩa vụ cùng tham chiếu xử lý thiếu nếu có. [Migration](../../src/main/resources/db/migration/V11__kiem_dinh_hang_tra.sql)

## V17 · Consent, chiến dịch và sao lưu

Một người dùng có tối đa một tuy_chon_thu và nhiều bản ghi lich_su_dong_y. Consent gắn với băm địa chỉ. chan_thu_quang_cao dùng băm địa chỉ làm khóa. chien_dich_thong_bao thêm kênh, loại ưu đãi, thời gian, bộ lọc và FK voucher tùy chọn. Mỗi cặp chiến dịch/người dùng chỉ có một thu_quang_cao. lan_gui_quang_cao ghi lượt để tính quota. dieu_phoi_thu tuần tự hóa việc nhận lượt. Hộp thư trên website tiếp tục dùng thong_bao_nguoi_dung.

tac_vu_sao_luu thuộc Admin, lưu sha256 của archive mã hóa bên ngoài. nhat_ky_sao_luu liên kết tới tác vụ. dieu_phoi_sao_luu tuần tự hóa tạo/claim tác vụ. [Migration V17](../../src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql)

## V18 · Cấp mã voucher theo ngày

`thu_tu_phieu_giam_gia_ngay` dùng ngày Việt Nam làm khóa chính. `yeu_cau_tao_phieu_giam_gia` dùng UUID biểu mẫu làm khóa chính và giữ ID đã cấp kể cả sau khi voucher được xóa. Quan hệ với voucher là liên kết logic để giữ dấu vết gửi lại. Mã áp dụng dùng unique `uq_phieu_giam_gia_01` của V1. [Migration V18](../../src/main/resources/db/migration/V18__ma_phieu_giam_gia_tu_dong.sql)

## V19 · Ảnh đại diện sản phẩm

`san_pham.url_anh_dai_dien` cho phép NULL và có index để kiểm tra tham chiếu khi phục vụ hoặc dọn ảnh. Sản phẩm cha và biến thể dùng chung kho file upload. Mỗi bảng lưu URL của ảnh được chọn. [Migration V19](../../src/main/resources/db/migration/V19__anh_dai_dien_san_pham.sql)

## V20 · Mã biến thể theo sản phẩm

`san_pham.so_thu_tu_bien_the` giữ số thứ tự đã cấp. Giao dịch tạo khóa hàng sản phẩm cha trước khi lấy mã và lưu biến thể. `bien_the_san_pham.sku` tiếp tục dùng unique `uq_bien_the_san_pham_01`. V20 cấp mã sản phẩm thiếu bằng hàm và sequence V15. [Migration V20](../../src/main/resources/db/migration/V20__ma_bien_the_tu_dong.sql)
