package com.careflow.order.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerClientDto(
    Long id, String customerNumber, String customerName,
    String accountStatus,
    CurrencyDto currency
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record CurrencyDto(Long id, String currencyCode, String currencyName, String currencySymbol, Short decimalPlaces) {}
}