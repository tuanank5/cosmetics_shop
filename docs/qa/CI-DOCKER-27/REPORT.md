# CI-DOCKER-27 — Docker Compose và Flyway V27

PR [#37](https://github.com/tuanank5/cosmetics_shop/pull/37) nhắm vào main. Commit sửa CI là `a3d6d9fbe46ec237e2005e56414a89ba77e709d2`, tạo từ `origin/main` tại `3cb40d520091dc6d497af66006df9fffc312f54e`.

## Nguyên nhân và thay đổi

[Docker team stack tại 3cb40d5](https://github.com/tuanank5/cosmetics_shop/actions/runs/46918190053) dừng ở assertion lịch sử Flyway. Script chờ `24 24 26 1`, MariaDB trả `25 25 27 1`. Bốn số lần lượt là tổng migration, tổng migration thành công, phiên bản cao nhất và số lần V17 thành công. Maven tại cùng commit [đã chạy đạt](https://github.com/tuanank5/cosmetics_shop/actions/runs/46918190006).

Trong [verify-compose.sh](../DOCKER-TEAM-01/verify-compose.sh), assertion nay yêu cầu đủ 25/25 qua V27, giữ kiểm tra V17 và yêu cầu hai bảng `kien_thuc_san_pham`, `dong_bo_tri_thuc` nằm trong schema hiện hành. Flyway và Hibernate đều phải có log khởi tạo thành công. Hai file thuộc PR là script kiểm thử này và báo cáo CI-DOCKER-27.

## Kiểm thử local

| Kiểm tra | Kết quả |
|---|---|
| Bash và Compose config | PASS với bash -n và docker compose config --quiet |
| MariaDB 11.4, Flyway và Hibernate | PASS. Khởi tạo volume mới, 25 migration thành công, V27, đủ hai bảng tri thức, Hibernate khởi tạo với ddl-auto=validate |
| Seed | PASS. Từ schema trống lên 31 sản phẩm, 32 SKU, 1 voucher; full seed tạo 120 đơn. Chạy lại giữ nguyên số lượng và tổng tồn/tạm giữ, không phát hiện tồn âm hoặc tạm giữ vượt tồn |
| HTTP và RAG | PASS. Trang công khai, ảnh SKU, POST câu hỏi FAQ, Redis/Mailpit OTP, phân quyền, wishlist, COD, đánh giá MongoDB và tin nhắn hỗ trợ |
| Restart | PASS. Khởi động lại app và toàn bộ stack rồi đọc lại SQL, đánh giá và email. FAQ vẫn trả lời. Mã thoát cuối của script là 0 |

Project QA hoàn tất là `beautyshop_team_ci27_20261202225343`, dùng schema `beautyshop_demo_team` trong MariaDB riêng và năm volume theo tên project. Hai lượt thử cấu hình trước đó dừng ở guard tên database của seed. Đã chạy lại từ đầu bằng tên schema đúng quy ước. Container QA đã được dừng, volume được giữ lại. Log local nằm tại `docs/qa/CI-DOCKER-27/compose-final.log` (Git ignore). Smoke RAG kiểm tra câu trả lời FAQ qua ứng dụng. Phạm vi CI không gồm đánh giá OpenAI live. Không kết nối schema beautyshop_demo_20261202.

## GitHub Actions trên pull request

Commit sửa CI đã PASS trên [Docker team stack / compose (push)](https://github.com/tuanank5/cosmetics_shop/actions/runs/46920774300) và [Maven CI (pull_request)](https://github.com/tuanank5/cosmetics_shop/actions/runs/46920791197). [Lượt Compose của PR](https://github.com/tuanank5/cosmetics_shop/actions/runs/46920791122) lần đầu gặp HTTP 429 từ Maven Central khi tải parent POM trước lúc chạy Flyway. Đã yêu cầu chạy lại job trên cùng SHA.

**Kết luận: PASS.** [Compose trên PR, lần 2](https://github.com/tuanank5/cosmetics_shop/actions/runs/46920791122/attempts/2) hoàn tất thành công trên cùng commit sửa lỗi. Hai workflow của PR đã xanh.
