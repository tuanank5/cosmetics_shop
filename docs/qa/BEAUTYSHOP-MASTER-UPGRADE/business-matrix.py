"""Repository evidence map; test results are attached without inferring unrun success."""
import json
from pathlib import Path

root = Path(__file__).resolve().parents[3]
qa = Path(__file__).resolve().parent
# name | route | service | repository | tables | rules | test prefix | priority | remaining scope
data = '''
Đăng ký, đăng nhập|/register,/login|NguoiDung,EmailVerification|NguoiDung|nguoi_dung|BR01;BCrypt;CSRF;session fixation|XacThuc,LoginRedirect|P0|SMTP/OTP thật cần Redis và relay QA
OAuth, xác minh email|/oauth2,/account/security|DanhTinhOAuth,EmailVerification|DanhTinhOAuth|danh_tinh_oauth,nguoi_dung|AUTH-D1–D3;state;nonce;không gộp theo email|XacThucDaPhuongThuc,OAuth2|P0|Google/GitHub thật BLOCKED_EXTERNAL
Tài khoản, địa chỉ, mật khẩu|/account,/admin/users|NguoiDung,DiaChiNguoiDung,MatKhau|NguoiDung,DiaChiNguoiDung,YeuCauDatLaiMatKhau|nguoi_dung,dia_chi_nguoi_dung,yeu_cau_dat_lai_mat_khau|BR18;10 địa chỉ;token 15 phút một lần;thu hồi phiên|XacThuc,MatKhauMoi,ThuTaiKhoan|P0|SMTP production tắt
Catalog, danh mục, thương hiệu|/products,/admin/catalog|CuaHang,DanhMucSanPhamThuongHieu|CuaHang,DanhMucSanPhamThuongHieu|san_pham,danh_muc,thuong_hieu|BR20;BR21;khóa khi còn nghĩa vụ|CuaHang,CatalogDonHang,DanhMucSanPhamThuongHieu|P0|Tải production NOT RUN
Sản phẩm, SKU|/admin/catalog/products|BienTheSanPham,DanhMucSanPhamThuongHieu|BienTheSanPham,SanPham|bien_the_san_pham,san_pham|BR03;SKU ổn định;không xóa nghĩa vụ|BienTheSanPham,CheckoutIntegrity,BusinessPlus|P0|UPDATE SKU có phiên bản và preview đã chạy trên QA
Ảnh sản phẩm|/admin/catalog,/uploads|AnhCatalogUpload,ThuVienAnhSanPham|AnhSanPham|anh_san_pham,san_pham,bien_the_san_pham|MIME;UUID;giới hạn;path traversal|AnhCatalogUpload,ThuVienAnhSanPham,AnhSanPham|P0|Quyền sử dụng nguồn ảnh chưa xác minh lại
Giỏ Guest/Customer|/cart|GioHang|GioHang|gio_hang,chi_tiet_gio_hang,ghi_nhan_gop_gio_hang|BR02;merge đúng một lần;giá hiện tại|GioHang,DonHangCOD|P0|Retention biên nhận gộp theo quyết định hiện hành
Checkout, báo giá|/checkout|DonHang,PhieuGiamGia|DonHang,GioHang|don_hang,chi_tiet_don_hang|BR05;snapshot;server tính;quote đổi cần xác nhận|CheckoutIntegrity,DonHangCOD,CheckoutPages|P0|Không tin giá client
Voucher|/admin/vouchers,/checkout|PhieuGiamGia|PhieuGiamGia|phieu_giam_gia,tam_giu_phieu_giam_gia|BR11;hai slot;quota HELD+USED;VOUCHER-1–3|PhieuGiamGia,DonHangCOD|P0|Giữ chính sách đã duyệt
Đơn COD|/orders,/admin/orders|DonHang|DonHang|don_hang,chi_tiet_don_hang,lan_thanh_toan,ghi_nhan_tru_kho_cod|BR07;transaction;trừ tồn một lần|DonHangCOD,OrderStatePolicy|P0|Provider thật không áp dụng COD
MoMo|/payment/momo|ThanhToanMomo,Momo_Facade|ThanhToanMomo|lan_thanh_toan,tam_giu_ton_kho|BR06–10;HMAC;return không PAID;đối soát|Momo,MomoSignature,MomoReconciliation|P0|SANDBOX/LIVE BLOCKED_EXTERNAL
Tồn kho|/admin/catalog/products/*/variants|TonKho,BienTheSanPham|TonKho,BienTheSanPham|bien_the_san_pham,tam_giu_ton_kho,ghi_nhan_tru_kho_cod|BR03–04;khóa SKU;available=on_hand-reserved|DonHangCOD,BienTheSanPham,InventoryRules|P0|Chỉ quản lý SKU;không FEFO
Hủy đơn|/orders/*/cancel|DonHang,ThanhToanMomo|DonHang,ThanhToanMomo|don_hang,tam_giu_ton_kho,tam_giu_phieu_giam_gia|BR13–14;trước PACKING;release một lần|DonHangCOD,Momo,OrderStatePolicy|P0|Không thay nghĩa vụ refund
Mua lại|/orders/*/reorder|GioHang|GioHang|gio_hang,chi_tiet_gio_hang,don_hang|BR02;idempotency;không sửa đơn gốc|MuaLai,DonHangCOD|P0|Không tự checkout
Vận chuyển|/admin/orders/*,/orders/*|DonHang,VanChuyen|DonHang,VanChuyen|van_chuyen,don_hang,lich_su_van_chuyen|BR15;thủ công;25k/miễn 500k sau giảm|DonHangCOD,ShippingFeePolicy,BusinessPlus|P1|Theo dõi thủ công; tích hợp hãng ngoài chưa được xác nhận
Đánh giá|/orders/*,/admin/reviews|SauMua|MongoDanhGia_Store,DanhGia_Store|Mongo:danh_gia;SQL:chi_tiet_don_hang,don_hang|BR16;DELIVERED;1/item;moderation|SauMua,MongoDanhGia,ReviewBson,AdminDanhGia|P1|Nội dung đọc từ MongoDB, SQL legacy không dùng
Wishlist|/account/wishlist|SauMua|YeuThich|san_pham_yeu_thich|BR18;Customer sở hữu|SauMua,WishlistBadge|P1|Không lộ danh sách khách khác
Đổi trả, kiểm định|/account/returns,/admin/returns|SauMua,KiemDinhDoiTra|DoiTra|yeu_cau_doi_tra,chi_tiet_doi_tra,kien_doi_tra,dong_nhan_doi_tra,nhap_kho_doi_tra|BR17;7 ngày;từng kiện;nhập đủ bán một lần|KiemDinhDoiTra,SauMua|P0|Kiểm kiện vật lý NOT RUN
Hoàn tiền|/orders/*/refunds,/admin/orders/*/refunds|HoanTien|HoanTien|so_hoan_tien,lan_thanh_toan|REFUND-3/13/14;chứng từ độc lập;PENDING khi chưa rõ|HoanTien,NganSachHoanTien,BaoPhuHoanTien|P0|Xác minh COD production tắt;chứng từ thật BLOCKED_EXTERNAL
Chat hỗ trợ|/live-support/api,/account/support|HoTroChung,HoTro|HoTroChung|cuoc_ho_tro_chung,tin_nhan_ho_tro_chung|BR18;ownership;giới hạn nội dung/tần suất|HoTroChung|P1|Kiểm tải websocket production NOT RUN
AI Chatbot, RAG|/chat|TuVan,DongBoTriThuc_Worker|TriThuc,ChiMucVector|chi_muc_tu_van_json,chi_muc_tu_van,dong_bo_tri_thuc;Mongo:lich_su_tu_van|BR19;APPROVED;giá/tồn hiện tại;không hành động;D10 không đưa lịch sử vào prompt|TuVanSemantic,TuVanRag,OpenAi,ShoppingAdvisor,LichSuTuVan|P1|LIVE_NOT_TESTED;không tự bật key/ngân sách
Quản lý kiến thức AI|/admin/ai/knowledge|KienThucSanPham|ChiMucVector|kien_thuc_san_pham,dong_bo_tri_thuc|CSV UTF8/RFC4180;DRAFT;duyệt nguồn;không tự APPROVED|KienThuc,KnowledgeImport,VectorMariaDb,DongBoTuDong|P1|CLI đã có trong phase 3;nguồn chuyên sâu cần Admin đối chiếu
Analytics|/analytics/privacy,/admin/analytics|Analytics|Analytics|lua_chon_phan_tich,su_kien_phan_tich|opt-in;30 ngày;không PII;rút xóa sự kiện;CSRF|Analytics,AdminAnalytics|P0|Lỗi form/redirect đầu vào đã sửa ở phase 4;full-site UAT NOT RUN
Marketing, thông báo|/account/notifications,/admin/notifications|ThongBaoKhuyenMai,ThuQuangCao|ThongBaoKhuyenMai|chien_dich_thong_bao,thong_bao_nguoi_dung,thu_quang_cao|consent email;unsubscribe;quota;UNKNOWN không retry mù|KhuyenMaiEmail,ThongBaoKhuyenMai,ThuTaiKhoanSmtp|P1|Không gửi hàng loạt thật;relay mock không xác nhận Gmail
Dashboard quản trị|/admin/dashboard|ThongKe|ThongKe|don_hang,lan_thanh_toan,so_hoan_tien|phân biệt giá trị đặt/thực thu/hoàn thực/thu ròng|ThongKe,AdminDashboard|P0|Mock không cộng vào thực thu
Import, Export Excel|/admin/catalog/products/import,/admin/exports|CapNhatSkuExcel,NhapCatalog,CatalogXlsx_Reader,XuatExcel,BaoCaoExcel|CapNhatSku,BienNhanNhapCatalog,BaoCaoExcel|bien_nhan_cap_nhat_sku,bien_nhan_nhap_catalog,san_pham,bien_the_san_pham,nhat_ky_quan_tri|CREATE riêng;preview;15 phút;transaction;rollback;export ADMIN/cap/audit|NhapCatalog,CatalogXlsx,AdminNhapCatalog,AdminExcel,BaoCaoExcelWriter,BusinessPlus|P0|Đã kiểm 13 export và UPDATE SKU; nội dung cha ngoài hợp đồng UPDATE SKU
Phân quyền, bảo mật|/admin/**,/account/**,/orders/**|QuyenDonHang,MatKhau|NguoiDung,DonHang|nguoi_dung,dia_chi_nguoi_dung,don_hang|BR18;backend role/ownership;CSRF chỉ trừ IPN|AdminServiceMethodSecurity,XacThuc,AdminCatalogSecurity,MomoHttpContract|P0|Không suy ra an toàn tuyệt đối từ độ phủ test
UI, responsive, accessibility|Customer/Admin templates|GiaoDien_Advice|không áp dụng|không áp dụng|Premium Luxury;focus;validation;responsive|GiaoDienPages,ThongTinCuaHang,AdminDashboard|P1|Chrome 390/768/1440 đã kiểm trên các trang trong business-browser.json và analytics-browser.json; UAT toàn bộ trang chưa chạy;chính sách chưa duyệt giữ DRAFT
'''.strip().splitlines()
pages = [
    ('TaiKhoan_Controller Security_Config','auth/login auth/register'),
    ('BaoMatTaiKhoan_Controller OAuth2LoginSuccess_Handler','auth/security'),
    ('DiaChiNguoiDung_Controller DatLaiMatKhau_Controller','auth/addresses auth/reset-password'),
    ('CuaHang_Controller AdminDanhMucSanPhamThuongHieu_Controller','product/list admin/catalog/list'),
    ('AdminBienTheSanPham_Controller AdminCapNhatSku_Controller','admin/variant/list admin/catalog/update'),
    ('AnhSanPham_Controller ThuVienAnhSanPham_Controller','admin/catalog/form product/detail'),
    ('GioHang_Controller','cart/index'), ('Checkout_Controller','order/checkout'),
    ('AdminPhieuGiamGia_Controller Checkout_Controller','admin/voucher/list order/checkout'),
    ('DonHang_Controller AdminDonHang_Controller','order/detail order/customer-detail'),
    ('Momo_Controller','order/momo-mock order/momo-return'),
    ('AdminBienTheSanPham_Controller','admin/variant/list'),
    ('DonHang_Controller','order/customer-detail'), ('DonHang_Controller','order/customer-detail cart/index'),
    ('AdminDonHang_Controller DonHang_Controller','fragments/shipping order/detail'),
    ('SauMua_Controller AdminSauMua_Controller','order/review admin/user/reviews'),
    ('SauMua_Controller','auth/wishlist'), ('SauMua_Controller AdminSauMua_Controller','return/form return/detail'),
    ('HoanTien_Controller AdminHoanTien_Controller','order/refunds'),
    ('HoTroChung_Controller AdminHoTroChung_Controller','support/live support/room'),
    ('TuVan_Controller LichSuTuVan_Controller','chat/index chat/history'),
    ('AdminKienThuc_Controller','admin/chat/knowledge'), ('Analytics_Controller AdminAnalytics_Controller','shop/analytics-privacy admin/analytics'),
    ('ThongBaoKhuyenMai_Controller AdminThongBaoKhuyenMai_Controller','notification/inbox notification/compose'),
    ('AdminTongQuan_Controller','admin/dashboard'),
    ('AdminNhapCatalog_Controller AdminCapNhatSku_Controller AdminExport_Controller','admin/catalog/import admin/catalog/update fragments/export'),
    ('Security_Config','error/403 auth/login'), ('GiaoDien_Advice ThongTinCuaHang_Controller','fragments/header fragments/footer shop/info shop/faq'),
]
results = {}
for f in sorted(qa.glob('*-results.json')):
    doc = json.loads(f.read_text(encoding='utf-8'))
    for s in doc['suites']:
        results.setdefault(s['name'].split('.')[-1], []).append(dict(phase=doc['phase'], build=doc['build'], **s))
