# Quyết định dự án — source of truth v4 (12/11/2026)

## CHAT-01 · Chat hỗ trợ chung

- Customer đã đăng nhập có một cuộc chat hỗ trợ chung. Mọi Admin đang hiệu lực có thể đọc và trả lời. Guest đăng nhập trước khi bắt đầu chat.
- Tin khách đưa cuộc chat về **Mới** và tin Admin chuyển sang **Đã trả lời**. Admin có thể đánh dấu **Đã xử lý**. Sau khi đóng, khách sở hữu phòng hoặc Admin có thể mở lại về **Mới**.
- Giao diện khách dùng tên **Admin**. Hộp thư Admin dùng mã cuộc chat và số tin chưa đọc theo từng Admin. Nhật ký trong phòng Admin có mã người gửi và người thực hiện chuyển trạng thái.
- V29 tạo bảng riêng cho phòng, tin, mốc đọc và lịch sử trạng thái. Các sự kiện STOMP báo đổi dữ liệu. Ứng dụng đọc nội dung từ MariaDB qua các endpoint kiểm tra phiên và quyền phòng.

| ID | Đã thống nhất | Ghi chú |
|---|---|---|
| D01 | Dự án MỚI, single-store B2C, đa thương hiệu; tên `BeautyShop` **tạm thời** | Không phải dự án Roséa Beauty |
| D02 | 4 thành viên, hạn nộp & demo **03/12/2026** | Còn 21 ngày từ 12/11 |
| D03 | Java 21, Spring Boot 3.5.16, Spring MVC, Thymeleaf, Spring Data JPA, MariaDB | Spring AI 1.1.x tương thích Boot 3.5.x |
| D04 | Ba actor Guest / Customer / Admin | GUEST anonymous, không nhất thiết có record User/Role |
| D05 | Guest xem/catalog, thêm giỏ; **đăng nhập mới checkout** | Guest session cart; sau login merge idempotent |
| D06 | 30–50 sản phẩm dựa thông tin mỹ phẩm thực tế, nhiều thương hiệu | Dữ liệu/ảnh có nguồn và quyền sử dụng phù hợp |
| D07 | Sản phẩm có SKU riêng: màu, dung tích, giá, onHand/reserved | Loại da có thể chỉ là thuộc tính, không bắt buộc SKU |
| D08 | **COD P0**; **MoMo Sandbox P1 có điều kiện** khi merchant/IPN sẵn, có adapter mock dev/test; sẵn thiết kế chuyển Production khi đủ điều kiện | Chưa có merchant production |
| D09 | Khi MoMo được triển khai, giữ SKU **15 phút** khi thanh toán online, đối soát trước khi giải phóng | Cần idempotency/IPN, không bỏ giữ hàng mù quáng |
| D10 | Giao thủ công; phí 25.000đ, miễn phí khi subtotal **sau voucher** >= 500.000đ | Quy tắc tính ngưỡng sau voucher là đề xuất kỹ thuật để thống nhất; xác nhận khi review SRS |
| D11 | Một voucher mỗi đơn, giảm FIXED/PERCENT, ngày hết hạn, lượt dùng | Đồng bộ usage reservations khi payment pending |
| D12 | Customer tự hủy trước PACKING; đổi trả trong 7 ngày, admin duyệt theo điều kiện | Đơn đã PAID có quy trình hoàn tiền riêng |
| D13 | Chỉ review khi mua và giao thành công; wishlist P1 | Trường batch/expiry *demo* tùy chọn, không FEFO |
| D14 | Spring AI + RAG đọc catalog/FAQ, không dùng lịch sử cá nhân ở MVP; demo timebox P1 ưu tiên cao | Không chẩn đoán y khoa; giá/tồn truy vấn SQL |
| D15 | UX Luxury/Premium responsive; ngân sách hosting/API AI ưu tiên miễn phí | Không giả vờ API/hosting free vận hành production |
| D16 | Trọn bộ tài liệu SDLC | SRS, UML, ERD, test, deploy, slide và demo |
| D17 | Tổ chức source theo tầng MVC dưới `com.beautyshop`, giữ 1 Spring Boot monolith và Form Login + Session | Quy tắc domain độc lập giữ package theo trách nhiệm |

