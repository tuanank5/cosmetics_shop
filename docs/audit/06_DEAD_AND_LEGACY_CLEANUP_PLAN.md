# Kế hoạch dọn dead code và legacy code BeautyShop

Mốc đối chiếu `16cb28d`. Đợt này chỉ đề xuất dọn thành phần đã mất tác dụng hoặc đã có đường thay thế. Kế hoạch ưu tiên hai import, mã Java cũ sau khi kiểm hợp đồng, và tài nguyên đóng gói sau khi kiểm consumer. Không có đề xuất xóa hay hợp nhất bảng. Các kết luận từ mã nguồn và Git cần được đọc cùng điều kiện nghiệm thu tương ứng. [Tổng quan kiểm toán](00_EXECUTIVE_SUMMARY.md) · [Kiểm toán DB](01_DATABASE_AUDIT.md) · [Mã chết](02_DEAD_CODE_AUDIT.md) · [Dư thừa](03_REDUNDANCY_AUDIT.md) · [Đánh giá độ phức tạp](04_OVERENGINEERING_AUDIT.md) · [Kế hoạch trước](05_SIMPLIFICATION_PLAN.md) · [CSV gốc](database_column_inventory.csv)

## Kết quả và phạm vi phê duyệt

- **SAFE_REMOVE** gồm hai import. Chúng chỉ có hiệu lực ở bước biên dịch và cả hai tên không được dùng trong compilation unit.
- **LEGACY_REMOVE** gồm một method đổi trả đã mất toàn bộ caller trong repo. Đây là phân loại theo lịch sử. Trước khi bỏ cần xác nhận phạm vi sử dụng API Java public.
- **REFACTOR_THEN_REMOVE** gồm hai overload không phân trang còn được một fixture gọi, và ba cột vector có thể suy ra sau khi kiểm và chuyển writer tương thích.
- **REDUNDANT_REMOVE** gồm hai file giữ chỗ, với điều kiện kiểm hợp đồng tài nguyên tĩnh.
- **VERIFY_REQUIRED** áp dụng cho các ứng viên còn thiếu bằng chứng như hai cột OAuth V6, mốc giỏ, JS ScrollTrigger và metadata vận hành.
- **KEEP** áp dụng cho dữ liệu và đường tương thích đang thực hiện yêu cầu hiện hành, gồm hồ sơ đổi trả cũ, review SQL lịch sử, các khóa giao dịch và Redis.

Ký hiệu đường dẫn trong bảng: `J/` = `src/main/java/com/beautyshop/`, `T/` = `src/test/java/com/beautyshop/`, `R/` = `src/main/resources/`. V1–V21 và V23 thuộc `R/db/migration/`. V22 thuộc `R/db/vector/`. Số dòng trỏ vào mốc repo được kiểm.

## Database · kết luận riêng cho 14 cột

