package com.careflow.purchasing.mapper;

import com.careflow.purchasing.domain.entity.*;
import com.careflow.purchasing.dto.response.*;

public class PurchasingMapper {

    public static SupplierResponse toSupplier(Supplier s) {
        return new SupplierResponse(
                s.getId(), s.getSupplierNumber(), s.getSupplierName(), s.getContactPerson(),
                s.getEmail(), s.getPhone(), s.getAddressLine1(), s.getCity(), s.getState(), s.getCountry(),
                s.getPostalCode(), s.getPaymentTerms(), s.getTaxId(), s.getStatus(),
                s.getCreatedAt(), s.getUpdatedAt()
        );
    }

    public static SupplierSummaryResponse toSupplierSummary(Supplier s) {
        return new SupplierSummaryResponse(
                s.getId(), s.getSupplierNumber(), s.getSupplierName(),
                s.getEmail(), s.getPhone(), s.getStatus()
        );
    }

    public static PoItemResponse toPoItem(PurchaseOrderItem i) {
        return new PoItemResponse(
                i.getId(), i.getProductId(), i.getProductCode(), i.getProductName(), i.getUomCode(),
                i.getQuantityOrdered(), i.getQuantityReceived(), i.getUnitCost(), i.getTaxPercentage(),
                i.getLineSubtotal(), i.getLineTax(), i.getLineTotal()
        );
    }

    public static PoStatusHistoryResponse toPoHistory(PoStatusHistory h) {
        return new PoStatusHistoryResponse(
                h.getId(), h.getFromStatus(), h.getToStatus(), h.getRemarks(), h.getChangedAt(), h.getChangedBy()
        );
    }

    public static PoSummaryResponse toPoSummary(PurchaseOrder p) {
        return new PoSummaryResponse(
                p.getId(), p.getPoNumber(), p.getSupplierId(), p.getSupplierName(),
                p.getCurrencyCode(), p.getOrderDate(), p.getStatus(), p.getGrandTotal(),
                p.getItems().size()
        );
    }

    public static PoResponse toPo(PurchaseOrder p) {
        return new PoResponse(
                p.getId(), p.getPoNumber(), p.getSupplierId(), p.getSupplierName(),
                p.getCurrencyCode(), p.getOrderDate(), p.getExpectedDeliveryDate(),
                p.getStatus(), p.getSubtotal(), p.getTaxTotal(), p.getGrandTotal(),
                p.getNotes(), p.getCreatedAt(), p.getUpdatedAt(),
                p.getItems().stream().map(PurchasingMapper::toPoItem).toList(),
                p.getStatusHistory().stream().map(PurchasingMapper::toPoHistory).toList()
        );
    }

    public static ReceiptItemResponse toReceiptItem(GoodsReceiptItem i) {
        return new ReceiptItemResponse(
                i.getId(), i.getPurchaseOrderItemId(), i.getProductId(),
                i.getProductCode(), i.getProductName(), i.getQuantityReceived()
        );
    }

    public static ReceiptResponse toReceipt(GoodsReceipt g) {
        return new ReceiptResponse(
                g.getId(), g.getGrNumber(), g.getPurchaseOrderId(), g.getPoNumber(),
                g.getWarehouseId(), g.getWarehouseCode(), g.getReceivedDate(),
                g.getRemarks(), g.getCreatedAt(),
                g.getItems().stream().map(PurchasingMapper::toReceiptItem).toList()
        );
    }
}