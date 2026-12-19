$root = "E:\project\careflow-erp\backend\product-service"
$src  = "$root\src\main\java\com\careflow\product"
$test = "$root\src\test\java\com\careflow\product"

function W($path, $content) {
  $dir = Split-Path $path -Parent
  if (!(Test-Path $dir)) { New-Item -ItemType Directory -Force -Path $dir | Out-Null }
  Set-Content -Path $path -Value $content -Encoding UTF8
}

# ---------- Entities ----------
W "$src\domain\entity\Currency.java" @'
package com.careflow.product.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "currencies", schema = "customer_mgmt")
public class Currency {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "currency_code", nullable = false, length = 3, columnDefinition = "char(3)")
    private String currencyCode;
    @Column(name = "currency_name", nullable = false)
    private String currencyName;
    @Column(name = "currency_symbol", nullable = false, length = 5)
    private String currencySymbol;
    @Column(name = "decimal_places", nullable = false)
    private Short decimalPlaces = 2;
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public Long getId() { return id; }
    public String getCurrencyCode() { return currencyCode; }
    public String getCurrencyName() { return currencyName; }
    public String getCurrencySymbol() { return currencySymbol; }
    public Short getDecimalPlaces() { return decimalPlaces; }
    public Boolean getIsActive() { return isActive; }
}
'@

W "$src\domain\entity\ProductCategory.java" @'
package com.careflow.product.domain.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "product_categories")
public class ProductCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "category_code", nullable = false, unique = true)
    private String categoryCode;
    @Column(name = "category_name", nullable = false)
    private String categoryName;
    private String description;
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;
    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    public Long getId() { return id; }
    public String getCategoryCode() { return categoryCode; }
    public String getCategoryName() { return categoryName; }
    public String getDescription() { return description; }
    public Boolean getIsActive() { return isActive; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
'@

W "$src\domain\entity\UnitOfMeasure.java" @'
package com.careflow.product.domain.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "units_of_measure")
public class UnitOfMeasure {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "uom_code", nullable = false, unique = true)
    private String uomCode;
    @Column(name = "uom_name", nullable = false)
    private String uomName;
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public Long getId() { return id; }
    public String getUomCode() { return uomCode; }
    public String getUomName() { return uomName; }
    public Boolean getIsActive() { return isActive; }
}
'@

W "$src\domain\entity\Product.java" @'
package com.careflow.product.domain.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_code", nullable = false, unique = true)
    private String productCode;

    @Column(name = "product_name", nullable = false)
    private String productName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private ProductCategory category;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uom_id", nullable = false)
    private UnitOfMeasure uom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "currency_id", nullable = false)
    private Currency currency;

    @Column(name = "sku") private String sku;
    private String manufacturer;
    private String brand;
    @Column(name = "hsn_code") private String hsnCode;
    private String description;

    @Column(name = "list_price", nullable = false) private BigDecimal listPrice = BigDecimal.ZERO;
    @Column(name = "cost_price", nullable = false) private BigDecimal costPrice = BigDecimal.ZERO;
    @Column(name = "tax_percentage", nullable = false) private BigDecimal taxPercentage = BigDecimal.ZERO;
    @Column(name = "product_status", nullable = false) private String productStatus = "ACTIVE";
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;
    @Column(name = "created_by") private Long createdBy;

    @PrePersist
    public void prePersist() {
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (productStatus == null) productStatus = "ACTIVE";
        if (listPrice == null) listPrice = BigDecimal.ZERO;
        if (costPrice == null) costPrice = BigDecimal.ZERO;
        if (taxPercentage == null) taxPercentage = BigDecimal.ZERO;
    }

    @PreUpdate
    public void preUpdate() { updatedAt = OffsetDateTime.now(); }

    public Long getId() { return id; }
    public String getProductCode() { return productCode; }
    public void setProductCode(String productCode) { this.productCode = productCode; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public ProductCategory getCategory() { return category; }
    public void setCategory(ProductCategory category) { this.category = category; }
    public UnitOfMeasure getUom() { return uom; }
    public void setUom(UnitOfMeasure uom) { this.uom = uom; }
    public Currency getCurrency() { return currency; }
    public void setCurrency(Currency currency) { this.currency = currency; }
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
    public String getProductStatus() { return productStatus; }
    public void setProductStatus(String productStatus) { this.productStatus = productStatus; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public Long getCreatedBy() { return createdBy; }
    public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
'@

# ---------- Repositories ----------
W "$src\domain\repository\ProductCategoryRepository.java" @'
package com.careflow.product.domain.repository;

import com.careflow.product.domain.entity.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {
    List<ProductCategory> findByIsActiveTrueOrderByCategoryNameAsc();
}
'@

W "$src\domain\repository\UnitOfMeasureRepository.java" @'
package com.careflow.product.domain.repository;

import com.careflow.product.domain.entity.UnitOfMeasure;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UnitOfMeasureRepository extends JpaRepository<UnitOfMeasure, Long> {
    List<UnitOfMeasure> findByIsActiveTrueOrderByUomNameAsc();
}
'@

W "$src\domain\repository\CurrencyRepository.java" @'
package com.careflow.product.domain.repository;

import com.careflow.product.domain.entity.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CurrencyRepository extends JpaRepository<Currency, Long> {
    List<Currency> findByIsActiveTrueOrderByCurrencyCodeAsc();
}
'@

W "$src\domain\repository\ProductRepository.java" @'
package com.careflow.product.domain.repository;

import com.careflow.product.domain.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByProductCode(String productCode);

    @Query("""
        SELECT p FROM Product p
        WHERE (:search IS NULL OR :search = '' OR
               LOWER(p.productName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(p.productCode) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(COALESCE(p.sku, '')) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:status IS NULL OR p.productStatus = :status)
          AND (:categoryId IS NULL OR p.category.id = :categoryId)
          AND (:uomId IS NULL OR p.uom.id = :uomId)
    """)
    Page<Product> search(@Param("search") String search,
                         @Param("status") String status,
                         @Param("categoryId") Long categoryId,
                         @Param("uomId") Long uomId,
                         Pageable pageable);

    @Query(value = "SELECT product_mgmt.next_product_number()", nativeQuery = true)
    String nextProductNumber();
}
'@

Write-Host "Part 2 written (entities + repositories)."