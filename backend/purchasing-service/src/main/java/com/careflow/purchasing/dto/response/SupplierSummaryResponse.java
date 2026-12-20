package com.careflow.purchasing.dto.response;

public record SupplierSummaryResponse(
    Long id, String supplierNumber, String supplierName, String email, String phone, String status
) {}