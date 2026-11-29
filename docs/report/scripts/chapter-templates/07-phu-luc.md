# PHỤ LỤC

## A. Cài đặt và thao tác demo

1. Chuẩn bị JDK 21, Maven 3.9+, MariaDB và cơ sở dữ liệu dev riêng đã được cấp quyền. Đặt biến môi trường trong tiến trình khởi chạy. Dùng V1–V7 theo Flyway và giữ JPA validate [1].
2. Chạy `powershell -File scripts/p00.ps1 -Task run`, sau đó mở `http://localhost:8080/` và `/products`. Hướng dẫn runbook P10 nêu cách chuẩn bị catalog fixture và cấp quyền Admin. Với data thử, dùng schema cô lập theo cờ của từng suite.
3. Chọn sản phẩm/SKU, thêm giỏ Guest, đăng nhập Customer thử nghiệm, chọn hoặc tạo địa chỉ, báo giá và đặt COD. Trong phiên Admin riêng, mở đơn, xác nhận, đóng gói, giao và xác nhận đã thu. Customer quay lại lịch sử để đối chiếu.
4. Khi cần review, chạy MongoDB và kiểm bộ index theo runbook. Khi cần đăng ký, đặt Redis và SMTP trong môi trường thử. Kích hoạt MoMo mock hoặc AI chỉ theo runbook và ghi rõ mode. Giữ mọi bí mật ngoài tài liệu, repo và log.

{{ENV}}

## B. Bảng route và truy vết

Bảng chi tiết dưới đây giữ các đường dẫn theo nhóm nghiệp vụ và cơ chế thực thi. Với nhóm tạo/sửa, ký pháp `{new,{id}/edit}` biểu diễn hai đường dẫn tương ứng. Sổ màn hình tại mục 3.4 bổ sung các trang chia sẻ template.

{{ROUTES}}

{{TRACE}}

## C. Phân công theo tài liệu dự án

| Vai trò | Phân công theo roadmap [5] |
|---|---|
| A | Catalog, SKU, tồn kho. |
| B | Xác thực, địa chỉ, voucher và dashboard. |
| C | Giỏ, COD, đơn, vận chuyển và MoMo theo điều kiện. |
| D | Giao diện, đánh giá, đổi trả, demo AI và tài liệu. |

[CẦN BỔ SUNG: ánh xạ A–D sang họ tên, MSSV và lớp đã xác nhận, tên giảng viên/khoa/trường và tên đề tài chính thức dùng trên bìa.]

## D. Dữ liệu và hình ảnh

Hồ sơ `docs/data/product-research.csv` ghi nguồn tham khảo catalog. Kịch bản và hướng dẫn seed trong `docs/deployment/06-p10-demo.md` mô tả tái tạo dữ liệu demo. Có URL hoặc manifest nguồn chưa đủ để kết luận có giấy phép phân phối ảnh. Cần xác nhận quyền cho mục đích công bố và sử dụng thương mại. Ảnh báo cáo lấy từ ứng dụng chạy hoặc checkpoint dự án, có ghi provenance tại mục 3.4.
