# Kiểm toán đầu phiên
Workspace E theo yêu cầu bàn giao. main, HEAD 768d4f7b4ec1ad5e73c4313348bc7ea136d9667c.
COMMITTED: 728810b DATA-AI-01, 4f9e15e DATA-AI-02, 768d4f7 OPENAI-06.
MODIFIED_UNCOMMITTED: 0. STAGED: 0. Cả hai diff --stat trống.
UNTRACKED trước khi ghi báo cáo:
```
.v17-checkout/
docs/prompts/NangCap/01-RETURN-doi-tra-bang-chung-ton-kho.md
docs/prompts/NangCap/02-REFUND-so-tien-hoan-doanh-thu.md
docs/prompts/NangCap/03-REORDER-mua-lai-gia-hien-tai.md
docs/prompts/NangCap/04-AI-gpt-6-luna-semantic-vector.md
docs/prompts/NangCap/05-AI-CHATBOX-the-san-pham-ui.md
docs/prompts/NangCap/06-SHOP-chinh-sach-footer-lien-he.md
docs/prompts/NangCap/07-STAFF-CHAT-realtime-khach-admin.md
docs/prompts/NangCap/08-ADMIN-UX-account-oauth-backup-menu.md
docs/prompts/NangCap/09-INTEGRATION-regression-bao-cao.md
docs/prompts/NangCap/README.md
docs/qa/OPENAI-06/verification.txt
docs/qa/SYNC-GITHUB-MAIN/browser.json
docs/qa/SYNC-GITHUB-MAIN/dependencies.txt
docs/qa/SYNC-GITHUB-MAIN/integration-db.txt
docs/qa/SYNC-GITHUB-MAIN/jdk-maven.txt
docs/qa/SYNC-GITHUB-MAIN/maven-package.txt
docs/qa/SYNC-GITHUB-MAIN/maven-test.txt
docs/qa/SYNC-GITHUB-MAIN/package-assets.txt
docs/qa/SYNC-GITHUB-MAIN/upgrade.txt
docs/qa/SYNC-GITHUB-MAIN/vector.txt
docs/reviews/SYNC-GITHUB-MAIN-dong-bo-local.md
docs/ui/screenshots/SYNC-GITHUB-MAIN/admin.webp
docs/ui/screenshots/SYNC-GITHUB-MAIN/assistant-integrated.webp
docs/ui/screenshots/SYNC-GITHUB-MAIN/customer.webp
```
TESTED trước phiên: báo cáo HEAD ghi 549 phát hiện, 329 chạy, 220 bỏ qua. verification.txt rời ghi 547/219.
NOT_TESTED: kết quả chạy mới chưa có ở thời điểm chụp. BLOCKED: live API chưa có ngân sách.

## Lịch sử tại thời điểm tiếp quản

```
768d4f7 feat(chat): implement grounded conversational beauty advisor
4f9e15e feat(ai): implement automatic product knowledge indexing and csv import
728810b feat(data): enrich verified BeautyShop demo product information
d7c11af fix(ai): retain verified skin matches for acne-related questions
444e429 feat(chat): add evidence-based semantic product recommendations
1682a36 chore: audit and retire legacy OAuth and vector fields
9b0205e Merge pull request #36 from tuanank5/feat/ai-live-openai
078858f fix(ci): align Docker team migration checks with V24
151cab2 fix(ai): use verified sources when the vector index is empty
9fa327c test(ai): verify website RAG and diagnose OpenAI key propagation
```

## File của hai commit triển khai

```
A	docs/qa/DATA-AI-02/REPORT.md
A	docs/qa/DATA-AI-02/data-ai-01-review.csv
A	docs/qa/DATA-AI-02/product-knowledge-template.csv
A	docs/qa/DATA-AI-02/regression-false.txt
A	docs/qa/DATA-AI-02/regression-true.txt
A	docs/qa/OPENAI-06/HANDOFF.md
A	docs/qa/OPENAI-06/REPORT.md
A	docs/qa/OPENAI-06/final.txt
A	docs/qa/OPENAI-06/package.txt
A	docs/qa/OPENAI-06/preservation.json
A	docs/qa/OPENAI-06/provider-compatibility.txt
A	docs/qa/OPENAI-06/scheduler-false.txt
A	docs/qa/OPENAI-06/scheduler-true.txt
M	pom.xml
M	src/main/java/com/beautyshop/ai/AiMetrics.java
M	src/main/java/com/beautyshop/ai/OpenAiRag_Config.java
A	src/main/java/com/beautyshop/ai/OpenAiShoppingAdvisor.java
M	src/main/java/com/beautyshop/ai/RagProvider.java
A	src/main/java/com/beautyshop/ai/ShoppingAdvisor.java
M	src/main/java/com/beautyshop/controller/TuVan_Controller.java
A	src/main/java/com/beautyshop/controller/admin/AdminKienThuc_Controller.java
M	src/main/java/com/beautyshop/controller/admin/AdminTuVan_Controller.java
M	src/main/java/com/beautyshop/repository/TriThuc_Repository.java
M	src/main/java/com/beautyshop/service/ChiMucVector_Repository.java
A	src/main/java/com/beautyshop/service/DongBoTriThuc_Worker.java
M	src/main/java/com/beautyshop/service/KhoTriThuc_Service.java
A	src/main/java/com/beautyshop/service/KienThucSanPham_Service.java
A	src/main/java/com/beautyshop/service/NguCanhTuVan.java
M	src/main/java/com/beautyshop/service/NhuCauTuVan.java
M	src/main/java/com/beautyshop/service/NoiDungTuVan.java
M	src/main/java/com/beautyshop/service/TuVan_Service.java
A	src/main/resources/db/migration/V27__kien_thuc_va_hang_doi.sql
M	src/main/resources/static/css/admin.css
M	src/main/resources/templates/admin/chat/index.html
A	src/main/resources/templates/admin/chat/knowledge.html
M	src/main/resources/templates/chat/index.html
A	src/test/java/com/beautyshop/ai/OpenAiShoppingAdvisorTest.java
M	src/test/java/com/beautyshop/controller/TuVan_ControllerTest.java
A	src/test/java/com/beautyshop/service/DongBoTuDongMariaDbTest.java
A	src/test/java/com/beautyshop/service/KienThucMariaDbTest.java
A	src/test/java/com/beautyshop/service/ShoppingAdvisorMariaDbTest.java
```

verification.txt là log có trước phiên. Các đường dẫn untracked khác được giữ ngoài staging. Không đọc nội dung checkout lồng hoặc backup runtime-private. Demo phục vụ cổng 8080 (PID 12668 ở lần kiểm tra). QA build dùng target/qa-takeover.
