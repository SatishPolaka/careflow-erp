package com.careflow.customer.dto.response;

public record CurrencyResponse(Long id, String currencyCode, String currencyName, String currencySymbol, Short decimalPlaces) {}