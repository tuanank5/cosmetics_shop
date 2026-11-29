# BACKUP · Xác minh bản sao tổng hợp

**IN_PROGRESS** cho công cụ fixture trên `feat/upgrade-batch`. Quản lý và tải bản sao thật vẫn **BLOCKED_OWNER**.

`BanSaoFixture_Manifest` lập và kiểm lại manifest từ dump MariaDB, BSON, metadata index và ảnh SKU. Manifest ghi Git tree, phiên bản Flyway, mốc UTC, namespace MongoDB, byte và SHA-256 của từng thành phần. Bộ kiểm từ chối bản thiếu hoặc dư thành phần, file sai hash, thiếu metadata và ảnh ngoài phạm vi. Manifest cần được lấy từ nguồn tin cậy để đối chiếu.

Diễn tập dùng MariaDB V14 với đơn COD tổng hợp, attempt `PAID`, refund `PENDING`, voucher `CONSUMED` và một SKU có ảnh. Hai tiến trình MongoDB riêng dùng dữ liệu tổng hợp cho `danh_gia`, `cuoc_tu_van` và `luot_tu_van`. SQL khôi phục vào schema mới, MongoDB khôi phục vào tiến trình đích, ảnh khôi phục vào thư mục khác. Ca đối chiếu đọc lại dữ liệu đơn, chủ, tồn, metadata index và byte ảnh.

JDK 21. Maven mặc định 278 PASS, 0 FAIL, 175 SKIP; đóng gói thành công. Suite BACKUP có 5 PASS, 0 FAIL, 0 SKIP, gồm một phép restore đa store. [Kết quả QA](../qa/BACKUP/verification.json)

## Cần duyệt trong đợt nghiệm thu chung

- Xác định Admin được tạo, xác minh và tải, nơi lưu bản sao, quota, thời hạn giữ và quyền vận hành đích khôi phục.
- Duyệt cách dừng ghi và đối soát dữ liệu qua SQL, MongoDB, ảnh, callback thanh toán và nguồn chứng từ ngoài ứng dụng. Ký và lưu manifest riêng.
- Khi bật AI-HISTORY, xác minh ledger xóa độc lập đầy đủ đến thời điểm chuyển đích, kiểm UUID, TTL và các biên nhận đã xác nhận. Diễn tập đối chiếu với SQL owner theo [runbook](../deployment/ai-history-restore.md).

Chưa có màn hình tạo hoặc tải bản sao, và restore web ở ngoài phạm vi. Chưa chạy trường hợp đĩa đầy, restart tác vụ, quyền tải, chứng từ thực chi hoặc ledger xóa thật.

[Kế hoạch thử](../qa/BACKUP/test-plan.md) · [Bằng chứng](../qa/BACKUP/)
