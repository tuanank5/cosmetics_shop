package com.beautyshop.controller.admin;

import com.beautyshop.service.KienThucSanPham_Service;
import com.beautyshop.service.KienThucSanPham_Service.Preview;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import java.time.Instant;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/ai/knowledge")
class AdminKienThuc_Controller {
    private static final String KEY="aiKnowledgePreview";
    private record Pending(Preview preview,String owner,String token,Instant expires) {}
    private final KienThucSanPham_Service service;
    AdminKienThuc_Controller(KienThucSanPham_Service service){this.service=service;}

    @GetMapping String page(Model model){
        model.addAttribute("fieldNames",java.util.Map.of(
            "description_vi","Mô tả","skin_types_vi","Loại da","skin_concerns_vi","Tình trạng da",
            "usage_area_vi","Vùng sử dụng","product_type_vi","Loại sản phẩm","texture_vi","Kết cấu",
            "key_ingredients_vi","Thành phần tiêu biểu","verified_benefits_vi","Công dụng có bằng chứng",
            "how_to_use_vi","Hướng dẫn sử dụng","precautions_vi","Lưu ý"));
        model.addAttribute("jobs",service.status());
        model.addAttribute("knowledge",service.knowledge());
        return "admin/chat/knowledge";
    }
    @GetMapping("/template.csv") ResponseEntity<String> template(){
        return ResponseEntity.ok().header("Content-Type","text/csv;charset=UTF-8")
            .header("Content-Disposition","attachment; filename=product-knowledge-template.csv")
            .body("\uFEFF"+KienThucSanPham_Service.HEADER+"\r\n");
    }
    @PostMapping("/preview") String preview(@RequestParam MultipartFile file,HttpSession session,Principal principal,
                                            Model model){
        session.removeAttribute(KEY);
        try{
            var preview=service.preview(file);
            model.addAttribute("preview",preview);
            if(preview.errors().isEmpty()){
                String token=java.util.UUID.randomUUID().toString();
                session.setAttribute(KEY,new Pending(preview,principal.getName(),token,Instant.now().plusSeconds(900)));
                model.addAttribute("previewId",token);
            }
        }catch(java.io.IOException|IllegalArgumentException|java.io.UncheckedIOException ex){
            model.addAttribute("error","Không đọc được CSV. Kiểm tra mã hóa, dung lượng và các cột theo mẫu.");
        }
        return page(model);
    }
    @PostMapping("/draft") String draft(@RequestParam String previewId,HttpSession session,Principal principal,RedirectAttributes flash){
        var entry=(Pending)session.getAttribute(KEY);
        if(entry==null || !entry.token().equals(previewId) || !entry.owner().equals(principal.getName()) || Instant.now().isAfter(entry.expires()))
            flash.addFlashAttribute("error","Bản xem trước đã hết hạn.");
        else{
            session.removeAttribute(KEY);
            service.save(entry.preview());
            flash.addFlashAttribute("message","Đã lưu các trường mới vào danh sách chờ duyệt.");
        }
        return "redirect:/admin/ai/knowledge";
    }
    @PostMapping("/review/{id}") String review(@PathVariable long id,@RequestParam boolean approve,Principal principal){
        service.review(id,approve,principal.getName());
        return "redirect:/admin/ai/knowledge";
    }
    @PostMapping("/retry") String retry(@RequestParam String slug){
        service.queue(slug);
        return "redirect:/admin/ai/knowledge";
    }
}