| D18 | Flyway V1 toàn bộ schema, bật migrate ở dev/prod, JPA validate; DB local 3306 | Không dùng ddl-auto=update |
| D19 | Class Diagram mô tả mô hình nghiệp vụ v4. ERD và tên vật lý MariaDB theo v5. | Xem `docs/design/07-group-diagram-mapping.md` cho sơ đồ nhóm và `docs/design/02-erd.md` cho schema v5 |
| D20 | Ollama qwen2.5:3b / bge-m3 dùng cho P09 khi có tài nguyên, AI disabled mặc định | Không cam kết chạy AI trên free host |
| D21 | Từ CAT-01, Admin gán trạng thái hoạt động cho danh mục, thương hiệu và sản phẩm. Danh mục và thương hiệu được giữ lại kể cả khi chưa có sản phẩm tham chiếu. Owner duyệt qua prompt CAT-01. | Ngừng hoạt động hoặc kích hoạt lại chỉ đổi cờ của bản ghi được chọn; visibility công khai vẫn xét toàn bộ danh mục, thương hiệu, sản phẩm và SKU. Route sản phẩm cũ chỉ ngừng hiển thị. Giữ FK, lịch sử đơn và khóa UNIQUE đường dẫn của V1. |
| D22 | Tên nghiệp vụ và biến nội bộ dùng tiếng Việt không dấu. Thuộc tính JPA dùng camelCase theo cột. Giữ thuật ngữ tiếng Anh và dùng dấu `_` trước hậu tố kỹ thuật như `_Controller`, `_Repository` và `_Policy`. | Giữ tên kỹ thuật như `path`, `label`, URL và tham số form hiện hành, cùng schema V1. |
| D23 | P02 dùng khóa hàng theo thứ tự đơn → biến thể. Giữ tồn dùng bảng V1. V2 thêm dấu ghi nhận COD theo cặp đơn–SKU để chống trừ lặp. | SKU được ngừng bán bằng trạng thái. Một SKU có tối đa một bộ mã lô/hạn dùng minh họa. |
| D24 | P03 chỉ công khai sản phẩm và SKU đang hoạt động, thuộc danh mục và thương hiệu đang hoạt động. Giá từ là giá thấp nhất trong các SKU hoạt động khớp truy vấn. | SKU hết hàng vẫn xem được và ghi rõ trạng thái. Chi tiết mặc định chọn SKU khả dụng có giá thấp nhất, rồi đến SKU giá thấp nhất nếu tất cả hết hàng. |
| D25 | P04 đăng ký CUSTOMER bằng email và BCrypt. Admin được cấp quyền theo quy trình vận hành. V3 ghi mã snapshot giỏ Guest trong cùng transaction hợp nhất giỏ. | Khi hợp nhất, giới hạn số lượng theo tồn hiện hành. Giữ CSRF cho IPN đến khi P07 triển khai HMAC. |
| D26 | P05 dùng khóa hàng tài khoản để giữ một địa chỉ mặc định nếu còn địa chỉ. Khi xóa địa chỉ mặc định, chọn địa chỉ còn lại có mã nhỏ nhất. | Admin chỉ đổi trạng thái kích hoạt và không thể tự khóa. V4 tăng phiên bản xác thực khi khóa để mở khóa không khôi phục phiên cũ. |
| D27 | P06 chốt COD trong transaction, lấy giá từ SKU, làm tròn voucher phần trăm xuống đồng và miễn phí giao từ 500.000 ₫ sau giảm. | Đặt đơn tạo thanh toán COD `UNPAID`. Admin dùng thao tác “Xác nhận đã giao và thu tiền” để chuyển vận chuyển/đơn sang `DELIVERED` và thanh toán sang `PAID` trong cùng transaction. |
| D28 | P07 dùng MoMo One-Time Wallet `captureWallet` với `autoCapture=true`, API v2 create/query và IPN HMAC-SHA256. | Giữ tồn và voucher trước khi gọi gateway. Kết quả không rõ giữ nguyên tài nguyên đến đối soát. MoMo Sandbox thật đang `BLOCKED_EXTERNAL` vì thiếu merchant và HTTPS public. |
| D29 | P08 dùng các bảng V1 cho đánh giá, yêu thích và đổi trả. Đánh giá mới hoặc vừa sửa chỉ công khai sau duyệt. | Khóa hàng đơn khi gửi yêu cầu đổi trả. Yêu cầu chờ duyệt, đã duyệt, đã nhận và hoàn tất đều tính vào số lượng đã yêu cầu. Từ chối trả lại hạn mức. |
| D30 | P09 dùng Spring AI 1.1.8, Ollama và vector store trong RAM. Model chọn đoạn nguồn hoặc từ chối. MariaDB cung cấp giá/tồn SKU tại thời điểm trả lời. | Mặc định tìm FAQ, Admin nạp lại chỉ mục khi bật AI. V5 nạp FAQ chính sách. Ollama thật là `BLOCKED_AI` trong môi trường kiểm thử. |
| D31 | P11 dùng bảng voucher V1 và khóa dòng voucher khi Admin lưu hoặc xóa. Giờ quản trị dùng UTC. Các bộ đếm lượt do checkout và đối soát cập nhật. | Chỉ xóa voucher chưa có lượt sử dụng hoặc tham chiếu. Voucher có lịch sử có thể ngừng hoạt động. Các lượt MoMo đã giữ vẫn được chốt hoặc trả theo kết quả đối soát. |
| D32 | P23 lưu nội dung đánh giá trong collection `danh_gia` của MongoDB. MariaDB kiểm BR16 (chủ đơn, DELIVERED, một đánh giá mỗi dòng). DATA-01 chốt MongoDB là store duy nhất. | Giữ bảng MariaDB lịch sử nguyên vẹn và sao lưu cùng schema. Gỡ store SQL, đường chuyển dữ liệu và seed nội dung. MongoDB kiểm index duy nhất `maChiTietDonHang` trước ghi, thử lại sau 15 giây khi lỗi. Giữ revision, điều kiện duyệt và giới hạn 1.000 ký tự của P23. Khi kho lỗi, trang báo tạm không khả dụng và các chức năng SQL vẫn phục vụ. Owner duyệt qua prompt DATA-01. |
| D33 | Ổn định baseline xác thực: Google/GitHub là tùy chọn theo từng cặp biến môi trường. OAuth chỉ tạo phiên CUSTOMER đang hoạt động. ADMIN dùng Form Login. | Form Login và OAuth dùng chung xử lý sau đăng nhập. Xác minh OTP hoàn tất đăng ký rồi chuyển về trang đăng nhập. Hoàn thiện liên kết danh tính OAuth theo ID nhà cung cấp thuộc phạm vi riêng. |
| D34 | AUTH-02. Nhận diện OAuth theo provider và subject. Một Customer có tối đa một danh tính mỗi provider. Giữ lịch sử V6, bổ sung V7. | Email trùng yêu cầu chứng minh quyền tài khoản. Reset lưu hash trong MariaDB, Admin chỉ yêu cầu gửi link, sự kiện bảo mật ghi cùng transaction với thao tác thành công. Giữ ID, thu hồi phiên khi thay đổi credential. Chủ dự án kiểm thử trước khi đồng bộ kế hoạch triển khai. |
| D35 | QA-01. Owner giao tiếp bản sửa bảo vệ dữ liệu trên `POST /chat`. Chỉ hiển thị lại câu hỏi đã qua validation, giới hạn tần suất và kiểm tra nội dung của BR19. | Nhánh từ chối, validation và HTTP 429 hiển thị ô trống và thông báo hiện hành. Giữ CSRF và bộ lọc chặn trước khi gọi AI. [Bằng chứng QA-01](reviews/QA-01-ket-qua.md) |
| D36 | LOCAL-SETUP-01. Dùng một mẫu `.env` cho thiết lập dev và một lệnh seed có tùy chọn nạp đơn mẫu. Nâng schema bằng chuỗi Flyway V1–V7. | Giữ nguyên checksum, lịch sử và mặc định an toàn của Flyway. Khi schema cũ khác lịch sử repo, đối chiếu trên bản sao trước khi lập đường chuyển. [Hướng dẫn local](deployment/01-local-db-and-flyway.md) |
| D37 | UI-COPY-01. Owner chọn khởi tạo database mới cho đợt bàn giao và duyệt cập nhật câu chữ FAQ mẫu ngay trong V5. | V5 đổi checksum. Khởi tạo một database trống để nạp FAQ mới. V1 và cấu trúc database giữ nguyên. [Hướng dẫn local](deployment/01-local-db-and-flyway.md) |
| D38 | Từ sản phẩm nổi bật của chương 5, nút “Quay lại trang chủ” mở đầu chương. Từ danh sách sản phẩm, nút quay lại giữ truy vấn đã chọn và đến thẻ sản phẩm. | Dùng đích HTML để hoạt động cả khi tắt JavaScript. [Kết quả NAV-AUTH-01](reviews/NAV-AUTH-01-ket-qua.md) |
| D39 | UI-REDESIGN-01. Owner chọn `/chat` làm giao diện tư vấn duy nhất và bỏ form lựa chọn chăm sóc da khỏi luồng công khai. Checkout tự báo giá khi có địa chỉ hợp lệ và khi cập nhật địa chỉ hoặc voucher. | Link tư vấn cũ chuyển đến Chat. POST cũ vẫn qua CSRF và chuyển bằng 303 mà không chuyển dữ liệu biểu mẫu. Áp dụng D35 và chỉ hiển thị nguồn, giá, tồn đã xác minh. Giữ định giá và giao dịch đặt đơn hiện hành. [Kết quả](reviews/UI-REDESIGN-01-ket-qua.md) |
| D40 | ADMIN-UX-BIZ-01. Theo yêu cầu owner, ngừng hoạt động SKU, sản phẩm, danh mục hoặc thương hiệu cần hoàn tất các đơn và nghĩa vụ liên quan. | Bổ sung điều kiện cho D21 và D23. Kiểm tra mọi đường tắt trạng thái sau khi lấy khóa tương ứng với checkout. Tồn tiếp tục theo SKU theo D13, cùng thiết kế chuyển đổi lô chờ kiểm chứng. [Kết quả](reviews/ADMIN-UX-BIZ-01-ket-qua.md) |
| D41 | Owner duyệt gỡ route `/tu-van-da` và các thành phần của form tư vấn đã ngừng sử dụng. | Bỏ chuyển hướng tương thích của D39. Điểm vào cho khách là `/chat`. |
| D42 | Owner giới hạn tối đa 10 địa chỉ giao hàng lưu trên mỗi tài khoản khách. | Kiểm tra khi tạo địa chỉ mới sau khi khóa hàng tài khoản. Khách vẫn được sửa hoặc xóa địa chỉ hiện có và giữ quy tắc mặc định của D26. |

