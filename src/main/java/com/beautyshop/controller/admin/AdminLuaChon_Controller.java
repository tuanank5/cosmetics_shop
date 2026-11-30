package com.beautyshop.controller.admin;

import com.beautyshop.repository.LuaChonQuanTri_Repository;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AdminLuaChon_Controller {
    private final LuaChonQuanTri_Repository repository;

    public AdminLuaChon_Controller(LuaChonQuanTri_Repository repository) { this.repository = repository; }

    @PostMapping("/admin/options/{kind}")
    public List<LuaChonQuanTri_Repository.LuaChon> tim(@PathVariable String kind,
            @RequestParam(defaultValue="") String q, @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="") List<String> selected) {
        if (!Set.of("sanPham","danhMuc","thuongHieu","khach","dich","nguoiDung").contains(kind) ||
                page < 0 || q.length() > 190 || selected.size() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return repository.tim(kind,q.strip(),page,selected);
    }
}
