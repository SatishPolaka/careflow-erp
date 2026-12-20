package com.careflow.contract.dto.response;

import java.math.BigDecimal;

public record ContractSummaryCounts(
    long totalContracts, long draft, long active, long expired, long terminated,
    BigDecimal activeDiscountAvg
) {}