# CORE-01 · Mã nghiệp vụ cho tám loại đối tượng

Base `main@63f5888`, head `feat/core-01-business-codes@62ee7fe`. Một commit gồm 57 đường dẫn theo manifest. File chi tiết đơn khách hàng chỉ lấy hai hunk hiển thị mã. V15 và V16 bổ sung sequence/trigger cấp mã theo ngày Việt Nam và giữ giá trị tra cứu của đơn cũ.

Trên MariaDB QA riêng, Flyway đi từ V14 qua V15 đến V16 và validate thành công. Bài cấp mã qua ngày, rollback, nhiều kết nối và tra cứu mã cũ đạt. Checksum Flyway lần lượt là 1961304180 cho V15 và -1617065937 cho V16. Maven test đạt 281 PASS, 176 SKIPPED. Package thành công.

Review tập trung vào thứ tự migration, quyền tạo routine/trigger/sequence và các đường tra cứu mã cũ. Nếu nâng cấp gặp lỗi, dừng rollout, kiểm kê object và đối chiếu lịch sử Flyway trước khi phục hồi vào đích riêng. Deploy cần quy trình sao lưu và nghiệm thu vận hành. ADMIN-PLUS phụ thuộc commit này cho V17.
