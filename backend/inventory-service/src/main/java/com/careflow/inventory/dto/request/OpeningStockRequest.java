package com.careflow.inventory.dto.request;

import jakarta.validation.constraints.*;

public class OpeningStockRequest {
    @NotNull @Positive private Long productId;
    @NotNull @Positive private Long warehouseId;
    @NotNull @Min(0) private Integer quantity;
    @Min(0) private Integer reorderLevel;
    @Size(max = 255) private String remarks;
    private Long createdBy;

    public Long getProductId() { return productId; }
    public void setProductId(Long v) { this.productId = v; }
    public Long getWarehouseId() { return warehouseId; }
    public void setWarehouseId(Long v) { this.warehouseId = v; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer v) { this.quantity = v; }
    public Integer getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(Integer v) { this.reorderLevel = v; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String v) { this.remarks = v; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long v) { this.createdBy = v; }
}