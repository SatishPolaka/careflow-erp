package com.careflow.order.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
    Long id, String orderNumber, Long customerId, String customerName,
    Long currencyId, String currencyCode,
    LocalDate orderDate, LocalDate expectedDeliveryDate,
    String status, BigDecimal subtotal, BigDecimal taxTotal, BigDecimal discountTotal, BigDecimal grandTotal,
    String notes, OffsetDateTime createdAt, OffsetDateTime updatedAt,
    List<OrderItemResponse> items, List<OrderStatusHistoryResponse> statusHistory
) {}