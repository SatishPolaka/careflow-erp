package com.careflow.customer.dto.response;

public record CustomerSummaryResponse(
    Long id, String customerNumber, String customerName,
    CustomerTypeResponse customerType, CurrencyResponse currency,
    String primaryEmail, String primaryPhone, String accountStatus
) {}