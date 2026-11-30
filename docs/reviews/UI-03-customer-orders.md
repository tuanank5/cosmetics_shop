# UI-03 · Đơn hàng của khách hàng

Form và bảng dùng chung lớp admin-panel và admin-table-scroll. admin.css nạp sau stylesheet storefront và đặt nền trắng, trong khi chữ kế thừa theme khách hàng. order/list.html thêm phạm vi customer-orders cho /orders. reference-pages.css đặt nền charcoal, viền, màu chữ, tiêu đề bảng, focus và vùng nhấn checkbox riêng trong phạm vi này. Các trường GET, bộ lọc, liên kết chi tiết, mã đơn, giờ Việt Nam và tiền tệ dùng hợp đồng hiện hành.

WebKit kiểm tra màu nền thực trên bốn kích thước. MockMvc mở /orders và kiểm tra tìm kiếm không có kết quả bằng tài khoản khách.

[Bằng chứng QA và kết quả chung](../qa/UI-05/results.md)
