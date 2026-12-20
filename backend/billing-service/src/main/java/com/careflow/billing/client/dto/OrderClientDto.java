package com.careflow.billing.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderClientDto(
    Long id, String orderNumber, Long customerId, String customerName,
    String currencyCode, LocalDate orderDate, String status, BigDecimal grandTotal,
    List<ItemDto> items
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ItemDto(
        Long productId, String productCode, String productName, String uomCode,
        Integer quantity, BigDecimal unitPrice, BigDecimal taxPercentage, BigDecimal discountPercentage
    ) {}
}