package com.careflow.billing.domain.repository;

import com.careflow.billing.domain.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    @Query("""
        SELECT i FROM Invoice i
        WHERE (:search IS NULL OR :search = '' OR
               LOWER(i.invoiceNumber) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(i.customerName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(COALESCE(i.orderNumber,'')) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:status IS NULL OR i.status = :status)
          AND (:customerId IS NULL OR i.customerId = :customerId)
          AND (:dateFrom IS NULL OR i.invoiceDate >= :dateFrom)
          AND (:dateTo IS NULL OR i.invoiceDate <= :dateTo)
    """)
    Page<Invoice> search(@Param("search") String search,
                         @Param("status") String status,
                         @Param("customerId") Long customerId,
                         @Param("dateFrom") LocalDate dateFrom,
                         @Param("dateTo") LocalDate dateTo,
                         Pageable pageable);

    @Query(value = "SELECT billing_mgmt.next_invoice_number()", nativeQuery = true)
    String nextInvoiceNumber();

    long countByStatus(String status);
}