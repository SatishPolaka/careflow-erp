package com.careflow.inventory.dto.request;

import jakarta.validation.constraints.*;

public class AdjustmentRequest {
    @NotNull @Positive private Long productId;
    @NotNull @Positive private Long warehouseId;
    @NotNull private Integer delta;
    @Size(max = 255) private String remarks;
    private Long createdBy;

    public Long getProductId() { return productId; }
    public void setProductId(Long v) { this.productId = v; }
    public Long getWarehouseId() { return warehouseId; }
    public void setWarehouseId(Long v) { this.warehouseId = v; }
    public Integer getDelta() { return delta; }
    public void setDelta(Integer v) { this.delta = v; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String v) { this.remarks = v; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long v) { this.createdBy = v; }
}