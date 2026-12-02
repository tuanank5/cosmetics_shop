# Kế hoạch tinh giản và kiểm thử theo giai đoạn

Mỗi giai đoạn là một thay đổi độc lập sau phê duyệt. Chuẩn so sánh là mã tại `16cb28d` và hai cấu hình schema trong bảng dưới. Việc có thể bỏ một thành phần trong repository không tự cấp quyền đổi dữ liệu của hệ thống đang vận hành.

| Phạm vi | Hiện tại | Sau bước ít rủi ro | Kịch bản nếu cả R1–R3 được chứng minh và duyệt |
|---|---:|---:|---:|
| Bảng lõi / cột | 57 / 361 | 57 / 361 | 57 / 358 |
| Bảng có native vector / tổng cột | 58 / 374 | 58 / 374 | 58 / 368 |
| Kiểu Java main / method khai báo (không gồm constructor) | 416 / 1.398 | 416 / 1.397 nếu bỏ buocTiepTheo | 416 / 1.397 nếu chỉ áp các thay đổi đã định lượng |
| Module Maven triển khai | 1 | 1 | 1 |
| Chuyển một query vector sang text để bind | 2 lần mỗi lần search | 1 nếu duyệt O1 | 1 |
| Cập nhật timestamp riêng khi đi qua luuSoLuong hoặc xoaCacMuc | 1 UPDATE mỗi lần | 1 | 0 nếu duyệt R2 |
| Tài nguyên ScrollTrigger | 44.694 byte JS trước khi nén JAR | Giữ | Có thể giảm 44.694 byte tài nguyên nếu duyệt riêng, độc lập R1–R3 |

Không dùng mức giảm byte tài nguyên để ước lượng byte tải mạng, dung lượng DB được hoàn trả hoặc tốc độ checkout.

## 1. Dọn mã có bằng chứng trực tiếp

- Bỏ hai import ở Checkout_Controller và BangChungDoiTra_Service. Kiểm chứng compile, `CheckoutPagesTest` và đường upload hợp lệ/sai loại/quá giới hạn. Xem đường dẫn và phạm vi tác động ở [02_DEAD_CODE_AUDIT.md](02_DEAD_CODE_AUDIT.md).
- Bỏ riêng `ReturnStatus.buocTiepTheo()` và import List sau khi xác nhận phạm vi phân phối monolith. Cấm đụng enum values, tham số HTTP, SQL trạng thái và lệnh chuyển thật trong service. So tác vụ được phép của hai loại hồ sơ mới và hồ sơ V11, bao gồm retry, hai admin cùng xử lý, nhập lại hàng đúng một lần.
- Nếu gộp việc vệ sinh tài nguyên, bỏ đúng hai placeholder static đã nêu. So danh sách entries của JAR trước/sau và request favicon, app.js. Phục hồi bằng revert commit đơn lẻ. Lợi ích nhỏ nên có thể bỏ qua hẳn bước này.

## 2. Tối ưu cục bộ, giữ hợp đồng

- **O1**. Serialize và validate vector một lần trong `ChiMucVector_Repository.search`. So sánh danh sách ID, thứ tự, trường hợp cosine sát ngưỡng và đầu vào lỗi. Chạy fixture native=true trên MariaDB đủ phiên bản, native=false trên môi trường không hỗ trợ. Đo số lần serialize, phân bổ bộ nhớ và latency riêng; chấp nhận nếu kết quả trả về giữ nguyên.
- **ScrollTrigger**. So lịch sử quyết định UI với template hiện hành, kiểm usage đường dẫn tĩnh. Sau phê duyệt, thử JAR không kèm plugin trên trang chủ, product, login, hover, scroll và giảm chuyển động ở desktop/mobile. Giữ GSAP core và Swiper cho đến khi có đánh giá độc lập. Nếu có consumer ngoài, giữ đường dẫn tài nguyên.
- **Giỏ**. Trên fixture, ghi statement count trước/sau hai đường ghi. Chạy hai session sửa cùng SKU, merge cùng snapshot hai lần, đổi số lượng về 0, checkout COD rồi thử lại sau lỗi. Đối chiếu nội dung giỏ, chứng từ merge/trừ kho, khóa và kết quả rollback. Giữ mốc ngay_cap_nhat trong schema qua ít nhất một chu kỳ quan sát. Nếu vận hành có reader, duy trì mốc và đo lại lợi ích.

## 3. Đánh giá schema theo từng đề xuất

