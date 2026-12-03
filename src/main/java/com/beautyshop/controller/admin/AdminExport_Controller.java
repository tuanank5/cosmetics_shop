package com.beautyshop.controller.admin;

import com.beautyshop.dto.BoLocXuatExcel;
import com.beautyshop.service.XuatExcel_Service;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
class AdminExport_Controller {
    private final XuatExcel_Service service;
    AdminExport_Controller(XuatExcel_Service service){this.service=service;}

    @GetMapping("/admin/exports/{module}.xlsx")
    ResponseEntity<byte[]> download(@PathVariable String module,@RequestParam MultiValueMap<String,String> params) {
        var filter=BoLocXuatExcel.from(params);
        var file=service.export(module,filter,"true".equals(params.getFirst("all")));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(file.filename()).build().toString())
            .header("X-Content-Type-Options","nosniff").contentLength(file.bytes().length).body(file.bytes());
    }
}
