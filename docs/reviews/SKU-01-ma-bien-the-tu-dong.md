# SKU-01 · Mã biến thể theo mã sản phẩm

Nhánh `feat/variant-auto-code` bắt đầu từ `origin/main` tại `80f4984`.

Khi Admin tạo biến thể, backend khóa hàng sản phẩm theo ID trong URL, lấy mã V15 của sản phẩm và cấp số tiếp theo. Ví dụ mã vừa cấp có dạng `SP01122026-00001-BT001`. Số thứ tự tối thiểu ba chữ số. Bộ đếm và dòng biến thể commit cùng nhau. Khóa unique SKU của V1 áp dụng trên toàn catalog. Nếu một SKU cũ đã dùng trùng mã, hệ thống cấp số kế tiếp. Xóa hoặc ngừng bán biến thể giữ mốc bộ đếm.

V20 dùng ngày tạo đã lưu, sequence `thu_tu_sp` và hàm V15 để bổ sung mã cho sản phẩm còn thiếu. Migration cũng lấy mốc từ SKU đã theo mẫu của sản phẩm, kể cả biến thể ngừng bán. SKU, ảnh, ID, giỏ hàng và chứng từ cũ giữ nguyên dữ liệu. Nếu phát hiện sản phẩm vẫn thiếu mã hợp lệ sau migration, form tạo báo lỗi dữ liệu và Admin vẫn sửa được biến thể đã có. [Migration V20](../../src/main/resources/db/migration/V20__ma_bien_the_tu_dong.sql)

## Tệp chính

- Controller, DTO, form biến thể và bộ xử lý upload quá dung lượng hiển thị mã đọc từ database khi sửa. Backend bỏ qua tham số SKU gửi từ client. [Controller](../../src/main/java/com/beautyshop/controller/admin/AdminBienTheSanPham_Controller.java) · [Form](../../src/main/resources/templates/admin/variant/form.html)
- Service, repository và model giữ kiểm tra quan hệ cha–con, tồn kho, ảnh, audit và luồng cấp mã. JPA ghi SKU ở thời điểm INSERT. [Service](../../src/main/java/com/beautyshop/service/BienTheSanPham_Service.java) · [Repository](../../src/main/java/com/beautyshop/repository/BienTheSanPham_Repository.java) · [SanPham](../../src/main/java/com/beautyshop/model/SanPham.java) · [BienTheSanPham](../../src/main/java/com/beautyshop/model/BienTheSanPham.java)

## Kiểm chứng

| Trường hợp | Kiểm tra |
| --- | --- |
| Cấp mã theo sản phẩm | Tạo ba biến thể nhận `BT001`–`BT003`. Sản phẩm thứ hai bắt đầu ở `BT001`. |
| Tạo đồng thời | 20 POST cùng một sản phẩm, đối chiếu đủ dãy mã `BT001`–`BT020` trong MariaDB. |
| Sửa và ngừng bán | Gửi mã giả khi tạo hoặc sửa, truy cập biến thể dưới sản phẩm khác, sửa tồn và ảnh, ngừng bán và xóa vật lý trong fixture. |
| Dữ liệu cũ và checkout | Nâng schema V19 có sản phẩm từ V14. Đối chiếu `DEMO-001`, SKU ngừng bán `BT009` và URL ảnh. Sửa `DEMO-026-B` qua form, tải ảnh demo, đưa cả SKU cũ lẫn SKU mới vào giỏ rồi đặt COD. Đối chiếu snapshot SKU và tồn của đơn. |

- `mvn test` có 293 ca đạt và 201 ca bỏ qua theo cấu hình môi trường. `mvn -DskipTests package` đóng gói JAR thành công. Hai lệnh dùng cache Maven cục bộ. [Kết quả Maven](../qa/SKU-01/maven.txt)
- MariaDB 11.4.14 trong Docker với schema QA trên loopback có 50 ca đạt và không có ca bỏ qua. Kiểm thử HTTP qua MockMvc. [Kết quả MariaDB](../qa/SKU-01/mariadb.txt) · [Script](../qa/SKU-01/run-mariadb.ps1)

```powershell
powershell.exe -NoProfile -File docs/qa/SKU-01/run-mariadb.ps1 -MavenRepo (Join-Path $env:USERPROFILE '.m2/repository')
```
