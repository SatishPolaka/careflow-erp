package com.careflow.pricing.mapper;

import com.careflow.pricing.domain.entity.*;
import com.careflow.pricing.dto.response.*;

public class PricingMapper {
    public static PriceBookResponse toBook(PriceBook b) {
        return new PriceBookResponse(
                b.getId(), b.getBookCode(), b.getBookName(), b.getDescription(),
                b.getIsDefault(), b.getIsActive()
        );
    }

    public static PriceRuleResponse toRule(PriceRule r) {
        return new PriceRuleResponse(
                r.getId(), r.getRuleCode(), r.getPriceBook().getId(), r.getPriceBook().getBookCode(),
                r.getProductId(), r.getProductCode(), r.getProductName(),
                r.getCustomerId(), r.getUnitPrice(), r.getDiscountPercentage(),
                r.getEffectiveFrom(), r.getEffectiveTo(), r.getIsActive()
        );
    }

    public static PriceHistoryResponse toHistory(PriceHistory h) {
        return new PriceHistoryResponse(
                h.getId(), h.getPriceRuleId(),
                h.getOldUnitPrice(), h.getNewUnitPrice(),
                h.getOldDiscount(), h.getNewDiscount(),
                h.getReason(), h.getChangedAt(), h.getChangedBy()
        );
    }
}