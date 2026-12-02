## Đối tượng do framework quản lý và dữ liệu MongoDB

### Hạ tầng MariaDB

Có 22 script trong location Flyway chính, đánh số V1–V21 và V23. V5 nạp dữ liệu FAQ. V22 thuộc location vector riêng có điều kiện trong `src/main/java/com/beautyshop/service/ChiMucVector_Repository.java:24–34`. Bản mặc định có 57 bảng và 361 cột do dự án khai báo, khi bật vector và máy chủ đạt điều kiện có thêm 1 bảng, 13 cột. Các bảng metadata do framework tạo và các sequence được thống kê riêng với 58 bảng ứng dụng.

- **INFRASTRUCTURE**. `flyway_schema_history` ghi thứ tự áp dụng, version, description, type, script, checksum, người và mốc cài đặt, thời gian chạy và success. Backup đọc version cuối thành công theo installed_rank tại `scripts/backup/archive.py:45`. `lich_su_vector` là journal độc lập mà Flyway được cấu hình tại `ChiMucVector_Repository.java:34`. Bỏ bất kỳ journal nào có thể làm sai quyết định baseline, validate hoặc migrate sau restore. Hình dạng vật lý của bảng framework trên deployment chưa được đối chiếu bằng SHOW CREATE TABLE.
- **INFRASTRUCTURE**. 8 sequence và 8 trigger BEFORE INSERT của V15–V16 cấp mã nghiệp vụ. Hàm định dạng ở `V15__ma_nghiep_vu.sql:2`, trigger đơn ở dòng 8. V20:2–6 dùng lại hàm và sequence sản phẩm để backfill trước khi cấp mã SKU. Khoảng trống số sau rollback được chấp nhận theo CORE-01. Không đồng nhất mã hiển thị với PK/FK.
- **KEEP**. `application-dev.properties` và `application-prod.properties` bật Flyway và Hibernate validate. `@Column(insertable=false,updatable=false)` có thể biểu thị phía DB cấp giá trị. Ví dụ `model/MucDanhMucSanPhamThuongHieu.java:9`. Các trường của superclass áp dụng cho danh_muc, thuong_hieu và san_pham.
- **SQL động**. `PhieuGiamGia_Repository.java:268–291` sinh tên bảng/cột từ enum bốn chiều. `GioHang_Repository.java:14–24,41–58` ghép SELECT, nguồn JOIN và điều kiện hiển thị. `QuanLySaoLuu_Service.java:41` dùng SELECT * cho màn hình backup. CSV tách đọc/ghi có thể quy về bảng khỏi các tham chiếu cùng literal còn mơ hồ. Trường rỗng trong cột bằng chứng là chưa phát hiện bằng phương pháp đó. Với INSERT/UPDATE tài liệu liệt kê các cột đích; DELETE nguyên hàng có tác động tới toàn bộ cột. Đường dẫn đến literal trong test hoặc migration không được tính thành consumer runtime.

### MongoDB

Mongo dùng document động. Danh mục sau mô tả các trường ứng dụng tạo hoặc dùng trong repository, không suy diễn field từ database người dùng. Bộ đếm 374 cột áp dụng cho MariaDB.

| Collection và trường | Đọc và tác dụng | Ghi, ràng buộc và ảnh hưởng nếu bỏ |
|---|---|---|
| danh_gia · id (_id), maChiTietDonHang, maDonHang, dauVetDon, maNguoiDung, maSanPham, maBienThe | Nhận diện review, đối chiếu chủ đơn và snapshot mua theo SKU, lọc danh sách theo sản phẩm/người viết. dauVetDon có thể vắng ở document cũ. | `model/DanhGia_Document.java:25–37`, `repository/MongoDanhGia_Store.java:120–131`. Unique index trên dòng đơn. Bỏ key hoặc snapshot phá đối chiếu/review đúng một lần. KEEP. |
| danh_gia · tenHienThi, soSao, noiDung, hienThi, ngayDuyet | Tên công khai, điểm và nội dung cho trang sản phẩm. Cờ và mốc duyệt phân biệt chờ duyệt với đã ẩn. | `MongoDanhGia_Store.java:126–145,182–200`. Chỉnh nội dung đưa về chờ duyệt. KEEP. |
| danh_gia · phienBan, ngayTao, ngayCapNhat | Chặn duyệt phiên bản cũ, xếp thứ tự và theo dõi lần cập nhật. | `DanhGia_Document.java:17–20,50–53`, `MongoDanhGia_Store.java:187–195`. Index có kiểm tra khi khởi động tại dòng 86–89. INFRASTRUCTURE cho phiên bản/index, KEEP cho thời gian. |
| cuoc_tu_van · maNguoiDung, maCuoc, schema, state, version, createdAt, last, workAt, pending, maxEnd | Ownership, schema tài liệu, xuất bản lượt, CAS ghi đồng thời, lịch dọn và phân trang cuộc trò chuyện. | `repository/LichSuTuVan_Store.java:102–116,136–150,174–189,240–242`. Bỏ state/version/pending có thể phát lại lượt dở dang hoặc phục hồi nội dung đang xóa. KEEP/INFRASTRUCTURE theo vai trò. |
| luot_tu_van · maNguoiDung, maCuoc, seq, key, q và a (mỗi bên có text, at, end) | Tìm đúng slot theo chủ và cuộc, retry theo key, lọc hạn của từng câu hỏi/trả lời khi đọc lịch sử. | `LichSuTuVan_Store.java:112,122,139–148,164–176,196–202`. Cấp trước 32 slot, không insert lại slot đã bị xóa trong publish. KEEP. |
| bien_nhan_xoa · maNguoiDung, maCuoc, deletedAt, schema | Bằng chứng xóa, dùng cả khi reconcile backup. Không chứa nội dung hội thoại. | `LichSuTuVan_Store.java:75–89,218–222` và `scripts/ai-history/reconcile-restore.js:23–27,52`. Index compound/TTL và định danh ledger phụ thuộc chính sách backup. INFRASTRUCTURE. |

Đường dẫn Java rút gọn ở đây tính từ `src/main/java/com/beautyshop/`; với tên file đơn lẻ, dùng class cùng tên trong chỉ mục Java. Chưa có quan sát database đang chạy để đếm các trường ngoài model, bản ghi trước migration hoặc các truy vấn từ hệ thống khác.
