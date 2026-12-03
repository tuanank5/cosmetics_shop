package com.beautyshop.service;

import com.beautyshop.dto.VanChuyen_Form;
import com.beautyshop.repository.DonHang_Repository;
import com.beautyshop.repository.VanChuyen_Repository;
import com.beautyshop.repository.VanChuyen_Repository.ThongTin;
import jakarta.validation.Validator;
import java.time.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly=true)
public class VanChuyen_Service {
    private final VanChuyen_Repository repository;
    private final DonHang_Repository orders;
    private final QuyenDonHang_Service ownership;
    private final SuKienQuanTri_Service audit;
    private final Validator validator;
    public VanChuyen_Service(VanChuyen_Repository repository,DonHang_Repository orders,QuyenDonHang_Service ownership,SuKienQuanTri_Service audit,Validator validator) {
        this.repository=repository;this.orders=orders;this.ownership=ownership;this.audit=audit;this.validator=validator;
    }
    public record View(ThongTin shipment,List<VanChuyen_Repository.Event> history) {}
    @PreAuthorize("hasRole('ADMIN')")
    public View xemAdmin(long order){return new View(repository.find(order).orElse(null),repository.history(order));}
    @PreAuthorize("hasRole('CUSTOMER')")
    public View xemCustomer(long order){ownership.kiemTraSoHuu(order);return new View(repository.find(order).orElse(null),repository.history(order));}

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public boolean update(long order,VanChuyen_Form form) {
        audit.phienAdminHieuLuc();
        var currentOrder=orders.timDon(order,true).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(currentOrder.trangThai()!=com.beautyshop.order.OrderStatus.SHIPPING)throw new IllegalArgumentException("Chỉ sửa vận chuyển khi đơn đang giao.");
        var before=repository.find(order).orElseThrow(()->new IllegalArgumentException("Đơn chưa được bàn giao vận chuyển."));
        form.setMaVanDon(clean(form.getMaVanDon()));form.setDonViVanChuyen(clean(form.getDonViVanChuyen()));form.setGhiChuGiaoThatBai(clean(form.getGhiChuGiaoThatBai()));
        if(!validator.validate(form).isEmpty() || (form.getMaVanDon()==null)!=(form.getDonViVanChuyen()==null))
            throw new IllegalArgumentException("Nhập mã vận đơn cùng đơn vị vận chuyển, trong giới hạn cho phép.");
        var utc=form.getBanGiaoLuc()==null?null:form.getBanGiaoLuc().atZone(ThongKe_Service.MUI_GIO).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
        if((utc!=null && utc.isAfter(LocalDateTime.now(ZoneOffset.UTC))) || (form.getNgayDuKien()!=null && form.getBanGiaoLuc()!=null && form.getNgayDuKien().isBefore(form.getBanGiaoLuc().toLocalDate())))
            throw new IllegalArgumentException("Thời điểm bàn giao không được ở tương lai; ngày dự kiến phải từ ngày bàn giao.");
        if(Objects.equals(before.maVanDon(),form.getMaVanDon()) && Objects.equals(before.donViVanChuyen(),form.getDonViVanChuyen()) && Objects.equals(before.banGiaoLuc(),utc)
                && Objects.equals(before.ngayDuKien(),form.getNgayDuKien()) && Objects.equals(before.ghiChuGiaoThatBai(),form.getGhiChuGiaoThatBai()))return false;
        if(before.phienBan()!=form.getPhienBan())throw new ResponseStatusException(HttpStatus.CONFLICT,"Vận chuyển đã thay đổi; hãy tải lại trang.");
        var event=audit.batDau(SuKienQuanTri_Service.HanhDong.SHIPPING_UPDATE,"ORDER",order);
        if(!repository.update(order,form,utc))throw new ResponseStatusException(HttpStatus.CONFLICT);
        repository.event(order,event.actor(),"SHIPPING_UPDATE");audit.thanhCong(event,order,before.phienBan(),before.phienBan()+1);return true;
    }
    private static String clean(String value) {
        if(value==null || value.isBlank())return null;
        String text=value.strip();if(text.chars().anyMatch(c->c<32))throw new IllegalArgumentException("Thông tin vận chuyển chứa ký tự không hợp lệ.");return text;
    }
}
