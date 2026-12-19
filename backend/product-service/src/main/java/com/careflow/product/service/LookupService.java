package com.careflow.product.service;

import com.careflow.product.domain.repository.*;
import com.careflow.product.dto.response.*;
import com.careflow.product.mapper.ProductMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LookupService {
    private final ProductCategoryRepository categoryRepo;
    private final UnitOfMeasureRepository uomRepo;
    private final CurrencyRepository currencyRepo;

    public LookupService(ProductCategoryRepository categoryRepo, UnitOfMeasureRepository uomRepo, CurrencyRepository currencyRepo) {
        this.categoryRepo = categoryRepo;
        this.uomRepo = uomRepo;
        this.currencyRepo = currencyRepo;
    }

    public List<ProductCategoryResponse> categories() {
        return categoryRepo.findByIsActiveTrueOrderByCategoryNameAsc().stream().map(ProductMapper::toCategory).toList();
    }

    public List<UnitOfMeasureResponse> uoms() {
        return uomRepo.findByIsActiveTrueOrderByUomNameAsc().stream().map(ProductMapper::toUom).toList();
    }

    public List<CurrencyResponse> currencies() {
        return currencyRepo.findByIsActiveTrueOrderByCurrencyCodeAsc().stream().map(ProductMapper::toCurrency).toList();
    }
}
