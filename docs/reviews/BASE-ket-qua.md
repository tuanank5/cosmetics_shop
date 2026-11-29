# BASE · Kiểm chứng revision và CI · 28/11/2026

**DONE · Owner nghiệm thu ngày 28/11/2026.** Đã đối chiếu HEAD, origin/main, ref GitHub và merge commit của PR #6 tại `f390c3adb9ff2180638a425225007e871d41b6f0`. Cả hai commit có cùng tree `ecd6ec4347b2675703e37f1056a5dc655d601bde`; ba file test trong workspace sạch. Ba run đều completed/success. Ma trận local bên dưới áp dụng cho tree đã merge. [PR #6](https://github.com/tuanank5/cosmetics_shop/pull/6) · [Push QA](https://github.com/tuanank5/cosmetics_shop/actions/runs/46106706203) · [PR QA](https://github.com/tuanank5/cosmetics_shop/actions/runs/46106736208) · [Main sau merge](https://github.com/tuanank5/cosmetics_shop/actions/runs/46106902807)

## Lượt tiếp tục từ checkpoint 3ea897b

Ứng viên kiểm lại là `faec99999cd4646ebc64f6f9fbe126aa4cc8bb39` trên nhánh local `qa/base-retest`. Hai commit chỉ sửa ba lớp integration test. Git tree của `src/main`, POM và workflow CI trùng với `3ea897b`. Fixture dùng bản clone sạch. Kết quả dưới đây thuộc ứng viên mới; phần lịch sử phía sau giữ các phép thử thất bại để truy vết.

| Ca đỏ trước đây | Cách kiểm lại |
|---|---|
| CRUD catalog | GET dùng bộ lọc danh mục của sản phẩm vừa tạo, rồi kiểm slug sản phẩm trong HTML. Với danh mục/hãng, GET tìm theo slug fixture và kiểm action theo ID. Assertion vẫn đòi bản ghi được render dù các test khác đã lấp đầy trang đầu. |
| Điều hướng Admin | GET danh sách thương hiệu phải chọn liên kết Thương hiệu và bỏ trạng thái đang chọn của liên kết Danh mục, theo thiết kế đã triển khai. [Hồ sơ điều hướng](NAV-CATALOG-ket-qua.md) |
| G12 | Theo đề nghị của owner chọn phương án kỹ thuật, Codex lấy tiêu chí G12 gốc là số truy vấn không tăng theo số dòng, áp vào màn đã bổ sung bộ lọc và phân trang. Test cô lập theo danh mục, kiểm từng nguồn SELECT JPA, các cột bị loại khỏi projection và giới hạn tổng. Với 1 và 7 sản phẩm, mỗi request có 1 lần kiểm phiên, 1 lần đọc sản phẩm và 2 lần nạp tùy chọn lọc. Với 16 sản phẩm, trang đầu 15 dòng có thêm đúng 1 COUNT. Phạm vi số đo là Hibernate StatementInspector trên request đồng bộ. [Tiêu chí DTO-01](implementation-prompts/12-DTO-01.md) · [Chức năng phân trang](LIST-PAGING-ket-qua.md) |

Ba lớp sửa đạt **7/7** trên fixture riêng. Các số đo catalog lần lượt là **4, 4 và 5 SELECT JPA**. [Kết quả tập trung](../qa/BASE/focused-faec999/focused.txt)

Maven 3.9.11 offline với Temurin 21.0.13 chạy suite mặc định **231 đạt/313, 82 skip**, package đạt. JAR SHA-256 `C50B45A5613ACE6E8FF8D0F30B31BA81DE9359EF6ED749C8858A2928C615F834`. PowerShell đã tách sai đối số Maven ở lần gọi đầu; phép thử dừng trước lifecycle và được chạy lại bằng đối số tường minh. [Test](../qa/BASE/build-faec999/test.txt) · [Package](../qa/BASE/build-faec999/package.txt) · [Lỗi gọi lệnh ban đầu](../qa/BASE/build-faec999/command-failure.txt)

