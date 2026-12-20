package com.careflow.billing.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class InvoiceItemRequest {
    @NotNull @Positive private Long productId;
    @NotBlank private String productCode;
    @NotBlank private String productName;
    private String uomCode;
    @NotNull @Min(1) private Integer quantity;
    @NotNull @DecimalMin("0.0") @Digits(integer = 13, fraction = 2) private BigDecimal unitPrice;
    @DecimalMin("0.0") @DecimalMax("100.0") @Digits(integer = 3, fraction = 2) private BigDecimal taxPercentage;
    @DecimalMin("0.0") @DecimalMax("100.0") @Digits(integer = 3, fraction = 2) private BigDecimal discountPercentage;

    public Long getProductId() { return productId; } public void setProductId(Long v) { this.productId = v; }
    public String getProductCode() { return productCode; } public void setProductCode(String v) { this.productCode = v; }
    public String getProductName() { return productName; } public void setProductName(String v) { this.productName = v; }
    public String getUomCode() { return uomCode; } public void setUomCode(String v) { this.uomCode = v; }
    public Integer getQuantity() { return quantity; } public void setQuantity(Integer v) { this.quantity = v; }
    public BigDecimal getUnitPrice() { return unitPrice; } public void setUnitPrice(BigDecimal v) { this.unitPrice = v; }
    public BigDecimal getTaxPercentage() { return taxPercentage; } public void setTaxPercentage(BigDecimal v) { this.taxPercentage = v; }
    public BigDecimal getDiscountPercentage() { return discountPercentage; } public void setDiscountPercentage(BigDecimal v) { this.discountPercentage = v; }
}