package com.beautyshop.service;

import java.io.Serializable;
import java.time.Instant;
import java.util.List;

/** Only bounded shopping preferences and public SKUs are retained in the session. */
public record NguCanhTuVan(String owner,String thread,List<String> skin,List<String> skus,
                           List<String> uses,String budget,int turns,Instant expires) implements Serializable {
    public static NguCanhTuVan start(String owner,String thread){
        return new NguCanhTuVan(owner,thread,List.of(),List.of(),List.of(),"",0,Instant.now().plusSeconds(900));
    }
    public boolean usable(String account,String conversation){
        return owner.equals(account) && thread.equals(conversation) && turns<6 && expires.isAfter(Instant.now());
    }
    public String question(String input){
        if(!NoiDungTuVan.choPhep(input,500))return input;
        String q=NhuCauTuVan.tu(input);
        var need=NhuCauTuVan.doc(input);
        boolean follow=q.contains("trong nhung loai") || q.contains("loai nao") || q.contains("trong so") || q.contains("so sanh")
            || q.contains("nhe mat") || q.contains("nhung loai tren");
        String result=input;
        if(follow && !skus.isEmpty() && !q.matches(".*\\b(?:demo|sp[0-9]+)\\b.*"))
            result+=" "+String.join(" ",skus);
        if(follow && uses!=null && need.congDung().isEmpty()) result+=" "+String.join(", ",uses);
        if(follow && budget!=null && need.nganSach()==null) result+=" "+budget;
        if(!skin.isEmpty() && need.loaiDa().isEmpty() && (follow || !need.congDung().isEmpty() || need.nganSach()!=null))
            result+=" "+String.join(", ",skin);
        return result.length()<=500?result:input;
    }
    public NguCanhTuVan next(String input,TuVan_Service.TraLoi reply){
        var need=NhuCauTuVan.doc(input);
        var nextSkin=need.loaiDa().isEmpty()?skin:need.loaiDa().stream().map(t->t.nhan).sorted().toList();
        var effective=NhuCauTuVan.doc(question(input));
        var nextUses=effective.congDung().stream().map(use->use.nhan).sorted().toList();
        var price=effective.nganSach();
        String nextBudget="";
        if(price!=null){
            if(price.den()==null) nextBudget=(price.tren()?"trên ":"ít nhất ")+price.tu().toPlainString();
            else if(price.tu().signum()>0) nextBudget="từ "+price.tu().toPlainString()+" đến "+price.den().toPlainString();
            else nextBudget=(price.duoi()?"dưới ":"tối đa ")+price.den().toPlainString();
        }
        return new NguCanhTuVan(owner,thread,nextSkin,reply.products().stream().limit(3).map(c->c.sku()).toList(),
            nextUses,nextBudget,turns+1,expires);
    }
}
