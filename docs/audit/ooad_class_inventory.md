# Kiểm kê lớp lưu trữ BeautyShop cho đặc tả OOAD

## Mốc và phạm vi

Đối chiếu trên nhánh `main`, HEAD đầu đợt `626c413` và mốc mã ứng dụng `444e429`. Có 24 migration chính (V1–V21, V23, V24, V26), tạo 59 bảng với 376 cột. Location native vector riêng chứa V22 và V25, thêm 1 bảng với 10 cột khi cấu hình tương ứng được bật. Ref `origin/main` ở `e4c7d3d` lúc kiểm tra cuối, có V27 với `kien_thuc_san_pham` và `dong_bo_tri_thuc`. Nội dung V27 giống mốc `3cb40d5` trong tài liệu cấp ID. Hai bảng đó nằm ngoài CSV, danh sách chính thức và bảng OOAD dưới đây. Phiên bản ở đây là DDL trong Git. Chưa đọc lịch sử Flyway hoặc catalog từ database đang chạy. [Kiểm kê cột đã đồng bộ](database_column_inventory.csv) · [Kiểm toán MariaDB](01_DATABASE_AUDIT.md) · [Phạm vi V27 và quy luật cấp ID](08_DATABASE_ID_GENERATION.md)

Khảo sát 11 lớp dưới `com.beautyshop.model` gồm 9 Entity JPA, 1 mapped superclass phạm vi catalog và 1 MongoDB Document. Kiểu dữ liệu, quyền truy cập, annotation và chữ ký lấy từ khai báo Java. Ràng buộc SQL lấy từ chuỗi migration đã áp dụng theo thứ tự trong từng location. Các record đọc JDBC, DTO nhận form, enum, store lưu BSON và mô hình giỏ trong HTTP session được xét làm bằng chứng triển khai. Chúng không có một bảng đặc tả Entity riêng. [11 bảng mẫu OOAD](ooad_class_specification.md) · [Thư mục model](../../src/main/java/com/beautyshop/model)

**Cách đọc.** `DEFAULT` trong cột SQL là mặc định của DB. Java có giá trị khởi tạo riêng hoặc dùng mặc định Java (`null`, `false`, `0`). Dòng phương thức chỉ ghi ngoại lệ có trong thân hàm hoặc có thể truy ra trực tiếp từ lời gọi được nêu. Các dấu mốc `#L` dẫn đến dòng source. Với MongoDB, bảng dùng kiểu BSON và index của store. Quan hệ lấy ID SQL trong document là snapshot ứng dụng. Phạm vi quan sát gồm các khai báo và đường ghi đã đọc, chưa đối chiếu validator hoặc cấu trúc vật lý của cơ sở dữ liệu triển khai.

## Đồng bộ với các audit trước

| Nguồn hoặc thay đổi | Kết quả tại checkout |
|---|---|
| Baseline của `00_EXECUTIVE_SUMMARY.md`, `06_DEAD_AND_LEGACY_CLEANUP_PLAN.md`, `07_CLEANUP_VERIFICATION_RESULT.md` | Các bảng đếm, phân loại và kết quả thử được đọc tại commit ghi trong chính báo cáo. `01_DATABASE_AUDIT.md` và CSV đã chuyển sang ảnh schema V26/V25. |
| V24 | Thêm đủ 13 cột của `chi_muc_tu_van_json`, gồm `vector_nguon JSON`, UNIQUE `ma_doan` và index cặp `mo_hinh`, `so_chieu`. Ba cột metadata `loai_nguon`, `ma_nguon`, `thu_tu` còn được ghi ở đường JSON. |
| V25 native | Bỏ `chi_muc_tu_van.loai_nguon`, `ma_nguon`, `thu_tu` khỏi danh sách hiện hành. Giữ PK `ma_vector`, UNIQUE `ma_doan` và kiểu `VECTOR(1536)`. |
| V26 | Xác nhận hai dòng OAuth đã được xóa trong bản CSV làm việc ban đầu. Bổ sung 4 cột của `luu_tru_oauth_v6` và đối chiếu CHECK/UNIQUE V6 đã bị gỡ. Bảng lưu trữ có PK `ma_nguoi_dung` chép từ tài khoản. DDL không khai báo FK cho snapshot này. Liên kết đang dùng là `danh_tinh_oauth` V7. |
| ORM hiện tại | Phân biệt `sku` chỉ ghi khi INSERT qua ORM với `ma_hien_thi` và `SanPham.ngayTao` chỉ đọc qua ORM. Một số cột vật lý chỉ đi qua SQL như `nguoi_dung.ngay_tao`, `nhat_ky_quan_tri.truoc`, `sau`. |
| V27 chỉ trên `origin/main` | Phụ lục trong tài liệu quy luật ID ghi nguồn gốc hai bảng, đồng bộ tri thức và dữ liệu đã duyệt. Thống kê hiện hành dừng tại V26. |

