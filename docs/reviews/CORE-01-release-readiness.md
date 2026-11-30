# CORE-01 · Release readiness

**Khuyến nghị merge bản CORE-01 tách trên origin/main.** Đối tượng kiểm chứng là mã nguồn trên base 2b03c89e53667ee9e6b01d492859046fc9ec7a76 cùng danh sách thay đổi ở cuối báo cáo. Nhánh đang mở còn chứa commit ảnh và thay đổi UI ngoài CORE-01. Trạng thái CI của một PR trên remote chỉ xác định được sau khi owner tạo PR.

**Demo đã ở V16.** Truy vấn chỉ đọc trên beautyshop_demo tại 127.0.0.1:3306 thấy V15 lúc 01:18:08 và V16 lúc 01:35:54 ngày 30/11/2026 theo giá trị installed_on. Báo cáo triển khai trước ghi nhận V15 tại thời điểm kiểm tra trước đó. Lượt release readiness chỉ chạy migration trên schema QA. Lịch sử Flyway xác nhận phiên bản và thời điểm nhưng không xác định tiến trình đã kích hoạt V16. [Kiểm kê demo](../qa/CORE-01/release/demo-readonly.tsv)

## Đối tượng và dữ liệu cũ

| Loại | Quyết định | Giao diện, tương thích | Demo khi kiểm tra |
|---|---|---|---|
| Đơn hàng | DH | Checkout COD và MoMo dùng cùng trường hiển thị. Customer, Admin, dashboard, tìm kiếm, sao chép và flash đọc trường này. Đơn cũ giữ nguyên mã đã cung cấp cho MoMo. | 126 đơn, 126 mã khác nhau, 0 mã DH mới |
| Sản phẩm | SP | Admin catalog đọc mã hiển thị, dùng ID khi mã còn NULL. Slug và SKU có hợp đồng riêng. | 31/31 mã mới NULL |
| Danh mục | DM | Admin catalog dùng mã mới hoặc ID cũ. Thiếu ngày tạo đáng tin để backfill lịch sử. | 6/6 NULL |
| Thương hiệu | TH | Cùng quy tắc hiển thị với DM. | 8/8 NULL |
| Customer | KH | Admin xem, tìm khách và chọn người nhận thông báo. Nhập KH và ID của cùng người chỉ ghi nhận một người nhận. Admin và audit actor giữ định danh kỹ thuật. | 7/7 Customer NULL |
| Đổi trả | DT | Danh sách, chi tiết, trang đơn và trang hoàn tiền hiển thị mã hồ sơ. ID cũ phục vụ route và kiểm quyền. | 0 hồ sơ |
| Lần thanh toán | TT | Mã TT trên trang chi tiết đơn hai vai trò. Dữ liệu cũ giữ cách trình bày theo vai trò. Admin còn dùng TT để chọn lần thanh toán khi hoàn tiền. | 126/126 NULL |
| Hoàn tiền | HT | Hiển thị HT, fallback UUID cũ. Đối soát COD, idempotency và route vẫn dùng UUID. | 0 yêu cầu |
| Voucher | Giữ ma_ap_dung | Admin hoặc chiến dịch quyết định mã nhập ở checkout. Thay đổi mã sẽ ảnh hưởng mã đã phát hành và lịch sử. | Không cấp sequence |
| Thông báo khuyến mãi | Giữ UUID chiến dịch | Hộp thư và Admin nhận diện qua tiêu đề. UUID nằm trong liên kết, khóa người nhận và thao tác đọc/gửi. D47 giữ phạm vi email hiện hành. | Không cấp sequence |
| SKU, mã lô, kiện, chứng từ, giao dịch cổng | Giữ mã nguồn | Dùng đối chiếu hàng vật lý, thanh toán và thực chi. Số dòng đơn/nhận, ID người kiểm và actor là tham chiếu nghiệp vụ nội bộ. | Không đổi |
| Token, OAuth subject, session, correlation, khóa gộp giỏ và chống lặp | Giữ định danh kỹ thuật | Xác thực, phân quyền, replay và audit phụ thuộc vào giá trị gốc. | Không đổi |

