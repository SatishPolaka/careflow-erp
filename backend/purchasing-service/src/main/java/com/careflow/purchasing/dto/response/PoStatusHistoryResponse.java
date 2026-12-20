package com.careflow.purchasing.dto.response;

import java.time.OffsetDateTime;

public record PoStatusHistoryResponse(
    Long id, String fromStatus, String toStatus, String remarks, OffsetDateTime changedAt, Long changedBy
) {}