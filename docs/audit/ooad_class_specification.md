# Bảng đặc tả thiết kế lớp BeautyShop

Mốc source ứng dụng `444e429` trên `main`, HEAD đầu đợt `626c413`. Có một bảng cho mỗi lớp Java lưu trữ đã khảo sát. Các thuộc tính ánh xạ từ lớp cha và getter kế thừa được đánh dấu trong đặc tả của lớp con. [Kiểm kê chi tiết, chữ ký và nguồn](ooad_class_inventory.md#kiểm-kê-theo-lớp)

Trong nhóm thuộc tính, mỗi gạch đầu dòng cho biết một ràng buộc. Nhãn DB, Entity, Form/Service hoặc MongoDB cho biết nơi thực thi. Trong nhóm phương thức, ô kiểm tra được để trống khi accessor chỉ đọc hoặc gán trực tiếp. Nhóm `toString()` ghi tình trạng kế thừa từ `Object` ở cả 11 lớp.

## NguoiDung

| STT | Công việc | Kiểu dữ liệu | Ràng buộc | Ghi chú |
|---|---|---|---|---|
| **1** | **Khai báo thuộc tính** |  |  |  |
| 1.1 | `maNguoiDung` | `Long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] `PRIMARY KEY`<br>- [DB] `AUTO_INCREMENT` | `private`. Khóa kỹ thuật tài khoản. MariaDB tự tăng, JPA IDENTITY. |
| 1.2 | `maHienThi` | `String` | - [DB] `VARCHAR(40)`<br>- [DB] `NULL`<br>- [DB] UNIQUE khi có giá trị, Admin nhận NULL.<br>- [Trigger] `KH` + `ddMMyyyy` + `-` + hậu tố ≥5 chữ số, sequence riêng tăng 1 xuyên ngày. | `private`. Mã tra cứu Customer. Chỉ đọc qua JPA (`insertable=false, updatable=false`), lớp không có getter công khai cho trường này. V16 chỉ cấp lúc INSERT Customer, `thu_tu_kh` + `ngay_tao` UTC đổi sang UTC+7, giữ mã ở UPDATE, ví dụ `KH02122026-00001`. |
| 1.3 | `email` | `String` | - [DB] `VARCHAR(190)`<br>- [DB] `NOT NULL`<br>- [DB] UNIQUE.<br>- [Form đăng ký] Không blank, đúng định dạng email, ≤190 ký tự. | `private`. Email đăng nhập. Luồng đăng ký chuẩn hóa strip và lowercase trước lưu. |
| 1.4 | `matKhauBam` | `String` | - [DB] `VARCHAR(255)`<br>- [DB] `NULL` | `private`. Hash BCrypt của mật khẩu, V7 cho phép NULL cho tài khoản dùng OAuth. Đổi qua `doiMatKhau`. |
| 1.5 | `hoTen` | `String` | - [DB] `VARCHAR(160)`<br>- [DB] `NOT NULL`<br>- [Form] Không blank và ≤160 ký tự trong đăng ký/hồ sơ. | `private`. Tên hồ sơ và tên người dùng, sửa qua `capNhatHoSo`. |
| 1.6 | `soDienThoai` | `String` | - [DB] `VARCHAR(30)`<br>- [DB] `NULL`<br>- [Form hồ sơ] Null/rỗng hoặc 7–15 chữ số, có thể có dấu + ở đầu. | `private`. Điện thoại liên hệ hồ sơ, sửa qua `capNhatHoSo`. |
| 1.7 | `vaiTro` | `VaiTro` | - [DB] `VARCHAR(20)`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT 'CUSTOMER'`<br>- [Java enum] `CUSTOMER`, `ADMIN`. | `private`. Java `@Enumerated(STRING)`. DB dùng VARCHAR, constructor công khai chọn `CUSTOMER`. |
| 1.8 | `kichHoat` | `boolean` | - [DB] `BOOLEAN`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT TRUE` | `private`. Cho phép sử dụng tài khoản. Constructor công khai đặt true. Sửa qua `datKichHoat`, khi hạ trạng thái, tăng phiên bản phiên. |
| 1.9 | `phienBanXacThuc` | `long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT 0` | `private`. Bộ đếm phiên, Java khởi tạo 0. Tăng khi thu hồi, đổi mật khẩu hoặc active → inactive. |
| 1.10 | `ngayXacMinhEmail` | `LocalDateTime` | - [DB] `DATETIME(6)`<br>- [DB] `NULL` | `private`. Thời điểm xác minh. `xacNhanEmail` chỉ gán khi trường đang null. Trường lưu `DATETIME(6)` theo UTC qua đường gọi. |
| **2** | **Viết các phương thức getter, setter** |  |  | Lớp không có setter kiểu JavaBean. |
| 2.1 | `getMaNguoiDung()` | `Long` |  |  |
| 2.2 | `getEmail()` | `String` |  |  |
| 2.3 | `getMatKhauBam()` | `String` |  |  |
| 2.4 | `getHoTen()` | `String` |  |  |
| 2.5 | `getSoDienThoai()` | `String` |  |  |
| 2.6 | `getVaiTro()` | `VaiTro` |  |  |
| 2.7 | `isKichHoat()` | `boolean` |  |  |
| 2.8 | `getPhienBanXacThuc()` | `long` |  |  |
| 2.9 | `getNgayXacMinhEmail()` | `LocalDateTime` |  |  |
| **3** | **Viết các constructor** |  |  |  |
| 3.1 | `protected NguoiDung()` |  | Mặc định khai báo | Thân rỗng phục vụ JPA. |
| 3.2 | `public NguoiDung(String email, String matKhauBam, String hoTen)` |  | Một phần | Gán `email`, `matKhauBam`, `hoTen` trực tiếp, đặt `CUSTOMER` và active `true`. |
| **4** | **Viết phương thức toString()** |  |  |  |
| 4.1 | `toString()` | `String` |  | Kế thừa Object.toString(), không có chuỗi dựng riêng từ các thuộc tính. |

## DiaChiNguoiDung

| STT | Công việc | Kiểu dữ liệu | Ràng buộc | Ghi chú |
|---|---|---|---|---|
| **1** | **Khai báo thuộc tính** |  |  |  |
| 1.1 | `maDiaChi` | `Long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] `PRIMARY KEY`<br>- [DB] `AUTO_INCREMENT` | `private`. ID kỹ thuật MariaDB tự tăng, JPA IDENTITY. |
| 1.2 | `nguoiDung` | `NguoiDung` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] FK `nguoi_dung.ma_nguoi_dung`. | `private`. Chủ địa chỉ, `@ManyToOne(fetch=LAZY, optional=false)`, gán trong constructor. |
| 1.3 | `tenNguoiNhan` | `String` | - [DB] `VARCHAR(160)`<br>- [DB] `NOT NULL`<br>- [Form] Không blank và ≤160 ký tự. | `private`. Tên giao nhận, cập nhật qua `capNhat`. |
| 1.4 | `soDienThoai` | `String` | - [DB] `VARCHAR(30)`<br>- [DB] `NOT NULL`<br>- [Form] Không blank, 7–15 chữ số và dấu + tùy chọn. | `private`. Điện thoại giao nhận, cập nhật qua `capNhat`. |
| 1.5 | `diaChiChiTiet` | `String` | - [DB] `VARCHAR(600)`<br>- [DB] `NOT NULL`<br>- [Form] Không blank và ≤600 ký tự. | `private`. Địa chỉ đầy đủ, cập nhật qua `capNhat`. |
| 1.6 | `laMacDinh` | `boolean` | - [DB] `BOOLEAN`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT FALSE` | `private`. Cờ địa chỉ mặc định của một tài khoản. Service điều phối chọn mặc định dưới khóa tài khoản. |
| **2** | **Viết các phương thức getter, setter** |  |  | Lớp không có setter kiểu JavaBean. |
| 2.1 | `getMaDiaChi()` | `Long` |  |  |
| 2.2 | `getTenNguoiNhan()` | `String` |  |  |
| 2.3 | `getSoDienThoai()` | `String` |  |  |
| 2.4 | `getDiaChiChiTiet()` | `String` |  |  |
| 2.5 | `isLaMacDinh()` | `boolean` |  |  |
| **3** | **Viết các constructor** |  |  |  |
| 3.1 | `protected DiaChiNguoiDung()` |  | Mặc định khai báo | Thân rỗng phục vụ JPA. |
| 3.2 | `public DiaChiNguoiDung(NguoiDung nguoiDung)` |  | Một phần | Chỉ gán chủ địa chỉ, không validate. |
| **4** | **Viết phương thức toString()** |  |  |  |
| 4.1 | `toString()` | `String` |  | Kế thừa Object.toString(), không có chuỗi dựng riêng từ các thuộc tính. |

## DanhTinhOAuth

| STT | Công việc | Kiểu dữ liệu | Ràng buộc | Ghi chú |
|---|---|---|---|---|
| **1** | **Khai báo thuộc tính** |  |  |  |
| 1.1 | `maDanhTinh` | `Long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] `PRIMARY KEY`<br>- [DB] `AUTO_INCREMENT` | `private`. ID kỹ thuật của liên kết, JPA IDENTITY. |
| 1.2 | `nguoiDung` | `NguoiDung` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] FK `nguoi_dung.ma_nguoi_dung`, UNIQUE ghép (`ma_nguoi_dung`, `nha_cung_cap`). | `private`. Tài khoản liên kết, `@ManyToOne(fetch=LAZY, optional=false)`. |
| 1.3 | `nhaCungCap` | `String` | - [DB] `VARCHAR(20)`<br>- [DB] `CHARACTER SET ascii COLLATE ascii_bin`<br>- [DB] `NOT NULL`<br>- [DB] CHECK `google` hoặc `github`.<br>- [DB] UNIQUE ghép (`nha_cung_cap`, `ma_dinh_danh_nha_cung_cap`) và (`ma_nguoi_dung`, `nha_cung_cap`). | `private`. Provider OAuth. SQL dùng ASCII, collation `ascii_bin`. |
| 1.4 | `maDinhDanhNhaCungCap` | `String` | - [DB] `VARCHAR(255)`<br>- [DB] `CHARACTER SET ascii COLLATE ascii_bin`<br>- [DB] `NOT NULL`<br>- [DB] UNIQUE cùng provider.<br>- [Security] Subject chung khớp `[A-Za-z0-9_.:-]{1,255}`, GitHub kiểm ID số trước. | `private`. Subject do provider cung cấp. SQL dùng ASCII, `ascii_bin`. |
| 1.5 | `ngayLienKet` | `LocalDateTime` | - [DB] `DATETIME(6)`<br>- [DB] `NULL` | `private`. Mốc liên kết từ constructor, có thể null ở dữ liệu backfill V7. |
| **2** | **Viết các phương thức getter, setter** |  |  | Lớp không có setter kiểu JavaBean. |
| 2.1 | `getNguoiDung()` | `NguoiDung` |  |  |
| 2.2 | `getNhaCungCap()` | `String` |  |  |
| **3** | **Viết các constructor** |  |  |  |
| 3.1 | `protected DanhTinhOAuth()` |  | Mặc định khai báo | Thân rỗng phục vụ JPA. |
| 3.2 | `public DanhTinhOAuth(NguoiDung nguoiDung, String nhaCungCap, String subject, LocalDateTime thoiDiem)` |  | Một phần | Gán owner, provider, subject, thời điểm. không validate. |
| **4** | **Viết phương thức toString()** |  |  |  |
| 4.1 | `toString()` | `String` |  | Kế thừa Object.toString(), không có chuỗi dựng riêng từ các thuộc tính. |

