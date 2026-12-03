# Kết quả kiểm thử BeautyShop · QA WWW

Chạy trọn `.\scripts\test-all.ps1` ngày **03/12/2026, 09:13:18–09:16:53 (UTC+7)**. Windows 11, PowerShell 5.1, Temurin Java 21.0.13.1, Maven 3.10.2, MariaDB 12.2.2, Node 24.19.0, Newman 6.2.1. Hai schema MariaDB được tạo mới trong instance loopback; app HTTP dùng Flyway đến V33, MoMo mock và gửi thư tắt. Mã ứng dụng tại HEAD `c0622e5`.

| Lượt chạy | Tổng | PASS | FAIL | SKIP |
| --- | ---: | ---: | ---: | ---: |
| Maven mặc định trước khi bổ sung test | 630 | 367 | 0 | 263 |
| Maven mặc định sau khi bổ sung test | 640 | 377 | 0 | 263 |
| MariaDB chọn lọc, 6 lớp JUnit | 40 | 40 | 0 | 0 |
| Newman, request phân loại theo kết quả assertion | 69 | 69 | 0 | 0 |
| Newman, số lần gọi `pm.test` | 211 | 211 | 0 | 0 |

Đóng gói `mvn -DskipTests package` thành công. Collection đạt schema Postman v2.1 và các script vượt kiểm tra cú pháp. Newman chạy mạng thật tới ứng dụng local. Số assertion trên là các khối `pm.test`; một khối có thể kiểm nhiều trường. Surefire đếm lần thực thi JUnit theo phương thức và tham số.

## Số lượng trong mã nguồn

| Loại chính | File | @Test | @ParameterizedTest | Lượt đạt Maven mặc định |
| --- | ---: | ---: | ---: | ---: |
| Unit Service | 20 | 68 | 9 | 110 |
| Controller, gồm MockMvc và một số test trực tiếp | 20 | 102 | 20 | 177 |
| Integration, gồm H2/MariaDB và các fixture phụ thuộc hạ tầng | 47 | 225 | 8 | 4 |
| Repository | 7 | 20 | 3 | 27 |
| Security | 6 | 20 | 0 | 20 |
| Database/Migration | 5 | 12 | 2 | 0 |
| Khác, gồm domain/DTO/cấu hình | 15 | 39 | 0 | 39 |
| **Tổng** | **120** | **486** | **42** | **377** |

Trước khi bổ sung có 117 file khai báo JUnit và 476 phương thức `@Test`. Thêm 4 Unit Service và 6 MockMvc trong ba file. Cây `src/test` hiện có 125 file Java, gồm 5 fixture/helper, và 1 file cấu hình test. Kiểm kê theo khai báo Java cho kết quả 42 phương thức tham số hóa. Lượt MariaDB chạy lại các lớp có điều kiện trong bộ Maven nên số 40 được báo riêng. Xem [kiểm kê từng phương thức](TEST_INVENTORY.md).

## Lệnh và bằng chứng

```powershell
.\scripts\test-all.ps1
.\scripts\test-all.ps1 -FixtureOnly
```

- [Trạng thái các pha và giờ chạy](../qa/QA-WWW/run-20261203-091318-9be7156d/run.json)
- [Baseline trước thay đổi](../qa/QA-WWW/baseline-before.txt) và [kết quả JUnit mặc định theo từng lượt](../qa/QA-WWW/run-20261203-091318-9be7156d/baseline-junit.csv)
- [Maven package](../qa/QA-WWW/run-20261203-091318-9be7156d/package.txt) và [kết quả MariaDB chọn lọc](../qa/QA-WWW/run-20261203-091318-9be7156d/mariaDb-junit.csv)
- [Kết quả HTTP theo request và assertion](../qa/QA-WWW/run-20261203-091318-9be7156d/newman.json) và [phân tích lỗi trước khi sửa](TEST_FAILURES.md)
- [185 mapping MVC cùng năm entry point khác](API_INVENTORY.md), [ma trận chín UC](UC_TEST_COVERAGE.md), [ca kiểm thử và kết quả](TEST_CASES.md), [hướng dẫn bảo vệ](TEST_EXPLANATION.md)

## Phạm vi chưa xác minh

Các ca bị điều kiện hạ tầng bỏ qua được giữ trạng thái SKIP trong CSV. Runner tập trung UC001–UC009, nên chưa chạy đầy đủ migration nâng cấp từ snapshot, MongoDB, Redis, browser, OAuth thật, AI provider, SMTP/chiến dịch email và MoMo Sandbox. Docker daemon không hoạt động tại thời điểm chạy. Hợp đồng HTTP của các route ngoài collection được kiểm kê từ mã nguồn. Việc import bằng Postman GUI chưa được thực hiện; định dạng và khả năng chạy collection đã được kiểm bằng schema và Newman.
