package com.careflow.billing.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record PaymentResponse(
    Long id, String paymentReceiptNumber, Long invoiceId, LocalDate paymentDate,
    BigDecimal amount, String method, String referenceNo, String remarks,
    OffsetDateTime createdAt, Long createdBy
) {}