## YeuCauDatLaiMatKhau

| STT | Công việc | Kiểu dữ liệu | Ràng buộc | Ghi chú |
|---|---|---|---|---|
| **1** | **Khai báo thuộc tính** |  |  |  |
| 1.1 | `maYeuCau` | `Long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] `PRIMARY KEY`<br>- [DB] `AUTO_INCREMENT` | `private`. Khóa kỹ thuật tự tăng, JPA IDENTITY. Field `Long`, getter trả `long`. |
| 1.2 | `nguoiDung` | `NguoiDung` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] FK `nguoi_dung.ma_nguoi_dung`. | `private`. Chủ của yêu cầu, `@ManyToOne(fetch=LAZY, optional=false)`. |
| 1.3 | `tokenBam` | `byte[]` | - [DB] `BINARY(32)`<br>- [DB] `NOT NULL`<br>- [DB] UNIQUE, `BINARY(32)`. | `private`. SHA-256 dạng 32 byte do service cung cấp. Lưu hash, không có getter/setter. |
| 1.4 | `ngayTao` | `LocalDateTime` | - [DB] `DATETIME(6)`<br>- [DB] `NOT NULL` | `private`. Mốc UTC tạo yêu cầu truyền vào constructor. |
| 1.5 | `hetHanLuc` | `LocalDateTime` | - [DB] `DATETIME(6)`<br>- [DB] `NOT NULL`<br>- [Entity] Khi dùng link, `now` phải trước mốc này. | `private`. Phát sinh trong constructor từ `now.plusMinutes(15)`. Repository có thể vô hiệu hóa link bằng cập nhật mốc. |
| 1.6 | `daSuDungLuc` | `LocalDateTime` | - [DB] `DATETIME(6)`<br>- [DB] `NULL` | `private`. Mốc tiêu thụ, null nếu chưa dùng. Gán qua `tieuThu`. |
| 1.7 | `nguonYeuCau` | `String` | - [DB] `VARCHAR(20)`<br>- [DB] `NOT NULL`<br>- [Service ghi] `SELF` hoặc `ADMIN`, DDL lưu VARCHAR. | `private`. Nguồn của luồng tạo yêu cầu. |
| 1.8 | `phienBanXacThuc` | `long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [Entity] Phiên bản hiện tại phải khớp khi dùng link. | `private`. Snapshot phiên bản tại thời điểm tạo, lấy từ `user.getPhienBanXacThuc()`. |
| 1.9 | `correlationId` | `String` | - [DB] `CHAR(36)`<br>- [DB] `NOT NULL` | `private`. UUID dạng chuỗi do service cấp và truyền vào. Dùng nối nhật ký luồng. |
| **2** | **Viết các phương thức getter, setter** |  |  | Lớp không có setter kiểu JavaBean. |
| 2.1 | `getMaYeuCau()` | `long` |  | Unbox `Long` thành `long`, gọi khi ID chưa được gán/null có thể phát sinh `NullPointerException`, không có thông báo tùy chỉnh. |
| 2.2 | `getCorrelationId()` | `String` |  |  |
| **3** | **Viết các constructor** |  |  |  |
| 3.1 | `protected YeuCauDatLaiMatKhau()` |  | Mặc định khai báo | Thân rỗng phục vụ JPA. |
| 3.2 | `public YeuCauDatLaiMatKhau(NguoiDung user, byte[] hash, LocalDateTime now, String source, String correlation)` |  | Một phần | Lưu user, hash, now, source và correlation. tính hạn +15 phút, chụp phiên bản user. `now`/`user` null có thể gây `NullPointerException` do dereference. `plusMinutes` có thể phát sinh lỗi nếu mốc vượt miền của Java. không có thông báo riêng của lớp. |
| **4** | **Viết phương thức toString()** |  |  |  |
| 4.1 | `toString()` | `String` |  | Kế thừa Object.toString(), không có chuỗi dựng riêng từ các thuộc tính. |

