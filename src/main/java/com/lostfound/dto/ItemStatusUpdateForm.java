package com.lostfound.dto;

import com.lostfound.model.ItemStatus;

public class ItemStatusUpdateForm {
    private ItemStatus status;
    private String remarks;

    public ItemStatus getStatus() {
        return status;
    }

    public void setStatus(ItemStatus status) {
        this.status = status;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
