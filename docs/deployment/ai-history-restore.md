# AI-HISTORY · Vận hành MongoDB

## Kích hoạt


Ghi lịch sử và job dọn đều mặc định **OFF**. Cấu hình môi trường theo trạng thái dữ liệu.

| Trạng thái | AI_HISTORY_ENABLED | AI_HISTORY_CLEANUP_ENABLED |
|---|---|---|
| Chưa vận hành lịch sử | false | false |
| Phục vụ Customer và thực hiện D8–D9 | true | true |
| Dừng ghi, còn dữ liệu cần dọn | false | true |

Khi bật một trong hai cờ, đặt `APP_HISTORY_LEDGER_DB` thành tên DB ledger ổn định và `APP_HISTORY_LEDGER_UUID` thành UUID MongoDB của **collection** `bien_nhan_xoa` đã được operator xác minh. DB ledger phải khác DB ứng dụng. Khi thiếu cấu hình hợp lệ, phần tương ứng giữ trạng thái tắt. Trước khi đọc/ghi lịch sử hoặc dọn, store đối chiếu UUID thật và kiểm các index khi khởi tạo. Ledger vắng, bị tạo lại, sai UUID hoặc index không tương thích sẽ chặn thao tác. Runtime chỉ tạo index của hai collection hội thoại trong DB ứng dụng.

Với dữ liệu đang vận hành, xác định ledger cũ từ cấu hình/bản ghi vận hành trước cutover, đối chiếu nguồn backup độc lập, tính đầy đủ của biên nhận và mốc UTC. Giữ cùng ledger qua mọi lần đổi namespace ứng dụng. Trên kết nối operator đã xác thực, dùng hai lệnh chỉ đọc sau với tên DB đã xác định.

```javascript
const ledger = db.getSiblingDB("<ledger đã xác minh>");
ledger.getCollectionInfos({name: "bien_nhan_xoa"})[0].info.uuid
ledger.bien_nhan_xoa.getIndexes()
```

Index bắt buộc gồm unique đầy đủ `{maNguoiDung:1,maCuoc:1}` và TTL đầy đủ `{deletedAt:1}` với `expireAfterSeconds=3888000` (45 ngày). Với triển khai mới chưa có lịch sử hoặc bản sao cần đối soát, operator cấp trước collection và hai index này trong DB độc lập, ghi UUID vào cấu hình triển khai tin cậy. Nếu có lịch sử cũ, thiếu ledger hoặc lệch TTL, giữ fence để xác minh nguồn thay vì tạo ledger thay thế. UUID nhận diện collection; đối soát biên nhận tới mốc cutover vẫn cần bằng chứng riêng. Fencing cả thay đổi DDL đối với ledger trong quá trình đối soát và phục vụ. Chỉ cấp ứng dụng quyền đọc metadata/index, đọc/ghi biên nhận theo phạm vi cần thiết; quyền DDL ledger thuộc operator.

Biên nhận có ID chủ, ID cuộc, schema và thời điểm xóa, ghi có journal ACK. Backup tối đa 30 ngày và chỉ operator được cấp quyền truy cập. Giữ TLS, xác thực Mongo và mã hóa ổ đĩa; tắt log nội dung lệnh Mongo khi có dữ liệu thật. Admin web thấy số liệu dọn tổng hợp.

Job lấy ID cả tài khoản đã khóa theo cursor SQL, mỗi chu kỳ xử lý tối đa 128 owner, mỗi owner tối đa 32 cuộc đến hạn và tối đa 32 lượt/cuộc. Lượt chưa công bố được hoàn tất bằng CAS. Worker lọc owner/cuộc cho từng lệnh, đặt lịch kiểm tin còn hạn tối đa một giờ sau. Xóa hoặc expiry được xử lý trong các lượt quét kế tiếp. Nếu operator xóa vật lý hoặc cấp lại ID tài khoản ngoài ứng dụng, phải dọn/đối soát owner trước trong cả hai kho. Kiểm dashboard Admin và log khi tuổi công việc tới hạn đạt 24 giờ, số lỗi tăng hoặc mốc quét hoàn tất ngừng tiến. Giám sát ngoài tiến trình cần báo khi quá 24 giờ kể từ lần quét thành công. Kiểm backlog sau sự cố và đo tải thực trước khi chọn công suất production.

