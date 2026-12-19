package com.careflow.order.domain.repository;

import com.careflow.order.domain.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNumber(String orderNumber);

    @Query("""
        SELECT o FROM Order o
        WHERE (:search IS NULL OR :search = '' OR
               LOWER(o.orderNumber) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(o.customerName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:status IS NULL OR o.status = :status)
          AND (:customerId IS NULL OR o.customerId = :customerId)
          AND (:dateFrom IS NULL OR o.orderDate >= :dateFrom)
          AND (:dateTo IS NULL OR o.orderDate <= :dateTo)
    """)
    Page<Order> search(@Param("search") String search,
                       @Param("status") String status,
                       @Param("customerId") Long customerId,
                       @Param("dateFrom") LocalDate dateFrom,
                       @Param("dateTo") LocalDate dateTo,
                       Pageable pageable);

    @Query(value = "SELECT order_mgmt.next_order_number()", nativeQuery = true)
    String nextOrderNumber();

    long countByStatus(String status);
}