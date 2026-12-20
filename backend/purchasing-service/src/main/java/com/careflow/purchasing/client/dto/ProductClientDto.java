package com.careflow.purchasing.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductClientDto(
    Long id, String productCode, String productName,
    String productStatus, BigDecimal costPrice, BigDecimal taxPercentage, UomDto uom
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UomDto(Long id, String uomCode, String uomName) {}
}