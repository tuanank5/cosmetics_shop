# Dữ liệu trùng, dữ liệu chỉ ghi và snapshot phải giữ

## Đề xuất có điều kiện

| ID · loại | Bằng chứng và lợi ích | Rủi ro, file bị ảnh hưởng và phép thử quyết định |
|---|---|---|
| R1 · REDUNDANT, 2 cột OAuth V6 | `V6__them_danh_tinh_oauth.sql:2–8` thêm provider và subject vào nguoi_dung. `V7__xac_thuc_da_phuong_thuc.sql:5–19` tạo bảng nhiều danh tính và sao chép hai giá trị với điều kiện CUSTOMER. `model/DanhTinhOAuth.java:14–24` và `service/DanhTinhOAuth_Service.java:74` dùng quan hệ mới. Khảo sát main không thấy đọc/ghi lại hai tên V6. Thu hồi hai cột và ràng buộc ghép cũ sẽ giảm hai cách diễn đạt danh tính. | Cao nếu drop sớm. Backfill có điều kiện vai trò và quan hệ V7 có thể đã được gỡ hoặc liên kết lại. Đối chiếu cả dòng ngoài CUSTOMER, cặp chỉ có ở V6, cặp trỏ khác owner và các phục hồi backup. Không tự tái liên kết từ dữ liệu cũ. Ảnh hưởng migration **mới**, runbook auth/restore và `src/test/java/com/beautyshop/integration/XacThucMigration_MariaDb_Test.java:28,121`. Kiểm V6→V7→mới, cài trắng, đăng nhập cả hai provider, gỡ/liên kết và thu hồi phiên. |
| R2 · INEFFECTIVE trong luồng ứng dụng, 1 mốc sửa giỏ | `repository/GioHang_Repository.java:104,127` mỗi lần lưu số lượng hoặc xóa giỏ đều chạy thêm UPDATE cho gio_hang.ngay_cap_nhat. `docGio:54` dùng mã giỏ và chủ giỏ, `FOR UPDATE:85` khóa theo khóa chính. Chưa thấy bộ lọc, hiển thị, hết hạn hay so sánh optimistic lock dựa trên mốc. Bỏ việc ghi có thể giảm một lệnh SQL mỗi lần qua hai đường này. | Mốc vẫn là dữ liệu vận hành thật. Kiểm tra báo cáo giỏ bỏ quên, CDC/ETL, trigger ngoài repo, thời điểm giữ khóa và các bản backup. Trước tiên chỉ thử bỏ cập nhật tại repository trên fixture; giữ NOT NULL và DEFAULT hiện tại. Đo statement count và latencies khi sửa, gộp Guest, checkout đồng thời. Chỉ xem xét migration bỏ cột ở đợt sau. |
| R3 · REDUNDANT trong chỉ mục tùy chọn, 3 cột | `service/ChiMucVector_Repository.java:65–75` tách loai_nguon, ma_nguon và thu_tu từ ID đoạn rồi lưu cùng ma_doan. `search:79–84` chỉ trả ma_doan. `prepare:48–56` dùng mã đoạn, hash, model và số chiều. Bớt ba cột giúp giảm metadata và số tham số upsert. | Kiểm tra hợp đồng catalog/FAQ, phân quyền nguồn công khai và người dùng trực tiếp của vector index. Ảnh hưởng repository, migration mới trong location vector và `src/test/java/com/beautyshop/service/VectorMariaDbTest.java:30–44`. So tập top-k và thứ tự trên cùng vector fixture, reindex thay đổi/xóa đoạn, SQL không vector vẫn chạy. Không gộp sku, slug hoặc cap_nhat vào đề xuất này. |

Đường dẫn migration trong bảng tính từ `src/main/resources/db/migration/`. V22 riêng tại `src/main/resources/db/vector/V22__chi_muc_tu_van.sql:1–15`. R1–R3 là 6 cột tiềm năng, **0 cột đủ điều kiện xóa ngay**.

## Bản sao có mục đích khác nhau