## Migration, sequence và khả năng truy cập

- **PASS trên demo, chỉ đọc.** Đủ 16 migration thành công theo thứ tự, CRC32 của từng file trong repo khớp lịch sử. V15 có checksum 1961304180, V16 có checksum -1617065937. V15 tạo hàm chung và sáu sequence/trigger cho DH, SP, DM, TH, DT, HT. V16 tạo KH và TT, đặt default UTC cho ngày tạo sản phẩm, tài khoản và lần thanh toán. Tám trigger hiện tại khớp định nghĩa schema khởi tạo sạch, mỗi trường hiển thị có unique index đơn cột. Đối chiếu 118 dòng metadata cột PK/FK giữa demo và QA khớp nhau. Diff V15/V16 chỉ thêm đối tượng, cột hiển thị, unique index và sửa default. [Metadata và kết quả so sánh](../qa/CORE-01/release/schema-comparison.json)
- **PASS trên MariaDB QA.** Native sequence BIGINT riêng cho từng tiền tố dùng NEXT VALUE FOR, NOCACHE và NOCYCLE. Sequence sống độc lập với rollback của INSERT. Trong một lần chạy có 48 INSERT đơn bằng 12 worker. Trong lần stress bổ sung, 12 worker gọi trực tiếp tám sequence và hàm định dạng qua 48 kết nối theo lô, tổng 384 mã, không trùng trong từng loại. Đây là hai phép thử khác nhau. Qua 17:00 UTC, ngày hiển thị chuyển theo giờ Việt Nam và hậu tố tiếp tục tăng. Rollback, retry, xóa bản ghi và số 100000 đều có assertion. [48 INSERT và kiểm thử biên](../../src/test/java/com/beautyshop/integration/MaNghiepVu_MariaDb_Test.java) · [384 lượt cấp số](../qa/CORE-01/release/parallel-sequences.json)
- **PASS restart và restore trên fixture.** Hai JVM liên tiếp tiếp tục từ trạng thái đã lưu. Sau khởi động lại MariaDB lẫn ứng dụng, checkout V16 đưa số kế tiếp từ 100023 tới 100025. Dump có routines và triggers phục hồi được vào schema trống với 53 mã cho 53 đơn, tám trigger, cấp tiếp số 100001. [Restart](../qa/CORE-01/restart.txt) · [Restore](../qa/CORE-01/restore.txt)
- **PASS tương thích cũ/mới.** Một fixture tạo đơn BS-legacy trên V14, giữ nguyên mã và PK qua V15/V16. Fixture HTTP riêng dùng BS-UUID đúng dạng cũ để kiểm tra kết quả tìm kiếm của Customer/Admin, hai route chi tiết dùng ID và quyền sở hữu. Checkout thật trong Spring tạo DH, TT rồi xác nhận text thực tế trên HTML của hai vai trò. Tìm kiếm là bộ lọc mã tại danh sách. Các URL /orders/{id} và /admin/orders/{id} tiếp tục dùng ID. Hồi quy COD, giỏ, voucher, MoMo mock, trả hàng và hoàn tiền chạy trên schema QA. Nút sao chép dùng giá trị DOM đã render. Việc ghi vào clipboard của trình duyệt chưa có assertion riêng. [Kết quả candidate](../qa/CORE-01/release/candidate-tests.json)
- **PASS chạy lại migration.** Chạy executable JAR của candidate với --migrate-only hai lần trên schema QA mới. Lần một áp dụng 16 migration. Lần hai validate đủ 16 và báo không cần migration. Test nâng cấp khởi từ V1 đến V15 giữ người dùng cũ. Đường V10 có thêm đối chiếu hồ sơ trả cũ. Fixture schema không do Flyway quản lý bị từ chối. [Hai lần chạy](../qa/CORE-01/release/flyway-repeat.txt)

