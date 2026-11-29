# REFUND · Kế hoạch QA

Chạy trên Java 21, MariaDB riêng trên loopback và WebKit. Fixture dùng dữ liệu tổng hợp và MoMo mock. `run-fixture.ps1` tạo datadir mới dưới checkout, kiểm đường dẫn máy chủ, tạo schema cho ứng dụng, fresh, nâng cấp và KPI, rồi dừng tiến trình đã mở khi kết thúc.

| Nhóm | Điều kiện kiểm |
|---|---|
| Unit | Ngân sách đã hoàn + giữ chỗ gần, chạm và vượt trần. Toàn phần dùng VND dương, nguyên và đúng DECIMAL. Bao phủ theo đợt, cách ly khác, dòng thiếu, dòng lặp, quá lượng và phí giao thực trả. Gate tắt chặn đọc nguồn COD và ghi ledger. |
| MariaDB | Unique theo attempt/key, FK tiền và phương thức, CHECK trần/thiếu chứng từ. Hai Admin khác key, cùng key song song, cùng key khác đơn, rollback ledger/audit và replay sau mất phản hồi. |
| COD | Chưa thu tranh khóa với hủy. PAID thiếu thời điểm bị chặn. Đã thu có đúng một PENDING. Cùng Admin lập và xác minh. CSRF, Customer, phiên Admin cũ, replay, rollback, tranh chứng từ, nguồn lỗi/timeout, dữ liệu MOCK, sai tiền/attempt/người nhận, trạng thái chưa cuối. |
| MoMo | Fixture IPN hợp lệ đến sau EXPIRED, phát lại cùng IPN, theo dõi MOCK và giữ nguyên HELD. Kiểm không tạo yêu cầu từ PENDING payment. |
| Hồi quy | Mua hàng, hủy, thanh toán, lịch sử, KPI, kho, VOUCHER, RETURN, BR21 và audit. Hai RETURN cùng đơn chỉ tạo PENDING khi xác nhận đủ và trong hạn. Xác minh giữ hai lượt đã dùng. Customer không thấy đối chiếu nội bộ. |
| Schema | Fresh V1→V13, nâng V11 có attempt qua V12 với PENDING lên V13, Flyway validate/migrate lại, app khởi động với Hibernate validate. |
| WebKit | Admin desktop mở từ chi tiết đơn, COD chưa thu, CSRF, submit và đọc lại sau PRG. Customer mobile tắt JS, owner đọc được và Customer khác nhận 404. Cùng Admin xác minh chứng từ fixture cho toàn khoản 115.000 ₫ gồm phí thực trả 15.000 ₫. |
| NOT RUN | Xác minh trên nguồn độc lập thật, provider refund/query Sandbox, timeout thực sau dispatch, CI và UAT owner. |

Đặt `JAVA_HOME` tới JDK 21 và xác minh bằng `mvn -version`. Chạy `mvn -o -B -ntp "-Dmaven.repo.local=<cache>" test`, rồi `mvn -o -B -ntp "-Dmaven.repo.local=<cache>" -DskipTests package`. Cài `playwright-core@1.56.1` dưới `target/refund-tools`, đặt `PLAYWRIGHT_BROWSERS_PATH` thành đường dẫn tuyệt đối tới `target/refund-browsers`, cài `webkit` bằng CLI của dependency đó. Chạy `powershell -NoProfile -ExecutionPolicy Bypass -File docs/qa/REFUND/run-fixture.ps1` từ checkout.

Đếm từ XML Surefire của từng suite. Một lượt test parameterized có tên invocation riêng, các lần thực thi cùng class và phương thức được tính trùng. SKIP thể hiện nhận diện có điều kiện tại lần chạy. NOT RUN và BLOCKED_OWNER là các gate ngoài test đã phát hiện, thống kê riêng.