| Phải giữ | Tác dụng cụ thể và bằng chứng |
|---|---|
| Giá SKU và đơn giá dòng mua, địa chỉ tài khoản và địa chỉ trên đơn | Thay giá hoặc sửa địa chỉ sau khi mua không được viết lại hóa đơn cũ. Ghi snapshot tại `service/DonHang_Service.java:132`, `repository/DonHang_Repository.java:40,59`. Đọc số tiền lịch sử tại `DonHang_Repository.java:192–204`. |
| Chi tiết giảm, tiền giảm tổng, hai slot, giữ và tiêu lượt | Số tiền hiển thị, phân bổ theo SKU, kiểm hạn mức và lịch sử lượt là bốn câu hỏi khác nhau. V9:37–55 backfill có điều kiện. Test hai slot CONSUMED tại `integration/DonHangCOD_MariaDb_Test.java:521`, giảm từng dòng ở dòng 450. Giữ cả FK voucher trên đơn đến khi phân tích tương thích riêng. |
| Tồn thực, tồn tạm giữ, sổ giữ và ghi nhận trừ COD | Bộ đếm trả lời có thể bán bao nhiêu ngay bây giờ. Chứng từ theo đơn–SKU quyết định đã thực hiện lệnh nào. `V1__khoi_tao_co_so_du_lieu.sql:63–82,175–189`, `V2__ghi_nhan_tru_kho_cod.sql:1`. |
| Mốc thu, mốc giao và mốc thực chi hoàn | Tiền đã nhận, trạng thái logistics và dòng tiền hoàn độc lập. `V12__so_hoan_tien.sql:4`, `V13__chung_tu_hoan_cod.sql:1`, `repository/ThongKe_Repository.java:242` và quyết định REFUND ngày 02/12. |
| Review trong SQL và Mongo | D32 bắt buộc giữ và sao lưu bảng SQL cũ. Mongo là kho vận hành của nội dung review. SQL tiếp tục kiểm BR16 qua order item và chủ đơn. `docs/DECISIONS.md:37`, `repository/DanhGia_Repository.java:24–35`, `repository/MongoDanhGia_Store.java:120–131`. |
| Lựa chọn email hiện tại và lịch sử đồng thuận | Service ghi cả hai cùng thay đổi. Worker kiểm lại tài khoản và consent trước khi gửi. Lịch sử chứng minh phiên bản chính sách đã chấp thuận. `service/ThuQuangCao_Service.java:25–31`, `service/GuiThuQuangCao_Worker.java:94`. |
| Tệp có cùng hash trong lịch sử dự án | Quét toàn bộ 3.664 đường dẫn Git thấy 374 nhóm SHA-256 trùng của tệp khác rỗng. Screenshot trước/sau và fixture chứng minh các mốc độc lập. Chưa đề xuất xóa QA, ảnh catalog hay tài liệu dựa trên hash. |

## Các cột cần xác minh thêm

**Trùng thân phương thức Java.** Chạy `java docs/audit/tools/JavaInventory.java --duplicates` so sánh biểu diễn cây cú pháp của các thân method/constructor main dài từ 100 ký tự, bỏ qua định dạng và comment. Có một nhóm bằng nhau: `backup/QuanLySaoLuu_Service.java:72` và `service/GuiThuQuangCao_Worker.java:50`. Cả hai kiểm readiness, giành cờ nguyên tử, submit executor rồi giải phóng cờ trong finally. Mỗi method bảo vệ worker, executor, thời điểm khởi động và công việc khác nhau. Giữ hai điểm vào độc lập; lợi ích tách một helper ngắn chưa bù rủi ro dùng nhầm trạng thái. Phép so không phát hiện tất cả bản sao đã đổi tên hay đổi cấu trúc.

Ba mốc ngay_tao của chứng từ giữ voucher, giữ tồn và gộp giỏ có default DB. nguon_yeu_cau của token reset được ghi trong constructor. ngay_cap_nhat của sổ hoàn được cập nhật khi xử lý. sku, slug và cap_nhat của chi_muc_tu_van là metadata chỉ mục. Đây là 8 mục UNCERTAIN. Kiểm tra nhu cầu đối soát, điều tra, restore và external reader cho từng mục trước khi đổi phân loại. CSV ghi rõ vị trí cho từng trường.

Các đường dẫn `integration/` ở trên tính từ `src/test/java/com/beautyshop/`. Những đường dẫn Java ứng dụng rút gọn tính từ `src/main/java/com/beautyshop/`.
