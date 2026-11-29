package com.beautyshop.service;

import java.util.EnumMap;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class HoiDapCuaHang_Service {
    private final KhoTriThuc_Service khoTriThuc;

    HoiDapCuaHang_Service(KhoTriThuc_Service khoTriThuc) {
        this.khoTriThuc = khoTriThuc;
    }

    public List<NhomHoiDap> tim(String tuKhoa, ChuDe chuDe) {
        String canTim = chuanHoa(tuKhoa);
        var theoNhom = khoTriThuc.faq().stream()
            .map(nguon -> new HoiDap(xacDinhChuDe(nguon.url()), nguon.tieuDe(), nguon.noiDung(), nguon.url()))
            .filter(bai -> chuDe == null || bai.chuDe() == chuDe)
            .filter(bai -> canTim.isEmpty()
                || chuanHoa(bai.cauHoi()).contains(canTim) || chuanHoa(bai.cauTraLoi()).contains(canTim))
            .collect(Collectors.groupingBy(HoiDap::chuDe, () -> new EnumMap<>(ChuDe.class), Collectors.toList()));
        return theoNhom.entrySet().stream()
            .map(nhom -> new NhomHoiDap(nhom.getKey(), nhom.getValue()))
            .toList();
    }

    private static String chuanHoa(String text) {
        return NoiDungTuVan.chuanHoa(text).strip().replaceAll("(?U)\\s+", " ");
    }

    private static ChuDe xacDinhChuDe(String url) {
        return switch (url) {
            case "/products", "/cart" -> ChuDe.MUA_HANG;
            case "/checkout" -> ChuDe.THANH_TOAN_VAN_CHUYEN;
            case "/account/returns" -> ChuDe.DOI_TRA;
            case "/account/addresses", "/login", "/register" -> ChuDe.TAI_KHOAN;
            default -> ChuDe.KHAC;
        };
    }

    public enum ChuDe {
        MUA_HANG("Mua hàng"),
        THANH_TOAN_VAN_CHUYEN("Thanh toán và vận chuyển"),
        DOI_TRA("Đổi trả"),
        TAI_KHOAN("Tài khoản"),
        KHAC("Khác");

        private final String nhan;

        ChuDe(String nhan) {
            this.nhan = nhan;
        }

        public String nhan() {
            return nhan;
        }
    }

    public record HoiDap(ChuDe chuDe, String cauHoi, String cauTraLoi, String url) {}

    public record NhomHoiDap(ChuDe chuDe, List<HoiDap> baiViet) {}
}
