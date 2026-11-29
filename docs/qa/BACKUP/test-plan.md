# BACKUP · Kiểm thử trên dữ liệu tổng hợp

Chạy bằng JDK 21, MariaDB 12.2 và MongoDB 6.0 có Database Tools trên PATH. Từ checkout, chạy `.\docs\qa\BACKUP\run-fixture.ps1` để dựng MariaDB riêng, nạp Flyway và tạo nguồn/đích MongoDB trên loopback. Restore SQL vào schema mới trong MariaDB fixture, BSON vào một tiến trình MongoDB thứ hai và ảnh vào thư mục khác.

| Kiểm thử | Kết quả cần có |
|---|---|
| Manifest | Có revision, Flyway, UTC, namespace, số byte, SHA-256 và metadata index cho review, cuộc và lượt tư vấn |
| Bản sao bị sửa | Từ chối ảnh khác hash kể cả giữ nguyên kích thước. Từ chối thiếu BSON, thừa thành phần, thiếu metadata index và tên ảnh ra ngoài thư mục |
| SQL và sở hữu | Sau restore, ID chủ BSON khớp chủ MariaDB, SKU giữ tồn và đường dẫn ảnh, Flyway V14, trạng thái đơn/attempt/refund và lượt voucher giữ đúng như fixture |
| BSON và ảnh | So tài liệu và index ở đích với nguồn trên cả ba collection. So byte ảnh ở thư mục đích |
| Điều kiện phát hành | Quyền Admin, nguồn ledger xóa lịch sử, fencing nhiều store, audit và phân phối bản sao thật chờ duyệt/kiểm riêng |

Runner chỉ dùng dữ liệu tổng hợp. Bản dump và manifest đầy đủ ở thư mục fixture trong `target/`. Chỉ lưu log tổng hợp trong tài liệu QA.