## Phạm vi owner lựa chọn cho đợt kế tiếp · 28/11/2026

| ID | Quyết định về phạm vi | Ảnh hưởng đến yêu cầu hiện hành |
|---|---|---|
| D43 | Ưu tiên BASE trước triển khai. Kế thừa 13 WP, AUTH-02, các sửa UI/nghiệp vụ và D41/D42. | QA-01 theo sổ G13 thực tế. AUTH-LIVE, PAY-LIVE và UI-UAT là nghiệm thu đúng môi trường. Bảo toàn thiết kế LOT, đưa LOT và AI-LIVE về backlog, quản lý tồn theo biến thể. |
| D44 | Giữ reset link email một lần và mô hình một Customer liên kết mật khẩu/Google/GitHub. Kiểm mật khẩu mới khác mật khẩu hiện tại ở reset và đổi. Mở rộng audit Admin, lý do khóa/mở và trạng thái gửi thư. | Kế thừa D26/D33/D34 và V6–V7. Không thêm role hay lịch sử mật khẩu. Audit Log mới có khôi phục bộ lọc, cuộn và focus. |
| D45 | Owner chọn mở rộng D11/BR11 cho phép tối đa một mã hàng/đơn và một mã phí ship; mã có thể giới hạn theo sản phẩm/danh mục/hãng/khách. Chọn mua lại, kiểm định trước nhập lại SKU và hoàn toàn phần theo giao dịch thực thu. | D10/D27 vẫn là chính sách phí hiện hành. BR11 và ERD hiện mô tả bản chạy một mã; khi owner chốt quy tắc tính và giao WP mới cập nhật SRS/BR/ERD, migration và regression cùng PR. Chưa chốt trả lượt, kiểm định, xử lý trả một phần hoặc phương thức hoàn COD. |
| D46 | Giữ thuật toán và câu trả lời văn bản của /chat. Chọn lưu lịch sử để Customer xem lại và số liệu vận hành tổng hợp; đợt này chỉ kiểm AI bằng mock. | Bổ sung phạm vi lưu hiển thị cho D14/BR19, không tự cấp cho model dữ liệu riêng hoặc cho Admin quyền đọc hội thoại. Guard áp dụng trước gửi/lưu. |
| D47 | Chọn thông báo khuyến mãi trong website khi Admin chủ động xác nhận, tám trang shop và FAQ một nguồn, giao diện Admin tạo/quản lý backup. Email bổ sung chỉ theo luồng reset và khóa/mở. | BACKLOG-12 cũ được mở lại theo từng trang được chọn. Nội dung cần owner duyệt. Restore web và sinh mã SKU chỉ là lựa chọn cần đánh giá. Giữ Footer, local storage và SSR; ảnh/SQL/Redis chỉ chỉnh khi có số đo. |

Các quyết định trên xác định **phạm vi lập kế hoạch**. Quy tắc còn mở, tiêu chí duyệt và tác động đến dữ liệu được ghi trong [phân tích phạm vi](reviews/BEAUTYSHOP_CHANGE_IMPACT_ANALYSIS.md). Bản hiện thực tại a9870e1 vẫn đối chiếu với D01–D42.

