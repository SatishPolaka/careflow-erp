package com.careflow.order.dto.response;

import java.time.OffsetDateTime;

public record OrderStatusHistoryResponse(
    Long id, String fromStatus, String toStatus, String remarks, OffsetDateTime changedAt, Long changedBy
) {}