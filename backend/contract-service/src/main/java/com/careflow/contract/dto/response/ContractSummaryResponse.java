package com.careflow.contract.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContractSummaryResponse(
    Long id, String contractNumber, Long customerId, String customerName,
    String contractName, LocalDate startDate, LocalDate endDate, String status,
    BigDecimal volumeDiscountPercentage, int itemCount
) {}