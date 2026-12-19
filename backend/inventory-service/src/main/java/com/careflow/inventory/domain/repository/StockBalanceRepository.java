package com.careflow.inventory.domain.repository;

import com.careflow.inventory.domain.entity.StockBalance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface StockBalanceRepository extends JpaRepository<StockBalance, Long> {
    Optional<StockBalance> findByProductIdAndWarehouseId(Long productId, Long warehouseId);

    @Query("""
        SELECT s FROM StockBalance s
        WHERE (:search IS NULL OR :search = '' OR
               LOWER(s.productName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(s.productCode) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:warehouseId IS NULL OR s.warehouse.id = :warehouseId)
          AND (:lowStockOnly = false OR s.quantityOnHand <= s.reorderLevel)
    """)
    Page<StockBalance> search(@Param("search") String search,
                              @Param("warehouseId") Long warehouseId,
                              @Param("lowStockOnly") boolean lowStockOnly,
                              Pageable pageable);
}