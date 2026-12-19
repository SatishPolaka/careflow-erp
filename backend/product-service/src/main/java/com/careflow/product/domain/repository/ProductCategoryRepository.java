package com.careflow.product.domain.repository;

import com.careflow.product.domain.entity.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {
    List<ProductCategory> findByIsActiveTrueOrderByCategoryNameAsc();
}
