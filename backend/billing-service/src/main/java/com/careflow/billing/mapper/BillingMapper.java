package com.careflow.billing.mapper;

import com.careflow.billing.domain.entity.*;
import com.careflow.billing.dto.response.*;

public class BillingMapper {
    public static InvoiceItemResponse toItem(InvoiceItem i) {
        return new InvoiceItemResponse(
                i.getId(), i.getProductId(), i.getProductCode(), i.getProductName(), i.getUomCode(),
                i.getQuantity(), i.getUnitPrice(), i.getTaxPercentage(), i.getDiscountPercentage(),
                i.getLineSubtotal(), i.getLineDiscount(), i.getLineTax(), i.getLineTotal()
        );
    }

    public static PaymentResponse toPayment(InvoicePayment p) {
        return new PaymentResponse(
                p.getId(), p.getPaymentReceiptNumber(), p.getInvoice().getId(),
                p.getPaymentDate(), p.getAmount(), p.getMethod(),
                p.getReferenceNo(), p.getRemarks(), p.getCreatedAt(), p.getCreatedBy()
        );
    }

    public static InvoiceStatusHistoryResponse toHistory(InvoiceStatusHistory h) {
        return new InvoiceStatusHistoryResponse(
                h.getId(), h.getFromStatus(), h.getToStatus(), h.getRemarks(), h.getChangedAt(), h.getChangedBy()
        );
    }

    public static InvoiceSummaryResponse toSummary(Invoice i) {
        return new InvoiceSummaryResponse(
                i.getId(), i.getInvoiceNumber(), i.getCustomerId(), i.getCustomerName(),
                i.getOrderNumber(), i.getCurrencyCode(), i.getInvoiceDate(), i.getDueDate(),
                i.getStatus(), i.getGrandTotal(), i.getAmountPaid(), i.getBalanceDue()
        );
    }

    public static InvoiceResponse toDetail(Invoice i) {
        return new InvoiceResponse(
                i.getId(), i.getInvoiceNumber(), i.getCustomerId(), i.getCustomerName(),
                i.getOrderId(), i.getOrderNumber(), i.getCurrencyCode(),
                i.getInvoiceDate(), i.getDueDate(), i.getStatus(),
                i.getSubtotal(), i.getTaxTotal(), i.getDiscountTotal(), i.getGrandTotal(),
                i.getAmountPaid(), i.getBalanceDue(), i.getNotes(),
                i.getCreatedAt(), i.getUpdatedAt(),
                i.getItems().stream().map(BillingMapper::toItem).toList(),
                i.getPayments().stream().map(BillingMapper::toPayment).toList(),
                i.getStatusHistory().stream().map(BillingMapper::toHistory).toList()
        );
    }
}