package com.careflow.billing.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record InvoiceResponse(
    Long id, String invoiceNumber, Long customerId, String customerName,
    Long orderId, String orderNumber, String currencyCode,
    LocalDate invoiceDate, LocalDate dueDate, String status,
    BigDecimal subtotal, BigDecimal taxTotal, BigDecimal discountTotal, BigDecimal grandTotal,
    BigDecimal amountPaid, BigDecimal balanceDue, String notes,
    OffsetDateTime createdAt, OffsetDateTime updatedAt,
    List<InvoiceItemResponse> items, List<PaymentResponse> payments,
    List<InvoiceStatusHistoryResponse> statusHistory
) {}