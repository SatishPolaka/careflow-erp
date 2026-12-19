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