## NhatKyQuanTri

| STT | Công việc | Kiểu dữ liệu | Ràng buộc | Ghi chú |
|---|---|---|---|---|
| **1** | **Khai báo thuộc tính** |  |  |  |
| 1.1 | `maNhatKy` | `Long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] `PRIMARY KEY`<br>- [DB] `AUTO_INCREMENT` | `private`. PK kỹ thuật tự tăng, JPA IDENTITY. |
| 1.2 | `maNguoiThucHien` | `Long` | - [DB] `BIGINT`<br>- [DB] `NULL` | `private`. ID tài khoản tác nhân khi có. SQL cho phép NULL và không khai báo FK. |
| 1.3 | `vaiTroNguoiThucHien` | `String` | - [DB] `VARCHAR(20)`<br>- [DB] `NOT NULL` | `private`. Nhãn vai trò tác nhân. Ví dụ luồng auth ghi `CUSTOMER`, `ADMIN`, `ANONYMOUS`, `SYSTEM`, SQL VARCHAR. |
| 1.4 | `hanhDong` | `String` | - [DB] `VARCHAR(60)`<br>- [DB] `NOT NULL`<br>- [DB] UNIQUE ghép (`correlation_id`, `hanh_dong`). | `private`. Tên sự kiện. Service quản trị lấy `HanhDong.name()`, writer xác thực/hoàn tiền còn dùng các literal theo luồng. |
| 1.5 | `loaiDoiTuong` | `String` | - [DB] `VARCHAR(30)`<br>- [DB] `NOT NULL` | `private`. Loại đối tượng được audit, ví dụ `ACCOUNT` hoặc `ORDER` trong writer. |
| 1.6 | `maDoiTuong` | `long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL` | `private`. ID số của đối tượng theo `loaiDoiTuong`, không có FK đa hình. |
| 1.7 | `thoiGian` | `LocalDateTime` | - [DB] `DATETIME(6)`<br>- [DB] `NOT NULL` | `private`. Constructor tạo `LocalDateTime.now(ZoneOffset.UTC)`. Writer JDBC dùng UTC_TIMESTAMP(6). |
| 1.8 | `ketQua` | `String` | - [DB] `VARCHAR(20)`<br>- [DB] `NOT NULL` | `private`. Kết quả audit. `SuKienQuanTri_Service` dùng `SUCCESS`/`FAILED`, Type SQL VARCHAR không có CHECK set kết quả. |
| 1.9 | `lyDo` | `String` | - [DB] `VARCHAR(40)`<br>- [DB] `NULL` | `private`. Lý do tùy chọn, ví dụ `ROLLBACK` trong writer quản trị. |
| 1.10 | `correlationId` | `String` | - [DB] `CHAR(36)`<br>- [DB] `NOT NULL`<br>- [DB] UNIQUE ghép (`correlation_id`, `hanh_dong`). | `private`. Mã nối các sự kiện. Writer quản trị dùng UUID (cấp mới hoặc nhận vào), constructor lưu chuỗi nguyên giá trị. |
| **2** | **Viết các phương thức getter, setter** |  |  | Lớp không khai báo. |
| **3** | **Viết các constructor** |  |  |  |
| 3.1 | `protected NhatKyQuanTri()` |  | Mặc định khai báo | Thân rỗng phục vụ JPA. |
| 3.2 | `public NhatKyQuanTri(Long actor, String role, String action, String targetType, long target, String result, String reason, String correlation)` |  | Một phần | Gán 8 tham số, tự lấy thời gian UTC. không validate. |
| **4** | **Viết phương thức toString()** |  |  |  |
| 4.1 | `toString()` | `String` |  | Kế thừa Object.toString(), không có chuỗi dựng riêng từ các thuộc tính. |

## MucDanhMucSanPhamThuongHieu

| STT | Công việc | Kiểu dữ liệu | Ràng buộc | Ghi chú |
|---|---|---|---|---|
| **1** | **Khai báo thuộc tính** |  |  |  |
| 1.1 | `maHienThi` | `String` | - [DB] `VARCHAR(40)`<br>- [DB] `NULL`<br>- [DB] UNIQUE khi có giá trị tại từng bảng.<br>- [Trigger] Mốc ngày UTC+7, `DM`/`TH` lấy giờ ghi, `SP` lấy `ngay_tao`, `ddMMyyyy`, hậu tố ≥5 chữ số tăng 1 qua ngày. | `private`. Chỉ đọc qua JPA. V15 cấp ở mỗi INSERT bằng sequence riêng của bảng (`thu_tu_dm`, `thu_tu_th`, `thu_tu_sp`), không cấp lại khi UPDATE. Mã SP trong dữ liệu cũ thiếu mã được cấp bù một lần ở V20. Ví dụ `DM02122026-00001`, `TH02122026-00001`, `SP02122026-00001`. |
| 1.2 | `duongDan` | `String` | - [DB] `VARCHAR(190)`<br>- [DB] `NOT NULL`<br>- [DB] UNIQUE theo từng bảng.<br>- [Form] Không blank, ≤190, khớp `[a-z0-9]+(?:-[a-z0-9]+)*`. | `private`. Slug dùng trên URL. `update(form)` lấy slug đã bind. |
| 1.3 | `dangHoatDong` | `boolean` | - [DB] `BOOLEAN`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT TRUE` | `private`. Cờ hiển thị. Java mặc định false trước khi điền, default DB là TRUE khi bỏ cột trong SQL. |
| **2** | **Viết các phương thức getter, setter** |  |  | Lớp không có setter kiểu JavaBean. |
| 2.1 | `getMa()` | `Long` |  | Abstract. |
| 2.2 | `getTen()` | `String` |  | Abstract. |
| 2.3 | `getMaHienThi()` | `String` |  |  |
| 2.4 | `getDuongDan()` | `String` |  |  |
| 2.5 | `isDangHoatDong()` | `boolean` |  |  |
| **3** | **Viết các constructor** |  |  |  |
| 3.1 | `public MucDanhMucSanPhamThuongHieu()` |  | Mặc định do Java cung cấp | Lớp abstract, gọi constructor Object. |
| **4** | **Viết phương thức toString()** |  |  |  |
| 4.1 | `toString()` | `String` |  | Kế thừa Object.toString(), không có chuỗi dựng riêng từ các thuộc tính. |

