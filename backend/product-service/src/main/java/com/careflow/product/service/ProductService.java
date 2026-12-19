package com.careflow.product.service;

import com.careflow.product.common.PageResponse;
import com.careflow.product.common.exception.ResourceNotFoundException;
import com.careflow.product.domain.entity.*;
import com.careflow.product.domain.repository.*;
import com.careflow.product.dto.request.*;
import com.careflow.product.dto.response.*;
import com.careflow.product.mapper.ProductMapper;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository productRepo;
    private final ProductCategoryRepository categoryRepo;
    private final UnitOfMeasureRepository uomRepo;
    private final CurrencyRepository currencyRepo;

    public ProductService(ProductRepository productRepo, ProductCategoryRepository categoryRepo,
                          UnitOfMeasureRepository uomRepo, CurrencyRepository currencyRepo) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
        this.uomRepo = uomRepo;
        this.currencyRepo = currencyRepo;
    }

    @Transactional
    public ProductResponse create(CreateProductRequest req) {
        ProductCategory category = categoryRepo.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + req.getCategoryId()));
        UnitOfMeasure uom = uomRepo.findById(req.getUomId())
                .orElseThrow(() -> new ResourceNotFoundException("UoM not found: " + req.getUomId()));
        Currency currency = currencyRepo.findById(req.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found: " + req.getCurrencyId()));

        Product p = new Product();
        p.setProductCode(productRepo.nextProductNumber());
        p.setProductName(req.getProductName());
        p.setCategory(category);
        p.setUom(uom);
        p.setCurrency(currency);
        p.setSku(req.getSku());
        p.setManufacturer(req.getManufacturer());
        p.setBrand(req.getBrand());
        p.setHsnCode(req.getHsnCode());
        p.setDescription(req.getDescription());
        p.setListPrice(req.getListPrice());
        p.setCostPrice(req.getCostPrice());
        p.setTaxPercentage(req.getTaxPercentage());
        p.setCreatedBy(req.getCreatedBy());
        p.setProductStatus("ACTIVE");

        return ProductMapper.toDetail(productRepo.save(p));
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        Product p = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        return ProductMapper.toDetail(p);
    }

    @Transactional(readOnly = true)
    public ProductResponse getByCode(String code) {
        Product p = productRepo.findByProductCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + code));
        return ProductMapper.toDetail(p);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> list(String search, String status, Long categoryId, Long uomId, Pageable pageable) {
        Page<Product> page = productRepo.search(search, status, categoryId, uomId, pageable);
        return new PageResponse<>(page.map(ProductMapper::toSummary));
    }

    @Transactional
    public ProductResponse update(Long id, UpdateProductRequest req) {
        Product p = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        ProductCategory category = categoryRepo.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        UnitOfMeasure uom = uomRepo.findById(req.getUomId())
                .orElseThrow(() -> new ResourceNotFoundException("UoM not found"));
        Currency currency = currencyRepo.findById(req.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency not found"));

        p.setProductName(req.getProductName());
        p.setCategory(category);
        p.setUom(uom);
        p.setCurrency(currency);
        p.setSku(req.getSku());
        p.setManufacturer(req.getManufacturer());
        p.setBrand(req.getBrand());
        p.setHsnCode(req.getHsnCode());
        p.setDescription(req.getDescription());
        if (req.getListPrice() != null) p.setListPrice(req.getListPrice());
        if (req.getCostPrice() != null) p.setCostPrice(req.getCostPrice());
        if (req.getTaxPercentage() != null) p.setTaxPercentage(req.getTaxPercentage());
        return ProductMapper.toDetail(productRepo.save(p));
    }

    @Transactional
    public ProductResponse changeStatus(Long id, ChangeProductStatusRequest req) {
        Product p = productRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        p.setProductStatus(req.getProductStatus());
        return ProductMapper.toDetail(productRepo.save(p));
    }
}
