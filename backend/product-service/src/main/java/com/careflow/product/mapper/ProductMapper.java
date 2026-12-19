package com.careflow.product.mapper;

import com.careflow.product.domain.entity.*;
import com.careflow.product.dto.response.*;

public class ProductMapper {
    public static ProductCategoryResponse toCategory(ProductCategory c) {
        return new ProductCategoryResponse(c.getId(), c.getCategoryCode(), c.getCategoryName());
    }
    public static UnitOfMeasureResponse toUom(UnitOfMeasure u) {
        return new UnitOfMeasureResponse(u.getId(), u.getUomCode(), u.getUomName());
    }
    public static CurrencyResponse toCurrency(Currency c) {
        return new CurrencyResponse(c.getId(), c.getCurrencyCode(), c.getCurrencyName(), c.getCurrencySymbol(), c.getDecimalPlaces());
    }
    public static ProductSummaryResponse toSummary(Product p) {
        return new ProductSummaryResponse(
                p.getId(), p.getProductCode(), p.getProductName(),
                toCategory(p.getCategory()), toUom(p.getUom()), toCurrency(p.getCurrency()),
                p.getSku(), p.getListPrice(), p.getProductStatus()
        );
    }
    public static ProductResponse toDetail(Product p) {
        return new ProductResponse(
                p.getId(), p.getProductCode(), p.getProductName(),
                toCategory(p.getCategory()), toUom(p.getUom()), toCurrency(p.getCurrency()),
                p.getSku(), p.getManufacturer(), p.getBrand(), p.getHsnCode(), p.getDescription(),
                p.getListPrice(), p.getCostPrice(), p.getTaxPercentage(), p.getProductStatus(),
                p.getCreatedAt(), p.getUpdatedAt()
        );
    }
}
