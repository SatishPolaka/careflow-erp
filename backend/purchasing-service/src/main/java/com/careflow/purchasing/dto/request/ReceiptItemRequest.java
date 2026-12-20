package com.careflow.purchasing.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ReceiptItemRequest {
    @NotNull @Min(1) private Long purchaseOrderItemId;
    @NotNull @Min(1) private Integer quantityReceived;

    public Long getPurchaseOrderItemId() { return purchaseOrderItemId; } public void setPurchaseOrderItemId(Long v) { this.purchaseOrderItemId = v; }
    public Integer getQuantityReceived() { return quantityReceived; } public void setQuantityReceived(Integer v) { this.quantityReceived = v; }
}