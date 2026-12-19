package com.careflow.inventory.dto.response;

import java.time.OffsetDateTime;

public record InventoryTransactionResponse(
    Long id, Long productId, String productCode, String productName,
    Long warehouseId, String warehouseCode,
    String transactionType, Integer quantityDelta, Integer quantityAfter,
    String referenceType, String referenceId, String remarks,
    OffsetDateTime createdAt, Long createdBy
) {}