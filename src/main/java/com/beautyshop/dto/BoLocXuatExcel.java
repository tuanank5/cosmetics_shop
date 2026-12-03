package com.beautyshop.dto;

import com.beautyshop.order.OrderStatus;
import java.time.LocalDate;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/** Explicit export contract. Pagination and navigation parameters never restrict the dataset. */
public record BoLocXuatExcel(Map<String,List<String>> values) {
    public static final Set<String> KEYS=Set.of("q","active","category","brand","role","status","stars","product",
        "sku","name","state","field","jobState","orderId","method","payment","sort","from","to","range");

    public static BoLocXuatExcel from(Map<String,List<String>> input) {
        String all=input.getOrDefault("all",List.of("false")).getFirst();
        if(!Set.of("true","false").contains(all))throw invalid();
        var data=new LinkedHashMap<String,List<String>>();
        if(!"true".equals(all))input.forEach((key,val)->{
            if(KEYS.contains(key)) {
                if(val.size()>8 || (!key.equals("status") && val.size()!=1))throw invalid();
                data.put(key,List.copyOf(val));
            }
        });
        return new BoLocXuatExcel(Collections.unmodifiableMap(data));
    }
    public String text(String key,int limit) {
        String value=values.getOrDefault(key,List.of("")).getFirst().strip();
        if(value.length()>limit || value.chars().anyMatch(c->c<32))throw invalid();
        return value;
    }
    public Long id(String key) {
        String value=text(key,20);
        if(value.isEmpty())return null;
        try {long id=Long.parseLong(value);if(id>0)return id;}catch(NumberFormatException ignored){}
        throw invalid();
    }
    public Boolean active() {
        String value=text("active",5);
        if(value.isEmpty())return null;
        if(!Set.of("true","false").contains(value))throw invalid();
        return Boolean.valueOf(value);
    }
    public LocalDate date(String key) {
        String value=text(key,10);
        if(value.isEmpty())return null;
        try {var date=LocalDate.parse(value);if(date.getYear()>=1900 && date.getYear()<9999)return date;}catch(RuntimeException ignored){}
        throw invalid();
    }
    public <E extends Enum<E>> E option(String key,Class<E> type,E fallback) {
        String value=text(key,40);
        if(value.isEmpty())return fallback;
        try{return Enum.valueOf(type,value);}catch(IllegalArgumentException ex){throw invalid();}
    }
    public BoLocDonHangAdmin orders() {
        try {
            var states=values.getOrDefault("status",List.of()).stream().filter(s->!s.isBlank()).map(OrderStatus::valueOf).toList();
            return new BoLocDonHangAdmin(states,option("method",BoLocDonHangAdmin.PhuongThuc.class,null),
                option("payment",BoLocDonHangAdmin.ThanhToan.class,null),text("q",80),
                option("sort",BoLocDonHangAdmin.SapXep.class,BoLocDonHangAdmin.SapXep.newest),20,date("from"),date("to"));
        }catch(IllegalArgumentException ex){throw invalid();}
    }
    public BoLocDanhSachAdmin catalog() {return new BoLocDanhSachAdmin(text("q",190),active(),id("category"),id("brand"));}
    public static ResponseStatusException invalid() {return new ResponseStatusException(HttpStatus.BAD_REQUEST,"Bộ lọc xuất Excel không hợp lệ.");}
}
