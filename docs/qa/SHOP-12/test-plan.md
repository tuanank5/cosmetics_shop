# SHOP-12 · Kế hoạch kiểm thử

Chạy trên checkout `feat/upgrade-batch` với JDK 21. Dùng MariaDB mới trên loopback, Flyway và Hibernate validate. Chạy WebKit ở kích thước 390 × 844, tắt JavaScript. Dùng fixture tổng hợp, chặn request ngoài loopback trong trình duyệt.

| Phạm vi | Cách kiểm |
|---|---|
| Cờ/dev/prod | Controller và Footer advice cùng tắt mặc định, cùng bật trên dev khi được cấu hình, cùng tắt khi có profile prod |
| Tám trang và FAQ | Đi bằng bàn phím từ Footer đến từng đích, kiểm tiêu đề, logo và khung Maps |
| Đầu vào và output | Từ khóa giới hạn 160 ký tự, nhóm hợp lệ, HTML được escape, trang chưa có trả 404 |
| Tiền và liên hệ | Hiển thị mức hiện hành từ chính sách phí, thông báo rõ khi chưa cấu hình liên hệ |
| FAQ trực tiếp | Tìm bỏ dấu, gộp khoảng trắng, lọc theo nhóm, loại bài tắt và URL chưa duyệt |
| Hồi quy AI | Sửa một dòng fixture ở nguồn chuẩn rồi kiểm bản mới ở FAQ và `/chat`. Kiểm lại bộ RAG/reindex với provider HTTP giả lập |
| Bảo mật | `noindex`, `no-store`, POST thiếu CSRF bị chặn, không có thao tác ghi, link tài khoản yêu cầu đăng nhập |
| Chạy bản phát hành thật | **BLOCKED_OWNER** cho nội dung và kênh liên hệ; **NOT RUN** cho owner UAT, pin thật và reindex nguồn công bố |

Chạy `.\docs\qa\SHOP-12\run-fixture.ps1` từ checkout khi `JAVA_HOME` trỏ đến JDK 21. Script dùng Maven cache, fixture MariaDB của ACCOUNT và bộ WebKit của REFUND. Truyền `-MavenRepo`, `-PlaywrightCore` và `-PlaywrightBrowsers` nếu lưu các công cụ ở vị trí khác.
