package com.careflow.purchasing.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ChangeSupplierStatusRequest {
    @NotBlank @Pattern(regexp = "ACTIVE|INACTIVE")
    private String status;
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
}