## DanhMuc

| STT | Công việc | Kiểu dữ liệu | Ràng buộc | Ghi chú |
|---|---|---|---|---|
| **1** | **Khai báo thuộc tính** |  |  |  |
| 1.1 | `maDanhMuc` | `Long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] `PRIMARY KEY`<br>- [DB] `AUTO_INCREMENT` | `private`. Khóa kỹ thuật, JPA IDENTITY. `getMa()` trả cùng ID. |
| 1.2 | `tenDanhMuc` | `String` | - [DB] `VARCHAR(160)`<br>- [DB] `NOT NULL`<br>- [Form/Service] Không blank, sau strip, tối đa 160 ký tự. | `private`. Tên danh mục, được gán qua `ganTen`. |
| 1.3 | `maHienThi` | `String` | - [DB] `VARCHAR(40)`<br>- [DB] `NULL`<br>- [DB] UNIQUE khi có giá trị tại từng bảng.<br>- [Trigger] Mốc ngày UTC+7, `DM`/`TH` lấy giờ ghi, `SP` lấy `ngay_tao`, `ddMMyyyy`, hậu tố ≥5 chữ số tăng 1 qua ngày. | `private`. Ánh xạ từ `MucDanhMucSanPhamThuongHieu`. Chỉ đọc qua JPA. V15 cấp ở mỗi INSERT bằng sequence riêng của bảng (`thu_tu_dm`, `thu_tu_th`, `thu_tu_sp`), không cấp lại khi UPDATE. Mã SP trong dữ liệu cũ thiếu mã được cấp bù một lần ở V20. Ví dụ `DM02122026-00001`, `TH02122026-00001`, `SP02122026-00001`. |
| 1.4 | `duongDan` | `String` | - [DB] `VARCHAR(190)`<br>- [DB] `NOT NULL`<br>- [DB] UNIQUE theo từng bảng.<br>- [Form] Không blank, ≤190, khớp `[a-z0-9]+(?:-[a-z0-9]+)*`. | `private`. Ánh xạ từ `MucDanhMucSanPhamThuongHieu`. Slug dùng trên URL. `update(form)` lấy slug đã bind. |
| 1.5 | `dangHoatDong` | `boolean` | - [DB] `BOOLEAN`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT TRUE` | `private`. Ánh xạ từ `MucDanhMucSanPhamThuongHieu`. Cờ hiển thị. Java mặc định false trước khi điền, default DB là TRUE khi bỏ cột trong SQL. |
| **2** | **Viết các phương thức getter, setter** |  |  | Lớp không có setter kiểu JavaBean. |
| 2.1 | `getMaDanhMuc()` | `Long` |  |  |
| 2.2 | `getTenDanhMuc()` | `String` |  |  |
| 2.3 | `getMa()` | `Long` |  |  |
| 2.4 | `getTen()` | `String` |  |  |
| 2.5 | `getMaHienThi()` | `String` |  | Kế thừa từ lớp cha. |
| 2.6 | `getDuongDan()` | `String` |  | Kế thừa từ lớp cha. |
| 2.7 | `isDangHoatDong()` | `boolean` |  | Kế thừa từ lớp cha. |
| **3** | **Viết các constructor** |  |  |  |
| 3.1 | `public DanhMuc()` |  | Mặc định khai báo | Thân rỗng. |
| **4** | **Viết phương thức toString()** |  |  |  |
| 4.1 | `toString()` | `String` |  | Kế thừa Object.toString(), không có chuỗi dựng riêng từ các thuộc tính. |

