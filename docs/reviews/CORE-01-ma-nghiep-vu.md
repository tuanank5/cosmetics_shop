# CORE-01 · Mã hiển thị nghiệp vụ

Trạng thái database trong báo cáo này được ghi ở đợt triển khai ban đầu. [Đối chiếu mới nhất và phạm vi PR](CORE-01-release-readiness.md)

## Phạm vi và mapping

| Đối tượng | Mã trước CORE-01 | Tiền tố | Nơi tạo | Nơi đọc hoặc nhập | Rủi ro và cách xử lý |
|---|---|---|---|---|---|
| Đơn hàng | BS-UUID | DH | Checkout COD/MoMo, INSERT của DonHang_Repository | Danh sách và chi tiết hai vai trò, bộ lọc, sao chép, flash, dashboard, đổi trả, hoàn tiền, trang MoMo mock | MoMo tạo orderId từ mã đơn và requestId. Giữ nguyên mã đơn cũ để callback đang chờ còn đối chiếu được. |
| Sản phẩm | PK số | SP | INSERT san_pham qua JPA | Cột mã tại danh sách sản phẩm Admin | Slug, SKU, URL và khóa tồn kho độc lập với cột hiển thị. |
| Danh mục | PK số | DM | INSERT danh_muc qua JPA | Danh sách danh mục Admin | Dữ liệu cũ thiếu ngày tạo. Hiện ID cũ. |
| Thương hiệu | PK số | TH | INSERT thuong_hieu qua JPA | Danh sách thương hiệu Admin | Dữ liệu cũ thiếu ngày tạo. Hiện ID cũ. |
| Khách hàng | ID tài khoản số | KH | INSERT nguoi_dung với vai trò CUSTOMER | Admin xem danh sách, chi tiết, tìm khách và chọn người nhận thông báo | Biểu mẫu nhận cả KH và ID cũ. Hai cách nhập cùng một khách được gộp trước khi ghi đối tượng nhận. |
| Yêu cầu đổi trả | #ID | DT | INSERT yeu_cau_doi_tra | Danh sách, chi tiết hai vai trò, trang đơn của khách và đối chiếu hoàn tiền | Route, kiểm quyền, phiên bản kiểm và chứng từ nhận kiện dùng khóa cũ. |
| Lần thanh toán | ID số | TT | INSERT lan_thanh_toan, kể cả lần thử lại | Lịch sử thanh toán, lựa chọn lần thu tiền để hoàn | Thêm mã hiển thị. Các tham chiếu riêng của cổng và payload IPN tiếp tục dùng hợp đồng P07. |
| Yêu cầu hoàn tiền | UUID | HT | INSERT so_hoan_tien | Trang hoàn tiền hai vai trò | UUID vẫn nối đến nguồn chứng từ COD và route đối chiếu. |
| Voucher | ma_ap_dung do Admin đặt | Giữ mã chiến dịch | Quản trị voucher | Checkout, hạn mức, snapshot và lịch sử sử dụng | Đổi mã sẽ làm mất hiệu lực các mã đã phát cho khách. |
| Thông báo khuyến mãi | UUID chiến dịch | Giữ UUID | ThongBaoKhuyenMai_Service | Route và khóa hộp thư, giao diện hiển thị tiêu đề | Không có mã thông báo cho người dùng tra cứu. Danh sách người nhận hỗ trợ mã KH. |
| Biến thể, lô, kiện, chứng từ | SKU, mã lô, mã kiện vật lý, số chứng từ thực chi | Giữ mã nguồn | Catalog, kho, chứng từ đối tác | Đặt hàng, trả hàng, hoàn tiền | Phải khớp vật phẩm hoặc chứng từ nguồn. ID dòng, số lượng và vị trí lần thử có ý nghĩa riêng. |
| Tích hợp, bảo mật và audit | Request ID, transaction ID, subject, OTP, mã phiên, khóa gộp giỏ, khóa chống lặp, correlation và lease | Giữ định danh kỹ thuật | Adapter, security, session, worker | Chữ ký, phân quyền, replay và truy vết | Đổi định danh có thể phá đối soát hoặc xác thực. |

## Cấp phát

