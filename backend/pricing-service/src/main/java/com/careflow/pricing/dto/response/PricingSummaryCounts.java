package com.careflow.pricing.dto.response;

public record PricingSummaryCounts(
    long priceBookCount, long activeRuleCount, long customerSpecificRuleCount, String defaultBookCode
) {}