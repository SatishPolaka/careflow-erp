package com.careflow.purchasing.dto.response;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record ReceiptResponse(
    Long id, String grNumber, Long purchaseOrderId, String poNumber,
    Long warehouseId, String warehouseCode, LocalDate receivedDate,
    String remarks, OffsetDateTime createdAt, List<ReceiptItemResponse> items
) {}