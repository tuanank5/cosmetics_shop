package com.beautyshop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.LinkedHashMap;
import java.util.Map;

public class DoiTra_Form {
    @NotBlank(message = "Vui lòng nhập lý do đổi trả.")
    @Size(max = 2000, message = "Lý do tối đa 2.000 ký tự.")
    private String lyDo;

    public enum Loai { DOI_HANG, TRA_TOAN_BO }

    private Loai loai = Loai.DOI_HANG;
    public Loai getLoai() { return loai; }
    public void setLoai(Loai loai) { this.loai = loai; }

    private java.util.List<org.springframework.web.multipart.MultipartFile> tep = java.util.List.of();
    public java.util.List<org.springframework.web.multipart.MultipartFile> getTep() { return tep; }
    public void setTep(java.util.List<org.springframework.web.multipart.MultipartFile> tep) { this.tep = tep; }

    private Map<Long, Integer> soLuong = new LinkedHashMap<>();

    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo == null ? null : lyDo.strip(); }
    public Map<Long, Integer> getSoLuong() { return soLuong; }
    public void setSoLuong(Map<Long, Integer> soLuong) { this.soLuong = soLuong; }
}