**D48 · Lịch sử tư vấn.** Owner chọn MongoDB hiện có để lưu lịch sử riêng của Customer. D46 tiếp tục áp dụng cho quyền xem, guard và kiểm AI bằng mock. `maNguoiDung` từ phiên đã xác thực là tham chiếu chủ sở hữu giữa MariaDB và MongoDB. Thời hạn lưu, quyền xóa và việc dùng ngữ cảnh nhiều lượt vẫn theo các quyết định mở 8–10.

**D49 · Google sau khi đăng xuất.** Owner yêu cầu kiểm quyền trên server trước khi bấm Google lần nữa và phân biệt callback mới qua phiên Google SSO. Ngày 28/11/2026 owner chốt hành vi bộ chọn tại AUTH-D3.

### AUTH · Quyết định của owner ngày 28/11/2026

- **AUTH-D1 · Đặt lại mật khẩu.** Link có hiệu lực 15 phút, lưu SHA-256 trong MariaDB. Cấp link mới làm hết hạn các link cũ. Chỉ tiêu thụ link khi giao dịch đặt mật khẩu thành công và thu hồi mọi phiên BeautyShop cũ. Nhập sai chính sách, sai xác nhận hoặc trùng mật khẩu hiện tại cho phép thử lại trong thời hạn còn lại. Giữ giới hạn theo nguồn và email, khoảng cách gửi lại và phản hồi công khai giống nhau cho email đủ và thiếu điều kiện.
- **AUTH-D2 · Quyền sở hữu và khôi phục.** Customer dùng mật khẩu, Google và GitHub trên cùng ID nội bộ. Liên kết yêu cầu xác thực lại bằng phương thức hiện có và chứng minh danh tính mới qua callback. Gỡ yêu cầu chứng minh phương thức sẽ giữ. Email trùng không đủ để gộp tài khoản. Khóa và ràng buộc V7 bảo đảm mỗi cặp provider/subject thuộc một Customer. Đặt mật khẩu đầu tiên cần callback của danh tính đã liên kết và OTP hộp thư BeautyShop. Admin tiếp tục dùng mật khẩu.
- **Khi mất quyền truy cập OAuth**, đăng nhập bằng phương thức còn lại rồi vào Bảo mật để xác thực lại và gỡ liên kết đã mất. Customer đã có mật khẩu và email BeautyShop đã xác minh có thể dùng luồng quên mật khẩu. Nếu OAuth là phương thức duy nhất, trước tiên khôi phục tài khoản tại nhà cung cấp ban đầu. Email trùng, yêu cầu hỗ trợ hay phiên chưa xác thực lại đều không cấp quyền tạo mật khẩu hoặc chuyển danh tính. Admin chỉ được yêu cầu gửi link cho Customer đủ điều kiện.
- **AUTH-D3 · Bộ chọn Google.** Khi người dùng bấm đăng nhập Google, BeautyShop gửi `prompt=select_account`. Google quyết định có cần nhập lại mật khẩu hay không. Logout kết thúc phiên BeautyShop. GitHub, liên kết và xác thực lại tiếp tục dùng yêu cầu OAuth hiện hành. Giữ state, nonce và kiểm callback của Spring Security.

## Điểm còn cần xác minh/định cấu hình

**P15-V · 23/11/2026 — quyết định đã được owner duyệt:** storefront chuyển sang
Dark Luxury (đen/gold muted), giữ U1 cho Admin. Chỉ sửa frontend, giữ các contract,
CSRF và nghiệp vụ. Bổ sung ScrollTrigger3.15.1 từ artifact local khớp SHA-256 owner
cung cấp; GSAP Core/pilot giữ nguyên. Video chỉ dùng khi có nguồn hợp lệ; không
thêm field database, không dùng fixture để khẳng định có media thương phẩm.
[Báo cáo triển khai](reviews/P15-V-dark-luxury-redesign.md).

- Tên, logo và thương hiệu chính thức của nhóm; domain thực tế và tài khoản Sandbox.
- Nguồn hợp lệ và quyền sử dụng hình ảnh, tuyên bố thành phần mỹ phẩm.
- Chính sách cụ thể về hoàn tiền/cửa hàng nhận lại hàng lỗi và tiến độ duyệt Sandbox.
- Địa chỉ deploy/host và khả năng hỗ trợ inbound HTTPS/IPN công khai trên free tier; MoMo là P1 conditional, không làm block COD.

## Nguyên tắc quản lý thay đổi

Khi một quyết định thay đổi: cập nhật bảng này, SRS, ERD, prompt liên quan trong **cùng PR**, và ghi ai duyệt vào mô tả PR. Không coi ý tưởng P2 là yêu cầu P0.

## AUDIT · Quyết định owner ngày 28/11/2026

- **AUDIT-D6**. Retention mặc định 180 ngày, tối thiểu 180. Bảo lưu hồ sơ đối soát, tranh chấp và nghĩa vụ dài hơn. Admin do owner phân công được dry-run và dọn từng batch giới hạn, có số liệu và kết quả truy vết. Giữ mô hình role hiện hành.
- **AUDIT-D7**. ROLE_ADMIN đọc list/detail. Chỉ ghi thao tác Admin quan trọng có hợp đồng rõ. Snapshot theo allowlist, tham chiếu ID chứng từ, correlation/action duy nhất. SUCCESS cùng transaction nghiệp vụ, FAILED sau rollback trong transaction riêng. Loại dữ liệu bí mật và riêng tư. Các dòng chưa rõ chờ owner. [Ma trận thực hiện](reviews/AUDIT-ket-qua.md)

## Nghiệm thu AUDIT ngày 28/11/2026