## 176 test bị bỏ qua trong lượt Maven mặc định

Đợt đầu trên nhánh ảnh có 457 kết quả, gồm 281 đạt và 176 skip. Bản tách trên origin/main có 454 kết quả, gồm 278 đạt và cùng 176 skip. Chênh lệch ba bài thuộc thay đổi kiểm thử ảnh trên nhánh hiện tại. Các điều kiện môi trường được giữ nguyên. Phân loại theo điều kiện đầu tiên JUnit báo cho từng mục. [Danh sách 176 phương thức, gate và kết quả chạy bù](../qa/CORE-01/release/skipped-176.tsv)

| Gate ở lượt mặc định | Số mục | Bằng chứng chạy riêng |
|---|---:|---|
| P01_MARIADB_TEST | 132 | 57 mục đã thực thi. Bộ 8 lớp có 55 lượt đạt, 3 WebKit skip ban đầu. Một phương thức tham số hóa triển khai thành hai lượt. Sau đó cả 3 bài WebKit hoàn tiền, đổi trả và thông báo đều đạt trên candidate. 75 mục còn lại nằm ngoài bộ hồi quy đã chọn. |
| AI_HISTORY_IT | 13 | Lịch sử chat Mongo, chưa chạy riêng. |
| ACCOUNT_OUTBOX_DB_URL | 12 | Outbox trạng thái tài khoản, chưa chạy riêng. |
| P23_MONGO_TEST | 9 | Kho review Mongo, chưa chạy riêng. |
| LOCAL_BOOTSTRAP_MIGRATION_FIXTURE | 3 | Đã sửa assertion còn cố định ở V11 thành V16. Chạy 15 điểm xuất phát V1–V15 và một schema ngoài Flyway, 16/16 lượt đạt. Còn một test cố ý làm sai checksum lịch sử trên fixture chưa chạy. |
| REFUND_MIGRATION_FIXTURE | 2 | Cả hai đã đạt trong đợt kiểm chứng migration CORE-01 trước. |
| CORE01_FRESH_URL | 1 | Đạt trên bản tách, gồm unique, đồng thời, đổi ngày, rollback và hậu tố sáu chữ số. |
| BACKUP_SYNTHETIC_FIXTURE, P21_DEMO_REPORT, AUTH_02_MIGRATION_FIXTURE, ARCH_01_BSON_PHASE | 4 | Mỗi gate một mục. Chưa chạy riêng các fixture backup đa kho, báo cáo gợi ý, migration xác thực và BSON. |

Tổng cộng có bằng chứng chạy riêng cho **62/176 mục**. Còn **114 mục** chưa được chạy trong các suite đã liệt kê. Các mục bắt buộc trực tiếp về cấp mã, tra cứu, ownership, thanh toán, đổi trả và thông báo có bằng chứng QA. Khôi phục snapshot thực của demo và đối soát sandbox MoMo thật vẫn chưa được nghiệm thu. Các số trên tách số phương thức JUnit bỏ qua khỏi số invocation của parameterized test. [Kết quả Maven, WebKit và binary rollback](../qa/CORE-01/release/candidate-tests.json)

## Backup, rollback và thao tác demo

Demo hiện không có migration chờ. Không có bằng chứng xác nhận bản backup demo trước V15 hoặc một bản trước V16 đã restore thử. Restore được chứng minh trên fixture. Kết quả đó không chứng minh khả năng quay ngược dữ liệu demo đến thời điểm trước V15. DB production và MoMo thật nằm ngoài đợt kiểm chứng.

