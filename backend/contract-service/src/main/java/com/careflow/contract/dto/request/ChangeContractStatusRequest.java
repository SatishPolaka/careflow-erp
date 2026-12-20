package com.careflow.contract.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ChangeContractStatusRequest {
    @NotBlank private String status;
    @Size(max = 255) private String remarks;
    private Long changedBy;

    public String getStatus() { return status; } public void setStatus(String v) { this.status = v; }
    public String getRemarks() { return remarks; } public void setRemarks(String v) { this.remarks = v; }
    public Long getChangedBy() { return changedBy; } public void setChangedBy(Long v) { this.changedBy = v; }
}