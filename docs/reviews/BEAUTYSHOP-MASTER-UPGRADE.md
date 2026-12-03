# BeautyShop — Master Business Audit & Upgrade

Ngày bắt đầu: 03/12/2026. HEAD đầu vào `afe42dbb82068830741a66c0fbb64e4567a4bbff`.
Nhánh thực hiện: `audit/beautyshop-master-upgrade`. `git fetch origin main` xác nhận HEAD khớp origin/main (0 ahead, 0 behind).

Chỉ thao tác trong root từ `git rev-parse --show-toplevel`. Không worktree, clone, reset, clean, push hoặc merge. Toàn bộ untracked đầu vào được giữ; danh sách ở `../qa/BEAUTYSHOP-MASTER-UPGRADE/git-initial.txt`. Quy tắc workspace đã có trong AGENTS.md nên không thêm trùng. Backup/Restore hoàn toàn ngoài phạm vi thay đổi.

## Phạm vi và cách đọc kết quả

Đã lập bản đồ 28 nhóm nghiệp vụ, xem [ma trận đầy đủ](../qa/BEAUTYSHOP-MASTER-UPGRADE/business-matrix.json). Mỗi nhóm ghi tuyến controller/service/repository/database/UI/security, quy tắc, file và test liên quan, ưu tiên, kết quả chạy theo phase và phần chưa xác minh. Có mã nguồn không đồng nghĩa hoàn thành; thiếu test không tự tạo thành lỗi.

PASS chỉ áp dụng cho test và môi trường đã chạy. SKIPPED giữ điều kiện JUnit thực tế; NOT RUN dành cho kiểm chứng chưa thực hiện; BLOCKED dành cho phụ thuộc ngoài phiên. Các kết quả fixture trước task chỉ là tài liệu tham khảo, không được tính lại thành PASS của task này.

## Phase 1 — CORE-QA

Baseline `mvn test`: **635 ca, 371 PASS, 0 FAIL, 0 ERROR, 264 SKIPPED**. [Từng ca và lý do skip](../qa/BEAUTYSHOP-MASTER-UPGRADE/baseline-results.json). Các nhóm bị gate gồm MariaDB, MongoDB, RAG/provider mock có bật riêng, migration, SMTP/outbox và browser. Không quy toàn bộ 264 ca thành thiếu kiểm thử.

MariaDB local 12.2.2 và MongoDB local có listener. Docker daemon chưa chạy. Tạo schema QA hoàn toàn mới; không nạp seed hoặc ghi database demo. Lượt fixture đầu bị chặn do collation QA khác server default (`BEAUTYSHOP_DB_COLLATION_MISMATCH`), chưa đi vào nghiệp vụ. Script đã đổi sang truy vấn collation utf8mb4 thực tế trước CREATE DATABASE. Giữ log lỗi để phân biệt lỗi môi trường với lỗi sản phẩm.

Lượt `phase1-r2`: **74 PASS, 0 FAIL, 0 ERROR, 0 SKIPPED** trên schema mới `qa_master_20261203_061512`. Bao gồm tranh SKU cuối và lượt voucher cuối bằng nhiều thread, rollback kho/voucher/giỏ, COD E2E, mua lại idempotent, chống IDOR đơn/địa chỉ, khóa tài khoản và thu hồi phiên, token và liên kết OAuth mock. [Kết quả từng ca](../qa/BEAUTYSHOP-MASTER-UPGRADE/phase1-r2-results.json). Không có lỗi core được chứng minh trong tập này; giữ transaction và chính sách hiện hành.

Chạy lệnh: `run-phase.ps1 -Phase phase1-r2 -Tests DonHangCOD_MariaDb_Test,PhieuGiamGia_MariaDb_Test,CatalogDonHang_MariaDb_Test,XacThuc_MariaDb_Test,XacThucDaPhuongThuc_MariaDb_Test,AdminOrderList_MariaDb_Test,SauMua_MariaDb_Test` (chuỗi test phải được quote khi chạy PowerShell). Kết quả OAuth chỉ thuộc mock. Các phase dùng chứng từ refund sẽ dùng thêm MariaDB process riêng, không tạo view fixture vào server demo.

## Các thiếu hụt được xác định ở đầu vào