| ID và cột | Kết luận | Mục đích, dữ liệu hiện tại và bằng chứng | Xử lý, rủi ro và điều kiện nghiệm thu |
|---|---|---|---|
| D01 `nguoi_dung.nha_cung_cap_oauth` | VERIFY_REQUIRED | V6:2 lưu provider của liên kết đơn, có CHECK và UNIQUE ghép tại V6:4–8. V7:5–19 đưa Customer có provider sang `danh_tinh_oauth.nha_cung_cap`. Mã xác thực hiện hành dùng J/model/DanhTinhOAuth.java:14–24 và J/service/DanhTinhOAuth_Service.java:74. V6 còn được fixture nâng cấp ghi tại T/integration/XacThucMigration_MariaDb_Test.java:28. | Xét cùng D02. Đếm dữ liệu riêng theo vai trò/provider và đối chiếu bộ ba của V7. Giải thích các cặp bị gỡ hoặc thay thế hợp lệ, kiểm reader của schema cũ, rồi mới xét migration mới và bỏ ràng buộc V6. Chạy ca nâng cấp V6→V7→mới, fresh install và OAuth/thu hồi phiên. |
| D02 `nguoi_dung.ma_danh_tinh_oauth` | VERIFY_REQUIRED | V6:3 lưu subject theo provider, có collation nhị phân và CHECK ghép, từng dùng trong mô hình một danh tính. V7:17–19 sao chép sang `ma_dinh_danh_nha_cung_cap`. Không có ánh xạ runtime về subject V6 trong model mới. Hai đời xuất hiện qua `d769eaf` và `6368b67`. | Cùng D01. Kiểm subject trùng hoặc thuộc chủ khác, giữ nguyên unlink và chỉ xuất số đếm trong bằng chứng. Cặp lịch sử không khớp không được dùng để tái liên kết. Cần chứng minh khôi phục đúng dữ liệu gốc và chạy XacThucMigration_MariaDb_Test, OAuth2Callback_MariaDb_Test. |
| D03 `gio_hang.ngay_cap_nhat` | VERIFY_REQUIRED | V1:87 mô tả mốc sửa giỏ. J/repository/GioHang_Repository.java:104,127 cập nhật khi ghi số lượng và xóa mục. Các đường thêm, sửa, gộp Guest, mua lại và checkout khóa header riêng tại dòng 80–85, rồi đọc/ghi các dòng giỏ. Không tìm thấy điều kiện ORM, SQL hay UI dựa vào mốc. | Xác minh external report, CDC, trigger và các tác vụ tìm giỏ bỏ quên. Nếu sạch, thử bỏ hai UPDATE trên fixture và đo số lệnh, kiểm trạng thái sau retry, rollback và cạnh tranh. Chỉ lập migration drop cùng rollout phù hợp. Để cột tồn tại với giá trị ngừng cập nhật cần quyết định riêng vì đổi nghĩa mốc. |
| D04 `tam_giu_phieu_giam_gia.ngay_tao` | KEEP | V1:168 đặt default thời điểm tạo chứng từ. V9:48–52 chủ động ghi ngày đơn khi backfill COD trước hai slot. J/repository/PhieuGiamGia_Repository.java:323–348 kiểm quota và ghi lượt mới, không dùng mốc cho hạn mức. Lịch sử được tạo có chủ đích qua hai đời dữ liệu. | Giữ mốc của chứng từ và lịch sử V9. Ngày tạo đơn không biểu diễn mọi lần ghi chứng từ. Kiểm nâng cấp V8→V9 và voucher hai slot để bảo toàn dữ liệu. |
| D05 `tam_giu_ton_kho.ngay_tao` | VERIFY_REQUIRED | V1:182 tự ghi thời điểm mở giữ tồn, không là phần của index lịch xử lý ở V1:185. J/repository/TonKho_Repository.java:22–38 đọc số lượng/trạng thái và ghi hạn. J/repository/ThanhToanMomo_Repository.java:14,69–75 dùng trạng thái/hết hạn hoặc SKU. | Giữ trong kế hoạch mặc định. Kiểm đối soát bên ngoài và dữ liệu giữ cũ trước khi xem xét. Không suy lại mốc tạo từ hạn vì giữ có thể được kéo dài. Nếu có đề xuất riêng, thử Momo_MariaDb_Test và MomoReconciliationJobTest trên giữ mới/cũ, gia hạn và retry. |
| D06 `ghi_nhan_gop_gio_hang.ngay_tao` | VERIFY_REQUIRED | V3:4 tự ghi thời điểm tiếp nhận khóa chống lặp. J/repository/GioHang_Repository.java:70–77 chặn trùng bằng PK, không bằng tuổi bản ghi. J/service/GioHang_Service.java:90 và :117 dùng bảng cho cả gộp Guest và mua lại. | Kiểm chính sách lưu dấu retry, điều tra đơn và job/script quản trị ngoài repo. Nếu cần mốc để phân tích thì giữ. Nếu đã xác minh dư thừa, scope chỉ xét cột, test retry cả hai luồng và login merge. |
| D07 `yeu_cau_dat_lai_mat_khau.nguon_yeu_cau` | VERIFY_REQUIRED | V7:28 lưu nguồn SELF/ADMIN. J/model/YeuCauDatLaiMatKhau.java:23–24,37 ánh xạ field JPA, dù không có getter. J/service/MatKhau_Service.java:134–141 ghi cùng sự kiện theo correlation. Token được kiểm hạn, dùng một lần và phiên tại model:46. Audit có thể phân biệt nguồn nhưng chưa chứng minh retention và dữ liệu lịch sử tương đương. | Giữ cột và tham số constructor cho tới khi xác nhận yêu cầu điều tra và retention theo correlation. Nếu được duyệt sau đó, đồng bộ model/service/fixture và migration vì cột NOT NULL. Chạy reset tự phục vụ/Admin, hết hạn, lặp, thu hồi phiên và kiểm tính đầy đủ nhật ký. |
| D08 `so_hoan_tien.ngay_cap_nhat` | KEEP | V12:17 và J/repository/HoanTien_Repository.java:120–131 lưu mốc cập nhật chứng từ lần tạo và khi ghi nhận thành công, đi cùng người cập nhật. Danh sách dùng ngày tạo ở dòng 84–86, báo cáo dòng tiền dùng ngày thực chi (V13, J/repository/ThongKe_Repository.java:126). | Giữ chuyển biến chứng từ phục vụ đối soát. Ngày thực chi và ngày nhập chứng từ có thể khác nhau. Ca kiểm ghi chứng từ thực chi lùi ngày và xác nhận cả mốc chi, audit, người nhập và số tiền. |
| D09 `chi_muc_tu_van.loai_nguon` | REFACTOR_THEN_REMOVE | V22:4. `2081bab` thêm native index. J/service/ChiMucVector_Repository.java:65–75 lấy prefix trước dấu hai chấm đầu của mã nguồn. Search chỉ trả `ma_doan` ở dòng 81. Repo không dùng cột này làm bộ lọc. | Cùng D10/D13. Kiểm reader ngoài, đối chiếu prefix với ID và giá trị lưu, test FAQ/catalog và reindex. Loại tham số/upsert tương ứng cùng migration location vector. Từ chối nếu tồn tại nguồn dùng prefix khác hoặc báo cáo còn đọc cột. |
| D10 `chi_muc_tu_van.ma_nguon` | REFACTOR_THEN_REMOVE | V22:5. Cùng `2081bab` và writer ở ChiMucVector_Repository.java:66–74. J/service/TuVan_Service.java:169–178 tự tách phần trước dấu hai chấm cuối từ ID rồi tìm lại nguồn hiện hành. | Cùng D09/D13. Đối chiếu ID chứa nhiều dấu hai chấm. Giữ nhận dạng nguồn và quyền truy hồi. So tập nguồn và top-6 SQL, câu trả lời và liên kết sản phẩm. |
| D11 `chi_muc_tu_van.sku` | VERIFY_REQUIRED | V22:6. Writer lưu và cập nhật cột tại ChiMucVector_Repository.java:69–75. Prepare dùng **metadata SKU của Document** để tính hash ở dòng 53, còn SELECT tìm chỉ lấy ID. Giao diện nhận SKU từ catalog hiện hành qua TuVan_Service, không qua cột này. | Xác minh công cụ kiểm lại index trước khi đổi. Nếu được duyệt thì chỉ xét persistence cột, giữ metadata/hash và hành vi refresh khi SKU thay đổi. Kiểm SKU đổi, SKU ngừng bán và liên kết nguồn. |
| D12 `chi_muc_tu_van.slug` | VERIFY_REQUIRED | V22:7. Writer insert metadata slug ở dòng 74 và nhánh duplicate không cập nhật slug. TuVan_Service.java:140–147 dùng slug để tra card khi tạo Document. SQL search không chọn cột slug. Vòng đời dữ liệu SQL và metadata ứng dụng khác nhau. | Kiểm tính truy vết của index và quy trình chẩn đoán slug cũ. Chưa gộp vào D09/D10/D13. Nếu bỏ sau phê duyệt, test đổi slug, catalog tắt, reindex và fallback. Giữ metadata cần cho catalog. |
| D13 `chi_muc_tu_van.thu_tu` | REFACTOR_THEN_REMOVE | V22:8. Writer parse suffix số ở dòng 74. TuVan_Service.java:140 và :176 tự tạo/parse suffix từ ID để chọn đoạn. ORDER BY tính cosine, không đọc `thu_tu`. | Cùng D09/D10. Xác nhận số thứ tự suy ra đúng cho mọi kiểu nguồn và bản ghi cũ. Kiểm tài liệu nhiều đoạn, xóa đoạn stale và thứ tự top-k. |
| D14 `chi_muc_tu_van.cap_nhat` | VERIFY_REQUIRED | V22:10. ChiMucVector_Repository.java:69–72 ghi UTC lúc insert/update vector sau khi hash thay đổi. `updated_at` ở TuVan_Service.java:148–150 là mốc của tài liệu nguồn. Chưa thấy tác vụ trong repo phân trang hay kiểm độ tươi bằng cap_nhat. | Hỏi dữ liệu quan sát reindex, kiểm SLA hoặc đối soát qua SQL. Giữ cho tới khi xác minh. Nếu không còn consumer và được duyệt, kiểm hai reindex liên tiếp, skip embedding khi hash trùng và khả năng chẩn đoán chỉ mục sau sự cố. |

