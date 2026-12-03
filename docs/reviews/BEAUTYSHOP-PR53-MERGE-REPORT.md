# BEAUTYSHOP — PR53 MERGE REPORT

Ngày 03/12/2026. PR: https://github.com/tuanank5/cosmetics_shop/pull/53. Thực hiện trực tiếp trong repository root, không worktree/clone/reset/clean/force push. Không chạy hoặc mở rộng Backup/Restore, không ghi/migrate demo, không gọi provider live.

## Phiên bản và quyết định

- SHA đầu vào đã xác minh lại: `c9d020fa2fc734b19d97f1e713e60b56055753c6`.
- Main trước merge: `d972defa8ef86702cb054bab4e6ad13423daf1d0`; main local ban đầu `afe42dbb82068830741a66c0fbb64e4567a4bbff` là ancestor, không có commit riêng.
- HEAD PR được nghiệm thu cuối: `edb85d0910274e37261df1ad076ed417c2012209`. Bổ sung một commit sửa lỗi Excel, giữ toàn bộ 13 commit gốc.
- Kết quả: **MERGED_SUCCESS**. GitHub xác nhận MERGED lúc `2026-12-03T03:32:14Z` (10:32:14 Việt Nam), merge commit `54666cad25e9fe4aa6f0e2969c3fd706a0380176`.
- GitHub main và local main ngay sau fast-forward đều là `54666cad25e9fe4aa6f0e2969c3fd706a0380176`; HEAD = main = origin/main. Báo cáo/bằng chứng của task này được commit riêng sau merge, chỉ là tài liệu/QA; SHA bàn giao cuối sau commit tài liệu được lưu tại `docs/qa/BEAUTYSHOP-PR53-MERGE/runtime/handoff.json` và thông báo kết thúc. Không nhầm commit tài liệu với HEAD nguồn PR đã được CI nghiệm thu.
- **DEPLOY_BLOCKED**: không cho phép triển khai tự động lên demo/live hoặc database có V34 TIME cũ. Nghiệm thu code tách khỏi deploy theo yêu cầu FINAL-REVIEW-AUTO-MERGE-53; workflow chỉ build/kiểm thử cô lập, không deploy. DECISIONS BEAUTYSHOP-TIME-02 xác định V34 TIME chỉ thuộc fixture cũ cần giữ riêng.

## Ma trận gate

| Gate | Kết quả | Bằng chứng |
|---|---|---|
| Git/PR/bảo toàn | PASS | PR OPEN vào main, MERGEABLE/CLEAN; tracked sạch trước merge; không commit mới chưa đánh giá. |
| Toàn bộ diff | PASS | 12 trang API, 1.137 đường dẫn khớp Git; đọc/scan toàn bộ blob cuối và blob trong lịch sử commit mới. |
| Secret/artifact | PASS trong phạm vi rà soát | Không phát hiện credential/hash/private key/token thật; không dump, .env, build/runtime artifact hoặc source Backup/Restore bị sửa. |
| Flyway V34 | PASS cho phạm vi merge | Fresh + V33 upgrade + validate + replay + sentinel + constraint; lineage cũ cách ly. |
| Maven/package | PASS | Java 21: 402 PASS, 287 SKIPPED, 0 FAIL, 0 ERROR; package SUCCESS. |
| Nghiệp vụ/integration | PASS | 149 invocation integration mới PASS; kiểm lại export sau sửa 21 PASS. |
| GitHub Actions đúng HEAD | PASS | 9/9 check SUCCESS ở `edb85d0`, 5 workflow run, 121 integration PASS/3 SKIPPED. |
| Review/chính sách | PASS | Main không protected, rulesets rỗng; không required approval, review yêu cầu sửa hoặc thread chưa giải quyết. Không bypass. |
| Merge/local main | PASS | GitHub MERGED `54666cad`; local main fast-forward đúng remote, giữ untracked. |

## Rà soát 1.137 file

`docs/qa/BEAUTYSHOP-PR53-MERGE/api-pagination.json` ghi 11 trang x 100 và trang 12 x 37. `file-inventory.json` lưu từng đường dẫn, trạng thái, kích thước, SHA-256, phân loại và kiểm tra parse. Không chỉ dựa vào patch bị cắt của API.

