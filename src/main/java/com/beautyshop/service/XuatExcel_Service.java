package com.beautyshop.service;

import com.beautyshop.analytics.Analytics_Service;
import com.beautyshop.dto.BoLocThongKe_Form;
import com.beautyshop.dto.BoLocXuatExcel;
import com.beautyshop.repository.BaoCaoExcel_Repository;
import com.beautyshop.repository.DanhGia_Store;
import com.beautyshop.repository.DonHang_Repository;
import com.beautyshop.repository.ThongKe_Repository;
import com.beautyshop.service.BaoCaoExcel_Writer.Bang;
import java.time.*;
import java.util.*;
import java.util.concurrent.Semaphore;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.server.ResponseStatusException;
import static com.beautyshop.service.BaoCaoExcel_Writer.*;

@Service
@PreAuthorize("hasRole('ADMIN')")
public class XuatExcel_Service {
    private static final int LIMIT=MAX_ROWS+1;
    public static final Set<String> MODULES=Set.of("orders","products","payments","revenue","users","vouchers",
        "returns","refunds","inventory","reviews","knowledge","rag","analytics");
    private final BaoCaoExcel_Repository repository;
    private final DonHang_Repository orders;
    private final ThongKe_Repository statistics;
    private final ThongKe_Service report;
    private final Analytics_Service analytics;
    private final DanhGia_Store reviews;
    private final BaoCaoExcel_Writer writer;
    private final SuKienQuanTri_Service audit;
    private final Semaphore slots=new Semaphore(2);

    public XuatExcel_Service(BaoCaoExcel_Repository repository,DonHang_Repository orders,ThongKe_Repository statistics,
            ThongKe_Service report,Analytics_Service analytics,DanhGia_Store reviews,BaoCaoExcel_Writer writer,SuKienQuanTri_Service audit) {
        this.repository=repository;this.orders=orders;this.statistics=statistics;this.report=report;
        this.analytics=analytics;this.reviews=reviews;this.writer=writer;this.audit=audit;
    }
    public record Tep(byte[] bytes,String filename) {}

