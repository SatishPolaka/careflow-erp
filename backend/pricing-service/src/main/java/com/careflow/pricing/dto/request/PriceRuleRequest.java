package com.careflow.pricing.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PriceRuleRequest {
    @NotNull @Positive private Long priceBookId;
    @NotNull @Positive private Long productId;
    private Long customerId;
    @NotNull @DecimalMin("0.0") @Digits(integer = 13, fraction = 2) private BigDecimal unitPrice;
    @DecimalMin("0.0") @DecimalMax("100.0") @Digits(integer = 3, fraction = 2) private BigDecimal discountPercentage;
    @NotNull private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private Long changedBy;

    public Long getPriceBookId() { return priceBookId; } public void setPriceBookId(Long v) { this.priceBookId = v; }
    public Long getProductId() { return productId; } public void setProductId(Long v) { this.productId = v; }
    public Long getCustomerId() { return customerId; } public void setCustomerId(Long v) { this.customerId = v; }
    public BigDecimal getUnitPrice() { return unitPrice; } public void setUnitPrice(BigDecimal v) { this.unitPrice = v; }
    public BigDecimal getDiscountPercentage() { return discountPercentage; } public void setDiscountPercentage(BigDecimal v) { this.discountPercentage = v; }
    public LocalDate getEffectiveFrom() { return effectiveFrom; } public void setEffectiveFrom(LocalDate v) { this.effectiveFrom = v; }
    public LocalDate getEffectiveTo() { return effectiveTo; } public void setEffectiveTo(LocalDate v) { this.effectiveTo = v; }
    public Long getChangedBy() { return changedBy; } public void setChangedBy(Long v) { this.changedBy = v; }
}