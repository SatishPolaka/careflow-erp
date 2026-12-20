package com.careflow.pricing.domain.repository;

import com.careflow.pricing.domain.entity.PriceBook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

public interface PriceBookRepository extends JpaRepository<PriceBook, Long> {
    Optional<PriceBook> findByBookCode(String bookCode);
    Optional<PriceBook> findFirstByIsDefaultTrue();

    @Query(value = "SELECT pricing_mgmt.next_price_book_code()", nativeQuery = true)
    String nextPriceBookCode();
}