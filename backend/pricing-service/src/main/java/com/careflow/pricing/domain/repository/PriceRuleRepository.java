package com.careflow.pricing.domain.repository;

import com.careflow.pricing.domain.entity.PriceRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PriceRuleRepository extends JpaRepository<PriceRule, Long> {
    Optional<PriceRule> findByRuleCode(String ruleCode);

    @Query("""
        SELECT r FROM PriceRule r
        WHERE (:search IS NULL OR :search = '' OR
               LOWER(r.productName) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(r.productCode) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')) OR
               LOWER(r.ruleCode) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
          AND (:priceBookId IS NULL OR r.priceBook.id = :priceBookId)
          AND (:customerId IS NULL OR r.customerId = :customerId)
          AND (:activeOnly = false OR r.isActive = true)
          AND (:effectiveOn IS NULL OR
               (r.effectiveFrom <= :effectiveOn AND (r.effectiveTo IS NULL OR r.effectiveTo >= :effectiveOn)))
    """)
    Page<PriceRule> search(@Param("search") String search,
                           @Param("priceBookId") Long priceBookId,
                           @Param("customerId") Long customerId,
                           @Param("activeOnly") boolean activeOnly,
                           @Param("effectiveOn") LocalDate effectiveOn,
                           Pageable pageable);

    @Query("""
        SELECT r FROM PriceRule r
        WHERE r.isActive = true
          AND r.productId = :productId
          AND r.effectiveFrom <= :onDate
          AND (r.effectiveTo IS NULL OR r.effectiveTo >= :onDate)
    """)
    List<PriceRule> findActiveForProductOnDate(@Param("productId") Long productId,
                                               @Param("onDate") LocalDate onDate);

    @Query(value = "SELECT pricing_mgmt.next_price_rule_code()", nativeQuery = true)
    String nextPriceRuleCode();

    long countByIsActiveTrue();
    long countByCustomerIdIsNotNullAndIsActiveTrue();
}