Trên suite dùng chung MariaDB 12.2.2 và MongoDB 6.0.8, **332/337 đạt, 5 skip, 0 fail/error**. Cả ba lớp từng đỏ đều đạt trong lượt này. Bảng kết quả từng suite gồm kiểm sở hữu và phân quyền, COD/voucher, IPN mock, RAG mock và migration auth V5/V6. Danh sách 82 ca skip mặc định khớp cả tên và lý do với lượt gốc. Năm skip của suite tích hợp có lượt riêng: Flyway legacy 8/8 khi mở các tham số, BSON 1/1 và P21 1/1. [Tích hợp](../qa/BASE/data-faec999/integration.txt) · [Skip từ XML](../qa/BASE/build-faec999/default-skips.txt) · [Flyway](../qa/BASE/data-faec999/legacy.txt) · [BSON](../qa/BASE/data-faec999/bson.txt) · [P21](../qa/BASE/data-faec999/p21.txt)

WebKit 26.6 chạy trên JAR có cùng SHA-256 với bước package, profile dev và schema thử riêng. Luồng catalog → giỏ Guest → login → checkout có báo giá đạt. FAQ và D35 đạt 8/8 tổ hợp viewport/JS. [Trình duyệt](../qa/BASE/smoke-faec999/browser.json) · [HTTP](../qa/BASE/smoke-faec999/http-smoke.json)

Các lệnh chính gồm `mvn test`, `mvn -DskipTests package`, `run-data.ps1` (lượt tập trung có `-FocusedOnly`, sau đó toàn suite) và `run-smoke.ps1`. Tham số `-Revision` dùng SHA đủ 40 ký tự, `-EvidenceTag` lưu mỗi lượt vào thư mục riêng. Ở workspace chính, ba file test đã cập nhật tương ứng với commit trong clone `target/base-retest`. Owner duyệt ma trận sau khi CI/review xác nhận revision mới. CI của `3ea897b` thuộc bước trước.

**Trở ngại tại bước xuất bản.** Owner giao chọn phương án, Codex chọn nhánh QA và draft PR chỉ gồm ba file test. Git CLI không kết nối được github.com:443. GitHub connector đọc được remote main ở `3ea897b`; thao tác tạo tree cho ba file bị từ chối với thông báo `MCP tool call requires approval, but approval policy is never`. Hiện chưa có nhánh từ xa, PR hoặc CI cho `faec999`. BASE giữ IN_PROGRESS, BLOCKED_EXTERNAL ở bước CI/review.

Kiểm lại lúc 11:06 ngày 28/11 (UTC+7): GitHub API trả 404 cho ref của nhánh QA, 0 PR theo nhánh và 0 workflow run theo SHA ứng viên. Lệnh push và thao tác tạo tree gặp lại hai lỗi trên. Diff từ SHA gốc đến ứng viên có đúng ba file test, `git diff --check` đạt. [Bằng chứng xuất bản](../qa/BASE/publication-faec999.json)

Từ thư mục gốc của workspace, dùng hai lệnh sau tại phiên có quyền ghi GitHub để bàn giao đúng commit đã kiểm. Sau khi run đạt, owner ghi link PR/run và chốt ma trận BASE trước AUTH.

```powershell
git -C target/base-retest push https://github.com/tuanank5/cosmetics_shop.git qa/base-retest:refs/heads/qa/base-retest
gh pr create --repo tuanank5/cosmetics_shop --base main --head qa/base-retest --draft --title "Cập nhật ba kiểm thử hồi quy catalog Admin" --body "BASE trên faec999: cập nhật fixture phân trang, kiểm mục Thương hiệu đang chọn và ngân sách truy vấn JPA. Local đạt 7/7 ca tập trung, suite tích hợp đạt 332/337 với 5 skip chạy riêng. Xin review ba thay đổi kiểm thử."
```

## Hồ sơ lượt đầu tại 3ea897b

**Gate BASE chưa đạt.** Owner đã chọn SHA `3ea897b4fe9905d4007d0ead38278f38e8bf806b` trong yêu cầu giao BASE ngày 28/11. Codex thực hiện kiểm thử. CI và build mặc định đều xanh. Lượt bật fixture trên MariaDB/MongoDB có ba assertion thất bại. Owner còn phải chốt cách xử lý và ma trận nghiệm thu trước khi mở AUTH. QA-01 và quyết định phát hành tiếp tục theo sổ cũ.

## Revision và cách dựng

