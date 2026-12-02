# AI-KNOWLEDGE-BULK-02 — Tiếp quản QA và bàn giao Git

Ngày: 03/12/2026. Repository duy nhất: `E:\Nam 4 HK 1\WWW\cosmetics_shop`.

## Kết quả

Đã đọc AGENTS.md, tài liệu yêu cầu/thiết kế/quyết định, báo cáo BULK-01, toàn bộ diff tracked và các source mới chưa tracked của task. Giữ nguyên phần triển khai BULK-01, không viết lại chức năng. Bổ sung một integration test cho đúng hai tài khoản Admin khác nhau; không sửa mã ứng dụng hoặc V27 trong BULK-02.

- Suite cuối: **590 ca, 369 PASS, 0 FAIL, 0 ERROR, 221 SKIPPED**, Java 21.0.13. Trong đó 41 ca thuộc bulk knowledge: 21 quy tắc, 1 bảo vệ service, 18 MariaDB/MockMvc cũ và 1 ca hai Admin mới.
- Regression bổ sung: **2/2 PASS** cho nhập kiến thức/worker và tư vấn; provider mô phỏng, vector JSON.
- `mvn -DskipTests package`: **BUILD SUCCESS**. JAR: `target/qa-ai-knowledge-bulk-02/beautyshop-0.0.1-SNAPSHOT.jar`.
- Browser QA **NOT RUN/BLOCKED** ở cả 1440px và 390px: không có browser được runtime cung cấp, kể cả sau khi owner thông báo đã kết nối và agent thử lại. Không tạo ảnh giả hoặc tính MockMvc là bằng chứng trực quan.
- Git/GitHub **BLOCKED**: `.git` chỉ đọc trong permission profile và có ACL Deny Write. Không tạo branch, stage, commit, fetch, merge hoặc push trong BULK-02. Không đổi ACL, không dùng metadata Git thay thế.

## Trạng thái Git thực tế

Branch hiện tại: `main`. HEAD: `e4c7d3d2f2e32c5d16eca1c0b75c8a13e56f0fc4`. Ref `origin/main` **được lưu cục bộ** cũng có SHA đó. Chưa fetch nên không khẳng định đây là main mới nhất trên GitHub.

Staged: rỗng. Unstaged trước khi tiếp quản: 9 file tracked thuộc BULK-01. Untracked gồm source/bằng chứng BULK-01 và các file task khác đã có. Snapshot nằm tại `docs/qa/AI-KNOWLEDGE-BULK-02/initial-status.txt`.

Không có commit mới; **0 file đã commit** trong phiên này. Không có URL Draft PR mới. Truy vấn PR mở và GitHub Actions đều thất bại với lỗi kết nối:

```text
connectex: An attempt was made to access a socket in a way forbidden by its access permissions.
```

Do vậy số PR đang mở và trạng thái Actions hiện tại là **UNKNOWN**, không phải “không có PR” hoặc “CI PASS”. Log riêng: `github-pr-query.txt`, `github-actions-query.txt`.

Lỗi ghi Git gốc trong BULK-01 được giữ nguyên tại `docs/qa/AI-KNOWLEDGE-BULK-01/git-delivery.txt`:

```text
fatal: cannot lock ref 'refs/heads/feat/ai-knowledge-bulk-01': Unable to create 'E:/Nam 4 HK 1/WWW/cosmetics_shop/.git/refs/heads/feat/ai-knowledge-bulk-01.lock': Permission denied
```

BULK-02 kiểm tra permission profile và ACL trước thao tác; không thử ghi lặp lại vào `.git` khi đã biết bị chặn.

## Kiểm chứng chức năng

