package com.careflow.pricing.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PriceRuleResponse(
    Long id, String ruleCode, Long priceBookId, String priceBookCode,
    Long productId, String productCode, String productName,
    Long customerId, BigDecimal unitPrice, BigDecimal discountPercentage,
    LocalDate effectiveFrom, LocalDate effectiveTo, Boolean isActive
) {}