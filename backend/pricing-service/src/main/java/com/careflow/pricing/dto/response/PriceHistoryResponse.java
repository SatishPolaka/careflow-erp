package com.careflow.pricing.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PriceHistoryResponse(
    Long id, Long priceRuleId,
    BigDecimal oldUnitPrice, BigDecimal newUnitPrice,
    BigDecimal oldDiscount, BigDecimal newDiscount,
    String reason, OffsetDateTime changedAt, Long changedBy
) {}