Flyway V15 tạo hàm định dạng chung cùng sáu sequence. V16 bổ sung KH và TT, nâng tổng số lên tám sequence BIGINT, mỗi sequence bắt đầu từ 1, tăng một, NOCACHE và NOCYCLE. Trigger BEFORE INSERT lấy một giá trị bằng NEXT VALUE FOR trong chính câu lệnh ghi. MariaDB điều phối giữa các kết nối và lưu trạng thái độc lập với transaction đặt hàng. Có thể khuyết số khi rollback, khi insert lỗi hoặc khi xóa bản ghi. Thứ tự commit giữa các request có thể khác thứ tự cấp số.

Ngày của đơn lấy từ cùng ngay_tao UTC được insert. Các đối tượng có ngày tạo dùng timestamp bản ghi. DM và TH lấy UTC ngay trong lệnh tạo. Hàm SQL dùng độ lệch +07:00 của Asia/Ho_Chi_Minh cho bản ghi mới, độc lập với bảng múi giờ trên máy chủ. Chiều rộng phần số là giá trị lớn hơn giữa 5 và chiều dài số. Mỗi cột hiển thị có unique index, gồm uq_don_hang_01 có từ V1. Bộ cấp mã đơn chỉ thay chuỗi rỗng khi tạo mới, nên dữ liệu import có mã riêng và phiên bản ứng dụng cũ vẫn ghi được.

## Dữ liệu, backup và rollback

Kiểm kê chỉ đọc trên beautyshop_demo ngày 30/11/2026 ghi nhận 126 đơn, 126 mã khác nhau, sáu BS-UUID, 120 mã dạng khác và chưa có mã trùng không gian DH mới. Có 126 lần thanh toán, chưa có hồ sơ đổi trả hay hoàn tiền. Flyway của demo đã ghi nhận V15 lúc 01:18:08, checksum 1961304180 và sáu trigger. Repo giữ đúng checksum này. V16 là migration nối tiếp. Demo vẫn ở V15 khi kiểm tra cuối, chưa có KH và TT. Chưa xác minh bản sao lưu demo trước thời điểm V15 được áp dụng. Xem docs/qa/CORE-01/demo-inventory.txt.

V15 và V16 bổ sung schema, không chạy UPDATE lịch sử. Trước khi nâng cấp một môi trường thực, xác minh tên DB, Flyway hiện tại và kiểm kê mã đơn đã khớp biểu thức ^DH[0-9]{8}-[0-9]{5,}$. Nếu dữ liệu import đã dùng dải DH, cần dành trước các số đó trên bản sao cách ly và khi dừng writer, trước khi bật tác vụ cấp mã. Unique index vẫn bảo vệ dữ liệu nếu có va chạm.

Chụp backup tại một mốc dừng ghi, gồm dữ liệu, Flyway, sequence, routines và triggers. Lệnh dump đã cập nhật trong docs/deployment/06-p10-demo.md. Trên schema QA đã thử dump và restore sang database trống, đối chiếu 53 đơn có 53 mã, tám trigger và giá trị kế tiếp 100001. Schema phục hồi đã cấp DH01122026-100001. Bằng chứng ở docs/qa/CORE-01/restore.txt.

Rollback ứng dụng bằng cách chạy phiên bản trước trên schema V16 và giữ nguyên sequence, cột bổ sung, trigger và lịch sử Flyway. Nếu phải phục hồi DB, phục hồi sang schema riêng, kiểm tra các giao dịch phát sinh sau snapshot và mốc cấp cao nhất của từng sequence trước khi cho phép ghi lại. Giữ bản sao nguồn cho tới khi đối soát xong. Chỉ dùng bản V14 trước thay đổi để quay lại thời điểm đó nếu đã giải quyết toàn bộ ghi phát sinh.

Phương án backfill tùy chọn cho SP, KH, TT, DT, HT dùng batch theo PK, khóa hàng và chỉ cập nhật ma_hien_thi IS NULL, cấp từ cùng sequence và dùng timestamp tạo gốc. Mỗi batch có thể chạy lại. DM và TH thiếu ngày tạo đáng tin cậy nên cần nguồn lịch sử trước khi backfill. Với DH cũ, nếu cần chuẩn hóa cả phần hiển thị, bổ sung alias riêng, duy trì tra cứu bằng cả hai mã và tiếp tục dùng mã gốc cho mọi request MoMo đã phát hành. Migration hiện tại không kích hoạt backfill.

