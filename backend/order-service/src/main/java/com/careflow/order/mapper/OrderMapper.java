package com.careflow.order.mapper;

import com.careflow.order.domain.entity.*;
import com.careflow.order.dto.response.*;

public class OrderMapper {
    public static OrderItemResponse toItem(OrderItem i) {
        return new OrderItemResponse(
                i.getId(), i.getProductId(), i.getProductCode(), i.getProductName(), i.getUomCode(),
                i.getQuantity(), i.getUnitPrice(), i.getTaxPercentage(), i.getDiscountPercentage(),
                i.getLineSubtotal(), i.getLineDiscount(), i.getLineTax(), i.getLineTotal()
        );
    }

    public static OrderStatusHistoryResponse toHistory(OrderStatusHistory h) {
        return new OrderStatusHistoryResponse(
                h.getId(), h.getFromStatus(), h.getToStatus(), h.getRemarks(), h.getChangedAt(), h.getChangedBy()
        );
    }

    public static OrderSummaryResponse toSummary(Order o) {
        return new OrderSummaryResponse(
                o.getId(), o.getOrderNumber(), o.getCustomerId(), o.getCustomerName(),
                o.getCurrencyCode(), o.getOrderDate(), o.getStatus(), o.getGrandTotal(),
                o.getItems().size()
        );
    }

    public static OrderResponse toDetail(Order o) {
        return new OrderResponse(
                o.getId(), o.getOrderNumber(), o.getCustomerId(), o.getCustomerName(),
                o.getCurrencyId(), o.getCurrencyCode(),
                o.getOrderDate(), o.getExpectedDeliveryDate(),
                o.getStatus(), o.getSubtotal(), o.getTaxTotal(), o.getDiscountTotal(), o.getGrandTotal(),
                o.getNotes(), o.getCreatedAt(), o.getUpdatedAt(),
                o.getItems().stream().map(OrderMapper::toItem).toList(),
                o.getStatusHistory().stream().map(OrderMapper::toHistory).toList()
        );
    }
}