28/11/2026 · Owner chọn AUDIT-A. AUDIT DONE trên merge `5bdada6bb370b281319ff671fd8a9b62b5673560` (PR #11, CI main PASS theo owner). D7 và guard D6 đạt. AUDIT PURGE — BLOCKED_EXTERNAL. Giữ công tắc tắt cho đến khi nghiệm thu độ phủ, quyền cấp, thu hồi, thời hạn và retry của nguồn clearance.

## Quyết định VOUCHER ngày 28/11/2026

| ID | Quyết định owner |
|---|---|
| VOUCHER-1 | OR trong chiều, AND giữa các chiều, kiểm Customer riêng. minSpend HÀNG trên dòng phù hợp trước giảm. Quota tổng và theo khách gồm USED + HELD. |
| VOUCHER-2 | Hai slot, phân bổ giảm HÀNG theo phần lẻ rồi ID. D27 sau giảm hàng. minSpend SHIP trên hàng phù hợp sau phân bổ. Miễn ship tự bỏ slot SHIP. |
| VOUCHER-3 | COD dùng, MoMo giữ và chuyển theo kết quả xác minh. Hủy hợp lệ trước giao khi đã giải quyết nghĩa vụ tiền trả lượt một lần. Hoàn sau giao không trả lượt. |

## Nghiệm thu VOUCHER, PAYMENT và ORDER ngày 28/11/2026

Owner phê duyệt ba Work Package sau. Tiến độ chính thức tăng từ 5/19 lên **8/19 DONE**.

| Work Package | Revision nghiệm thu | Phạm vi owner phê duyệt | Hồ sơ |
|---|---|---|---|
| VOUCHER · DONE | `e4c00c8dc977789eafec0a70a522f846a43898b4` | Hai slot HÀNG/SHIP, quota tổng và theo Customer, migration V9, tích hợp COD và MoMo mock. | [PR #12](https://github.com/tuanank5/cosmetics_shop/pull/12) · [PR #13](https://github.com/tuanank5/cosmetics_shop/pull/13) · [Đối chiếu](qa/VOUCHER/closeout/verification.json) |
| PAYMENT · DONE | `e4c00c8dc977789eafec0a70a522f846a43898b4` | Lịch sử payment attempt và bốn gate sau VOUCHER trong phạm vi COD và MoMo mock. Các gate gồm tổng tiền, snapshot hai slot và đơn cũ, vòng đời lượt và rollback, regression thanh toán và phân quyền. | [Báo cáo bốn gate](reviews/PAYMENT-ket-qua.md#revalidation-pr-12) |
| ORDER · DONE | `13c586ac0e5e9c637e071dedfa67dfb07dd0a6da` | Danh sách đơn Customer, bộ lọc, điều hướng và mua lại vào giỏ. Owner nghiệm thu kết quả kiểm thử phân quyền, idempotency và regression. | [PR #14](https://github.com/tuanank5/cosmetics_shop/pull/14) · [Đối chiếu](qa/ORDER/closeout/verification.json) |

## VOUCHER-01 · Cấp mã khi tạo voucher

Mã áp dụng mới có dạng `GGddMMyyyy-00001`, lấy ngày `Asia/Ho_Chi_Minh` và thứ tự tăng theo ngày. V18 dùng khóa hàng theo ngày trong giao dịch lưu và giữ UUID của yêu cầu đã xử lý, kể cả khi voucher đã bị xóa. Khi sửa, Admin xem mã đã lưu ở trường chỉ đọc. Thời điểm hiệu lực tiếp tục theo UTC. [Kết quả VOUCHER-01](reviews/VOUCHER-01-ma-tu-dong.md)

## PRODUCT-IMAGE-01 · Ảnh đại diện sản phẩm cha

Admin quản lý ảnh tùy chọn trên form sản phẩm. Card và trang chi tiết khi mở lần đầu ưu tiên ảnh cha. Khi chọn biến thể, trang chi tiết ưu tiên ảnh riêng của biến thể rồi đến ảnh cha và khung giữ chỗ. Ảnh tải lên dùng chung kho với ảnh SKU. Hệ thống dọn ảnh đã thay hoặc xóa sau khi xác nhận cả hai bảng đã hết tham chiếu. [Kết quả PRODUCT-IMAGE-01](reviews/PRODUCT-IMAGE-01-anh-dai-dien.md)

## SKU-01 · Mã biến thể theo sản phẩm cha

SKU mới dùng mã V15 của sản phẩm cha và hậu tố `-BT` theo bộ đếm riêng. Form sửa hiển thị SKU chỉ đọc. V20 cấp mã cho sản phẩm cũ thiếu mã từ ngày tạo đã lưu và sequence V15. Giao dịch tạo biến thể khóa hàng sản phẩm và bỏ qua mã đã có. Xóa hoặc ngừng bán biến thể giữ mốc cấp số. [Kết quả SKU-01](reviews/SKU-01-ma-bien-the-tu-dong.md)

MoMo Sandbox thật và manual UAT vẫn NOT RUN. Các phương thức ngoài gate chưa chạy giữ nguyên NOT RUN theo từng hồ sơ. Tải production chưa được kiểm chứng. Chính sách retention biên nhận V3 chưa được nghiệm thu. AUTH-LIVE, PAY-LIVE và AUDIT PURGE tiếp tục BLOCKED_EXTERNAL.

## ACCOUNT · Quyết định owner ngày 28/11/2026

Baseline `5aa4932cc663de1115ff06ab7a8d7b837a673d93`. Owner duyệt triển khai trên fixture.

| Quyết định | Phạm vi đã duyệt |
|---|---|
| ACCOUNT-1 | Một trạng thái khóa. Khóa dùng KHACH_YEU_CAU_KHOA hoặc BAO_VE_TAI_KHOAN. Mở dùng KHACH_XAC_NHAN_MO hoặc DA_XU_LY_RUI_RO. Cấm tự khóa, chặn form cũ, replay theo mã thao tác duy nhất. Lý do khác cần quyết định riêng. |
| ACCOUNT-2 | ACCOUNT_LOCK và ACCOUNT_UNLOCK ghi SUCCESS cùng giao dịch, FAILED riêng sau rollback theo D7. Actor, target, UTC, mã lý do, cờ trước/sau và correlation thuộc allowlist. |
| ACCOUNT-3 | Duyệt nguyên văn hai mẫu ở đề xuất. Chỉ gửi đến email đã xác minh của sự kiện. Gửi thật chờ owner xác nhận kênh liên hệ footer công khai hoạt động cho người bị khóa. |
| ACCOUNT-4 | Outbox nguyên tử, claim bằng lease sau commit, giữ nguyên người nhận và giới hạn quyền đọc. Tối đa bốn lần tự động, retry sau 1/5/30 phút chỉ khi chắc chắn SMTP chưa nhận. UNKNOWN chờ đối soát, SENT là relay tiếp nhận. Đối soát thủ công chờ phân công. SMTP lỗi không đảo trạng thái tài khoản. |
| ACCOUNT-5 | Password, Google, GitHub cùng kiểm active/version. Request động tiếp theo thu hồi phiên, mở khóa cần đăng nhập mới. Kiểm quyền lại trong giao dịch ghi nhạy cảm. OAuth fixture cho ACCOUNT, provider thật thuộc AUTH-LIVE. |

[Hai mẫu thư và hồ sơ đề xuất](reviews/ACCOUNT-owner-decisions-proposal.md). Khi duyệt triển khai, owner yêu cầu review, regression, CI, merge và nghiệm thu riêng. AUTH-LIVE, PAY-LIVE và AUDIT PURGE tiếp tục BLOCKED_EXTERNAL.

## Nghiệm thu ACCOUNT ngày 28/11/2026

Owner phê duyệt **05-ACCOUNT — DONE trong phạm vi fixture đã kiểm chứng**. Source đã merge tại `610c816b5bd7f7bf924f80a62cec4eba0f7c59bb`. Hồ sơ closeout đã merge tại `d7bc6e0164e2e07064e2fc12a646da05a1937621`. Owner chấp nhận bằng chứng ACCOUNT-FINAL và ACCOUNT-CLOSEOUT trên source này. Tiến độ chính thức tăng từ 8/19 lên **9/19 DONE**. [PR source #17](https://github.com/tuanank5/cosmetics_shop/pull/17) · [PR closeout #18](https://github.com/tuanank5/cosmetics_shop/pull/18)

| Quyết định | Phạm vi nghiệm thu |
|---|---|
| ACCOUNT-1 | Khóa/mở có lý do, chống replay, từ chối form cũ và xử lý hai thao tác đồng thời. |
| ACCOUNT-2 | Audit SUCCESS cùng transaction đổi trạng thái và tạo outbox. FAILED được ghi riêng sau rollback. |
| ACCOUNT-3 | Hai mẫu thư đã duyệt qua SMTP loopback. Event lưu địa chỉ đã xác minh tại thời điểm thao tác và giữ nguyên người nhận khi retry. |
| ACCOUNT-4 | Outbox V10 dùng lease, tối đa bốn lần gửi tự động. UNKNOWN dừng retry và chờ đối soát. |
| ACCOUNT-5 | Thu hồi phiên, kiểm soát đăng nhập bằng mật khẩu và fixture Google OIDC/GitHub OAuth. |

SMTP production tiếp tục tắt. Gửi thật, xác minh thư đến inbox, OAuth provider thật, manual UAT, tải production và 41 phương thức ngoài gate ACCOUNT đều **NOT RUN**. Đối soát email thủ công giữ **BLOCKED_OWNER** đến khi owner phân công người vận hành. AUTH-LIVE, PAY-LIVE và AUDIT PURGE tiếp tục **BLOCKED_EXTERNAL**. [Đối chiếu closeout](qa/ACCOUNT/closeout/verification.json) · [Kết quả fixture FINAL](qa/ACCOUNT/final-review/review.md)

## RETURN · Quyết định owner ngày 28/11/2026

Baseline `e100a1e1edd32a26b36877572aa2eeac06801c41`. Owner giao 10-RETURN trên fixture. Tiến độ 9/19 DONE. [Hồ sơ đề xuất](reviews/RETURN-owner-decisions-proposal.md)

| Quyết định | Hợp đồng đã duyệt |
|---|---|
| RETURN-1 | Kiểm đúng SKU, nguyên bảo vệ và đủ mọi điều kiện bán lại. Hàng mở, hỏng, chưa xác minh hoặc không đạt được cách ly và ghi lý do. Chờ kiểm chưa phải kết luận cuối. |
| RETURN-2 | Một hồ sơ có nhiều kiện. Chỉ chuyển sang RECEIVED sau khi nhận thực tế lượng dương thuộc yêu cầu. Theo dõi lượng duyệt, nhận, đủ bán, không đủ bán, chờ kiểm, chưa nhận. Mốc bảy ngày áp dụng khi mở yêu cầu. |
| RETURN-3 | ROLE_ADMIN nhận, kiểm và xác nhận, lưu riêng actor/UTC mỗi bước. Cùng Admin được xử lý ca thường. Audit SUCCESS cùng transaction, FAILED sau rollback. Customer đọc theo chủ sở hữu. |
| RETURN-4 | Mỗi kiện có mã đối chiếu vật lý, mỗi thao tác có mã duy nhất. Xác nhận theo đợt, chống ghi trùng theo dòng nhận. Khóa hồ sơ và SKU, kiểm tổng dưới khóa. Chứng từ nhập, tăng tồn đủ bán và audit cùng commit. |
| RETURN-5 | Mọi lượng và nghĩa vụ liên quan phải có kết luận cuối kèm chứng cứ trước đóng. Khi nghĩa vụ tiền còn chờ, giữ hồ sơ mở và cho đọc kết quả kiểm định. Không tự hoàn tiền, trả quota, sửa attempt hay snapshot. Không nhập bù từ trạng thái legacy. |

Quyết định triển khai yêu cầu review source, regression, CI, merge và nghiệm thu riêng. FEFO, quản lý lô và REFUND ngoài phạm vi.

## Nghiệm thu RETURN ngày 29/11/2026

Owner nghiệm thu **10-RETURN — DONE trong phạm vi fixture** cho RETURN-1 đến RETURN-5. Source đã merge tại `16060628d4ed599ab6b4214b9a5a463f0c60352e` qua PR #20. Hồ sơ closeout vào main qua PR #21 tại `fa99f2963d631203b08e50dde3fb4f5329f92212`. Tiến độ chính thức tăng từ 9/19 lên **10/19 DONE**. [Closeout RETURN](reviews/RETURN-ket-qua.md#closeout-sau-merge-pr-20--28112026)

Phạm vi gồm nhận nhiều kiện, kiểm định từng dòng, nhập lại đúng một lần phần đủ bán, kiểm quyền sở hữu và đóng hồ sơ kèm chứng từ fixture. Closeout ghi ba lượt CI đạt, 333 lượt PASS, 0 FAIL và 86 phương thức NOT RUN. Nghiệm thu này dựa trên bằng chứng fixture COD và MoMo mock. UAT thủ công, kiểm kiện vật lý và vận hành production còn ngoài phạm vi. REFUND tiếp tục **BLOCKED_OWNER**. [Bằng chứng QA](qa/RETURN/closeout/verification.json)

## AI-HISTORY · Owner phê duyệt ngày 29/11/2026

- **AI-HISTORY-D8 APPROVED.** Mỗi câu hỏi và câu trả lời có mốc tạo riêng và hết hạn sau 90 ngày. Mọi lần đọc loại tin hết hạn ngay. Xem lại không gia hạn. Worker dọn vật lý trong vòng 24 giờ khi dịch vụ vận hành bình thường, retry theo lô, theo dõi backlog và cảnh báo trễ.
- **AI-HISTORY-D9 APPROVED.** Customer được xóa cuộc của mình. Đánh dấu đang xóa, chặn đọc/ghi ngay, dọn tin và metadata theo lô idempotent trong vòng 24 giờ khi hoạt động bình thường. Biên nhận tối thiểu không chứa nội dung, chặn hồi sinh khi retry hoặc restore. Backup tối đa 30 ngày, chỉ operator được cấp quyền truy cập. Giữ biên nhận bao phủ mọi backup còn phục hồi được. Restore trên namespace cách ly phải đối chiếu biên nhận và hạn từng tin trước khi mở. SLA dọn dữ liệu hoạt động không phải SLA hủy mọi byte trong backup.
- **AI-HISTORY-D10 ngoài phạm vi.** Chỉ lưu và xem lại. Không đưa tin cũ vào prompt, embedding hoặc RAG.

## REFUND · Quyết định owner ngày 29/11/2026

| Mã | Phương án hiện hành | Phạm vi |
|---|---|---|
| REFUND-3 | A. Giữ lượt voucher HÀNG và SHIP đã `CONSUMED` sau khi hoàn tiền. | Release `HELD` và hủy COD chưa thu theo quy tắc hiện hành. |
| REFUND-13 | A+B. Chỉ hoàn toàn phần số thực thu, gồm phí giao thực trả sau voucher SHIP. | Cộng hàng đúng SKU, đủ bán, đã mở hoặc hỏng đã xác nhận kiểm định trong hồ sơ hợp lệ. Chưa đủ toàn đơn thì đổi hàng hoặc hỗ trợ. |
| REFUND-14 | A điều chỉnh, thay thế B. Admin đang hiệu lực có thể lập và xác minh cùng yêu cầu COD. | Chỉ ghi `SUCCEEDED` khi chứng từ độc lập, duy nhất, khớp attempt, người nhận, tiền và trạng thái thực chi cuối. Chưa rõ giữ `PENDING`. |

Nguồn chứng từ do đơn vị vận hành kiểm soát độc lập. Quyền ADMIN hiện hành đủ thực hiện, không có phân hệ kế toán hoặc vai trò xác minh riêng. Giữ tắt xác minh thực chi tới khi hoàn thành nghiệm thu và xác minh nguồn. Dữ liệu giả chỉ dành cho kiểm thử. [Hồ sơ phương án](reviews/REFUND-owner-decisions-proposal.md) · [Báo cáo triển khai](reviews/REFUND-ket-qua.md)

## CORE-01 · Mã hiển thị nghiệp vụ

Theo yêu cầu CORE-01, mỗi loại đối tượng có sequence MariaDB riêng, ngày tạo theo giờ Việt Nam và hậu tố tối thiểu năm chữ số. Đơn mới dùng cột hiển thị hiện hành. Các đối tượng còn lại dùng cột bổ sung, còn khóa và mã tích hợp tiếp tục phục vụ quan hệ hiện có. Khoảng trống khi rollback được chấp nhận. Owner xác nhận giữ D47 và chỉ cập nhật các kênh hiện có. [Mapping, tương thích và phục hồi](reviews/CORE-01-ma-nghiep-vu.md)

## ADMIN-PLUS · 30/11/2026

Theo yêu cầu ADMIN-PLUS, owner mở rộng D47 cho phép email khuyến mãi qua kênh bật riêng, chỉ tới Customer hoạt động đã xác minh và chủ động đăng ký. Hủy quảng cáo độc lập với thư giao dịch và hộp thư trong website. Quyền đổi trạng thái tài khoản giới hạn ở đích Customer. Admin vận hành backup cần allowlist phía server. Quyền tải bản sao, retention vận hành và khôi phục production còn chờ quyết định.

## INVENTORY-UI-01

Form tạo và sửa biến thể bỏ hai trường nhập mã lô và hạn sử dụng minh họa. Dữ liệu cũ tiếp tục được lưu trên SKU và hiển thị để tham khảo tại danh sách SKU quản trị và trang chi tiết sản phẩm. SKU mới để trống hai cột. Tồn và giữ hàng tiếp tục theo SKU theo D13 và D23. [Kết quả kiểm chứng](reviews/INVENTORY-UI-01-an-lo-minh-hoa.md)

## RETURN · Phạm vi mới ngày 02/12/2026

Theo prompt 01, hồ sơ mới phân biệt đổi hàng thực tế và trả toàn bộ. Admin điều chỉnh kho bằng lệnh riêng có audit; xác nhận kiện của hồ sơ mới không tự nhập kho. RETURN-4 tiếp tục áp dụng với hồ sơ V11 đã tạo trước V21. Hồ sơ đổi hàng không cung cấp lượng đối chiếu cho sổ hoàn. Trả toàn bộ cần đối chiếu đủ hàng và chứng từ của giao dịch thực thu. Video mở hộp là bằng chứng ưu tiên, khách có thể gửi yêu cầu khi thiếu video.

## REFUND · Báo cáo dòng tiền ngày 02/12/2026

Khoản thu theo ngày ghi nhận thanh toán; khoản hoàn thành công có chứng từ theo ngày thực chi. Cùng một giao dịch vẫn có doanh thu gốc khi đổi trạng thái sang REFUND_PENDING hoặc REFUNDED. Dòng tiền tổng hợp theo ngày Việt Nam; loại chứng từ mock. Đơn đã hủy/hết hạn vẫn có thể có tiền thực nhận được xác minh. Doanh số SKU và giá trị đơn bình quân tiếp tục dùng tập đơn đủ điều kiện theo định nghĩa vận hành. Sổ V12–V13 và luồng xác minh độc lập được giữ nguyên.

## 04-AI · Provider và chỉ mục tư vấn

Theo prompt 04, OpenAI Responses API thay Ollama làm provider mặc định khi bật AI. Ollama vẫn khả dụng khi chọn rõ để chạy fixture cũ. Thiếu key dùng FAQ/catalog. D20 và D30 được mở rộng cho phép chỉ mục MariaDB native tùy chọn, lịch sử trò chuyện vẫn ngoài nguồn embedding. Admin nạp thay đổi bằng thao tác reindex có audit.

## AI-KNOWLEDGE-BULK-01 · Duyệt kiến thức hàng loạt · 03/12/2026

Theo task của owner, chỉ làm việc trong repository root hiện tại theo AGENTS.md. Giữ cấm worktree, clone, reset, clean và sao chép mã nguồn. Phê duyệt kiến thức cần Admin đánh dấu đối chiếu riêng từng trường và xác nhận lô trên trang kế tiếp; CSV chỉ tạo DRAFT. Mỗi lô tối đa 50 trường trên trang hiện tại. Thiếu nguồn, nội dung ghi chưa kiểm chứng, lựa chọn đã đổi hoặc nhiều bản nháp cùng sản phẩm/trường trong một lô duyệt đều bị chặn. Một bản nháp được chọn có thể thay thế bằng chứng APPROVED cũ của đúng trường đó, giữ lịch sử SUPERSEDED.

Audit SUCCESS cùng giao dịch; FAILED sau rollback theo cơ chế D7 hiện có. Snapshot so cả nội dung, nguồn, trạng thái và bằng chứng APPROVED trước đó, kết hợp khóa sản phẩm theo thứ tự và cập nhật có điều kiện. Mỗi sản phẩm thay đổi chỉ tăng phiên bản hàng đợi một lần trong giao dịch. Giữ worker và V27. Kiểm thử ghi dùng schema QA riêng; không duyệt hoặc ghi dữ liệu vào `beautyshop_demo_20261202`. [Triển khai và giới hạn](reviews/AI-KNOWLEDGE-BULK-01-duyet-kien-thuc-hang-loat.md).

## AI-KNOWLEDGE-UX-01 · Xác nhận đối chiếu hàng loạt · 03/12/2026

Owner duyệt qua prompt AI-KNOWLEDGE-UX-01 việc bổ sung xác nhận đối chiếu nguồn cho danh sách đã chọn, thay yêu cầu chỉ đánh dấu riêng từng trường của BULK-01. Chọn tất cả chỉ chọn tối đa 50 bản nháp trên trang. Admin xem toàn bộ nội dung, nguồn và số lượng, đánh dấu cam kết đã thực sự kiểm tra rồi mới đánh dấu kiểm chứng. Nếu danh sách có trường bị chặn hoặc ô kiểm chứng bị vô hiệu hóa, cần bỏ chọn hoặc xử lý trước khi xác nhận cả danh sách. Vẫn cho phép kiểm chứng riêng từng trường; bỏ chọn xóa dấu kiểm chứng. REJECT không yêu cầu kiểm chứng. Giữ nguyên backend và trang xác nhận cuối trước khi ghi. [Kết quả và giới hạn QA](reviews/AI-KNOWLEDGE-UX-01-chon-hang-loat-bo-loc.md).

## BEAUTYSHOP-TIME-02 · Giờ hiển thị trên website

Owner xác nhận ngày 03/12/2026 rằng website dùng Asia/Ho_Chi_Minh cho các thời điểm tuyệt đối và các cột đã xác minh có hợp đồng UTC. Ngày lịch, giờ địa phương và dữ liệu cũ chưa rõ nguồn giữ giá trị đồng hồ gốc. Quy ước ghi MariaDB, thời hạn nghiệp vụ và lịch chạy job theo main V33. V34 thử nghiệm chỉ thuộc các fixture của PR cũ. Với database đã chạy V34, giữ riêng và dùng bản sao lưu trước V34 hoặc đối soát theo nguồn trước khi chuyển phiên bản ứng dụng.

## BEAUTYSHOP-MASTER-UPGRADE · 03/12/2026

Theo prompt master audit của owner: mở rộng kiểm chứng và chức năng trong repository hiện tại, commit theo phase, không push/merge; Backup/Restore hoàn toàn loại trừ. CLI nhập kiến thức chỉ dùng quyền operator DB và mã Admin hoạt động, preview mặc định, `--apply` lưu DRAFT qua validation hiện hành. Không suy trạng thái APPROVED từ CSV `verified`, không tự gọi AI live, không đổi chính sách giá/voucher/hoàn tiền. [Báo cáo và bằng chứng](reviews/BEAUTYSHOP-MASTER-UPGRADE.md).

Hợp đồng UPDATE triển khai theo phạm vi owner giao: mẫu `UPDATE_SKU` riêng, mã SP/SKU và phiên bản cố định, chỉ đổi tên biến thể/giá/tồn/trạng thái, không UPSERT hoặc sửa snapshot. Biên nhận cùng transaction chống xác nhận lặp. Vận chuyển vẫn thủ công, bổ sung metadata và lịch sử trong V34; không đổi phí hoặc tự xác nhận từ provider. Chính sách cửa hàng chưa được duyệt vẫn DRAFT/preview theo cấu hình hiện hành, không chuyển thành chính thức.
