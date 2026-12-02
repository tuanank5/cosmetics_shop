# Tư vấn catalog và FAQ

## OpenAI

Ứng dụng mặc định bật AI với provider `openai`. Đặt `OPENAI_API_KEY` trong môi trường tiến trình Java hoặc Compose. Local dùng JDK 21, cấu hình DB dev rồi chạy `mvn spring-boot:run`. Docker team dùng `docker compose --env-file .env.team -f compose.team.yml up -d --build app`. Với stack local, chạy `docker compose -f docker-compose.yml -f compose.app.yml up -d --build app`.

Các giá trị mặc định là `OPENAI_CHAT_MODEL=gpt-6-luna`, `OPENAI_EMBEDDING_MODEL=text-embedding-3-small`, `OPENAI_EMBEDDING_DIMENSIONS=1536` và `OPENAI_MAX_OUTPUT_TOKENS=800`. Cấu hình cũ `OPENAI_MODEL` vẫn dùng được. Schema hiện hỗ trợ 1536 chiều. Dùng `AI_ENABLED=false` để tắt. Khi thiếu khóa hoặc có lỗi provider, website vẫn phục vụ catalog và tra cứu FAQ.

Admin mở `/admin/ai` và nạp lại sau khi duyệt nguồn. V24 lưu vector JSON cho MariaDB 11.4, tìm theo cosine trong ứng dụng. Đặt `AI_NATIVE_VECTOR=true` để dùng VECTOR(1536) trên MariaDB từ 11.7.1. Flyway của native vector áp V22 rồi V25 bằng journal `lich_su_vector`. V25 bỏ ba cột metadata suy ra từ mã đoạn trong chỉ mục native. Khi nâng cấp native vector, dừng các phiên bản ứng dụng cũ đang ghi cùng chỉ mục trước khi khởi động bản mới. Khôi phục bản sao chỉ mục trước V25 nếu cần quay lại writer cũ. Khi đổi chế độ lưu trữ hoặc model, nạp lại trong Admin. Mỗi lần nạp chỉ gửi các đoạn mới, đổi nội dung hoặc sai model/kích thước. Giá và tồn lấy từ MariaDB mỗi lượt tư vấn. Các lượt hỏi không gửi lịch sử cá nhân tới provider.

Sau OPENAI-04, nạp lại một lần để tạo vector cho văn bản sản phẩm mới, gồm thương hiệu, danh mục và loại da đã công bố. Trong thời gian chờ, chatbot vẫn đối chiếu catalog hiện hành. Điểm cosine xếp thứ tự ứng viên có bằng chứng. Loại da, công dụng ở cấp danh mục và ngân sách kiểm tra tại máy chủ trước khi chọn tối đa ba sản phẩm. Các câu hỏi về điều trị và công dụng chưa có dữ liệu sẽ được từ chối hoặc báo thiếu nguồn. [Kiểm chứng OPENAI-04](../qa/OPENAI-04/REPORT.md)

## Bật RAG trên máy có Ollama

```powershell
ollama pull qwen2.5:3b
ollama pull bge-m3
$env:AI_ENABLED = 'true'
$env:AI_PROVIDER = 'ollama'
$env:OLLAMA_BASE_URL = 'http://localhost:11434'
$env:OLLAMA_CHAT_MODEL = 'qwen2.5:3b'
$env:OLLAMA_EMBED_MODEL = 'bge-m3'
.\scripts\p00.ps1 -Task run
```

Khởi động Ollama trước khi nạp dữ liệu. Từ phiên Admin, mở `/admin/ai` và chọn **Nạp lại FAQ và catalog**. Khi số đoạn đã lập chỉ mục lớn hơn 0, thử câu hỏi có tên sản phẩm hoặc chủ đề FAQ, rồi một câu nằm ngoài nguồn. Với Ollama, chỉ mục nằm trong RAM. Nạp lại sau khi restart hoặc sau khi nguồn đã được kiểm tra và cập nhật. Khi thiếu tài nguyên hoặc provider lỗi, dùng FAQ. COD chạy độc lập với Ollama.

## Nguồn và cách kiểm chứng

- FAQ lấy từ `bai_viet_faq` đang hoạt động, có URL nội bộ đã cho phép. Với nguồn ngoài, cấu hình `app.ai.trusted-faq-urls` bằng danh sách URL HTTPS chính xác, phân cách bằng dấu phẩy, sau khi đã duyệt nội dung. Mặc định danh sách ngoài rỗng. Link có userinfo, query hoặc fragment bị loại. Admin kiểm tra nội dung, URL và `ngay_cap_nhat` trước khi nạp. Bộ lọc kiểm cả tiêu đề và nội dung trước khi tìm FAQ hoặc chia đoạn để gửi embedding.
- Nguồn sản phẩm gồm tên, thương hiệu và danh mục từ catalog công khai. Các mô tả và thành phần chưa có nguồn kiểm chứng bị loại khỏi chỉ mục. Khi nhắc sản phẩm, ứng dụng đọc lại giá, tồn và URL của SKU trực tiếp từ MariaDB.
- Đối với Ollama, Spring AI 1.1.8 tạo embedding và tìm đoạn tương tự bằng `SimpleVectorStore`. Ứng dụng kiểm tra nguồn còn công khai và khớp chủ đề. Model chọn một đoạn nguồn có thể trả lời. Ứng dụng hiển thị đoạn và liên kết đã duyệt. Kết quả ngoài danh sách nguồn hoặc thiếu ngữ cảnh trả “Chưa đủ thông tin”.
- `POST /chat` dùng CSRF, tối đa 500 ký tự, 6 câu/phút mỗi phiên và 30 câu/phút mỗi tiến trình. Thời gian chờ AI cho một câu tối đa 12 giây. Ứng dụng escape đầu ra, chặn mẫu dữ liệu cá nhân phổ biến và các yêu cầu chẩn đoán trước lúc gọi model. Model không có quyền truy cập phiên, đặt đơn, ghi DB hoặc gọi công cụ.
- `POST /admin/ai/reindex` chỉ Admin và yêu cầu CSRF. Tác vụ nạp tối đa 30 giây mỗi lần. Nếu lỗi, ứng dụng giữ chỉ mục trước đó và kiểm tra lại nguồn trước khi trích dẫn.
- Trên `/admin/ai`, thống kê tính từ khi tiến trình khởi động. Mỗi POST /chat kết thúc có một kết quả. Trả được FAQ sau lỗi AI vẫn là một phản hồi người dùng thành công. Từng lượt HTTP embedding truy vấn, embedding index và chat có kết quả và độ trễ riêng. Deadline 12/30 giây của worker và timeout HTTP có thể xảy ra ở hai thời điểm khác nhau. “Phản hồi HTTP gần nhất” chỉ cập nhật khi quan sát được phản hồi từ provider. Audit `AI_REINDEX` dùng target logic `AI_INDEX/1`, ghi số đoạn trước/sau và công bố chỉ mục sau commit.

[Spring AI 1.1.8](https://spring.io/blog/2026/06/12/spring-ai-1-1-8-1-0-9-avaialble-now/) · [Ollama Chat](https://docs.spring.io/spring-ai/reference/api/chat/ollama-chat.html) · [Ollama Embeddings](https://docs.spring.io/spring-ai/reference/api/embeddings/ollama-embeddings.html)