    @Transactional(isolation=Isolation.REPEATABLE_READ,timeout=30)
    public Tep export(String module,BoLocXuatExcel filter,boolean all) {
        if(!MODULES.contains(module))throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        if(module.equals("knowledge") && !all && filter.text("state",20).isEmpty()) {
            var values=new LinkedHashMap<>(filter.values());values.put("state",List.of("DRAFT"));
            filter=new BoLocXuatExcel(Collections.unmodifiableMap(values));
        }
        if(!slots.tryAcquire())throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Đang có báo cáo khác được tạo. Hãy thử lại sau.");
        try {
            var actor=audit.phienAdminHieuLuc();
            var event=audit.batDau(SuKienQuanTri_Service.HanhDong.REPORT_EXPORT,"REPORT_"+module.toUpperCase(Locale.ROOT),actor.getMaNguoiDung());
            var meta=new LinkedHashMap<String,String>();
            meta.put("Phạm vi",all?"Toàn bộ dữ liệu được cấp quyền":"Toàn bộ kết quả khớp bộ lọc, không giới hạn ở trang đang xem");
            // Search terms may contain an email or other private input. Describe fields and a digest only.
            meta.put("Bộ lọc",filter.values().isEmpty()?"Không có bộ lọc; kỳ báo cáo mặc định 30 ngày nếu áp dụng":
                "Trường lọc: "+String.join(", ",filter.values().keySet())+"; mã đối chiếu: "+ChiMucVector_Repository.hash(filter.values().toString()).substring(0,12));
            meta.put("Giới hạn","10.000 dòng dữ liệu / tệp; vượt giới hạn phải thu hẹp bộ lọc");
            meta.put("Mã audit",event.correlation().toString());
            meta.put("Thời gian","Cột UTC chuyển sang Asia/Ho_Chi_Minh. Ngày tạo tài khoản legacy giữ giờ nguồn.");
            meta.put("Tiền tệ","VND; dữ liệu mô phỏng không phải thực thu");
            var tables=switch(module) {
                case "orders" -> orderTables(filter);
                case "payments" -> List.of(new Bang("Thanh toán",List.of(text("don","Mã đơn"),text("lan","Mã lần thanh toán"),text("cong","Cổng"),
                    money("so_tien","Số tiền"),text("trang_thai","Trạng thái"),utc("ngay_tao","Ngày tạo"),utc("ngay_thanh_toan","Ngày thu"),text("moi_truong","Môi trường")),orders.xuatThanhToan(filter.orders(),filter.id("orderId"),LIMIT)));
                case "products","inventory" -> List.of(new Bang("Sản phẩm và tồn",List.of(text("ma_sp","Mã SP"),text("sku","SKU"),text("san_pham","Tên sản phẩm"),
                    text("bien_the","Biến thể"),text("thuong_hieu","Thương hiệu"),text("danh_muc","Danh mục"),money("gia_ban","Giá bán"),
                    number("ton","Tồn thực tế"),number("giu","Tồn giữ"),number("kha_dung","Tồn khả dụng"),text("kinh_doanh","Trạng thái kinh doanh")),repository.products(filter.catalog(),filter.id("product"),LIMIT)));
                case "users" -> List.of(new Bang("Tài khoản",List.of(text("ma_hien_thi","Mã tài khoản"),text("ho_ten","Họ tên"),text("vai_tro","Vai trò"),
                    text("trang_thai","Trạng thái"),local("ngay_tao","Ngày tạo (giờ nguồn)")),repository.users(filter,LIMIT)));
                case "vouchers" -> List.of(new Bang("Voucher",List.of(text("ma_ap_dung","Mã áp dụng"),text("slot","Loại ưu đãi"),text("loai_giam_gia","Cách giảm"),
                    number("gia_tri_giam","Giá trị (VND hoặc %)"),money("muc_giam_toi_da","Giảm tối đa"),money("don_toi_thieu","Đơn tối thiểu"),
                    number("gioi_han_su_dung","Quota tổng"),number("gioi_han_khach","Quota mỗi khách"),number("so_luot_da_dung","Đã dùng"),
                    number("so_luot_tam_giu","Đang giữ"),utc("bat_dau_luc","Bắt đầu"),utc("ket_thuc_luc","Kết thúc"),text("trang_thai","Trạng thái")),repository.vouchers(filter.catalog(),LIMIT)));
                case "returns" -> List.of(new Bang("Đổi trả theo SKU",List.of(text("ho_so","Mã hồ sơ"),text("don","Mã đơn"),text("trang_thai","Trạng thái"),
                    text("loai","Loại yêu cầu"),utc("ngay_yeu_cau","Ngày yêu cầu"),text("sku","SKU khi mua"),number("so_luong","Lượng yêu cầu")),repository.returns(filter.id("orderId"),LIMIT)));
                case "refunds" -> List.of(new Bang("Hoàn tiền",List.of(text("don","Mã đơn"),text("lan","Mã lần thanh toán"),text("yeu_cau","Mã yêu cầu hoàn"),
                    text("cong_thanh_toan","Cổng"),text("trang_thai","Trạng thái"),text("nguon_thuc_thu","Nguồn xác minh"),money("so_tien_thuc_thu","Số đã thu"),
                    money("so_tien_yeu_cau","Số yêu cầu hoàn"),utc("ngay_tao","Ngày tạo"),utc("ngay_thuc_chi","Ngày thực chi"),text("chung_tu","Chứng từ")),repository.refunds(filter.id("orderId"),LIMIT)));
                case "knowledge" -> {
                    if(!filter.text("field",48).isEmpty() && !KienThucSanPham_Service.FIELDS.contains(filter.text("field",48)))throw BoLocXuatExcel.invalid();
                    yield List.of(new Bang("Kiến thức",List.of(text("ma_sp","Mã SP"),text("ten_san_pham","Tên sản phẩm"),text("truong","Trường"),text("noi_dung","Nội dung"),
                        text("url_nguon","Nguồn HTTPS"),text("thi_truong","Thị trường"),date("ngay_doi_chieu","Ngày đối chiếu"),text("trang_thai","Trạng thái"),utc("ngay_duyet","Ngày duyệt")),repository.knowledge(filter,LIMIT)));
                }
                case "rag" -> List.of(new Bang("Tiến độ RAG",List.of(text("slug","Sản phẩm (slug)"),text("ten_san_pham","Tên sản phẩm"),number("phien_ban","Phiên bản"),
                    text("trang_thai","Trạng thái"),number("lan_thu","Số lần thử"),number("so_doan","Số đoạn"),text("mo_hinh","Mô hình"),utc("hen_luc","Lần chạy kế tiếp"),utc("cap_nhat","Cập nhật")),repository.jobs(filter,LIMIT)));
                case "reviews" -> reviewTables(filter,meta);
                case "revenue" -> revenueTables(filter,all,meta);
                case "analytics" -> analyticsTables(filter,all,meta);
                default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            };
            int count=tables.stream().mapToInt(t->t.rows().size()).sum();
            var bytes=writer.write("BeautyShop · "+module,meta,tables);
            audit.xuatBaoCao(event,count,ChiMucVector_Repository.hash(filter.values().toString()+":"+all));
            return new Tep(bytes,"beautyshop-"+module+"-"+LocalDate.now(ThongKe_Service.MUI_GIO)+".xlsx");
        } finally {slots.release();}
    }

