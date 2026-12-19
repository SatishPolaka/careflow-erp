package com.careflow.inventory.dto.response;

public record WarehouseResponse(
    Long id, String warehouseCode, String warehouseName,
    String city, String state, String country, Boolean isActive
) {}