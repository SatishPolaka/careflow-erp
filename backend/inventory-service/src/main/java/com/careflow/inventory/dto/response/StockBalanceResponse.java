package com.careflow.inventory.dto.response;

import java.time.OffsetDateTime;

public record StockBalanceResponse(
    Long id, Long productId, String productCode, String productName, String uomCode,
    WarehouseResponse warehouse, Integer quantityOnHand, Integer reorderLevel,
    Boolean lowStock, OffsetDateTime updatedAt
) {}