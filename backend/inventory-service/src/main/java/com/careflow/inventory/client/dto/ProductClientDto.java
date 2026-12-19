package com.careflow.inventory.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductClientDto(
    Long id, String productCode, String productName,
    String productStatus, UomDto uom
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UomDto(Long id, String uomCode, String uomName) {}
}