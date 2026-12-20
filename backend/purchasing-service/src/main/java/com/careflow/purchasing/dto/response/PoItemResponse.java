package com.careflow.purchasing.dto.response;

import java.math.BigDecimal;

public record PoItemResponse(
    Long id, Long productId, String productCode, String productName, String uomCode,
    Integer quantityOrdered, Integer quantityReceived, BigDecimal unitCost, BigDecimal taxPercentage,
    BigDecimal lineSubtotal, BigDecimal lineTax, BigDecimal lineTotal
) {}