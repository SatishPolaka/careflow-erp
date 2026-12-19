package com.careflow.order.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ChangeOrderStatusRequest {
    @NotBlank
    @Pattern(regexp = "DRAFT|CONFIRMED|PROCESSING|SHIPPED|DELIVERED|CANCELLED")
    private String status;

    @jakarta.validation.constraints.Size(max = 255)
    private String remarks;

    private Long changedBy;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Long getChangedBy() { return changedBy; }
    public void setChangedBy(Long changedBy) { this.changedBy = changedBy; }
}