package com.careflow.customer.domain.repository;

import com.careflow.customer.domain.entity.Customer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCustomerNumber(String customerNumber);

    @Query("""
        SELECT c FROM Customer c
        WHERE (:search IS NULL OR :search = '' OR
               LOWER(c.customerName)   LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(c.customerNumber) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(COALESCE(c.primaryEmail, '')) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:status IS NULL OR c.accountStatus = :status)
          AND (:customerTypeId IS NULL OR c.customerType.id = :customerTypeId)
          AND (:currencyId IS NULL OR c.currency.id = :currencyId)
    """)
    Page<Customer> search(@Param("search") String search,
                          @Param("status") String status,
                          @Param("customerTypeId") Long customerTypeId,
                          @Param("currencyId") Long currencyId,
                          Pageable pageable);

    @Query(value = "SELECT customer_mgmt.next_customer_number()", nativeQuery = true)
    String nextCustomerNumber();
}