package com.careflow.purchasing.dto.response;

public record ReceiptItemResponse(
    Long id, Long purchaseOrderItemId, Long productId,
    String productCode, String productName, Integer quantityReceived
) {}