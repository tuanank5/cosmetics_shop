# 13-AI-HISTORY · Đề xuất để owner quyết định

**Bản đề xuất trước phê duyệt.** Owner đã chốt phạm vi D8–D9 ngày 29/11/2026. Các thông số đề xuất bổ sung trong tài liệu này chỉ trở thành chính sách khi có trong [quyết định chính thức](../DECISIONS.md). Baseline `4d56db36a42e39973304528ca9bd6c598b8f6137`. D46 đã xác định mục đích xem lại và D48 đã chọn MongoDB. Ở đây **AI-HISTORY-8 và AI-HISTORY-9** là mục 8 và 9 trong bảng quyết định mở. Các ID D08, D09 và D10 trong nhật ký hiện hành thuộc nghiệp vụ thanh toán/giao hàng. [Nhật ký](../DECISIONS.md) · [Bảng quyết định mở](BEAUTYSHOP_CHANGE_IMPACT_ANALYSIS.md)

## AI-HISTORY-8 · PROPOSED · Giữ từng tin 90 ngày

Customer được xem câu hỏi hợp lệ và câu trả lời văn bản đã hiển thị trong tối đa **90 × 24 giờ từ thời điểm tạo của chính tin đó**. Đề xuất thông báo ngay tại form trước lần lưu đầu và trên trang lịch sử. Lấy thời gian UTC phía server. Lấy mốc câu hỏi khi nhận lần đầu, mốc trả lời khi hoàn tất lần đầu. Lưu cả hai mốc bất biến qua retry. Xem, trả lời thêm, sửa metadata và restore đều không gia hạn.

- Tại `now >= expiresAt` loại riêng phần nội dung hết hạn ngay ở truy vấn/DTO danh sách, chi tiết, phân trang và trả lời replay. Nếu câu hỏi hết hạn trước câu trả lời, chỉ phần trả lời còn hạn được xem. Khi hết cả hai thì ẩn cả lượt. Ẩn cuộc rỗng. Trang lịch sử không xuất preview đã hết hạn qua HTML, cache hoặc thông báo.
- Đề nghị dọn vật lý theo lô tối đa 100 lượt/lần và mục tiêu trong 24 giờ sau hết hạn khi hệ thống hoạt động. Worker dùng điều kiện hết hạn trên từng trường và xóa cả bản tạm đang chờ công bố. Retry cùng lô an toàn. Có số lượng tồn đọng, tuổi bản ghi quá hạn lâu nhất và cảnh báo khi vượt mục tiêu. Owner cần chốt SLA dọn khi có sự cố.
- Dữ liệu lưu đề xuất chỉ gồm văn bản đã qua guard, vai trò tin, thời gian và định danh kỹ thuật. Guest vẫn tư vấn bình thường. Không đưa OTP, token, email, địa chỉ, credential, session ID, prompt nội bộ hay vector vào kho. Guard theo mẫu vẫn có thể bỏ sót PII trong văn bản tự do. Customer cần được thông báo giới hạn này.

## AI-HISTORY-9 · PROPOSED · Xóa cả cuộc theo yêu cầu Customer

Đề nghị có hành động **Xóa cuộc trò chuyện** với xác nhận và CSRF. Principal phải là Customer còn hiệu lực. Khi đổi trạng thái bền vững sang `DELETING`, trang danh sách, chi tiết, tải trang tiếp và ghi mới đều mất quyền truy cập vào cuộc. Customer được thông báo đã tiếp nhận xóa. Worker dọn theo lô rồi xóa metadata. Thành công về ẩn dữ liệu và hoàn tất xóa vật lý là hai mốc riêng. Với cuộc của người khác hoặc không tồn tại, trả cùng phản hồi 404. Không cho Admin đọc nội dung qua UI/API.

Đề nghị lưu một **biên nhận xóa tối thiểu** trong nhật ký chống phục hồi ngược, tách quyền và vòng đời khỏi bản snapshot nội dung. Chỉ gồm định danh chủ/cuộc dạng bảo vệ, thế hệ, mốc xóa và ID thao tác. Ghi ý định xóa bền vững trước khi xác nhận với Customer. Nếu ghi biên nhận thành công rồi tiến trình dừng, khôi phục phải hoàn tất việc đánh dấu. Nếu một thành phần không sẵn sàng, chưa báo đã hoàn tất; giữ chặn khi đã đánh dấu và cho phép gửi lại cùng thao tác. Không tái dùng ID cuộc đã xóa. Nhật ký này cũng là dữ liệu cần hạn chế truy cập.

## Bản sao lưu và khôi phục · Điều kiện đi kèm mục 8–9

| Nội dung owner cần chốt | Phương án đề nghị |
|---|---|
| Thời hạn bản sao | Bản sao mã hóa giữ tối đa **30 ngày kể từ lúc tạo bản sao**, gồm replica lưu trữ, export và bản phục hồi tạm. Xóa bản tạm ngay sau đối chiếu. Mốc 30 ngày là đề xuất mới. Tin có thể còn trong archive bất biến sau khi đã hết hạn hoặc xóa trên ứng dụng. Customer cần được biết ngoại lệ này. Nếu owner yêu cầu xóa mọi byte ngay cả trong archive, phải duyệt giải pháp khóa mã hóa/hủy khóa hoặc loại nội dung khỏi backup trước khi mở lưu. |
| Quyền | Tài khoản ứng dụng chỉ truy cập các collection cần thiết. Worker dọn dùng quyền tối thiểu, tài khoản backup/restore riêng. Người vận hành do owner chỉ định, quyền có thời hạn, mã hóa truyền/lưu, quản lý khóa độc lập và audit truy cập theo metadata. Role Admin web không cấp quyền đọc archive. |
| Chống hồi sinh | Đề nghị giữ biên nhận ít nhất **45 ngày** và lâu hơn nếu còn bất kỳ bản sao, tác vụ trễ hoặc cửa sổ phục hồi nào có thể đưa dữ liệu cũ trở lại. Chỉ dọn biên nhận khi đối chiếu được toàn bộ bản sao liên quan đã hết vòng đời. Không ghi biên nhận xóa bên trong nguồn backup duy nhất của chính nó. |
| Trước khi mở namespace phục hồi | Khôi phục cách ly, khóa đọc/ghi và worker. Kiểm SHA/manifest/index, mốc SQL–Mongo và ánh xạ `maNguoiDung` không tái sử dụng. Áp biên nhận xóa mới nhất, lọc theo đồng hồ hiện tại, dọn dữ liệu hết hạn, xử lý lượt ghi dở và soát owner mồ côi. Diễn tập xóa sau snapshot rồi restore snapshot cũ. Thiếu nhật ký đầy đủ hoặc mốc đối soát thì giữ namespace cách ly. |

**AI-HISTORY-10** thuộc quyết định riêng. Phạm vi dự kiến chỉ xem lại. Trang xem đọc dữ liệu riêng của Customer; DTO gửi Ollama vẫn chỉ dùng câu hỏi hiện tại và nguồn công khai đã duyệt.

Owner có thể duyệt, sửa hoặc hoãn riêng từng mục. Khi có quyết định thực tế, ghi người duyệt, ngày, phạm vi, thời hạn archive, SLA dọn và quyền vận hành vào `docs/DECISIONS.md` trước khi nối đường ghi. Tiến độ dự án **9/19 DONE**. [Thiết kế và điểm nối source](AI-HISTORY-ket-qua.md) · [Kế hoạch kiểm thử](../qa/AI-HISTORY/test-plan.md)