- Chọn một/nhiều trường: binding lựa chọn và kiểm tra theo từng trường đã qua HTTP/MockMvc. Thao tác click/hiển thị thật trên browser chưa chạy.
- Chọn tất cả trang hiện tại: đã đọc JS và template, xác nhận phạm vi query chỉ trong form hiện tại và không tự tick kiểm chứng. **Chưa chạy JS trong trình duyệt**, nên chưa ghi PASS hành vi click này.
- Lọc SKU/trạng thái/loại trường, nhóm sản phẩm và phân trang 50 trường: các test service/MockMvc qua; hai SKU không nhân đôi kiến thức; bộ lọc tất cả trạng thái vẫn tạo index form liên tiếp cho DRAFT.
- Duyệt/từ chối hàng loạt: test xác nhận hai bước qua; thiếu attestation, thiếu xác nhận, token khác session/tài khoản, snapshot cũ, request gửi lại và endpoint duyệt cũ đều bị chặn.
- ROLE_ADMIN và CSRF: Customer/Guest bị chặn tại HTTP, Customer bị chặn tại service, POST thiếu CSRF trả 403. Không có ngoại lệ CSRF mới.
- Hai Admin khác nhau: `KienThucHaiAdminMariaDbTest` dùng hai principal được nạp từ DB, hai session và hai token độc lập. Hai request cuối bắt đầu qua barrier đồng thời. Chỉ một SUCCESS, một lỗi xung đột; SQL xác nhận audit SUCCESS/FAILED đúng actor, trạng thái 0→1 của người thắng, người thua vẫn DRAFT và replay không ghi thêm.
- Queue: SQL kiểm phiên bản tăng đúng một lần khi nhiều trường cùng sản phẩm, nhiều lời gọi cùng transaction và hai Admin cạnh tranh. Lô nhiều sản phẩm tăng một lần cho từng sản phẩm. Rollback khôi phục kiến thức, supersede, queue và audit SUCCESS; FAILED được ghi riêng theo cơ chế hiện có.
- Audit người duyệt, thay thế bằng chứng cũ và rollback tiếp tục qua các test BULK-01. Không gọi pipeline embedding thứ hai.

## SKIPPED cụ thể

Danh sách từng phương thức và lý do được trích từ XML Surefire, không xuất system properties, token hoặc HTTP payload:

- `docs/qa/AI-KNOWLEDGE-BULK-02/skipped-tests.json`: đủ **221 testcase**.
- `docs/qa/AI-KNOWLEDGE-BULK-02/skipped-inventory.md`: nhóm theo class và điều kiện môi trường.
- `docs/qa/AI-KNOWLEDGE-BULK-02/full-suite-summary.json`: tổng số và kết quả từng class.

Các điều kiện chính chưa bật: P01_MARIADB_TEST, AI_HISTORY_IT, P23_MONGO_TEST, QA_OPENAI_WEBSITE, QA_VECTOR_NATIVE, fixture migration/bootstrap/backup/outbox; một số class yêu cầu đúng schema riêng như openai04_qa/account_app/oauth26_fresh. Không tự bật toàn bộ gate hoặc chuyển chúng sang demo. Trong 221 ca SKIPPED của suite đầy đủ, KienThucMariaDbTest và ShoppingAdvisorMariaDbTest đã chạy riêng trong regression 2/2; **219 ca khác vẫn chưa chạy** ở lượt này.

Một lượt trung gian dừng vì thiếu bộ nhớ native JVM; giữ nguyên log `full-final2-tests.txt` và bản tóm tắt đã lọc `memory-failure-summary.txt`. Sau khi giới hạn Maven 256 MiB, test JVM 512 MiB, 2 CPU và context cache 8, chạy lại toàn bộ đạt kết quả cuối tại `full-bounded-tests.txt`. Lỗi biên dịch ban đầu của test mới đã sửa; log `full-final-tests.txt` vẫn được giữ. Các lượt lỗi không được tính là PASS.

## Browser QA còn mở

Đã áp dụng skill Browser và thử kết nối ban đầu, thử lại sau thông báo của owner, rồi thử lại lần cuối. Kết quả `No browser is available`, danh sách browser `[]`. Skill được đọc tại:

`C:/Users/phamm/.codex/plugins/cache/openai-bundled/browser/26.818.61809/skills/control-in-app-browser/SKILL.md`

Hướng dẫn troubleshooting: “If the requested browser remains unavailable, report that plainly instead of controlling it through an unrelated browser tool or source-code workaround.” Vì vậy không dùng cách điều khiển thay thế để giả định đã có kết nối. Kết quả từng mục/viewport là NOT RUN trong `browser-qa.json`; không có ảnh chụp.

Cần hoàn tất khi có browser thực sự kết nối: ở 1440px và 390px, dùng ứng dụng với DB QA, chọn từng/nhiều/tất cả trường, bảo đảm không tự tick kiểm chứng, đổi trang/lọc, xác nhận duyệt/từ chối và thử gửi lại. Không mở thao tác ghi tại demo. Backend đã kiểm riêng như phần trên; browser chưa được nghiệm thu.

## Bảo toàn