## Kênh giao tiếp

Danh sách, trang chi tiết, dashboard, tìm theo tiền tố và nút sao chép dùng cùng cột đơn. Thông báo trên trang chi tiết gắn mã đơn lấy từ bản ghi đã kiểm quyền. Trang thanh toán mô phỏng hiện mã đơn. Không phát hiện module hóa đơn hoặc email xác nhận đặt hàng. Owner xác nhận giữ D47 và chỉ cập nhật các kênh hiện có.

## Thay đổi mã nguồn

- Migration nằm tại src/main/resources/db/migration/V15__ma_nghiep_vu.sql và V16__ma_khach_hang_va_thanh_toan.sql.
- Backend gồm DonHang_Service, DonHang_Repository, các model và repository catalog, MucCatalogAdmin, NguoiDung, NguoiDung_Repository, AdminBaoMatTaiKhoan_Controller, ThongBaoKhuyenMai_Service và repository, DoiTra_Repository, HoanTien_Service và repository, ThanhToanMomo_Repository và LanThanhToan_Dto.
- Template thuộc admin/catalog, admin/user, fragments/lich-su-thanh-toan, order và return. Các danh sách đơn và dashboard đã đọc mã hiển thị từ trước.
- Kiểm thử gồm MaNghiepVu_MariaDb_Test, DonHangCOD_MariaDb_Test, ThongBaoKhuyenMai_MariaDb_Test, HoanTienMigration_MariaDb_Test, LanThanhToanTest và CheckoutIntegrityTest.

## Kết quả kiểm chứng

| Lệnh hoặc phép thử | Kết quả |
|---|---|
| mvn test, JDK 21 | 281 đạt, 176 bỏ qua theo điều kiện của suite, 0 lỗi. |
| mvn -DskipTests package | Đã tạo executable JAR. |
| MaNghiepVu_MariaDb_Test với CORE01_FRESH_URL | Flyway V1–V14, ghi BS-legacy, nâng qua đúng checksum V15 của demo tới V16, validate rồi tra lại cùng PK. Hai đơn nhận DH30112026-00001 và DH01122026-00002 qua ranh giới 17:00 UTC. Rollback số 3, lần sau nhận số 4. |
| 48 INSERT đơn, pool 12 luồng | 48 mã khác nhau, hậu tố 00005–00052. Sau khi xóa đơn số 52, đơn kế tiếp nhận số 53. Danh mục đầu tiên vẫn nhận số 1. Đã kiểm tra hậu tố 100000 trên fixture riêng. |
| Hồi quy với P01_MARIADB_TEST=true, MariaDB 12.2.2 | 55 đạt, 3 bỏ qua theo điều kiện trình duyệt. Gồm COD, giỏ, tìm đơn và quyền sở hữu, hai slot voucher, MoMo mock, danh mục, đối soát đổi trả, hoàn tiền và người nhận thông báo bằng cả KH lẫn ID cũ. |
| Hai JVM Spring Boot khởi động nối tiếp trên fixture | Checkout ở JVM 1 làm sequence tiến từ 100001 lên 100003. JVM 2 tiếp tục tới 100005. Mỗi JVM commit hai đơn. Trên schema V16, sau khi khởi động lại cả MariaDB và ứng dụng, checkout tiếp tục từ 100023 đến mốc kế tiếp 100025. Xem docs/qa/CORE-01/restart.txt. |
| Sao lưu và khôi phục | Dump có routines và triggers, restore trong schema QA trống, kiểm tra dữ liệu và cấp tiếp số đã lưu. |

Maven chạy offline với dependency cache cục bộ, thư mục build sạch và java.io.tmpdir trong repository. Kiểm kê cuối suite có đủ tám tiền tố, số mã khớp bằng số mã phân biệt ở từng loại, xem docs/qa/CORE-01/prefixes.txt. Các bản tóm tắt chỉ giữ kết quả kiểm thử ở docs/qa/CORE-01/{test,package,mariadb,regression}.txt. Không gửi thư, không gọi MoMo thật, không backfill demo và không triển khai production.