- Analytics: `privacyContent` luôn chèn `choices` sau khi đã chọn; POST luôn redirect về privacy. Backend hiện kiểm consent trước ghi, dùng cookie HttpOnly/SameSite=Lax, TTL 30 ngày. Cần thay UX và xác thực return path.
- XLSX: POI và import CREATE đã có. Chưa tìm thấy export XLSX quản trị; cần cơ chế chung có audit, bộ lọc, cap và kiểu dữ liệu an toàn.
- Kiến thức: CSV tạo DRAFT, duyệt có snapshot/khóa, worker dùng APPROVED và hash. Chưa có CLI import tái sử dụng service.
- Vận chuyển hiện có luồng giao thủ công, chưa thấy tracking/carrier/ETA và lịch sử thất bại.
- Import UPDATE phải có hợp đồng riêng; không đổi CREATE thành UPSERT.

## Phase 2 — PAYMENT-REFUND

**48 PASS, 0 FAIL, 0 ERROR, 2 SKIPPED** từ 50 ca. [Kết quả](../qa/BEAUTYSHOP-MASTER-UPGRADE/phase2-results.json). MariaDB 12.2 riêng tại loopback:33392, datadir trong thư mục QA được bỏ qua Git; process dừng sau test. Schema ứng dụng mới và schema `refund_evidence` chỉ thuộc process QA này. Không tạo/thay view chứng từ trên server demo.

Đã chạy IPN sai chữ ký/số tiền, duplicate/concurrent callback, retry transport với cùng request, attempt mới sau từ chối, callback cũ/muộn, hết giữ hàng qua đối soát, hủy chạy đua callback, rollback hai slot, trả nhiều kiện/nhập đúng một lần, bảy ngày, quyền sở hữu, hoàn toàn phần gồm ship, chống chứng từ trùng, PENDING khi nguồn lỗi/không khớp, rollback cùng audit và ngày thực thu/hoàn độc lập. Các cảnh báo SQL constraint/duplicate trong log là đầu vào âm có assertion tương ứng, không phải lỗi test.

Hai ca SKIPPED là WebKit SSR return/refund cần cờ browser. MOCK chỉ chứng minh hợp đồng nội bộ; SANDBOX/LIVE vẫn BLOCKED_EXTERNAL. Không bật xác minh COD thực chi hoặc đổi trạng thái chứng từ thật. Chưa chứng minh restart process giữa giao dịch provider thật; recovery/idempotency chỉ theo các ca mock đã chạy. Không có lỗi nghiệp vụ mới được tái hiện trong tập này.

## Phase 3 — AI-RAG

Đã thêm `--knowledge-import=<file> --admin-id=<id> [--apply]`: mặc định preview, dùng service validation hiện hành, chỉ ghi DRAFT trong transaction và kiểm Admin hoạt động dưới khóa. Không mở HTTP server, không khởi tạo scheduler/OpenAI, không tự migrate hoặc APPROVED. Tệp ở trong project sau resolve symlink, giới hạn đọc 256 KiB; lỗi trả exit code 2. [Hướng dẫn command](../deployment/knowledge-import-cli.md).

Lượt cuối `phase3-r3`: **80 PASS, 0 FAIL, 0 ERROR, 1 SKIPPED** từ 81 ca. [Từng ca](../qa/BEAUTYSHOP-MASTER-UPGRADE/phase3-r3-results.json). Đã kiểm CLI preview không ghi, apply lặp không trùng, DRAFT chưa có vector, Admin khóa bị chặn, UTF-8 lỗi và HTTP source bị từ chối. Kiểm bộ duyệt hai Admin, snapshot cũ, rollback, guard injection, tìm tên/SKU/da/thành phần/cách dùng/ngân sách/so sánh, context được phép và kiểm lại giá/tồn qua bộ RAG hiện có. Một browser RAG ops SKIPPED theo cờ riêng.

Vector JSON trên MariaDB và embedding mock được kiểm dữ liệu, số chiều, hash và số lần gọi: nội dung không đổi chỉ embed một lần; model/dimension thay đổi cần embed lại. Worker kiểm PENDING/RUNNING/READY/RETRY/FAILED/DISABLED/INACTIVE bằng fixture và các assertion hiện hành. Không tuyên bố index demo đã READY. OpenAI SDK tests gọi HTTP stub local, không dùng provider live. **LIVE_NOT_TESTED**.

