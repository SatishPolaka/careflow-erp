package com.careflow.contract.dto.response;

import java.time.OffsetDateTime;

public record ContractStatusHistoryResponse(
    Long id, String fromStatus, String toStatus, String remarks, OffsetDateTime changedAt, Long changedBy
) {}