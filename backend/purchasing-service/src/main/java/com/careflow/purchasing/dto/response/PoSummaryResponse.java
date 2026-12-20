package com.careflow.purchasing.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PoSummaryResponse(
    Long id, String poNumber, Long supplierId, String supplierName,
    String currencyCode, LocalDate orderDate, String status, BigDecimal grandTotal, int itemCount
) {}