Khi cần rollback ứng dụng, giữ schema và sequence V16. Trên QA, ứng dụng từ origin/main trước CORE-01 đã chạy lại test checkout COD trên schema V16, gồm đặt, truy cập và xử lý đơn. Chỉ đường COD của binary cũ được kiểm chứng. Trong khoảng chạy binary cũ, đơn mới có thể tiếp tục mang mã BS. Khôi phục dữ liệu theo thời điểm là thao tác khác: dừng toàn bộ writer, chốt mốc, dùng bản sao lưu đã xác minh, restore sang schema riêng, đối soát đơn và payment sau snapshot, cùng mốc sequence cao nhất đã cấp. MariaDB DDL có thể commit từng câu. Nếu migration thất bại giữa chừng, giữ hiện trạng để kiểm tra object và checksum trước khi khôi phục hay lập migration tiếp theo.

**Lệnh cho owner.** Với demo hiện tại chỉ cần đối chiếu lịch sử. Nếu về sau owner có một bản demo V15 đã xác minh backup và restore, tại thư mục repo có đúng V15/V16, JDK 21 và credentials demo qua môi trường hoặc .env, lệnh chạy là:

```powershell
$env:DB_URL = 'jdbc:mariadb://127.0.0.1:3306/beautyshop_demo'
.\scripts\p00.ps1 -Task migrate
```

Trước khi chạy trên một bản V15, kiểm tra V15 có đúng checksum và sáu trigger, V16 chưa ghi vào lịch sử, chưa tồn tại cột KH/TT hoặc object thu_tu_kh/thu_tu_tt tạo dở, và tài khoản migration có quyền tạo routine, trigger, sequence và sửa bảng. Lệnh migrate dùng Flyway và validate, không gọi seed. Mẫu dump của dự án có --single-transaction --routines --triggers. [Runbook backup và restore](../deployment/06-p10-demo.md) · [Mã lệnh migrate](../../scripts/p00.ps1)

## Phạm vi Git và Pull Request

Nhánh hiện tại feat/img-product-images trỏ đến 50164741a566ffe1dc04559f4ccf88ae4a01286f, trước origin/main cục bộ một commit ảnh. Candidate được xuất từ origin/main rồi chép đúng phần CORE-01. Không dùng branch ảnh làm nguồn toàn bộ PR. Căn cứ remote ở đây là ref có sẵn tại máy. Khi mở PR thực tế, cần đối chiếu lại head của nhánh đích.

[Danh sách đường dẫn stage](../qa/CORE-01/release/stage-files.txt) ghi từng file. Với order/customer-detail.html chỉ lấy hai hunk hiển thị mã trong flash và liên kết yêu cầu đổi trả. Khối payment-history của UI-01 ở giữa file được giữ trong working tree của task đó. Bản CORE-01 dùng fragment chung để hiển thị TT cho khách và giữ phần request ID/gateway cho Admin. Trên bản sạch, [patch hai hunk đã kiểm thử](../qa/CORE-01/release/customer-detail.patch) mô tả chính xác nội dung dành cho PR. Loại reference-pages.css, toàn bộ QA/ảnh/báo cáo UI-01, IMG-36 và commit ảnh. Không tìm thấy đường dẫn UI-02 trong git status của lần kiểm tra.

**Commit đề xuất:** `feat(core): chuẩn hóa mã hiển thị nghiệp vụ bằng sequence MariaDB`

**Tiêu đề PR đề xuất:** CORE-01 · Chuẩn hóa tám loại mã hiển thị và duy trì tra cứu dữ liệu cũ

**Nội dung PR đề xuất**

- Cấp mã theo tiền tố, ngày Việt Nam và sequence lưu trong MariaDB. Tái sử dụng cột đơn hiện có, bổ sung cột riêng cho bảy đối tượng còn lại.
- Giữ route, khóa, mã voucher, tham chiếu cổng và lịch sử. Các bản ghi cũ tiếp tục dùng giá trị tra cứu cũ. Giữ D47.
- Đính kèm kiểm kê demo chỉ đọc, test nâng cấp, quyền sở hữu, concurrency, restart, rollback và kết quả candidate tách từ origin/main.
- Demo đã ở V16 theo lịch sử thực tế. Không đưa backfill, dữ liệu runtime hoặc thay đổi UI độc lập vào PR.