| Mục | Dữ liệu phải đối chiếu trước | Điều kiện qua và cách quay lại |
|---|---|---|
| R1 · OAuth V6 | Đếm NULL/non-NULL từng cặp và theo vai trò. Đếm cặp không khớp bộ ba user/provider/subject ở V7, kiểm việc hủy liên kết hợp lệ, xem runbook restore/rollback. Xuất **số lượng**, không xuất subject. | Giải thích hết sai lệch, xác minh không còn reader ngoài. Kiểm cài trắng và nâng cấp từ V6 có mật khẩu, OAuth và tài khoản đã liên kết hai provider. Bản chụp phục hồi phải giữ đúng cặp V6 trước khi drop. Chạy cả đăng ký/đăng nhập, reset và thu hồi phiên. |
| R2 · Mốc sửa giỏ | So mốc với lịch sử giỏ, báo cáo giỏ bỏ quên, external trigger và consumer CDC. Kiểm locking ở bước 2. | Nếu cần tương thích, dừng ở đo lường. Chỉ bỏ cột sau khi mọi bản app đang phục vụ đều chấp nhận schema mới. Rollback sau drop cần phục hồi mốc từ bản sao. |
| R3 · Metadata nguồn | Với từng bản ghi native, đối chiếu loai_nguon, ma_nguon, thu_tu với phép tách của apply, kể cả ID chứa nhiều dấu hai chấm. Kiểm catalog, FAQ, reindex sửa/xóa và nhu cầu kiểm tra trực tiếp. | Chuyển reader/writer tương thích trước, sau đó mới tạo migration trong location vector. Nếu còn app cũ ghi các cột này hoặc cột NOT NULL cũ bắt buộc app mới cung cấp, cần cửa sổ triển khai phối hợp hoặc bước mở rộng trung gian. Phục hồi bằng snapshot hoặc rebuild chỉ mục từ nguồn đã kiểm chứng. |

Áp dụng từng migration mới trong location phù hợp. Giữ checksum V1–V23. Đối chiếu `information_schema.columns`, FK, CHECK, UNIQUE, index, trigger, phiên bản Flyway cùng kết quả JPA validate. Chạy cả nâng cấp bản cũ và cài trắng trên fixture. Tách ngày triển khai schema và thời điểm hết hạn rollback của app. Mặc định giữ schema nếu chưa chứng minh giá trị vận hành của việc thu gọn.

## 4. Hồi quy và tiêu chí phát hành

| Nhóm | Ca kiểm cụ thể | Điểm vào |
|---|---|---|
| Build | `mvn test`, `mvn -DskipTests package`; kiểm số test thực chạy và bị skip theo cờ fixture | `.github/workflows/ci.yml:19–20` |
| Auth | Guest/Customer/Admin, CSRF, khóa/mở, phiên cũ, callback/liên kết và reset đã dùng | `OAuth2Callback_MariaDb_Test`, `XacThucMigration_MariaDb_Test`, `AdminBaoMatTaiKhoanPagesTest` |
| Checkout và tiền | Gộp giỏ một lần, hai SKU tranh lượng cuối, hai slot, COD rollback, IPN lặp, hết hạn và đối soát | `DonHangCOD_MariaDb_Test`, `PhieuGiamGia_MariaDb_Test`, `Momo_MariaDb_Test`, `MomoSignatureTest`, `MomoReconciliationJobTest` |
| Hậu mãi và nhật ký | Chủ sở hữu, review duy nhất, hai admin cùng duyệt, hồ sơ V11/V21, một lần nhập kho, hoàn có chứng từ, audit có trước/sau | `SauMua_MongoDanhGia_Test`, `KiemDinhDoiTra_MariaDb_Test`, `HoanTienMigration_MariaDb_Test` |
| Dữ liệu vận hành | Restore SQL/Mongo/ảnh/ledger trên môi trường cô lập, không hồi sinh lịch sử đã xóa. So manifest, checksum, biến thể cũ và snapshot hóa đơn | `BanSaoFixture_MariaDb_Test`, `scripts/backup/verify_restore.py`, `scripts/ai-history/reconcile-restore.js` |
| Giao diện và AI | Giỏ, checkout, PDP, Home 375/768/1440 px; fallback FAQ; provider fixture và native vector bật/tắt | `GioHangPagesTest`, `CheckoutPagesTest`, `BootstrapPagesTest`, `GiaoDienPagesTest`, `VectorMariaDbTest` |

Các phép thử trên là điều kiện **sau khi được phê duyệt triển khai**. Kết quả thực tế của lần kiểm toán hiện tại ghi ở báo cáo tổng quan.
