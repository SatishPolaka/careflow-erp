package com.careflow.billing.dto.response;

import java.math.BigDecimal;

public record InvoiceItemResponse(
    Long id, Long productId, String productCode, String productName, String uomCode,
    Integer quantity, BigDecimal unitPrice, BigDecimal taxPercentage, BigDecimal discountPercentage,
    BigDecimal lineSubtotal, BigDecimal lineDiscount, BigDecimal lineTax, BigDecimal lineTotal
) {}