package com.careflow.contract.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ContractItemRequest {
    @NotNull @Positive private Long productId;
    @NotNull @DecimalMin("0.0") @Digits(integer = 13, fraction = 2) private BigDecimal unitPrice;
    @Min(1) private Integer maxQuantity;

    public Long getProductId() { return productId; } public void setProductId(Long v) { this.productId = v; }
    public BigDecimal getUnitPrice() { return unitPrice; } public void setUnitPrice(BigDecimal v) { this.unitPrice = v; }
    public Integer getMaxQuantity() { return maxQuantity; } public void setMaxQuantity(Integer v) { this.maxQuantity = v; }
}