**Ngoài 14 cột.** UNIQUE `uq_nguoi_dung_danh_tinh_oauth` và CHECK `ck_nguoi_dung_danh_tinh_oauth` thuộc cùng quyết định với D01/D02. V9:42 đã gỡ unique một voucher mỗi đơn và thay bằng unique theo slot và voucher ở V9:40–41. `idx_san_pham_url_anh_dai_dien` ở V19:3 hỗ trợ truy vấn Spring Data `existsByUrlAnhDaiDien` tại J/repository/SanPham_Repository.java:14, được J/service/AnhBienTheSanPham_Service.java:120 gọi khi kiểm ảnh còn được tham chiếu. V15/V16 cấp mã bằng trigger/sequence, V20 còn dùng sequence sản phẩm để backfill. Giữ index ảnh, hai journal Flyway, trigger và sequence đang phục vụ mã. Giữ bảng `danh_gia` lịch sử và fixture cố ý chứng minh không đọc review từ SQL, theo D32 và T/integration/GoiYSanPham_MariaDb_Test.java:44,64–66. Không có ứng viên index, trigger hoặc sequence độc lập đủ bằng chứng loại bỏ. [Quyết định D32, CORE-01 và 04-AI](../DECISIONS.md)

## Backend · danh sách thao tác có thể duyệt

