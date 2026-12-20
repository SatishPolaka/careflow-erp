package com.careflow.billing.dto.response;

import java.math.BigDecimal;

public record BillingSummaryCounts(
    long totalInvoices, long draft, long issued, long partiallyPaid, long paid, long cancelled,
    BigDecimal totalAmount, BigDecimal totalPaid, BigDecimal totalOutstanding
) {}