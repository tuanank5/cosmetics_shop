# FOOTER-LABEL-01 — Nhãn vị trí tham khảo

Đưa thay đổi nhãn “Vị trí tham khảo” trong footer vào Git. Test giao diện đối chiếu nhãn mới và tiếp tục kiểm tra cấu trúc nhúng bản đồ.

## Kiểm chứng

- Trang chủ tại `localhost:8081` trả HTTP 200 và có đúng nhãn. [Kết quả HTTP](../qa/FOOTER-LABEL-01/http.txt)
- `mvn test` thành công với 371 test đạt và 264 test bỏ qua theo cấu hình mặc định. `mvn -DskipTests package` thành công.
- Log Maven trong `docs/qa/FOOTER-LABEL-01/`.