## ThuongHieu

| STT | Công việc | Kiểu dữ liệu | Ràng buộc | Ghi chú |
|---|---|---|---|---|
| **1** | **Khai báo thuộc tính** |  |  |  |
| 1.1 | `maThuongHieu` | `Long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] `PRIMARY KEY`<br>- [DB] `AUTO_INCREMENT` | `private`. Khóa kỹ thuật, JPA IDENTITY. `getMa()` trả cùng ID. |
| 1.2 | `tenThuongHieu` | `String` | - [DB] `VARCHAR(160)`<br>- [DB] `NOT NULL`<br>- [Form/Service] Không blank, sau strip, tối đa 160 ký tự. | `private`. Tên thương hiệu, được gán qua `ganTen`. |
| 1.3 | `maHienThi` | `String` | - [DB] `VARCHAR(40)`<br>- [DB] `NULL`<br>- [DB] UNIQUE khi có giá trị tại từng bảng.<br>- [Trigger] Mốc ngày UTC+7, `DM`/`TH` lấy giờ ghi, `SP` lấy `ngay_tao`, `ddMMyyyy`, hậu tố ≥5 chữ số tăng 1 qua ngày. | `private`. Ánh xạ từ `MucDanhMucSanPhamThuongHieu`. Chỉ đọc qua JPA. V15 cấp ở mỗi INSERT bằng sequence riêng của bảng (`thu_tu_dm`, `thu_tu_th`, `thu_tu_sp`), không cấp lại khi UPDATE. Mã SP trong dữ liệu cũ thiếu mã được cấp bù một lần ở V20. Ví dụ `DM02122026-00001`, `TH02122026-00001`, `SP02122026-00001`. |
| 1.4 | `duongDan` | `String` | - [DB] `VARCHAR(190)`<br>- [DB] `NOT NULL`<br>- [DB] UNIQUE theo từng bảng.<br>- [Form] Không blank, ≤190, khớp `[a-z0-9]+(?:-[a-z0-9]+)*`. | `private`. Ánh xạ từ `MucDanhMucSanPhamThuongHieu`. Slug dùng trên URL. `update(form)` lấy slug đã bind. |
| 1.5 | `dangHoatDong` | `boolean` | - [DB] `BOOLEAN`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT TRUE` | `private`. Ánh xạ từ `MucDanhMucSanPhamThuongHieu`. Cờ hiển thị. Java mặc định false trước khi điền, default DB là TRUE khi bỏ cột trong SQL. |
| **2** | **Viết các phương thức getter, setter** |  |  | Lớp không có setter kiểu JavaBean. |
| 2.1 | `getMaThuongHieu()` | `Long` |  |  |
| 2.2 | `getTenThuongHieu()` | `String` |  |  |
| 2.3 | `getMa()` | `Long` |  |  |
| 2.4 | `getTen()` | `String` |  |  |
| 2.5 | `getMaHienThi()` | `String` |  | Kế thừa từ lớp cha. |
| 2.6 | `getDuongDan()` | `String` |  | Kế thừa từ lớp cha. |
| 2.7 | `isDangHoatDong()` | `boolean` |  | Kế thừa từ lớp cha. |
| **3** | **Viết các constructor** |  |  |  |
| 3.1 | `public ThuongHieu()` |  | Mặc định khai báo | Thân rỗng. |
| **4** | **Viết phương thức toString()** |  |  |  |
| 4.1 | `toString()` | `String` |  | Kế thừa Object.toString(), không có chuỗi dựng riêng từ các thuộc tính. |

## SanPham

