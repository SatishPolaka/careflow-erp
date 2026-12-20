package com.careflow.purchasing.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WarehouseClientDto(
    Long id, String warehouseCode, String warehouseName, Boolean isActive
) {}