Đã sửa lỗi cách ly test được tái hiện: ShoppingAdvisor fixture duyệt mọi DRAFT trong schema, nên đụng bản nháp chưa kiểm chứng của suite bulk và bị guard từ chối. Nay chỉ chọn evidence thuộc sản phẩm fixture đó, giữ nguyên guard nghiệp vụ. Hai suite bulk bỏ URL database cũ cố định; yêu cầu DB_URL loopback với prefix `qa_data_ai02_` trước khởi tạo context. Lượt đầu còn lỗi tên cột trong test CLI mới, được sửa theo schema thật; giữ JSON các lượt thất bại.

[CSV inspection](../qa/BEAUTYSHOP-MASTER-UPGRADE/csv-inspection.json): review có 32 dòng, research có 32 dòng, template chỉ có header; UTF-8/RFC4180 hợp lệ, không SKU trùng, URL có HTTPS. ShoppingAdvisor fixture đối chiếu SKU qua MariaDB khi preview dữ liệu review và kiểm không dùng DRAFT. `verified` của research không ánh xạ trạng thái duyệt. Không import/duyệt lên demo, không xác minh lại nội dung website hãng bằng kết quả fixture.

## Phase 4 — ANALYTICS-UX

Đã sửa form luôn hiện và redirect cố định. Notice và link quyền riêng tư mang đường dẫn xuất phát trong allowlist; server loại URL tuyệt đối, protocol-relative, mã hóa, backslash, query/fragment, admin và đường dẫn analytics để tránh vòng lặp/open redirect. Không mang truy vấn tìm kiếm vào return path. Thành công trở về trang xuất phát hợp lệ; truy cập trực tiếp privacy hiển thị xác nhận, trạng thái hiện tại và disclosure “Thay đổi lựa chọn” đóng mặc định, có nút “Về cửa hàng”. Lỗi DB/transaction không phát cookie hoặc success flash, giữ form thử lại và nguồn quay về.

Trạng thái UI của cookie UUID được xác minh lại trong DB, nên UUID giả, consent hết hạn hoặc bị rút ở tab khác trở thành chưa chọn. Từ chối vẫn lưu cookie 30 ngày theo chính sách cũ. HttpOnly/SameSite=Lax, Secure khi HTTPS và CSRF được giữ. Rút đồng ý xóa consent/sự kiện theo cascade hiện hành; endpoint từ chối cookie cũ, queue vẫn kiểm hiệu lực dưới khóa trước ghi.

`phase4-r4`: **101 PASS, 0 FAIL, 0 ERROR, 0 SKIPPED**. [Kết quả](../qa/BEAUTYSHOP-MASTER-UPGRADE/phase4-r4-results.json). Test gồm guest/customer/admin, ban đầu/đã chọn, URL nguy hiểm, cookie không hợp lệ/hết hạn, rút ở tab khác, DB/transaction lỗi, CSRF và regression giao diện. Browser plugin không có browser khả dụng; dùng Chrome headless với profile QA mới trong project. [Bằng chứng browser](../qa/BEAUTYSHOP-MASTER-UPGRADE/analytics-browser.json) kiểm 390/768/1440px không overflow, form ẩn khi đã lưu, bàn phím mở disclosure, đổi on/off/on, hai tab, refresh/chuyển trang và đóng/mở browser còn lựa chọn.

Ba ảnh WebP: `docs/ui/screenshots/BEAUTYSHOP-MASTER-UPGRADE/analytics-390.webp`, `analytics-768.webp`, `analytics-1440.webp`. Đã xem ảnh 390px. Áp dụng skill accessibility cho semantic disclosure, focus và vùng status/alert. Không suy ra toàn hệ thống đạt WCAG hoặc visual UAT từ ba trang này. Các lượt thử trước ghi nhận lỗi trong script QA (mock re-stubbing, phép đo phần tử ẩn và nhập Enter), giữ kết quả riêng; không thay nghiệp vụ để làm test xanh.

## Phase 5 — EXCEL-EXPORT

Đã bổ sung 13 endpoint qua một controller/service/writer dùng chung. Nút xuất theo bộ lọc và xuất tất cả tại: danh sách đơn (đơn + thanh toán), chi tiết đơn (thanh toán), catalog sản phẩm (sản phẩm/SKU), danh sách SKU (tồn kho), dashboard (doanh thu + hoàn tiền), tài khoản, voucher, danh sách đổi trả, hoàn tiền của đơn, duyệt đánh giá, kiến thức AI (kiến thức + RAG) và analytics. Fragment export chỉ hiện cho Admin; HTTP và service đều kiểm quyền. [Hợp đồng sử dụng](../deployment/admin-excel-export.md).

