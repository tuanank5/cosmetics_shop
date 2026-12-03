package com.beautyshop.controller.admin;

import com.beautyshop.service.CapNhatSkuExcel_Service;
import jakarta.servlet.http.HttpSession;
import java.util.UUID;
import org.springframework.dao.DataAccessException;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/catalog/products/update")
class AdminCapNhatSku_Controller {
    private static final String KEY=AdminCapNhatSku_Controller.class.getName()+".preview";
    private static final String ROOT="/admin/catalog/products/update";
    private final CapNhatSkuExcel_Service service;
    AdminCapNhatSku_Controller(CapNhatSkuExcel_Service service){this.service=service;}
    @GetMapping String page(HttpSession session,Model model) {
        Object preview=session.getAttribute(KEY);
        if(preview instanceof CapNhatSkuExcel_Service.Preview p)model.addAttribute("preview",p);
        return "admin/catalog/update";
    }
    @GetMapping("/template") ResponseEntity<byte[]> template(@RequestParam(defaultValue="") String productCode) {
        try {
            return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=update-sku.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")).body(service.template(productCode.strip()));
        }catch(IllegalArgumentException ex){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,ex.getMessage());}
    }
    @PostMapping("/preview") String preview(@RequestParam MultipartFile file,HttpSession session,RedirectAttributes flash) {
        session.removeAttribute(KEY);
        try{session.setAttribute(KEY,service.preview(file));}
        catch(IllegalArgumentException ex){flash.addFlashAttribute("error",ex.getMessage());}
        return "redirect:"+ROOT;
    }
    @PostMapping("/confirm") String confirm(@RequestParam UUID id,HttpSession session,RedirectAttributes flash) {
        Object pending=session.getAttribute(KEY);
        if(!(pending instanceof CapNhatSkuExcel_Service.Preview p) || !p.id().equals(id))throw new ResponseStatusException(HttpStatus.CONFLICT);
        try{int count=service.apply(p);flash.addFlashAttribute("message","Đã ghi nhận lô cập nhật "+count+" SKU. Gửi lại cùng xác nhận không cập nhật thêm.");}
        catch(IllegalArgumentException | IllegalStateException | ResponseStatusException ex){flash.addFlashAttribute("error","Lô cập nhật đã hủy. "+(ex instanceof ResponseStatusException?"Dữ liệu hoặc bản xem trước đã thay đổi; hãy tải mẫu mới.":ex.getMessage()));}
        catch(DataAccessException ex){flash.addFlashAttribute("error","Chưa thể cập nhật do dữ liệu đang thay đổi hoặc kết nối lỗi. Lô đã hủy; hãy xem trước lại.");}
        return "redirect:"+ROOT;
    }
}
