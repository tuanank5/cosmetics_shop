# OAUTH-DOCKER-01 — Bật Google và GitHub cho Docker local

Docker Compose chuyển cặp Client ID và Client Secret của từng nhà cung cấp từ `.env.team` hoặc môi trường vào ứng dụng. `.env.team.example` chỉ chứa các trường trống. Hướng dẫn Docker ghi callback cho cổng mặc định `8081`.

## Kiểm chứng

- `docker compose config --quiet` và build image web thành công. Kiểm tra chuyển đủ bốn biến bằng giá trị kiểm thử ngẫu nhiên chỉ trong tiến trình kết xuất Compose. [Kết quả Compose](../qa/OAUTH-DOCKER-01/compose.txt)
- Docker tạo lại riêng container `app`. `/login` hiện hai nút, cả hai endpoint trả HTTP 302 đến đúng nhà cung cấp và mang callback `localhost:8081`. Kiểm tra kết thúc ở bước chuyển hướng, chưa đăng nhập bằng tài khoản thật. [Kết quả HTTP](../qa/OAUTH-DOCKER-01/http.txt)
- Bốn test từ `OAuth2BaselineTest` và `OAuth2YeuCauTest` đạt. Log lưu tại `docs/qa/OAUTH-DOCKER-01/`.
