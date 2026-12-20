package com.careflow.purchasing.domain.repository;

import com.careflow.purchasing.domain.entity.PurchaseOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    Optional<PurchaseOrder> findByPoNumber(String poNumber);

    @Query("""
        SELECT p FROM PurchaseOrder p
        WHERE (:search IS NULL OR :search = '' OR
               LOWER(p.poNumber) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(p.supplierName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:status IS NULL OR p.status = :status)
          AND (:supplierId IS NULL OR p.supplierId = :supplierId)
          AND (:dateFrom IS NULL OR p.orderDate >= :dateFrom)
          AND (:dateTo IS NULL OR p.orderDate <= :dateTo)
    """)
    Page<PurchaseOrder> search(@Param("search") String search,
                               @Param("status") String status,
                               @Param("supplierId") Long supplierId,
                               @Param("dateFrom") LocalDate dateFrom,
                               @Param("dateTo") LocalDate dateTo,
                               Pageable pageable);

    @Query(value = "SELECT purchasing_mgmt.next_po_number()", nativeQuery = true)
    String nextPoNumber();

    long countByStatus(String status);
}