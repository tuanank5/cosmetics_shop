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

### Đối chiếu lịch sử trước triển khai · FINAL-ACCEPTANCE-01

V34 hiện hành `cap nhat sku va van chuyen` có checksum Flyway 11.7.2 là `-200607138`. V34 thử nghiệm TIME (`gio viet nam`, commit `5ce4e9d`) có checksum `1107788507`, bị gỡ tại `3a87bad`; không thuộc tuyến main V33. Hai migration khác nghĩa và không thể dùng thay nhau.

Chỉ đọc `version, description, script, checksum, success` từ `flyway_schema_history` và đối chiếu toàn bộ manifest trước khi chọn đích. QA nghiệm thu đã kiểm khởi tạo sạch và nâng V33→V34 đúng một migration, chạy lại bằng 0; dữ liệu và checksum V1–V33 được giữ. `beautyshop_demo_20261202` mới được đối chiếu lịch sử đến V33 bằng SELECT, chưa migrate hay nghiệm thu runtime của phiên bản này.

Các fixture từng áp dụng V34 TIME (`fi03_vn_seed`, `fi03_vn_time`, theo bằng chứng TIME-02) phải giữ cách ly khỏi bản này. Chưa kết nối lại được hai fixture trong đợt nghiệm thu này. Không repair, cập nhật checksum, xóa history, trừ 7 giờ hàng loạt hoặc tự đổi V34 thành V35. Nếu cần tái sử dụng fixture TIME, owner phải đối soát lineage/trigger/dữ liệu theo nguồn và duyệt thiết kế chuyển đổi riêng trước khi mở deploy. Không thực hiện Backup/Restore trong task này. Schema có migration thất bại hoặc checksum khác cũng giữ trạng thái không đủ điều kiện, dù chưa tới V34. [Danh sách từng schema](../qa/BEAUTYSHOP-FINAL-ACCEPTANCE-01/database-compatibility.json).
