package com.careflow.purchasing.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.List;

public class CreatePurchaseOrderRequest {
    @NotNull @Positive private Long supplierId;
    @NotNull private LocalDate orderDate;
    private LocalDate expectedDeliveryDate;
    @Size(max = 500) private String notes;
    private Long createdBy;

    @NotEmpty @Valid
    private List<PurchaseOrderItemRequest> items;

    public Long getSupplierId() { return supplierId; } public void setSupplierId(Long v) { this.supplierId = v; }
    public LocalDate getOrderDate() { return orderDate; } public void setOrderDate(LocalDate v) { this.orderDate = v; }
    public LocalDate getExpectedDeliveryDate() { return expectedDeliveryDate; } public void setExpectedDeliveryDate(LocalDate v) { this.expectedDeliveryDate = v; }
    public String getNotes() { return notes; } public void setNotes(String v) { this.notes = v; }
    public Long getCreatedBy() { return createdBy; } public void setCreatedBy(Long v) { this.createdBy = v; }
    public List<PurchaseOrderItemRequest> getItems() { return items; } public void setItems(List<PurchaseOrderItemRequest> v) { this.items = v; }
}