# Xuất Excel quản trị

Admin dùng nút **Xuất Excel** để tải toàn bộ kết quả của bộ lọc hiện hành, hoặc **Xuất tất cả** để bỏ bộ lọc. Trang đang xem không giới hạn dữ liệu xuất. Các endpoint dưới `/admin/exports/{module}.xlsx` yêu cầu ROLE_ADMIN ở HTTP và service; Customer/Guest không được tải bằng URL trực tiếp.

Các module: `orders`, `products`, `payments`, `revenue`, `users`, `vouchers`, `returns`, `refunds`, `inventory`, `reviews`, `knowledge`, `rag`, `analytics`. Trong chi tiết đơn/hoàn tiền, export lọc theo đơn đó; tại trang SKU lọc theo sản phẩm đó. Nút tất cả vẫn xuất toàn module. Kiến thức mặc định giữ DRAFT như trang quản trị; RAG giữ bộ lọc job riêng. Analytics chỉ xuất tổng hợp trong retention 30 ngày, không xuất consent/session/account ID, nội dung tìm kiếm hoặc chat.

Mỗi tệp có sheet Thông tin với thời điểm Việt Nam, tên trường lọc cùng mã băm đối chiếu (không chép nội dung tìm kiếm có thể chứa email hoặc dữ liệu riêng tư), phạm vi và mã audit. Đơn hàng có sheet tổng hợp và SKU snapshot. Mã giữ kiểu text; tiền định dạng VND. Thời điểm UTC chuyển Asia/Ho_Chi_Minh; ngày tạo tài khoản legacy giữ hợp đồng giờ nguồn. Không xuất email, số điện thoại, địa chỉ, password hash, token, mã gateway request hoặc chứng từ riêng tư. Đánh giá đọc từ MongoDB, chỉ xuất metadata sao/trạng thái, không có transaction snapshot chung với MariaDB.

Doanh thu có ba sheet: giá trị đặt theo trạng thái (chưa phải tiền đã thu), doanh thu vận hành từ đơn PAID đủ điều kiện (loại hủy/hết hạn/chờ thu/MOCK), và dòng tiền đã xác minh theo ngày thu/ngày hoàn thực tế. Theo quyết định REFUND hiện hành, dòng tiền vẫn cần thể hiện tiền thật đã xác minh ở đơn hủy/chờ đối soát; không cộng khoản đó thành doanh thu bán. PENDING refund là nghĩa vụ chờ, không phải hoàn thực chi. MOCK không cộng vào dòng tiền hay doanh thu vận hành của export.

Tối đa 10.000 dòng dữ liệu trên toàn tệp, hai tác vụ đồng thời trong một instance và 20 MB dữ liệu XLSX nén. Vượt số dòng trả HTTP 422, cần thu hẹp bộ lọc; không trả file bị cắt. SXSSFWorkbook giữ cửa sổ 100 dòng, spill file trong `runtime-private/exports/`, dọn khi đóng workbook. Các projection SQL giới hạn MAX+1 trước khi tạo tệp. Báo cáo lớn hơn cần chia bằng bộ lọc hợp lệ.

Audit ghi REPORT_EXPORT, loại báo cáo, actor, thời điểm, số dòng, correlation và hash bộ lọc; không lưu nội dung hoặc PII của bộ lọc vào audit. SUCCESS cùng transaction tạo báo cáo; lỗi rollback ghi FAILED theo D7. Audit thành công xác nhận server tạo tệp, không chứng minh trình duyệt đã lưu file hoàn tất. Xuất XLSX không phải hợp đồng nhập/cập nhật catalog.