| Loại | Số file |
|---|---:|
| Java production | 26 |
| Thymeleaf/HTML | 19 |
| JavaScript/CSS (thực tế CSS) | 2 |
| Flyway | 1 |
| Maven/config thay đổi | 0 |
| GitHub Actions | 1 |
| Test | 28 |
| Tài liệu | 10 |
| QA/ảnh/bằng chứng | 1.050 |
| Tổng | 1.137 |

Binary là phân loại phụ: 6 WebP và 2 XLSX. Đã xem cả 6 ảnh public privacy Guest của PR; không có dữ liệu khách/đơn thật. Hai workbook ZIP/XML hợp lệ, không formula; dữ liệu fixture tổng hợp. `yaml-validation.txt` là text UTF-16, không phải binary lạ. Tổng khoảng 4,04 MB; file QA lớn nhất khoảng 192 KB. JSON/XML đã parse, đối chiếu số testcase, kiểm không còn Surefire properties; file lớn giữ lại vì chứa ma trận nghiệp vụ/invocation. Không có file bị xóa hoặc source Backup/Restore thay đổi.

Review ngữ nghĩa tập trung toàn bộ thay đổi production: kiểm quyền backend/ownership/CSRF, SQL bind và projection không PII, transaction/lock/version, công thức tiền, whitelist redirect, giới hạn tài nguyên/cleanup, CLI DRAFT không scheduler/provider, HTML escape và thông báo lỗi. Đối chiếu hai báo cáo master/final, toàn bộ business-matrix/skip-coverage và hợp đồng deployment với source, SQL, JSON và XML thực tế. QA lặp lại được kiểm bằng parser và identity testcase, không giả định mọi file đều là source cần đọc thủ công từng dòng.

## Lỗi được chứng minh và sửa

