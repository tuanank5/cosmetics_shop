# BeautyShop · Bàn giao tích hợp ngày 03/12/2026

## Trạng thái tiếp quản

Root được xác định bằng Git. Checkout ban đầu ở detached HEAD `8165aa3701bdf5070218cc4464fe1bcfa9d00a00`. Index và working tree của file tracked sạch. MERGE_HEAD, CHERRY_PICK_HEAD, rebase và sequencer đều vắng. HEAD đã push lên nhánh #48. Các branch backup, commit riêng và 87 mục untracked ban đầu được giữ tại chỗ, gồm checkout cũ, prompt, log và báo cáo. Danh sách đường dẫn ở [baseline-files.txt](../qa/BEAUTYSHOP-TAKEOVER-03/baseline-files.txt).

Main local, origin/main và GitHub ban đầu cùng ở `4ebb33e5e3aacf51938282ef808022ec85c75fd7`. Lịch sử first-parent đã chứa #38–45 và #47. Reflog và log MariaDB cho thấy phiên trước đã fast-forward main qua #47, ghép main vào #48, kiểm 8 ca import, bỏ qua 1 ca trình duyệt và push. Quy tắc workspace đã có trong AGENTS.md.

## Các PR

- [#48 Import Excel](https://github.com/tuanank5/cosmetics_shop/pull/48) tiếp tục từ đúng HEAD `8165aa3701bdf5070218cc4464fe1bcfa9d00a00`. HEAD chứa main. Không có conflict mới. Merge commit `911e92da5d281ad3d75e227e310b552e809580d6`. V32 tạo biên nhận với ràng buộc duy nhất cho yêu cầu và hash tệp. QA kiểm upload, preview, CSRF và quyền Admin, sinh SKU, lặp và xác nhận đồng thời, rollback, giỏ và COD. Edge kiểm download mẫu, gửi workbook, xác nhận, CSV và biên nhận cũ tại 1440, 768, 390 px. Flyway nâng V30 → V32 trên schema riêng, validate, giữ bản ghi catalog, chạy migrate lần hai có 0 thay đổi.
- [#46 Chat Customer/Admin](https://github.com/tuanank5/cosmetics_shop/pull/46) bắt đầu ở `15a9a7774c978d279a325aa42462f99a8855ec16`. Lịch sử QA cũ xác nhận Chat V29, trong khi Gallery trên main đã dùng V29. Owner xác nhận không có yêu cầu chuyển lịch sử ngoài schema QA đã biết. Schema Chat V29 cũ được giữ riêng. Nhánh tính năng ghép main bằng merge commit `c0622e59e8cdc7ad89ca9b02f6b3bad6d63ea1bb`, chuyển nguyên SQL của Chat sang V33 sau V32. Conflict duy nhất ở verify-compose.sh. Bản ghép đối chiếu toàn bộ manifest và kiểm schema Gallery, Tracking, Import cùng bốn bảng Chat. Security giữ matcher Customer/Admin, session, CSRF và endpoint cũ. POM giữ POI và security-messaging. Footer, app.js và nav giữ liên kết Chat, trợ lý AI và consent. QA V32 → V33 validate, giữ bản ghi cũ và migrate lần hai có 0 thay đổi. Chrome xác nhận gửi hai chiều qua WebSocket, tải lại lịch sử và không tràn ngang ở ba chiều rộng.

## Nghiệm thu

| Checkout và lệnh | PASS | FAIL | ERROR | SKIPPED |
| --- | ---: | ---: | ---: | ---: |
| Main sau #48 · mvn test | 366 | 0 | 0 | 259 |
| #48 · MariaDB import và Edge | 9 | 0 | 0 | 0 |
| Main sau #48 · regression chọn lọc | 67 | 0 | 0 | 3 |
| #46 · mvn test | 367 | 0 | 0 | 263 |
| #46 · Chat, COD và import trên MariaDB | 23 | 0 | 0 | 1 |
| #46 · auth, gallery, analytics, voucher, wishlist, MoMo mock, đổi trả và hoàn tiền | 68 | 0 | 0 | 3 |
| #46 · RAG và duyệt kiến thức với fixture catalog | 2 | 0 | 0 | 0 |

`mvn -B -DskipTests package` đạt trên cả hai checkout. Các suite có phạm vi chồng lấn. MoMo và AI được kiểm với fixture, provider ngoài thực tế là NOT RUN. QA dùng schema riêng trên MariaDB 11.4. Container MariaDB bổ sung cho regression tách cả schema refund_evidence khỏi các fixture cũ. Workflow Docker team stack thực thi Compose trên volume CI mới, gồm khởi động ứng dụng, Hibernate, Flyway, kiểm schema và seed kiểm thử. Không chạy seed trên demo và không xóa volume.

Lượt đầu đo V30 bằng cách khởi động JAR bị ERROR ở bước đọc flyway_schema_history vì runner dừng quá sớm. Lượt kiểm lại độc lập qua Flyway Java xác nhận V30 → V32 và validate. Các file test đếm riêng SKIPPED. [Log QA và fixture](../qa/BEAUTYSHOP-TAKEOVER-03/) · [Ảnh trình duyệt](../ui/screenshots/BEAUTYSHOP-TAKEOVER-03/).

## PR #49 và dữ liệu cũ

[#49](https://github.com/tuanank5/cosmetics_shop/pull/49) ở Draft, HEAD `f7d7235b9d6dc39d68207aafd084e32927552b67`. Các workflow trên nhánh đạt nhưng chưa kiểm tra việc ghép với main V33. Merge preview báo conflict ở verify-compose.sh, KienThucSanPham_Service.java và order/list.html. Chưa sửa các conflict này trên nhánh từ xa.

Trước mỗi lượt, fixture khởi tạo main V33 và validate lịch sử. Flyway sau đó đọc nguyên SQL V34 từ HEAD của #49. Hai tài khoản được tạo ở cùng một thời điểm, trong hai session UTC và +07:00. Lượt dùng default của schema đạt 2/2. Lượt ghi rõ CURRENT_TIMESTAMP(6) như script seed cũ đạt 1/2. Mốc UTC 20:15 ngày 30/11 chuyển đúng thành 03:15 ngày 01/12. Mốc đã lưu theo giờ Việt Nam 03:15 bị đổi thành 10:15. Cả hai schema vẫn qua Flyway validate. Owner xác nhận không có hồ sơ múi giờ các lần seed/import cũ. Không thể phân loại an toàn toàn bộ DATETIME lịch sử từ giá trị đó. [Fixture và log seed V33 → V34](../qa/BEAUTYSHOP-TAKEOVER-03/time-seed-upgrade.txt)

V34 trên database demo là NOT RUN. Bộ nghiệp vụ đơn, thanh toán, voucher, audit, thông báo và API/frontend trên bản ghép #49 với main cũng là NOT RUN vì chưa đạt điều kiện dữ liệu cũ. Báo cáo riêng của tác giả là kết quả trên nền V27. Để gỡ blocker cần cách phân loại dữ liệu cũ có căn cứ hoặc quyết định đổi phạm vi chuyển đổi. Các mốc thời gian của Tracking V30, Import V32 và Chat V33 cũng cần hợp đồng rõ khi tích hợp.

## Main cuối và bàn giao

Main ban đầu `4ebb33e5e3aacf51938282ef808022ec85c75fd7`. Main cuối `03896a4b38bf06213d6e84caee172284eb829366` là merge commit #46. Local HEAD, main, origin/main và GitHub main đã đối chiếu bằng Git và GitHub API. Manifest cuối gồm 30 migration thành công tới V33, với V29 Gallery, V30 Tracking, V32 Import và V33 Chat. [Lịch sử Flyway](../qa/BEAUTYSHOP-TAKEOVER-03/release-flyway.txt)

Main sau #48 và sau #46 đều đạt cả hai workflow. [Maven sau #48](https://github.com/tuanank5/cosmetics_shop/actions/runs/46971887649) · [Compose sau #48](https://github.com/tuanank5/cosmetics_shop/actions/runs/46971887763) · [Maven sau #46](https://github.com/tuanank5/cosmetics_shop/actions/runs/46973973057) · [Compose sau #46](https://github.com/tuanank5/cosmetics_shop/actions/runs/46973973154)

Trên chính main cuối, `mvn -B test` có 367 PASS, 0 FAIL, 0 ERROR, 263 SKIPPED. Package PASS. JAR khởi động trên schema mới và GET /login trả HTTP 200. Chrome chạy catalog, cart, login, tải Maps theo thao tác, chấp thuận và rút consent ở 1440/768/390 px. [Kết quả trình duyệt](../qa/BEAUTYSHOP-TAKEOVER-03/browser-final.json)

87 mục untracked của baseline vẫn có mặt. Không có staged/unstaged code hoặc thao tác Git dở dang. Báo cáo và bằng chứng mới được commit/push riêng trên nhánh `docs/beautyshop-takeover-03` và có bản local tại các đường dẫn trong báo cáo để checkout main tiếp tục khớp merge commit đã nghiệm thu. [Đối chiếu trạng thái](../qa/BEAUTYSHOP-TAKEOVER-03/final-state.json)
