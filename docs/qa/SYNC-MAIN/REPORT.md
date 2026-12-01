# SYNC-MAIN-PUBLISH-FINAL — đã mở PR

Ngày 02/12/2026, fetch và ls-remote xác nhận main ở d0f3a002a487c5359d13b9b0e9a2973f158669de. Kiểm tra merge-base xác nhận main là ancestor của fd31e85. Tạo nhánh integrate/beautyshop-sync-20261202 trong checkout chính và commit riêng biên bản phiên trước. Push thành công. ls-remote xác nhận tip khi mở PR là 3b45d42aaa7d04d89f33e23a11e48a2a54dd6107. GitHub CLI xác nhận [PR #31](https://github.com/tuanank5/cosmetics_shop/pull/31) đang OPEN, base main, MERGEABLE. Commit ghi mục này chỉ cập nhật báo cáo.

Diff gồm 38 đường dẫn. Mã production và migration trùng main. Đã rà đường dẫn, các dòng thêm trong lịch sử và ba ảnh thanh toán ở 390, 768 và 1440 px. Không phát hiện credential, thông tin cá nhân, checkpoint hoặc dữ liệu runtime trong phần xuất bản. Dòng thanh toán DEMO-020 là fixture MoMo mock. Checkout lồng vẫn untracked. Phiên này chỉ sửa báo cáo, dùng lại kết quả build và kiểm thử bên dưới. Database dev/demo không được truy cập.

# SYNC-MAIN-RESUME — kiểm chứng bản tích hợp

**Đã tích hợp vào nhánh local.** Commit tích hợp c9aca1143f0abf90e86e79dd49b5acae2855f159 đã được fast-forward từ 5016474 vào feat/img-product-images. integrate/sync-main-resume giữ cùng kết quả. Trước khi đổi nhánh tham chiếu, đã đối chiếu lại toàn bộ checkpoint, kiểm tra các đường dẫn tracked mới không đè file ignored, thử read-tree ở chế độ dry-run và xác nhận tree ID trước git merge --ff-only. Sau khi nhập, 16 file chỉ có nội dung riêng local và hai mục xóa đã được đối chiếu lần cuối. Git status chỉ còn checkout lồng .v17-checkout/ là untracked. HEAD của checkout lồng giữ nguyên. Không push. Database dev/demo có sẵn không tham gia kiểm thử. Dữ liệu fixture native nằm trong worktree kiểm thử, ngoài Git. Đây là biên bản tích hợp local, các giới hạn kiểm chứng môi trường thật nêu bên dưới.

GitHub và origin/main đã đối chiếu lại qua ls-remote và fetch tại d0f3a002a487c5359d13b9b0e9a2973f158669de. Merge base là 50164741a566ffe1dc04559f4ccf88ae4a01286f, chênh lệch 0/25. Cả git-dir và git-common-dir ở checkout gốc là .git. Fetch ghi thành công FETCH_HEAD, object và ref. Git Credential Manager đã cấu hình, đọc repository qua HTTPS thành công. Không thấy biến proxy hay khóa cấu hình proxy. Chưa thử quyền ghi trên GitHub.

Checkpoint logs/SYNC-MAIN-20261202-015630/ giữ nguyên ZIP, bare repo và manifest. git fsck --full hoàn tất, ref backup đúng HEAD. Đã đọc và so từng byte cả 358 mục ZIP, đối chiếu tập đường dẫn Git và hai đường dẫn xóa. Chỉ bổ sung bản báo cáo cũ vào checkpoint. Checkout lồng và file ignored giữ nguyên tại chỗ.

Đã tạo integrate/sync-main-resume trong logs/sync-integration từ HEAD gốc và merge --ff-only origin/main. Trong 358 mục, 313 trùng tip theo nội dung Git, 29 trùng blob lịch sử đã được tích hợp rồi phát triển tiếp, 16 mục là QA/tài liệu riêng. Bảo toàn hai thao tác xóa theo manifest vì remote không thay đổi hai file đó. Không phát sinh conflict ở index. Mã chạy, template, assets, migration và test của ứng viên trùng tip remote. V15–V17 không cần sửa checksum, tip có thêm V18–V20. Chi tiết từng đường dẫn và commit đối chiếu trong local-files.tsv, remote-files.txt, commits.txt.

Maven dùng JDK 21. Lượt mặc định chạy 503 test, đạt 300, bỏ qua 203 theo điều kiện fixture. Node test tilt đạt 11/11. Lượt integration dùng MariaDB 11.4 và MongoDB 7 trong container mới, cổng ngẫu nhiên chỉ bind loopback.

### Kết quả kiểm chứng trong phiên resume

- Maven mặc định đạt 300/300 test đã chạy. Lượt đầu bật fixture đạt 447, có 13 failure, 49 error và 36 skipped. Ba nguyên nhân đã xác định là thiếu schema refund_evidence, sai tên database fixture MongoDB, và giới hạn kết nối trên MariaDB khi cache nhiều Spring context.
- Lượt thứ hai trên container mới còn một lỗi assertion. Fixture thống kê đặt thời điểm tạo yêu cầu đổi trả ở năm 2020 nhưng dashboard đọc tối đa năm yêu cầu mới nhất toàn hệ thống. Đã dùng thời điểm UTC hiện tại cho yêu cầu của fixture. Các đơn hàng và kỳ doanh thu kiểm thử vẫn ở tháng 3/2020.
- Lượt integration sau sửa đạt 511, failure 0, error 0, skipped 34, tổng 545. Có kiểm thử tạo và nâng schema, JPA validate, tài khoản/quyền sở hữu/CSRF, checkout COD, tồn theo SKU, voucher, MoMo mock, đơn hàng/đổi trả/hoàn tiền, review, AI FAQ/RAG và giao diện. Lượt migration xác thực riêng đạt 2/2.
- Packaging đạt BUILD SUCCESS. JAR chạy với profile dev, MariaDB trên schema mới. Smoke HTTP cho /, /products, /login, /cart trả 200. Khách truy cập /admin được chuyển đến /login. Test trình duyệt Edge cho ảnh đại diện đã thực hiện upload multipart, xem trước, tải lại, giới hạn dung lượng và xóa ảnh ở ba chiều rộng.
- Đã chạy thêm fixture MariaDB native, MongoDB standalone, trình duyệt và backup/restore tổng hợp. Đã kiểm chứng archive mã hóa và khôi phục vào đích fixture riêng. Lượt bổ sung phát hiện test lịch sử tư vấn còn yêu cầu đúng 11 migration và hai kịch bản trình duyệt vẫn dùng tương tác cũ. Đã cập nhật assertion để kiểm đủ từng phiên bản V1–V20, mở phần chọn lý do khóa tài khoản, và thao tác qua bộ chọn khách hàng thực tế trên form thông báo. Fixture SMTP mô phỏng cần profile qa để cho phép relay loopback.
- Bằng chứng trong thư mục này gồm integration.txt, integration-retest.txt, integration-final.txt, auth-migration.txt, package-final.txt, smoke.json và supplemental/. Số liệu những lần chạy có phạm vi giao nhau không cộng dồn.
- Dữ liệu giao dịch, SMTP, OAuth và cổng thanh toán sử dụng fixture/mock theo từng test. Không kiểm tra giao dịch MoMo Sandbox bên ngoài, OAuth nhà cung cấp thật, phát thư thật hoặc khôi phục dữ liệu production.

### Đối chiếu cuối trước commit

96/96 ảnh phụ của 32 SKU khớp SHA-256 inventory. Đã xem lại CSRF/IPN, phân quyền Admin, đơn hàng/vận chuyển, voucher tự sinh, ảnh sản phẩm, lookup review và đồng bộ entity/repository/template. Bản ứng viên chỉ khác main ở bốn file kiểm thử đang hoạt động (hai Java, hai JavaScript), hai thao tác xóa của local và tài liệu/bằng chứng. Danh sách thay đổi sản phẩm phía remote có 446 đường dẫn.

Trong 74 test fixture bổ sung, 68 đạt ngay. Sáu trường hợp lỗi được đối soát và chạy lại: ba trường hợp SMTP với profile qa, một assertion Flyway và hai luồng WebKit. Lượt retest trong supplemental/retest.txt đạt 25/26. Test thông báo còn lại đã đạt riêng trong supplemental/notify-final.txt sau khi dùng nút Xong đóng bảng chọn người nhận trước khi bấm xem trước. Đã đối chiếu số liệu từng bộ và log BUILD SUCCESS của các lượt chạy lại. Refund WebKit, nâng cấp xác thực từ V5/V6, kiểm tra review MongoDB (9/9), đọc hai bản ghi BSON legacy và round-trip bằng mã hiện hành (1/1) đều đạt. Hai pha chạy binary legacy old-write/old-read không được tái thực hiện. Đã so lại tip GitHub trước commit. Không phát sinh thay đổi mã production hoặc migration.

## Báo cáo lịch sử trước resume

# SYNC-MAIN — BLOCKED

## Trạng thái tích hợp

Nhánh trước và sau là `feat/img-product-images`, HEAD `50164741a566ffe1dc04559f4ccf88ae4a01286f`. Không có commit local vượt upstream của nhánh. GitHub xác nhận main ở `d0f3a002a487c5359d13b9b0e9a2973f158669de`, đi trước HEAD 25 commit, đi sau 0. Merge base là `50164741a566ffe1dc04559f4ccf88ae4a01286f`. Chưa tích hợp commit nào.

Git CLI không ghi được .git/FETCH_HEAD (Permission denied). Git ls-remote không kết nối được github.com:443. Connector GitHub đọc được metadata, không cung cấp Git object database cho checkout. Cả repo chính và .v17-checkout đều thiếu object của tip mới. Quyền ghi .git của checkout gốc bị giới hạn trong phiên này.

## Checkpoint và phục hồi

Trong thư mục riêng được Git bỏ qua `logs/SYNC-MAIN-20261202-015630/` có bare repo `checkpoint.git` với nhánh `backup/sync-main-20261202-015630` tại HEAD ban đầu, `working-tree.zip` và `deleted.json`. Archive đã kiểm CRC và tập tên file, chứa 79 file tracked đã sửa và 279 file untracked ngoài checkout lồng. Manifest ghi hai file tracked đã xóa. Không có thay đổi staged. Checkout lồng .v17-checkout và các file ignored/runtime giữ tại chỗ, không thuộc bản ZIP. Giữ checkpoint riêng tư và giữ nguyên thư mục logs khi cần rollback.

Để phục hồi độc lập, clone nhánh backup từ checkpoint.git sang một thư mục mới, giải nén ZIP vào clone, rồi tái hiện hai mục xóa được ghi trong deleted.json sau khi đối chiếu đường dẫn. Bản gốc chưa cần rollback.

## Phạm vi và rủi ro

Origin/main cache tại b5d48c0 có 9 commit phía remote trong tầm nhìn của Git local: 63f5888 (ảnh SKU), b622666 (voucher), 62ee7fe (mã nghiệp vụ), 819aaae (phân quyền Customer), acda7f4 (email khuyến mãi), 1d54805 (sao lưu mã hóa), 1ba4a49 (V17 và QA), 025d683 và b5d48c0 (merge). Không có commit chỉ ở local theo so sánh GitHub. Chưa thu được danh sách SHA đầy đủ của 25 commit từ Git CLI.

Cache đã thêm V15, V16 và V17 cùng tên với migration untracked ở local. Chưa xác minh nội dung và checksum áp dụng ở môi trường thực. Danh sách GitHub bên dưới có giới hạn 300 đường dẫn, không phải toàn bộ diff nếu vượt ngưỡng. File chồng lấn chỉ là ứng viên conflict. Chưa chạy merge nên chưa có danh sách conflict thực hoặc quyết định resolution. Không sửa migration, schema hoặc dữ liệu.

## Kiểm chứng

Java CLI 21.0.13, Maven 3.9.11 đang dùng Java 17. Khi build cần cấu hình Maven với JDK 21. Chưa tạo ứng viên tích hợp để kiểm thử. Build JAR, unit/integration/security/regression, giao diện, Docker, runtime, Flyway khởi tạo sạch và nâng cấp đều **NOT VERIFIED**. PASS/FAIL/ERROR/SKIPPED chưa có số liệu cho bản tích hợp. Chưa có kết luận bảo toàn chức năng cho các nhóm Customer, Admin, xác thực, catalog/ảnh/SKU, giỏ/checkout, đơn/thanh toán/tồn kho, đổi trả/hoàn tiền, voucher, chatbot, email, sao lưu và UI. Không có file nghiệp vụ thêm/sửa/xóa bởi nhiệm vụ. Báo cáo là file mới duy nhất ngoài checkpoint ignored. Không commit, push hay đổi nhánh.

Git status ban đầu: 79 modified, 2 deleted, 156 mục untracked theo cách gom thư mục mặc định. Báo cáo tạo thêm docs/qa/SYNC-MAIN/. Hai file xóa là thay đổi có trước, chưa có bằng chứng về lý do để phục hồi hoặc chấp nhận xóa trong commit.

## File thay đổi phía GitHub so với HEAD local (trích xuất connector)

```text
modified	.gitignore
modified	README.md
added	assets-raw/products/DEMO-001/detail.png
added	assets-raw/products/DEMO-001/front.png
added	assets-raw/products/DEMO-001/side.png
added	assets-raw/products/DEMO-002/detail.png
added	assets-raw/products/DEMO-002/front.png
added	assets-raw/products/DEMO-002/side.png
added	assets-raw/products/DEMO-003/detail.png
added	assets-raw/products/DEMO-003/front.png
added	assets-raw/products/DEMO-003/side.png
added	assets-raw/products/DEMO-004/detail.png
added	assets-raw/products/DEMO-004/front.png
added	assets-raw/products/DEMO-004/side.png
added	assets-raw/products/DEMO-005/detail.png
added	assets-raw/products/DEMO-005/front.png
added	assets-raw/products/DEMO-005/side.png
added	assets-raw/products/DEMO-006/detail.png
added	assets-raw/products/DEMO-006/front.png
added	assets-raw/products/DEMO-006/side.png
added	assets-raw/products/DEMO-007/detail.png
added	assets-raw/products/DEMO-007/front.png
added	assets-raw/products/DEMO-007/side.png
added	assets-raw/products/DEMO-008/detail.png
added	assets-raw/products/DEMO-008/front.png
added	assets-raw/products/DEMO-008/side.png
added	assets-raw/products/DEMO-009/detail.png
added	assets-raw/products/DEMO-009/front.png
added	assets-raw/products/DEMO-009/side.png
added	assets-raw/products/DEMO-010/detail.png
added	assets-raw/products/DEMO-010/front.png
added	assets-raw/products/DEMO-010/side.png
added	assets-raw/products/DEMO-011/detail.png
added	assets-raw/products/DEMO-011/front.png
added	assets-raw/products/DEMO-011/side.png
added	assets-raw/products/DEMO-012/detail.png
added	assets-raw/products/DEMO-012/front.png
added	assets-raw/products/DEMO-012/side.png
added	assets-raw/products/DEMO-013/detail.png
added	assets-raw/products/DEMO-013/front.png
added	assets-raw/products/DEMO-013/side.png
added	assets-raw/products/DEMO-014/detail.png
added	assets-raw/products/DEMO-014/front.png
added	assets-raw/products/DEMO-014/side.png
added	assets-raw/products/DEMO-015/detail.png
added	assets-raw/products/DEMO-015/front.png
added	assets-raw/products/DEMO-015/side.png
added	assets-raw/products/DEMO-016/detail.png
added	assets-raw/products/DEMO-016/front.png
added	assets-raw/products/DEMO-016/side.png
added	assets-raw/products/DEMO-017/detail.png
added	assets-raw/products/DEMO-017/front.png
added	assets-raw/products/DEMO-017/side.png
added	assets-raw/products/DEMO-018/detail.png
added	assets-raw/products/DEMO-018/front.png
added	assets-raw/products/DEMO-018/side.png
added	assets-raw/products/DEMO-019/detail.png
added	assets-raw/products/DEMO-019/front.png
added	assets-raw/products/DEMO-019/side.png
added	assets-raw/products/DEMO-020/detail.png
added	assets-raw/products/DEMO-020/front.png
added	assets-raw/products/DEMO-020/side.png
added	assets-raw/products/DEMO-021/detail.png
added	assets-raw/products/DEMO-021/front.png
added	assets-raw/products/DEMO-021/side.png
added	assets-raw/products/DEMO-022/detail.png
added	assets-raw/products/DEMO-022/front.png
added	assets-raw/products/DEMO-022/side.png
added	assets-raw/products/DEMO-023/detail.png
added	assets-raw/products/DEMO-023/front.png
added	assets-raw/products/DEMO-023/side.png
added	assets-raw/products/DEMO-024/detail.png
added	assets-raw/products/DEMO-024/front.png
added	assets-raw/products/DEMO-024/side.png
added	assets-raw/products/DEMO-025/detail.png
added	assets-raw/products/DEMO-025/front.png
added	assets-raw/products/DEMO-025/side.png
added	assets-raw/products/DEMO-026-B/detail.png
added	assets-raw/products/DEMO-026-B/front.png
added	assets-raw/products/DEMO-026-B/side.png
added	assets-raw/products/DEMO-026/detail.png
added	assets-raw/products/DEMO-026/front.png
added	assets-raw/products/DEMO-026/side.png
added	assets-raw/products/DEMO-027/detail.png
added	assets-raw/products/DEMO-027/front.png
added	assets-raw/products/DEMO-027/side.png
added	assets-raw/products/DEMO-028/detail.png
added	assets-raw/products/DEMO-028/front.png
added	assets-raw/products/DEMO-028/side.png
added	assets-raw/products/DEMO-029/detail.png
added	assets-raw/products/DEMO-029/front.png
added	assets-raw/products/DEMO-029/side.png
added	assets-raw/products/DEMO-030/detail.png
added	assets-raw/products/DEMO-030/front.png
added	assets-raw/products/DEMO-030/side.png
added	assets-raw/products/DEMO-031/detail.png
added	assets-raw/products/DEMO-031/front.png
added	assets-raw/products/DEMO-031/side.png
modified	assets-raw/products/manifest.json
modified	docs/03-roadmap-and-team.md
modified	docs/DECISIONS.md
modified	docs/data/bang_doi_chieu_ten.csv
modified	docs/deployment/01-local-db-and-flyway.md
modified	docs/deployment/06-p10-demo.md
modified	docs/deployment/07-product-images.md
added	docs/deployment/08-promotional-email.md
added	docs/deployment/09-real-backup.md
modified	docs/design/02-erd.md
modified	docs/design/03-order-payment-inventory.md
added	docs/handoff/2026-11-30.md
added	docs/qa/ADMIN-PLUS-FINAL/browser/browser.json
added	docs/qa/ADMIN-PLUS-FINAL/browser/concurrent.txt
added	docs/qa/ADMIN-PLUS-FINAL/browser/initial.txt
added	docs/qa/ADMIN-PLUS-FINAL/browser/integration.txt
added	docs/qa/ADMIN-PLUS-FINAL/default-skipped.txt
added	docs/qa/ADMIN-PLUS-FINAL/integration.txt
added	docs/qa/ADMIN-PLUS-FINAL/maven-initial.txt
added	docs/qa/ADMIN-PLUS-FINAL/maven-package.txt
added	docs/qa/ADMIN-PLUS-FINAL/maven-test.txt
added	docs/qa/ADMIN-PLUS-FINAL/security/integration.txt
added	docs/qa/ADMIN-PLUS-PR/browser.json
added	docs/qa/ADMIN-PLUS-PR/checkpoints.json
added	docs/qa/ADMIN-PLUS-PR/draft-pr.md
added	docs/qa/ADMIN-PLUS-PR/hunks.md
added	docs/qa/ADMIN-PLUS-PR/integration.txt
added	docs/qa/ADMIN-PLUS-PR/package.txt
added	docs/qa/ADMIN-PLUS-PR/patch-checks.json
added	docs/qa/ADMIN-PLUS-PR/patches/01.patch
added	docs/qa/ADMIN-PLUS-PR/patches/02.patch
added	docs/qa/ADMIN-PLUS-PR/patches/03.patch
added	docs/qa/ADMIN-PLUS-PR/patches/04.patch
added	docs/qa/ADMIN-PLUS-PR/patches/05.patch
added	docs/qa/ADMIN-PLUS-PR/skipped-coverage.tsv
added	docs/qa/ADMIN-PLUS-PR/test.txt
added	docs/qa/ADMIN-PLUS/.gitignore
added	docs/qa/ADMIN-PLUS/archive_fixture.py
added	docs/qa/ADMIN-PLUS/browser.cjs
added	docs/qa/ADMIN-PLUS/browser.json
added	docs/qa/ADMIN-PLUS/integration.txt
added	docs/qa/ADMIN-PLUS/results.json
added	docs/qa/ADMIN-PLUS/run-fixture.ps1
added	docs/qa/ADMIN-PLUS/verify-maven.ps1
added	docs/qa/BUG-REVIEW-01/http-after.json
added	docs/qa/BUG-REVIEW-01/http-before.json
added	docs/qa/BUG-REVIEW-01/kiem-tra-http.mjs
added	docs/qa/CORE-01/demo-inventory.txt
added	docs/qa/CORE-01/mariadb.txt
added	docs/qa/CORE-01/package.txt
added	docs/qa/CORE-01/prefixes.txt
added	docs/qa/CORE-01/regression.txt
added	docs/qa/CORE-01/release/candidate-tests.json
added	docs/qa/CORE-01/release/customer-detail.patch
added	docs/qa/CORE-01/release/demo-readonly.tsv
added	docs/qa/CORE-01/release/flyway-repeat.txt
added	docs/qa/CORE-01/release/parallel-sequences.json
added	docs/qa/CORE-01/release/schema-comparison.json
added	docs/qa/CORE-01/release/skipped-176.tsv
added	docs/qa/CORE-01/release/stage-files.txt
added	docs/qa/CORE-01/restart.txt
added	docs/qa/CORE-01/restore.txt
added	docs/qa/CORE-01/test.txt
added	docs/qa/GIT-CORE01-ADMINPLUS/admin-pr.md
added	docs/qa/GIT-CORE01-ADMINPLUS/admin/browser.json
added	docs/qa/GIT-CORE01-ADMINPLUS/admin/flyway.tsv
added	docs/qa/GIT-CORE01-ADMINPLUS/admin/integration.txt
added	docs/qa/GIT-CORE01-ADMINPLUS/admin/package.txt
added	docs/qa/GIT-CORE01-ADMINPLUS/admin/skipped-coverage.tsv
added	docs/qa/GIT-CORE01-ADMINPLUS/admin/test.txt
added	docs/qa/GIT-CORE01-ADMINPLUS/core-pr.md
added	docs/qa/GIT-CORE01-ADMINPLUS/core/flyway.tsv
added	docs/qa/GIT-CORE01-ADMINPLUS/core/integration.txt
added	docs/qa/GIT-CORE01-ADMINPLUS/core/package.txt
added	docs/qa/GIT-CORE01-ADMINPLUS/core/test.txt
added	docs/qa/GIT-CORE01-ADMINPLUS/publish.ps1
added	docs/qa/IMG-38/.gitignore
added	docs/qa/IMG-38/active-skus.ps1
added	docs/qa/IMG-38/active-skus.tsv
added	docs/qa/IMG-38/browser-qa.mjs
added	docs/qa/IMG-38/browser-results.json
added	docs/qa/IMG-38/detail.png
added	docs/qa/IMG-38/dev-preflight.txt
added	docs/qa/IMG-38/front.png
added	docs/qa/IMG-38/http-results.json
added	docs/qa/IMG-38/inventory.json
added	docs/qa/IMG-38/inventory.py
added	docs/qa/IMG-38/main.png
added	docs/qa/IMG-38/maven-results.json
added	docs/qa/IMG-38/preview-dev.ps1
added	docs/qa/IMG-38/sheets.ps1
added	docs/qa/IMG-38/side.png
added	docs/qa/IMG-38/verify-http.mjs
added	docs/qa/IMG-38/verify-maven.ps1
added	docs/qa/INVENTORY-UI-01/mvn-package.txt
added	docs/qa/INVENTORY-UI-01/mvn-test-mariadb.txt
added	docs/qa/INVENTORY-UI-01/mvn-test.txt
added	docs/qa/INVENTORY-UI-01/sql-sau-checkout.txt
modified	docs/qa/PAYMENT/order-detail.cjs
added	docs/qa/PRODUCT-IMAGE-01/browser.cjs
added	docs/qa/PRODUCT-IMAGE-01/browser.json
added	docs/qa/PRODUCT-IMAGE-01/demo-assets.txt
added	docs/qa/PRODUCT-IMAGE-01/mariadb.txt
added	docs/qa/PRODUCT-IMAGE-01/maven.txt
added	docs/qa/PRODUCT-IMAGE-01/run-mariadb.ps1
added	docs/qa/SKU-01/mariadb.txt
added	docs/qa/SKU-01/maven.txt
added	docs/qa/SKU-01/run-mariadb.ps1
added	docs/qa/UI-01/layout.json
added	docs/qa/UI-02-3d/.gitignore
added	docs/qa/UI-02-3d/browser-attempt-initial.json
added	docs/qa/UI-02-3d/browser-qa.mjs
added	docs/qa/UI-02-3d/browser-results.json
added	docs/qa/UI-02-3d/dev-preflight.txt
added	docs/qa/UI-02-3d/http-results.json
added	docs/qa/UI-02-3d/implementation.patch
added	docs/qa/UI-02-3d/maven-results.json
added	docs/qa/UI-02-3d/preview-dev.ps1
added	docs/qa/UI-02-3d/tilt.test.mjs
added	docs/qa/UI-02-3d/verify-http.mjs
added	docs/qa/UI-02-3d/verify-maven.ps1
added	docs/qa/UI-02-3d/workspace-before.json
added	docs/qa/UI-02-3d/workspace-preservation.json
added	docs/qa/UI-02-accordion/.gitignore
added	docs/qa/UI-02-accordion/browser-checklist.md
added	docs/qa/UI-02-accordion/browser-status.json
added	docs/qa/UI-02-accordion/dev-preflight.txt
added	docs/qa/UI-02-accordion/http-results.json
added	docs/qa/UI-02-accordion/maven-results.json
added	docs/qa/UI-02-accordion/preview-dev.ps1
added	docs/qa/UI-02-accordion/verify-http.mjs
added	docs/qa/UI-02-accordion/verify-maven.ps1
added	docs/qa/UI-02/.gitignore
added	docs/qa/UI-02/browser-checklist.md
added	docs/qa/UI-02/browser-status.json
added	docs/qa/UI-02/dev-preflight.txt
added	docs/qa/UI-02/http-results.json
added	docs/qa/UI-02/implementation.patch
added	docs/qa/UI-02/maven-results.json
added	docs/qa/UI-02/preview-dev.ps1
added	docs/qa/UI-02/verify-http.mjs
added	docs/qa/UI-02/verify-maven.ps1
added	docs/qa/UI-05/.gitignore
added	docs/qa/UI-05/browser.cjs
added	docs/qa/UI-05/browser.json
added	docs/qa/UI-05/chrome.json
added	docs/qa/UI-05/results.md
added	docs/qa/UI-05/verify-maven.ps1
added	docs/qa/UI-ORDER-01/kiem-tra-responsive.mjs
added	docs/qa/UI-ORDER-01/maven-results.txt
added	docs/qa/UI-ORDER-01/responsive.json
added	docs/qa/UI-ORDER-01/run-browser.ps1
added	docs/qa/UI-PAYMENT-01/kiem-tra-responsive.mjs
added	docs/qa/UI-PAYMENT-01/maven-results.txt
added	docs/qa/UI-PAYMENT-01/responsive.json
added	docs/qa/UI-PAYMENT-01/run-browser.ps1
added	docs/qa/UI-USER-01/kiem-tra-responsive.mjs
added	docs/qa/UI-USER-01/responsive.json
added	docs/qa/UI-VOUCHER-01/kiem-tra-responsive.mjs
added	docs/qa/UI-VOUCHER-01/responsive.json
added	docs/qa/VOUCHER-01/mariadb.txt
added	docs/qa/VOUCHER-01/maven.txt
added	docs/qa/VOUCHER-01/migration.txt
added	docs/qa/VOUCHER-01/run-mariadb.ps1
modified	docs/requirements/01-srs.md
modified	docs/requirements/02-business-rules.md
added	docs/reviews/ADMIN-01-voucher-targets.md
added	docs/reviews/ADMIN-02-notification-composer.md
added	docs/reviews/ADMIN-PLUS-final-release-gates.md
added	docs/reviews/ADMIN-PLUS-pr-preparation.md
added	docs/reviews/ADMIN-PLUS-release-readiness.md
added	docs/reviews/BUG-REVIEW-01-lien-ket-don-mua-danh-gia.md
added	docs/reviews/CORE-01-ma-nghiep-vu.md
added	docs/reviews/CORE-01-release-readiness.md
added	docs/reviews/FLYWAY-V17-mariadb.md
added	docs/reviews/GIT-CORE01-ADMINPLUS-release.md
modified	docs/reviews/IMG-36-release-readiness.md
added	docs/reviews/IMG-38-bulk-multi-angle-integration.md
added	docs/reviews/INVENTORY-UI-01-an-lo-minh-hoa.md
added	docs/reviews/PRODUCT-IMAGE-01-anh-dai-dien.md
added	docs/reviews/SKU-01-ma-bien-the-tu-dong.md
added	docs/reviews/UI-01-lich-su-thanh-toan.md
added	docs/reviews/UI-02-3d-accordion-tilt.md
added	docs/reviews/UI-02-product-accordion.md
added	docs/reviews/UI-02-product-card-hover.md
added	docs/reviews/UI-03-customer-orders.md
added	docs/reviews/UI-04-account-dashboard.md
added	docs/reviews/UI-05-sticky-header.md
added	docs/reviews/UI-ORDER-01-chi-tiet-don-admin.md
added	docs/reviews/UI-PAYMENT-01-bang-lich-su-thanh-toan.md
added	docs/reviews/UI-USER-01-chi-tiet-tai-khoan-admin.md
added	docs/reviews/UI-VOUCHER-01-bang-quan-ly-ma-giam-gia.md
added	docs/reviews/VOUCHER-01-ma-tu-dong.md
added	docs/ui/screenshots/ADMIN-PLUS/backup-1440.png
added	docs/ui/screenshots/ADMIN-PLUS/backup-390.png
added	docs/ui/screenshots/BUG-REVIEW-01/chi-tiet-don-tu-danh-gia.png
added	docs/ui/screenshots/BUG-REVIEW-01/review-hop-le-va-mo-coi.png
added	docs/ui/screenshots/UI-05/home-scroll-1440.png
added	docs/ui/screenshots/UI-05/home-scroll-390.png
added	docs/ui/screenshots/UI-05/home-top-1440.png
added	docs/ui/screenshots/UI-ORDER-01/da-giao-1440.webp
added	docs/ui/screenshots/UI-ORDER-01/da-giao-375.webp
```

## SYNC-MAIN-PUBLISH ngày 02/12/2026 — chưa publish

Nhánh publish `integrate/beautyshop-sync-20261202` được tạo từ fd31e85 trong clone độc lập dưới logs/publish-sync-20261202. Checkout phụ gặp lỗi hết dung lượng khi giải nén, chỉ dùng ref Git để push. Checkout chính có .git chỉ đọc. Fetch lỗi quyền ghi FETCH_HEAD. Push HTTPS và ls-remote sau push đều lỗi kết nối github.com:443. GitHub API cũng bị chặn. Chưa xác minh tip main hiện tại hoặc ref publish trên GitHub, chưa có PR.

So với ref main local d0f3a00, c9aca11 có một parent d0f3a00, fd31e85 ghi nhận fast-forward. Phạm vi gồm bằng chứng QA, ảnh chụp, hai xóa đã đối chiếu ở trên và bốn thay đổi kiểm thử. Không có thay đổi production mới. Danh sách tree ứng viên không có .v17-checkout/, logs/, checkpoint.git, .env, ZIP hay dump theo các mẫu đã soát. TSV thanh toán DEMO-020 gồm một dòng dữ liệu demo nghiệp vụ. Có rà từ khóa trong file thêm/sửa; log supplemental chỉ nhắc tên kịch bản mật khẩu và authorization. Rà mẫu không bảo đảm phát hiện mọi secret hoặc PII trong hình. Không truy cập DB dev/demo.

Đối chiếu integration-final.txt với điều kiện JUnit cho 34 skipped:

| Số | Điều kiện ở lượt tổng |
|---:|---|
| 8 | Script trình duyệt riêng cho refund, return, auth, account, notify, shop, FAQ, RAG |
| 8 | KhuyenMaiEmail yêu cầu JDBC loopback đúng schema account_app |
| 13 | LichSuTuVan yêu cầu AI_HISTORY_IT |
| 1 | Backup yêu cầu BACKUP_SYNTHETIC_FIXTURE |
| 1 | Nâng cấp xác thực yêu cầu AUTH_02_MIGRATION_FIXTURE |
| 2 | Mongo review yêu cầu data01.backup hoặc DATA_01_MONGOD tùy phương thức |
| 1 | BSON yêu cầu ARCH_01_BSON_PHASE |

Lịch sử bổ sung và giới hạn binary legacy, SMTP, OAuth, MoMo nằm ở đầu báo cáo. Không cộng dồn các lượt chạy. Đối chiếu diff test: Flyway kiểm tra chính xác thứ tự V1–V20; timestamp mới chỉ dùng cho fixture yêu cầu đổi trả lọt top 5; luồng khóa tài khoản mở form qua summary; luồng thông báo chọn người nhận qua picker và xác nhận ID trước preview. Không thấy bỏ assertion nghiệp vụ trong bốn file. Phiên publish chỉ sửa báo cáo, không chạy lại Maven/Node. Kết quả phiên tích hợp là 511 đạt, 34 bỏ qua, 0 lỗi; Node 11/11; 96/96 ảnh khớp SHA-256.