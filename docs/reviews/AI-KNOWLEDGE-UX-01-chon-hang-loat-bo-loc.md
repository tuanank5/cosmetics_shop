# AI-KNOWLEDGE-UX-01 — Chọn hàng loạt và căn chỉnh bộ lọc

Ngày 03/12/2026. Baseline `452aa46342c322238e789a88f7f903f37316e27d`, nhánh `feat/ai-knowledge-bulk-01`, [Draft PR #44](https://github.com/tuanank5/cosmetics_shop/pull/44).

## Thay đổi

- `src/main/resources/static/js/ai-knowledge.js`: giữ chọn tất cả riêng biệt với kiểm chứng. Thêm danh sách đối chiếu toàn bộ trường đã chọn gồm sản phẩm, SKU, loại trường, nội dung, URL, thị trường, ngày, trạng thái và lý do bị chặn. Cần tick cam kết và bấm xác nhận mới đánh dấu kiểm chứng. Nếu có trường blocked/disabled, chặn xác nhận cả danh sách và yêu cầu bỏ chọn hoặc xử lý. Giữ kiểm chứng từng trường sau khi chọn; bỏ chọn xóa kiểm chứng và vô hiệu hóa ô đó. Bộ đếm chỉ tính các trường đang chọn. APPROVE cần tất cả đã kiểm chứng; REJECT chỉ cần lựa chọn hợp lệ. Không lưu lựa chọn qua trang khác.
- `src/main/resources/templates/admin/chat/knowledge.html`: nút xác nhận nguồn riêng, thông báo lỗi, native dialog có tiêu đề/cảnh báo, danh sách và cam kết. Nút lọc nằm trong `knowledge-filter-action`. Không đổi URL, tên tham số hay contract POST.
- `src/main/resources/static/css/ai-knowledge.css`: CSS `.ai-knowledge form` trong `admin.css` có độ ưu tiên cao hơn `.knowledge-filters`, khiến grid cũ thành flex. Selector mới thắng quy tắc đó; đồng thời bulk form dùng block để giữ các nhóm sản phẩm theo chiều dọc. Desktop dùng bốn cột trường và một cột nút, căn đáy, chiều cao 3rem. Tablet tối đa 64rem dùng hai cột; mobile tối đa 40rem dùng một cột, nút rộng 100%. CSS giới hạn trong trang kiến thức. Giữ palette và kiểu nút hiện có.
- `src/test/java/com/beautyshop/service/KienThucBulkMariaDbTest.java`: bổ sung render một bản nháp bị chặn, REJECT không verified vẫn tới trang xác nhận và chưa ghi trạng thái; mở rộng ca 50 dòng/phân trang và giữ jobState.
- `docs/DECISIONS.md`: ghi quyết định đã được owner duyệt trong prompt, bổ sung cách xác nhận nguồn hàng loạt cho BULK-01. `docs/03-roadmap-and-team.md`: cập nhật kết quả và giới hạn.
- `docs/qa/AI-KNOWLEDGE-UX-01/`: script, log và kết quả kiểm chứng của task.

Đã đọc lại `knowledge-confirm.html`, `KienThucSanPham_Service.java` và `DuyetKienThuc_Form.java`. Giữ backend kiểm nguồn, DRAFT, snapshot, giới hạn 50, concurrency, ROLE_ADMIN, CSRF, audit và transaction. Trang xác nhận cuối trước ghi database giữ nguyên. AGENTS.md đã có đầy đủ ràng buộc workspace nên không cần sửa thêm. Không sửa V27, worker, catalog, giá, tồn hoặc database demo. Test ghi dữ liệu giả vào hai schema QA được pin sẵn trong test BULK-01/BULK-02.

## Kết quả kiểm thử

- PASS: Maven 3.9.11, Java 21.0.13, `mvn test` với cache offline và giới hạn bộ nhớ: 591 ca, 370 PASS, 0 FAIL/ERROR, 221 SKIPPED. Trong đó `KienThucBulkMariaDbTest` 19/19, `KienThucBulkRulesTest` 21/21, `KienThucBulkSecurityTest` 1/1 và `KienThucHaiAdminMariaDbTest` 1/1. Các ca tích hợp ngoài gate của task giữ điều kiện môi trường và được SKIPPED; không tính là PASS.
- PASS: `mvn -DskipTests package` với cùng cache, JDK 21 và cấu hình bộ nhớ.
- PASS: `node --test docs/qa/AI-KNOWLEDGE-UX-01/selection.test.cjs`: 12 ca mô phỏng DOM, chạy trực tiếp script production. Bao phủ chọn/bỏ chọn tất cả, cam kết rõ ràng, hủy/close, blocked, disabled, riêng từng trường, bộ đếm, APPROVE/REJECT, 1/50 bản nháp, lựa chọn thay đổi, vượt 50, không có bản nháp và fallback không hỗ trợ dialog. Mô phỏng DOM không chứng minh layout, native focus trap, phím Escape hoặc serialization của trình duyệt.
- PASS: `node --check src/main/resources/static/js/ai-knowledge.js`, `git diff --check`.
- Lượt Maven đầu FAIL do JAVA_HOME kế thừa trỏ JDK không hỗ trợ release 21. Đã sửa script lấy JDK từ `java.exe` trên PATH; lưu log thất bại và log chạy lại thành công riêng biệt.
- Visual QA 1440px, 768px, 390px: **NOT RUN**. Browser runtime trả `No browser is available`, danh sách browser trả `[]` sau bước troubleshooting. Không có screenshot. Chưa xác minh render thực tế, tràn ngang, focus trap/khôi phục focus hoặc thao tác bàn phím native. Các breakpoint và kích thước ở trên là cấu hình CSS đã triển khai, không phải kết quả đo trình duyệt.

## Bằng chứng và chạy lại

- `docs/qa/AI-KNOWLEDGE-UX-01/verification.json`: tổng hợp kết quả và phạm vi.
- `docs/qa/AI-KNOWLEDGE-UX-01/environment.txt`: Maven, Java và Node.
- `docs/qa/AI-KNOWLEDGE-UX-01/full-tests.txt`, `package-tests.txt`, `full-tests-initial-java-home.txt`: log Maven.
- `docs/qa/AI-KNOWLEDGE-UX-01/selection.test.cjs`, `js-tests.txt`: mô phỏng hành vi JavaScript.
- `docs/qa/AI-KNOWLEDGE-UX-01/static-checks.txt`, `browser-qa.json`: kiểm tra tĩnh và trạng thái browser.
- `docs/qa/AI-KNOWLEDGE-UX-01/verify.ps1`: chạy trong repository chính bằng PowerShell con với `-Mode Full` hoặc `-Mode Package`; cần DB_USER/DB_PASSWORD từ môi trường và cache Maven hiện có. Mọi temp/log thuộc repository. Script không ghi vào demo.

## Git

Chỉ tích hợp tại repository root xác định bằng Git. Bảo toàn các file untracked sẵn có: ba POM QA BULK-02, `.v17-checkout/`, `docs/prompts/NangCap/`, bằng chứng OPENAI-06 và SYNC-GITHUB-MAIN. Không worktree/clone/reset/clean/stash hoặc đổi nhánh. Commit/push chỉ gồm file thuộc task. Trạng thái giao nhận ghi ở `docs/qa/AI-KNOWLEDGE-UX-01/git-delivery.txt` và phản hồi kết thúc; không merge PR.

Phiên này chưa tạo được commit: `git add` thất bại với `.git/index.lock: Permission denied`. Index còn trống, HEAD vẫn `452aa46342c322238e789a88f7f903f37316e27d`; push NOT RUN. PR #44 vẫn OPEN/DRAFT. Maven CI và Docker team stack của HEAD cũ đều SUCCESS; chưa có Actions cho thay đổi UX chưa commit. `docs/qa/AI-KNOWLEDGE-UX-01/publish.ps1` cung cấp bước commit/push theo allowlist để chạy trong phiên có quyền ghi Git, không đổi quyền hoặc tạo Git metadata thay thế.
