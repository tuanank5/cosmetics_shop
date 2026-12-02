# AGENTS.md — Quy ước làm việc của BeautyShop

## Ràng buộc bắt buộc về workspace

Xác định thư mục gốc của repository hiện tại bằng `git rev-parse --show-toplevel`. Chỉ làm việc trong thư mục gốc đã xác định và không dùng đường dẫn cố định của máy khác.

NGHIÊM CẤM:
- Sử dụng `git worktree add`.
- Clone repository sang thư mục khác.
- Tạo thêm thư mục dự án hoặc bản sao mã nguồn.
- Triển khai chức năng riêng biệt bên ngoài dự án chính.

Mọi thay đổi phải được tích hợp, build, kiểm thử và commit trực tiếp trong thư mục dự án chính.

Nếu có xung đột Git, hãy xử lý an toàn ngay trong repository hiện tại thay vì tạo worktree mới.

## Quy tắc Git tự động

Codex tự thực hiện các thao tác Git trong repository hiện tại.

1. Chạy `git status` để kiểm tra nhánh, index và working tree. Bảo toàn mọi thay đổi chưa commit.
2. Chạy `git fetch origin`, kiểm tra `origin/main` và xác nhận commit baseline của task trước khi chuyển nhánh.
3. Tạo nhánh tính năng từ baseline đã xác nhận, dùng tên được chỉ định trong prompt. Nếu nhánh đã tồn tại, kiểm tra nhánh local và remote trước khi tiếp tục trên nhánh phù hợp. Không tạo nhánh trùng, ghi đè dữ liệu, sửa file hoặc commit trực tiếp trên `main`.
4. Nếu thay đổi local cản trở chuyển nhánh, báo rõ vấn đề và dừng thao tác Git có nguy cơ làm mất dữ liệu. Không dùng `reset`, `clean`, `restore` hoặc `stash` để vượt qua trở ngại này.
5. Triển khai trên nhánh tính năng, chạy kiểm thử phù hợp và sửa lỗi của task. Chỉ stage thay đổi thuộc task, kiểm tra diff đã stage rồi commit với thông điệp phù hợp.
6. Push bằng `git push -u origin <branch>`. Nếu GitHub CLI đã được xác thực, tạo Draft Pull Request bằng `gh pr create --draft --base main --head <branch>`. Không force-push hoặc tự merge Pull Request.
7. Báo tên nhánh, commit SHA, URL Pull Request và kết quả kiểm thử. Nêu lý do nếu có bước chưa hoàn tất.

## Nguồn yêu cầu

Trước khi sửa, đọc [README](README.md), [SRS](docs/requirements/01-srs.md), [Business Rules](docs/requirements/02-business-rules.md), [ERD v5](docs/design/02-erd.md), [nhật ký quyết định](docs/DECISIONS.md) và prompt của task đang làm. Nếu có xung đột, nêu rõ và ghi quyết định đã duyệt trước khi đổi nghiệp vụ.

Ưu tiên COD trọn luồng cho P0. MoMo Sandbox và chatbot RAG theo phạm vi P1 trong SRS. Khi dùng mock, ghi rõ phạm vi mô phỏng và kết quả đã kiểm chứng.

## Mã nguồn và dữ liệu

- Java 21, Spring Boot 3.5.16, Spring MVC, Thymeleaf, Spring Data JPA và MariaDB. Ứng dụng là một monolith dùng Maven.
- Tổ chức theo tầng dưới `com.beautyshop`: `controller` (quản trị tại `controller.admin`), `service`, `repository`, `model` (lớp ánh xạ JPA và MongoDB), `dto`, `security`. Giữ các quy tắc domain độc lập trong package phù hợp. Tạo `api` hoặc `exception` khi có lớp thực tế.
- Dùng constructor injection, DTO với `@Valid` và `BindingResult`, PRG sau POST thành công, giao diện tiếng Việt UTF-8. Template ở `src/main/resources/templates/`; assets tối thiểu lưu trong repo. Giữ giao diện responsive và phong cách Premium/Luxury.
- Tên vật lý MariaDB dùng tiếng Việt không dấu theo [bảng đối chiếu](docs/data/bang_doi_chieu_ten.csv). Ánh xạ đúng bằng `@Table`, `@Column`, `@JoinColumn` hoặc override tương ứng. Với các lớp gắn với dữ liệu, dùng tên nghiệp vụ tiếng Việt không dấu và dấu `_` trước hậu tố kỹ thuật. Ví dụ `ThuongHieu_Repository` và `DanhMucSanPhamThuongHieu_Service`. Thuộc tính JPA theo camelCase từ tên cột, ví dụ `ThuongHieu.maThuongHieu` ánh xạ `ma_thuong_hieu`. Quan hệ JPA dùng tên đối tượng nghiệp vụ. Giữ từ tiếng Anh chuyên ngành và dùng dấu `_` trước hậu tố kỹ thuật, ví dụ `Bootstrap_Controller`, `AdminDanhMucSanPhamThuongHieu_Controller` và `ShippingFee_Policy`. Dùng tiếng Việt không dấu cho các thuộc tính và biến mô tả nghiệp vụ, ví dụ `thuongHieuRepository`, `maThuongHieu`, `tamTinhSauGiamGia`. Giữ các tên kỹ thuật như `path`, `label` và hợp đồng HTTP hiện hành.
- Flyway bật ở dev/prod, JPA dùng `ddl-auto=validate`. V1 chuẩn nằm tại [migration hiện hành](src/main/resources/db/migration/V1__khoi_tao_co_so_du_lieu.sql). Giữ nguyên V1 đã áp dụng và tạo migration phiên bản mới cho thay đổi schema. Dùng database trống riêng để kiểm tra khởi tạo.

