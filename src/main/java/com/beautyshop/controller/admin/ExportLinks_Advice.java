package com.beautyshop.controller.admin;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.util.UriComponentsBuilder;

@ControllerAdvice
public class ExportLinks_Advice {
    @ModelAttribute("excelLinks")
    public Links links(HttpServletRequest request){return new Links(request);}

    public static final class Links {
        private final HttpServletRequest request;
        Links(HttpServletRequest request){this.request=request;}
        public String filtered(String module) {
            if(!com.beautyshop.service.XuatExcel_Service.MODULES.contains(module))throw new IllegalArgumentException();
            var query=new LinkedMultiValueMap<String,String>();
            request.getParameterMap().forEach((key,values)->{
                if(com.beautyshop.dto.BoLocXuatExcel.KEYS.contains(key))
                    query.put(key,Arrays.asList(values));
            });
            String path=request.getRequestURI().substring(request.getContextPath().length());
            var order=java.util.regex.Pattern.compile("^/admin/orders/([1-9][0-9]*)(?:/refunds)?$").matcher(path);
            if(order.matches())query.set("orderId",order.group(1));
            var product=java.util.regex.Pattern.compile("^/admin/catalog/products/([1-9][0-9]*)/variants$").matcher(path);
            if(product.matches())query.set("product",product.group(1));
            if(module.equals("knowledge") && !query.containsKey("state"))query.set("state","DRAFT");
            return UriComponentsBuilder.fromPath("/admin/exports/"+module+".xlsx").queryParams(query).build().encode().toUriString();
        }
        public String all(String module) {
            if(!com.beautyshop.service.XuatExcel_Service.MODULES.contains(module))throw new IllegalArgumentException();
            return "/admin/exports/"+module+".xlsx?all=true";
        }
    }
}