Các hash trước/sau tại `baseline-hashes.json` và `preservation.json` đối chiếu toàn bộ source/bằng chứng BULK-01 đã đọc. Các file này giữ nguyên nội dung trong BULK-02. Những file của task khác (`.v17-checkout/`, `docs/prompts/NangCap/`, OPENAI-06, SYNC-GITHUB-MAIN) không được sửa hoặc đưa vào allowlist commit.

Test ghi dùng ba schema QA: `qa_ai_knowledge_bulk_01_20261203` (test BULK-01 cố định URL), `qa_ai_knowledge_bulk_02_20261203` (hai Admin mới), `qa_data_ai02_bulk_02_20261203` (regression). Không seed demo, không kết nối ghi `beautyshop_demo_20261202`, không phê duyệt 210 DRAFT thật, không deploy/restart demo. V27, worker, assets và CSV catalog không thay đổi.

Build, cache và temp nằm trong `target/`; log mới nằm trong `docs/qa/AI-KNOWLEDGE-BULK-02/`. Các POM QA mới ở gốc repo chỉ đổi output, giữ source dự án chính; để lại untracked, không stage. Các crash/replay log do JVM tạo ở gốc trong lượt lỗi được giữ nguyên, không stage hoặc xuất nội dung vào bằng chứng; không xóa dữ liệu.

## File mới của BULK-02 và phạm vi commit

- `src/test/java/com/beautyshop/service/KienThucHaiAdminMariaDbTest.java`: test hai Admin, session/token riêng, audit actor và queue.
- Báo cáo này; `docs/qa/AI-KNOWLEDGE-BULK-02/`: runner, summary, log, inventory SKIPPED, bảo toàn, Browser/GitHub status, allowlist, nội dung Draft PR và script Git cho owner.
- Toàn bộ file BULK-01 cần commit cùng được liệt kê cụ thể tại `docs/qa/AI-KNOWLEDGE-BULK-02/commit-files.txt`. Đây là **danh sách dự kiến**, không phải danh sách đã commit.

## Lệnh PowerShell bàn giao Git

Chạy từ PowerShell bình thường trên máy chủ, nơi tài khoản owner có quyền ghi repo; không chạy lại trong sandbox chỉ đọc:

```powershell
Set-Location -LiteralPath 'E:\Nam 4 HK 1\WWW\cosmetics_shop'
Get-Content -Encoding UTF8 .\docs\qa\AI-KNOWLEDGE-BULK-02\commit-files.txt
powershell -NoProfile -ExecutionPolicy Bypass -File .\docs\qa\AI-KNOWLEDGE-BULK-02\release.ps1
```

Script đã được kiểm tra cú pháp PowerShell, **chưa thực thi Git** trong phiên bị chặn. Script kiểm root/origin và staged trước đó, tạo branch ngay tại HEAD nếu còn ở main, chỉ stage allowlist rồi kiểm `git diff --cached --check/--stat` trước commit. Sau khi giữ commit, mới `git fetch origin` và `git merge --no-edit origin/main`. Không force push, không reset/clean/stash hoặc đổi ACL/config.

Nếu merge xung đột hoặc bị chặn bởi file local, script dừng và giữ nguyên trạng thái. Owner xử lý trực tiếp các file xung đột trong repo hiện tại, stage chính xác các file đã giải quyết, commit resolution; không dùng `git add .` hoặc bỏ file của task khác. Sau khi working tree hết xung đột, có thể chạy lại script từ feature branch. Mỗi lượt kiểm sau merge có tên log mới, không ghi đè log cũ.

Sau merge thành công, script chạy lại Full và Package trên QA, commit hai log kiểm chứng mới, push bằng `git push --set-upstream origin feat/ai-knowledge-bulk-01`, rồi kiểm PR đã có để tránh tạo trùng. Nếu chưa có, tạo `gh pr create --draft --base main --head feat/ai-knowledge-bulk-01 --body-file ...`; cuối cùng truy vấn `gh pr checks`. Script không merge PR và không đổi PR thường thành Draft. DB_USER/DB_PASSWORD phải có trong môi trường kiểm QA, không ghi credentials vào file hoặc lệnh Git.

## Các việc chưa hoàn tất

Browser 1440px/390px; branch/commit/fetch/tích hợp main/push/Draft PR; trạng thái Actions trên GitHub; 219 test có điều kiện ngoài regression đã chạy; kiểm provider thật/native vector. Chưa tuyên bố hoàn tất GitHub hoặc nghiệm thu trực quan.