`phase5-r5`: **30 PASS, 0 FAIL, 0 ERROR, 0 SKIPPED**. [Kết quả](../qa/BEAUTYSHOP-MASTER-UPGRADE/phase5-r5-results.json). Kiểm tải và mở workbook của cả 13 endpoint trên MariaDB/MongoDB QA thật, 23 đơn khớp bộ lọc vẫn xuất đủ khi page=9, ngày Việt Nam đúng ranh giới, nút tất cả bỏ bộ lọc, SKU có số 0 đầu giữ text, snapshot giá không đổi theo giá hiện tại, tồn khả dụng 9−2=7, formula injection không thành FORMULA, review lọc sao từ MongoDB, báo cáo refund có dòng PENDING, 20 audit SUCCESS tương ứng 20 file và FAILED khi 10.001 dòng. Guest và hai Customer bị chặn mọi endpoint, bộ lọc/module sai bị từ chối.

Số liệu fixture: 23 đơn tổng 2.760.000đ, giá snapshot tổng 2.300.000đ; chỉ một khoản COD 120.000đ thực thu, 120.000đ chờ hoàn và 0đ đã hoàn. Thêm MoMo MOCK PAID không tăng thực thu hoặc doanh thu vận hành xuất. File minh chứng đã mở/đối chiếu: `docs/qa/BEAUTYSHOP-MASTER-UPGRADE/export-orders-verified.xlsx` (chỉ dữ liệu tổng hợp fixture, không liên hệ khách). Lượt r4 bị ngắt trước khi chạy test, không tính PASS; lượt đầu có assertion MIME quá chặt với charset hiện hành và lỗi alias cột return mới, đã sửa theo schema thật.

Đơn dùng lại predicate/sort của danh sách hiện hành, có sheet tổng hợp và chi tiết SKU; không đưa PII/secret vào projection. SXSSF cửa sổ 100 dòng, tổng 10.000 dòng/tệp, SQL đọc tối đa MAX+1, cap output 20 MB, tối đa hai tác vụ/instance. Tệp spill nằm trong project và được đóng/dọn (kiểm sau test không còn file). Audit chỉ ghi hash bộ lọc, loại và số dòng. Chưa đo tải production hoặc tốc độ file lớn trong Excel Desktop.

Giữ định nghĩa báo cáo dòng tiền đã duyệt trong DECISIONS/REFUND. Yêu cầu không cộng đơn hủy vào doanh thu được thực hiện ở sheet doanh thu bán; sheet dòng tiền riêng vẫn thể hiện tiền thật đã xác minh ở đơn hủy để đối soát, không gán lại thành doanh thu. Không đổi chính sách dashboard cũ, không tính PENDING refund là thực chi và không tự xác nhận chứng từ.

## Phase 6 — BUSINESS-PLUS

Đã triển khai UPDATE SKU riêng tại `/admin/catalog/products/update`: mẫu có mã SP/SKU và phiên bản, preview 15 phút, đối chiếu cũ/mới, giới hạn 300 SKU/2 MiB, chống công thức/macro/external references, khóa theo SKU, kiểm lại dữ liệu và biên nhận chống ghi lặp. Dùng service SKU hiện hành để giữ BR21/giữ hàng/audit. Chỉ đổi tên biến thể/giá/tồn/trạng thái; nội dung cha/ảnh/lô tiếp tục qua form hiện hành. Không đổi CREATE thành UPSERT. [Hợp đồng](../deployment/sku-update-and-shipping.md).

Đã thêm vận chuyển thủ công: mã vận đơn, đơn vị, bàn giao UTC (nhập/hiển thị VN), ngày giao dự kiến, ghi chú giao thất bại, phiên bản và lịch sử có actor. Chỉ cập nhật khi SHIPPING; replay cùng payload không ghi lịch sử thêm. Bắt đầu/hoàn tất giao ghi mốc cùng transaction hiện hành, không đổi tiền/kho/phí. Customer đọc đúng đơn của mình.