| ID · loại · kết luận | Khai báo, mục đích và sử dụng hiện tại | Xử lý, file ảnh hưởng, rủi ro và test |
|---|---|---|
| B01 · import · SAFE_REMOVE | J/controller/Checkout_Controller.java:4 import `DiaChiHienThi`. Tên không được dùng trong class. DTO vẫn được repository/service địa chỉ dùng. Không có binding nào phụ thuộc Java import này. | Bỏ một dòng import. Giữ DTO và projection. Kiểm biên dịch và CheckoutPagesTest, CheckoutIntegrityTest. Rủi ro giới hạn ở biên dịch nếu có thay đổi đồng thời. |
| B02 · import · SAFE_REMOVE | J/service/BangChungDoiTra_Service.java:4 import `InputStream`. Khai báo biến tại dòng 49 dùng `var`, còn dòng 69 dùng stream băm. Import không tham gia upload. | Bỏ một dòng import. Kiểm biên dịch, upload/lấy chứng cứ qua chủ hồ sơ và quyền Admin, cùng lỗi MIME/dung lượng. |
| B03 · method · LEGACY_REMOVE | J/order/ReturnStatus.java:13. `837e550` đưa vào cho P08. `0de31f7` bỏ `SauMua_Service.chuyenDoiTra`, caller từng đọc danh sách này. Hiện controller ở J/controller/admin/AdminSauMua_Controller.java:139–147 dùng `KiemDinhDoiTra_Service`. Không có annotation, getter, method reference, biểu thức template hay tên reflection gọi method. | Sau xác nhận phạm vi API Java, bỏ method và import List ở ReturnStatus.java. Giữ enum, label, controller và J/repository/DoiTra_Repository.java:163 mà service còn gọi ở dòng 383. Chạy KiemDinhDoiTraTest và KiemDinhDoiTra_MariaDb_Test, bao gồm hồ sơ từng phiên bản và cạnh tranh chuyển trạng thái. |
| B04 · hai overload và fixture · REFACTOR_THEN_REMOVE | J/service/SauMua_Service.java:128 gọi J/repository/DoiTra_Repository.java:53. Hai controller chuyển sang overload phân trang trong `a9870e1` tại J/controller/SauMua_Controller.java:110 và AdminSauMua_Controller.java:115. T/integration/DoiTraFixture.java:132 vẫn kiểm số hồ sơ qua overload cũ. | Chuyển fixture sang đường phân trang, kiểm tổng số và chủ hồ sơ, rồi bỏ hai overload một tham số. Giữ overload lọc theo mã đơn tại repository:57 và service:134–135 vì dùng cho chi tiết đơn. Kiểm danh sách Customer/Admin, kiểm chủ sở hữu, thứ tự, tổng bản ghi và điều hướng qua trang. Rủi ro suy yếu assertion hoặc vô tình bỏ lịch sử theo đơn. |
| B05 · đường legacy đổi trả · KEEP | V21:2 cho phép loại yêu cầu NULL trên dữ liệu cũ. J/service/KiemDinhDoiTra_Service.java:259,338–365 có đường kiểm định và phân loại hồ sơ cũ. J/controller/admin/AdminSauMua_Controller.java:139–200 vẫn có mapping xử lý. Quyết định RETURN ngày 02/12 giữ hành vi của hồ sơ V11. | Giữ luồng xử lý và các trạng thái cũ có người dùng. Không có endpoint đổi trả nào được duyệt để bỏ cùng B03/B04. Chạy fixture từ trước V21. |

