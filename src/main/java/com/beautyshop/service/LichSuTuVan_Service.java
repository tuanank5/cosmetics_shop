package com.beautyshop.service;

import com.beautyshop.repository.LichSuTuVan_Store;
import com.beautyshop.security.PhienNguoiDung;
import jakarta.annotation.PreDestroy;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LichSuTuVan_Service {
    private final LichSuTuVan_Store store;
    private final boolean enabled;
    private final ThreadPoolExecutor writers = new ThreadPoolExecutor(0, 2, 30, TimeUnit.SECONDS,
        new SynchronousQueue<>(), Thread.ofPlatform().daemon().name("history-write-",0).factory());

    public LichSuTuVan_Service(LichSuTuVan_Store store,@Value("${app.history.enabled:false}") boolean enabled) {
        this.store=store;
        this.enabled=store.activationAllowed(enabled);
    }
    public boolean customer(PhienNguoiDung user) {
        return enabled && user!=null && user.isEnabled() && user.getAuthorities().stream()
            .map(a->a.getAuthority()).toList().equals(java.util.List.of("ROLE_CUSTOMER"));
    }
    private long owner(PhienNguoiDung user) {
        if (!customer(user)) throw new org.springframework.security.access.AccessDeniedException("Customer");
        return user.getMaNguoiDung();
    }
    public String create(PhienNguoiDung user) { return store.create(owner(user)); }
    public LichSuTuVan_Store.Trang<LichSuTuVan_Store.Cuoc> list(PhienNguoiDung user,String before) {
        return store.list(owner(user),before);
    }
    public LichSuTuVan_Store.Trang<LichSuTuVan_Store.Tin> detail(PhienNguoiDung user,String id,int before) {
        return store.detail(owner(user),id,before);
    }
    public boolean delete(PhienNguoiDung user,String id) { return store.delete(owner(user),id); }

    public String save(PhienNguoiDung user,String id,UUID key,String question,Instant asked,TuVan_Service.TraLoi reply) {
        Instant answered=Instant.now();
        long owner=owner(user);
        if(reply.tuChoi() || !NoiDungTuVan.choPhep(question,500) || !NoiDungTuVan.choPhep(reply.noiDung(),4096))
            return "Nội dung này chưa được lưu.";
        try {
            var result=writers.submit(()->store.append(owner,id,key,question,asked,reply.noiDung(),answered));
            return switch(result.get(250,TimeUnit.MILLISECONDS)) {
                case SAVED,REPLAY -> "Đã lưu lượt tư vấn.";
                case FULL -> "Cuộc đã đủ 32 lượt. Hãy tạo cuộc mới.";
                case CONFLICT -> "Lượt gửi cũ đã được sử dụng. Hãy gửi bằng biểu mẫu mới.";
                case UNAVAILABLE -> "Chưa lưu được vào cuộc này.";
            };
        } catch(RejectedExecutionException busy) {
            return "Chưa lưu lịch sử. Vui lòng thử lại.";
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch(TimeoutException | ExecutionException e) {
            // A journaled write may still commit after the request deadline.
        }
        return "Chưa xác nhận đã lưu. Hãy kiểm tra lịch sử trước khi gửi lại.";
    }
    @PreDestroy void stop() { writers.shutdown(); }
}