    private List<Bang> orderTables(BoLocXuatExcel f) {
        var loc=f.orders();var id=f.id("orderId");
        return List.of(new Bang("Tổng hợp đơn",List.of(text("don","Mã đơn"),utc("ngay_tao","Ngày đặt"),text("trang_thai","Trạng thái đơn"),
            text("phuong_thuc","Phương thức"),text("thanh_toan","Trạng thái thanh toán"),money("tam_tinh","Trước giảm hàng"),money("so_tien_giam","Giảm hàng"),
            money("sau_giam","Sau giảm hàng"),money("phi_chuan","Phí giao chuẩn"),money("giam_van_chuyen","Giảm phí giao"),money("phi_van_chuyen","Phí giao thực trả"),
            money("tong_thanh_toan","Tổng thanh toán"),money("hoan_thuc","Đã hoàn thực tế"),money("hoan_mock","Hoàn mô phỏng"),money("hoan_cho","Đang chờ hoàn")),orders.xuatDon(loc,id,LIMIT)),
            new Bang("Chi tiết SKU",List.of(text("don","Mã đơn"),text("sku","SKU khi đặt"),text("san_pham","Sản phẩm khi đặt"),text("bien_the","Biến thể khi đặt"),
                number("so_luong","Số lượng"),money("don_gia","Đơn giá chốt"),money("truoc_giam","Thành tiền trước giảm"),money("giam_hang","Giảm hàng phân bổ"),money("sau_giam","Sau giảm hàng")),orders.xuatChiTiet(loc,id,LIMIT)));
    }

    private ThongKe_Service.Ky period(BoLocXuatExcel f,boolean all) {
        if(all)return new ThongKe_Service.Ky(repository.earliest(),report.homNay(),null);
        var form=new BoLocThongKe_Form();form.setRange(f.text("range",10));form.setFrom(f.date("from"));form.setTo(f.date("to"));
        var errors=new BeanPropertyBindingResult(form,"boLoc");var ky=report.xacDinhKy(form,errors);
        if(errors.hasErrors())throw BoLocXuatExcel.invalid();return ky;
    }
    private static LocalDateTime utcDay(LocalDate day){return day.atStartOfDay(ThongKe_Service.MUI_GIO).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();}