Chưa có bằng chứng để bỏ nguyên class, enum, record, DTO, endpoint, biến hoặc constant. Đối chiếu wiring MVC và bean, callback scheduler, JPA field access, query method Spring Data, method reference, accessor Thymeleaf và JSON khi xét nguồn gọi. Báo cáo lịch sử `docs/reviews/BEAUTYSHOP_FUNCTIONAL_REVIEW.md:254` mô tả B03 đúng ở phiên bản cũ. Giữ giá trị lịch sử và cập nhật/chú thích các tài liệu đang dùng như hướng dẫn hiện hành nếu phát hành cleanup.

## Frontend · file đóng gói và mã còn hoạt động

| ID · loại · kết luận | Khai báo, lịch sử và đường sử dụng | Xử lý, rủi ro và test |
|---|---|---|
| F01 · JS vendor · VERIFY_REQUIRED | R/static/js/vendor/ScrollTrigger-3.15.1.min.js. Commit `5b93acf` thêm script vào Home và dùng `window.ScrollTrigger` trong home-story.js. `74301b7` gỡ cả loader lẫn code đăng ký plugin. R/templates/home/index.html:193–197 vẫn tải GSAP core, home-motion, home-story, Swiper và carousel. T/controller/BootstrapPagesTest.java:89–99 kiểm poster, media tùy chọn và ngữ cảnh không tải plugin. | Kiểm access log và consumer đường dẫn public, rồi thử bỏ JS vendor. Giữ notice và provenance làm bằng chứng lịch sử trừ khi có quyết định riêng về license. Kiểm Home/Catalog, console và network, carousel, video khi được cấu hình, reduced motion, JS tắt và pilot GSAP. Rủi ro URL công khai trả khác trước. Tối đa giảm 44.694 byte JS trước nén, không giảm network của trang đã bỏ loader. |
| F02 · file rỗng · REDUNDANT_REMOVE | R/static/img/.gitkeep và R/static/js/.gitkeep từng giữ thư mục để Git theo dõi. Hai thư mục có favicon.svg và app.js đang được track. | Bỏ đúng hai file nếu kiểm đường dẫn tĩnh, build/package và xác nhận favicon/app.js vẫn phục vụ. Không áp sang `uploads/.gitkeep` hay thư mục fixture. Lợi ích là bỏ hai entries giữ chỗ. |
| F03 · video, JS/CSS và ảnh Home · KEEP | R/templates/home/index.html:21–37,44–66,92–114 render video có điều kiện. R/static/js/home-story.js:54–56 gắn listener khi có video, nút và URL. R/static/css/storefront.css:568–584 dùng selector poster/video thực; test HTML media tại BootstrapPagesTest.java:96. | Giữ media, listener, selector và poster. Chưa có bằng chứng để gỡ fragment, template, API call hoặc hình chỉ vì cấu hình mặc định không render video. |