| Phép kiểm | Kết quả |
|---|---|
| HEAD, index và remote | `main`, ref local `origin/main` và `refs/heads/main` đọc qua GitHub API cùng SHA. Khi bắt đầu có 0 staged, 0 thay đổi tracked và 253 tệp untracked có sẵn. Shell bị chặn kết nối GitHub qua HTTPS. Connector đọc được cả ref, run sự kiện push và job. [CI](../qa/BASE/ci.json) |
| Manifest NEXT-PLAN | Đối chiếu `git diff --no-renames --name-status b03e0bf..a9870e1` khớp cả 148 mục (59 thêm, 80 sửa, 9 xóa). 59 tệp thêm đều có ở ứng viên. Chín đường dẫn D41 đều vắng mặt. Từ `a9870e1` đến ứng viên có 26 tệp tài liệu thay đổi. Git tree của `src` và blob của `pom.xml` trùng nhau ở hai SHA. [Manifest và đường dẫn](../qa/BASE/manifest.json) |
| Checkout sạch | Clone Git cục bộ mới tại `target/base-3ea897b`, nhánh `qa/base-revision`; trạng thái sạch trước Maven. So 321 tệp trong `src` và POM với workspace chính bằng SHA-256. Có 56 tệp văn bản khác byte do CRLF/LF; so lại sau chuẩn hóa xuống dòng có 0 sai khác. Tệp chưa theo dõi và JAR cũ nằm ngoài đầu vào build. |
| Toolchain | Windows 11, Temurin 21.0.13, Maven 3.9.11 offline. Lần đầu dùng cache `target/maven-repository` thiếu bốn starter (MongoDB, OAuth2 Client, Redis, Mail); Maven dừng trước khi chạy test. Chạy lại bằng cache `target/auth-03-maven` có đủ dependency. [Toolchain](../qa/BASE/toolchain.txt) · [Lần đầu](../qa/BASE/default.txt) |
| GitHub Actions | Push `main`, Ubuntu/Temurin 21, job build 140655948647 đạt cả test và package. Run hoàn tất ngày 28/11 theo giờ Việt Nam. [Maven CI 46043230263](https://github.com/tuanank5/cosmetics_shop/actions/runs/46043230263) |

## Ma trận test trên ứng viên

| Phép kiểm | Tổng | Đạt | Fail | Error | Skip | Bằng chứng |
|---|---:|---:|---:|---:|---:|---|
| `mvn test`, các cờ fixture tắt | 313 | 231 | 0 | 0 | 82 | [Surefire](../qa/BASE/default-retry.txt) · [82 testcase và lý do từ XML](../qa/BASE/default-skips.txt) |
| Suite với MariaDB 12.2.2, MongoDB 6.0.8, auth migration và backup fixture | 337 | 329 | 3 | 0 | 5 | [Theo từng lớp, Flyway và tổng Maven](../qa/BASE/integration.txt) |

`mvn -DskipTests package` đạt. SHA-256 JAR là `D6B2AD17FEB52801C9BD4AA0AC6B2D9CECF97A3042E075F9A03A36887C5B0172`. Smoke dùng chính JAR này, profile dev, Flyway trên DB riêng, JPA validate, SKU và tài khoản tổng hợp. [Package](../qa/BASE/package.txt) · [Smoke HTTP qua giỏ, login, checkout và FAQ](../qa/BASE/http-smoke.json)

**Trình duyệt.** WebKit 26.6 headless đạt luồng catalog → chọn SKU → giỏ Guest → chuyển tới login → quay lại checkout có địa chỉ và báo giá. FAQ trả đúng chính sách 7 ngày và loại dữ liệu bị từ chối khỏi HTML ở 8/8 tổ hợp (390/768/1366/1920 px, JS bật/tắt). Chrome 158 dừng ở CDP Page.enable trong hai lần chạy; Firefox dừng khi tạo trang thử. Lượt WebKit đầu dừng khi harness điều hướng tới giỏ trước khi POST hoàn tất. Lượt đạt chờ phản hồi POST và redirect của ứng dụng. Các lần thử dùng DB/profile riêng, trình duyệt chạy FAQ cục bộ. Ollama và MoMo dùng mock trong các suite tích hợp tương ứng. [Trace WebKit](../qa/BASE/browser.json) · [Kịch bản](../qa/BASE/browser-smoke.cjs)

Lượt chạy fixture đầu bị PowerShell ngắt khâu thu log khi Mockito ghi cảnh báo vào stderr. Giữ phần log đã nhận. Lượt có tổng 337 chạy lại bằng instance mới, lấy exit code của Maven. Số ca tăng khi JUnit mở rộng các test tham số hóa. Lượt 27/27 của SCROLL-RESTORE thuộc fixture chọn lọc ở đợt trước. [Lần bị ngắt](../qa/BASE/integration-interrupted.txt) · [27/27 lịch sử](../qa/SCROLL-RESTORE/integration.txt)

### Đối chiếu 82 skip mặc định với các lượt có fixture

| Cờ trong Surefire XML | Skip mặc định | Lượt thực chạy |
|---|---:|---|
| P01_MARIADB_TEST | 67 | Bật trong suite 337 ca, gồm kiểm quyền, tiền, kho, IPN và ba lỗi bên dưới. |
| P23_MONGO_TEST | 9 | Bật cùng Mongo thật, mongod phụ cho outage và cờ backup. Store đạt 9/9. |
| LOCAL_BOOTSTRAP_MIGRATION_FIXTURE | 3 | Chạy riêng trên schema V1–V6 có checksum chính thức, schema thiếu lịch sử và schema lệch checksum. 8/8 đạt, không repair. [Legacy](../qa/BASE/legacy.txt) |
| AUTH_02_MIGRATION_FIXTURE | 1 | Mở rộng thành 2/2 trong suite tích hợp, kiểm V5/V6 → V7 với dữ liệu cũ. |
| ARCH_01_BSON_PHASE | 1 | Import fixture cũ vào Mongo riêng, chạy new-roundtrip 1/1. [BSON](../qa/BASE/bson.txt) |
| P21_DEMO_REPORT | 1 | JAR khởi tạo một schema demo riêng, seed catalog và đơn mẫu bằng seed-demo.ps1 -WithOrders. Báo cáo top 5 đạt 1/1. [P21](../qa/BASE/p21.txt) |

Năm skip ở suite tích hợp là ba mục migration local, một BSON và một P21, cả ba nhóm đều có lượt riêng ở bảng trên.

## Ba assertion cần xử lý

| Test và thao tác tái hiện | Quan sát | Retest và quyết định |
|---|---|---|
| `DanhMucSanPhamThuongHieu_MariaDb_Test.catalogCrudUsesV1ConstraintsAndPreservesProducts` tạo sản phẩm rồi tìm slug trong HTML trang đầu `/admin/catalog/products`. | Bản ghi tồn tại, HTTP 200, HTML của suite dùng chung thiếu slug. | Schema mới chạy riêng lớp đạt 3/3. Cần fixture xác định hoặc kiểm đúng bộ lọc/trang. Kiểm lại dưới tải dữ liệu của cả suite. [Retest](../qa/BASE/retest-DanhMucSanPhamThuongHieu_MariaDb_Test.txt) |
| `DocView_MariaDb_Test.doCotSoTruyVanVaHtmlCuaNhungDuongDoc` đo SELECT của danh sách sản phẩm Admin. | G12 cho phép tối đa 2, ghi nhận 5. Truy vấn bao gồm xác thực, đọc trang và dữ liệu bộ lọc. Assertion dừng trước các phép đo tiếp theo. | Schema riêng vẫn FAIL (4 SELECT, giới hạn 2; 1/2 ca của lớp đạt). Bốn truy vấn đọc tài khoản, sản phẩm, danh mục và thương hiệu. Review truy vấn và contract phân trang/bộ lọc trước khi quyết định sửa hoặc đặt lại ngân sách. [Retest](../qa/BASE/retest-DocView_MariaDb_Test.txt) |
| `ThongKe_MariaDb_Test.doanhThuTheoNgayVietNamLoaiDonHuyVaCustomerBiChan` mở `/admin/catalog/brands` và kiểm mục đang chọn. | Assertion đòi `aria-current="page"` trên liên kết Danh mục. Fragment hiện có mục Thương hiệu riêng và chọn theo đường dẫn. | Schema riêng vẫn FAIL, 1/2 ca của lớp đạt. HTML thực tế đánh dấu liên kết /admin/catalog/brands đang chọn. Kiểm lại kỳ vọng điều hướng cho trang Thương hiệu. [Retest](../qa/BASE/retest-ThongKe_MariaDb_Test.txt) |

## Đối chiếu G1–G13

Cột lịch sử theo sổ 13 WP. G1–G6 đã tích hợp tại `38fb1ca`; G7–G13 được nghiệm thu ở `38fb1ca + diff` theo từng báo cáo. Cột ứng viên do Codex đối chiếu ở `3ea897b`; owner giữ quyền duyệt phát hành. [Sổ 13 WP](BEAUTYSHOP_IMPLEMENTATION_PROGRESS.md) · [Kết quả từng suite ở ứng viên](../qa/BASE/integration.txt)

| Gate | Lịch sử | Phạm vi đối chiếu ở 3ea897b |
|---|---|---|
| G1 SEC-01 | Đạt | `HttpLoi`, Admin security, upload, CSRF và hợp đồng IPN. HTTP kiểm 404 khác chủ, 403 role/CSRF. |
| G2 DATA-01 | Đạt | Mongo store, unique index, outage/phục hồi và KPI có suite tích hợp. Ca thống kê dừng ở assertion điều hướng nêu trên. |
| G3 ARCH-01 | Đạt | Schema trống V1–V7, migration có dữ liệu legacy và BSON theo fixture riêng. Restore SQL/BSON/ảnh toàn bộ kế thừa QA-01. |
| G4 NAV-01 | Đạt | Kiểm đường về checkout sau login. Assertion mục Admin đang chọn thất bại; Back/Forward và đa tab dùng hồ sơ cũ. |
| G5 UI-01C | Đạt | Suite MVC trên ứng viên; ma trận trình duyệt UI-01C và dashboard 24 tổ hợp dùng bằng chứng lịch sử. |
| G6 UI-01P | Đạt | Suite pager/list trên ứng viên; các kiểm tra UX phân trang đầy đủ dùng bằng chứng lịch sử. |
| G7 CART-01 | Đạt | `XacThuc_MariaDb_Test` 12/12, gồm gộp lại/rollback, và smoke giỏ Guest → checkout. |
| G8 CAT-01 | Đạt | Quy tắc catalog/đơn 26/26. Ca CRUD danh sách phụ thuộc fixture, lỗi trong suite chung. |
| G9 WISH-01 | Đạt | Suite sau mua và quyền theo chủ trên fixture Mongo; đa tab và no-JS wishlist dùng bằng chứng lịch sử. |
| G10 ORDER-01 | Đạt | Danh sách đơn Admin 3/3, COD 4/4, MoMo 3/3 trên adapter thử, gồm IPN ký và replay. |
| G11 REVIEW-01 | Đạt | Store Mongo 9/9 và suite duyệt. Regression focus khi thay đổi revision dùng bằng chứng lịch sử. |
| G12 DTO-01 | Đạt | Vượt ngân sách SELECT cho catalog Admin. Gate ứng viên FAIL. |
| G13 QA-01 | Local đạt sau sửa D35; sổ cũ BLOCKED | RAG mock 3/3, FAQ và MVC kiểm D35. G13 toàn gói còn mở vì hồi quy tích hợp. Lịch sử 312/314, 2 skip và Chrome 8/8 nằm trong báo cáo riêng. [QA-01](QA-01-ket-qua.md) |

## Checkpoint bàn giao

Các lệnh chính dùng `git clone`, `git diff --no-renames`, `git ls-tree`, `mvn -version`, `mvn -o -B -ntp test` và `mvn -o -B -ntp -DskipTests package` với `-Dmaven.repo.local` trỏ tới cache đủ dependency. Runner dữ liệu tự tạo MariaDB và MongoDB trên loopback. Runner smoke dùng fixture CART-01, một profile riêng và giá trị đăng nhập sinh trong tiến trình. Truyền checkout và thư mục cache vào run-data.ps1; đặt JAVA_HOME tới JDK 21 cho cả hai runner. Với run-smoke.ps1, BASE_PLAYWRIGHT trỏ tới bản playwright-core có WebKit đã cài. [Runner dữ liệu](../qa/BASE/run-data.ps1) · [Runner smoke](../qa/BASE/run-smoke.ps1)

Owner/QA và người phụ trách Catalog, DTO, thống kê cần xử lý ba finding, sau đó giao SHA sửa để chạy lại suite tích hợp, các ca đỏ, build và CI. Dùng sổ BASE để chốt phần kế thừa, ma trận và quyết định QA-01/release. Chưa có PR cho biên bản này. OAuth/SMTP thật, MoMo Sandbox, AI-LIVE và UAT thủ công giữ trạng thái ở WP tương ứng.
