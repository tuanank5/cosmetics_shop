# UPDATE SKU và vận chuyển thủ công

## Cập nhật Excel

Admin mở `/admin/catalog/products/update`, tải mẫu hiện tại (có thể giới hạn bằng mã SP), sửa rồi xem trước. Đây là hợp đồng UPDATE riêng, không nhận workbook CREATE hoặc file export báo cáo. Các mã SP/SKU phải khớp chính xác MariaDB, không tự tạo hoặc xóa biến thể.

Sheet bắt buộc `UPDATE_SKU`: `product_code, sku, variant_name, price_vnd, on_hand, active, version`. Có thể kèm `INSTRUCTIONS`. Chỉ sửa tên biến thể, giá nguyên VND, tồn thực tế và active. Giữ mã SP, SKU, version; giá tối đa 15 chữ số và tồn không thấp hơn lượng giữ. Nội dung sản phẩm cha, ảnh, mã lô/hạn sử dụng và snapshot đơn không thuộc hợp đồng UPDATE này; tiếp tục dùng form quản trị hiện hành.

Tối đa 300 SKU/2 MiB, chỉ giá trị tĩnh, không macro, công thức hoặc liên kết ngoài. Mẫu dùng kiểu text cho mã và hash phiên bản. Preview chỉ đọc, hiển thị cũ/mới/lỗi từng dòng và hết hạn sau 15 phút. Giá/kho/giữ hàng hoặc nội dung SKU đổi sau tải mẫu hay sau preview sẽ chặn ghi và yêu cầu tải lại. SKU còn nghĩa vụ được chặn ngừng bán theo BR21.

Xác nhận khóa SKU theo ID tăng dần và kiểm lại phiên bản trong transaction, tái sử dụng `BienTheSanPham_Service`. Bất kỳ lỗi nào rollback cả lô. Biên nhận UUID/payload/Admin ghi cùng transaction; gửi lại hoặc hai xác nhận đồng thời dùng biên nhận, không khôi phục lại số tồn đã thay đổi sau lần ghi đầu. Lịch sử đơn, thanh toán, voucher giữ nguyên. Không có UPSERT. CSRF, ROLE_ADMIN và kiểm tài khoản đang hoạt động được giữ.

## Vận chuyển

Admin chuyển đơn sang SHIPPING theo luồng cũ rồi chỉnh mã vận đơn + đơn vị vận chuyển, thời điểm bàn giao theo giờ Việt Nam, ngày giao dự kiến và ghi chú thất bại. Không kết nối hãng vận chuyển thực tế. Thời điểm bàn giao không ở tương lai, ngày dự kiến không trước bàn giao. Chỉ sửa khi đang SHIPPING; khi đã DELIVERED, thông tin giữ để tra cứu.

Form có phiên bản, dữ liệu mới khác form cũ bị chặn; gửi lại cùng nội dung không tạo thêm lịch sử/audit. Bắt đầu giao, cập nhật và hoàn tất giao đều ghi lịch sử trong transaction. Customer chỉ xem thông tin và lịch sử đơn của mình; Admin cập nhật, thao tác ghi giữ CSRF. Phí ship và số tiền đơn không đổi.

## Migration và nghiệm thu

V34 thêm biên nhận cập nhật SKU, các cột vận chuyển và lịch sử có actor. V1–V33 giữ nguyên. Task chỉ chạy V34 trên MariaDB QA mới; không áp dụng demo. Database đã có V34 thử nghiệm của nhánh TIME cũ phải được đối chiếu lịch sử trước khi dùng phiên bản này; không tự repair, thay checksum hoặc dùng snapshot thay database.

Kiểm `BusinessPlus_MariaDb_Test` bằng `P01_MARIADB_TEST=true`, schema QA trống. `docs/qa/BEAUTYSHOP-MASTER-UPGRADE/isolated-phase.ps1` tạo process MariaDB riêng và dừng sau chạy. [Báo cáo và các bài regression](../reviews/BEAUTYSHOP-MASTER-UPGRADE.md).