`phase6-r4`: **48 PASS, 0 FAIL, 0 ERROR, 3 SKIPPED** từ 51 ca. [Từng ca](../qa/BEAUTYSHOP-MASTER-UPGRADE/phase6-r4-results.json). Đã kiểm preview không ghi, cập nhật thành công, replay sau tồn thay đổi không ghi đè, mẫu cũ và preview cũ bị chặn, rollback giữa hai SKU khi xuất hiện nghĩa vụ mới, hai thread xác nhận chung lô chỉ một biên nhận, không thêm SKU hoặc đổi giá snapshot đơn, quyền/CSRF, shipping theo giờ VN, form cũ/future date bị từ chối, idempotency, lịch sử và IDOR. Regression COD, import CREATE và cả 13 export cùng đạt. Ba SKIPPED là browser của import/notification/shop.

Bốn ca marketing được chọn (loại trừ hoàn toàn các method Backup/Restore của suite hỗn hợp) chạy SMTP loopback với profile QA: đối tượng/consent, giới hạn, lỗi xác thực, retry và mất phản hồi/UNKNOWN, xác nhận gửi và hộp thư đúng chủ. `ThuTaiKhoanSmtpTest` cũng đạt. Không bật gửi hàng loạt thật, không coi ACCEPTED_BY_SMTP là Gmail đã nhận. Suite marketing được mở gate cho schema QA mới; không dùng schema account_app hiện hữu.

Trang thông tin đã có route/controller, nguồn FAQ, footer và cơ chế policies-approved/preview. Regression HTTP của shop đạt trong phạm vi test; giữ DRAFT/ẩn theo cấu hình khi chưa owner duyệt. Không tự công bố chính sách mới. Ghi nhận rủi ro cần đo thêm: worker email hiện gửi SMTP trong transaction (timeout 5s); chưa chứng minh gây lỗi production nên không đổi semantics consent/retry trong đợt này.

Database: **chỉ thêm V34**, không sửa V1–V33, không áp dụng demo. Thêm `bien_nhan_cap_nhat_sku`, metadata/version cho `van_chuyen`, `lich_su_van_chuyen` với FK actor/đơn và index. Tất cả lượt kiểm chứng dùng database mới trong process QA riêng, Flyway + JPA validate. Các lỗi compile/test mới ở lượt đầu đã sửa; JSON báo cáo được chỉnh để compilation failure ghi 0 test, không lấy nhầm Surefire cũ.

## Phụ thuộc bên ngoài

MoMo SANDBOX/LIVE: BLOCKED_EXTERNAL khi chưa có merchant và IPN HTTPS được xác minh. OpenAI LIVE_NOT_TESTED; không dùng key hay ngân sách live. Kiến thức CSV không tự được APPROVED, nguồn và SKU phải đối chiếu. Hoàn COD thực chi giữ tắt khi chưa có nguồn chứng từ đủ điều kiện. Email thật, OAuth thật và chính sách cửa hàng chưa duyệt không được tuyên bố đã nghiệm thu.

## Bằng chứng và chạy lại

Mọi bằng chứng nằm trong `docs/qa/BEAUTYSHOP-MASTER-UPGRADE/`. `run-phase.ps1` chỉ tạo schema mới theo allowlist `qa_master_*` hoặc `qa_data_ai02_*`, không DROP hoặc ghi demo; không nhập cấu hình demo. Truyền `QA_DB_USER`/`QA_DB_PASSWORD` qua môi trường khi cần. `test-inventory.py <phase>` xuất từng case từ Surefire cùng gate trong source. `business-matrix.py` cập nhật liên kết kết quả vào ma trận.

## Phase 7 — FINAL-QA và nghiệm thu

| Lượt kiểm chứng | PASS | FAIL | ERROR | SKIPPED |
|---|---:|---:|---:|---:|
| Maven test mặc định cuối | 389 | 0 | 0 | 276 |
| Outbox tài khoản, review SQL/MongoDB (`final-data-r3`) | 28 | 0 | 0 | 0 |
| Lịch sử tư vấn, WebKit online/offline và khởi động lại MongoDB (`final-history-r2`) | 12 | 0 | 0 | 0 |
| SKU UPDATE và vận chuyển qua Chrome (`final-ui`) | 5 | 0 | 0 | 0 |
| Chat hỗ trợ, ảnh, cửa hàng, đổi trả và vận chuyển (`final-services-r2`) | 19 | 0 | 0 | 3 |
| Catalog, 20 yêu cầu cấp SKU song song, OAuth callback mock, audit, wishlist, FAQ và lỗi HTTP (`final-catalog-auth`) | 38 | 0 | 0 | 3 |
| Đếm truy vấn các đường đọc (`final-performance`) | 2 | 0 | 0 | 0 |
| Tập CI commerce / export / knowledge trên ba schema riêng | 68 / 4 / 25 | 0 | 0 | 3 / 0 / 0 |

