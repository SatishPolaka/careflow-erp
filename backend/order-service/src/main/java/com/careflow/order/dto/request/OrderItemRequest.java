package com.careflow.order.dto.request;

import jakarta.validation.constraints.*;

public class OrderItemRequest {
    @NotNull @Positive
    private Long productId;

    @NotNull @Min(1)
    private Integer quantity;

    @DecimalMin("0.0") @DecimalMax("100.0") @Digits(integer = 3, fraction = 2)
    private java.math.BigDecimal discountPercentage;

    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public java.math.BigDecimal getDiscountPercentage() { return discountPercentage; }
    public void setDiscountPercentage(java.math.BigDecimal discountPercentage) { this.discountPercentage = discountPercentage; }
}