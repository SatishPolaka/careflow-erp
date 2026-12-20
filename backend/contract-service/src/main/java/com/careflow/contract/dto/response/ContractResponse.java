package com.careflow.contract.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record ContractResponse(
    Long id, String contractNumber, Long customerId, String customerName,
    String contractName, LocalDate startDate, LocalDate endDate, String status,
    BigDecimal volumeDiscountPercentage, BigDecimal minOrderValue,
    String paymentTerms, String notes,
    OffsetDateTime createdAt, OffsetDateTime updatedAt,
    List<ContractItemResponse> items, List<ContractStatusHistoryResponse> statusHistory
) {}