package com.careflow.order.dto.response;

public record OrderSummaryCounts(
    long total, long draft, long confirmed, long processing,
    long shipped, long delivered, long cancelled
) {}