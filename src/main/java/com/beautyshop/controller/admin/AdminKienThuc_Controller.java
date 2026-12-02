package com.beautyshop.controller.admin;

import com.beautyshop.service.KienThucSanPham_Service;
import com.beautyshop.service.KienThucSanPham_Service.Preview;
import com.beautyshop.service.KienThucSanPham_Service.Selection;
import com.beautyshop.dto.DuyetKienThuc_Form;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import java.security.Principal;
import java.time.Instant;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/ai/knowledge")
class AdminKienThuc_Controller {
    private static final String KEY="aiKnowledgePreview";
    private static final String REVIEW_KEY="aiKnowledgeReview";
    private record Pending(Preview preview,String owner,String token,Instant expires) {}
    private record PendingReview(java.util.List<Selection> selections,boolean approve,String owner,String token,Instant expires) {}
    private final KienThucSanPham_Service service;
    AdminKienThuc_Controller(KienThucSanPham_Service service){this.service=service;}

    @GetMapping String page(@RequestParam(defaultValue="") String sku,@RequestParam(defaultValue="") String name,
            @RequestParam(defaultValue="DRAFT") String state,@RequestParam(defaultValue="") String field,
            @RequestParam(defaultValue="") String jobState,@RequestParam(defaultValue="0") int page,Model model){
        try {
            var knowledge=service.knowledge(sku.strip(),name.strip(),state,field,page);
            model.addAttribute("knowledgePage",knowledge);
            model.addAttribute("knowledge",knowledge.rows());
            var groups=new java.util.LinkedHashMap<Object,java.util.List<java.util.Map<String,Object>>>();
            int index=0;
            for(var row:knowledge.rows()) {
                if("DRAFT".equals(row.get("trang_thai")))row.put("form_index",index++);
                groups.computeIfAbsent(row.get("ma_san_pham"),key->new java.util.ArrayList<>()).add(row);
            }
            model.addAttribute("groups",groups.values());
            model.addAttribute("jobs",service.status(jobState));
        } catch(IllegalArgumentException ex) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,"Bộ lọc không hợp lệ.");
        }
        model.addAttribute("sku",sku);model.addAttribute("name",name);model.addAttribute("state",state);
        model.addAttribute("field",field);model.addAttribute("jobState",jobState);
        fieldNames(model);
        return "admin/chat/knowledge";
    }

    private void fieldNames(Model model) {
        model.addAttribute("fieldNames",java.util.Map.of(
            "description_vi","Mô tả","skin_types_vi","Loại da","skin_concerns_vi","Tình trạng da",
            "usage_area_vi","Vùng sử dụng","product_type_vi","Loại sản phẩm","texture_vi","Kết cấu",
            "key_ingredients_vi","Thành phần tiêu biểu","verified_benefits_vi","Công dụng có bằng chứng",
            "how_to_use_vi","Hướng dẫn sử dụng","precautions_vi","Lưu ý"));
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
        return page("","","DRAFT","","",0,model);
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
    @PostMapping("/review/confirm") String confirm(@Valid @ModelAttribute("bulkForm") DuyetKienThuc_Form form,
            BindingResult errors,HttpSession session,Principal principal,Model model,RedirectAttributes flash) {
        session.removeAttribute(REVIEW_KEY);
        if(errors.hasErrors()) {
            flash.addFlashAttribute("error","Lựa chọn không hợp lệ. Tải lại trang và chọn tối đa 50 trường.");
            return "redirect:/admin/ai/knowledge";
        }
        try {
            var selections=form.selections();
            boolean approve="APPROVE".equals(form.getAction());
            model.addAttribute("reviewRows",service.prepareReview(selections,approve));
            String token=java.util.UUID.randomUUID().toString();
            session.setAttribute(REVIEW_KEY,new PendingReview(selections,approve,principal.getName(),token,Instant.now().plusSeconds(900)));
            model.addAttribute("reviewToken",token);
            model.addAttribute("approve",approve);
            fieldNames(model);
            return "admin/chat/knowledge-confirm";
        } catch(IllegalArgumentException ex) {
            flash.addFlashAttribute("error",ex.getMessage());
            return "redirect:/admin/ai/knowledge";
        }
    }

    @PostMapping("/review") String review(@RequestParam String token,@RequestParam(defaultValue="false") boolean confirmed,
            HttpSession session,Principal principal,RedirectAttributes flash) {
        var pending=(PendingReview)session.getAttribute(REVIEW_KEY);
        if(!confirmed || pending==null || !pending.token().equals(token) || !pending.owner().equals(principal.getName())
                || Instant.now().isAfter(pending.expires())) {
            flash.addFlashAttribute("error","Xác nhận không hợp lệ hoặc đã hết hạn. Vui lòng chọn lại.");
            return "redirect:/admin/ai/knowledge";
        }
        session.removeAttribute(REVIEW_KEY);
        try {
            int count=service.reviewBatch(pending.selections(),pending.approve());
            flash.addFlashAttribute("message","Đã "+(pending.approve()?"duyệt ":"từ chối ")+count+" trường trong một giao dịch.");
        } catch(IllegalArgumentException|org.springframework.dao.ConcurrencyFailureException ex) {
            flash.addFlashAttribute("error","Không thay đổi trường nào. Dữ liệu không còn đủ điều kiện hoặc đã thay đổi; tải lại và đối chiếu lại nguồn.");
        }
        return "redirect:/admin/ai/knowledge";
    }

    // Keep old bookmarks from bypassing source attestation and the confirmation step.
    @PostMapping("/review/{id}") String oldReview(@PathVariable long id,RedirectAttributes flash){
        flash.addFlashAttribute("error","Vui lòng chọn trường, đối chiếu nguồn và xác nhận tại giao diện duyệt hàng loạt.");
        return "redirect:/admin/ai/knowledge";
    }
    @PostMapping("/retry") String retry(@RequestParam String slug){
        service.queue(slug);
        return "redirect:/admin/ai/knowledge";
    }
}