Nguồn [V24 JSON](../../src/main/resources/db/migration/V24__chi_muc_tu_van_json.sql) · [V25 native](../../src/main/resources/db/vector/V25__bo_metadata_lap_chi_muc_vector.sql) · [V26 OAuth](../../src/main/resources/db/migration/V26__luu_tru_va_bo_oauth_legacy.sql) · [Repository chọn và ghi chỉ mục](../../src/main/java/com/beautyshop/service/ChiMucVector_Repository.java#L28) · [Cấp mã V15–V20](08_DATABASE_ID_GENERATION.md#cách-tính-mã-hiển-thị-mã-voucher-và-sku)

## Kiểm kê theo lớp

### NguoiDung

Tài khoản xác thực, hồ sơ liên hệ và phiên bản thu hồi phiên. Java kế thừa `Object`, không khai báo interface. Bảng `nguoi_dung`. `@Entity`, `@Table(name = "nguoi_dung")`. [Source NguoiDung:8](../../src/main/java/com/beautyshop/model/NguoiDung.java#L8)

Cột `nguoi_dung.ngay_tao` không có thuộc tính Entity. V16 dùng default `UTC_TIMESTAMP(6)` cho cột này khi SQL không truyền giá trị. Hai cột OAuth V6 và các ràng buộc của chúng đã bị gỡ.

| Java và phạm vi | Cột và kiểu lưu trữ | Ràng buộc và ánh xạ | Vai trò và đường sửa | Bằng chứng |
|---|---|---|---|---|
| `private Long maNguoiDung` | `ma_nguoi_dung BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY` | `@Id`<br>`@GeneratedValue(strategy = GenerationType.IDENTITY)`<br>`@Column(name = "ma_nguoi_dung")` | Khóa kỹ thuật tài khoản. MariaDB tự tăng, JPA IDENTITY. `getMaNguoiDung()`. Không có setter. | [Java:12](../../src/main/java/com/beautyshop/model/NguoiDung.java#L12) · [V1:6](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L6) |
| `private String maHienThi` | `ma_hien_thi VARCHAR(40) NULL UNIQUE` | `@Column(name = "ma_hien_thi", length = 40, insertable = false, updatable = false)`<br>[DB] UNIQUE khi có giá trị, Admin nhận NULL.<br>[Trigger] `KH` + `ddMMyyyy` + `-` + hậu tố ≥5 chữ số, sequence riêng tăng 1 xuyên ngày. | Mã tra cứu Customer. Chỉ đọc qua JPA (`insertable=false, updatable=false`), lớp không có getter công khai cho trường này. V16 chỉ cấp lúc INSERT Customer, `thu_tu_kh` + `ngay_tao` UTC đổi sang UTC+7, giữ mã ở UPDATE, ví dụ `KH02122026-00001`. Không có getter trực tiếp. Không có setter. | [Java:15](../../src/main/java/com/beautyshop/model/NguoiDung.java#L15) · [V16:5](../../src/main/resources/db/migration/V16__ma_khach_hang_va_thanh_toan.sql#L5) |
| `private String email` | `email VARCHAR(190) NOT NULL` | `@Column(name = "email", nullable = false, length = 190)`<br>[DB] UNIQUE.<br>[Form đăng ký] Không blank, đúng định dạng email, ≤190 ký tự. | Email đăng nhập. Luồng đăng ký chuẩn hóa strip và lowercase trước lưu. `getEmail()`. Không có setter. | [Java:18](../../src/main/java/com/beautyshop/model/NguoiDung.java#L18) · [V1:7](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L7) |
| `private String matKhauBam` | `mat_khau_bam VARCHAR(255) NULL` | `@Column(name = "mat_khau_bam", length = 255)` | Hash BCrypt của mật khẩu, V7 cho phép NULL cho tài khoản dùng OAuth. Đổi qua `doiMatKhau`. `getMatKhauBam()`. Không có setter. | [Java:21](../../src/main/java/com/beautyshop/model/NguoiDung.java#L21) · [V1:8](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L8) · [V7:2](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L2) |
| `private String hoTen` | `ho_ten VARCHAR(160) NOT NULL` | `@Column(name = "ho_ten", nullable = false, length = 160)`<br>[Form] Không blank và ≤160 ký tự trong đăng ký/hồ sơ. | Tên hồ sơ và tên người dùng, sửa qua `capNhatHoSo`. `getHoTen()`. Không có setter. | [Java:24](../../src/main/java/com/beautyshop/model/NguoiDung.java#L24) · [V1:9](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L9) |
| `private String soDienThoai` | `so_dien_thoai VARCHAR(30) NULL` | `@Column(name = "so_dien_thoai", length = 30)`<br>[Form hồ sơ] Null/rỗng hoặc 7–15 chữ số, có thể có dấu + ở đầu. | Điện thoại liên hệ hồ sơ, sửa qua `capNhatHoSo`. `getSoDienThoai()`. Không có setter. | [Java:27](../../src/main/java/com/beautyshop/model/NguoiDung.java#L27) · [V1:10](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L10) |
| `private VaiTro vaiTro` | `vai_tro VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER'` | `@Column(name = "vai_tro", nullable = false, length = 20)`<br>`@Enumerated(EnumType.STRING)`<br>[Java enum] `CUSTOMER`, `ADMIN`. | Java `@Enumerated(STRING)`. DB dùng VARCHAR, constructor công khai chọn `CUSTOMER`. `getVaiTro()`. Không có setter. | [Java:31](../../src/main/java/com/beautyshop/model/NguoiDung.java#L31) · [V1:11](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L11) |
| `private boolean kichHoat` | `kich_hoat BOOLEAN NOT NULL DEFAULT TRUE` | `@Column(name = "kich_hoat", nullable = false)` | Cho phép sử dụng tài khoản. Constructor công khai đặt true. Sửa qua `datKichHoat`, khi hạ trạng thái, tăng phiên bản phiên. `isKichHoat()`. Không có setter. | [Java:34](../../src/main/java/com/beautyshop/model/NguoiDung.java#L34) · [V1:12](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L12) |
| `private long phienBanXacThuc` | `phien_ban_xac_thuc BIGINT NOT NULL DEFAULT 0` | `@Column(name = "phien_ban_xac_thuc", nullable = false)` | Bộ đếm phiên, Java khởi tạo 0. Tăng khi thu hồi, đổi mật khẩu hoặc active → inactive. `getPhienBanXacThuc()`. Không có setter. | [Java:37](../../src/main/java/com/beautyshop/model/NguoiDung.java#L37) · [V4:2](../../src/main/resources/db/migration/V4__them_phien_ban_xac_thuc.sql#L2) |
| `private LocalDateTime ngayXacMinhEmail` | `ngay_xac_minh_email DATETIME(6) NULL` | `@Column(name = "ngay_xac_minh_email")` | Thời điểm xác minh. `xacNhanEmail` chỉ gán khi trường đang null. Trường lưu `DATETIME(6)` theo UTC qua đường gọi. `getNgayXacMinhEmail()`. Không có setter. | [Java:40](../../src/main/java/com/beautyshop/model/NguoiDung.java#L40) · [V7:3](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L3) |

**Getter và setter**

Lớp không có setter kiểu JavaBean. Các đường ghi cụ thể được ghi trong bảng thuộc tính và phần phương thức nghiệp vụ.

| Phương thức | Kiểu trả về | Phạm vi | Kiểm tra, chuẩn hóa và hành vi | Bằng chứng |
|---|---|---|---|---|
| `getMaNguoiDung()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:52](../../src/main/java/com/beautyshop/model/NguoiDung.java#L52) |
| `getEmail()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:53](../../src/main/java/com/beautyshop/model/NguoiDung.java#L53) |
| `getMatKhauBam()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:54](../../src/main/java/com/beautyshop/model/NguoiDung.java#L54) |
| `getHoTen()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:55](../../src/main/java/com/beautyshop/model/NguoiDung.java#L55) |
| `getSoDienThoai()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:56](../../src/main/java/com/beautyshop/model/NguoiDung.java#L56) |
| `getVaiTro()` | `VaiTro` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:57](../../src/main/java/com/beautyshop/model/NguoiDung.java#L57) |
| `isKichHoat()` | `boolean` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:58](../../src/main/java/com/beautyshop/model/NguoiDung.java#L58) |
| `getPhienBanXacThuc()` | `long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:59](../../src/main/java/com/beautyshop/model/NguoiDung.java#L59) |
| `getNgayXacMinhEmail()` | `LocalDateTime` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:60](../../src/main/java/com/beautyshop/model/NguoiDung.java#L60) |

**Constructor**

- `protected NguoiDung()` — Mặc định khai báo, protected, thân rỗng phục vụ JPA. [Java:42](../../src/main/java/com/beautyshop/model/NguoiDung.java#L42)
- `public NguoiDung(String email, String matKhauBam, String hoTen)` — Một phần, public, gán `email`, `matKhauBam`, `hoTen` trực tiếp, đặt `CUSTOMER` và active `true`. [Java:44](../../src/main/java/com/beautyshop/model/NguoiDung.java#L44)

**toString()**. Kế thừa `Object.toString()`. Lớp không override hoặc sinh qua Lombok, không có logic riêng để ghép giá trị field.

**Phương thức nghiệp vụ khác**

| Phạm vi và chữ ký | Mục đích và điều kiện | Bằng chứng |
|---|---|---|
| `public void xacNhanEmail(LocalDateTime thoiDiem)` | Nếu mốc hiện tại null thì gán `thoiDiem`. Không điều kiện kiểm tham số, truyền null khi chưa xác minh giữ trường ở null. | [Java:62](../../src/main/java/com/beautyshop/model/NguoiDung.java#L62) |
| `public void doiMatKhau(String matKhauBam)` | Gán hash nhận vào rồi gọi `thuHoiPhien()`, không kiểm định dạng hash tại phương thức. | [Java:68](../../src/main/java/com/beautyshop/model/NguoiDung.java#L68) |
| `public void thuHoiPhien()` | Tăng `phienBanXacThuc` bằng `++`. | [Java:73](../../src/main/java/com/beautyshop/model/NguoiDung.java#L73) |
| `public void capNhatHoSo(String hoTen, String soDienThoai)` | Gán tên và điện thoại trực tiếp, không trim, không kiểm null/blank và không ném ngoại lệ có chủ đích. | [Java:77](../../src/main/java/com/beautyshop/model/NguoiDung.java#L77) |
| `public void datKichHoat(boolean kichHoat)` | Khi chuyển true → false thì tăng `phienBanXacThuc`, sau đó gán cờ. | [Java:82](../../src/main/java/com/beautyshop/model/NguoiDung.java#L82) |

### DiaChiNguoiDung

Địa chỉ giao hàng thuộc tài khoản. Java kế thừa `Object`, không khai báo interface. Bảng `dia_chi_nguoi_dung`. `@Entity`, `@Table(name = "dia_chi_nguoi_dung")`. [Source DiaChiNguoiDung:7](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L7)

| Java và phạm vi | Cột và kiểu lưu trữ | Ràng buộc và ánh xạ | Vai trò và đường sửa | Bằng chứng |
|---|---|---|---|---|
| `private Long maDiaChi` | `ma_dia_chi BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY` | `@Id`<br>`@GeneratedValue(strategy = GenerationType.IDENTITY)`<br>`@Column(name = "ma_dia_chi")` | ID kỹ thuật MariaDB tự tăng, JPA IDENTITY. `getMaDiaChi()`. Không có setter. | [Java:11](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L11) · [V1:18](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L18) |
| `private NguoiDung nguoiDung` | `ma_nguoi_dung BIGINT NOT NULL` | `@ManyToOne(fetch = FetchType.LAZY, optional = false)`<br>`@JoinColumn(name = "ma_nguoi_dung", nullable = false)`<br>[DB] FK `nguoi_dung.ma_nguoi_dung`. | Chủ địa chỉ, `@ManyToOne(fetch=LAZY, optional=false)`, gán trong constructor. Không có getter trực tiếp. Không có setter. | [Java:15](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L15) · [V1:19](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L19) |
| `private String tenNguoiNhan` | `ten_nguoi_nhan VARCHAR(160) NOT NULL` | `@Column(name = "ten_nguoi_nhan", nullable = false, length = 160)`<br>[Form] Không blank và ≤160 ký tự. | Tên giao nhận, cập nhật qua `capNhat`. `getTenNguoiNhan()`. Không có setter. | [Java:18](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L18) · [V1:20](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L20) |
| `private String soDienThoai` | `so_dien_thoai VARCHAR(30) NOT NULL` | `@Column(name = "so_dien_thoai", nullable = false, length = 30)`<br>[Form] Không blank, 7–15 chữ số và dấu + tùy chọn. | Điện thoại giao nhận, cập nhật qua `capNhat`. `getSoDienThoai()`. Không có setter. | [Java:21](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L21) · [V1:21](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L21) |
| `private String diaChiChiTiet` | `dia_chi_chi_tiet VARCHAR(600) NOT NULL` | `@Column(name = "dia_chi_chi_tiet", nullable = false, length = 600)`<br>[Form] Không blank và ≤600 ký tự. | Địa chỉ đầy đủ, cập nhật qua `capNhat`. `getDiaChiChiTiet()`. Không có setter. | [Java:24](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L24) · [V1:22](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L22) |
| `private boolean laMacDinh` | `la_mac_dinh BOOLEAN NOT NULL DEFAULT FALSE` | `@Column(name = "la_mac_dinh", nullable = false)` | Cờ địa chỉ mặc định của một tài khoản. Service điều phối chọn mặc định dưới khóa tài khoản. `isLaMacDinh()`. Không có setter. | [Java:27](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L27) · [V1:23](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L23) |

**Getter và setter**

Lớp không có setter kiểu JavaBean. Các đường ghi cụ thể được ghi trong bảng thuộc tính và phần phương thức nghiệp vụ.

| Phương thức | Kiểu trả về | Phạm vi | Kiểm tra, chuẩn hóa và hành vi | Bằng chứng |
|---|---|---|---|---|
| `getMaDiaChi()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:40](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L40) |
| `getTenNguoiNhan()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:41](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L41) |
| `getSoDienThoai()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:42](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L42) |
| `getDiaChiChiTiet()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:43](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L43) |
| `isLaMacDinh()` | `boolean` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:44](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L44) |

**Constructor**

- `protected DiaChiNguoiDung()` — Mặc định khai báo, protected, thân rỗng phục vụ JPA. [Java:29](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L29)
- `public DiaChiNguoiDung(NguoiDung nguoiDung)` — Một phần, public, chỉ gán chủ địa chỉ, không validate. [Java:31](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L31)

**toString()**. Kế thừa `Object.toString()`. Lớp không override hoặc sinh qua Lombok, không có logic riêng để ghép giá trị field.

**Phương thức nghiệp vụ khác**

| Phạm vi và chữ ký | Mục đích và điều kiện | Bằng chứng |
|---|---|---|
| `public void capNhat(String ten, String sdt, String diaChi)` | Gán tên, số điện thoại và địa chỉ nguyên giá trị từ tham số. Không validate hoặc chuẩn hóa bên trong. | [Java:33](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L33) |
| `public void datMacDinh(boolean macDinh)` | Gán cờ `laMacDinh`, Service điều phối tính duy nhất của địa chỉ mặc định. | [Java:39](../../src/main/java/com/beautyshop/model/DiaChiNguoiDung.java#L39) |

### DanhTinhOAuth

Liên kết tài khoản BeautyShop với định danh đã xác minh của provider. Java kế thừa `Object`, không khai báo interface. Bảng `danh_tinh_oauth`. `@Entity`, `@Table(name = "danh_tinh_oauth")`. [Source DanhTinhOAuth:8](../../src/main/java/com/beautyshop/model/DanhTinhOAuth.java#L8)

| Java và phạm vi | Cột và kiểu lưu trữ | Ràng buộc và ánh xạ | Vai trò và đường sửa | Bằng chứng |
|---|---|---|---|---|
| `private Long maDanhTinh` | `ma_danh_tinh BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY` | `@Id @GeneratedValue(strategy = GenerationType.IDENTITY)`<br>`@Column(name = "ma_danh_tinh")` | ID kỹ thuật của liên kết, JPA IDENTITY. Không có getter trực tiếp. Không có setter. | [Java:11](../../src/main/java/com/beautyshop/model/DanhTinhOAuth.java#L11) · [V7:6](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L6) |
| `private NguoiDung nguoiDung` | `ma_nguoi_dung BIGINT NOT NULL` | `@ManyToOne(fetch = FetchType.LAZY, optional = false)`<br>`@JoinColumn(name = "ma_nguoi_dung", nullable = false)`<br>[DB] FK `nguoi_dung.ma_nguoi_dung`, UNIQUE ghép (`ma_nguoi_dung`, `nha_cung_cap`). | Tài khoản liên kết, `@ManyToOne(fetch=LAZY, optional=false)`. `getNguoiDung()`. Không có setter. | [Java:15](../../src/main/java/com/beautyshop/model/DanhTinhOAuth.java#L15) · [V7:7](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L7) |
| `private String nhaCungCap` | `nha_cung_cap VARCHAR(20) CHARACTER SET ascii COLLATE ascii_bin NOT NULL` | `@Column(name = "nha_cung_cap", nullable = false)`<br>[DB] CHECK `google` hoặc `github`.<br>[DB] UNIQUE ghép (`nha_cung_cap`, `ma_dinh_danh_nha_cung_cap`) và (`ma_nguoi_dung`, `nha_cung_cap`). | Provider OAuth. SQL dùng ASCII, collation `ascii_bin`. `getNhaCungCap()`. Không có setter. | [Java:18](../../src/main/java/com/beautyshop/model/DanhTinhOAuth.java#L18) · [V7:8](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L8) |
| `private String maDinhDanhNhaCungCap` | `ma_dinh_danh_nha_cung_cap VARCHAR(255) CHARACTER SET ascii COLLATE ascii_bin NOT NULL` | `@Column(name = "ma_dinh_danh_nha_cung_cap", nullable = false)`<br>[DB] UNIQUE cùng provider.<br>[Security] Subject chung khớp `[A-Za-z0-9_.:-]{1,255}`, GitHub kiểm ID số trước. | Subject do provider cung cấp. SQL dùng ASCII, `ascii_bin`. Không có getter trực tiếp. Không có setter. | [Java:21](../../src/main/java/com/beautyshop/model/DanhTinhOAuth.java#L21) · [V7:9](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L9) |
| `private LocalDateTime ngayLienKet` | `ngay_lien_ket DATETIME(6) NULL` | `@Column(name = "ngay_lien_ket")` | Mốc liên kết từ constructor, có thể null ở dữ liệu backfill V7. Không có getter trực tiếp. Không có setter. | [Java:24](../../src/main/java/com/beautyshop/model/DanhTinhOAuth.java#L24) · [V7:10](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L10) |

**Getter và setter**

Lớp không có setter kiểu JavaBean. Các đường ghi cụ thể được ghi trong bảng thuộc tính và phần phương thức nghiệp vụ.

| Phương thức | Kiểu trả về | Phạm vi | Kiểm tra, chuẩn hóa và hành vi | Bằng chứng |
|---|---|---|---|---|
| `getNguoiDung()` | `NguoiDung` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:35](../../src/main/java/com/beautyshop/model/DanhTinhOAuth.java#L35) |
| `getNhaCungCap()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:36](../../src/main/java/com/beautyshop/model/DanhTinhOAuth.java#L36) |

**Constructor**

- `protected DanhTinhOAuth()` — Mặc định khai báo, protected, thân rỗng phục vụ JPA. [Java:26](../../src/main/java/com/beautyshop/model/DanhTinhOAuth.java#L26)
- `public DanhTinhOAuth(NguoiDung nguoiDung, String nhaCungCap, String subject, LocalDateTime thoiDiem)` — Một phần, public, gán owner, provider, subject, thời điểm, không validate. [Java:28](../../src/main/java/com/beautyshop/model/DanhTinhOAuth.java#L28)

**toString()**. Kế thừa `Object.toString()`. Lớp không override hoặc sinh qua Lombok, không có logic riêng để ghép giá trị field.

**Phương thức nghiệp vụ khác**

Lớp không khai báo phương thức nghiệp vụ khác.

### YeuCauDatLaiMatKhau

Lưu hash token, thời hạn và trạng thái sử dụng link đổi mật khẩu. Java kế thừa `Object`, không khai báo interface. Bảng `yeu_cau_dat_lai_mat_khau`. `@Entity`, `@Table(name = "yeu_cau_dat_lai_mat_khau")`. [Source YeuCauDatLaiMatKhau:8](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L8)

| Java và phạm vi | Cột và kiểu lưu trữ | Ràng buộc và ánh xạ | Vai trò và đường sửa | Bằng chứng |
|---|---|---|---|---|
| `private Long maYeuCau` | `ma_yeu_cau BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY` | `@Id @GeneratedValue(strategy = GenerationType.IDENTITY)`<br>`@Column(name = "ma_yeu_cau")` | Khóa kỹ thuật tự tăng, JPA IDENTITY. Field `Long`, getter trả `long`. `getMaYeuCau()`. Không có setter. | [Java:11](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L11) · [V7:22](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L22) |
| `private NguoiDung nguoiDung` | `ma_nguoi_dung BIGINT NOT NULL` | `@ManyToOne(fetch = FetchType.LAZY, optional = false)`<br>`@JoinColumn(name = "ma_nguoi_dung")`<br>[DB] FK `nguoi_dung.ma_nguoi_dung`. | Chủ của yêu cầu, `@ManyToOne(fetch=LAZY, optional=false)`. Không có getter trực tiếp. Không có setter. | [Java:14](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L14) · [V7:23](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L23) |
| `private byte[] tokenBam` | `token_bam BINARY(32) NOT NULL UNIQUE` | `@Column(name = "token_bam", columnDefinition = "BINARY(32)")`<br>[DB] UNIQUE, `BINARY(32)`. | SHA-256 dạng 32 byte do service cung cấp. Lưu hash, không có getter/setter. Không có getter trực tiếp. Không có setter. | [Java:16](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L16) · [V7:24](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L24) |
| `private LocalDateTime ngayTao` | `ngay_tao DATETIME(6) NOT NULL` | `@Column(name = "ngay_tao")` | Mốc UTC tạo yêu cầu truyền vào constructor. Không có getter trực tiếp. Không có setter. | [Java:18](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L18) · [V7:25](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L25) |
| `private LocalDateTime hetHanLuc` | `het_han_luc DATETIME(6) NOT NULL` | `@Column(name = "het_han_luc")`<br>[Entity] Khi dùng link, `now` phải trước mốc này. | Phát sinh trong constructor từ `now.plusMinutes(15)`. Repository có thể vô hiệu hóa link bằng cập nhật mốc. Không có getter trực tiếp. Không có setter. | [Java:20](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L20) · [V7:26](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L26) |
| `private LocalDateTime daSuDungLuc` | `da_su_dung_luc DATETIME(6) NULL` | `@Column(name = "da_su_dung_luc")` | Mốc tiêu thụ, null nếu chưa dùng. Gán qua `tieuThu`. Không có getter trực tiếp. Không có setter. | [Java:22](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L22) · [V7:27](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L27) |
| `private String nguonYeuCau` | `nguon_yeu_cau VARCHAR(20) NOT NULL` | `@Column(name = "nguon_yeu_cau")`<br>[Service ghi] `SELF` hoặc `ADMIN`, DDL lưu VARCHAR. | Nguồn của luồng tạo yêu cầu. Không có getter trực tiếp. Không có setter. | [Java:24](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L24) · [V7:28](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L28) |
| `private long phienBanXacThuc` | `phien_ban_xac_thuc BIGINT NOT NULL` | `@Column(name = "phien_ban_xac_thuc")`<br>[Entity] Phiên bản hiện tại phải khớp khi dùng link. | Snapshot phiên bản tại thời điểm tạo, lấy từ `user.getPhienBanXacThuc()`. Không có getter trực tiếp. Không có setter. | [Java:26](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L26) · [V7:29](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L29) |
| `private String correlationId` | `correlation_id CHAR(36) NOT NULL` | `@Column(name = "correlation_id", columnDefinition = "CHAR(36)")` | UUID dạng chuỗi do service cấp và truyền vào. Dùng nối nhật ký luồng. `getCorrelationId()`. Không có setter. | [Java:28](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L28) · [V7:30](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L30) |

**Getter và setter**

Lớp không có setter kiểu JavaBean. Các đường ghi cụ thể được ghi trong bảng thuộc tính và phần phương thức nghiệp vụ.

| Phương thức | Kiểu trả về | Phạm vi | Kiểm tra, chuẩn hóa và hành vi | Bằng chứng |
|---|---|---|---|---|
| `getMaYeuCau()` | `long` | `public` | Unbox `Long` thành `long`, gọi khi ID chưa được gán/null có thể phát sinh `NullPointerException`, không có thông báo tùy chỉnh. | [Java:42](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L42) |
| `getCorrelationId()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:43](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L43) |

**Constructor**

- `protected YeuCauDatLaiMatKhau()` — Mặc định khai báo, protected, thân rỗng phục vụ JPA. [Java:30](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L30)
- `public YeuCauDatLaiMatKhau(NguoiDung user, byte[] hash, LocalDateTime now, String source, String correlation)` — Một phần, public, lưu user, hash, now, source và correlation, tính hạn +15 phút, chụp phiên bản user. `now`/`user` null có thể gây `NullPointerException` do dereference. `plusMinutes` có thể phát sinh lỗi nếu mốc vượt miền của Java, không có thông báo riêng của lớp. [Java:32](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L32)

**toString()**. Kế thừa `Object.toString()`. Lớp không override hoặc sinh qua Lombok, không có logic riêng để ghép giá trị field.

**Phương thức nghiệp vụ khác**

| Phạm vi và chữ ký | Mục đích và điều kiện | Bằng chứng |
|---|---|---|
| `public boolean hopLe(LocalDateTime now, long version)` | Trả `true` khi `daSuDungLuc == null`, `now.isBefore(hetHanLuc)` và version khớp. Trả `false` nếu điều kiện không đạt, `now` hoặc `hetHanLuc` null khi được đánh giá có thể phát sinh NPE, không có thông báo do lớp định nghĩa. | [Java:44](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L44) |
| `public void tieuThu(LocalDateTime now)` | Gán mốc tiêu thụ từ `now`, bước bảo đảm link dùng một lần nằm ở service/truy vấn trong transaction. | [Java:47](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L47) |

### NhatKyQuanTri

Lưu sự kiện kiểm toán quản trị và xác thực. Có thêm đường ghi trực tiếp qua JDBC. Java kế thừa `Object`, không khai báo interface. Bảng `nhat_ky_quan_tri`. `@Entity`, `@Table(name = "nhat_ky_quan_tri")`. [Source NhatKyQuanTri:9](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L9)

V8 thêm `truoc`, `sau` (`VARCHAR(80) NULL`) và chỉ mục thời gian. Hai cột snapshot được writer JDBC lưu trực tiếp, không có field trong Entity. [V8](../../src/main/resources/db/migration/V8__nhat_ky_nghiep_vu.sql#L1) · [Ghi audit](../../src/main/java/com/beautyshop/service/SuKienQuanTri_Service.java#L65)

| Java và phạm vi | Cột và kiểu lưu trữ | Ràng buộc và ánh xạ | Vai trò và đường sửa | Bằng chứng |
|---|---|---|---|---|
| `private Long maNhatKy` | `ma_nhat_ky BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY` | `@Id @GeneratedValue(strategy = GenerationType.IDENTITY)`<br>`@Column(name = "ma_nhat_ky")` | PK kỹ thuật tự tăng, JPA IDENTITY. Không có getter trực tiếp. Không có setter. | [Java:12](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L12) · [V7:37](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L37) |
| `private Long maNguoiThucHien` | `ma_nguoi_thuc_hien BIGINT NULL` | `@Column(name = "ma_nguoi_thuc_hien")` | ID tài khoản tác nhân khi có. SQL cho phép NULL và không khai báo FK. Không có getter trực tiếp. Không có setter. | [Java:14](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L14) · [V7:38](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L38) |
| `private String vaiTroNguoiThucHien` | `vai_tro_nguoi_thuc_hien VARCHAR(20) NOT NULL` | `@Column(name = "vai_tro_nguoi_thuc_hien")` | Nhãn vai trò tác nhân. Ví dụ luồng auth ghi `CUSTOMER`, `ADMIN`, `ANONYMOUS`, `SYSTEM`, SQL VARCHAR. Không có getter trực tiếp. Không có setter. | [Java:16](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L16) · [V7:39](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L39) |
| `private String hanhDong` | `hanh_dong VARCHAR(60) NOT NULL` | `@Column(name = "hanh_dong")`<br>[DB] UNIQUE ghép (`correlation_id`, `hanh_dong`). | Tên sự kiện. Service quản trị lấy `HanhDong.name()`, writer xác thực/hoàn tiền còn dùng các literal theo luồng. Không có getter trực tiếp. Không có setter. | [Java:18](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L18) · [V7:40](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L40) |
| `private String loaiDoiTuong` | `loai_doi_tuong VARCHAR(30) NOT NULL` | `@Column(name = "loai_doi_tuong")` | Loại đối tượng được audit, ví dụ `ACCOUNT` hoặc `ORDER` trong writer. Không có getter trực tiếp. Không có setter. | [Java:20](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L20) · [V7:41](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L41) |
| `private long maDoiTuong` | `ma_doi_tuong BIGINT NOT NULL` | `@Column(name = "ma_doi_tuong")` | ID số của đối tượng theo `loaiDoiTuong`, không có FK đa hình. Không có getter trực tiếp. Không có setter. | [Java:22](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L22) · [V7:42](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L42) |
| `private LocalDateTime thoiGian` | `thoi_gian DATETIME(6) NOT NULL` | `@Column(name = "thoi_gian")` | Constructor tạo `LocalDateTime.now(ZoneOffset.UTC)`. Writer JDBC dùng UTC_TIMESTAMP(6). Không có getter trực tiếp. Không có setter. | [Java:24](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L24) · [V7:43](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L43) |
| `private String ketQua` | `ket_qua VARCHAR(20) NOT NULL` | `@Column(name = "ket_qua")` | Kết quả audit. `SuKienQuanTri_Service` dùng `SUCCESS`/`FAILED`, Type SQL VARCHAR không có CHECK set kết quả. Không có getter trực tiếp. Không có setter. | [Java:26](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L26) · [V7:44](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L44) |
| `private String lyDo` | `ly_do VARCHAR(40) NULL` | `@Column(name = "ly_do")` | Lý do tùy chọn, ví dụ `ROLLBACK` trong writer quản trị. Không có getter trực tiếp. Không có setter. | [Java:28](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L28) · [V7:45](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L45) |
| `private String correlationId` | `correlation_id CHAR(36) NOT NULL` | `@Column(name = "correlation_id", columnDefinition = "CHAR(36)")`<br>[DB] UNIQUE ghép (`correlation_id`, `hanh_dong`). | Mã nối các sự kiện. Writer quản trị dùng UUID (cấp mới hoặc nhận vào), constructor lưu chuỗi nguyên giá trị. Không có getter trực tiếp. Không có setter. | [Java:30](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L30) · [V7:46](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L46) |

**Getter và setter**

Lớp không khai báo getter hoặc setter.

**Constructor**

- `protected NhatKyQuanTri()` — Mặc định khai báo, protected, thân rỗng phục vụ JPA. [Java:32](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L32)
- `public NhatKyQuanTri(Long actor, String role, String action, String targetType, long target, String result, String reason, String correlation)` — Một phần, public, gán 8 tham số, tự lấy thời gian UTC, không validate. [Java:34](../../src/main/java/com/beautyshop/model/NhatKyQuanTri.java#L34)

**toString()**. Kế thừa `Object.toString()`. Lớp không override hoặc sinh qua Lombok, không có logic riêng để ghép giá trị field.

**Phương thức nghiệp vụ khác**

Lớp không khai báo phương thức nghiệp vụ khác.

### MucDanhMucSanPhamThuongHieu

Lớp trừu tượng gom mã tra cứu, slug và trạng thái của danh mục, thương hiệu, sản phẩm. Java kế thừa `Object`, không khai báo interface. Ánh xạ vào ba bảng `danh_muc`, `thuong_hieu` và `san_pham`. `@MappedSuperclass`. [Source MucDanhMucSanPhamThuongHieu:8](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L8)

| Java và phạm vi | Cột và kiểu lưu trữ | Ràng buộc và ánh xạ | Vai trò và đường sửa | Bằng chứng |
|---|---|---|---|---|
| `private String maHienThi` | `ma_hien_thi VARCHAR(40) NULL UNIQUE` | `@Column(name = "ma_hien_thi", length = 40, insertable = false, updatable = false)`<br>[DB] UNIQUE khi có giá trị tại từng bảng.<br>[Trigger] Mốc ngày UTC+7, `DM`/`TH` lấy giờ ghi, `SP` lấy `ngay_tao`, `ddMMyyyy`, hậu tố ≥5 chữ số tăng 1 qua ngày. | Chỉ đọc qua JPA. V15 cấp ở mỗi INSERT bằng sequence riêng của bảng (`thu_tu_dm`, `thu_tu_th`, `thu_tu_sp`), không cấp lại khi UPDATE. Mã SP trong dữ liệu cũ thiếu mã được cấp bù một lần ở V20. Ví dụ `DM02122026-00001`, `TH02122026-00001`, `SP02122026-00001`. `getMaHienThi()`. Không có setter. | [Java:10](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L10) · [V15:12](../../src/main/resources/db/migration/V15__ma_nghiep_vu.sql#L12) · [V15:17](../../src/main/resources/db/migration/V15__ma_nghiep_vu.sql#L17) · [V15:22](../../src/main/resources/db/migration/V15__ma_nghiep_vu.sql#L22) |
| `private String duongDan` | `duong_dan VARCHAR(190) NOT NULL` | `@Column(name = "duong_dan", nullable = false, length = 190)`<br>[DB] UNIQUE theo từng bảng.<br>[Form] Không blank, ≤190, khớp `[a-z0-9]+(?:-[a-z0-9]+)*`. | Slug dùng trên URL. `update(form)` lấy slug đã bind. `getDuongDan()`. Không có setter. | [Java:13](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L13) · [V1:31](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L31) · [V1:39](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L39) · [V1:49](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L49) |
| `private boolean dangHoatDong` | `dang_hoat_dong BOOLEAN NOT NULL DEFAULT TRUE` | `@Column(name = "dang_hoat_dong", nullable = false)` | Cờ hiển thị. Java mặc định false trước khi điền, default DB là TRUE khi bỏ cột trong SQL. `isDangHoatDong()`. Không có setter. | [Java:16](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L16) · [V1:32](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L32) · [V1:40](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L40) · [V1:54](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L54) |

**Getter và setter**

Lớp không có setter kiểu JavaBean. Các đường ghi cụ thể được ghi trong bảng thuộc tính và phần phương thức nghiệp vụ.

| Phương thức | Kiểu trả về | Phạm vi | Kiểm tra, chuẩn hóa và hành vi | Bằng chứng |
|---|---|---|---|---|
| `getMa()` | `Long` | `public` | Getter abstract, lớp con trả PK tương ứng. | [Java:29](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L29) |
| `getTen()` | `String` | `public` | Getter abstract, lớp con trả tên tương ứng. | [Java:30](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L30) |
| `getMaHienThi()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:31](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L31) |
| `getDuongDan()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:32](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L32) |
| `isDangHoatDong()` | `boolean` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:33](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L33) |

**Constructor**

- `public MucDanhMucSanPhamThuongHieu()` — Mặc định do Java cung cấp, public, lớp abstract, gọi constructor Object. [Khai báo lớp:8](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L8)

**toString()**. Kế thừa `Object.toString()`. Lớp không override hoặc sinh qua Lombok, không có logic riêng để ghép giá trị field.

**Phương thức nghiệp vụ khác**

| Phạm vi và chữ ký | Mục đích và điều kiện | Bằng chứng |
|---|---|---|
| `public void update(DanhMucSanPhamThuongHieu_Form form)` | Gọi `ganTen(form.getName().strip())`, lấy slug và cờ active từ form. Null ở form hoặc tên gây `NullPointerException` do dereference, không có ngoại lệ/thông báo kiểm tra riêng. | [Java:18](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L18) |
| `public void datTrangThai(boolean hoatDong)` | Gán cờ active theo `hoatDong`. | [Java:24](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L24) |
| `protected abstract void ganTen(String ten)` | Hợp đồng abstract để lớp con gán tên đặc thù, lớp cha không có thân hàm. | [Java:28](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L28) |

### DanhMuc

Nhóm sản phẩm phục vụ phân loại và điều hướng. Java kế thừa `MucDanhMucSanPhamThuongHieu`, không khai báo interface. Bảng `danh_muc`. `@Entity`, `@Table(name = "danh_muc")`. [Source DanhMuc:7](../../src/main/java/com/beautyshop/model/DanhMuc.java#L7)

| Java và phạm vi | Cột và kiểu lưu trữ | Ràng buộc và ánh xạ | Vai trò và đường sửa | Bằng chứng |
|---|---|---|---|---|
| `private Long maDanhMuc` | `ma_danh_muc BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY` | `@Id`<br>`@GeneratedValue(strategy = GenerationType.IDENTITY)`<br>`@Column(name = "ma_danh_muc")` | Khóa kỹ thuật, JPA IDENTITY. `getMa()` trả cùng ID. `getMaDanhMuc()`. Không có setter. | [Java:11](../../src/main/java/com/beautyshop/model/DanhMuc.java#L11) · [V1:29](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L29) |
| `private String tenDanhMuc` | `ten_danh_muc VARCHAR(160) NOT NULL` | `@Column(name = "ten_danh_muc", nullable = false, length = 160)`<br>[Form/Service] Không blank, sau strip, tối đa 160 ký tự. | Tên danh mục, được gán qua `ganTen`. `getTenDanhMuc()`. Không có setter. | [Java:14](../../src/main/java/com/beautyshop/model/DanhMuc.java#L14) · [V1:30](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L30) |
| `private String maHienThi` (ánh xạ từ `MucDanhMucSanPhamThuongHieu`) | `ma_hien_thi VARCHAR(40) NULL UNIQUE` | `@Column(name = "ma_hien_thi", length = 40, insertable = false, updatable = false)`<br>[DB] UNIQUE khi có giá trị tại từng bảng.<br>[Trigger] Mốc ngày UTC+7, `DM`/`TH` lấy giờ ghi, `SP` lấy `ngay_tao`, `ddMMyyyy`, hậu tố ≥5 chữ số tăng 1 qua ngày. | Chỉ đọc qua JPA. V15 cấp ở mỗi INSERT bằng sequence riêng của bảng (`thu_tu_dm`, `thu_tu_th`, `thu_tu_sp`), không cấp lại khi UPDATE. Mã SP trong dữ liệu cũ thiếu mã được cấp bù một lần ở V20. Ví dụ `DM02122026-00001`, `TH02122026-00001`, `SP02122026-00001`. `getMaHienThi()`. Không có setter. | [Java:10](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L10) · [V15:12](../../src/main/resources/db/migration/V15__ma_nghiep_vu.sql#L12) |
| `private String duongDan` (ánh xạ từ `MucDanhMucSanPhamThuongHieu`) | `duong_dan VARCHAR(190) NOT NULL` | `@Column(name = "duong_dan", nullable = false, length = 190)`<br>[DB] UNIQUE theo từng bảng.<br>[Form] Không blank, ≤190, khớp `[a-z0-9]+(?:-[a-z0-9]+)*`. | Slug dùng trên URL. `update(form)` lấy slug đã bind. `getDuongDan()`. Không có setter. | [Java:13](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L13) · [V1:31](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L31) |
| `private boolean dangHoatDong` (ánh xạ từ `MucDanhMucSanPhamThuongHieu`) | `dang_hoat_dong BOOLEAN NOT NULL DEFAULT TRUE` | `@Column(name = "dang_hoat_dong", nullable = false)` | Cờ hiển thị. Java mặc định false trước khi điền, default DB là TRUE khi bỏ cột trong SQL. `isDangHoatDong()`. Không có setter. | [Java:16](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L16) · [V1:32](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L32) |

**Getter và setter**

Lớp không có setter kiểu JavaBean. Các đường ghi cụ thể được ghi trong bảng thuộc tính và phần phương thức nghiệp vụ.

| Phương thức | Kiểu trả về | Phạm vi | Kiểm tra, chuẩn hóa và hành vi | Bằng chứng |
|---|---|---|---|---|
| `getMaDanhMuc()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:18](../../src/main/java/com/beautyshop/model/DanhMuc.java#L18) |
| `getTenDanhMuc()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:19](../../src/main/java/com/beautyshop/model/DanhMuc.java#L19) |
| `getMa()` | `Long` | `public` | Override, gọi `getMaDanhMuc()`. | [Java:22](../../src/main/java/com/beautyshop/model/DanhMuc.java#L22) |
| `getTen()` | `String` | `public` | Override, gọi `getTenDanhMuc()`. | [Java:25](../../src/main/java/com/beautyshop/model/DanhMuc.java#L25) |
| `getMaHienThi()` | `String` | `public` (kế thừa) | Trả trực tiếp giá trị thuộc tính. | [Java:31](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L31) |
| `getDuongDan()` | `String` | `public` (kế thừa) | Trả trực tiếp giá trị thuộc tính. | [Java:32](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L32) |
| `isDangHoatDong()` | `boolean` | `public` (kế thừa) | Trả trực tiếp giá trị thuộc tính. | [Java:33](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L33) |

**Constructor**

- `public DanhMuc()` — Mặc định khai báo, public, thân rỗng. [Java:16](../../src/main/java/com/beautyshop/model/DanhMuc.java#L16)

**toString()**. Kế thừa `Object.toString()`. Lớp không override hoặc sinh qua Lombok, không có logic riêng để ghép giá trị field.

**Phương thức nghiệp vụ khác**

Kế thừa `update(DanhMucSanPhamThuongHieu_Form form)` và `datTrangThai(boolean hoatDong)`. [Khai báo ở lớp cha](#mucdanhmucsanphamthuonghieu)

| Phạm vi và chữ ký | Mục đích và điều kiện | Bằng chứng |
|---|---|---|
| `protected void ganTen(String ten)` | Gán tham số `ten` trực tiếp vào `tenDanhMuc`, bước strip ở `update(form)` của lớp cha. | [Java:28](../../src/main/java/com/beautyshop/model/DanhMuc.java#L28) |

### ThuongHieu

Thông tin thương hiệu được sản phẩm tham chiếu. Java kế thừa `MucDanhMucSanPhamThuongHieu`, không khai báo interface. Bảng `thuong_hieu`. `@Entity`, `@Table(name = "thuong_hieu")`. [Source ThuongHieu:7](../../src/main/java/com/beautyshop/model/ThuongHieu.java#L7)

| Java và phạm vi | Cột và kiểu lưu trữ | Ràng buộc và ánh xạ | Vai trò và đường sửa | Bằng chứng |
|---|---|---|---|---|
| `private Long maThuongHieu` | `ma_thuong_hieu BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY` | `@Id`<br>`@GeneratedValue(strategy = GenerationType.IDENTITY)`<br>`@Column(name = "ma_thuong_hieu")` | Khóa kỹ thuật, JPA IDENTITY. `getMa()` trả cùng ID. `getMaThuongHieu()`. Không có setter. | [Java:11](../../src/main/java/com/beautyshop/model/ThuongHieu.java#L11) · [V1:37](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L37) |
| `private String tenThuongHieu` | `ten_thuong_hieu VARCHAR(160) NOT NULL` | `@Column(name = "ten_thuong_hieu", nullable = false, length = 160)`<br>[Form/Service] Không blank, sau strip, tối đa 160 ký tự. | Tên thương hiệu, được gán qua `ganTen`. `getTenThuongHieu()`. Không có setter. | [Java:14](../../src/main/java/com/beautyshop/model/ThuongHieu.java#L14) · [V1:38](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L38) |
| `private String maHienThi` (ánh xạ từ `MucDanhMucSanPhamThuongHieu`) | `ma_hien_thi VARCHAR(40) NULL UNIQUE` | `@Column(name = "ma_hien_thi", length = 40, insertable = false, updatable = false)`<br>[DB] UNIQUE khi có giá trị tại từng bảng.<br>[Trigger] Mốc ngày UTC+7, `DM`/`TH` lấy giờ ghi, `SP` lấy `ngay_tao`, `ddMMyyyy`, hậu tố ≥5 chữ số tăng 1 qua ngày. | Chỉ đọc qua JPA. V15 cấp ở mỗi INSERT bằng sequence riêng của bảng (`thu_tu_dm`, `thu_tu_th`, `thu_tu_sp`), không cấp lại khi UPDATE. Mã SP trong dữ liệu cũ thiếu mã được cấp bù một lần ở V20. Ví dụ `DM02122026-00001`, `TH02122026-00001`, `SP02122026-00001`. `getMaHienThi()`. Không có setter. | [Java:10](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L10) · [V15:17](../../src/main/resources/db/migration/V15__ma_nghiep_vu.sql#L17) |
| `private String duongDan` (ánh xạ từ `MucDanhMucSanPhamThuongHieu`) | `duong_dan VARCHAR(190) NOT NULL` | `@Column(name = "duong_dan", nullable = false, length = 190)`<br>[DB] UNIQUE theo từng bảng.<br>[Form] Không blank, ≤190, khớp `[a-z0-9]+(?:-[a-z0-9]+)*`. | Slug dùng trên URL. `update(form)` lấy slug đã bind. `getDuongDan()`. Không có setter. | [Java:13](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L13) · [V1:39](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L39) |
| `private boolean dangHoatDong` (ánh xạ từ `MucDanhMucSanPhamThuongHieu`) | `dang_hoat_dong BOOLEAN NOT NULL DEFAULT TRUE` | `@Column(name = "dang_hoat_dong", nullable = false)` | Cờ hiển thị. Java mặc định false trước khi điền, default DB là TRUE khi bỏ cột trong SQL. `isDangHoatDong()`. Không có setter. | [Java:16](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L16) · [V1:40](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L40) |

**Getter và setter**

Lớp không có setter kiểu JavaBean. Các đường ghi cụ thể được ghi trong bảng thuộc tính và phần phương thức nghiệp vụ.

| Phương thức | Kiểu trả về | Phạm vi | Kiểm tra, chuẩn hóa và hành vi | Bằng chứng |
|---|---|---|---|---|
| `getMaThuongHieu()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:18](../../src/main/java/com/beautyshop/model/ThuongHieu.java#L18) |
| `getTenThuongHieu()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:19](../../src/main/java/com/beautyshop/model/ThuongHieu.java#L19) |
| `getMa()` | `Long` | `public` | Override, gọi `getMaThuongHieu()`. | [Java:22](../../src/main/java/com/beautyshop/model/ThuongHieu.java#L22) |
| `getTen()` | `String` | `public` | Override, gọi `getTenThuongHieu()`. | [Java:25](../../src/main/java/com/beautyshop/model/ThuongHieu.java#L25) |
| `getMaHienThi()` | `String` | `public` (kế thừa) | Trả trực tiếp giá trị thuộc tính. | [Java:31](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L31) |
| `getDuongDan()` | `String` | `public` (kế thừa) | Trả trực tiếp giá trị thuộc tính. | [Java:32](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L32) |
| `isDangHoatDong()` | `boolean` | `public` (kế thừa) | Trả trực tiếp giá trị thuộc tính. | [Java:33](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L33) |

**Constructor**

- `public ThuongHieu()` — Mặc định khai báo, public, thân rỗng. [Java:16](../../src/main/java/com/beautyshop/model/ThuongHieu.java#L16)

**toString()**. Kế thừa `Object.toString()`. Lớp không override hoặc sinh qua Lombok, không có logic riêng để ghép giá trị field.

**Phương thức nghiệp vụ khác**

Kế thừa `update(DanhMucSanPhamThuongHieu_Form form)` và `datTrangThai(boolean hoatDong)`. [Khai báo ở lớp cha](#mucdanhmucsanphamthuonghieu)

| Phạm vi và chữ ký | Mục đích và điều kiện | Bằng chứng |
|---|---|---|
| `protected void ganTen(String ten)` | Gán tham số `ten` trực tiếp vào `tenThuongHieu`, bước strip ở `update(form)` của lớp cha. | [Java:28](../../src/main/java/com/beautyshop/model/ThuongHieu.java#L28) |

### SanPham

Sản phẩm cha, nội dung catalog, ảnh đại diện và bộ đếm cấp SKU. Java kế thừa `MucDanhMucSanPhamThuongHieu`, không khai báo interface. Bảng `san_pham`. `@Entity`, `@Table(name = "san_pham")`. [Source SanPham:11](../../src/main/java/com/beautyshop/model/SanPham.java#L11)

| Java và phạm vi | Cột và kiểu lưu trữ | Ràng buộc và ánh xạ | Vai trò và đường sửa | Bằng chứng |
|---|---|---|---|---|
| `private Long maSanPham` | `ma_san_pham BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY` | `@Id`<br>`@GeneratedValue(strategy = GenerationType.IDENTITY)`<br>`@Column(name = "ma_san_pham")` | Khóa kỹ thuật, JPA IDENTITY. `getMa()` trả cùng ID. `getMaSanPham()`. Không có setter. | [Java:15](../../src/main/java/com/beautyshop/model/SanPham.java#L15) · [V1:45](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L45) |
| `private String tenSanPham` | `ten_san_pham VARCHAR(255) NOT NULL` | `@Column(name = "ten_san_pham", nullable = false, length = 255)`<br>[Form] Không blank, tối đa 255 ký tự. | Tên hiển thị, gán qua `ganTen`. `getTenSanPham()`. Không có setter. | [Java:18](../../src/main/java/com/beautyshop/model/SanPham.java#L18) · [V1:48](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L48) |
| `private DanhMuc danhMuc` | `ma_danh_muc BIGINT NOT NULL` | `@ManyToOne(fetch = FetchType.LAZY, optional = false)`<br>`@JoinColumn(name = "ma_danh_muc", nullable = false)`<br>[DB] FK `danh_muc.ma_danh_muc`.<br>[Service] Cần lựa chọn hợp lệ. | Danh mục của sản phẩm, `@ManyToOne(fetch=LAZY, optional=false)`. `getDanhMuc()`. Không có setter. | [Java:36](../../src/main/java/com/beautyshop/model/SanPham.java#L36) · [V1:46](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L46) |
| `private ThuongHieu thuongHieu` | `ma_thuong_hieu BIGINT NOT NULL` | `@ManyToOne(fetch = FetchType.LAZY, optional = false)`<br>`@JoinColumn(name = "ma_thuong_hieu", nullable = false)`<br>[DB] FK `thuong_hieu.ma_thuong_hieu`.<br>[Service] Cần lựa chọn hợp lệ. | Thương hiệu của sản phẩm, `@ManyToOne(fetch=LAZY, optional=false)`. `getThuongHieu()`. Không có setter. | [Java:40](../../src/main/java/com/beautyshop/model/SanPham.java#L40) · [V1:47](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L47) |
| `private String moTa` | `mo_ta TEXT NULL` | `@Column(name = "mo_ta", columnDefinition = "TEXT")`<br>[Form] Tối đa 16000 ký tự. | Mô tả của sản phẩm, lấy từ form. `getMoTa()`. Không có setter. | [Java:43](../../src/main/java/com/beautyshop/model/SanPham.java#L43) · [V1:50](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L50) |
| `private String thanhPhan` | `thanh_phan TEXT NULL` | `@Column(name = "thanh_phan", columnDefinition = "TEXT")`<br>[Form] Tối đa 16000 ký tự. | Nội dung thành phần, lấy từ form. `getThanhPhan()`. Không có setter. | [Java:46](../../src/main/java/com/beautyshop/model/SanPham.java#L46) · [V1:51](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L51) |
| `private String huongDanSuDung` | `huong_dan_su_dung TEXT NULL` | `@Column(name = "huong_dan_su_dung", columnDefinition = "TEXT")`<br>[Form] Tối đa 16000 ký tự. | Nội dung hướng dẫn dùng, lấy từ form. `getHuongDanSuDung()`. Không có setter. | [Java:49](../../src/main/java/com/beautyshop/model/SanPham.java#L49) · [V1:52](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L52) |
| `private String loaiDaPhuHop` | `loai_da_phu_hop VARCHAR(600) NULL` | `@Column(name = "loai_da_phu_hop", length = 600)`<br>[Form] Tối đa 600 ký tự. | Thông tin loại da, lấy từ form. `getLoaiDaPhuHop()`. Không có setter. | [Java:52](../../src/main/java/com/beautyshop/model/SanPham.java#L52) · [V1:53](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L53) |
| `private String urlAnhDaiDien` | `url_anh_dai_dien VARCHAR(255) NULL` | `@Column(name = "url_anh_dai_dien", length = 255)` | URL ảnh cha, ghi qua `doiAnhDaiDien`. Service ảnh kiểm tệp trước tạo URL. `getUrlAnhDaiDien()`. Không có setter. | [Java:55](../../src/main/java/com/beautyshop/model/SanPham.java#L55) · [V19:2](../../src/main/resources/db/migration/V19__anh_dai_dien_san_pham.sql#L2) |
| `private long soThuTuBienThe` | `so_thu_tu_bien_the BIGINT NOT NULL DEFAULT 0` | `@Column(name = "so_thu_tu_bien_the", nullable = false)`<br>`@ColumnDefault("0")` | Bộ đếm SKU của một sản phẩm, `@ColumnDefault("0")`. `capSoThuTuBienThe` tăng 1, service tạo SKU khóa hàng sản phẩm. V20 lấy mốc từ SKU cũ khớp mẫu. Không có getter/setter công khai. Không có getter trực tiếp. Không có setter. | [Java:59](../../src/main/java/com/beautyshop/model/SanPham.java#L59) · [V20:6](../../src/main/resources/db/migration/V20__ma_bien_the_tu_dong.sql#L6) |
| `private LocalDateTime ngayTao` | `ngay_tao DATETIME(6) NOT NULL DEFAULT UTC_TIMESTAMP(6)` | `@Column(name = "ngay_tao", nullable = false, insertable = false, updatable = false)` | DB cấp thời điểm UTC từ V16. Chỉ đọc qua JPA (`insertable=false, updatable=false`), không có getter/setter. Trigger SP dùng mốc này. Không có getter trực tiếp. Không có setter. | [Java:67](../../src/main/java/com/beautyshop/model/SanPham.java#L67) · [V1:55](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L55) · [V16:1](../../src/main/resources/db/migration/V16__ma_khach_hang_va_thanh_toan.sql#L1) |
| `private String maHienThi` (ánh xạ từ `MucDanhMucSanPhamThuongHieu`) | `ma_hien_thi VARCHAR(40) NULL UNIQUE` | `@Column(name = "ma_hien_thi", length = 40, insertable = false, updatable = false)`<br>[DB] UNIQUE khi có giá trị tại từng bảng.<br>[Trigger] Mốc ngày UTC+7, `DM`/`TH` lấy giờ ghi, `SP` lấy `ngay_tao`, `ddMMyyyy`, hậu tố ≥5 chữ số tăng 1 qua ngày. | Chỉ đọc qua JPA. V15 cấp ở mỗi INSERT bằng sequence riêng của bảng (`thu_tu_dm`, `thu_tu_th`, `thu_tu_sp`), không cấp lại khi UPDATE. Mã SP trong dữ liệu cũ thiếu mã được cấp bù một lần ở V20. Ví dụ `DM02122026-00001`, `TH02122026-00001`, `SP02122026-00001`. `getMaHienThi()`. Không có setter. | [Java:10](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L10) · [V15:22](../../src/main/resources/db/migration/V15__ma_nghiep_vu.sql#L22) |
| `private String duongDan` (ánh xạ từ `MucDanhMucSanPhamThuongHieu`) | `duong_dan VARCHAR(190) NOT NULL` | `@Column(name = "duong_dan", nullable = false, length = 190)`<br>[DB] UNIQUE theo từng bảng.<br>[Form] Không blank, ≤190, khớp `[a-z0-9]+(?:-[a-z0-9]+)*`. | Slug dùng trên URL. `update(form)` lấy slug đã bind. `getDuongDan()`. Không có setter. | [Java:13](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L13) · [V1:49](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L49) |
| `private boolean dangHoatDong` (ánh xạ từ `MucDanhMucSanPhamThuongHieu`) | `dang_hoat_dong BOOLEAN NOT NULL DEFAULT TRUE` | `@Column(name = "dang_hoat_dong", nullable = false)` | Cờ hiển thị. Java mặc định false trước khi điền, default DB là TRUE khi bỏ cột trong SQL. `isDangHoatDong()`. Không có setter. | [Java:16](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L16) · [V1:54](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L54) |

**Getter và setter**

Lớp không có setter kiểu JavaBean. Các đường ghi cụ thể được ghi trong bảng thuộc tính và phần phương thức nghiệp vụ.

| Phương thức | Kiểu trả về | Phạm vi | Kiểm tra, chuẩn hóa và hành vi | Bằng chứng |
|---|---|---|---|---|
| `getMaSanPham()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:22](../../src/main/java/com/beautyshop/model/SanPham.java#L22) |
| `getTenSanPham()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:23](../../src/main/java/com/beautyshop/model/SanPham.java#L23) |
| `getMa()` | `Long` | `public` | Override, gọi `getMaSanPham()`. | [Java:26](../../src/main/java/com/beautyshop/model/SanPham.java#L26) |
| `getTen()` | `String` | `public` | Override, gọi `getTenSanPham()`. | [Java:29](../../src/main/java/com/beautyshop/model/SanPham.java#L29) |
| `getDanhMuc()` | `DanhMuc` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:79](../../src/main/java/com/beautyshop/model/SanPham.java#L79) |
| `getThuongHieu()` | `ThuongHieu` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:80](../../src/main/java/com/beautyshop/model/SanPham.java#L80) |
| `getMoTa()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:81](../../src/main/java/com/beautyshop/model/SanPham.java#L81) |
| `getThanhPhan()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:82](../../src/main/java/com/beautyshop/model/SanPham.java#L82) |
| `getHuongDanSuDung()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:83](../../src/main/java/com/beautyshop/model/SanPham.java#L83) |
| `getLoaiDaPhuHop()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:84](../../src/main/java/com/beautyshop/model/SanPham.java#L84) |
| `getUrlAnhDaiDien()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:85](../../src/main/java/com/beautyshop/model/SanPham.java#L85) |
| `getMaHienThi()` | `String` | `public` (kế thừa) | Trả trực tiếp giá trị thuộc tính. | [Java:31](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L31) |
| `getDuongDan()` | `String` | `public` (kế thừa) | Trả trực tiếp giá trị thuộc tính. | [Java:32](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L32) |
| `isDangHoatDong()` | `boolean` | `public` (kế thừa) | Trả trực tiếp giá trị thuộc tính. | [Java:33](../../src/main/java/com/beautyshop/model/MucDanhMucSanPhamThuongHieu.java#L33) |

**Constructor**

- `public SanPham()` — Mặc định khai báo, public, thân rỗng. [Java:20](../../src/main/java/com/beautyshop/model/SanPham.java#L20)

**toString()**. Kế thừa `Object.toString()`. Lớp không override hoặc sinh qua Lombok, không có logic riêng để ghép giá trị field.

**Phương thức nghiệp vụ khác**

Kế thừa `update(DanhMucSanPhamThuongHieu_Form form)` và `datTrangThai(boolean hoatDong)`. [Khai báo ở lớp cha](#mucdanhmucsanphamthuonghieu)

| Phạm vi và chữ ký | Mục đích và điều kiện | Bằng chứng |
|---|---|---|
| `protected void ganTen(String ten)` | Gán tham số `ten` trực tiếp. Bước strip ở lớp cha. | [Java:32](../../src/main/java/com/beautyshop/model/SanPham.java#L32) |
| `public long capSoThuTuBienThe()` | Dùng `Math.incrementExact` tăng bộ đếm rồi trả giá trị mới. Tràn `Long.MAX_VALUE` phát sinh `ArithmeticException` từ JDK, lớp không khai báo thông báo riêng. | [Java:61](../../src/main/java/com/beautyshop/model/SanPham.java#L61) |
| `public void update(DanhMucSanPhamThuongHieu_Form form, DanhMuc danhMuc, ThuongHieu thuongHieu)` | Gọi `super.update(form)`, gán danh mục/thương hiệu và nội dung từ form. Kiểm lựa chọn ở service. Null form/tên có thể gây NPE từ lớp cha. | [Java:69](../../src/main/java/com/beautyshop/model/SanPham.java#L69) |
| `public void doiAnhDaiDien(String urlAnhDaiDien)` | Gán URL trực tiếp, có thể truyền null để xóa tham chiếu. | [Java:86](../../src/main/java/com/beautyshop/model/SanPham.java#L86) |

### BienTheSanPham

SKU bán được với giá, tồn, lượng giữ và ảnh riêng. Java kế thừa `Object`, không khai báo interface. Bảng `bien_the_san_pham`. `@Entity`, `@Table(name = "bien_the_san_pham")`. [Source BienTheSanPham:10](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L10)

[InventoryRules.available](../../src/main/java/com/beautyshop/inventory/InventoryRules.java#L7) · [Service tạo mã SKU](../../src/main/java/com/beautyshop/service/BienTheSanPham_Service.java#L147)

| Java và phạm vi | Cột và kiểu lưu trữ | Ràng buộc và ánh xạ | Vai trò và đường sửa | Bằng chứng |
|---|---|---|---|---|
| `private Long maBienThe` | `ma_bien_the BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY` | `@Id`<br>`@GeneratedValue(strategy = GenerationType.IDENTITY)`<br>`@Column(name = "ma_bien_the")` | Khóa kỹ thuật tự tăng, JPA IDENTITY. `getMaBienThe()`. Không có setter. | [Java:14](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L14) · [V1:64](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L64) |
| `private SanPham sanPham` | `ma_san_pham BIGINT NOT NULL` | `@ManyToOne(fetch = FetchType.LAZY, optional = false)`<br>`@JoinColumn(name = "ma_san_pham", nullable = false)`<br>[DB] FK `san_pham.ma_san_pham`. | Sản phẩm cha, `@ManyToOne(fetch=LAZY, optional=false)`, gán qua constructor. `getSanPham()`. Không có setter. | [Java:18](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L18) · [V1:65](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L65) |
| `private String sku` | `sku VARCHAR(100) NOT NULL` | `@Column(name = "sku", nullable = false, updatable = false, length = 100)`<br>[DB] UNIQUE.<br>[Service tạo] Mã SP cha hợp lệ + `-BT` + số thứ tự có tối thiểu 3 chữ số. | Mã nghiệp vụ do `BienTheSanPham_Service.capSku` cấp khi tạo và JPA chỉ ghi ở INSERT. Khóa hàng sản phẩm, tăng bộ đếm theo sản phẩm, bỏ qua mã đã tồn tại, giữ khi sửa/ngừng bán. Ví dụ `SP02122026-00012-BT001`. `getSku()`. Không có setter. | [Java:21](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L21) · [V1:66](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L66) |
| `private String tenBienThe` | `ten_bien_the VARCHAR(200) NOT NULL` | `@Column(name = "ten_bien_the", nullable = false, length = 200)`<br>[Form] Không blank, ≤200 ký tự. | Tên biến thể, lưu qua `capNhat`. `getTenBienThe()`. Không có setter. | [Java:24](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L24) · [V1:67](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L67) |
| `private BigDecimal giaBan` | `gia_ban DECIMAL(15,0) NOT NULL` | `@Column(name = "gia_ban", nullable = false, precision = 15, scale = 0)`<br>[DB] CHECK `gia_ban >= 0`.<br>[Form] Có giá, ≥0, không có chữ số thập phân, tối đa 15 chữ số. | Giá bán VNĐ, Decimal 15 chữ số nguyên. Entity nhận nguyên giá trị khi cập nhật. `getGiaBan()`. Không có setter. | [Java:27](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L27) · [V1:68](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L68) |
| `private int soLuongTrongKho` | `so_luong_trong_kho INT NOT NULL DEFAULT 0` | `@Column(name = "so_luong_trong_kho", nullable = false)`<br>[DB/Entity] `so_luong_trong_kho >= 0` và không dưới số đang giữ. | Tồn thực SKU, các nghiệp vụ cập nhật, trừ, hoàn, chốt giữ thay đổi trường. `getSoLuongTrongKho()`. Không có setter. | [Java:30](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L30) · [V1:69](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L69) |
| `private int soLuongTamGiu` | `so_luong_tam_giu INT NOT NULL DEFAULT 0` | `@Column(name = "so_luong_tam_giu", nullable = false)`<br>[DB/Entity] `0 <= so_luong_tam_giu <= so_luong_trong_kho`. | Tồn dành cho đơn chưa chốt, thay đổi qua `giu`, `giaiPhong`, `chotTamGiu`. `getSoLuongTamGiu()`. Không có setter. | [Java:33](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L33) · [V1:70](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L70) |
| `private String urlHinhAnh` | `url_hinh_anh VARCHAR(1000) NULL` | `@Column(name = "url_hinh_anh", length = 1000)` | URL ảnh SKU, gán qua `doiAnh`. `getUrlHinhAnh()`. Không có setter. | [Java:36](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L36) · [V1:71](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L71) |
| `private String maLoMinhHoa` | `ma_lo_minh_hoa VARCHAR(100) NULL` | `@Column(name = "ma_lo_minh_hoa", length = 100)` | Mã lô minh họa lịch sử. Form hiện hành không có trường nhập cho SKU mới. `getMaLoMinhHoa()`. Không có setter. | [Java:39](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L39) · [V1:73](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L73) |
| `private LocalDate hanSuDungMinhHoa` | `han_su_dung_minh_hoa DATE NULL` | `@Column(name = "han_su_dung_minh_hoa")` | Ngày hạn minh họa, SQL DATE không có giờ/múi giờ, không có CHECK so với ngày hiện tại. `getHanSuDungMinhHoa()`. Không có setter. | [Java:42](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L42) · [V1:74](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L74) |
| `private boolean dangHoatDong` | `dang_hoat_dong BOOLEAN NOT NULL DEFAULT TRUE` | `@Column(name = "dang_hoat_dong", nullable = false)` | Cờ cho phép bán. `capNhat`/`datTrangThai` gán, luồng giữ/trừ kiểm thêm sản phẩm cha. `isDangHoatDong()`. Không có setter. | [Java:45](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L45) · [V1:75](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L75) |

**Getter và setter**

Lớp không có setter kiểu JavaBean. Các đường ghi cụ thể được ghi trong bảng thuộc tính và phần phương thức nghiệp vụ.

| Phương thức | Kiểu trả về | Phạm vi | Kiểm tra, chuẩn hóa và hành vi | Bằng chứng |
|---|---|---|---|---|
| `getMaBienThe()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:100](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L100) |
| `getSku()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:101](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L101) |
| `getTenBienThe()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:102](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L102) |
| `getGiaBan()` | `BigDecimal` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:103](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L103) |
| `getSoLuongTrongKho()` | `int` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:104](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L104) |
| `getSoLuongTamGiu()` | `int` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:105](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L105) |
| `getSoLuongKhaDung()` | `int` | `public` | Giá trị tính `soLuongTrongKho - soLuongTamGiu`, không có field/cột. Nếu tồn hoặc giữ âm hoặc giữ vượt tồn, `InventoryRules.available` ném `IllegalArgumentException` “Số lượng tồn kho không hợp lệ”. | [Java:106](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L106) |
| `getUrlHinhAnh()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:107](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L107) |
| `getMaLoMinhHoa()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:108](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L108) |
| `getHanSuDungMinhHoa()` | `LocalDate` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:109](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L109) |
| `isDangHoatDong()` | `boolean` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:110](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L110) |
| `getSanPham()` | `SanPham` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:111](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L111) |

**Constructor**

- `protected BienTheSanPham()` — Mặc định khai báo, protected, thân rỗng phục vụ JPA. [Java:47](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L47)
- `public BienTheSanPham(SanPham sanPham, String sku)` — Một phần, public, gán `sanPham`, `sku` trực tiếp. [Java:49](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L49)

**toString()**. Kế thừa `Object.toString()`. Lớp không override hoặc sinh qua Lombok, không có logic riêng để ghép giá trị field.

**Phương thức nghiệp vụ khác**

| Phạm vi và chữ ký | Mục đích và điều kiện | Bằng chứng |
|---|---|---|
| `public void capNhat(String tenBienThe, BigDecimal giaBan, int soLuongTrongKho, boolean dangHoatDong)` | Kiểm tra tồn mới bằng `InventoryRules.available(soLuongTrongKho, soLuongTamGiu)` trước gán tên, giá, tồn và active. Tồn âm/giữ âm/giữ vượt tồn → `IllegalArgumentException` “Số lượng tồn kho không hợp lệ”. Giá/tên không được validate tại phương thức này. | [Java:54](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L54) |
| `public void doiAnh(String urlHinhAnh)` | Gán URL trực tiếp. | [Java:62](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L62) |
| `public void datTrangThai(boolean hoatDong)` | Gán cờ active. Các điều kiện dừng bán theo đơn đang xử lý kiểm ở service. | [Java:63](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L63) |
| `public void giu(int soLuong)` | Gọi `kiemTraCoTheBan`, hợp lệ thì cộng vào lượng đang giữ. | [Java:65](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L65) |
| `public void truCOD(int soLuong)` | Gọi `kiemTraCoTheBan`, hợp lệ thì trừ khỏi tồn thực. | [Java:70](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L70) |
| `public void hoanCOD(int soLuong)` | Số lượng ≤0 hoặc tổng tồn sau hoàn vượt `Integer.MAX_VALUE` → `IllegalStateException` “Không thể hoàn tồn vì số lượng trong kho vượt giới hạn.”. Hợp lệ thì cộng tồn. | [Java:75](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L75) |
| `public void chotTamGiu(int soLuong)` | Gọi `giaiPhong(soLuong)` rồi trừ tồn thực. Thừa hưởng điều kiện và ngoại lệ của `giaiPhong`. | [Java:82](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L82) |
| `public void giaiPhong(int soLuong)` | Số lượng ≤0 hoặc vượt lượng đang giữ → `IllegalStateException` “Số lượng tạm giữ không hợp lệ.”. Hợp lệ thì trừ khỏi lượng giữ. | [Java:87](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L87) |
| `private void kiemTraCoTheBan(int soLuong)` | Biến thể/cha ngừng bán, số lượng ≤0 hoặc vượt khả dụng → `IllegalStateException` “Biến thể sản phẩm không còn đủ số lượng hoặc đã ngừng bán.”. Khi gọi getter khả dụng, trạng thái tồn bất nhất còn có thể gây `IllegalArgumentException` với thông báo của `InventoryRules`. | [Java:94](../../src/main/java/com/beautyshop/model/BienTheSanPham.java#L94) |

### DanhGia_Document

Đánh giá sao và nội dung của dòng đơn đã giao, kiểm duyệt và khóa lạc quan. Java kế thừa `Object`, không khai báo interface. Collection `danh_gia`. `@Document(collection = DanhGia_Document.COLLECTION)`, `@CompoundIndexes` với hai `@CompoundIndex`. [Source DanhGia_Document:21](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L21)

Hai compound index không unique được khai báo cho `(maSanPham, hienThi, ngayTao desc)` và `(hienThi, ngayTao desc)`. Không tìm thấy khai báo validator BSON trong đường ghi này. [Model:16](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L16) · [Kiểm index và ghi mới](../../src/main/java/com/beautyshop/repository/MongoDanhGia_Store.java#L86) · [Sửa và duyệt](../../src/main/java/com/beautyshop/repository/MongoDanhGia_Store.java#L137)

| Java và phạm vi | Cột và kiểu lưu trữ | Ràng buộc và ánh xạ | Vai trò và đường sửa | Bằng chứng |
|---|---|---|---|---|
| `public static final String COLLECTION = "danh_gia"` | Hằng Java | [Java] Giá trị `"danh_gia"`. | Hằng tên collection, `public static final`, không lưu thành trường BSON.  | [Java:22](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L22) |
| `public static final int NOI_DUNG_TOI_DA = 1000` | Hằng Java | [Java] Giá trị `1000`. | Hằng giới hạn độ dài service sử dụng, `public static final`, không lưu BSON.  | [Java:23](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L23) |
| `private String id` | `_id` · `BSON ObjectId` | `@Id`<br>[MongoDB] Khóa định danh duy nhất. | `_id` BSON ObjectId, API Java biểu diễn bằng String 24 ký tự hex. MongoDB tự cấp khi upsert dòng mới, `@Id`. `getId()`. `setId(String id)`. | [Java:26](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L26) |
| `private Long maChiTietDonHang` | `maChiTietDonHang` · `BSON Int64` | `@Indexed(name = "uq_ma_chi_tiet_don_hang", unique = true)`<br>[MongoDB] UNIQUE theo dòng đơn.<br>[Service] Dòng thuộc khách, đơn đã giao. | BSON Int64. ID dòng SQL được lấy qua điều kiện upsert. `@Indexed(unique=true)`. `getMaChiTietDonHang()`. `setMaChiTietDonHang(Long maChiTietDonHang)`. | [Java:29](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L29) |
| `private Long maDonHang` | `maDonHang` · `BSON Int64` |  | BSON Int64. Snapshot PK đơn MariaDB. `getMaDonHang()`. `setMaDonHang(Long maDonHang)`. | [Java:30](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L30) |
| `private String dauVetDon` | `dauVetDon` · `BSON String` |  | BSON String. Dấu vết đối chiếu đơn SQL, document cũ có thể thiếu trường. `getDauVetDon()`. `setDauVetDon(String dauVetDon)`. | [Java:32](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L32) |
| `private Long maNguoiDung` | `maNguoiDung` · `BSON Int64` | `@Indexed(name = "idx_nguoi_dung")` | BSON Int64. Snapshot người mua, dùng đối chiếu chủ và index `idx_nguoi_dung`. `getMaNguoiDung()`. `setMaNguoiDung(Long maNguoiDung)`. | [Java:34](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L34) |
| `private Long maSanPham` | `maSanPham` · `BSON Int64` |  | BSON Int64. Snapshot ID sản phẩm để lọc và tổng hợp đánh giá. `getMaSanPham()`. `setMaSanPham(Long maSanPham)`. | [Java:35](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L35) |
| `private Long maBienThe` | `maBienThe` · `BSON Int64` |  | BSON Int64. Snapshot ID của SKU đã mua. `getMaBienThe()`. `setMaBienThe(Long maBienThe)`. | [Java:36](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L36) |
| `private String tenHienThi` | `tenHienThi` · `BSON String` |  | BSON String. Tên rút gọn công khai do luồng lấy dữ liệu dòng mua tạo. `getTenHienThi()`. `setTenHienThi(String tenHienThi)`. | [Java:38](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L38) |
| `private Integer soSao` | `soSao` · `BSON Int32` | [DTO/Service] Từ 1 đến 5, yêu cầu chọn số sao. | BSON Int32. Điểm đánh giá. Setter gán trực tiếp. `getSoSao()`. `setSoSao(Integer soSao)`. | [Java:39](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L39) |
| `private String noiDung` | `noiDung` · `BSON String` | [DTO/Service] Tối đa 1.000 ký tự. | BSON String. Service strip và chuẩn hóa null thành chuỗi rỗng, setter gán trực tiếp. `getNoiDung()`. `setNoiDung(String noiDung)`. | [Java:41](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L41) |
| `private Boolean hienThi` | `hienThi` · `BSON Boolean` |  | BSON Boolean. Writer tạo mới false, khi sửa đưa về false, công khai sau duyệt. `getHienThi()`. `setHienThi(Boolean hienThi)`. | [Java:43](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L43) |
| `private Instant ngayDuyet` | `ngayDuyet` · `BSON DateTime` |  | BSON DateTime. Mốc duyệt, trường có thể vắng ở bản mới hoặc sau sửa, dùng cùng `hienThi` để phân biệt trạng thái. `getNgayDuyet()`. `setNgayDuyet(Instant ngayDuyet)`. | [Java:45](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L45) |
| `private Long phienBan` | `phienBan` · `BSON Int64` | `@Version` | BSON Int64. `@Version`, writer khởi tạo `0L` rồi `$inc` khi sửa/duyệt/ẩn. `getPhienBan()`. `setPhienBan(Long phienBan)`. | [Java:51](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L51) |
| `private Instant ngayTao` | `ngayTao` · `BSON DateTime` |  | BSON DateTime. Mốc `clock.instant()` lúc ghi mới. `getNgayTao()`. `setNgayTao(Instant ngayTao)`. | [Java:52](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L52) |
| `private Instant ngayCapNhat` | `ngayCapNhat` · `BSON DateTime` |  | BSON DateTime. Mốc UTC cập nhật theo mỗi thay đổi. `getNgayCapNhat()`. `setNgayCapNhat(Instant ngayCapNhat)`. | [Java:53](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L53) |

**Getter và setter**

| Phương thức | Kiểu trả về | Phạm vi | Kiểm tra, chuẩn hóa và hành vi | Bằng chứng |
|---|---|---|---|---|
| `getId()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:55](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L55) |
| `setId(String id)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:56](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L56) |
| `getMaChiTietDonHang()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:57](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L57) |
| `setMaChiTietDonHang(Long maChiTietDonHang)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:58](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L58) |
| `getMaDonHang()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:59](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L59) |
| `setMaDonHang(Long maDonHang)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:60](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L60) |
| `getDauVetDon()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:61](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L61) |
| `setDauVetDon(String dauVetDon)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:62](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L62) |
| `getMaNguoiDung()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:63](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L63) |
| `setMaNguoiDung(Long maNguoiDung)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:64](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L64) |
| `getMaSanPham()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:65](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L65) |
| `setMaSanPham(Long maSanPham)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:66](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L66) |
| `getMaBienThe()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:67](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L67) |
| `setMaBienThe(Long maBienThe)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:68](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L68) |
| `getTenHienThi()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:69](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L69) |
| `setTenHienThi(String tenHienThi)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:70](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L70) |
| `getSoSao()` | `Integer` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:71](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L71) |
| `setSoSao(Integer soSao)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:72](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L72) |
| `getNoiDung()` | `String` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:73](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L73) |
| `setNoiDung(String noiDung)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:74](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L74) |
| `getHienThi()` | `Boolean` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:75](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L75) |
| `setHienThi(Boolean hienThi)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:76](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L76) |
| `getNgayDuyet()` | `Instant` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:77](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L77) |
| `setNgayDuyet(Instant ngayDuyet)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:78](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L78) |
| `getPhienBan()` | `Long` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:79](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L79) |
| `setPhienBan(Long phienBan)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:80](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L80) |
| `getNgayTao()` | `Instant` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:81](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L81) |
| `setNgayTao(Instant ngayTao)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:82](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L82) |
| `getNgayCapNhat()` | `Instant` | `public` | Trả trực tiếp giá trị thuộc tính. | [Java:83](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L83) |
| `setNgayCapNhat(Instant ngayCapNhat)` | `void` | `public` | Gán trực tiếp tham số, không kiểm tra hoặc chuẩn hóa. | [Java:84](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L84) |

**Constructor**

- `public DanhGia_Document()` — Mặc định do Java cung cấp, public, các thuộc tính instance chưa khởi tạo có giá trị null. [Khai báo lớp:21](../../src/main/java/com/beautyshop/model/DanhGia_Document.java#L21)

**toString()**. Kế thừa `Object.toString()`. Lớp không override hoặc sinh qua Lombok, không có logic riêng để ghép giá trị field.

**Phương thức nghiệp vụ khác**

Lớp không khai báo phương thức nghiệp vụ khác.

## Bảng và collection được thao tác trực tiếp

Các bảng sau chiếm 50 bảng mặc định và 1 bảng native tùy chọn. Các projection Java từ JDBC biểu diễn dữ liệu trả về của truy vấn. Các tên lớp chính thức nằm trong phần kiểm kê trên. [Chi tiết từng cột trong CSV](database_column_inventory.csv) · [PK và cơ chế cấp mã theo bảng](08_DATABASE_ID_GENERATION.md)

| Bảng | Đường truy cập chính |
|---|---|
| `gio_hang`, `chi_tiet_gio_hang`, `ghi_nhan_gop_gio_hang` | JDBC qua [GioHang_Repository](../../src/main/java/com/beautyshop/repository/GioHang_Repository.java#L70). |
| `don_hang`, `chi_tiet_don_hang`, `van_chuyen` | JDBC qua [DonHang_Repository](../../src/main/java/com/beautyshop/repository/DonHang_Repository.java#L37). |
| `lan_thanh_toan` | JDBC COD trong [DonHang_Repository](../../src/main/java/com/beautyshop/repository/DonHang_Repository.java#L237), MoMo trong [ThanhToanMomo_Repository](../../src/main/java/com/beautyshop/repository/ThanhToanMomo_Repository.java#L29). |
| `tam_giu_ton_kho`, `ghi_nhan_tru_kho_cod` | JDBC qua [TonKho_Repository](../../src/main/java/com/beautyshop/repository/TonKho_Repository.java#L29). |
| `phieu_giam_gia`, `thu_tu_phieu_giam_gia_ngay`, `yeu_cau_tao_phieu_giam_gia`, `pham_vi_phieu_san_pham`, `pham_vi_phieu_danh_muc`, `pham_vi_phieu_thuong_hieu`, `pham_vi_phieu_nguoi_dung`, `tam_giu_phieu_giam_gia` | JDBC qua [PhieuGiamGia_Repository](../../src/main/java/com/beautyshop/repository/PhieuGiamGia_Repository.java#L58), gồm SQL động cho bốn bảng phạm vi. |
| `danh_gia`, `san_pham_yeu_thich` | Bảng review SQL thuộc DDL lịch sử. Luồng review mới dùng MongoDB và đọc điều kiện mua từ [DanhGia_Repository](../../src/main/java/com/beautyshop/repository/DanhGia_Repository.java). Yêu thích ghi qua [YeuThich_Repository](../../src/main/java/com/beautyshop/repository/YeuThich_Repository.java#L59). |
| `yeu_cau_doi_tra`, `chi_tiet_doi_tra` | JDBC qua [DoiTra_Repository](../../src/main/java/com/beautyshop/repository/DoiTra_Repository.java#L40). |
| `thao_tac_doi_tra`, `kien_doi_tra`, `dong_nhan_doi_tra`, `ket_qua_kiem_doi_tra`, `nhap_kho_doi_tra`, `ket_thuc_doi_tra`, `nhat_ky_xu_ly_doi_tra` | JDBC qua [KiemDinhDoiTra_Service](../../src/main/java/com/beautyshop/service/KiemDinhDoiTra_Service.java#L87). |
| `bang_chung_doi_tra`, `so_hoan_tien` | [BangChungDoiTra_Service](../../src/main/java/com/beautyshop/service/BangChungDoiTra_Service.java#L52) lưu metadata tệp qua JDBC. [HoanTien_Repository](../../src/main/java/com/beautyshop/repository/HoanTien_Repository.java#L121) ghi sổ hoàn qua JDBC. |
| `cuoc_ho_tro`, `tin_ho_tro`, `doc_tin_ho_tro` | JDBC qua [HoTro_Service](../../src/main/java/com/beautyshop/service/HoTro_Service.java#L87). |
| `thu_trang_thai_tai_khoan`, `bao_luu_nhat_ky`, `luu_tru_oauth_v6` | [ThuTrangThaiTaiKhoan](../../src/main/java/com/beautyshop/service/ThuTrangThaiTaiKhoan.java#L56) ghi hàng đợi. [DonNhatKy_Service](../../src/main/java/com/beautyshop/service/DonNhatKy_Service.java#L16) đọc dấu bảo lưu. [V26](../../src/main/resources/db/migration/V26__luu_tru_va_bo_oauth_legacy.sql#L10) ghi snapshot OAuth. |
| `chien_dich_thong_bao`, `muc_tieu_thong_bao`, `thong_bao_nguoi_dung` | JDBC qua [ThongBaoKhuyenMai_Repository](../../src/main/java/com/beautyshop/repository/ThongBaoKhuyenMai_Repository.java#L38). |
| `tuy_chon_thu`, `lich_su_dong_y`, `chan_thu_quang_cao`, `thu_quang_cao`, `dieu_phoi_thu`, `lan_gui_quang_cao` | JDBC qua [ThuQuangCao_Service](../../src/main/java/com/beautyshop/service/ThuQuangCao_Service.java#L20) và [GuiThuQuangCao_Worker](../../src/main/java/com/beautyshop/service/GuiThuQuangCao_Worker.java#L53). |
| `tac_vu_sao_luu`, `nhat_ky_sao_luu`, `dieu_phoi_sao_luu` | JDBC qua [QuanLySaoLuu_Service](../../src/main/java/com/beautyshop/backup/QuanLySaoLuu_Service.java#L52). |
| `bai_viet_faq`, `chi_muc_tu_van_json`, `chi_muc_tu_van` | [V5 nạp FAQ](../../src/main/resources/db/migration/V5__nap_faq_beautyshop.sql), [TriThuc_Repository](../../src/main/java/com/beautyshop/repository/TriThuc_Repository.java#L13) đọc FAQ và [ChiMucVector_Repository](../../src/main/java/com/beautyshop/service/ChiMucVector_Repository.java#L82) ghi chỉ mục. |

Ngoài `DanhGia_Document`, [LichSuTuVan_Store](../../src/main/java/com/beautyshop/repository/LichSuTuVan_Store.java#L55) đọc và ghi ba collection bằng `org.bson.Document`, với `_id` do MongoDB/driver cấp khi chèn. `maCuoc` do Java cấp chuỗi hex từ `ObjectId`. Xem [kiểm kê trường BSON trong audit](01_DATABASE_AUDIT.md#mongodb).

| Collection | Cấu trúc ghi và kiểm soát ở repository |
|---|---|
| `cuoc_tu_van` | `maNguoiDung` là ID tài khoản, `maCuoc` là mã cuộc. Index UNIQUE trên cặp này. `schema=1`, `state`, `version`, `createdAt`, `last`, `workAt`; bổ sung `pending` và `maxEnd` theo vòng đời. Tạo với `CREATING`, chuyển `ACTIVE` sau khi tạo slot. [Tạo cuộc](../../src/main/java/com/beautyshop/repository/LichSuTuVan_Store.java#L83) |
| `luot_tu_van` | Cấp trước 32 slot với `seq=1..32`. UNIQUE `(maNguoiDung, maCuoc, seq)`, thêm UNIQUE có điều kiện trên `(maNguoiDung, maCuoc, key)` khi `key` là chuỗi. `q` và `a` chứa `text`, `at`, `end`, hạn 90 ngày theo từng mốc ghi. Câu hỏi 1–500, câu trả lời 1–4096 ký tự sau kiểm tra không blank. Sai trả enum `UNAVAILABLE`; cùng key với dữ liệu khác trả `CONFLICT`, khớp trả `REPLAY`. [Lưu lượt](../../src/main/java/com/beautyshop/repository/LichSuTuVan_Store.java#L122) |
| `bien_nhan_xoa` | Upsert theo `(maNguoiDung, maCuoc)`, ghi `deletedAt`, `schema=1`. Store kiểm tra index UNIQUE và TTL 45 ngày trên `deletedAt` trong DB ledger độc lập. Thiếu hoặc sai index khiến `IllegalStateException` với `History ledger indexes not verified`. [Kiểm tra ledger](../../src/main/java/com/beautyshop/repository/LichSuTuVan_Store.java#L69) · [Ghi biên nhận](../../src/main/java/com/beautyshop/repository/LichSuTuVan_Store.java#L217) |

## Ràng buộc nghiệp vụ theo nơi thực thi

### Tài khoản, địa chỉ và xác thực

| Thuộc tính và tầng | Hợp lệ / vi phạm / xử lý thực tế | Nguồn |
|---|---|---|
| Email đăng ký · DTO, Controller, Service, DB | Không blank, đúng `@Email`, tối đa 190 ký tự. Vi phạm nhận lần lượt “Vui lòng nhập email.”, “Email chưa hợp lệ.”, “Email tối đa 190 ký tự.” qua `BindingResult`. Setter form strip, service strip và lowercase `Locale.ROOT`. Nếu email đã tồn tại, controller báo “Email đã được sử dụng.”. DB giữ UNIQUE. | [DangKy_Form:7](../../src/main/java/com/beautyshop/dto/DangKy_Form.java#L7) · [TaiKhoan_Controller:55](../../src/main/java/com/beautyshop/controller/TaiKhoan_Controller.java#L55) · [NguoiDung_Service:41](../../src/main/java/com/beautyshop/service/NguoiDung_Service.java#L41) · [V1:14](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L14) |
| Họ tên và số điện thoại · DTO, Controller | Đăng ký và sửa hồ sơ yêu cầu họ tên không blank, tối đa 160, lỗi “Vui lòng nhập họ tên.” hoặc “Họ tên tối đa 160 ký tự.”. Form hồ sơ strip cả hai. Số điện thoại hồ sơ có thể null hoặc rỗng, hoặc 7–15 chữ số với dấu + tùy chọn. Chuỗi sai báo “Số điện thoại cần 7–15 chữ số, có thể bắt đầu bằng +.”. Controller thực thi `@Valid` trước ghi. | [DangKy_Form:12](../../src/main/java/com/beautyshop/dto/DangKy_Form.java#L12) · [HoSo_Form:8](../../src/main/java/com/beautyshop/dto/HoSo_Form.java#L8) · [TaiKhoan_Controller:232](../../src/main/java/com/beautyshop/controller/TaiKhoan_Controller.java#L232) |
| Tên người nhận, điện thoại, địa chỉ · DTO, Controller, giao diện | Form strip trước lưu. Ba trường đều không blank, tên tối đa 160, địa chỉ tối đa 600, số điện thoại theo mẫu dùng chung. Lỗi blank lần lượt “Vui lòng nhập tên người nhận.”, “Vui lòng nhập số điện thoại.”, “Vui lòng nhập địa chỉ giao hàng.”. Vượt độ dài nhận “Tên người nhận tối đa 160 ký tự.” hoặc “Địa chỉ tối đa 600 ký tự.”. Mẫu điện thoại dùng cùng thông báo với hồ sơ. HTML dùng `required` và `maxlength`; controller trả form nếu lỗi. | [DiaChiNguoiDung_Form:9](../../src/main/java/com/beautyshop/dto/DiaChiNguoiDung_Form.java#L9) · [Controller địa chỉ:46](../../src/main/java/com/beautyshop/controller/DiaChiNguoiDung_Controller.java#L46) · [HTML địa chỉ:12](../../src/main/resources/templates/auth/address-form.html#L12) |
| Chủ sở hữu, số địa chỉ, mặc định · Service, Repository | Tạo thêm khi có dưới 10 địa chỉ. Đủ 10 vẫn sửa được bản ghi thuộc chủ. Vượt giới hạn ném `DatGioiHanDiaChi` “Bạn đã lưu tối đa 10 địa chỉ. Hãy xóa một địa chỉ trước khi thêm.”. Không tìm thấy/chủ khác trả 404, tài khoản không phải Customer hoạt động nhận `AccessDeniedException` “Phiên Customer không còn quyền thay đổi địa chỉ.”. Service khóa tài khoản rồi cập nhật các cờ mặc định. Khi xóa mặc định chọn địa chỉ còn lại đầu theo ID nếu có. | [Service địa chỉ:20](../../src/main/java/com/beautyshop/service/DiaChiNguoiDung_Service.java#L20) · [Service địa chỉ:46](../../src/main/java/com/beautyshop/service/DiaChiNguoiDung_Service.java#L46) · [Test giới hạn và ghi đồng thời:458](../../src/test/java/com/beautyshop/integration/XacThuc_MariaDb_Test.java#L458) |
| Mật khẩu đăng ký · DTO, Controller | Không blank, dài 12–72 theo `@Size`, tối đa 72 byte UTF-8 theo `@AssertTrue`. Thông báo “Vui lòng nhập mật khẩu.”, “Mật khẩu phải có từ 12 đến 72 ký tự.”, “Mật khẩu quá dài. Hãy nhập mật khẩu ngắn hơn.”. Controller chỉ đi tiếp khi hợp lệ và băm mật khẩu trước lưu tạm. | [DangKy_Form:16](../../src/main/java/com/beautyshop/dto/DangKy_Form.java#L16) · [TaiKhoan_Controller:62](../../src/main/java/com/beautyshop/controller/TaiKhoan_Controller.java#L62) |
| Link và mật khẩu mới · Entity, Service, Repository | Token đầu vào phải khớp `[A-Za-z0-9_-]{43}`. Hạn 15 phút, chưa tiêu thụ và phiên bản khớp. Token sai/hết hạn trả `false` ở `datLai`. Mật khẩu mới cần khớp xác nhận, không blank, ít nhất 12 code point, tối đa 72 byte và khác mật khẩu hiện tại. Ném `MatKhauMoiKhongHopLe` “Mật khẩu cần từ 12 ký tự, tối đa 72 byte và khớp xác nhận.” hoặc “Hãy chọn mật khẩu mới khác mật khẩu hiện tại.”. | [YeuCauDatLaiMatKhau:32](../../src/main/java/com/beautyshop/model/YeuCauDatLaiMatKhau.java#L32) · [MatKhau_Service:168](../../src/main/java/com/beautyshop/service/MatKhau_Service.java#L168) · [MatKhau_Service:229](../../src/main/java/com/beautyshop/service/MatKhau_Service.java#L229) · [Test hết hạn:199](../../src/test/java/com/beautyshop/integration/XacThucDaPhuongThuc_MariaDb_Test.java#L199) |
| Provider, subject, liên kết · Security, Service, DB | Google yêu cầu đúng issuer và email verified, GitHub yêu cầu ID số dương 1–19 chữ số và email primary verified. Subject chung khớp `[A-Za-z0-9_.:-]{1,255}`, email có một dấu @ theo regex và dài ≤190. Sai dữ liệu qua `OAuth2AuthenticationException` với mã lỗi tại nhánh kiểm tra, gồm `invalid_google_identity`, `invalid_subject`, `invalid_provider_identity`. Tài khoản đã có email phải đăng nhập bằng phương thức hiện có để liên kết, nếu không service ném `AccessDeniedException` “Đăng nhập bằng phương thức hiện có rồi liên kết trong trang Bảo mật.”. DB kiểm CHECK provider và hai UNIQUE ghép. | [OAuth2NguoiDung_Service:42](../../src/main/java/com/beautyshop/security/OAuth2NguoiDung_Service.java#L42) · [DanhTinhOAuth_Service:35](../../src/main/java/com/beautyshop/service/DanhTinhOAuth_Service.java#L35) · [V7:12](../../src/main/resources/db/migration/V7__xac_thuc_da_phuong_thuc.sql#L12) |
| Hiệu lực tài khoản, vai trò và phiên bản · Entity, Service | Enum của Entity chỉ có `CUSTOMER`, `ADMIN`; constructor công khai chọn Customer active. Hạ active hoặc đổi mật khẩu tăng phiên bản. Đổi trạng thái quản trị áp dụng với Customer, lý do theo chiều thao tác. Sai vai trò đích ném `AccessDeniedException` “Chỉ được thay đổi trạng thái tài khoản khách hàng.”. Sai lý do trả 400 “Hãy chọn lý do phù hợp.”. | [NguoiDung:42](../../src/main/java/com/beautyshop/model/NguoiDung.java#L42) · [NguoiDung_Service:111](../../src/main/java/com/beautyshop/service/NguoiDung_Service.java#L111) · [LyDoTaiKhoan](../../src/main/java/com/beautyshop/service/LyDoTaiKhoan.java) |

### Catalog, giá, tồn kho và giao diện

| Thuộc tính và tầng | Hợp lệ / vi phạm / xử lý thực tế | Nguồn |
|---|---|---|
| Tên, slug, nội dung catalog · DTO, Service, DB | Tên không blank, tối đa 255 trên DTO, riêng danh mục/thương hiệu tối đa 160 sau strip. Thiếu tên báo “Vui lòng nhập tên.”, vượt hạn báo “Tên tối đa 255 ký tự.” hoặc “Tên tối đa 160 ký tự.”. Slug không blank, ≤190, khớp `[a-z0-9]+(?:-[a-z0-9]+)*`. Các lỗi lần lượt “Vui lòng nhập tên dùng trong đường dẫn.”, “Tên dùng trong đường dẫn tối đa 190 ký tự.”, “Dùng chữ thường không dấu, số và dấu gạch ngang.”. Mô tả/thành phần/hướng dẫn ≤16000, loại da ≤600, lỗi “Tối đa 16000 ký tự.” hoặc “Tối đa 600 ký tự.”. DB có UNIQUE slug từng bảng. | [Form catalog:50](../../src/main/java/com/beautyshop/dto/DanhMucSanPhamThuongHieu_Form.java#L50) · [Service catalog:100](../../src/main/java/com/beautyshop/service/DanhMucSanPhamThuongHieu_Service.java#L100) · [V1:28](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L28) |
| Danh mục, thương hiệu và trùng slug · Service, Controller | Sản phẩm phải chọn bản ghi hợp lệ. Sai lựa chọn trả lỗi field “Vui lòng chọn một mục hợp lệ.”. Controller chuyển vi phạm integrity khi ghi thành lỗi “Không thể lưu. Hãy kiểm tra tên dùng trong đường dẫn có bị trùng, hoặc danh mục và thương hiệu có vừa thay đổi hay không.”. HTML có `required` và giới hạn độ dài ở trường tương ứng. | [Service catalog:165](../../src/main/java/com/beautyshop/service/DanhMucSanPhamThuongHieu_Service.java#L165) · [Admin catalog:65](../../src/main/java/com/beautyshop/controller/admin/AdminDanhMucSanPhamThuongHieu_Controller.java#L65) · [HTML catalog:17](../../src/main/resources/templates/admin/catalog/form.html#L17) |
| Tên SKU, giá và tồn nhập · DTO, Entity, Service, DB | Tên SKU không blank và ≤200; lỗi “Vui lòng nhập tên biến thể.” hoặc “Tên tối đa 200 ký tự.”. Giá bắt buộc, ≥0, số nguyên VNĐ ≤15 chữ số, lỗi “Vui lòng nhập giá bán.”, “Giá bán phải từ 0 ₫.” hoặc “Giá bán phải là số nguyên VNĐ tối đa 15 chữ số.”. Tồn bắt buộc, ≥0; lỗi “Vui lòng nhập số lượng trong kho.” hoặc “Số lượng trong kho không được âm.”. Service chặn nhập tồn dưới hàng đang giữ với lỗi “Số lượng trong kho phải đủ cho số hàng đang giữ cho đơn hàng.”. Entity kiểm tra bất biến tồn bằng `InventoryRules.available`, DB kiểm bằng CHECK. | [Form SKU:9](../../src/main/java/com/beautyshop/dto/BienTheSanPham_Form.java#L9) · [Service SKU:92](../../src/main/java/com/beautyshop/service/BienTheSanPham_Service.java#L92) · [InventoryRules:7](../../src/main/java/com/beautyshop/inventory/InventoryRules.java#L7) · [V1:79](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L79) |
| SKU và mã nghiệp vụ · Service, Repository, Trigger, DB | Tạo SKU cần mã cha khớp `SP[0-9]{8}-[0-9]{5,}`. Thiếu/sai ghi lỗi “Sản phẩm chưa có mã nghiệp vụ hợp lệ. Hãy liên hệ quản trị hệ thống để kiểm tra dữ liệu.”. Service khóa sản phẩm và bỏ qua SKU đã có, DB UNIQUE. V15/V16 cũng khai báo UNIQUE cho mã nghiệp vụ. Cách cấp, điều kiện giữ mã và ví dụ nằm trong tài liệu ID. | [Service SKU:28](../../src/main/java/com/beautyshop/service/BienTheSanPham_Service.java#L28) · [Service SKU:82](../../src/main/java/com/beautyshop/service/BienTheSanPham_Service.java#L82) · [Test mã thiếu/trùng:282](../../src/test/java/com/beautyshop/integration/BienTheSanPham_MariaDb_Test.java#L282) · [Quy luật ID](08_DATABASE_ID_GENERATION.md#cách-tính-mã-hiển-thị-mã-voucher-và-sku) |
| Ảnh SKU, ảnh cha và cờ thay/xóa · JavaScript, Service | Chọn thay và xóa cùng lúc bị từ chối qua lỗi field “Chọn thay ảnh hoặc xóa ảnh hiện có.”. JavaScript chỉ nhận PNG/JPEG ≤2 MiB, chiều rộng và cao ≤2048 px, đọc được ảnh. Vi phạm gọi `setCustomValidity` với “Chọn ảnh PNG hoặc JPEG tối đa 2 MB.”, “Ảnh vượt quá 2048 × 2048 px.” hoặc “Nội dung tập tin không phải ảnh hợp lệ.”. Backend kiểm phần mở rộng, MIME, tên và nội dung. `IllegalArgumentException` của backend có thể là “Chỉ nhận ảnh PNG hoặc JPEG tối đa 2 MB.”, “Nội dung tập tin không phải ảnh hợp lệ.”, “Ảnh sai định dạng hoặc vượt quá 2048 × 2048 px.” hoặc “Không thể đọc ảnh đã chọn.”. Service đưa lỗi nội dung lên field ảnh. | [JavaScript:139](../../src/main/resources/static/js/app.js#L139) · [Service SKU:111](../../src/main/java/com/beautyshop/service/BienTheSanPham_Service.java#L111) · [Service catalog:123](../../src/main/java/com/beautyshop/service/DanhMucSanPhamThuongHieu_Service.java#L123) · [Service upload:53](../../src/main/java/com/beautyshop/service/AnhBienTheSanPham_Service.java#L53) |
| Cờ hoạt động catalog · Service, Repository | Khi tắt, service kiểm đơn liên quan dưới khóa. Nếu còn hơn 0 đơn cần xử lý, ném `ConDonDangXuLy` với mẫu “Không thể ngừng hoạt động vì còn ” + số đơn + “ đơn hàng liên quan đang xử lý.”. Đường cập nhật của Entity chỉ gán cờ. | [NgungHoatDongCatalog_Service:30](../../src/main/java/com/beautyshop/service/NgungHoatDongCatalog_Service.java#L30) · [DonHangCatalog_Repository](../../src/main/java/com/beautyshop/repository/DonHangCatalog_Repository.java) |

### Giỏ, đơn, voucher, review và hậu mãi

| Thuộc tính và tầng | Hợp lệ / vi phạm / xử lý thực tế | Nguồn |
|---|---|---|
| Số lượng giỏ, dòng đơn và giữ tồn · Giao diện, Service, DB | JavaScript giỏ dừng gửi nếu `checkValidity()` thất bại. Backend chấp nhận 0 để xóa dòng. Giá trị âm hoặc vượt lượng còn bán làm phát sinh `IllegalArgumentException` “Số lượng bạn nhập không hợp lệ hoặc vượt quá số hàng còn bán được.”. DDL có CHECK số lượng >0 cho dòng giỏ còn lưu, dòng đơn và giữ tồn. Checkout từ chối giỏ trống hoặc báo giá hết hạn/thay đổi, controller chuyển thông báo service thành lỗi form. | [cart.js:98](../../src/main/resources/static/js/cart.js#L98) · [GioHang_Service:70](../../src/main/java/com/beautyshop/service/GioHang_Service.java#L70) · [V1:101](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L101) · [DonHang_Service:100](../../src/main/java/com/beautyshop/service/DonHang_Service.java#L100) · [Checkout_Controller:117](../../src/main/java/com/beautyshop/controller/Checkout_Controller.java#L117) |
| Trạng thái đơn và quyền hủy · Enum, Policy, Service | Enum có `PENDING_PAYMENT`, `PENDING_CONFIRMATION`, `CONFIRMED`, `PACKING`, `SHIPPING`, `DELIVERED`, `CANCELLED`, `EXPIRED`. Policy cho đi đến `CANCELLED` từ ba trạng thái đầu. Ở `huyCustomer`, service kiểm chủ đơn, chỉ hủy COD `UNPAID` ở `PENDING_CONFIRMATION` hoặc `CONFIRMED`. Gọi lại cho COD đã hủy thì trả về. Nhánh khác ném `IllegalStateException` “Đơn hiện không thể hủy.”. Admin phải chuyển đúng bước; khi sai ném “Không thể chuyển đơn sang trạng thái đã chọn.”. Trạng thái ở DDL là VARCHAR. | [OrderStatus:3](../../src/main/java/com/beautyshop/order/OrderStatus.java#L3) · [OrderState_Policy:8](../../src/main/java/com/beautyshop/order/OrderState_Policy.java#L8) · [DonHang_Service:206](../../src/main/java/com/beautyshop/service/DonHang_Service.java#L206) · [Điều kiện hủy:253](../../src/main/java/com/beautyshop/service/DonHang_Service.java#L253) |
| Mã yêu cầu, giao dịch cổng và số tiền · Service, Repository, DB | MoMo tra attempt theo request ID, đối chiếu order ID, số tiền và định danh cổng. Nếu lệch, ném `IllegalArgumentException` “IPN không khớp lần thanh toán.”. Kết quả thành công thiếu mã giao dịch hợp lệ bị từ chối với “Thiếu mã giao dịch thành công.”. DDL kiểm số tiền ≥0, UNIQUE mã yêu cầu và UNIQUE ghép cổng với mã giao dịch. | [ThanhToanMomo_Service:63](../../src/main/java/com/beautyshop/service/ThanhToanMomo_Service.java#L63) · [ThanhToanMomo_Service:100](../../src/main/java/com/beautyshop/service/ThanhToanMomo_Service.java#L100) · [V1:191](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L191) |
| Voucher: loại, giá trị, slot và thời gian · DTO, Service, DB, HTML | Enum loại `FIXED/PERCENT`, slot `HANG/VAN_CHUYEN`. Form yêu cầu giá trị dương và tiền là số nguyên ≤15 chữ số. Vi phạm báo “Giá trị giảm phải lớn hơn 0.” hoặc “Nhập số nguyên tối đa 15 chữ số.”. Phần trăm ngoài 1..100 báo “Phần trăm giảm phải từ 1 đến 100.”. Timestamps form ISO date-time, giới hạn năm 1000–9999, kết thúc phải sau bắt đầu, vi phạm báo “Chọn năm từ 1000 đến 9999.” hoặc “Thời điểm kết thúc phải sau thời điểm bắt đầu.”. Hạn mức DB không âm và đủ tổng lượt đã dùng + đang giữ. | [PhieuGiamGia_Form:16](../../src/main/java/com/beautyshop/dto/PhieuGiamGia_Form.java#L16) · [PhieuGiamGia_Service:98](../../src/main/java/com/beautyshop/service/PhieuGiamGia_Service.java#L98) · [PhieuGiamGia_Service:203](../../src/main/java/com/beautyshop/service/PhieuGiamGia_Service.java#L203) · [V1:117](../../src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql#L117) · [HTML voucher:45](../../src/main/resources/templates/admin/voucher/form.html#L45) |
| Voucher: mã, phạm vi và hạn mức khi áp · Service, Repository, Controller | Chuẩn mã bằng strip và uppercase. Áp mã cần active, trong cửa sổ hiệu lực và còn lượt, khớp slot/khách/dòng hàng, đủ tạm tính tối thiểu. Với phí ship dương, cùng một mã nhập vào cả hai ô gây `MaVanChuyenKhongHopLe` “Mỗi mã chỉ được dùng ở một ô.”. Sai slot/khách, hết lượt cá nhân, không đủ ngưỡng lần lượt ném `IllegalArgumentException` “Mã không áp dụng cho khách hàng hoặc loại ưu đãi này.”, “Đã hết lượt mã giảm giá dành cho bạn.”, “Tiền hàng chưa đạt mức tối thiểu để dùng mã giảm giá này.”. Repository phân loại mã tắt, chưa đến hạn, hết hạn và hết lượt toàn cục. | [PhieuGiamGia_Service:219](../../src/main/java/com/beautyshop/service/PhieuGiamGia_Service.java#L219) · [PhieuGiamGia_Service:245](../../src/main/java/com/beautyshop/service/PhieuGiamGia_Service.java#L245) · [PhieuGiamGia_Repository:146](../../src/main/java/com/beautyshop/repository/PhieuGiamGia_Repository.java#L146) · [Checkout_Controller:73](../../src/main/java/com/beautyshop/controller/Checkout_Controller.java#L73) |
| Review: số sao, nội dung, sở hữu và duyệt · DTO, Service, MongoDB | Số sao bắt buộc 1..5, nội dung tùy chọn ≤1.000. DTO báo “Vui lòng chọn số sao.”, “Số sao phải từ 1 đến 5.”, “Nội dung tối đa 1.000 ký tự.”. Service chuẩn hóa null thành chuỗi rỗng hoặc strip và ném `IllegalArgumentException` với hai thông báo phạm vi khi sai. Sai chủ/không có dòng trả 404. Đơn chưa giao trả 409 “Chỉ đánh giá đơn đã giao.”. Trùng dòng trả 409 “Mục đã được đánh giá.”. Duyệt cần phiên bản khớp, nếu đã thay đổi ném `IllegalStateException` “Đánh giá đã thay đổi. Vui lòng kiểm tra lại.”. | [DanhGia_Form:9](../../src/main/java/com/beautyshop/dto/DanhGia_Form.java#L9) · [SauMua_Service:173](../../src/main/java/com/beautyshop/service/SauMua_Service.java#L173) · [Mongo unique/upsert:120](../../src/main/java/com/beautyshop/repository/MongoDanhGia_Store.java#L120) · [Test luồng review:33](../../src/test/java/com/beautyshop/integration/SauMua_MariaDb_Test.java#L33) |
| Đổi trả: loại, hạn, số lượng · DTO, Service, Repository, DDL | Form yêu cầu lý do không blank, ≤2.000 ký tự, lỗi “Vui lòng nhập lý do đổi trả.” hoặc “Lý do tối đa 2.000 ký tự.”. Hạn theo đơn đã giao trong 7 ngày, quá hạn trả 409 “Đơn chỉ được yêu cầu đổi trả trong 7 ngày sau giao.”. Mỗi số lượng chọn không vượt phần còn lại: sai ném `IllegalArgumentException` “Số lượng hoặc mặt hàng đổi trả không hợp lệ.”, không chọn mặt hàng báo “Chọn ít nhất một mặt hàng để đổi trả.”. Loại mới `DOI_HANG` hoặc `TRA_TOAN_BO`; thiếu loại báo “Vui lòng chọn loại yêu cầu.”. Trả toàn bộ cần đủ từng dòng, sai báo “Trả toàn bộ cần đủ số lượng của từng mặt hàng trong đơn.”. DB cho phép NULL ở dữ liệu trước V21. | [DoiTra_Form:9](../../src/main/java/com/beautyshop/dto/DoiTra_Form.java#L9) · [SauMua_Service:232](../../src/main/java/com/beautyshop/service/SauMua_Service.java#L232) · [DoiTra_Repository](../../src/main/java/com/beautyshop/repository/DoiTra_Repository.java) · [V21:1](../../src/main/resources/db/migration/V21__loai_yeu_cau_doi_tra.sql#L1) |
| Kiểm định đổi trả và hoàn tiền · Service, DDL | Kiểm định kiểm tổng phân loại, checklist và số nhận thực. Có phần đủ bán mà thiếu checklist nhận “Cần xác nhận đầy đủ checklist cho phần đủ bán.”. Nhận vượt phần còn lại báo “Lượng nhận vượt phần đã duyệt còn lại.”. Hoàn tiền kiểm attempt và khóa chống lặp. Attempt đã có yêu cầu trả 409 “Lần thanh toán đã có yêu cầu hoàn. Hãy kiểm tra yêu cầu hiện có.”. Đối soát COD chỉ chấp nhận đúng một chứng từ độc lập cuối, khớp VND, người nhận, số tiền và mốc thực chi. Sai đối soát trả `false` và ghi lý do audit theo nhánh. V12–V13 áp dụng CHECK, khóa và UNIQUE chứng từ. | [KiemDinhDoiTra_Service:40](../../src/main/java/com/beautyshop/service/KiemDinhDoiTra_Service.java#L40) · [KiemDinhDoiTra_Service:223](../../src/main/java/com/beautyshop/service/KiemDinhDoiTra_Service.java#L223) · [HoanTien_Service:80](../../src/main/java/com/beautyshop/service/HoanTien_Service.java#L80) · [HoanTien_Service:137](../../src/main/java/com/beautyshop/service/HoanTien_Service.java#L137) · [V13:1](../../src/main/resources/db/migration/V13__chung_tu_hoan_cod.sql#L1) |
| Tệp chứng cứ đổi trả · Service, DB | Chủ hồ sơ được thêm tệp khi `PENDING` hoặc `NEED_INFO`, sai ném `IllegalArgumentException` “Hồ sơ hiện không nhận thêm bằng chứng.”. Giới hạn 3 ảnh ≤2 MiB/ảnh và 1 video theo dung lượng cấu hình. Vi phạm ném “Mỗi hồ sơ nhận tối đa 3 ảnh (2 MB/ảnh) và 1 video trong giới hạn cấu hình.”. Nội dung đầu tệp và phần mở rộng phải khớp, sai ném “Nội dung tệp và phần mở rộng phải khớp JPG, PNG, WebP, MP4 hoặc WebM.”. | [BangChungDoiTra_Service:38](../../src/main/java/com/beautyshop/service/BangChungDoiTra_Service.java#L38) · [Kiểm định dạng:80](../../src/main/java/com/beautyshop/service/BangChungDoiTra_Service.java#L80) |
| Tin hỗ trợ và quảng cáo · DTO, Service, DB | Tin hỗ trợ phải không blank và ≤1.000 trước khi strip để ghi. Sai trả `ResponseStatusException(BAD_REQUEST)` không có lý do tùy chỉnh. Service tra tin đã ghi theo khóa chống lặp. Tin mới khi người gửi đã có 15 tin trong phút vừa qua trả 429. Form quảng cáo giới hạn tiêu đề ≤120, nội dung ≤2.000, cả hai không blank. Khi dùng kênh khác WEB và không chọn voucher, khoảng hiệu lực phải có đủ đầu/cuối, cuối sau đầu và sau thời điểm Việt Nam hiện tại. Sai ném `IllegalArgumentException` “Chọn khoảng hiệu lực khuyến mãi hợp lệ theo giờ Việt Nam.”. | [HoTro_Service:87](../../src/main/java/com/beautyshop/service/HoTro_Service.java#L87) · [V23:17](../../src/main/resources/db/migration/V23__tro_chuyen_ho_tro.sql#L17) · [ThongBaoKhuyenMai_Form:8](../../src/main/java/com/beautyshop/dto/ThongBaoKhuyenMai_Form.java#L8) · [ThongBaoKhuyenMai_Service:48](../../src/main/java/com/beautyshop/service/ThongBaoKhuyenMai_Service.java#L48) |

### Bằng chứng kiểm thử và giới hạn

- Các test được đọc để đối chiếu chủ đích và giá trị biên. Có mã thử cấp mã qua nửa đêm, rollback và nhiều kết nối, kiểm SKU đồng thời và giữ tồn, mã voucher theo ngày, nâng cấp OAuth, địa chỉ mặc định và quyền sở hữu review. [MaNghiepVu_MariaDb_Test:28](../../src/test/java/com/beautyshop/integration/MaNghiepVu_MariaDb_Test.java#L28) · [BienTheSanPham_MariaDb_Test:255](../../src/test/java/com/beautyshop/integration/BienTheSanPham_MariaDb_Test.java#L255) · [PhieuGiamGia_MariaDb_Test:291](../../src/test/java/com/beautyshop/integration/PhieuGiamGia_MariaDb_Test.java#L291) · [XacThucMigration_MariaDb_Test:15](../../src/test/java/com/beautyshop/integration/XacThucMigration_MariaDb_Test.java#L15) · [SauMua_MongoDanhGia_Test:29](../../src/test/java/com/beautyshop/integration/SauMua_MongoDanhGia_Test.java#L29)
- Kiểm tra cấu trúc đã khớp 386 cặp bảng–cột với SQL, 60 bảng giữa CSV và audit, cùng 51 bảng thao tác trực tiếp. Đối chiếu cây cú pháp Java và định dạng Markdown khớp 11 bảng OOAD, 86 khai báo thuộc tính gồm 2 hằng, 69 getter, 15 setter, 17 constructor gồm 2 mặc định do Java cung cấp, và 27 phương thức nghiệp vụ hoặc nội bộ được khai báo.
- Đã khảo sát toàn bộ khai báo của 11 lớp. Chưa chạy ứng dụng hoặc kiểm tra dữ liệu thực tế. Các tài liệu dựa vào phân tích tĩnh, gồm kiểu BSON của đường ghi, cơ chế binding và thông báo cố định có mặt trong source. Thông báo mặc định của MariaDB, của framework hoặc của các ngoại lệ Java phát sinh ngầm phụ thuộc môi trường chạy. Bộ kiểm kê và xác minh trong `docs/audit/tools` thuộc audit ban đầu. Đợt này bổ sung hỗ trợ đọc kiểu JSON và `DROP COLUMN` khi đối chiếu CSV với DDL V26/V25.
