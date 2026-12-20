package com.careflow.pricing.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ResolvedPriceResponse(
    Long productId, String productCode, String productName,
    Long customerId, LocalDate effectiveOn,
    Long ruleId, String ruleCode, String priceBookCode,
    BigDecimal unitPrice, BigDecimal discountPercentage, BigDecimal netPrice
) {}