package com.beautyshop.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

public class VanChuyen_Form {
    @Min(0) private long phienBan;
    @Size(max=100) @Pattern(regexp="(?:[A-Za-z0-9][A-Za-z0-9._/\\-]{0,99})?") private String maVanDon;
    @Size(max=100) private String donViVanChuyen;
    @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) private LocalDateTime banGiaoLuc;
    @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) private LocalDate ngayDuKien;
    @Size(max=500) private String ghiChuGiaoThatBai;
    public long getPhienBan(){return phienBan;} public void setPhienBan(long v){phienBan=v;}
    public String getMaVanDon(){return maVanDon;} public void setMaVanDon(String v){maVanDon=v;}
    public String getDonViVanChuyen(){return donViVanChuyen;} public void setDonViVanChuyen(String v){donViVanChuyen=v;}
    public LocalDateTime getBanGiaoLuc(){return banGiaoLuc;} public void setBanGiaoLuc(LocalDateTime v){banGiaoLuc=v;}
    public LocalDate getNgayDuKien(){return ngayDuKien;} public void setNgayDuKien(LocalDate v){ngayDuKien=v;}
    public String getGhiChuGiaoThatBai(){return ghiChuGiaoThatBai;} public void setGhiChuGiaoThatBai(String v){ghiChuGiaoThatBai=v;}
}
