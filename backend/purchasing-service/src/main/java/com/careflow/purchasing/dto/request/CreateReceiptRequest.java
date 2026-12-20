package com.careflow.purchasing.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public class CreateReceiptRequest {
    @NotNull @Positive private Long warehouseId;
    @NotNull private LocalDate receivedDate;
    @Size(max = 500) private String remarks;
    private Long createdBy;

    @NotEmpty @Valid
    private List<ReceiptItemRequest> items;

    public Long getWarehouseId() { return warehouseId; } public void setWarehouseId(Long v) { this.warehouseId = v; }
    public LocalDate getReceivedDate() { return receivedDate; } public void setReceivedDate(LocalDate v) { this.receivedDate = v; }
    public String getRemarks() { return remarks; } public void setRemarks(String v) { this.remarks = v; }
    public Long getCreatedBy() { return createdBy; } public void setCreatedBy(Long v) { this.createdBy = v; }
    public List<ReceiptItemRequest> getItems() { return items; } public void setItems(List<ReceiptItemRequest> v) { this.items = v; }
}