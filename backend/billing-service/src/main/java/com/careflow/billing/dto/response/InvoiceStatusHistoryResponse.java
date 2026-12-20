package com.careflow.billing.dto.response;

import java.time.OffsetDateTime;

public record InvoiceStatusHistoryResponse(
    Long id, String fromStatus, String toStatus, String remarks, OffsetDateTime changedAt, Long changedBy
) {}