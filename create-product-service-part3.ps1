$root = "E:\project\careflow-erp\backend\product-service"
$src  = "$root\src\main\java\com\careflow\product"
$test = "$root\src\test\java\com\careflow\product"

function W($path, $content) {
  $dir = Split-Path $path -Parent
  if (!(Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
  Set-Content -Path $path -Value $content -Encoding UTF8
}

# ---------- Request DTOs ----------
W "$src\dto\request\CreateProductRequest.java" @'
package com.careflow.product.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class CreateProductRequest {
    @NotBlank @Size(min = 2, max = 200)
    private String productName;

    @NotNull
    private Long categoryId;

    @NotNull
    private Long uomId;

    @NotNull
    private Long currencyId;

    @Size(max = 50) private String sku;
    @Size(max = 150) private String manufacturer;
    @Size(max = 100) private String brand;
    @Size(max = 20) private String hsnCode;
    @Size(max = 500) private String description;

    @DecimalMin("0.0") @Digits(integer = 13, fraction = 2)
    private BigDecimal listPrice;

    @DecimalMin("0.0") @Digits(integer = 13, fraction = 2)
    private BigDecimal costPrice;

    @DecimalMin("0.0") @DecimalMax("100.0") @Digits(integer = 3, fraction = 2)
    private BigDecimal taxPercentage;

    private Long createdBy;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Long getUomId() { return uomId; }
    public void setUomId(Long uomId) { this.uomId = uomId; }
    public Long getCurrencyId() { return currencyId; }
    public void setCurrencyId(Long currencyId) { this.currencyId = currencyId; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getHsnCode() { return hsnCode; }
    public void setHsnCode(String hsnCode) { this.hsnCode = hsnCode; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getListPrice() { return listPrice; }
    public void setListPrice(BigDecimal listPrice) { this.listPrice = listPrice; }
    public BigDecimal getCostPrice() { return costPrice; }
    public void setCostPrice(BigDecimal costPrice) { this.costPrice = costPrice; }
    public BigDecimal getTaxPercentage() { return taxPercentage; }
    public void setTaxPercentage(BigDecimal taxPercentage) { this.taxPercentage = taxPercentage; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
'@

W "$src\dto\request\UpdateProductRequest.java" @'
package com.careflow.product.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class UpdateProductRequest {
    @NotBlank @Size(min = 2, max = 200)
    private String productName;

    @NotNull private Long categoryId;
    @NotNull private Long uomId;
    @NotNull private Long currencyId;

    @Size(max = 50) private String sku;
    @Size(max = 150) private String manufacturer;
    @Size(max = 100) private String brand;
    @Size(max = 20) private String hsnCode;
    @Size(max = 500) private String description;

    @DecimalMin("0.0") @Digits(integer = 13, fraction = 2) private BigDecimal listPrice;
    @DecimalMin("0.0") @Digits(integer = 13, fraction = 2) private BigDecimal costPrice;
    @DecimalMin("0.0") @DecimalMax("100.0") @Digits(integer = 3, fraction = 2) private BigDecimal taxPercentage;

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public Long getUomId() { return uomId; }
    public void setUomId(Long uomId) { this.uomId = uomId; }
    public Long getCurrencyId() { return currencyId; }
    public void setCurrencyId(Long currencyId) { this.currencyId = currencyId; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getHsnCode() { return hsnCode; }
    public void setHsnCode(String hsnCode) { this.hsnCode = hsnCode; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getListPrice() { return listPrice; }
    public void setListPrice(BigDecimal listPrice) { this.listPrice = listPrice; }
    public BigDecimal getCostPrice() { return costPrice; }
    public void setCostPrice(BigDecimal costPrice) { this.costPrice = costPrice; }
    public BigDecimal getTaxPercentage() { return taxPercentage; }
    public void setTaxPercentage(BigDecimal taxPercentage) { this.taxPercentage = taxPercentage; }
}
'@

W "$src\dto\request\ChangeProductStatusRequest.java" @'
package com.careflow.product.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ChangeProductStatusRequest {
    @NotBlank
    @Pattern(regexp = "ACTIVE|INACTIVE|DISCONTINUED")
    private String productStatus;

    public String getProductStatus() { return productStatus; }
    public void setProductStatus(String productStatus) { this.productStatus = productStatus; }
}
'@

# ---------- Response DTOs ----------
W "$src\dto\response\ProductCategoryResponse.java" @'
package com.careflow.product.dto.response;
public record ProductCategoryResponse(Long id, String categoryCode, String categoryName) {}
'@

W "$src\dto\response\UnitOfMeasureResponse.java" @'
package com.careflow.product.dto.response;
public record UnitOfMeasureResponse(Long id, String uomCode, String uomName) {}
'@

W "$src\dto\response\CurrencyResponse.java" @'
package com.careflow.product.dto.response;
public record CurrencyResponse(Long id, String currencyCode, String currencyName, String currencySymbol, Short decimalPlaces) {}
'@

W "$src\dto\response\ProductSummaryResponse.java" @'
package com.careflow.product.dto.response;

import java.math.BigDecimal;

public record ProductSummaryResponse(
    Long id, String productCode, String productName,
    ProductCategoryResponse category, UnitOfMeasureResponse uom, CurrencyResponse currency,
    String sku, BigDecimal listPrice, String productStatus
) {}
'@

W "$src\dto\response\ProductResponse.java" @'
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
'@

# ---------- Mapper ----------
W "$src\mapper\ProductMapper.java" @'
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
'@

# ---------- Services ----------
W "$src\service\ProductService.java" @'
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
'@

W "$src\service\LookupService.java" @'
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
'@

# ---------- Controllers ----------
W "$src\web\ProductController.java" @'
package com.careflow.product.web;

import com.careflow.product.common.ApiResponse;
import com.careflow.product.common.PageResponse;
import com.careflow.product.dto.request.*;
import com.careflow.product.dto.response.*;
import com.careflow.product.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    private final ProductService service;
    public ProductController(ProductService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> create(@Valid @RequestBody CreateProductRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product created successfully", service.create(req)));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductResponse> getById(@PathVariable Long id) {
        return ApiResponse.ok("Product retrieved successfully", service.getById(id));
    }

    @GetMapping("/code/{productCode}")
    public ApiResponse<ProductResponse> getByCode(@PathVariable String productCode) {
        return ApiResponse.ok("Product retrieved successfully", service.getByCode(productCode));
    }

    @GetMapping
    public ApiResponse<PageResponse<ProductSummaryResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long uomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "productName,asc") String sort) {
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), parseSort(sort));
        return ApiResponse.ok("Products retrieved successfully", service.list(search, status, categoryId, uomId, pageable));
    }

    private Sort parseSort(String sort) {
        String[] parts = sort.split(",");
        String field = parts[0];
        String dir = parts.length > 1 ? parts[1] : "asc";
        return Sort.by("desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC, field);
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductResponse> update(@PathVariable Long id, @Valid @RequestBody UpdateProductRequest req) {
        return ApiResponse.ok("Product updated successfully", service.update(id, req));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<ProductResponse> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeProductStatusRequest req) {
        return ApiResponse.ok("Product status updated successfully", service.changeStatus(id, req));
    }
}
'@

W "$src\web\LookupController.java" @'
package com.careflow.product.web;

import com.careflow.product.common.ApiResponse;
import com.careflow.product.dto.response.*;
import com.careflow.product.service.LookupService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/lookups")
public class LookupController {
    private final LookupService service;
    public LookupController(LookupService service) { this.service = service; }

    @GetMapping("/product-categories")
    public ApiResponse<List<ProductCategoryResponse>> categories() {
        return ApiResponse.ok("Product categories retrieved successfully", service.categories());
    }

    @GetMapping("/units-of-measure")
    public ApiResponse<List<UnitOfMeasureResponse>> uoms() {
        return ApiResponse.ok("Units of measure retrieved successfully", service.uoms());
    }

    @GetMapping("/currencies")
    public ApiResponse<List<CurrencyResponse>> currencies() {
        return ApiResponse.ok("Currencies retrieved successfully", service.currencies());
    }
}
'@

# ---------- Test ----------
W "$test\ProductServiceApplicationTests.java" @'
package com.careflow.product;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ProductServiceApplicationTests {
    @Test
    void contextLoads() {}
}
'@

Write-Host "Part 3 written (DTOs + mapper + services + controllers + test)."