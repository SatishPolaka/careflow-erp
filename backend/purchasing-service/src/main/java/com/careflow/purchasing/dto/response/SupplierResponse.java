package com.careflow.purchasing.dto.response;

import java.time.OffsetDateTime;

public record SupplierResponse(
    Long id, String supplierNumber, String supplierName, String contactPerson,
    String email, String phone, String addressLine1, String city, String state, String country,
    String postalCode, String paymentTerms, String taxId, String status,
    OffsetDateTime createdAt, OffsetDateTime updatedAt
) {}