## Cấu hình, dependency, script và tài liệu

| ID · loại · kết luận | Bằng chứng và phạm vi |
|---|---|
| C01 · Redis · KEEP | `pom.xml:74–79`, R/application.properties:25–30 và hai service OTP/reset dùng `StringRedisTemplate`. J/service/EmailVerification_Service.java:37–55,71–77 và J/service/MatKhau_Service.java:54–71,86–87,246. Redis đang phục vụ giới hạn và xác minh, kể cả luồng auth mới. |
| C02 · AI provider và vector · KEEP | R/application.properties:6–10,63–66, J/ai/OllamaRag_Config.java:22, J/ai/OpenAiRag_Config.java:27 và J/service/ChiMucVector_Repository.java:24–34. Flag mặc định tắt và bean có điều kiện hỗ trợ triển khai thật. `docs/DECISIONS.md:215` giữ Ollama cho fixture cũ. Không có đề xuất bỏ SDK, vector-store hoặc flag trong nhóm D09/D10/D13. |
| C03 · p00, seed, backup scripts · KEEP | README.md:19–22 và `scripts/p00.ps1:49` vẫn gọi đường host/demo. Docker team là cách chạy bổ sung và trỏ vào các seed helper trong `scripts/internal/`. `docs/deployment/09-real-backup.md:23` dùng verify_restore.py. CLI được gọi từ tài liệu hoặc scheduler, không cần có caller Java. |
| C04 · fixture và tài liệu · REFACTOR_THEN_REMOVE cho đường gọi B04 | DoiTraFixture.java:132 là caller thực. Duy trì assertion nghiệp vụ qua API mới a9870e1. Giữ fixture review SQL và test migration OAuth V6→V7. Các báo cáo QA, SRS và quyết định có mốc thời gian là hồ sơ lịch sử. Sau phát hành, cập nhật hướng dẫn đang dùng nếu hợp đồng/schema đổi. |
| C05 · dependency/cấu hình khác · VERIFY_REQUIRED | Chưa có tập bằng chứng cho việc bỏ thêm dependency hay property. Khi đánh giá ứng viên cụ thể, kiểm Maven scopes, starter auto-configuration, binding profile, actuator/callback, Compose, biến môi trường mẫu và fixture có điều kiện. Thực hiện kiểm dependency và khởi động các profile trước khi đề xuất đổi POM hoặc config. |

## Thứ tự triển khai sau phê duyệt

1. **Dọn không có phụ thuộc.** Thực hiện B01/B02. Xét F02 riêng sau kiểm URL và entries của JAR. Diff giới hạn đúng import và file giữ chỗ. Chạy `mvn test` và `mvn -DskipTests package`.
2. **Dọn Java legacy.** Kiểm code consumer bên ngoài của hai API public. Áp B03 và B04 theo commit độc lập. Kiểm review, đổi trả Customer/Admin, trang chi tiết đơn, loại hồ sơ NULL trước V21, chứng cứ và xử lý đồng thời. Không bỏ mapping HTTP hoặc DTO đang dùng.
3. **Dọn frontend và cấu hình.** F01 chỉ qua khi kiểm URL tĩnh, license và browser. Không có dependency hay config đã đủ bằng chứng để chốt dọn. File dự kiến của bước này là bundle ScrollTrigger, nếu đủ điều kiện. Giữ JS/CSS hiện hành đã đối chiếu.
4. **Xét cột có bằng chứng.** Mặc định không đổi schema. Nếu xác nhận D01/D02 hoặc D09/D10/D13, thiết kế từng migration riêng trong Flyway location tương ứng. D03 xem xét độc lập theo dữ liệu quan sát. D04–D08, D11, D12, D14 ở trạng thái giữ trong kế hoạch mặc định. Không sửa lại bất kỳ migration đã áp dụng nào.
5. **Kiểm hồi quy và cập nhật tài liệu.** Chạy cả fresh install, upgrade, role, COD/MoMo mock, hậu mãi, Redis auth và AI native bật/tắt theo phạm vi nhóm được duyệt. Cập nhật ERD, mapping cột và runbook tương ứng nếu schema thực sự thay đổi. Cập nhật README hoặc hướng dẫn đương nhiệm nếu đường vận hành đổi. Ghi verdict từng nhóm, kèm test thực chạy, test bị skip và rollback khả dụng.

