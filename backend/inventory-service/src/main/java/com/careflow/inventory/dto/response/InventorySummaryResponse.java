package com.careflow.inventory.dto.response;

public record InventorySummaryResponse(
    long totalStockRows, long totalQuantity, long lowStockCount, long warehouseCount
) {}