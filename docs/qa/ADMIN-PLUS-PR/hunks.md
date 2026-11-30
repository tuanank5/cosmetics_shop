# ADMIN-PLUS — candidate diff hunks

## 1

    diff --git a/src/main/java/com/beautyshop/controller/admin/AdminLuaChon_Controller.java b/src/main/java/com/beautyshop/controller/admin/AdminLuaChon_Controller.java
    @@ -0,0 +1,26 @@
    diff --git a/src/main/java/com/beautyshop/dto/PhieuGiamGia_Form.java b/src/main/java/com/beautyshop/dto/PhieuGiamGia_Form.java
    @@ -90,0 +91,5 @@ public class PhieuGiamGia_Form {
    diff --git a/src/main/java/com/beautyshop/repository/LuaChonQuanTri_Repository.java b/src/main/java/com/beautyshop/repository/LuaChonQuanTri_Repository.java
    @@ -0,0 +1,57 @@
    diff --git a/src/main/java/com/beautyshop/repository/PhieuGiamGia_Repository.java b/src/main/java/com/beautyshop/repository/PhieuGiamGia_Repository.java
    @@ -203,0 +204,5 @@ public class PhieuGiamGia_Repository {
    diff --git a/src/main/java/com/beautyshop/service/PhieuGiamGia_Service.java b/src/main/java/com/beautyshop/service/PhieuGiamGia_Service.java
    @@ -77,0 +78 @@ public class PhieuGiamGia_Service {
    @@ -112,0 +114,11 @@ public class PhieuGiamGia_Service {
    diff --git a/src/main/resources/static/css/admin.css b/src/main/resources/static/css/admin.css
    @@ -294,0 +295,15 @@ body:has(> .admin-footer) { display: flex; flex-direction: column; min-height: 1
    diff --git a/src/main/resources/static/js/admin-picker.js b/src/main/resources/static/js/admin-picker.js
    @@ -0,0 +1,139 @@
    diff --git a/src/main/resources/templates/admin/voucher/form.html b/src/main/resources/templates/admin/voucher/form.html
    @@ -23,5 +23,10 @@
    @@ -55,0 +61 @@
    diff --git a/src/test/java/com/beautyshop/integration/PhieuGiamGia_MariaDb_Test.java b/src/test/java/com/beautyshop/integration/PhieuGiamGia_MariaDb_Test.java
    @@ -62,0 +63,11 @@ class PhieuGiamGia_MariaDb_Test {

## 2

    diff --git a/src/main/java/com/beautyshop/service/NguoiDung_Service.java b/src/main/java/com/beautyshop/service/NguoiDung_Service.java
    @@ -112,0 +113,3 @@ public class NguoiDung_Service {
    diff --git a/src/main/resources/templates/admin/user/list.html b/src/main/resources/templates/admin/user/list.html
    @@ -52 +52,2 @@
    @@ -67,2 +68,2 @@
    diff --git a/src/test/java/com/beautyshop/service/ThuTaiKhoan_MariaDb_Test.java b/src/test/java/com/beautyshop/service/ThuTaiKhoan_MariaDb_Test.java
    @@ -42,0 +43,16 @@ class ThuTaiKhoan_MariaDb_Test {

## 3

    diff --git a/src/main/java/com/beautyshop/controller/TuyChonThu_Controller.java b/src/main/java/com/beautyshop/controller/TuyChonThu_Controller.java
    @@ -0,0 +1,34 @@
    diff --git a/src/main/java/com/beautyshop/controller/admin/AdminThongBaoKhuyenMai_Controller.java b/src/main/java/com/beautyshop/controller/admin/AdminThongBaoKhuyenMai_Controller.java
    @@ -21 +21,4 @@ class AdminThongBaoKhuyenMai_Controller {
    @@ -22,0 +26 @@ class AdminThongBaoKhuyenMai_Controller {
    @@ -24,0 +29,3 @@ class AdminThongBaoKhuyenMai_Controller {
    @@ -26,2 +33,7 @@ class AdminThongBaoKhuyenMai_Controller {
    @@ -32 +44,6 @@ class AdminThongBaoKhuyenMai_Controller {
    @@ -46,2 +63,9 @@ class AdminThongBaoKhuyenMai_Controller {
    @@ -50,0 +75,8 @@ class AdminThongBaoKhuyenMai_Controller {
    @@ -52 +84 @@ class AdminThongBaoKhuyenMai_Controller {
    @@ -54 +86,6 @@ class AdminThongBaoKhuyenMai_Controller {
    diff --git a/src/main/java/com/beautyshop/dto/ThongBaoKhuyenMai_Form.java b/src/main/java/com/beautyshop/dto/ThongBaoKhuyenMai_Form.java
    @@ -12 +12,2 @@ public record ThongBaoKhuyenMai_Form(
    @@ -13,0 +15,9 @@ public record ThongBaoKhuyenMai_Form(
    diff --git a/src/main/java/com/beautyshop/repository/PhieuGiamGia_Repository.java b/src/main/java/com/beautyshop/repository/PhieuGiamGia_Repository.java
    @@ -78,0 +79 @@ public class PhieuGiamGia_Repository {
    diff --git a/src/main/java/com/beautyshop/repository/ThongBaoKhuyenMai_Repository.java b/src/main/java/com/beautyshop/repository/ThongBaoKhuyenMai_Repository.java
    @@ -39,3 +39,5 @@ public class ThongBaoKhuyenMai_Repository {
    @@ -46,0 +49,6 @@ public class ThongBaoKhuyenMai_Repository {
    @@ -48,0 +57,7 @@ public class ThongBaoKhuyenMai_Repository {
    @@ -51 +66 @@ public class ThongBaoKhuyenMai_Repository {
    @@ -59 +74 @@ public class ThongBaoKhuyenMai_Repository {
    @@ -67 +82,6 @@ public class ThongBaoKhuyenMai_Repository {
    @@ -69,0 +90 @@ public class ThongBaoKhuyenMai_Repository {
    @@ -74 +95 @@ public class ThongBaoKhuyenMai_Repository {
    @@ -77 +98 @@ public class ThongBaoKhuyenMai_Repository {
    @@ -113 +134 @@ public class ThongBaoKhuyenMai_Repository {
    diff --git a/src/main/java/com/beautyshop/security/Security_Config.java b/src/main/java/com/beautyshop/security/Security_Config.java
    @@ -76 +76 @@ public class Security_Config {
    diff --git a/src/main/java/com/beautyshop/service/GuiThuQuangCao_Worker.java b/src/main/java/com/beautyshop/service/GuiThuQuangCao_Worker.java
    @@ -0,0 +1,175 @@
    diff --git a/src/main/java/com/beautyshop/service/PhieuGiamGia_Service.java b/src/main/java/com/beautyshop/service/PhieuGiamGia_Service.java
    @@ -157 +157 @@ public class PhieuGiamGia_Service {
    diff --git a/src/main/java/com/beautyshop/service/ThongBaoKhuyenMai_Service.java b/src/main/java/com/beautyshop/service/ThongBaoKhuyenMai_Service.java
    @@ -34,0 +35,2 @@ public class ThongBaoKhuyenMai_Service {
    @@ -37 +39,3 @@ public class ThongBaoKhuyenMai_Service {
    @@ -46,0 +51,8 @@ public class ThongBaoKhuyenMai_Service {
    @@ -47,0 +60 @@ public class ThongBaoKhuyenMai_Service {
    @@ -59 +72 @@ public class ThongBaoKhuyenMai_Service {
    @@ -61 +74,4 @@ public class ThongBaoKhuyenMai_Service {
    @@ -70 +86,6 @@ public class ThongBaoKhuyenMai_Service {
    @@ -72,2 +93,5 @@ public class ThongBaoKhuyenMai_Service {
    @@ -75,3 +99,4 @@ public class ThongBaoKhuyenMai_Service {
    @@ -112,0 +138,5 @@ public class ThongBaoKhuyenMai_Service {
    @@ -119,0 +150,6 @@ public class ThongBaoKhuyenMai_Service {
    @@ -174 +210,4 @@ public class ThongBaoKhuyenMai_Service {
    diff --git a/src/main/java/com/beautyshop/service/ThuQuangCao_Service.java b/src/main/java/com/beautyshop/service/ThuQuangCao_Service.java
    @@ -0,0 +1,112 @@
    diff --git a/src/main/resources/application.properties b/src/main/resources/application.properties
    @@ -47,0 +48,13 @@ beautyshop.product-images.directory=${BEAUTYSHOP_PRODUCT_IMAGES_DIR:./assets-raw
    diff --git a/src/main/resources/static/css/admin.css b/src/main/resources/static/css/admin.css
    @@ -309,0 +310,4 @@ body:has(> .admin-footer) { display: flex; flex-direction: column; min-height: 1
    diff --git a/src/main/resources/static/js/promo-unsubscribe.js b/src/main/resources/static/js/promo-unsubscribe.js
    @@ -0,0 +1,6 @@
    diff --git a/src/main/resources/templates/admin/voucher/list.html b/src/main/resources/templates/admin/voucher/list.html
    @@ -33,0 +34 @@
    diff --git a/src/main/resources/templates/auth/account.html b/src/main/resources/templates/auth/account.html
    @@ -22,0 +23 @@
    diff --git a/src/main/resources/templates/notification/compose.html b/src/main/resources/templates/notification/compose.html
    @@ -9,0 +10 @@
    @@ -12 +13,21 @@
    @@ -15,2 +36,2 @@
    @@ -19,4 +40,4 @@
    @@ -24,0 +46,4 @@
    @@ -26,0 +52 @@
    diff --git a/src/main/resources/templates/notification/inbox.html b/src/main/resources/templates/notification/inbox.html
    @@ -7,0 +8 @@
    @@ -11 +12,3 @@
    diff --git a/src/main/resources/templates/notification/preferences.html b/src/main/resources/templates/notification/preferences.html
    @@ -0,0 +1,8 @@
    diff --git a/src/main/resources/templates/notification/preview.html b/src/main/resources/templates/notification/preview.html
    @@ -13 +13,4 @@
    @@ -14,0 +18,12 @@
    @@ -18,0 +34 @@
    diff --git a/src/main/resources/templates/notification/unsubscribe.html b/src/main/resources/templates/notification/unsubscribe.html
    @@ -0,0 +1,6 @@
    diff --git a/src/test/java/com/beautyshop/integration/ThongBaoKhuyenMai_MariaDb_Test.java b/src/test/java/com/beautyshop/integration/ThongBaoKhuyenMai_MariaDb_Test.java
    @@ -37,0 +38,45 @@ class ThongBaoKhuyenMai_MariaDb_Test extends DoiTraFixture {
    @@ -122,0 +168,3 @@ class ThongBaoKhuyenMai_MariaDb_Test extends DoiTraFixture {

## 4

    diff --git a/scripts/backup/.gitignore b/scripts/backup/.gitignore
    @@ -0,0 +1 @@
    diff --git a/scripts/backup/archive.py b/scripts/backup/archive.py
    @@ -0,0 +1,217 @@
    diff --git a/scripts/backup/verify_restore.py b/scripts/backup/verify_restore.py
    @@ -0,0 +1,35 @@
    diff --git a/src/main/java/com/beautyshop/backup/QuanLySaoLuu_Service.java b/src/main/java/com/beautyshop/backup/QuanLySaoLuu_Service.java
    @@ -0,0 +1,164 @@
    diff --git a/src/main/java/com/beautyshop/controller/admin/AdminSaoLuu_Controller.java b/src/main/java/com/beautyshop/controller/admin/AdminSaoLuu_Controller.java
    @@ -0,0 +1,36 @@
    diff --git a/src/main/resources/templates/admin/backups.html b/src/main/resources/templates/admin/backups.html
    @@ -0,0 +1,11 @@
    diff --git a/src/main/resources/templates/fragments/admin-nav.html b/src/main/resources/templates/fragments/admin-nav.html
    @@ -21,0 +22 @@
    diff --git a/src/test/java/com/beautyshop/integration/BanSaoFixture_MariaDb_Test.java b/src/test/java/com/beautyshop/integration/BanSaoFixture_MariaDb_Test.java
    @@ -118,0 +119,14 @@ class BanSaoFixture_MariaDb_Test {

## 5

    diff --git a/docs/03-roadmap-and-team.md b/docs/03-roadmap-and-team.md
    @@ -186,0 +187,4 @@ Owner nghiệm thu **RETURN DONE** trong phạm vi fixture của PR #20 tại `1
    diff --git a/docs/DECISIONS.md b/docs/DECISIONS.md
    @@ -185,0 +186,4 @@ Theo yêu cầu CORE-01, mỗi loại đối tượng có sequence MariaDB riên
    diff --git a/docs/deployment/08-promotional-email.md b/docs/deployment/08-promotional-email.md
    @@ -0,0 +1,22 @@
    diff --git a/docs/deployment/09-real-backup.md b/docs/deployment/09-real-backup.md
    @@ -0,0 +1,58 @@
    diff --git a/docs/design/02-erd.md b/docs/design/02-erd.md
    @@ -251,0 +252,6 @@ V10 tạo `thu_trang_thai_tai_khoan`. Hai FK trỏ về Admin và tài khoản 
    diff --git a/docs/qa/ADMIN-PLUS-FINAL/browser/browser.json b/docs/qa/ADMIN-PLUS-FINAL/browser/browser.json
    @@ -0,0 +1,10 @@
    diff --git a/docs/qa/ADMIN-PLUS-FINAL/browser/concurrent.txt b/docs/qa/ADMIN-PLUS-FINAL/browser/concurrent.txt
    @@ -0,0 +1,3 @@
    diff --git a/docs/qa/ADMIN-PLUS-FINAL/browser/initial.txt b/docs/qa/ADMIN-PLUS-FINAL/browser/initial.txt
    @@ -0,0 +1,3 @@
    diff --git a/docs/qa/ADMIN-PLUS-FINAL/browser/integration.txt b/docs/qa/ADMIN-PLUS-FINAL/browser/integration.txt
    @@ -0,0 +1,3 @@
    diff --git a/docs/qa/ADMIN-PLUS-FINAL/default-skipped.txt b/docs/qa/ADMIN-PLUS-FINAL/default-skipped.txt
    @@ -0,0 +1,188 @@
    diff --git a/docs/qa/ADMIN-PLUS-FINAL/integration.txt b/docs/qa/ADMIN-PLUS-FINAL/integration.txt
    @@ -0,0 +1,9 @@
    diff --git a/docs/qa/ADMIN-PLUS-FINAL/maven-initial.txt b/docs/qa/ADMIN-PLUS-FINAL/maven-initial.txt
    @@ -0,0 +1,2 @@
    diff --git a/docs/qa/ADMIN-PLUS-FINAL/maven-package.txt b/docs/qa/ADMIN-PLUS-FINAL/maven-package.txt
    @@ -0,0 +1 @@
    diff --git a/docs/qa/ADMIN-PLUS-FINAL/maven-test.txt b/docs/qa/ADMIN-PLUS-FINAL/maven-test.txt
    @@ -0,0 +1,2 @@
    diff --git a/docs/qa/ADMIN-PLUS-FINAL/security/integration.txt b/docs/qa/ADMIN-PLUS-FINAL/security/integration.txt
    @@ -0,0 +1,4 @@
    diff --git a/docs/qa/ADMIN-PLUS/.gitignore b/docs/qa/ADMIN-PLUS/.gitignore
    @@ -0,0 +1,2 @@
    diff --git a/docs/qa/ADMIN-PLUS/archive_fixture.py b/docs/qa/ADMIN-PLUS/archive_fixture.py
    @@ -0,0 +1,106 @@
    diff --git a/docs/qa/ADMIN-PLUS/browser.cjs b/docs/qa/ADMIN-PLUS/browser.cjs
    @@ -0,0 +1,77 @@
    diff --git a/docs/qa/ADMIN-PLUS/browser.json b/docs/qa/ADMIN-PLUS/browser.json
    @@ -0,0 +1,10 @@
    diff --git a/docs/qa/ADMIN-PLUS/integration.txt b/docs/qa/ADMIN-PLUS/integration.txt
    @@ -0,0 +1,9 @@
    diff --git a/docs/qa/ADMIN-PLUS/results.json b/docs/qa/ADMIN-PLUS/results.json
    @@ -0,0 +1,65 @@
    diff --git a/docs/qa/ADMIN-PLUS/run-fixture.ps1 b/docs/qa/ADMIN-PLUS/run-fixture.ps1
    @@ -0,0 +1,11 @@
    diff --git a/docs/qa/ADMIN-PLUS/verify-maven.ps1 b/docs/qa/ADMIN-PLUS/verify-maven.ps1
    @@ -0,0 +1,45 @@
    diff --git a/docs/requirements/01-srs.md b/docs/requirements/01-srs.md
    @@ -73,0 +74,4 @@ Merchant Sandbox, endpoint HTTPS công khai phù hợp IPN, host free-tier thự
    diff --git a/docs/requirements/02-business-rules.md b/docs/requirements/02-business-rules.md
    @@ -46,0 +47,4 @@ VND sử dụng BigDecimal/DECIMAL(15,0). Không suy đoán fee do gateway hoặ
    diff --git a/docs/reviews/ADMIN-PLUS-final-release-gates.md b/docs/reviews/ADMIN-PLUS-final-release-gates.md
    @@ -0,0 +1,128 @@
    diff --git a/docs/reviews/ADMIN-PLUS-release-readiness.md b/docs/reviews/ADMIN-PLUS-release-readiness.md
    @@ -0,0 +1,79 @@
    diff --git a/docs/ui/screenshots/ADMIN-PLUS/backup-1440.png b/docs/ui/screenshots/ADMIN-PLUS/backup-1440.png
    Binary files /dev/null and b/docs/ui/screenshots/ADMIN-PLUS/backup-1440.png differ
    diff --git a/docs/ui/screenshots/ADMIN-PLUS/backup-390.png b/docs/ui/screenshots/ADMIN-PLUS/backup-390.png
    Binary files /dev/null and b/docs/ui/screenshots/ADMIN-PLUS/backup-390.png differ
    diff --git a/src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql b/src/main/resources/db/migration/V17__kenh_khuyen_mai_va_sao_luu.sql
    @@ -0,0 +1,44 @@
    diff --git a/src/test/java/com/beautyshop/bootstrap/LocalDatabaseMigration_MariaDb_Test.java b/src/test/java/com/beautyshop/bootstrap/LocalDatabaseMigration_MariaDb_Test.java
    @@ -50,2 +50,2 @@ class LocalDatabaseMigration_MariaDb_Test {
    diff --git a/src/test/java/com/beautyshop/integration/HoanTienMigration_MariaDb_Test.java b/src/test/java/com/beautyshop/integration/HoanTienMigration_MariaDb_Test.java
    @@ -14 +14 @@ class HoanTienMigration_MariaDb_Test {
    @@ -16 +16 @@ class HoanTienMigration_MariaDb_Test {
    @@ -48 +48 @@ class HoanTienMigration_MariaDb_Test {
    diff --git a/src/test/java/com/beautyshop/integration/KhuyenMaiEmail_MariaDb_Test.java b/src/test/java/com/beautyshop/integration/KhuyenMaiEmail_MariaDb_Test.java
    @@ -0,0 +1,256 @@
