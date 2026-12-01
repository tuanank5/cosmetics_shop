& "$maria/mariadb.exe" @sql cart_01_test --execute="INSERT INTO nguoi_dung(email,mat_khau_bam,ho_ten,vai_tro) SELECT 'admin@example.invalid',mat_khau_bam,'Fixture Admin','ADMIN' FROM nguoi_dung WHERE ma_nguoi_dung=1; INSERT INTO don_hang (ma_don_hang_hien_thi,ma_nguoi_dung,ten_nguoi_nhan,sdt_nguoi_nhan,dia_chi_khi_dat,tam_tinh,tong_thanh_toan,trang_thai,phuong_thuc_thanh_toan) VALUES('QA-INTEGRATION',1,'Fixture','0000000000','Fixture',100000,125000,'DELIVERED','COD'); INSERT INTO yeu_cau_doi_tra(ma_don_hang,ma_nguoi_dung,trang_thai,ly_do,loai_yeu_cau) VALUES(1,1,'PENDING','Fixture','DOI_HANG');"
if ($LASTEXITCODE) {throw 'Support fixture seed failed'}
$probe=@'
SELECT VERSION();
SELECT version FROM lich_su_vector WHERE version='22' AND success=1;
SET @v=VEC_FromText(CONCAT('[1,',REPEAT('0,',1534),'0]'));
INSERT INTO chi_muc_tu_van(ma_doan,loai_nguon,ma_nguon,sku,slug,thu_tu,bam_noi_dung,cap_nhat,mo_hinh,so_chieu,cong_khai,vector_nguon)
VALUES ('product:fixture-a:0','product','product:fixture-a','FIXTURE-A','fixture-a',0,SHA2('Fixture Serum',256),UTC_TIMESTAMP(6),'text-embedding-3-small',1536,TRUE,@v);
SELECT sku FROM chi_muc_tu_van WHERE VEC_DISTANCE_COSINE(vector_nguon,@v)=0;
'@
$vector=$probe | & "$maria/mariadb.exe" @sql --batch --skip-column-names cart_01_test
if($LASTEXITCODE -or '22' -notin $vector -or 'FIXTURE-A' -notin $vector){throw 'Native vector check failed'}
$vector | Set-Content -Encoding utf8 docs/qa/09-INTEGRATION/vector.txt
& node docs/qa/09-INTEGRATION/browser.mjs $site