    private List<Bang> revenueTables(BoLocXuatExcel f,boolean all,Map<String,String> meta) {
        var ky=period(f,all);var a=utcDay(ky.tu());var b=utcDay(ky.den().plusDays(1));
        meta.put("Kỳ",ky.tu()+" → "+ky.den());
        meta.put("Chính sách doanh thu","Doanh thu vận hành trong export loại đơn hủy/hết hạn/chờ thu và MOCK. Dòng tiền theo quyết định REFUND bao gồm tiền thật đã xác minh cần xử lý, kể cả đơn hủy; không cộng dòng tiền đó thành doanh thu bán. MOCK bị loại khỏi dòng tiền.");
        var cash=statistics.dongTien(a,b,LIMIT).stream().map(r->row("ngay",r.ngay(),"cong",r.cong(),"thu",r.thu(),"hoan",r.hoan(),"cho",r.cho(),"rong",r.rong())).toList();
        var revenue=statistics.doanhThuTheoNgayThuc(a,b,LIMIT).stream().map(r->row("ngay",r.ngay(),"tien",r.doanhThu(),"don",r.soDon())).toList();
        return List.of(new Bang("Giá trị đặt theo trạng thái",List.of(date("ngay","Ngày đặt"),text("trang_thai","Trạng thái đơn"),number("so_don","Số đơn"),money("truoc_giam","Giá trị trước giảm"),
            money("giam_hang","Giảm hàng"),money("giam_ship","Giảm giao hàng"),money("gia_tri_dat","Giá trị đặt (chưa phải thu)")),repository.ordered(a,b,LIMIT)),
            new Bang("Doanh thu vận hành",List.of(date("ngay","Ngày thu"),money("tien","Doanh thu đủ điều kiện"),number("don","Số đơn đủ điều kiện")),revenue),
            new Bang("Dòng tiền đã xác minh",List.of(date("ngay","Ngày tiền di chuyển"),text("cong","Cổng"),money("thu","Tiền đã thu"),money("hoan","Hoàn thực tế"),money("cho","Đang chờ hoàn"),money("rong","Thu ròng theo dòng tiền")),cash));
    }

    private List<Bang> analyticsTables(BoLocXuatExcel f,boolean all,Map<String,String> meta) {
        var ky=all?new ThongKe_Service.Ky(report.homNay().minusDays(30),report.homNay(),null):period(f,false);
        meta.put("Kỳ",ky.tu()+" → "+ky.den()+"; dữ liệu còn trong retention 30 ngày");
        var data=analytics.baoCao(ky);var rows=data.ngay().stream().map(r->row("ngay",r.ngay(),"phien",r.phien(),"xem",r.luotXem(),"san_pham",r.xemSanPham(),"gio",r.themGio(),"checkout",r.checkout(),"don",r.don())).toList();
        meta.put("Analytics","Chỉ số tổng hợp; không xuất mã consent, mã phiên, tài khoản, truy vấn, IP hoặc nội dung chat.");
        return List.of(new Bang("Analytics theo ngày",List.of(date("ngay","Ngày"),number("phien","Số phiên"),number("xem","Lượt xem"),number("san_pham","Xem sản phẩm"),
            number("gio","Thêm giỏ"),number("checkout","Bắt đầu checkout"),number("don","Đơn hoàn tất")),rows));
    }

    private List<Bang> reviewTables(BoLocXuatExcel f,Map<String,String> meta) {
        var state=f.option("status",DanhGia_Store.TrangThaiLoc.class,DanhGia_Store.TrangThaiLoc.TAT_CA);
        Long stars=f.id("stars");if(stars!=null && stars>5)throw BoLocXuatExcel.invalid();
        var page=reviews.danhSachAdmin(new DanhGia_Store.BoLocDanhGia(state,stars==null?null:stars.intValue(),f.id("product")),PageRequest.of(0,LIMIT));
        if(page.getTotalElements()>MAX_ROWS)throw tooLarge();
        meta.put("Nguồn đánh giá","MongoDB hiện hành; không dùng bảng SQL legacy. Không xuất tên khách hoặc nội dung tự do. Không có snapshot transaction chung giữa MongoDB và MariaDB.");
        var rows=page.stream().map(r->row("ma",r.ma(),"san_pham",Long.toString(r.maSanPham()),"sao",r.soSao(),"trang_thai",r.hienThi()?"Đang hiện":r.daDuyet()?"Đã ẩn":"Chờ duyệt","ngay",r.ngayTao())).toList();
        return List.of(new Bang("Đánh giá",List.of(text("ma","Mã đánh giá"),text("san_pham","ID sản phẩm"),number("sao","Số sao"),text("trang_thai","Trạng thái duyệt"),utc("ngay","Ngày tạo")),rows));
    }
    private static Map<String,Object> row(Object... values) {
        var result=new LinkedHashMap<String,Object>();for(int i=0;i<values.length;i+=2)result.put((String)values[i],values[i+1]);return result;
    }
}
