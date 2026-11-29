# BeautyShop · Phạm vi đợt nghiệm thu chung

Checkout riêng `target/upgrade-batch`, nhánh `feat/upgrade-batch`. Gốc `main` tại `9a257dea5723ec5e5d7322650517d3dfed004131`. Nhập candidate REFUND đã stage ở tree `b77ec03347cba2bebd0903452673046116d752d6` và ghi nhận RETURN đã được owner nghiệm thu. NOTIFY V14 đứng sau hai migration REFUND. Tổng chính thức **10/19 DONE**. [Sổ tiến độ](BEAUTYSHOP_NEXT_UPGRADE_PROGRESS.md)

| Số gói | Phạm vi hiện có |
|---|---|
| 10 | BASE, AUTH, AUDIT, ACCOUNT, VOUCHER, PAYMENT, ORDER, RETURN, PERF, QUALITY đã nghiệm thu theo sổ. |
| 3 | AI-OPS, AI-HISTORY và UI-UAT có bằng chứng trên main. Ca UAT thủ công thực hiện theo từng vai trò và thiết bị trên bản tích hợp cuối. |
| 2 | REFUND và NOTIFY có trong checkout chung. Xác minh thực chi COD và gửi thông báo thật mặc định tắt. |
| 1 | SHOP-12 có bản xem trước tám trang và FAQ trên dev/test. Công bố chờ duyệt nội dung. |
| 1 | BACKUP có manifest và diễn tập đa store trên fixture. Vận hành thật chờ duyệt. |
| 2 | AUTH-LIVE và PAY-LIVE còn đầu vào môi trường. |

## Đầu vào cần bổ sung để gom hết

| Hạng mục | Việc cần chốt một lần |
|---|---|
| NOTIFY | Chốt quyết định 11 về nhóm Customer được nhận và tài khoản bị khóa. Fixture thử hai chế độ chọn toàn bộ Customer hoạt động hoặc một danh sách đã chọn, loại tài khoản bị khóa tại thời điểm gửi. |
| SHOP-12 | Duyệt tám trang, kênh liên hệ, địa chỉ/pin và nguồn FAQ để công bố. [Bản xem trước và nội dung cần duyệt](SHOP-12-ket-qua.md) |
| BACKUP | Chỉ định người được tạo/tải, nơi lưu, quota và thời gian lưu. Diễn tập trên bản phát hành gồm MariaDB, MongoDB và ảnh. Bản phát hành có REFUND phải bao phủ ledger V12/V13 và nguồn chứng từ theo hợp đồng khôi phục của bên vận hành. |
| AUTH-LIVE | Cần client Google/GitHub test, callback, Redis, Mailpit/SMTP thử và tài khoản thử. |
| PAY-LIVE | Cần merchant MoMo Sandbox và HTTPS/IPN. Hoàn MoMo được kiểm riêng sau khi xác nhận năng lực refund/query của merchant. |

Đợt nghiệm thu chung có thể đi qua mua COD, RETURN, REFUND fixture, NOTIFY fixture, AI-OPS, AI-HISTORY và UAT theo từng ca. Đánh dấu ca dùng nguồn thực độc lập hoặc bên thứ ba theo đúng phạm vi thử. [UI-UAT](UI-UAT-ket-qua.md) · [REFUND](REFUND-ket-qua.md) · [NOTIFY](NOTIFY-ket-qua.md)

Kiểm JDK 21 trên bản gom ghi **358 PASS, 0 FAIL** theo các suite Maven mặc định, MariaDB, KPI và migration, gồm hai lượt WebKit REFUND và NOTIFY. Flyway fresh/upgrade V14 và package đạt. [Kết quả và phạm vi](../qa/NOTIFY/verification.json) · [Manifest bản gom](../qa/NOTIFY/source.json)

Hồi quy AI chạy riêng **22 PASS, 0 FAIL** với MariaDB, MongoDB và WebKit trên cùng source. Có AI-OPS bật/tắt và lịch sử tư vấn online/offline. Hai ca AI-HISTORY về schema baseline V11 và diễn tập restore bằng mongosh giữ bằng chứng cũ; kiểm trên V14 ở lượt này gồm migration chung và các ca lịch sử chọn lọc. [Log AI tích hợp](../qa/NOTIFY/ai-regression/integration.txt) · [Log WebKit AI](../qa/NOTIFY/ai-regression/browser.txt)

Sau khi bổ sung SHOP-12, Maven mặc định đạt **274 PASS**, **174 SKIP**. Suite SHOP-12 và hồi quy AI-OPS đạt **18 PASS** với MariaDB và WebKit. Cả hai lượt đều có **0 FAIL**. [Bằng chứng SHOP-12](../qa/SHOP-12/verification.json)

Sau khi bổ sung phần fixture BACKUP, Maven mặc định đạt **278 PASS**, **175 SKIP**, package thành công. Suite BACKUP đạt **5 PASS**, gồm restore SQL V14, BSON MongoDB và ảnh SKU. Cả hai lượt đều có **0 FAIL**. [Bằng chứng BACKUP](../qa/BACKUP/verification.json)