## Contract với BACKUP

1. Fencing toàn bộ writer/worker, chờ tác vụ đang thực hiện hoàn tất. Chốt mốc UTC tương ứng SQL và Mongo. Sau đó mới xuất BSON và metadata index bằng mongodump cho cả hai collection. Với standalone, hai lần dump riêng chỉ nhất quán khi fence được giữ qua cả hai. Archive gồm taxonomy schema v1, mapping SQL ID không tái dùng, revision, phiên bản Mongo/tools, mốc đồng bộ và manifest. `python scripts/ai-history/backup-manifest.py seal <dump> <source-db> --snapshot-utc <UTC>` tạo manifest SHA-256, schema, timestamp và index. BACKUP phải ký/xác thực manifest độc lập, mã hóa, quản lý khóa và kiểm quyền truy cập.
2. Archive, export và bản phục hồi tạm có thời hạn tối đa 30 ngày. Xóa staging sau diễn tập theo quyền operator. Bản sao ledger độc lập phải bao phủ mọi lần xóa đã ACK tới thời điểm cutover. Giữ ledger đang dùng và hàng rào ghi trong lúc restore. Khôi phục bản ledger cũ đi cùng snapshot có thể hồi sinh dữ liệu. Khi thiếu ledger mới nhất hoặc mất mapping chủ, giữ hệ thống cách ly.
3. Tạo **DB cách ly rỗng** theo mẫu `<prefix>_restore_<32 hex>`. Không trỏ ứng dụng vào DB này. Kiểm chữ ký/nguồn tin cậy, retention archive, mốc UTC, SQL owner và `python scripts/ai-history/backup-manifest.py verify <dump> <source-db>`. Khôi phục hai collection bằng mongorestore với `--stopOnError --nsFrom <source>.* --nsTo <quarantine>.*`. Giữ metadata index từ dump. Không restore đè namespace phục vụ hoặc ledger.
4. Operator cung cấp JSON riêng gồm `schema=1`, `restoreDb`, `ledgerDb`, `ledgerUuid`, `snapshotUtc`, `ledgerVerifiedUtc`, `writesFenced=true` và `ownerIds` là mảng chuỗi ID đã đối soát với SQL. Các mốc và fence phải được xác nhận thực tế. Đặt biến `HISTORY_RESTORE_DB`, `HISTORY_LEDGER_DB`, `HISTORY_LEDGER_UUID` lấy từ cấu hình tin cậy và `HISTORY_RESTORE_MANIFEST`. Chạy `mongosh --norc --file scripts/ai-history/reconcile-restore.js` trên kết nối operator đến Mongo cách ly có thể đọc ledger tin cậy. Dùng cấu hình kết nối an toàn của operator.
5. Script kiểm namespace, tuổi snapshot, sơ đồ owner, index và trạng thái. Xóa cuộc có biên nhận, kiểm pending, bỏ riêng từng tin hết hạn rồi dựng lại maxEnd. Khi lỗi giữa chừng giữ staging cách ly; sửa đầu vào và chạy lại từ staging hoặc bản dump đã xác minh. Kiểm lần hai cho kết quả ổn định, xác minh đọc/ghi sai chủ và request cũ không làm hồi sinh cuộc xóa. Với lỗi integrity không xác định, restore lại trên namespace rỗng khác.
6. BACKUP/owner chịu trách nhiệm proof-of-fence, quyền operator, tính mới/đầy đủ của ledger, ký manifest, quản lý bản sao, theo dõi thời hạn và phê duyệt cutover. Chỉ chuyển kết nối sau khi đạt toàn bộ bước trên và xác minh tên cùng UUID vẫn trỏ về **cùng nguồn biên nhận đầy đủ**. Luôn lọc hạn tại API kể cả khi job dọn đang dừng.

[Quyết định owner](../DECISIONS.md) · [QA fixture](../qa/AI-HISTORY/verification.json)
