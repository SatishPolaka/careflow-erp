package com.careflow.product.dto.response;

import java.math.BigDecimal;

public record ProductSummaryResponse(
    Long id, String productCode, String productName,
    ProductCategoryResponse category, UnitOfMeasureResponse uom, CurrencyResponse currency,
    String sku, BigDecimal listPrice, String productStatus
) {}
