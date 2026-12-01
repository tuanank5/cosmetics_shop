& "$maria/mariadb.exe" @sql cart_01_test --execute="UPDATE bien_the_san_pham SET url_hinh_anh='/product-images/DEMO-026-B/main.png' WHERE ma_bien_the=1; INSERT INTO bien_the_san_pham (ma_san_pham,sku,ten_bien_the,gia_ban,so_luong_trong_kho,dang_hoat_dong) VALUES (1,'HIDDEN-QA','Invisible',1,3,FALSE); INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) SELECT 'admin@example.invalid',mat_khau_bam,'Fixture Admin','ADMIN' FROM nguoi_dung WHERE ma_nguoi_dung=1;"
if ($LASTEXITCODE) {throw 'Fixture seed failed'}
& node docs/qa/05-AI-CHATBOX/browser.mjs $site
