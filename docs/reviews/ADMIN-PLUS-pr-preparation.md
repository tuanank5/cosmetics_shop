# ADMIN-PLUS · Chuẩn bị review ngày 30/11/2026

**Trạng thái: đã tách và kiểm tra năm patch. Đang chờ commit CORE-01 để tạo nhánh và Draft PR.** Nhánh gốc `feat/img-product-images` vẫn ở `50164741a566ffe1dc04559f4ccf88ae4a01286f`, index gốc trống. Không tạo commit, push, merge hoặc kích hoạt deployment.

## Base và thứ tự migration

`git fetch origin` trả lỗi quyền ghi `.git/FETCH_HEAD`; `git ls-remote` không kết nối được GitHub qua HTTPS của shell. Đã xác minh trực tiếp bằng GitHub API: SHA của main trùng ref cục bộ; đọc được V14, đường dẫn V15 và V16 trả 404. Đã duyệt hết 28 nhánh của repository và kiểm tra đường dẫn V16 trên từng nhánh, cả 28 trả 404. `git log --all` cục bộ cũng chưa có commit thêm V15/V16. [Main đã đối chiếu](https://github.com/tuanank5/cosmetics_shop/commit/63f5888773bafc23dd8a294117871a9e460cc570)

Trong checkout độc lập, đã lấy main `63f5888773bafc23dd8a294117871a9e460cc570`, ghép nguồn từ candidate CORE-01 đã lưu dưới target theo manifest của CORE-01, tách riêng phần tài liệu CORE-01. Git tree của **baseline mô phỏng** là `471da8b4b2b7fa974c4b202415a9b07116027e94`. Git tree sau năm patch là `62d73ee665e2945069c8e29bf162dd1d9c990fb5`. Đây là tree dùng để tái lập kiểm thử; CORE-01 chưa có SHA commit công bố. [Manifest CORE-01](../qa/CORE-01/release/stage-files.txt)

Base PR dự kiến là nhánh CORE-01 thực tế sau khi công bố, hoặc main sau khi CORE-01 merge. Chuỗi cần có là V14 → V15 mã nghiệp vụ → V16 mã khách hàng/thanh toán → V17 marketing/backup. Đã giữ V15/V16 ngoài toàn bộ patch. Tất cả năm nhóm thuộc cùng một PR; nhóm 3 và 4 cần schema của nhóm 5 khi chạy ứng dụng.

## Bộ patch để review

| Thứ tự và commit dự kiến | Tệp trong staged diff | Phạm vi |
|---|---:|---|
| 1 · `feat(voucher): thêm bộ chọn phạm vi và đối tượng khách hàng` | 9 | Endpoint tìm kiếm, truy vấn theo lô, DTO/service validate, form chỉnh sửa, CSS/JS picker và test voucher. |
| 2 · `fix(admin): giới hạn thao tác khóa ở tài khoản Customer` | 3 | Guard ở service, vùng xác nhận trong danh sách user, regression tài khoản/audit. |
| 3 · `feat(notify): tích hợp chiến dịch, consent và email outbox` | 21 | Inbox, compose/preview, opt-in và hủy, worker, CTA voucher và kiểm tra trước khi xóa voucher đã liên kết. |
| 4 · `feat(backup): quản trị backup mã hóa và xác minh restore` | 8 | Quyền operator, audit/job, UI, dump, manifest, restore verifier và hook test. |
| 5 · `feat(db): thêm V17 và hồ sơ nghiệm thu ADMIN-PLUS` | 33 | Chỉ migration V17, assertion nâng cấp, QA tích hợp liên nhóm gồm backup và email, runbook và hồ sơ kiểm thử. |

Danh mục ghi từng đường dẫn và từng hunk theo số dòng trên baseline của chính nhóm đó; hai ảnh chỉ có binary diff. Mỗi patch đã được áp dụng lại tuần tự vào index kiểm tra riêng bằng `git apply --cached --check`, sau đó so staged diff và chạy `git diff --cached --check`. SHA-256 của từng patch và tree sau mỗi lần áp dụng có trong JSON. Thư mục prep là tài liệu bàn giao ở workspace gốc, nằm ngoài payload của năm patch. [Danh mục hunk](../qa/ADMIN-PLUS-PR/hunks.md) · [Digest và tree](../qa/ADMIN-PLUS-PR/patch-checks.json) · [Năm patch](../qa/ADMIN-PLUS-PR/patches/)

Các ranh giới đã kiểm tra:

Trước khi ghép nhóm tiếp theo, đã xuất cây source/POM riêng cho từng mốc 1–4 và chạy lại `mvn test-compile` trong build directory riêng. Cả bốn mốc biên dịch được mã ứng dụng và mã test; kiểm thử hành vi chạy trên mốc 5 có V17. [Kết quả từng mốc](../qa/ADMIN-PLUS-PR/checkpoints.json)

- `NguoiDung_Service` chỉ lấy guard đối với tài khoản đích. Phần hiển thị trạng thái xác minh email và bố cục dashboard thuộc UI-04. `auth/account.html` chỉ thêm liên kết Thông báo.
- `Security_Config` chỉ mở route hủy đăng ký. Quyền GET/HEAD cho nhiều góc ảnh thuộc IMG. `admin.css` tách picker sang nhóm 1 và preview email sang nhóm 3.
- Endpoint và picker ban đầu của ADMIN-01, lựa chọn đích và composer của ADMIN-02 là phần nền cần thiết cho voucher/notification. Hai phần được tích hợp theo chức năng. Không lấy dashboard tài khoản, payment history UI-01, accordion UI-02, trang đơn UI-03, ảnh IMG-37/38, sticky header UI-05 hoặc các báo cáo và ảnh QA riêng của chúng.
- `PhieuGiamGia_Repository/Service` chia validate khách của voucher và điều kiện xóa khi có chiến dịch. Code/test cho mã hiển thị CORE-01 đã nằm trong baseline. Roadmap và DECISIONS chỉ thêm mục ADMIN-PLUS. Fixture SMTP/backup tổng hợp nằm ở nhóm 5 vì dùng cả hai service.
- Payload không có .env, private key, certificate, archive, JAR, SQL dump hay log thô. Đã kiểm tra đường dẫn và quét phần dòng thêm cho khối private key và địa chỉ email ngoài miền fixture/địa chỉ gửi công khai.

## Kiểm thử và CI

Maven offline, Java 21, test/package trên candidate, checkout độc lập và Maven repository có quyền ghi. Kết quả mặc định **281 PASS, 188 SKIPPED, 0 lỗi**, tổng 469. Chênh lệch 12 bài so với 481 của workspace gốc đến từ test ảnh, product card, accordion và repository cửa hàng thuộc task khác. JAR Spring Boot tạo thành công; SHA-256 `cdac3a9ff49cd082df7f9a4ad9abf7322cf863099c5e45710486027fdfb5f74c`. JS picker/hủy đăng ký và parser Python của hai script backup đã qua kiểm tra cú pháp. [Maven test](../qa/ADMIN-PLUS-PR/test.txt) · [Package](../qa/ADMIN-PLUS-PR/package.txt)

Workflow duy nhất trong tree main đã kiểm tra chạy khi push hoặc pull_request với quyền contents:read, Java 21, Maven test và package. Không có bước deploy hoặc lệnh migrate thật trong workflow. Tích hợp triển khai hoặc webhook cấu hình ngoài Git chưa được xác minh. Trước khi publish cần đối chiếu lại workflow trên base thực và deployment integration phía host. [Workflow tại SHA đã kiểm tra](https://github.com/tuanank5/cosmetics_shop/blob/63f5888773bafc23dd8a294117871a9e460cc570/.github/workflows/ci.yml)

## Điều kiện tạo PR, merge và vận hành

Fixture trên đúng tree cuối chạy **67/67 PASS**, gồm MariaDB, MongoDB, SMTP loopback, backup/restore fixture và Chrome sáu trang ở 1440, 768, 390 px. Đối chiếu theo lớp và phương thức: 60 trong 188 bài skip đã thực thi bổ sung, 128 bài vẫn NOT_RUN và 7 bài còn lại của fixture trùng lượt mặc định. Tổng cộng 341 định danh đạt trong 469 bài của candidate. [Log fixture](../qa/ADMIN-PLUS-PR/integration.txt) · [Browser](../qa/ADMIN-PLUS-PR/browser.json) · [Ma trận đủ 188 ca](../qa/ADMIN-PLUS-PR/skipped-coverage.tsv)

Nội dung sẵn dùng khi mở Draft PR có ở [bản mô tả PR](../qa/ADMIN-PLUS-PR/draft-pr.md). Bằng chứng chạy trên nhánh PR thực tế chờ base đã công bố.

Khi có base thực, dựng checkout sạch từ commit đó, đối chiếu nội dung/checksum V15 và V16, áp tuần tự từng patch vào index, xem staged diff so với HEAD trước từng commit. Nếu context khác, đối chiếu hunk và chạy lại test trên tree cuối. Kiểm tra merge-base và git log của PR chỉ có năm commit ADMIN-PLUS. Chỉ mở Draft PR sau khi các điều kiện trên đạt. Merge cần CI trên SHA thật và CORE-01 đã vào nhánh đích.

Live release còn chờ backup nguồn mã hóa, restore QA của chính bản nguồn, đối soát liên store, Gmail smoke một địa chỉ owner đã opt-in và xác nhận hộp thư. Tắt worker marketing và hủy/đối soát outbox nếu vận hành lỗi. Với lỗi schema, giữ nguồn được bảo vệ và diễn tập recovery sang đích riêng trước khi chuyển lưu lượng. Phiên tách PR không truy cập database demo, Gmail hoặc dữ liệu backup thật. [Release gates](ADMIN-PLUS-final-release-gates.md)
