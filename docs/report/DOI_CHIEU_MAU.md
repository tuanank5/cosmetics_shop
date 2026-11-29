# Đối chiếu khung báo cáo và tài liệu tham khảo

Đã tìm ở docs/references, theo tên gốc trong workspace gồm cả tệp ẩn/bị bỏ qua và theo tên tệp trong lịch sử Git. Chưa thấy report-format.docx, report-sample-cosmetics.pdf hay hai tệp mang tên gốc. Tệp DOCX thấy qua lịch sử là hướng dẫn chạy dự án. Hai cột đầu dưới đây ghi đề cương và phép ánh xạ do người dùng cung cấp. Việc đối chiếu câu chữ, trang, hình và style của bản gốc còn chờ tệp mẫu.

| Mục Word theo brief | Phần PDF theo brief | Nguồn BeautyShop | Đầu ra | Trạng thái |
|---|---|---|---|---|
| Bìa, thông tin nhóm | Dùng dữ liệu dự án | README, roadmap A–D | Bản tổng hợp, PL C | Có tên làm việc; cần danh tính/đơn vị |
| Mục lục | Tạo theo đề cương Word | Heading mới | Bản tổng hợp | Có danh sách và field Word |
| Danh mục hình | Cách trình bày hình | Caption sơ đồ, ảnh chụp | Bản tổng hợp | Có danh sách và field Word |
| Danh mục bảng | Cách tổ chức bảng | Bảng nội dung | Bản tổng hợp | Có danh sách và field Word |
| Lời mở đầu, thuật ngữ | Bối cảnh theo Word | SRS, BR, README | 00-loi-mo-dau.md | Có |
| 1.1 Tổng quan | Chương 1–2 PDF | SRS, ERD, catalog | 01-gioi-thieu.md | Có |
| 1.2 Mục tiêu | Chương 1–2 PDF | SRS, P0/P1 | 01-gioi-thieu.md | Có |
| 1.3 Phạm vi | Chương 1–2 PDF | SRS, roadmap, runbook | 01-gioi-thieu.md | Có |
| 1.4 Yêu cầu chức năng | Chương 1–2 PDF | FR gốc, BR, D26–D34 và code | 01-gioi-thieu.md | Có FR và trạng thái |
| 1.5 Yêu cầu phi chức năng | Chương 1–2 PDF | SRS, SEC-01, test và deployment | 01-gioi-thieu.md | Có NFR và mục tiêu |
| 2.1 Mô hình Use case | Chương 3 PDF, use case | Controller, Security, SRS | 02-phan-tich.md, assets/diagrams | Có sơ đồ UML tổng quát |
| 2.2 Danh sách tác nhân | Chương 3 PDF, Actor | Security_Config, tích hợp | 02-phan-tich.md | Có nhóm và quyền |
| 2.3 Danh sách Use case | Chương 3 PDF, danh sách | Controller/service | 02-phan-tich.md | Có 41 UC |
| 2.4 Đặc tả chức năng | Chương 3 PDF, Actor/System và sơ đồ | Form, service, repository, test | 02-phan-tich.md, assets/diagrams | Có cặp sơ đồ từng UC |
| 3.1 / 3.1.1 Mô hình lớp | Chương 3 PDF, Class Diagram | Entity, DTO, MVC | 03-thiet-ke-va-hien-thuc.md, assets/diagrams | Có sơ đồ theo nhóm |
| 3.1.2 Đặc tả lớp | Chương 3 PDF, thuộc tính/phương thức | Java, metadata | 03-thiet-ke-va-hien-thuc.md | Có kiểu và chữ ký đối chiếu source |
| 3.2 / 3.2.1 EER | Chương 3 PDF, CSDL | ERD v5, DDL | 03-thiet-ke-va-hien-thuc.md, assets/diagrams | Có EER theo nhóm |
| 3.2.2 Mô hình quan hệ | Chương 3 PDF, CSDL | V1–V7, metadata, BSON | 03-thiet-ke-va-hien-thuc.md | Có từ điển 25 bảng và ghi chú Mongo |
| 3.2.3 Toàn vẹn | Chương 3 PDF, CSDL | Constraint, DTO, service | 03-thiet-ke-va-hien-thuc.md | Có bảng ràng buộc |
| 3.3 Điều hướng | Tự xây theo Word | Controller, template, Security | 03-thiet-ke-va-hien-thuc.md, assets/diagrams | Có theo ba vai trò |
| 3.4 Màn hình | Chương 4 PDF, hiện thực | Controller, template, Chrome | 03-thiet-ke-va-hien-thuc.md, assets/screenshots | Có 36 mô tả và 10 ảnh khả dụng |
| 3.5 / 3.5.1 Tài nguyên | Tự xây theo Word | P10, G1–G6, REPORT-01 | 03-thiet-ke-va-hien-thuc.md | Có môi trường |
| 3.5.1.1 Phần cứng | Tự xây theo Word | Môi trường đang dùng | 03-thiet-ke-va-hien-thuc.md | Cần CPU/RAM chi tiết |
| 3.5.1.2 Phần mềm | Tự xây theo Word | POM, Maven, MariaDB, Chrome | 03-thiet-ke-va-hien-thuc.md | Có phiên bản và điều kiện |
| 3.5.2 Tình huống | Tự xây theo Word | Test, P10, AUTH-03, DATA-01, smoke | 03-thiet-ke-va-hien-thuc.md | Có 57 TC có trạng thái |
| 4.1 Kết quả | Chương 5 PDF | FR, checkpoint, Maven | 04-ket-luan.md | Có |
| 4.2 Hạn chế của đồ án | Chương 5 PDF | Gap và giới hạn test | 04-ket-luan.md | Giữ tên thân bài theo yêu cầu |
| 4.3 Hướng phát triển | Chương 5 PDF | Sổ triển khai, FR-019 | 04-ket-luan.md | Có |
| Chương 5 / 5.1–5.6 | Tự xây theo brief | Mô hình một cửa hàng và giả thuyết | 05-khoi-nghiep.md | Có đủ sáu mục |
| Tài liệu tham khảo | Chuẩn Word theo brief | Nguồn nội bộ thực sự dùng | 06-tai-lieu-tham-khao.md | Có nhóm Tiếng Việt |
| Phụ lục | Tự xây theo Word | Runbook, route, test, roadmap, dữ liệu | 07-phu-luc.md và MA_TRAN_TRUY_VET.md | Có |