Các lượt có ca trùng nhau. File JSON mang tên từng lượt ghi class, method, kết quả và điều kiện chạy. Lệnh đóng gói `mvn -DskipTests package` đạt sau regression. [Regression mặc định](../qa/BEAUTYSHOP-MASTER-UPGRADE/final-default-results.json) · [Đóng gói](../qa/BEAUTYSHOP-MASTER-UPGRADE/final-package.txt) · [Đối chiếu từng ca SKIPPED với các lượt riêng](../qa/BEAUTYSHOP-MASTER-UPGRADE/skip-coverage.json).

Trong 264 mục SKIPPED ở baseline, 227 có kết quả PASS ở lượt opt-in của task. Với 276 mục SKIPPED ở hồi quy cuối, 239 có PASS ở lượt riêng. 37 mục còn lại chưa có PASS đối chiếu trong đợt này, gồm các fixture migration/schema chuyên biệt, một số browser/provider và các ca ngoài phạm vi Backup/Restore. Với phương thức tham số hóa, chỉ ghi nhận khi mọi invocation được chạy trong lượt đối chiếu đều đạt. Mỗi mục giữ nguyên lý do JUnit và danh sách lượt chứng minh.

**UI và phân quyền.** Chrome kiểm 9 trang nghiệp vụ tại 390, 768 và 1440 px, đăng nhập Admin và Customer bằng form thật, tải tệp UPDATE vào preview, ghi lô SKU, cập nhật vận đơn và đọc lại từ tài khoản sở hữu. Cả 27 phép đo đạt điều kiện không tràn ngang. Bằng chứng consent độc lập bao gồm hai tab, đóng/mở trình duyệt, trạng thái sau lưu và bàn phím. WebKit kiểm 10 đích footer trên mobile khi tắt JavaScript, tìm FAQ, chuyển tới đăng nhập, luồng kiểm định và lịch sử AI khi MongoDB ngừng hoạt động. Kết quả IDOR, CSRF và export theo từng vai trò nằm trong các suite phase 1–6. Chưa nghiệm thu đầy đủ bằng trình đọc màn hình hoặc thiết bị vật lý. [Các trang và viewport](../qa/BEAUTYSHOP-MASTER-UPGRADE/business-browser.json) · [WebKit](../qa/BEAUTYSHOP-MASTER-UPGRADE/final-services-r2-results.json).

**Hiệu năng.** Trong MariaDB riêng, giỏ Guest dùng một SELECT ở cả fixture một SKU và bảy SKU. Test đo thêm projection/SQL trên địa chỉ, checkout, catalog, PDP, tài khoản và SKU. EXPLAIN cho lịch sử vận chuyển theo đơn thực sự chọn `ix_lich_su_van_chuyen` với access type `ref`. Phép tra UUID biên nhận vắng trả về `Impossible WHERE noticed after reading const tables`. Giới hạn 10.000 dòng export đã được thử ở 10.001 đơn. Các phép đo này áp dụng cho dữ liệu QA. [Kiểm thử truy vấn](../qa/BEAUTYSHOP-MASTER-UPGRADE/final-performance-results.json) · [EXPLAIN](../qa/BEAUTYSHOP-MASTER-UPGRADE/final-services-r2-explain.tsv).

**Các lần chạy thất bại đã xử lý.** Maven Windows từ chối đối số temp có dấu ngoặc kép lồng nhau trước khi chạy test. Runner hiện dùng đường dẫn temp tương đối trong repo. Test lịch sử AI còn cố định danh sách migration tại V26 và runner thiếu module WebKit. Đã kiểm toàn bộ danh sách migration phân phối với Flyway history, giữ assertion Hibernate validate và chạy lại cả recovery. Script footer cũ tìm `summary` cùng iframe đã được thay bằng liên kết trực tiếp và bản đồ nạp theo yêu cầu. Đã cập nhật kiểm thử điều hướng bàn phím trên các đích thực. Khi gom tất cả suite CI vào một DB, dữ liệu COD làm sai tổng kỳ của fixture Excel và chiếm SKU của CSV fixture. CI hiện cấp database độc lập cho ba nhóm nghiệp vụ. Các lượt thất bại được giữ trong thư mục QA.