## Bảo mật và bất biến nghiệp vụ

- Spring Security dùng Form Login, Session, BCrypt và kiểm tra vai trò tại backend. Web MVP dùng xác thực theo session. Guest là anonymous. Tài khoản Customer và Admin dùng `ROLE_CUSTOMER` và `ROLE_ADMIN`. Kiểm tra quyền sở hữu từng đơn. Giữ CSRF cho thao tác ghi theo session. Ngoại lệ duy nhất được phép là `POST /payment/momo/ipn` với HMAC theo spec.
- Lấy secrets từ môi trường hoặc secret store. Credentials production không có mặc định. Giữ `.env` và dữ liệu runtime ngoài Git. Không tạo mật khẩu admin demo cố định. P04 phụ trách xác thực dựa trên repository.
- Upload ảnh dùng thư mục riêng, giới hạn MIME, phần mở rộng và dung lượng, đặt tên UUID, chống path traversal. Chỉ công khai ảnh đã kiểm tra và dùng nguồn có quyền phù hợp.
- Giữ đầy đủ [quy tắc nghiệp vụ](docs/requirements/02-business-rules.md) và [thiết kế giao dịch](docs/design/03-order-payment-inventory.md). Tiền dùng BigDecimal/DECIMAL, tính server-side. Tồn theo SKU. Giỏ Guest vào DB đúng một lần sau đăng nhập và kiểm tra lại giá/tồn. COD xuất kho trong transaction.
- Khi triển khai MoMo, giữ tồn 15 phút và giữ lượt voucher nguyên tử; IPN đối chiếu chữ ký, định danh giao dịch, số tiền, currency và kết quả. Ghi nhận và giải phóng đúng một lần, đối soát khi trạng thái chưa rõ. Browser redirect dùng để thông báo.
- Tách trạng thái đơn, thanh toán và đổi trả. Áp dụng điều kiện hủy trước PACKING và quy trình hoàn tiền. Review chỉ từ order item thuộc người mua trong đơn DELIVERED, tối đa một lần mỗi item. Chatbot chỉ tư vấn dựa trên nguồn catalog/FAQ kiểm chứng, đọc lại giá/tồn hiện hành, không ghi dữ liệu, tiết lộ thông tin cá nhân hoặc chẩn đoán da liễu.

## Thực hiện và kiểm chứng

- Làm một task/lần, xem trạng thái Git và giữ các thay đổi sẵn có. Báo cho owner liên quan khi thay đổi contract dùng chung và cập nhật test tương ứng. Theo yêu cầu hiện hành về commit/PR.
- Khi đổi mã, chạy `mvn test`, `mvn -DskipTests package` và kiểm chứng dev với MariaDB nếu liên quan. Bổ sung test cho quy tắc nghiệp vụ bị tác động, gồm tính tiền, trạng thái đơn, khóa SKU, hết hạn, IPN trùng, voucher hoặc sở hữu đơn.
- Báo file sửa, lệnh đã chạy, kết quả, điểm chưa xác minh và link PR nếu có. Cập nhật quyết định khi có thay đổi đã duyệt và roadmap khi tiến độ thay đổi.

## Báo cáo và bằng chứng

Mọi báo cáo, log, JSON QA, ảnh chụp và video kiểm thử lưu bên trong repository. Không lưu ở `AppData\Local\Temp`, thư mục scratchpad hay nơi nào ngoài project.

- Báo cáo: `docs/reviews/<mã-task>-<tên-ngắn>.md`.
- Log, JSON, script QA: `docs/qa/<mã-task>/`.
- Ảnh chụp chọn lọc (tối đa khoảng 10 ảnh mỗi task, PNG/WebP đã nén): `docs/ui/screenshots/<mã-task>/`.
- Video (nếu có, đã nén): `docs/ui/screenshots/<mã-task>/`.

Không lưu secret, mật khẩu, token hay dữ liệu cá nhân vào các file này. Tin nhắn kết thúc task liệt kê đường dẫn tương đối của báo cáo và bằng chứng.