Writer cũ chuyển BigDecimal sang double, khiến tổng `10000000000000001` mất 1 đồng. Test `largeTotalsKeepEveryDongInsteadOfRoundingThroughDouble` FAIL trước sửa và PASS sau sửa. Commit `edb85d0` giữ giá trị vượt 15 chữ số có nghĩa hoặc không chuyển số chính xác dưới dạng STRING nguyên giá trị; số thông thường tiếp tục NUMERIC/VND. Kiểm số dương, âm và biên 15 chữ số bằng Apache POI. Không thay assertion nghiệp vụ cũ, điều kiện skip hoặc quy tắc doanh thu. Giới hạn độ chính xác theo [Microsoft Excel](https://support.microsoft.com/en-us/excel/excel-specifications-and-limits); hợp đồng export đã ghi trường hợp text này.

## Flyway V34 và phạm vi database

- V1–V33 không đổi so với main. Chỉ thêm `V34__cap_nhat_sku_va_van_chuyen.sql`, version 34, description `cap nhat sku va van chuyen`, checksum Flyway 11.7.2 **-200607138**.
- V34 TIME `V34__gio_viet_nam.sql` ở `5ce4e9d`, checksum **1107788507**, đã bị gỡ tại `3a87bad`. Đối chiếu lịch sử Git và BEAUTYSHOP-TIME-02, không đổi tên máy móc thành V35, không repair/sửa checksum/xóa history.
- QA riêng trên loopback 33491: `qa_pr53_fresh_da145a9ade7c` chạy 31 migration; `qa_pr53_upgrade_da145a9ade7c` chạy tới V33 (30 migration) rồi thêm đúng 1 V34; replay 0. Cả hai validate, history cuối bằng nhau, mọi checksum/history cũ giữ nguyên.
- Đơn SHIPPING sentinel giữ tiền và thời điểm UTC; metadata mới NULL/version 0, history ban đầu rỗng. Bốn thử vi phạm CHECK/FK/PK đều bị từ chối; index history đúng thứ tự. Spring Boot/Hibernate khởi động và JPA validate trong integration. `v34-probe.json`, `startup.json`, XML CI migration-v34 là chứng cứ.
- `qa_master_pr53_20261203` dùng cho Chrome consent/SKU; `qa_data_ai02_pr53_20261203` dùng knowledge; export/commerce dùng schema QA độc lập do runner ghi trong từng `*-environment.txt`. Mỗi lượt có MariaDB process/datadir riêng, được dừng sau kiểm thử; Mongo dùng namespace QA. Không kết nối Spring/Flyway vào demo.

Đối chiếu SELECT-only đã lưu ngày 03/12 ở FINAL-ACCEPTANCE-01: `beautyshop_demo_20261202` khớp lịch sử V33, chỉ đủ điều kiện xét tuyến upgrade, chưa nghiệm thu runtime bản mới. `beautyshop_demo` có V17 thất bại/checksum khác; một số fixture core01 có V15 khác, không tương thích. `fi03_vn_seed`/`fi03_vn_time` theo lịch sử đã áp dụng V34 TIME, không tương thích và giữ cách ly; không hiện diện ở server có thể đọc trong lần nghiệm thu trước, không khai báo đã kiểm lại trực tiếp. Chi tiết từng schema: `docs/qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/database-compatibility.json` và `database-readonly.json`.

Không có bằng chứng đủ để công nhận database production chưa được chỉ định. Mọi deploy vẫn **DEPLOY_BLOCKED** cho tới khi owner chỉ định/cho phép môi trường và kiểm toàn bộ history/schema/dữ liệu. Không chạy app mới trên fixture V34 TIME; nếu cần tái sử dụng phải đối soát lineage và thiết kế chuyển đổi riêng trước. Merge này không kích hoạt deploy và không làm thay đổi các database đó.

## Kiểm thử cuối và SKIPPED

Lệnh Maven của runner: `mvn -B test` và `mvn -B -DskipTests package`, Java 21; thêm giới hạn JVM và thư mục tmp trong repository. Runner không đổi assertion, chỉ cấu hình môi trường và nơi lưu bằng chứng.

| Lượt mới | PASS | SKIPPED | FAIL/ERROR |
|---|---:|---:|---:|
| default trước sửa | 401 | 287 | 0/0 |
| final-default sau sửa | 402 | 287 | 0/0 |
| migration-consent-sku-r2 | 13 | 0 | 0/0 |
| export | 4 | 0 | 0/0 |
| export-acceptance | 21 | 0 | 0/0 |
| commerce | 86 | 2 | 0/0 |
| knowledge | 25 | 0 | 0/0 |
| final-export-r2 sau sửa | 21 | 0 | 0/0 |

Không cộng các lượt trùng để suy số chức năng. Hai lượt red của regression giữ nguyên FAIL có chủ đích trước sửa. Helper probe ban đầu thiếu resource classpath và lệnh final-export ban đầu truyền sai chuỗi `-Dtest` đều chưa chạy test; đã sửa helper/cách gọi, chạy lại thành công, không sửa sản phẩm để che lỗi môi trường. Kết quả cuối không dùng XML tồn dư.

`skipped-invocations.json` đối chiếu 287 mục SKIPPED với identity class+invocation: 283 có PASS từ quy trình riêng, 4 thuộc Backup/Restore giữ NOT RUN/out of scope. XML mới và JSON Surefire-derived cũ được ghi rõ nguồn; không gọi JSON là XML. Với 11 phương thức tham số hóa, kiểm đủ từng chỉ số theo provider hiện tại, gồm 17 phiên bản bootstrap, 2 auth, 13 export, 8 trạng thái đơn và 16 tổ hợp tranh chấp catalog; không suy PASS chỉ từ tên method.

37 mục thiếu PASS ban đầu: 32 mục đã có PASS qua 49 invocation tại FINAL-ACCEPTANCE-01; 4 loại Backup/Restore; full legacy BSON old-write/new/old-read vẫn **BLOCKED** vì thiếu binary cũ. Current-only BSON roundtrip PASS không đóng được chứng nhận đầy đủ hai phiên bản. Runtime namespace/model review không đổi trong PR; hạn chế này không chặn merge code hiện tại, nhưng rollback yêu cầu binary cũ vẫn BLOCKED. Các test ngoài phạm vi còn nguyên. Phân biệt PASS/FAIL/ERROR/SKIPPED theo execution, NOT RUN/BLOCKED theo dependency; không bắt test tùy chọn chạy trong Maven mặc định.

## Excel, Analytics, AI/RAG, SKU và vận chuyển

13 endpoint `/admin/exports/{module}.xlsx`: `orders`, `products`, `payments`, `revenue`, `users`, `vouchers`, `returns`, `refunds`, `inventory`, `reviews`, `knowledge`, `rag`, `analytics` đều PASS. Admin tải; Guest và Customer A/B bị chặn; từng invocation filter/all so DB, vượt trang đang xem, không lẫn scope hai khách; POI kiểm dòng, tiền ở module có tiền, mã STRING, không formula/PII. Cap 10.000 dòng, 20 MB, 2 tác vụ, audit thành công/thất bại và không spill file tồn đọng được kiểm. Revenue giữ đơn hủy/COD/MoMo mock, PENDING nghĩa vụ, SUCCEEDED thực chi và ngày thu/hoàn độc lập đúng quyết định hiện hành. Chứng cứ: export, final-export-r2 và CI export/export-acceptance; không chỉ kiểm nút giao diện.

Analytics: Chrome headless profile QA riêng tại 390/768/1440 px theo phép của user. Đồng ý/từ chối lần đầu, ẩn notice/form sau lưu, disclosure chỉ mở khi muốn đổi, direct privacy, refresh/restart, hai tab, rút consent, cookie TTL/sai, CSRF, redirect whitelist, lỗi DB không báo thành công giả đều PASS. Test backend/HTTP và Chrome mới ở migration-consent-sku-r2; 3 ảnh mới trong `docs/ui/screenshots/BEAUTYSHOP-PR53-MERGE/`. Keyboard/summary semantics được kiểm ở phạm vi trang này, không tuyên bố chứng nhận screen reader/WCAG toàn site.

AI/RAG: 25 test QA mới và 25 CI PASS. Preview CSV không ghi, apply chỉ DRAFT, replay không trùng, không embedding DRAFT, APPROVED mới index, hash không đổi không gọi lại, trạng thái job/worker, nguồn trả lời, giá/tồn MariaDB hiện hành, guard PII/prompt injection/SKU được đối chiếu. Không tự duyệt CSV, không ghi demo, không gọi provider live. Các số QA/demo DRAFT/APPROVED/READY/vector/call có timestamp và phạm vi fixture tại FINAL-ACCEPTANCE-01; không biến chúng thành số liệu live của phiên này. OpenAI/MoMo/SMTP/OAuth thật **NOT RUN**, vẫn là giới hạn live, không phải blocker merge theo prompt hiện hành.

UPDATE SKU: preview không ghi, snapshot/version, giá/tồn thay sau preview, hai Admin độc lập, ordered locks/rollback toàn lô, receipt replay idempotent, file/formula không hợp lệ và BR21/snapshot đơn được kiểm. Shipping: SHIPPING mới cập nhật thủ công, tracking/carrier, ETA, ghi chú thất bại, version/history không trùng, Customer chỉ xem đơn mình, UTC hiển thị giờ Việt Nam, không đổi tiền/nghĩa vụ đơn. BusinessPlus và commerce mới PASS; không tích hợp vận chuyển thật.

## Secret và chứng cứ

`secret-scan.json` chỉ lưu đường dẫn/loại/count, không lưu giá trị nhạy cảm. Scan full tree PR và blob lịch sử mới, XLSX XML, JSON/XML/text UTF-16; không phát hiện API key/password/token/private key/native MariaDB verifier/BCrypt thật trong phạm vi đó. Đã xem các ảnh public privacy; không có PII khách thật. Artifact mới bỏ properties/system-out/system-err và không commit log, runtime datadir, profile Chrome, JVM tmp hoặc package.

Sự cố transcript local cũ là **password verifier MariaDB**, không phải plaintext password. Không tái truy vấn/in hash hoặc lưu nó vào báo cáo; chưa thấy nó ở tracked/new history. Giữ đánh giá MEDIUM tạm thời, HIGH nếu transcript công khai; owner xác minh phạm vi lộ và đổi credential liên quan nếu cần. Không tự thay password database đang chạy. Scan không chứng minh mọi transcript ngoài repository đã được xóa.

## CI, review và bàn giao

Trên HEAD `edb85d0`: [Business integration QA](https://github.com/tuanank5/cosmetics_shop/actions/runs/47027523017), [Maven PR](https://github.com/tuanank5/cosmetics_shop/actions/runs/47027522853), [Docker PR](https://github.com/tuanank5/cosmetics_shop/actions/runs/47027522952), [Maven push](https://github.com/tuanank5/cosmetics_shop/actions/runs/47027510596), [Docker push](https://github.com/tuanank5/cosmetics_shop/actions/runs/47027510681) đều SUCCESS. Năm integration job: commerce 69 PASS/3 SKIPPED, export 4, export-acceptance 21, knowledge 25, migration-v34 2. Đã tải 19 XML từ đúng run, đối chiếu manifest. Không dựa vào check SHA cũ.

`premerge-gate.json` ghi kiểm lại cuối: OPEN/main, SHA đúng, 9 SUCCESS, MERGEABLE/CLEAN, không review yêu cầu sửa/thread tồn đọng. API main `protected:false`, rulesets `[]`, reviews `[]`: không có required approval; đây không phải tự phê duyệt thay reviewer. Không đổi protection, không dùng `--admin`, squash, rebase hoặc xóa feature branch.

Lệnh thực tế: `gh pr ready 53`, kiểm lại gate, `gh pr merge 53 --merge --match-head-commit edb85d0910274e37261df1ad076ed417c2012209`. GitHub xác nhận MERGED, sau đó fetch/switch main/pull --ff-only. Hai parent merge commit giữ main trước merge và HEAD PR đã kiểm chứng. Không xóa feature branch.

`merge-result.json`, `before-sync.json`, `sync-result.json` ghi kết quả thật. Không có staged/unstaged đầu vào cần stash; 22 mục untracked cũ ở `git status --short` tương ứng **102 file** được đối chiếu SHA-256 giữ nguyên sau sync (`preserved-untracked.json`). Không xung đột path, không phải di chuyển/sao lưu/xóa file. Giữ nguyên:

- `.qa-ai-knowledge-bulk-02-bounded-pom.xml`, `.qa-ai-knowledge-bulk-02-pom.xml`, `.qa-ai-knowledge-bulk-02-post-merge-20261202180035-pom.xml` và `.v17-checkout/`.
- `docs/prompts/NangCap/`.
- Bốn TXT ở `docs/qa/AI-KNOWLEDGE-UX-01/`, ba TXT ở `docs/qa/AI-KNOWLEDGE-UX-02/`, `docs/qa/OPENAI-06/verification.txt`.
- Các thư mục QA `BEAUTYSHOP-FINAL-INTEGRATION-02/`, `BEAUTYSHOP-FINAL-INTEGRATION/`, `BEAUTYSHOP-SYNC-MAIN/`, `SYNC-GITHUB-MAIN/`.
- Các báo cáo `BEAUTYSHOP-FINAL-INTEGRATION-02-tich-hop.md`, `BEAUTYSHOP-FINAL-INTEGRATION-dong-bo-main.md`, `BEAUTYSHOP-SYNC-MAIN-dong-bo-main.md`, `SYNC-GITHUB-MAIN-dong-bo-local.md` và ảnh `docs/ui/screenshots/SYNC-GITHUB-MAIN/`.

Bằng chứng chính: `docs/qa/BEAUTYSHOP-PR53-MERGE/` (inventory, scan, migration, XML, CI, snapshot Git); ảnh mới: `docs/ui/screenshots/BEAUTYSHOP-PR53-MERGE/`. Chỉ báo cáo và bằng chứng mới của task này được đưa vào commit tài liệu sau merge; không add các untracked cũ.

Giới hạn còn lại: deploy demo/live chưa được phép; V34 TIME cũ không tương thích; full legacy BSON thiếu binary; provider live chưa nghiệm thu; transcript credential cũ cần owner đối soát. Không có blocker kỹ thuật chưa xử lý trong phạm vi merge hiện tại. Không tuyên bố READY_FOR_DEMO hoặc READY_FOR_LIVE.
