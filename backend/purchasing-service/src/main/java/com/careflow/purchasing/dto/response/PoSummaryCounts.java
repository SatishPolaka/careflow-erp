package com.careflow.purchasing.dto.response;

public record PoSummaryCounts(
    long total, long draft, long approved, long ordered,
    long partiallyReceived, long received, long cancelled, long supplierCount
) {}