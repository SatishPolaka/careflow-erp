package com.careflow.product.dto.response;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ProductResponse(
    Long id, String productCode, String productName,
    ProductCategoryResponse category, UnitOfMeasureResponse uom, CurrencyResponse currency,
    String sku, String manufacturer, String brand, String hsnCode, String description,
    BigDecimal listPrice, BigDecimal costPrice, BigDecimal taxPercentage,
    String productStatus, OffsetDateTime createdAt, OffsetDateTime updatedAt
) {}