### Chi tiết migration có điều kiện

| Nhóm | File dự kiến | Thứ tự release và phục hồi |
|---|---|---|
| D01/D02 | Migration mới trong `R/db/migration/`, test nâng cấp và tài liệu auth/restore | Kiểm schema vật lý, các bản app cùng chạy và reader ngoài. Đối chiếu cặp theo vai trò và lịch sử unlink trước. Sao lưu cặp và ràng buộc ghép. Chạy migration mới trên fixture cũ rồi cài trắng. Khi duyệt, gỡ CHECK/UNIQUE ghép theo DDL đã kiểm trên MariaDB và bỏ hai cột. Rollback phục hồi bản sao có kiểm checksum. |
| D09/D10/D13 | J/service/ChiMucVector_Repository.java, migration mới trong `R/db/vector/`, VectorMariaDbTest, tài liệu AI | Ba cột NOT NULL hiện được writer cung cấp. Cần rollout có cửa sổ chuyển phối hợp hoặc migration mở rộng để chấp nhận writer mới trước khi drop. Giữ journal vector riêng và chọn phiên bản mới theo trạng thái Flyway lúc triển khai. So ánh xạ `ma_doan`, rebuild có kiểm tra, xác nhận cùng tập top-k. Cài chỉ mục tùy chọn trên bản MariaDB hỗ trợ và xác nhận fallback khi tắt. |
| D03 | J/repository/GioHang_Repository.java, test giỏ/checkout, migration mới nếu được duyệt | Đo trên fixture cùng thời điểm khóa header và số lượng SQL hai đường ghi. Xác nhận không còn consumer timestamp và các phiên bản app tương thích. Nếu drop, rollback cần bản sao các mốc đã lưu. Dừng nếu số liệu vận hành còn cần mốc. |

Kiểm ràng buộc bằng `information_schema` và `SHOW CREATE TABLE`, xác nhận Flyway validate và Hibernate validate. Bản sao và fixture phải bảo toàn lịch sử. Sau phê duyệt mới chạy backup/restore thử nghiệm, không suy ra từ việc có script trong repo.

### Ma trận nghiệm thu

| Phạm vi | Tiêu chí | Test hoặc điểm chạy |
|---|---|---|
| Java và đóng gói | Biên dịch, test thành công, không xuất hiện lỗi Spring wiring; kiểm JAR còn asset đang dùng | Maven, CheckoutPagesTest, CheckoutIntegrityTest, kiểm upload chứng cứ |
| Auth và dữ liệu cũ | OAuth hai provider, liên kết/gỡ, khóa và thu hồi phiên, reset SELF/ADMIN, nâng cấp giữ đúng chủ | XacThucMigration_MariaDb_Test, OAuth2Callback_MariaDb_Test, XacThucDaPhuongThuc_MariaDb_Test |
| Đổi trả | Customer/Admin thấy cùng phạm vi, phủ quy trình cũ/mới, không chuyển sai hoặc nhập kho hai lần | DoiTraFixture, KiemDinhDoiTraTest, KiemDinhDoiTra_MariaDb_Test |
| Giỏ, COD và MoMo | Gộp/mua lại một lần, checkout tranh tồn, rollback, quota hai slot, IPN lặp, hết hạn và đối soát | GioHangRepositoryTest, GioHangPagesTest, DonHangCOD_MariaDb_Test, PhieuGiamGia_MariaDb_Test, Momo_MariaDb_Test |
| AI và frontend | Tập nguồn, thứ tự, reindex bỏ stale, fallback và Home media với keyboard/mobile/reduced motion | VectorMariaDbTest, BootstrapPagesTest, GiaoDienPagesTest, trình duyệt và sổ network |
| Khôi phục | Nâng cấp và restore dữ liệu cũ có provenance, giữ history review và chứng từ | BanSaoFixture_MariaDb_Test, HoanTienMigration_MariaDb_Test, scripts/backup/verify_restore.py |

