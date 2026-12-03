# Nhập kiến thức từ CSV bằng CLI

Sau khi build, chạy từ root dự án với Java 21. Cấu hình `DB_URL` (MariaDB loopback, schema rõ ràng, không chứa query hay credentials), `DB_USER`, `DB_PASSWORD` qua môi trường. Database phải đã chạy đủ migration; command chỉ validate và không tự migrate. Mã Admin phải là tài khoản ADMIN đang hoạt động trong database đó. Quyền truy cập DB của operator là điều kiện vận hành CLI; không dùng command này như API công khai.

Xem trước, chưa ghi:

```powershell
java -jar target/beautyshop-0.0.1-SNAPSHOT.jar --knowledge-import=docs/qa/DATA-AI-02/data-ai-01-review.csv --admin-id=123
```

Chỉ sau khi đối chiếu đúng schema/SKU và preview không lỗi, thêm `--apply` để lưu DRAFT:

```powershell
java -jar target/beautyshop-0.0.1-SNAPSHOT.jar --knowledge-import=docs/qa/DATA-AI-02/data-ai-01-review.csv --admin-id=123 --apply
```

Thay `123` bằng Admin thực tế. Không đặt mật khẩu, token hoặc khóa AI vào tham số command. Tệp phải ở trong project sau khi resolve symlink, UTF-8 (BOM tùy chọn), RFC4180, tối đa 256 KiB/200 dòng và đúng header của `product-knowledge-template.csv`. Dữ liệu research có header khác cần đối chiếu/chuyển về mẫu đã duyệt; không dùng cột `verified` để tự phê duyệt.

Mã thoát 0 là preview hoặc lưu DRAFT thành công. Mã 2 là validation/quyền/database thất bại; không coi là import thành công. Không có HTTP server, scheduler hay OpenAI client được khởi tạo. Import lại cùng SKU/trường/nội dung/nguồn không tạo bản ghi trùng. Giá và tồn không được nhập từ CSV kiến thức. Duyệt nguồn vẫn thực hiện bởi Admin tại `/admin/ai/knowledge`; chỉ APPROVED mới được dùng cho bằng chứng chuyên sâu và xếp lịch embedding. Không thay đổi database demo trong quá trình QA.
