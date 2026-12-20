package com.careflow.pricing.dto.request;

import jakarta.validation.constraints.NotNull;

public class ChangeStatusRequest {
    @NotNull private Boolean isActive;
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean v) { this.isActive = v; }
}