## Thống kê dự kiến

| Chỉ số | Mốc hiện tại | Sau B01/B02/F02 nếu duyệt | Nếu duyệt thêm B03 và B04 |
|---|---:|---:|---:|
| Import mục tiêu | 2 | 0 | 0, cộng import List phụ thuộc B03 được dọn |
| Phương thức Java main | 1.398 | 1.398 | 1.395 |
| Class/kiểu Java main | 416 | 416 | 416 |
| File giữ chỗ mục tiêu | 2 | 0 | 0 |
| Bảng/cột lõi | 57/361 | 57/361 | 57/361 |
| Bảng/cột có native vector | 58/374 | 58/374 | 58/374 |

F01 là tối đa một bundle JS. Dữ liệu có điều kiện ở giai đoạn 4 có thể giảm tối đa **2 cột lõi** từ OAuth và **3 cột vector**, vẫn giữ toàn bộ bảng. D03 có thể thêm **1 cột lõi** nếu có quyết định riêng. Các số này không phải chỉ tiêu cần đạt.

## Những điểm chưa đủ bằng chứng

- Consumer ngoài repo của API Java public, đường dẫn static và dữ liệu SQL cần kiểm qua danh sách deployment, dự án phụ thuộc, log và job vận hành. Dockerfile:27,31 chứng minh JAR chạy dưới dạng ứng dụng trong đường triển khai lưu trong repo.
- Chưa quan sát phân bố legacy, điểm khác dữ liệu V6/V7 sau unlink, nhu cầu chẩn đoán và retention reset/vector. Từ khóa SQL không thể chứng minh không có reader ngoài ứng dụng.
- Các phép thử ở trên là kế hoạch. Báo cáo này kiểm mã và lịch sử Git, chưa chạy Maven, trình duyệt hay migration. Kết quả Maven bị chặn ở lần kiểm toán trước ghi trong `tools/maven-results.txt`.

## Checklist phê duyệt

Đánh dấu riêng cột duyệt hoặc từ chối. Với nhóm có điều kiện, phê duyệt triển khai chỉ có hiệu lực khi đã đạt các điều kiện ghi trong nhóm.

| Nhóm | Duyệt | Từ chối |
|---|:---:|:---:|
| B01/B02 · Bỏ hai import | ☐ | ☐ |
| F02 · Bỏ hai file giữ chỗ sau kiểm tài nguyên | ☐ | ☐ |
| B03 · Bỏ phương thức trạng thái cũ sau kiểm consumer | ☐ | ☐ |
| B04 · Chuyển fixture và bỏ hai overload không phân trang | ☐ | ☐ |
| F01 · Xác minh và sau đó xét bỏ ScrollTrigger | ☐ | ☐ |
| D01/D02 · Xác minh và sau đó xét migration OAuth cũ | ☐ | ☐ |
| D03 · Đo bỏ hai UPDATE trên fixture trước khi có quyết định schema riêng | ☐ | ☐ |
| D09/D10/D13 · Xác minh và sau đó xét migration vector riêng | ☐ | ☐ |
| D05/D06/D07/D11/D12/D14 · Thu thêm bằng chứng, tiếp tục giữ nếu thiếu | ☐ | ☐ |
| Giai đoạn 5 · Chạy hồi quy và cập nhật tài liệu cho các nhóm được duyệt | ☐ | ☐ |
