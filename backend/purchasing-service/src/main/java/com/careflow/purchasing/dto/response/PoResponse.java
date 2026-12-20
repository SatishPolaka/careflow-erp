package com.careflow.purchasing.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record PoResponse(
    Long id, String poNumber, Long supplierId, String supplierName,
    String currencyCode, LocalDate orderDate, LocalDate expectedDeliveryDate,
    String status, BigDecimal subtotal, BigDecimal taxTotal, BigDecimal grandTotal,
    String notes, OffsetDateTime createdAt, OffsetDateTime updatedAt,
    List<PoItemResponse> items, List<PoStatusHistoryResponse> statusHistory
) {}