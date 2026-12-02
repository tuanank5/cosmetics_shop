package com.beautyshop.controller;

import com.beautyshop.service.ThuVienAnhSanPham_Service;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class ThuVienAnhSanPham_Controller {
    private final ThuVienAnhSanPham_Service thuVienAnh;

    ThuVienAnhSanPham_Controller(ThuVienAnhSanPham_Service thuVienAnh) {
        this.thuVienAnh = thuVienAnh;
    }

    @GetMapping(ThuVienAnhSanPham_Service.URL_PREFIX + "{filename}")
    ResponseEntity<Resource> anh(@PathVariable String filename) {
        var tep = thuVienAnh.anhCongKhai(filename).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var mime = filename.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().cacheControl(CacheControl.noCache()).contentType(mime).body(new FileSystemResource(tep));
    }
}
