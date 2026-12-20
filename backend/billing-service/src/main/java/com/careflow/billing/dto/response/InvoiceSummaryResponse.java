package com.careflow.billing.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoiceSummaryResponse(
    Long id, String invoiceNumber, Long customerId, String customerName,
    String orderNumber, String currencyCode, LocalDate invoiceDate, LocalDate dueDate,
    String status, BigDecimal grandTotal, BigDecimal amountPaid, BigDecimal balanceDue
) {}