| STT | Công việc | Kiểu dữ liệu | Ràng buộc | Ghi chú |
|---|---|---|---|---|
| **1** | **Khai báo thuộc tính** |  |  |  |
| 1.1 | `maSanPham` | `Long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] `PRIMARY KEY`<br>- [DB] `AUTO_INCREMENT` | `private`. Khóa kỹ thuật, JPA IDENTITY. `getMa()` trả cùng ID. |
| 1.2 | `tenSanPham` | `String` | - [DB] `VARCHAR(255)`<br>- [DB] `NOT NULL`<br>- [Form] Không blank, tối đa 255 ký tự. | `private`. Tên hiển thị, gán qua `ganTen`. |
| 1.3 | `danhMuc` | `DanhMuc` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] FK `danh_muc.ma_danh_muc`.<br>- [Service] Cần lựa chọn hợp lệ. | `private`. Danh mục của sản phẩm, `@ManyToOne(fetch=LAZY, optional=false)`. |
| 1.4 | `thuongHieu` | `ThuongHieu` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] FK `thuong_hieu.ma_thuong_hieu`.<br>- [Service] Cần lựa chọn hợp lệ. | `private`. Thương hiệu của sản phẩm, `@ManyToOne(fetch=LAZY, optional=false)`. |
| 1.5 | `moTa` | `String` | - [DB] `TEXT`<br>- [DB] `NULL`<br>- [Form] Tối đa 16000 ký tự. | `private`. Mô tả của sản phẩm, lấy từ form. |
| 1.6 | `thanhPhan` | `String` | - [DB] `TEXT`<br>- [DB] `NULL`<br>- [Form] Tối đa 16000 ký tự. | `private`. Nội dung thành phần, lấy từ form. |
| 1.7 | `huongDanSuDung` | `String` | - [DB] `TEXT`<br>- [DB] `NULL`<br>- [Form] Tối đa 16000 ký tự. | `private`. Nội dung hướng dẫn dùng, lấy từ form. |
| 1.8 | `loaiDaPhuHop` | `String` | - [DB] `VARCHAR(600)`<br>- [DB] `NULL`<br>- [Form] Tối đa 600 ký tự. | `private`. Thông tin loại da, lấy từ form. |
| 1.9 | `urlAnhDaiDien` | `String` | - [DB] `VARCHAR(255)`<br>- [DB] `NULL` | `private`. URL ảnh cha, ghi qua `doiAnhDaiDien`. Service ảnh kiểm tệp trước tạo URL. |
| 1.10 | `soThuTuBienThe` | `long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT 0` | `private`. Bộ đếm SKU của một sản phẩm, `@ColumnDefault("0")`. `capSoThuTuBienThe` tăng 1, service tạo SKU khóa hàng sản phẩm. V20 lấy mốc từ SKU cũ khớp mẫu. Không có getter/setter công khai. |
| 1.11 | `ngayTao` | `LocalDateTime` | - [DB] `DATETIME(6)`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT UTC_TIMESTAMP(6)` | `private`. DB cấp thời điểm UTC từ V16. Chỉ đọc qua JPA (`insertable=false, updatable=false`), không có getter/setter. Trigger SP dùng mốc này. |
| 1.12 | `maHienThi` | `String` | - [DB] `VARCHAR(40)`<br>- [DB] `NULL`<br>- [DB] UNIQUE khi có giá trị tại từng bảng.<br>- [Trigger] Mốc ngày UTC+7, `DM`/`TH` lấy giờ ghi, `SP` lấy `ngay_tao`, `ddMMyyyy`, hậu tố ≥5 chữ số tăng 1 qua ngày. | `private`. Ánh xạ từ `MucDanhMucSanPhamThuongHieu`. Chỉ đọc qua JPA. V15 cấp ở mỗi INSERT bằng sequence riêng của bảng (`thu_tu_dm`, `thu_tu_th`, `thu_tu_sp`), không cấp lại khi UPDATE. Mã SP trong dữ liệu cũ thiếu mã được cấp bù một lần ở V20. Ví dụ `DM02122026-00001`, `TH02122026-00001`, `SP02122026-00001`. |
| 1.13 | `duongDan` | `String` | - [DB] `VARCHAR(190)`<br>- [DB] `NOT NULL`<br>- [DB] UNIQUE theo từng bảng.<br>- [Form] Không blank, ≤190, khớp `[a-z0-9]+(?:-[a-z0-9]+)*`. | `private`. Ánh xạ từ `MucDanhMucSanPhamThuongHieu`. Slug dùng trên URL. `update(form)` lấy slug đã bind. |
| 1.14 | `dangHoatDong` | `boolean` | - [DB] `BOOLEAN`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT TRUE` | `private`. Ánh xạ từ `MucDanhMucSanPhamThuongHieu`. Cờ hiển thị. Java mặc định false trước khi điền, default DB là TRUE khi bỏ cột trong SQL. |
| **2** | **Viết các phương thức getter, setter** |  |  | Lớp không có setter kiểu JavaBean. |
| 2.1 | `getMaSanPham()` | `Long` |  |  |
| 2.2 | `getTenSanPham()` | `String` |  |  |
| 2.3 | `getMa()` | `Long` |  |  |
| 2.4 | `getTen()` | `String` |  |  |
| 2.5 | `getDanhMuc()` | `DanhMuc` |  |  |
| 2.6 | `getThuongHieu()` | `ThuongHieu` |  |  |
| 2.7 | `getMoTa()` | `String` |  |  |
| 2.8 | `getThanhPhan()` | `String` |  |  |
| 2.9 | `getHuongDanSuDung()` | `String` |  |  |
| 2.10 | `getLoaiDaPhuHop()` | `String` |  |  |
| 2.11 | `getUrlAnhDaiDien()` | `String` |  |  |
| 2.12 | `getMaHienThi()` | `String` |  | Kế thừa từ lớp cha. |
| 2.13 | `getDuongDan()` | `String` |  | Kế thừa từ lớp cha. |
| 2.14 | `isDangHoatDong()` | `boolean` |  | Kế thừa từ lớp cha. |
| **3** | **Viết các constructor** |  |  |  |
| 3.1 | `public SanPham()` |  | Mặc định khai báo | Thân rỗng. |
| **4** | **Viết phương thức toString()** |  |  |  |
| 4.1 | `toString()` | `String` |  | Kế thừa Object.toString(), không có chuỗi dựng riêng từ các thuộc tính. |

## BienTheSanPham

| STT | Công việc | Kiểu dữ liệu | Ràng buộc | Ghi chú |
|---|---|---|---|---|
| **1** | **Khai báo thuộc tính** |  |  |  |
| 1.1 | `maBienThe` | `Long` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] `PRIMARY KEY`<br>- [DB] `AUTO_INCREMENT` | `private`. Khóa kỹ thuật tự tăng, JPA IDENTITY. |
| 1.2 | `sanPham` | `SanPham` | - [DB] `BIGINT`<br>- [DB] `NOT NULL`<br>- [DB] FK `san_pham.ma_san_pham`. | `private`. Sản phẩm cha, `@ManyToOne(fetch=LAZY, optional=false)`, gán qua constructor. |
| 1.3 | `sku` | `String` | - [DB] `VARCHAR(100)`<br>- [DB] `NOT NULL`<br>- [DB] UNIQUE.<br>- [Service tạo] Mã SP cha hợp lệ + `-BT` + số thứ tự có tối thiểu 3 chữ số. | `private`. Mã nghiệp vụ do `BienTheSanPham_Service.capSku` cấp khi tạo và JPA chỉ ghi ở INSERT. Khóa hàng sản phẩm, tăng bộ đếm theo sản phẩm, bỏ qua mã đã tồn tại, giữ khi sửa/ngừng bán. Ví dụ `SP02122026-00012-BT001`. |
| 1.4 | `tenBienThe` | `String` | - [DB] `VARCHAR(200)`<br>- [DB] `NOT NULL`<br>- [Form] Không blank, ≤200 ký tự. | `private`. Tên biến thể, lưu qua `capNhat`. |
| 1.5 | `giaBan` | `BigDecimal` | - [DB] `DECIMAL(15,0)`<br>- [DB] `NOT NULL`<br>- [DB] CHECK `gia_ban >= 0`.<br>- [Form] Có giá, ≥0, không có chữ số thập phân, tối đa 15 chữ số. | `private`. Giá bán VNĐ, Decimal 15 chữ số nguyên. Entity nhận nguyên giá trị khi cập nhật. |
| 1.6 | `soLuongTrongKho` | `int` | - [DB] `INT`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT 0`<br>- [DB/Entity] `so_luong_trong_kho >= 0` và không dưới số đang giữ. | `private`. Tồn thực SKU, các nghiệp vụ cập nhật, trừ, hoàn, chốt giữ thay đổi trường. |
| 1.7 | `soLuongTamGiu` | `int` | - [DB] `INT`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT 0`<br>- [DB/Entity] `0 <= so_luong_tam_giu <= so_luong_trong_kho`. | `private`. Tồn dành cho đơn chưa chốt, thay đổi qua `giu`, `giaiPhong`, `chotTamGiu`. |
| 1.8 | `urlHinhAnh` | `String` | - [DB] `VARCHAR(1000)`<br>- [DB] `NULL` | `private`. URL ảnh SKU, gán qua `doiAnh`. |
| 1.9 | `maLoMinhHoa` | `String` | - [DB] `VARCHAR(100)`<br>- [DB] `NULL` | `private`. Mã lô minh họa lịch sử. Form hiện hành không có trường nhập cho SKU mới. |
| 1.10 | `hanSuDungMinhHoa` | `LocalDate` | - [DB] `DATE`<br>- [DB] `NULL` | `private`. Ngày hạn minh họa, SQL DATE không có giờ/múi giờ, không có CHECK so với ngày hiện tại. |
| 1.11 | `dangHoatDong` | `boolean` | - [DB] `BOOLEAN`<br>- [DB] `NOT NULL`<br>- [DB] `DEFAULT TRUE` | `private`. Cờ cho phép bán. `capNhat`/`datTrangThai` gán, luồng giữ/trừ kiểm thêm sản phẩm cha. |
| **2** | **Viết các phương thức getter, setter** |  |  | Lớp không có setter kiểu JavaBean. |
| 2.1 | `getMaBienThe()` | `Long` |  |  |
| 2.2 | `getSku()` | `String` |  |  |
| 2.3 | `getTenBienThe()` | `String` |  |  |
| 2.4 | `getGiaBan()` | `BigDecimal` |  |  |
| 2.5 | `getSoLuongTrongKho()` | `int` |  |  |
| 2.6 | `getSoLuongTamGiu()` | `int` |  |  |
| 2.7 | `getSoLuongKhaDung()` | `int` |  | Giá trị tính `soLuongTrongKho - soLuongTamGiu`, không có field/cột. Nếu tồn hoặc giữ âm hoặc giữ vượt tồn, `InventoryRules.available` ném `IllegalArgumentException` “Số lượng tồn kho không hợp lệ”. |
| 2.8 | `getUrlHinhAnh()` | `String` |  |  |
| 2.9 | `getMaLoMinhHoa()` | `String` |  |  |
| 2.10 | `getHanSuDungMinhHoa()` | `LocalDate` |  |  |
| 2.11 | `isDangHoatDong()` | `boolean` |  |  |
| 2.12 | `getSanPham()` | `SanPham` |  |  |
| **3** | **Viết các constructor** |  |  |  |
| 3.1 | `protected BienTheSanPham()` |  | Mặc định khai báo | Thân rỗng phục vụ JPA. |
| 3.2 | `public BienTheSanPham(SanPham sanPham, String sku)` |  | Một phần | Gán `sanPham`, `sku` trực tiếp. |
| **4** | **Viết phương thức toString()** |  |  |  |
| 4.1 | `toString()` | `String` |  | Kế thừa Object.toString(), không có chuỗi dựng riêng từ các thuộc tính. |

## DanhGia_Document

| STT | Công việc | Kiểu dữ liệu | Ràng buộc | Ghi chú |
|---|---|---|---|---|
| **1** | **Khai báo thuộc tính** |  |  |  |
| 1.1 | `COLLECTION` | `String` | - [Java] Giá trị `"danh_gia"`. | `public static final`. Hằng tên collection, `public static final`, không lưu thành trường BSON. |
| 1.2 | `NOI_DUNG_TOI_DA` | `int` | - [Java] Giá trị `1000`. | `public static final`. Hằng giới hạn độ dài service sử dụng, `public static final`, không lưu BSON. |
| 1.3 | `id` | `String` | - [MongoDB] Khóa định danh duy nhất. | `private`. `_id` BSON ObjectId, API Java biểu diễn bằng String 24 ký tự hex. MongoDB tự cấp khi upsert dòng mới, `@Id`. |
| 1.4 | `maChiTietDonHang` | `Long` | - [MongoDB] UNIQUE theo dòng đơn.<br>- [Service] Dòng thuộc khách, đơn đã giao. | `private`. BSON Int64. ID dòng SQL được lấy qua điều kiện upsert. `@Indexed(unique=true)`. |
| 1.5 | `maDonHang` | `Long` |  | `private`. BSON Int64. Snapshot PK đơn MariaDB. |
| 1.6 | `dauVetDon` | `String` |  | `private`. BSON String. Dấu vết đối chiếu đơn SQL, document cũ có thể thiếu trường. |
| 1.7 | `maNguoiDung` | `Long` |  | `private`. BSON Int64. Snapshot người mua, dùng đối chiếu chủ và index `idx_nguoi_dung`. |
| 1.8 | `maSanPham` | `Long` |  | `private`. BSON Int64. Snapshot ID sản phẩm để lọc và tổng hợp đánh giá. |
| 1.9 | `maBienThe` | `Long` |  | `private`. BSON Int64. Snapshot ID của SKU đã mua. |
| 1.10 | `tenHienThi` | `String` |  | `private`. BSON String. Tên rút gọn công khai do luồng lấy dữ liệu dòng mua tạo. |
| 1.11 | `soSao` | `Integer` | - [DTO/Service] Từ 1 đến 5, yêu cầu chọn số sao. | `private`. BSON Int32. Điểm đánh giá. Setter gán trực tiếp. |
| 1.12 | `noiDung` | `String` | - [DTO/Service] Tối đa 1.000 ký tự. | `private`. BSON String. Service strip và chuẩn hóa null thành chuỗi rỗng, setter gán trực tiếp. |
| 1.13 | `hienThi` | `Boolean` |  | `private`. BSON Boolean. Writer tạo mới false, khi sửa đưa về false, công khai sau duyệt. |
| 1.14 | `ngayDuyet` | `Instant` |  | `private`. BSON DateTime. Mốc duyệt, trường có thể vắng ở bản mới hoặc sau sửa, dùng cùng `hienThi` để phân biệt trạng thái. |
| 1.15 | `phienBan` | `Long` |  | `private`. BSON Int64. `@Version`, writer khởi tạo `0L` rồi `$inc` khi sửa/duyệt/ẩn. |
| 1.16 | `ngayTao` | `Instant` |  | `private`. BSON DateTime. Mốc `clock.instant()` lúc ghi mới. |
| 1.17 | `ngayCapNhat` | `Instant` |  | `private`. BSON DateTime. Mốc UTC cập nhật theo mỗi thay đổi. |
| **2** | **Viết các phương thức getter, setter** |  |  |  |
| 2.1 | `getId()` | `String` |  |  |
| 2.2 | `setId(String id)` | `void` |  |  |
| 2.3 | `getMaChiTietDonHang()` | `Long` |  |  |
| 2.4 | `setMaChiTietDonHang(Long maChiTietDonHang)` | `void` |  |  |
| 2.5 | `getMaDonHang()` | `Long` |  |  |
| 2.6 | `setMaDonHang(Long maDonHang)` | `void` |  |  |
| 2.7 | `getDauVetDon()` | `String` |  |  |
| 2.8 | `setDauVetDon(String dauVetDon)` | `void` |  |  |
| 2.9 | `getMaNguoiDung()` | `Long` |  |  |
| 2.10 | `setMaNguoiDung(Long maNguoiDung)` | `void` |  |  |
| 2.11 | `getMaSanPham()` | `Long` |  |  |
| 2.12 | `setMaSanPham(Long maSanPham)` | `void` |  |  |
| 2.13 | `getMaBienThe()` | `Long` |  |  |
| 2.14 | `setMaBienThe(Long maBienThe)` | `void` |  |  |
| 2.15 | `getTenHienThi()` | `String` |  |  |
| 2.16 | `setTenHienThi(String tenHienThi)` | `void` |  |  |
| 2.17 | `getSoSao()` | `Integer` |  |  |
| 2.18 | `setSoSao(Integer soSao)` | `void` |  |  |
| 2.19 | `getNoiDung()` | `String` |  |  |
| 2.20 | `setNoiDung(String noiDung)` | `void` |  |  |
| 2.21 | `getHienThi()` | `Boolean` |  |  |
| 2.22 | `setHienThi(Boolean hienThi)` | `void` |  |  |
| 2.23 | `getNgayDuyet()` | `Instant` |  |  |
| 2.24 | `setNgayDuyet(Instant ngayDuyet)` | `void` |  |  |
| 2.25 | `getPhienBan()` | `Long` |  |  |
| 2.26 | `setPhienBan(Long phienBan)` | `void` |  |  |
| 2.27 | `getNgayTao()` | `Instant` |  |  |
| 2.28 | `setNgayTao(Instant ngayTao)` | `void` |  |  |
| 2.29 | `getNgayCapNhat()` | `Instant` |  |  |
| 2.30 | `setNgayCapNhat(Instant ngayCapNhat)` | `void` |  |  |
| **3** | **Viết các constructor** |  |  |  |
| 3.1 | `public DanhGia_Document()` |  | Mặc định do Java cung cấp | Các thuộc tính instance chưa khởi tạo có giá trị null. |
| **4** | **Viết phương thức toString()** |  |  |  |
| 4.1 | `toString()` | `String` |  | Kế thừa Object.toString(), không có chuỗi dựng riêng từ các thuộc tính. |