**CI và triển khai.** Workflow pull request/manual đã được parse YAML và ba danh sách suite đã chạy local trên MariaDB 12.2.2. GitHub Actions với MariaDB 11.4 và MongoDB 7 còn **NOT RUN**. Redis thật, deliverability email thật, tải production, toàn bộ thiết bị/trình duyệt và WCAG toàn site còn **NOT RUN**. OpenAI live, MoMo sandbox/live, xác minh thực chi COD và phê duyệt chính sách phụ thuộc bên ngoài. V34 mới chỉ áp dụng trên schema QA. Chạy đối chiếu quyền MariaDB ban đầu đã đưa hash xác thực vào đầu ra công cụ cục bộ; báo cáo và artifact bàn giao không lưu giá trị đó.

### Chạy lại từ root

1. Dùng Java 21, Maven, MariaDB local và MongoDB loopback. Chạy `powershell -NoProfile -File docs/qa/BEAUTYSHOP-MASTER-UPGRADE/final-build.ps1` để kiểm mặc định và đóng gói. Các cờ opt-in mặc định phải để trống trong phiên chạy này.
2. Với từng lượt tích hợp, lấy chuỗi class/method từ dòng `tests=` của file `<lượt>-environment.txt` và chạy `isolated-phase.ps1 -Phase <tên-mới> -Tests '<chuỗi>'`. Runner tạo datadir và schema mới. Với knowledge dùng `-Schema qa_data_ai02_<hậu_tố_mới>`; các cờ knowledge/vector nằm trong workflow. Với review bật `P23_MONGO_TEST=true`. SMTP marketing dùng profile QA và relay loopback.
3. Để nghiệm thu giao diện, bật `MASTER_UI_BROWSER=true` cho `BusinessPlus_MariaDb_Test` hoặc `MASTER_ANALYTICS_BROWSER=true` cho `Analytics_MariaDb_Test`. Chrome và Node chạy với profile mới. Với WebKit, trỏ `BASE_PLAYWRIGHT` tới module có WebKit đã cài, dùng browser script chỉ định ở từng suite. Để chạy lịch sử tư vấn, đặt `AI_HISTORY_IT=true` và cho `mongod.exe` vào PATH; danh sách method ở `final-history-r2-environment.txt`.
4. Đăng nhập Admin trong môi trường nghiệm thu, áp bộ lọc ở từng màn hình trong Phase 5, mở hai file “Xuất Excel” và “Xuất tất cả”, đối chiếu mã dạng text, giờ VN và tổng từng sheet. Customer truy cập trực tiếp cùng URL phải bị từ chối. Đối chiếu UPDATE và vận chuyển theo [hợp đồng nghiệp vụ](../deployment/sku-update-and-shipping.md).
5. Chạy `python docs/qa/BEAUTYSHOP-MASTER-UPGRADE/skip-coverage.py` và `python docs/qa/BEAUTYSHOP-MASTER-UPGRADE/business-matrix.py` sau khi có kết quả mới. Giữ riêng PASS mặc định, PASS opt-in, SKIPPED và hạng mục chưa chạy.

### Git bàn giao

SHA sau triển khai và kiểm thử phase 7 là `463df11d7ba4313f0fb89e00528e0c18afce0732`. Commit kế tiếp chỉ ghi nhận danh sách file và thông tin bàn giao. [Danh sách toàn bộ file thay đổi so với HEAD đầu vào](../qa/BEAUTYSHOP-MASTER-UPGRADE/changed-files.txt).

```text
4d32844 docs(audit): map 28 business flows and verify core MariaDB transactions
9531ba8 test(payment): verify mock IPN, returns and refund evidence in isolated MariaDB
fe90b30 feat(ai): add validated draft-only CSV import CLI and isolate RAG fixtures
3ec99f6 fix(analytics): persist clear consent UX and validate internal return paths
345a280 feat(admin): add audited filtered XLSX exports across business modules
eff3d0e feat(business): add versioned SKU update batches and manual shipment history
463df11 test(qa): verify integrated business flows, browser journeys and isolated CI suites
```

Đã đối chiếu 22 mục untracked đầu vào và kiểm diff migration chỉ có V34. Nhánh được giữ local theo yêu cầu.