entries = []
for index, line in enumerate(data, 1):
    name, route, services, repos, tables, rules, tests, priority, gap = line.split('|')
    refs = []
    for folder, stems in [('service', services), ('repository', repos)]:
        for stem in stems.split(','):
            refs += [str(p.relative_to(root)).replace('\\','/') for p in (root/'src/main/java/com/beautyshop').rglob(stem+'*.java')]
    prefixes = tests.split(',')
    found = [p for p in (root/'src/test/java').rglob('*.java') if any(p.stem.startswith(x) for x in prefixes)]
    evidence = [dict(test=p.stem, runs=[dict(phase=r['phase'], tests=r['tests'], failures=r['failures'], errors=r['errors'], skipped=r['skipped']) for r in results.get(p.stem,[])]) for p in found]
    controllers, templates=pages[index-1]
    controller_paths=[p.relative_to(root).as_posix() for stem in controllers.split() for p in (root/'src/main/java').rglob(stem+'.java')]
    ui_paths=['src/main/resources/templates/'+t+'.html' for t in templates.split()]
    assert len(controller_paths)==len(controllers.split()) and all((root/p).is_file() for p in ui_paths)
    cases={(p.stem,c['name']) for p in found for r in results.get(p.stem,[]) for c in r['cases']}
    passed={(p.stem,c['name']) for p in found for r in results.get(p.stem,[]) if r['build']=='PASS' for c in r['cases'] if c['status']=='PASS'}
    entries.append(dict(id=index, business=name, completion=dict(review='CODE_REVIEWED',mapped_cases=len(cases),mapped_cases_passed=len(passed)),
        flow=dict(controller_routes=route.split(','), services=services.split(','), repositories=repos.split(','),
                  controllers=controller_paths,database=tables.split(','), ui=ui_paths, security='Security_Config + service ownership/method guards'),
        rules=rules, existing_tests=[str(p.relative_to(root)).replace('\\','/') for p in found],
        test_evidence=evidence, cases_without_passing_run=sorted(' :: '.join(case) for case in cases-passed),
        reproduced_defects=['Analytics form/redirect reproduced and fixed in phase 4'] if index==23 else [], unproven_risks=gap,
        resolution=gap,
        files_to_review_or_edit=sorted(set(refs+controller_paths+ui_paths)), priority=priority))
(qa/'business-matrix.json').write_text(json.dumps(entries,ensure_ascii=False,indent=2),encoding='utf-8')
print(f'{len(entries)} business groups mapped')
