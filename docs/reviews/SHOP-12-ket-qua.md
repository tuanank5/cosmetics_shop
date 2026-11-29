# SHOP-12 · Tám trang cửa hàng và FAQ

**Trạng thái** · Bản xem trước trên `feat/upgrade-batch`, baseline `4818f73`. Công bố **BLOCKED_OWNER** theo [mục 16 của phân tích tác động](BEAUTYSHOP_CHANGE_IMPACT_ANALYSIS.md). [PR nháp #25](https://github.com/tuanank5/cosmetics_shop/pull/25)

| Trang | Nội dung xem trước | Nội dung cần duyệt để công bố |
|---|---|---|
| Giới thiệu | Danh mục, sản phẩm, thông tin theo biến thể | Mô tả chính thức của BeautyShop |
| Liên hệ | Điện thoại/email hợp lệ từ cấu hình đang dùng ở Footer | Kênh hỗ trợ, địa chỉ và pin Maps |
| Hướng dẫn mua hàng | Chọn sản phẩm, giỏ, địa chỉ và đặt hàng | Hướng dẫn công bố và các ngoại lệ cần mô tả |
| Thanh toán | COD và phương thức khả dụng ở checkout | Danh sách phương thức và điều kiện công bố |
| Vận chuyển | Mức phí và ngưỡng lấy từ `ShippingFee_Policy` | Nội dung chính thức về phạm vi, phí và thời gian giao |
| Đổi trả | Hạn gửi 7 ngày từ giao thành công và liên kết hồ sơ | Văn bản công bố về điều kiện, xử lý và hoàn tiền |
| Bảo mật | Dữ liệu giao hàng và trang quản lý địa chỉ | Thông báo bảo mật chính thức |
| Điều khoản | Kiểm tra nội dung đơn trước khi đặt | Điều khoản giao dịch chính thức |
| FAQ | GET, tìm tiếng Việt có hoặc không dấu, nhóm theo liên kết nguồn | Duyệt từng bài, nhóm hiển thị và liên kết công bố |

FAQ và `/chat` đọc cùng nguồn `bai_viet_faq` qua `KhoTriThuc_Service.faq()`. Trang FAQ đọc cập nhật trực tiếp từ MariaDB. Khi AI bật, dùng quy trình reindex có audit của AI-OPS sau khi duyệt và cập nhật nguồn. Nhóm xem trước dựa theo trang liên quan. Footer dùng lại bố cục, logo và Maps hiện có. Flyway dùng nguyên V1–V14.

## Cách mở bản xem trước

Chạy tại checkout `target/upgrade-batch` bằng cấu hình MariaDB thử của bạn. Thêm `SHOP_PREVIEW_ENABLED=true` vào `.env` của checkout hoặc chạy PowerShell:

```powershell
$env:SHOP_PREVIEW_ENABLED = 'true'
.\scripts\p00.ps1 -Task run
```

Mở `http://localhost:8080/shop/faq`, hoặc cuộn Footer và mở **Thông tin cửa hàng**. Thử tìm `doi tra`, chọn **Đổi trả**, rồi mở một trang liên quan. Đường dẫn tài khoản yêu cầu đăng nhập như trước. Bản xem trước mặc định tắt, chỉ đăng ký ở profile `dev` hoặc `test` khi bật cờ, và tắt ở `prod` kể cả khi cờ bật. Các trang xem trước dùng `noindex, nofollow` và `no-store`.

## Nghiệm thu và phát hành

Maven mặc định trên JDK 21 đạt 274 PASS, 0 FAIL, 174 SKIP và đóng gói thành công. Suite SHOP-12 và hồi quy AI-OPS đạt 18 PASS, 0 FAIL, 0 SKIP. WebKit đã đi qua chín đích Footer và tra FAQ bằng bàn phím. MariaDB khởi tạo V1–V14 và Hibernate validate thành công. [Bảng kết quả](../qa/SHOP-12/verification.json)

Owner duyệt bảng nội dung ở trên trong đợt nghiệm thu chung. Sau khi có nội dung công bố, cập nhật văn bản và nguồn đã duyệt, kiểm reindex trên revision đó và kiểm tra lại các liên kết. Bản xem trước có thể tắt bằng cách bỏ cờ hoặc đặt `SHOP_PREVIEW_ENABLED=false`.

[Kế hoạch kiểm thử](../qa/SHOP-12/test-plan.md) · [Bằng chứng](../qa/SHOP-12/)
