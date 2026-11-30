# ADMIN-01 · Đối tượng áp dụng voucher

admin/voucher/form.html, admin-picker.js và admin.css cung cấp tìm kiếm, phân trang, thêm/bỏ và hiển thị tên mục đã lưu. AdminLuaChon_Controller.java và LuaChonQuanTri_Repository.java nhận POST có CSRF dưới /admin/options/{kind}, giới hạn 20 kết quả/trang. Khi mở form sửa, JS đọc ID hiện có và lấy tên theo lô tối đa 100 ID. Form vẫn gửi ID thực theo hợp đồng cũ. Trạng thái ngừng hoạt động xuất hiện trong nhãn.

PhieuGiamGia_Service và repository kiểm tra ID tồn tại. Không giới hạn một chiều khi để trống, OR trong cùng chiều, AND giữa các chiều trên cùng dòng hàng. Đối tượng bị ngừng hoạt động giữ liên kết. Khóa ngoại V9 ngăn xóa vật lý đối tượng đang được tham chiếu. Quy tắc giảm giá và quota hiện có được giữ nguyên.

MariaDB và WebKit kiểm tra API, giới hạn quyền, chọn và bỏ sản phẩm, thương hiệu, danh mục. Bộ kiểm thử voucher chạy trên database fixture.

[Bằng chứng QA và kết quả chung](../qa/UI-05/results.md)
