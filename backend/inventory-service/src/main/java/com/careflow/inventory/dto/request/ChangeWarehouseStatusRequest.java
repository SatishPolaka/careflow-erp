package com.careflow.inventory.dto.request;

import jakarta.validation.constraints.NotNull;

public class ChangeWarehouseStatusRequest {
    @NotNull private Boolean isActive;
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}