package com.beautyshop.dto;

import com.beautyshop.service.KienThucSanPham_Service.Selection;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

public class DuyetKienThuc_Form {
    @NotEmpty @Size(max=50) @Valid
    private List<Item> items = new ArrayList<>();
    @NotNull @Pattern(regexp="APPROVE|REJECT")
    private String action;

    public List<Item> getItems() { return items; }
    public void setItems(List<Item> items) { this.items=items; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action=action; }
    public List<Selection> selections() {
        return items.stream().filter(Item::isSelected)
            .map(i -> new Selection(i.id,i.snapshot,i.verified)).toList();
    }

    public static class Item {
        @NotNull @Positive private Long id;
        @NotNull @Pattern(regexp="[a-f0-9]{64}") private String snapshot;
        private boolean selected;
        private boolean verified;
        public Long getId() { return id; }
        public void setId(Long id) { this.id=id; }
        public String getSnapshot() { return snapshot; }
        public void setSnapshot(String snapshot) { this.snapshot=snapshot; }
        public boolean isSelected() { return selected; }
        public void setSelected(boolean selected) { this.selected=selected; }
        public boolean isVerified() { return verified; }
        public void setVerified(boolean verified) { this.verified=verified; }
    }
}
