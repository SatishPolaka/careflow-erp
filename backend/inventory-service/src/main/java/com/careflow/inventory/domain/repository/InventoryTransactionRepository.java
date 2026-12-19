package com.careflow.inventory.domain.repository;

import com.careflow.inventory.domain.entity.InventoryTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    Page<InventoryTransaction> findByProductId(Long productId, Pageable pageable);
    Page<InventoryTransaction> findByWarehouseId(Long warehouseId, Pageable pageable);
    Page<InventoryTransaction> findByTransactionType(String transactionType, Pageable pageable);
}