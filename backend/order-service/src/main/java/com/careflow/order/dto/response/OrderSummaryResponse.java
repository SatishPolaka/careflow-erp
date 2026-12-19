package com.careflow.order.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrderSummaryResponse(
    Long id, String orderNumber, Long customerId, String customerName,
    String currencyCode, LocalDate orderDate, String status, BigDecimal grandTotal, int itemCount
) {}