# BEAUTYSHOP — FINAL-ACCEPTANCE-01

Nghiệm thu ngày 03/12/2026, trên `audit/beautyshop-master-upgrade`, trong root do `git rev-parse --show-toplevel` trả về. Báo cáo kiểm chứng theo source, SQL, XML JUnit/Surefire và dữ liệu QA; không thực hiện Backup/Restore, không migrate hoặc ghi demo, không gọi provider live, không merge PR.

## Phiên bản và phạm vi

- SHA đầu vào: `f7cf44aaff0c3056e320a5486b60876cca34abff`.
- Main lúc bắt đầu: `afe42dbb82068830741a66c0fbb64e4567a4bbff`; main đồng bộ trong task: `d972defa8ef86702cb054bab4e6ad13423daf1d0` (PR #52).
- Merge main an toàn trong repository: `301b9b8`. Không có conflict; giữ các chỉnh sửa giao diện và test WWW của upstream. Không tạo worktree/bản sao source, clone, reset, clean hoặc force push.
- SHA cuối mã nguồn được đối chiếu: `4255850de236247128dd1f937e3f82228a52256f`. SHA snapshot khi dựng báo cáo: `de5f1f3ffc6567df9a1c68a0dc50b5232356863a`. SHA bàn giao/CI của HEAD PR được chốt ở `docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/runtime/handoff.json` và phần bàn giao; các commit sau mã nguồn chỉ cập nhật tài liệu/bằng chứng khi đúng như manifest Git.
- Đã đọc README, SRS, BR, ERD, DECISIONS, thiết kế order/payment/inventory, toàn bộ báo cáo master, business-matrix/skip-coverage JSON và ba hợp đồng deployment. Đối chiếu đủ 28 nhóm và mọi đường dẫn trong ma trận: `business-matrix-crosscheck.json`, không thiếu file.
- Bảy phase đã có commit: `4d32844`, `9531ba8`, `fe90b30`, `3ec99f6`, `345a280`, `eff3d0e`, `463df11`; `f7cf44a` là bàn giao. File workspace rule đã có trong AGENTS.md, không thêm trùng.

## Ma trận gate

| Gate | Kết quả | Căn cứ và giới hạn |
|---|---|---|
| 01 Git/bảo toàn | PASS | Đúng branch; giữ untracked đầu vào; commit đủ 7 phase; đồng bộ main mới; không trùng PR lúc kiểm tra. |
| 02 Flyway V34 | PASS cho tuyến sạch/V33; chặn các DB không tương thích | Hai checksum khác nhau, manifest và schema QA được kiểm thực; demo chỉ SELECT. Fixture TIME giữ cách ly. |
| 03 Test thiếu | PASS phân loại và các ca khả thi; 1 ca legacy BLOCKED | 32/37 mục được đóng bằng 49 invocation; 4 ngoài phạm vi; BSON current roundtrip PASS, thiếu binary cũ cho hai chiều còn lại. |
| 04 Excel | PASS | 13 endpoint, POI/DB/role/filter/all; dòng tiền, cap, đồng thời, cleanup và hai regression mới. |
| 05 Analytics | PASS trong phạm vi Chrome QA + backend | 390/768/1440, lần đầu on/off, hai tab, restart, CSRF, TTL, lỗi DB và redirect. Không chứng nhận WCAG toàn site. |
| 06 AI/RAG | PASS QA mock; LIVE NOT RUN | CSV preview/DRAFT, idempotency, APPROVED, hash, worker, giá/tồn hiện hành, guard. |
| 07 SKU/vận chuyển | PASS QA | Preview, stale/concurrency, rollback, replay, snapshot/BR21, IDOR và giờ VN; Chrome thật. |
| 08 Bảo mật | PASS phạm vi scan; giới hạn transcript cũ | Không phát hiện credential thật trong tracked/new blobs/artifact được scan; không truy vấn hoặc in lại hash xác thực. |
| 09 CI/PR | PASS | PR #53; CI SHA `de5f1f3ffc6567df9a1c68a0dc50b5232356863a`. Không auto merge. |

Gate 03 không dùng để khẳng định binary package cũ đã đạt. Kiểm đó cần artifact legacy ngoài phiên, không có thay đổi namespace/model review trong mã chạy của PR này; giữ là giới hạn không chặn việc review code hiện tại. Nếu quy trình phát hành yêu cầu rollback sang binary đó, bước rollback vẫn BLOCKED. Không thay điều kiện skip hoặc assertion nghiệp vụ để giấu ca chưa chạy.

## Flyway V34 — lịch sử và database

Flyway 11.7.2 `ChecksumCalculator` thực tế cho V34 mới `V34__cap_nhat_sku_va_van_chuyen.sql`: **-200607138**. V34 TIME `V34__gio_viet_nam.sql` tại `5ce4e9d`: **1107788507**. Migration TIME được gỡ tại merge `3a87bad`; tìm bằng full-history, các blob/ref và đối chiếu tài liệu BEAUTYSHOP-TIME-02. `git-current.json`, `migration-manifest.json`, `v34-checksums.json` chứa chi tiết. Không đổi tên V34, không sửa V1–V33, không repair hoặc viết lại history.

QA sạch chạy **31 migration**, validate; QA khác nâng V33→V34 đúng **1 migration**, lần sau **0**. Toàn bộ version/script/checksum cũ giữ nguyên và trùng tuyến fresh; tiền và thời điểm UTC của đơn SHIPPING mẫu giữ nguyên. Tên schema riêng nằm trong `v34-qa.json`; server loopback **33491**, datadir nằm dưới thư mục runtime của task, process đã dừng sau mỗi lượt. Hibernate validate được thực hiện trong các integration context.

Hai fixture `fi03_vn_seed`/`fi03_vn_time` từng có V34 TIME theo history TIME-02. Không hiện diện trong các schema có thể đọc trên server 3306 của phiên này; không khai báo đã validate lại chúng. Về lineage đã biết, chúng không tương thích với V34 mới và bị chặn deploy. Kế hoạch: giữ cách ly; đối soát nguồn/trigger/history từng schema, owner duyệt thiết kế chuyển đổi riêng nếu cần tái sử dụng. Không tự tạo migration cầu nối hoặc trừ giờ hàng loạt. Backup/Restore không được thực hiện.

Các schema hiện hữu chỉ được đọc `version/description/script/checksum/success` và số lượng tổng hợp, không khởi tạo Spring context/migrate. “Khớp lịch sử” chỉ xác nhận các migration đã áp dụng khớp manifest; không chứng minh dữ liệu/schema vật lý hoặc runtime của bản này đã được nghiệm thu.

| Schema trên 3306 | So manifest | Version cuối |
|---|---|---:|
| `beautyshop_demo` | KHÔNG TƯƠNG THÍCH | 17 |
| `beautyshop_demo_20261202` | Khớp lịch sử | 33 |
| `beautyshop_demo_v17` | Khớp lịch sử | 20 |
| `core01_qa_20261130_0119` | Khớp lịch sử | 15 |
| `core01_qa_20261130_0121` | KHÔNG TƯƠNG THÍCH | 15 |
| `core01_qa_20261130_0124` | KHÔNG TƯƠNG THÍCH | 15 |
| `core01_qa_20261130_0124_restore` | KHÔNG TƯƠNG THÍCH | 15 |
| `core01_qa_20261130_0130` | KHÔNG TƯƠNG THÍCH | 15 |
| `core01_release_34b88d7de24a421a9c4218f616003c0e` | Khớp lịch sử | 16 |
| `qa_ai_knowledge_bulk_01_20261203` | Khớp lịch sử | 27 |
| `qa_ai_knowledge_bulk_02_20261203` | Khớp lịch sử | 27 |
| `qa_data_ai02_20261202` | Khớp lịch sử | 27 |
| `qa_data_ai02_bulk_02_20261203` | Khớp lịch sử | 27 |
| `qa_data_ai02_bulk_20261203` | Khớp lịch sử | 27 |
| `qa_data_ai02_provider_20261202` | Khớp lịch sử | 27 |
| `qa_data_ai02_transition_20261202` | Khớp lịch sử | 27 |
| `qa_master_20261203_061512` | Khớp lịch sử | 33 |

`beautyshop_demo_20261202` khớp đủ lịch sử tới V33, đủ điều kiện **xét tuyến upgrade**, chưa được migrate. `beautyshop_demo` có V17 thất bại/checksum cũ; các fixture core01 checksum V15 khác cũng không được dùng. Chi tiết sai khác ở `database-compatibility.json`. Không chạy ứng dụng bản mới trên DB bị chặn.

## Test chưa có PASS và số chạy mới

Đối chiếu gốc: 276 SKIPPED, 239 có manifest PASS ở lượt master, 37 chưa có PASS. Sau đợt này, **32 mục mới PASS = 49 invocation thực tế**, gồm đầy đủ **17 version nguồn** của bootstrap migration và **2 version nguồn** của migration auth. Cộng với bằng chứng cũ: **271/276** mục có PASS đối chiếu. Không gộp 239 bằng chứng trước task thành các test mới chạy.

Còn **4 NOT RUN (EXCLUDED_BACKUP_RESTORE)** và **1 BLOCKED**: `ReviewBsonCompatibilityTest#documentRoundTripAcrossPackageVersions`, thiếu binary chứa `com.beautyshop.entity.DanhGia_Document` cho `old-write` và `old-read`. Chiều `new-roundtrip` với hai document BSON legacy tổng hợp trên mongod QA riêng **PASS**, không được dùng để tuyên bố đủ ba phase. Không xóa/vô hiệu hóa các test ngoài phạm vi. Bảng 37 mục và invocation/XML chính xác:

| # | Class / method | Nhóm | Kết quả | Bằng chứng / dependency |
|---:|---|---|---|---|
| 1 | `OpenAi04WebsiteTest#catalogEvidenceAndCartRenderThroughChat` | AI/RAG P1 | PASS | openai04-r2 (1 invocation) |
| 2 | `OpenAiWebsiteTest#reindexAndAnswerThroughWebsite` | AI/RAG P1 | PASS | openai-http-r2 (1 invocation) |
| 3 | `LocalDatabaseMigration_MariaDb_Test#nangCapV19CapMaSanPhamCuVaGiuSku` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 4 | `LocalDatabaseMigration_MariaDb_Test#nangCapV17GiuMaVoucherDonHangVaLichSu` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 5 | `LocalDatabaseMigration_MariaDb_Test#nangCapV18GiuDuongDanAnhBienThe` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 6 | `LocalDatabaseMigration_MariaDb_Test#nangCapVaGiuNguoiDungTuLichSuChinhThuc(int)` | Migration/auth P0 | PASS | migrations-after (17 invocation) |
| 7 | `LocalDatabaseMigration_MariaDb_Test#tuChoiChecksumKhongKhopTruocKhiChayBanMoi` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 8 | `LocalDatabaseMigration_MariaDb_Test#tuChoiSchemaCuKhongCoLichSu` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 9 | `MariaDbCollationPreflight_MariaDb_Test#blocksEmptyMismatchBeforeHistoryCreation` | Migration/auth P0 | PASS | collation (1 invocation) |
| 10 | `MariaDbCollationPreflight_MariaDb_Test#recognizesRealFailedMigrationAndPreservesPartialDdl` | Migration/auth P0 | PASS | collation (1 invocation) |
| 11 | `MariaDbCollationPreflight_MariaDb_Test#usesExistingParentAtV16AndVerifiesCompletedV17` | Migration/auth P0 | PASS | collation (1 invocation) |
| 12 | `AnhDaiDienSanPham_MariaDb_Test#trinhDuyetThucUploadXemTruocVaResponsive` | Commerce/UI P0 | PASS | browser-images-auth (1 invocation) |
| 13 | `BanSaoFixture_MariaDb_Test#dumpVaPhucHoiSqlBsonIndexVaAnhSangDichRieng` | Commerce/UI P0 | NOT RUN | EXCLUDED_BACKUP_RESTORE; tests retained unchanged |
| 14 | `GoiYPhoBienDemoReport_Test#inBangDiemTop5` | Commerce/UI P0 | PASS | popular (1 invocation) |
| 15 | `HoanTien_MariaDb_Test#webKitRefundSsr` | Commerce/UI P0 | PASS | browser-refund-final (1 invocation) |
| 16 | `HoanTienMigration_MariaDb_Test#freshTuV1VaValidate` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 17 | `HoanTienMigration_MariaDb_Test#nangV11CoAttemptVaV12CoYeuCauCho` | Migration/auth P0 | PASS | migrations-after (1 invocation) |
| 18 | `KhuyenMaiEmail_MariaDb_Test#doiTraNhieuMucChiNhapPhanDuBanVaGiuNguyenThanhToan` | Commerce/UI P0 | PASS | marketing-upgrade (1 invocation) |
| 19 | `KhuyenMaiEmail_MariaDb_Test#haiYeuCauDongThoiKhongVuotSoLuongDaMua` | Commerce/UI P0 | PASS | marketing-upgrade (1 invocation) |
| 20 | `KhuyenMaiEmail_MariaDb_Test#nangCapV16KhongBatConsentCu` | Commerce/UI P0 | PASS | marketing-upgrade (1 invocation) |
| 21 | `KhuyenMaiEmail_MariaDb_Test#backupCanAllowlistVaCsrf` | Commerce/UI P0 | NOT RUN | EXCLUDED_BACKUP_RESTORE; tests retained unchanged |
| 22 | `LichSuTuVan_Mongo_Test#restoreDeletedAndExpired` | AI/RAG P1 | NOT RUN | EXCLUDED_BACKUP_RESTORE; tests retained unchanged |
| 23 | `MaNghiepVu_MariaDb_Test#capMaQuaNgayRollbackVaNhieuKetNoi` | Migration/auth P0 | PASS | collation (1 invocation) |
| 24 | `MongoTat_MariaDb_Test#trangChinhVanChayKhiMongoTat` | Mongo/review P1 | PASS | mongo-off (1 invocation) |
| 25 | `NhapCatalog_MariaDb_Test#smokeTrinhDuyet1440Va390` | Commerce/UI P0 | PASS | browser-images-auth (1 invocation) |
| 26 | `OAuth2Callback_MariaDb_Test#webKitKhoaMoBaPhuongThuc` | Commerce/UI P0 | PASS | browser-images-auth (1 invocation) |
| 27 | `OAuth2Callback_MariaDb_Test#webkitDatLaiMatKhauVaXacThucLaiGoogleTrenHaiTab` | Commerce/UI P0 | PASS | browser-images-auth (1 invocation) |
| 28 | `ThongBaoKhuyenMai_MariaDb_Test#webKitSoanGuiVaDocHaiTabKhongJs` | Commerce/UI P0 | PASS | browser-refund-final (1 invocation) |
| 29 | `ThuVienAnhSanPham_MariaDb_Test#trinhDuyet1440Va390` | Commerce/UI P0 | PASS | browser-images-auth (1 invocation) |
| 30 | `TuVanFaq_MariaDb_Test#webKitFaqVaTrangThaiChuaKiem` | AI/RAG P1 | PASS | browser-refund-final (1 invocation) |
| 31 | `TuVanRag_MariaDb_Test#webKitReindexAdmin` | AI/RAG P1 | PASS | browser-refund-final (1 invocation), rag-browser-r2 (1 invocation) |
| 32 | `XacThucMigration_MariaDb_Test#baoToanIdLichSuVaChiChuyenDanhTinhCoBangChung(int)` | Migration/auth P0 | PASS | auth-upgrade (2 invocation) |
| 33 | `MongoDanhGia_Store_Test#taoMauSaoLuu` | Mongo/review P1 | NOT RUN | EXCLUDED_BACKUP_RESTORE; tests retained unchanged |
| 34 | `MongoDanhGia_Store_Test#khoiDongKhiMongoTatRoiTaoIndexTruocGhiSauPhucHoi` | Mongo/review P1 | PASS | mongo-recovery-r2 (1 invocation) |
| 35 | `ReviewBsonCompatibilityTest#documentRoundTripAcrossPackageVersions` | Mongo/review P1 | BLOCKED | bson-current-only (1 invocation) |
| 36 | `DanhTinhOAuthSchema_MariaDb_Test#archiveKhongCapQuyenOauthChoAdmin` | Migration/auth P0 | PASS | oauth-schema (1 invocation) |
| 37 | `DanhTinhOAuthSchema_MariaDb_Test#dangNhapVaChuyenPhuongThucTrenSchemaMoi` | Migration/auth P0 | PASS | oauth-schema (1 invocation) |


Tất cả lượt thành công dưới đây có XML đã bỏ properties/system-out/system-err và nội dung có thể chứa credential; giữ nguyên identity, số ca và trạng thái. Parser chỉ nhận suite đã chạy và mtime sau lúc bắt đầu, compilation failure ghi 0 test. PASS/FAIL/ERROR/SKIPPED là kết quả thực, NOT RUN/BLOCKED là phân loại dependency. Không dùng XML tồn dư từ lượt trước.

| Lượt | PASS | SKIPPED |
|---|---:|---:|
| auth-upgrade | 2 | 0 |
| browser-images-auth | 5 | 0 |
| browser-refund-final | 4 | 0 |
| bson-current-only | 1 | 0 |
| collation | 6 | 0 |
| commerce | 119 | 7 |
| consent-vector-final | 8 | 0 |
| default | 389 | 276 |
| export-final | 21 | 0 |
| export-original | 4 | 0 |
| export-r3 | 19 | 0 |
| export-reconciled | 21 | 0 |
| final-default | 391 | 285 |
| knowledge | 25 | 0 |
| marketing-upgrade | 3 | 0 |
| migrations-after | 24 | 0 |
| mongo-off | 1 | 0 |
| mongo-recovery-r2 | 1 | 0 |
| oauth-schema | 2 | 0 |
| openai-http-r2 | 1 | 0 |
| openai04-r2 | 1 | 0 |
| popular | 1 | 0 |
| postmerge-commerce | 31 | 3 |
| postmerge-default-r2 | 401 | 286 |
| postmerge-export | 21 | 0 |
| rag-browser-r2 | 6 | 0 |
| release-default | 401 | 287 |
| sku-two-admins | 5 | 1 |
| v34 | 2 | 0 |

Các lượt có ca trùng nhau; không cộng cột PASS để suy số chức năng. `646` identity Surefire khác nhau có PASS trong các lượt thành công lưu ở thời điểm dựng báo cáo. Các lượt FAIL/ERROR ban đầu được giữ riêng, không thay kết luận bằng cách xóa log hoặc sửa assertion cho xanh.

## Excel — 13 endpoint thực

Mỗi endpoint được Admin tải, mở bằng Apache POI, kiểm filter và `all=true`, tham số trang 99, Guest và hai Customer bị từ chối. Toàn bộ projection có kiểm số dòng với MariaDB/MongoDB; những cột tiền được đối chiếu DB ở modules có tiền. Các module không có tiền là N/A cho kiểm tiền. Đơn và SKU giữ kiểu STRING, gồm số 0 đầu; không có cell FORMULA, không xuất liên hệ/hash/token/chứng từ riêng. Xem `excel-endpoints.json`, `export-orders-verified.xlsx` và XML `export-original`, `postmerge-export`.

| Endpoint | Admin | Guest / Customer A / Customer B | Bộ lọc |
|---|---|---|---|
| `/admin/exports/orders.xlsx` | PASS | từ chối / từ chối / từ chối | orderId + trạng thái + ngày VN |
| `/admin/exports/products.xlsx` | PASS | từ chối / từ chối / từ chối | product/category/brand/active |
| `/admin/exports/payments.xlsx` | PASS | từ chối / từ chối / từ chối | orderId + trạng thái |
| `/admin/exports/revenue.xlsx` | PASS | từ chối / từ chối / từ chối | from/to + ngày thu/chi |
| `/admin/exports/users.xlsx` | PASS | từ chối / từ chối / từ chối | q/role/active |
| `/admin/exports/vouchers.xlsx` | PASS | từ chối / từ chối / từ chối | q/active |
| `/admin/exports/returns.xlsx` | PASS | từ chối / từ chối / từ chối | orderId |
| `/admin/exports/refunds.xlsx` | PASS | từ chối / từ chối / từ chối | orderId |
| `/admin/exports/inventory.xlsx` | PASS | từ chối / từ chối / từ chối | product/category/brand/active |
| `/admin/exports/reviews.xlsx` | PASS | từ chối / từ chối / từ chối | product/stars/status |
| `/admin/exports/knowledge.xlsx` | PASS | từ chối / từ chối / từ chối | sku/state/field/name; mặc định DRAFT |
| `/admin/exports/rag.xlsx` | PASS | từ chối / từ chối / từ chối | jobState |
| `/admin/exports/analytics.xlsx` | PASS | từ chối / từ chối / từ chối | from/to + retention 30 ngày |

Orders có 23 đơn, 23 dòng SKU trong fixture đầy đủ khi page=9; tổng đơn **2.760.000đ**, tổng giá đơn vị snapshot **2.300.000đ**, tồn 9−2=7 và ngày UTC được đổi sang VN đúng ranh giới. Hai Customer khác nhau không làm lẫn phạm vi đơn xuất bởi Admin. `all` đối chiếu đủ tổng hàng trong DB và bỏ bộ lọc.

Doanh thu có fixture COD, đơn hủy đã thu, MoMo MOCK, REFUND_PENDING và REFUNDED với ledger SUCCEEDED. Tại ngày VN 02–04/10: thực thu **400.000đ**, hoàn thực tế **100.000đ**, chờ hoàn **100.000đ**, doanh thu vận hành **100.000đ**. Khoản thu ghi ngày 02/10, khoản hoàn ghi ngày 04/10. MOCK không cộng, đơn hủy không vào doanh thu vận hành nhưng vẫn có dòng tiền thật để đối soát. Giữ nguyên quyết định REFUND và chính sách doanh thu.

Cap được kiểm: **10.000 dòng chấp nhận**, **10.001 từ chối**, toàn workbook tính tổng dòng; dữ liệu nén vượt **20 MB** bị từ chối; hai tác vụ cùng chạy, tác vụ thứ ba HTTP **429**, slot phục hồi sau lỗi. Spill được dọn cả khi lỗi, không còn file trong `runtime-private/exports`. Audit SUCCESS khớp số file (20 trong fixture gốc), FAILED khi vượt cap; audit chỉ có loại/actor/số dòng/hash filter.

Hai lỗi chứng minh và sửa: metadata từng chép nguyên q chứa email (regression FAIL trước, PASS sau); endpoint knowledge mặc định từng xuất cả APPROVED khi thiếu state (FAIL trước, PASS sau). Nay metadata chỉ ghi tên trường và digest; knowledge mặc định DRAFT, all vẫn xuất tất cả và state tường minh giữ nguyên. Không đổi chính sách dữ liệu/tiền.

## Analytics consent

Chrome headless với profile mới trong repository, theo xác nhận của user sau khi Browser plugin không kết nối được. PASS 390/768/1440 không overflow, form thay đổi đóng sau lưu, đồng ý/từ chối lần đầu, điều hướng trực tiếp, refresh, restart, đồng bộ hiệu lực hai tab và bàn phím mở disclosure. Accessibility tree có DisclosureTriangle mang tên “Thay đổi lựa chọn”. Đã xem ảnh 390 px; ba ảnh tại `docs/ui/screenshots/BEAUTYSHOP-FINAL-ACCEPTANCE-01/`.

Backend MariaDB + MockMvc kiểm cookie HttpOnly/SameSite/Secure, TTL 30 ngày, cookie UUID giả/hết hạn, rút đồng ý ngừng nhận/ghi sự kiện, CSRF và token sai, return path nguy hiểm, lỗi DB/transaction không phát cookie hoặc success flash. `analytics-browser.json`, XML consent/default và `AnalyticsConsentPagesTest` là bằng chứng. Chưa chạy trình đọc màn hình chuyên dụng hoặc chứng nhận WCAG toàn site; không thay giao diện theo sở thích.

## AI/RAG và dữ liệu

CSV research 32 dòng và review 32 dòng đọc UTF-8/RFC4180, SKU/source được đối chiếu bởi fixture. CLI preview không ghi, apply chỉ DRAFT, lặp không trùng, Admin khóa/UTF-8 lỗi/HTTP nguồn bị chặn. DRAFT không thành nguồn kiến thức sâu. Tests dùng dữ kiện APPROVED tổng hợp có nhãn QA; việc đọc/duyệt mô phỏng CSV trong transaction fixture được rollback, không phê duyệt dữ liệu vận hành hoặc demo.

Worker/hash/model/dimension và các trạng thái PENDING/RUNNING/READY/RETRY/FAILED/DISABLED/INACTIVE được kiểm qua fixture. Chat đọc nguồn cho phép, giá/tồn hiện tại từ MariaDB, chống PII/prompt injection và kiểm đúng SKU/biến thể. HTTP Responses/Embeddings chỉ gọi stub loopback; browser RAG ops cũng PASS. Đã sửa fixture provider cũ chỉ ghi loại da vào catalog legacy: nay cấp dữ kiện APPROVED tổng hợp theo đúng contract hiện hành, giữ assertion gợi ý/giá/tồn.

| Môi trường / thời điểm | DRAFT | APPROVED | READY | Vector thực tế | Provider |
|---|---:|---:|---:|---:|---|
| QA knowledge kết thúc suite | 66 | 18 | 21 | JSON 0 do fixture vector chủ động xóa chỉ mục ở cuối | mock |
| QA vector tại điểm kiểm | N/A | N/A | N/A | 1 trước clear, 0 sau clear | 3 embedding batch mock; cùng hash không gọi lại, đổi model/dimension mới gọi |
| QA OpenAI HTTP mock, sau fixture | 0 (fixture dọn) | 0 (fixture dọn) | 0 | JSON 6 | 5 embedding batch + 4 Responses mock |
| Demo `beautyshop_demo_20261202`, chỉ SELECT | 206 | 7 | 31 | JSON 42 | Lịch sử provider của demo NOT VERIFIED; không gọi trong task |

Các số cuối suite không suy ra mọi READY hiện có vector; kiểm vector/hash được ghi ở checkpoint riêng. Số mock trên là những fixture có bộ đếm đo cụ thể, không phải tổng mọi mock của toàn bộ lượt. **Live calls trong task = 0**. Không có ngân sách/API key live được sử dụng. MoMo sandbox/live, OpenAI live, giao vận/provider thật, thư thật và chứng từ thực chi không được nghiệm thu bởi mock.

## UPDATE SKU và vận chuyển

MariaDB và Chrome kiểm preview không ghi, hash/version, đổi tồn sau preview, mẫu cũ, rollback khi SKU thứ hai có nghĩa vụ mới, hai xác nhận đồng thời chỉ một biên nhận, retry sau biến động tồn không ghi đè, mã SP/SKU cố định, không thêm SKU/UPSERT, snapshot đơn giữ nguyên, chặn ngừng SKU theo BR21, công thức/file sai, role và CSRF. Test `twoIndependentAdminsCannotOverwriteEachOthersSkuPreview` dùng hai Admin/preview độc lập chạy đồng thời: đúng một người ghi, người kia nhận 409, giá và actor trong biên nhận khớp người thắng. Chưa đo tải browser nhiều người ngoài fixture này.

Vận chuyển chỉ cập nhật khi SHIPPING; mã vận đơn, hãng, bàn giao, ETA và ghi chú thất bại được lưu. Payload lặp không thêm history/audit; version cũ/future bị chặn; DELIVERED chặn sửa. Lịch sử bắt đầu/cập nhật/hoàn tất là 3 mốc cùng actor, tiền không đổi, Customer khác 404. Nhập 01/12 23:30 VN lưu UTC 16:30; ngày lịch không dịch múi giờ. Giao vẫn thủ công, không gọi hãng vận chuyển thật.

## Bảo mật và thông tin xác thực

Scanner chỉ xuất loại/vị trí/số lượng, không xuất giá trị. Đã quét tracked files, blob của commit mới và artifact master/final theo pattern MariaDB native password verifier, BCrypt, API token/private key và so khớp kín password DB trong môi trường. `security-scan.json` ghi số thực và giới hạn. Log mới được bỏ dòng password, authorization, cookie, CSRF; XML public bỏ properties và output. Không truy vấn mysql.user, SHOW GRANTS hoặc in lại hash cũ.

Theo báo cáo master, thông tin từng xuất hiện là **password verifier/hash xác thực MariaDB**, không phải mật khẩu rõ. Không tìm thấy giá trị phù hợp trong Git/artifact được scan. Mức độ tạm đánh giá **MEDIUM** cho verifier trong transcript cục bộ; nâng **HIGH** nếu transcript công khai hoặc tài khoản có quyền cao. Không có quyền xác minh toàn bộ transcript công cụ cũ nên không kết luận đã thu hồi mọi bản sao. Nếu transcript từng được chia sẻ cho bên không tin cậy, coi là nguy cơ dò password ngoại tuyến; owner giới hạn truy cập bản ghi và lên lịch đổi credential/quyền của tài khoản liên quan. Không tự đổi password DB đang chạy.

## CI, PR và bàn giao

Workflow business có 5 job/schema độc lập: commerce, export gốc, export acceptance, V34, knowledge; MariaDB 11.4/MongoDB 7, JDK 21. Full fetch để test đọc đúng blob TIME cũ. Xuất JSON và XML đã loại properties/output. CI mặc định và Docker team stack được giữ. Local dùng MariaDB 12.2.2/MongoDB 6.0; kết quả local không thay thế kết quả Actions khác version.

PR Draft [#53](https://github.com/tuanank5/cosmetics_shop/pull/53), base main; mergeable, autoMergeRequest=null. GitHub connector tạo PR bị 403; CLI đã tạo thành công sau kiểm trùng. CI trên SHA `de5f1f3ffc6567df9a1c68a0dc50b5232356863a`: PASS. Các commit bàn giao sau đó chỉ cập nhật tài liệu/bằng chứng; kết quả CI đúng HEAD cuối được lưu riêng trong runtime/handoff.json và [checks của PR](https://github.com/tuanank5/cosmetics_shop/pull/53/checks). **Chưa tự merge.** Các trạng thái sẵn sàng độc lập:

- READY_TO_MERGE: **ĐẠT về kỹ thuật trong scope PR**; code và các gate khả thi PASS, không có migration blocker trên tuyến fresh/V33. PR giữ Draft để owner xem nghiệm thu; không tự merge. Giới hạn legacy BSON ở trên không xác nhận khả năng rollback binary cũ.
- READY_FOR_DEMO: **CHƯA ĐẠT cho phiên bản mới**, vì demo chưa migrate V34/chưa chạy hành trình trên demo sau upgrade; QA không thay thế demo.
- READY_FOR_LIVE: **CHƯA ĐẠT**, provider thật, IPN HTTPS, chứng từ/kênh vận hành thật chưa được nghiệm thu. Không tuyên bố LIVE_READY.

Lệnh chạy lại từ root: `powershell -NoProfile -File docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/run.ps1 -Phase <tên> -Isolated -Tests '<classes>' [-Extra <flags.ps1>]`; schema/process mới, không dùng demo. `remaining.ps1`, `browser-batch.ps1`, `browser-retry.ps1`, `postmerge.ps1` ghi chính xác phạm vi mỗi lượt; đọc các lượt lỗi như bằng chứng trước sửa, không chạy lại toàn batch cũ để làm deployment. `reconcile.py` dựng đối chiếu 37 ca từ XML đã trích; `report.py` dựng bảng nghiệm thu.

## Vấn đề còn lại và giới hạn phát hành

1. BSON legacy: thiếu binary cũ cho old-write/old-read; current new-roundtrip PASS. Không có thay đổi namespace/model review trong runtime PR, nên không coi thiếu kiểm rollback binary cũ là lỗi mới của scope này. Nếu cần cam kết rollback đó, vẫn BLOCKED cho tới khi có artifact và chạy đủ ba phase.
2. Demo chưa áp dụng V34/chưa UAT bản mới. Không đánh đồng QA hoặc Docker CI với demo đang vận hành.
3. MoMo sandbox/live, OpenAI live, OAuth/email thật, hãng vận chuyển thật và chứng từ thực chi còn chưa nghiệm thu; không sử dụng ngân sách live trong task.
4. Fixture TIME V34 và các schema checksum lệch/failed được cách ly theo bảng tương thích; không có quyền chuyển đổi/deploy chúng trong task này.
5. Sự cố password verifier trong transcript cũ cần owner quản lý quyền truy cập/rotation nếu từng chia sẻ; không có bằng chứng trong Git/artifact được scan, không tự đổi password.
6. Chưa có chứng nhận trình đọc màn hình/WCAG toàn site, thử tải production hay thiết bị vật lý; giới hạn cap/concurrency chỉ là những ca QA được mô tả.

Các đầu ra bắt buộc: `docs/reviews/BEAUTYSHOP-FINAL-ACCEPTANCE-01.md`, `docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/`, `docs/ui/screenshots/BEAUTYSHOP-FINAL-ACCEPTANCE-01/`. Runtime/log cục bộ bị Git ignore, không có secret được chủ động đưa vào báo cáo.

### GitHub Actions đã đối chiếu

| Workflow / event | Kết quả | Run |
|---|---|---|
| Maven CI / pull_request | success | [run 47023543221](https://github.com/tuanank5/cosmetics_shop/actions/runs/47023543221) |
| Business integration QA / pull_request | success | [run 47023543385](https://github.com/tuanank5/cosmetics_shop/actions/runs/47023543385) |
| Docker team stack / pull_request | success | [run 47023543212](https://github.com/tuanank5/cosmetics_shop/actions/runs/47023543212) |
| Maven CI / push | success | [run 47023455145](https://github.com/tuanank5/cosmetics_shop/actions/runs/47023455145) |
| Docker team stack / push | success | [run 47023455057](https://github.com/tuanank5/cosmetics_shop/actions/runs/47023455057) |

Business matrix trên MariaDB 11.4/MongoDB 7: commerce 69 PASS/3 SKIPPED, export 4 PASS, export acceptance 21 PASS, V34 2 PASS, knowledge 25 PASS. Tổng 121 PASS/3 SKIPPED; 19 XML suite đã tải về `ci/de5f1f3/`. Không cộng trùng với các lượt local.
