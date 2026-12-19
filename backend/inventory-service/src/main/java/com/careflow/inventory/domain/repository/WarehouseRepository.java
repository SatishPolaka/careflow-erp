package com.careflow.inventory.domain.repository;

import com.careflow.inventory.domain.entity.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {
    @Query(value = "SELECT inventory_mgmt.next_warehouse_code()", nativeQuery = true)
    String nextWarehouseCode();
}