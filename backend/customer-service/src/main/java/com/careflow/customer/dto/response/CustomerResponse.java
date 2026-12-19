package com.careflow.customer.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record CustomerResponse(
    Long id, String customerNumber, String customerName,
    CustomerTypeResponse customerType, CurrencyResponse currency,
    String registrationNumber, String taxIdentificationNumber,
    String primaryEmail, String primaryPhone, String website,
    String paymentTerms, BigDecimal creditLimit, String accountStatus,
    OffsetDateTime createdAt, OffsetDateTime updatedAt,
    List<ContactResponse> contacts, List<AddressResponse> addresses, List<BranchResponse> branches
) {}