# Mã không có nơi gọi và tài nguyên chưa được sử dụng

## Thành phần có thể bỏ trong phạm vi monolith

| Phân loại | Vị trí | Bằng chứng, lợi ích và ranh giới | Rủi ro và kiểm thử sau phê duyệt |
|---|---|---|---|
| UNUSED | `src/main/java/com/beautyshop/controller/Checkout_Controller.java:4` | Import `DiaChiHienThi` chỉ xuất hiện đúng một lần trong compilation unit. Bỏ dòng làm rõ phụ thuộc thực của controller. Kiểu DTO vẫn được dùng trong `repository/DiaChiNguoiDung_Repository.java`. | Không đổi bytecode nghiệp vụ. Biên dịch, chạy `CheckoutPagesTest` và `CheckoutIntegrityTest`. |
| UNUSED | `src/main/java/com/beautyshop/service/BangChungDoiTra_Service.java:4` | Import `java.io.InputStream` chỉ xuất hiện ở khai báo import. Luồng đọc đang dùng `DigestInputStream` và suy luận kiểu cục bộ. Chỉ bỏ một import. | Biên dịch, kiểm tra tải và lấy lại chứng cứ qua tài khoản sở hữu. Giữ phần kiểm MIME, kích thước, băm và quyền. |
| UNUSED | `src/main/java/com/beautyshop/order/ReturnStatus.java:13` | `buocTiepTheo()` chỉ khai báo, không thấy caller Java, test, biểu thức Thymeleaf, JSON property hay tên callback trong source hiện hành. Method thuần trả danh sách, không có annotation và không phải getter. Tài liệu cũ `docs/reviews/BEAUTYSHOP_FUNCTIONAL_REVIEW.md:254` mô tả đúng một phiên bản lịch sử. Controller hiện nhận enum làm tham số và chuyển lệnh theo loại hồ sơ. `controller/admin/AdminSauMua_Controller.java:140`, `service/KiemDinhDoiTra_Service.java:75,98,382`. Bỏ một bản đồ chuyển trạng thái lỗi thời và import List của riêng nó. | Phương thức public. Kết luận áp dụng cho app trong repo, cần kiểm consumer ngoài nếu phân phối JAR như thư viện. Giữ enum, getLabel và mọi điều kiện trong service. Chạy KiemDinhDoiTraTest và KiemDinhDoiTra_MariaDb_Test cho hồ sơ trước/sau V21, kiểm nhận, duyệt, từ chối và kết thúc. |

Hai import ở hai tệp đầu là hai phát hiện riêng. Import List phụ thuộc vào việc bỏ method và được tính chung với method.

## Frontend và các file giữ chỗ

- **UNUSED trong luồng web đã truy vết, cần xét hợp đồng tài nguyên tĩnh**. `src/main/resources/static/js/vendor/ScrollTrigger-3.15.1.min.js` có 44.694 byte. Dãy script trang chủ ở `src/main/resources/templates/home/index.html:193` dùng GSAP core, home-motion, home-story, Swiper và carousel. Tìm cả tên file và global ScrollTrigger trong main ngoài vendor không thấy loader hay lệnh khởi tạo. `src/test/java/com/beautyshop/controller/BootstrapPagesTest.java:90,99` kiểm HTML ở các ngữ cảnh liên quan. Quyết định cũ tại `docs/DECISIONS.md:76` phê duyệt artifact. Gỡ file chỉ giảm phần đóng gói, không tiết kiệm request ở trang vốn đã không tải nó. Trước khi bỏ, đối chiếu access log đường dẫn công khai và tài liệu cấp phép, chạy Home/Catalog với JS bật, tắt, reduced motion, carousel và pilot GSAP. Phạm vi file đi kèm gồm `ScrollTrigger-3.15.1.LICENSE-NOTICE.txt` và `ScrollTrigger-3.15.1.provenance.md`. Giữ lịch sử cấp phép theo quyết định dự án.
- **REDUNDANT**. Hai file 0 byte `src/main/resources/static/img/.gitkeep` và `src/main/resources/static/js/.gitkeep` cùng SHA-256. Git hiện đã theo dõi favicon và app.js trong hai thư mục. Dọn hai file chỉ giảm nhiễu cây thư mục. Sau đóng gói kiểm có favicon và JS, lưu ý URL tĩnh của chính placeholder nếu có consumer lạ. Chỉ xét hai đường dẫn này. Ví dụ `uploads/.gitkeep` giữ một thư mục runtime riêng.
- **KEEP**. CSS và fragment có tham chiếu gián tiếp. `templates/fragments/head.html:13–14` tải stylesheet theo điều kiện đường dẫn. `templates/cart/index.html:106` tải JS giỏ theo trang. `templates/admin/voucher/form.html:22–26` dùng binding DTO và data attribute cho picker. Danh sách đầu mối của 74 template, 12 CSS và 24 JS nằm ở [phụ lục](tools/coverage.md).

## Các trường hợp dễ bị đánh dấu nhầm

| Thành phần | Cơ chế gọi thật | Kết luận |
|---|---|---|
| Security filter, OAuth client, socket config | Spring gọi override qua lifecycle. `security/TrangThaiTaiKhoan_Filter.java:29` và `config/HoTroSocket_Config.java:58`. | INFRASTRUCTURE |
| Callback MVC, advice, form object | `controller/GiaoDien_Advice.java:37` tạo model attribute. Spring/Thymeleaf đọc property JavaBean, gồm getter không có caller tường minh. | KEEP |
| JPA, projection và DTO | `model/MucDanhMucSanPhamThuongHieu.java:7` được kế thừa bởi ba entity. `repository/NguoiDung_Repository.java:78` khai báo projection phiên. `repository/GioHang_Repository.java:62` ánh xạ ResultSet. Mapper có thể là method reference hoặc lambda trong repository. | KEEP |
| Review SQL trong dữ liệu test | `src/test/java/com/beautyshop/integration/GoiYSanPham_MariaDb_Test.java:44,64–66` cố ý chèn nội dung SQL rồi khẳng định kết quả review của truy vấn bằng 0. Bỏ fixture sẽ làm yếu kiểm thử D32. | KEEP |
| Job không có caller trực tiếp | `payment/MomoReconciliation_Job.java:26`, `service/GuiThuTaiKhoan_Job.java:32`, `service/GuiThuQuangCao_Worker.java:50`, `backup/QuanLySaoLuu_Service.java:72` dùng @Scheduled. Bật lịch chung tại `MomoReconciliation_Job.java:12`. | INFRASTRUCTURE |
| Fixture, script, ảnh nguồn | `scripts/seed-demo.ps1`, `scripts/internal/seed-demo-catalog.ps1` và `scripts/backup/archive.py:124–133` có điểm vào CLI/vận hành. Đếm caller Java sẽ bỏ sót toàn bộ nhóm này. | INFRASTRUCTURE |

Đường dẫn Java rút gọn trong báo cáo tính từ `src/main/java/com/beautyshop/`. Đường dẫn templates rút gọn tính từ `src/main/resources/`. Chỉ mục cú pháp bao gồm cả class lồng nhau, enum, interface, record, constructor và test. Không có căn cứ đề xuất bỏ toàn bộ Java class hay endpoint. Kiểm kê tĩnh không chứng minh vắng consumer bên ngoài repository.
