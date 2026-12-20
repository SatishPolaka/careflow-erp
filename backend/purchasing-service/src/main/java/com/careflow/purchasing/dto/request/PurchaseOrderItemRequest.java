package com.careflow.purchasing.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class PurchaseOrderItemRequest {
    @NotNull @Positive private Long productId;
    @NotNull @Min(1) private Integer quantityOrdered;
    @DecimalMin("0.0") @Digits(integer = 13, fraction = 2) private BigDecimal unitCost;

    public Long getProductId() { return productId; } public void setProductId(Long v) { this.productId = v; }
    public Integer getQuantityOrdered() { return quantityOrdered; } public void setQuantityOrdered(Integer v) { this.quantityOrdered = v; }
    public BigDecimal getUnitCost() { return unitCost; } public void setUnitCost(BigDecimal v) { this.unitCost = v; }
}