package com.careflow.purchasing.domain.repository;

import com.careflow.purchasing.domain.entity.Supplier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    Optional<Supplier> findBySupplierNumber(String supplierNumber);

    @Query("""
        SELECT s FROM Supplier s
        WHERE (:search IS NULL OR :search = '' OR
               LOWER(s.supplierName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(s.supplierNumber) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(COALESCE(s.email,'')) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:status IS NULL OR s.status = :status)
    """)
    Page<Supplier> search(@Param("search") String search,
                          @Param("status") String status,
                          Pageable pageable);

    @Query(value = "SELECT purchasing_mgmt.next_supplier_number()", nativeQuery = true)
    String nextSupplierNumber();
}